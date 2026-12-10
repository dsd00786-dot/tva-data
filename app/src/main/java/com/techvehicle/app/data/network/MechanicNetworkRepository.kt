package com.techvehicle.app.data.network

import android.content.Context
import android.net.Uri
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import com.techvehicle.app.R
import com.techvehicle.app.data.firebase.AccountIdentityService
import com.techvehicle.app.data.firebase.DuplicateIdentityException
import com.techvehicle.app.data.firebase.OperationType
import com.techvehicle.app.data.firebase.handleFirestoreError
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID
import kotlin.math.round

sealed interface NetworkStreamState<out T> {
    data object Loading : NetworkStreamState<Nothing>
    data class Success<T>(val data: T) : NetworkStreamState<T>
    data class Error(val message: String) : NetworkStreamState<Nothing>
}

class MechanicNetworkRepository(
    private val context: Context,
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance(
        context.applicationContext.getString(R.string.firestore_database_id)
    ),
    private val auth: FirebaseAuth = Firebase.auth
) {
    private fun unwrapFirestoreException(error: Throwable): FirebaseFirestoreException? =
        generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()

    private fun currentUserOrThrow(): FirebaseUser =
        auth.currentUser?.takeIf { !it.isAnonymous }
            ?: throw IllegalStateException("Please sign in with Google or verified Mobile OTP to continue.")

    fun isVerifiedAdmin(user: FirebaseUser? = auth.currentUser): Boolean {
        if (user == null || user.isAnonymous) return false
        val primaryMatches = user.email.equals(MechanicNetworkCatalog.ADMIN_EMAIL, ignoreCase = true) &&
            user.isEmailVerified
        val providerMatches = user.providerData.any {
            it.email.equals(MechanicNetworkCatalog.ADMIN_EMAIL, ignoreCase = true) && user.isEmailVerified
        }
        return primaryMatches || providerMatches
    }

    fun observePublishedProfessionals(): Flow<NetworkStreamState<List<ProfessionalPublicProfile>>> {
        val path = "professionals"
        return db.collection(path)
            .whereEqualTo("published", true)
            .whereEqualTo("accountStatus", AccountStatus.ACTIVE.name)
            .snapshots()
            .map<_, NetworkStreamState<List<ProfessionalPublicProfile>>> { snap ->
                val list = snap.toObjects(
                    ProfessionalPublicProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedWith(
                    compareByDescending<ProfessionalPublicProfile> { it.averageRating }
                        .thenByDescending { it.completedJobsCount }
                        .thenByDescending { it.profileCompletionPct }
                )
                NetworkStreamState.Success(list)
            }
            .catch { error ->
                val fsEx = unwrapFirestoreException(error)
                if (error is CancellationException && fsEx == null) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                emit(NetworkStreamState.Error(fsEx?.localizedMessage ?: error.localizedMessage ?: "Failed to load professionals."))
            }
    }

    fun observeMyProfessionalProfile(uid: String): Flow<ProfessionalPublicProfile?> {
        val path = "professionals/$uid"
        return db.collection("professionals").document(uid)
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(
                        ProfessionalPublicProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else {
                    null
                }
            }
            .catch { error ->
                val fsEx = unwrapFirestoreException(error)
                if (error is CancellationException && fsEx == null) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.GET, path)
                emit(null)
            }
    }

    suspend fun loadMyPrivateDetails(uid: String): Result<ProfessionalPrivateDetails?> {
        val path = "professionals/$uid/private/details"
        return try {
            currentUserOrThrow()
            val snap = db.collection("professionals").document(uid)
                .collection("private").document("details")
                .get()
                .await()
            val details = if (snap.exists()) {
                snap.toObject(
                    ProfessionalPrivateDetails::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                )
            } else null
            Result.success(details)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(e)
        }
    }

    suspend fun uploadAvatar(imageUri: Uri): Result<String> {
        val user = try {
            currentUserOrThrow()
        } catch (e: Exception) {
            return Result.failure(e)
        }
        return NetworkStorageUploader.uploadProfilePhoto(context, user.uid, imageUri)
    }

    suspend fun saveProfessionalProfile(
        draft: ProfessionalDraftInput,
        publishNow: Boolean
    ): Result<ProfessionalPublicProfile> {
        val path = "professionals"
        return try {
            val user = currentUserOrThrow()
            runCatching { user.getIdToken(true).await() }
            val uid = user.uid

            val cleanName = draft.fullName.trim().take(100)
            if (cleanName.length < 2) {
                return Result.failure(IllegalArgumentException("Full name must be at least 2 characters."))
            }
            val firebasePhone = user.phoneNumber?.trim().orEmpty()
            val effectivePhoneVerified = firebasePhone.isNotBlank()
            if (publishNow && !effectivePhoneVerified) {
                return Result.failure(
                    IllegalStateException("Verify your +91 mobile number via Firebase SMS OTP before publishing.")
                )
            }
            if (publishNow && draft.vehicleCategories.isEmpty()) {
                return Result.failure(IllegalArgumentException("Select at least one vehicle category before publishing."))
            }
            if (publishNow && draft.skills.isEmpty()) {
                return Result.failure(IllegalArgumentException("Select at least one skill before publishing."))
            }

            val resolvedPhone = firebasePhone.ifBlank {
                if (AccountIdentityService.isValidTenDigitMobile(draft.phoneNumber)) {
                    AccountIdentityService.formatE164Phone("+91", draft.phoneNumber)
                } else ""
            }.take(20)

            val phoneHash = if (effectivePhoneVerified && resolvedPhone.isNotBlank()) {
                AccountIdentityService.hashIdentityKey("PHONE", resolvedPhone)
            } else ""

            val phoneDigits = resolvedPhone.filter { it.isDigit() }
            val phoneLast4 = if (phoneDigits.length >= 4) phoneDigits.takeLast(4) else ""

            // Duplicate verified mobile prevention using existing identity_registry + VD allocation
            if (effectivePhoneVerified && resolvedPhone.isNotBlank()) {
                AccountIdentityService.ensureVerifiedProfileAndClaimIdentities(
                    db = db,
                    user = user,
                    displayNameOverride = cleanName,
                    emailOverride = draft.email.trim(),
                    phoneOverride = resolvedPhone,
                    mobileVerifiedFlag = true,
                    accountType = draft.professionalType.label
                )
            }

            val effectiveDraft = draft.copy(
                fullName = cleanName,
                phoneNumber = resolvedPhone,
                phoneVerified = effectivePhoneVerified
            )
            val completion = ProfileCompletionCalculator.compute(effectiveDraft)
            val approxLat = if (draft.locationVisibility) GeohashUtil.roundApproxCoordinate(draft.exactLatitude) else 0.0
            val approxLon = if (draft.locationVisibility) GeohashUtil.roundApproxCoordinate(draft.exactLongitude) else 0.0
            val approxGeohash = if (draft.locationVisibility) GeohashUtil.encode(approxLat, approxLon, 5) else ""

            val cleanCity = draft.city.trim().take(80)
            val cleanDistrict = draft.district.trim().take(80)
            val cleanState = draft.state.trim().take(80)
            val cleanPin = draft.pinCode.trim().take(12)
            val publicLoc = draft.publicServiceLocation.trim().ifBlank {
                listOf(cleanCity, cleanDistrict, cleanState).filter { it.isNotBlank() }.joinToString(", ")
            }.take(160)

            val proRef = db.collection("professionals").document(uid)
            val privateRef = proRef.collection("private").document("details")
            val contactRef = proRef.collection("contact").document("phone")

            val existingSnap = proRef.get().await()
            val existingPrivateSnap = privateRef.get().await()

            val existingStatus = existingSnap.getString("verificationStatus")
            val nextVerificationStatus = when {
                existingStatus == VerificationStatus.ADMIN_REVIEWED.name -> VerificationStatus.ADMIN_REVIEWED.name
                effectivePhoneVerified && completion.percentage >= 80 -> VerificationStatus.PROFILE_COMPLETE.name
                effectivePhoneVerified -> VerificationStatus.PHONE_VERIFIED.name
                else -> VerificationStatus.UNVERIFIED.name
            }

            val validRadius = if (draft.serviceRadiusKm in MechanicNetworkCatalog.SERVICE_RADII_KM) {
                draft.serviceRadiusKm
            } else 25

            val batch = db.batch()
            if (!existingSnap.exists()) {
                val createPublic = mapOf(
                    "uid" to uid,
                    "fullName" to cleanName,
                    "photoUrl" to draft.photoUrl.trim().take(1000),
                    "professionalType" to draft.professionalType.name,
                    "customProfessionalType" to draft.customProfessionalType.trim().take(80),
                    "phoneHash" to phoneHash,
                    "phoneLast4" to phoneLast4,
                    "phoneVerified" to effectivePhoneVerified,
                    "phoneVisibility" to draft.phoneVisibility,
                    "state" to cleanState,
                    "district" to cleanDistrict,
                    "city" to cleanCity,
                    "cityLower" to cleanCity.lowercase(),
                    "pinCode" to cleanPin,
                    "publicServiceLocation" to publicLoc,
                    "approxLatitude" to approxLat,
                    "approxLongitude" to approxLon,
                    "approxGeohash" to approxGeohash,
                    "locationVisibility" to draft.locationVisibility,
                    "experienceYears" to draft.experienceYears.coerceIn(0, 70),
                    "workshopName" to draft.workshopName.trim().take(120),
                    "languagesKnown" to draft.languagesKnown.distinct().take(15),
                    "availabilityStatus" to draft.availabilityStatus.name,
                    "pauseNewRequests" to draft.pauseNewRequests,
                    "serviceRadiusKm" to validRadius,
                    "shortDescription" to draft.shortDescription.trim().take(800),
                    "vehicleCategories" to draft.vehicleCategories.distinct().take(15),
                    "vehicleBrands" to draft.vehicleBrands.distinct().take(40),
                    "skills" to draft.skills.distinct().take(60),
                    "published" to publishNow,
                    "profileCompletionPct" to completion.percentage,
                    "verificationStatus" to nextVerificationStatus,
                    "documentsVerified" to false,
                    "accountStatus" to AccountStatus.ACTIVE.name,
                    "suspiciousFlagsCount" to 0,
                    "profileViews" to 0,
                    "completedJobsCount" to 0,
                    "averageRating" to 0.0,
                    "reviewCount" to 0,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.set(proRef, createPublic)
            } else {
                val updatePublic = mapOf(
                    "fullName" to cleanName,
                    "photoUrl" to draft.photoUrl.trim().take(1000),
                    "professionalType" to draft.professionalType.name,
                    "customProfessionalType" to draft.customProfessionalType.trim().take(80),
                    "phoneHash" to phoneHash,
                    "phoneLast4" to phoneLast4,
                    "phoneVerified" to effectivePhoneVerified,
                    "phoneVisibility" to draft.phoneVisibility,
                    "state" to cleanState,
                    "district" to cleanDistrict,
                    "city" to cleanCity,
                    "cityLower" to cleanCity.lowercase(),
                    "pinCode" to cleanPin,
                    "publicServiceLocation" to publicLoc,
                    "approxLatitude" to approxLat,
                    "approxLongitude" to approxLon,
                    "approxGeohash" to approxGeohash,
                    "locationVisibility" to draft.locationVisibility,
                    "experienceYears" to draft.experienceYears.coerceIn(0, 70),
                    "workshopName" to draft.workshopName.trim().take(120),
                    "languagesKnown" to draft.languagesKnown.distinct().take(15),
                    "availabilityStatus" to draft.availabilityStatus.name,
                    "pauseNewRequests" to draft.pauseNewRequests,
                    "serviceRadiusKm" to validRadius,
                    "shortDescription" to draft.shortDescription.trim().take(800),
                    "vehicleCategories" to draft.vehicleCategories.distinct().take(15),
                    "vehicleBrands" to draft.vehicleBrands.distinct().take(40),
                    "skills" to draft.skills.distinct().take(60),
                    "published" to publishNow,
                    "profileCompletionPct" to completion.percentage,
                    "verificationStatus" to nextVerificationStatus,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                batch.update(proRef, updatePublic)
            }

            if (!existingPrivateSnap.exists()) {
                batch.set(
                    privateRef,
                    mapOf(
                        "uid" to uid,
                        "phoneNumber" to resolvedPhone,
                        "email" to draft.email.trim().take(120),
                        "privateAddress" to draft.privateAddress.trim().take(400),
                        "exactLatitude" to draft.exactLatitude.coerceIn(-90.0, 90.0),
                        "exactLongitude" to draft.exactLongitude.coerceIn(-180.0, 180.0),
                        "verificationDocUrls" to emptyList<String>(),
                        "adminNotes" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                batch.update(
                    privateRef,
                    mapOf(
                        "phoneNumber" to resolvedPhone,
                        "email" to draft.email.trim().take(120),
                        "privateAddress" to draft.privateAddress.trim().take(400),
                        "exactLatitude" to draft.exactLatitude.coerceIn(-90.0, 90.0),
                        "exactLongitude" to draft.exactLongitude.coerceIn(-180.0, 180.0),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            if (effectivePhoneVerified && resolvedPhone.length >= 8) {
                batch.set(
                    contactRef,
                    mapOf(
                        "uid" to uid,
                        "phoneNumber" to resolvedPhone,
                        "whatsappEnabled" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            val saved = proRef.get().await().toObject(
                ProfessionalPublicProfile::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: ProfessionalPublicProfile(id = uid, uid = uid, fullName = cleanName)
            Result.success(saved)
        } catch (e: DuplicateIdentityException) {
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "$path/${auth.currentUser?.uid.orEmpty()}")
            Result.failure(e)
        }
    }

    suspend fun updateDashboardControls(
        availabilityStatus: AvailabilityStatus,
        pauseNewRequests: Boolean,
        serviceRadiusKm: Int,
        locationVisibility: Boolean,
        phoneVisibility: Boolean,
        exactLatitude: Double,
        exactLongitude: Double
    ): Result<Unit> {
        return try {
            val user = currentUserOrThrow()
            val uid = user.uid
            val approxLat = if (locationVisibility) GeohashUtil.roundApproxCoordinate(exactLatitude) else 0.0
            val approxLon = if (locationVisibility) GeohashUtil.roundApproxCoordinate(exactLongitude) else 0.0
            val approxGeohash = if (locationVisibility) GeohashUtil.encode(approxLat, approxLon, 5) else ""
            val validRadius = if (serviceRadiusKm in MechanicNetworkCatalog.SERVICE_RADII_KM) serviceRadiusKm else 25

            db.collection("professionals").document(uid)
                .update(
                    mapOf(
                        "availabilityStatus" to availabilityStatus.name,
                        "pauseNewRequests" to pauseNewRequests,
                        "serviceRadiusKm" to validRadius,
                        "locationVisibility" to locationVisibility,
                        "phoneVisibility" to phoneVisibility,
                        "approxLatitude" to approxLat,
                        "approxLongitude" to approxLon,
                        "approxGeohash" to approxGeohash,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, "professionals/${auth.currentUser?.uid.orEmpty()}")
            Result.failure(e)
        }
    }

    suspend fun incrementProfileViews(profile: ProfessionalPublicProfile) {
        val viewer = auth.currentUser ?: return
        if (viewer.isAnonymous || viewer.uid == profile.uid) return
        if (!profile.published || profile.resolvedAccountStatus != AccountStatus.ACTIVE) return
        val ref = db.collection("professionals").document(profile.uid)
        runCatching {
            val latest = ref.get().await()
            val latestViews = (latest.getLong("profileViews") ?: profile.profileViews.toLong()).toInt()
            ref.update(
                mapOf(
                    "profileViews" to (latestViews + 1),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun fetchConsentedPhone(professionalId: String): Result<String> {
        val path = "professionals/$professionalId/contact/phone"
        return try {
            currentUserOrThrow()
            val snap = db.collection("professionals").document(professionalId)
                .collection("contact").document("phone")
                .get()
                .await()
            val phone = snap.getString("phoneNumber").orEmpty()
            if (phone.isBlank()) {
                Result.failure(IllegalStateException("This professional's direct number is private. Send a Support Request instead."))
            } else {
                Result.success(phone)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            Result.failure(
                IllegalStateException("This professional keeps their phone number private until they accept a support request.")
            )
        }
    }

    fun observeMySentSupportRequests(uid: String): Flow<List<SupportRequest>> {
        val path = "supportRequests"
        return db.collection(path)
            .whereEqualTo("userId", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    SupportRequest::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val fsEx = unwrapFirestoreException(error)
                if (error is CancellationException && fsEx == null) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    fun observeIncomingSupportRequests(proUid: String): Flow<List<SupportRequest>> {
        val path = "supportRequests"
        return db.collection(path)
            .whereEqualTo("professionalUid", proUid)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    SupportRequest::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val fsEx = unwrapFirestoreException(error)
                if (error is CancellationException && fsEx == null) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    suspend fun createSupportRequest(
        input: SupportRequestInput,
        photoUris: List<Uri>
    ): Result<SupportRequest> {
        val path = "supportRequests"
        return try {
            val user = currentUserOrThrow()
            val uid = user.uid
            if (uid == input.professional.uid) {
                return Result.failure(IllegalArgumentException("You cannot send a support request to your own profile."))
            }
            if (input.problemDescription.trim().isEmpty()) {
                return Result.failure(IllegalArgumentException("Please describe the vehicle problem."))
            }
            if (input.locationText.trim().isEmpty()) {
                return Result.failure(IllegalArgumentException("Please enter your service location."))
            }

            val requestId = "req_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val uploadedUrls = mutableListOf<String>()
            for ((index, uri) in photoUris.take(5).withIndex()) {
                val uploadRes = NetworkStorageUploader.uploadSupportPhoto(context, uid, requestId, index, uri)
                uploadRes.onSuccess { uploadedUrls += it }
                    .onFailure { return Result.failure(it) }
            }

            val notifId = "notif_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val reqRef = db.collection("supportRequests").document(requestId)
            val notifRef = db.collection("notifications").document(notifId)

            val payload = mapOf(
                "userId" to uid,
                "requesterName" to input.requesterName.trim().ifBlank { user.displayName ?: "TVA User" }.take(100),
                "requesterPhone" to input.requesterPhone.trim().ifBlank { user.phoneNumber.orEmpty() }.take(20),
                "professionalId" to input.professional.uid,
                "professionalUid" to input.professional.uid,
                "professionalName" to input.professional.fullName.take(100),
                "professionalPhoneRevealed" to "",
                "vehicleCategory" to input.vehicleCategory.trim().ifBlank { "Vehicle" }.take(80),
                "vehicleBrand" to input.vehicleBrand.trim().ifBlank { "Other" }.take(80),
                "vehicleModel" to input.vehicleModel.trim().ifBlank { "Model" }.take(80),
                "vehicleYear" to input.vehicleYear.trim().take(10),
                "problemDescription" to input.problemDescription.trim().take(1500),
                "dtcCode" to input.dtcCode.trim().uppercase().take(40),
                "photoUrls" to uploadedUrls.take(5),
                "locationText" to input.locationText.trim().take(200),
                "latitude" to input.latitude.coerceIn(-90.0, 90.0),
                "longitude" to input.longitude.coerceIn(-180.0, 180.0),
                "supportType" to input.supportType.name,
                "status" to SupportRequestStatus.PENDING.name,
                "statusNote" to "",
                "reviewed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val notifPayload = mapOf(
                "recipientUid" to input.professional.uid,
                "senderUid" to uid,
                "type" to NotificationType.SUPPORT_REQUEST_NEW.name,
                "title" to "New ${input.supportType.label} Request",
                "body" to "${input.vehicleBrand} ${input.vehicleModel} in ${input.locationText.take(60)}: ${input.problemDescription.take(120)}",
                "relatedId" to requestId,
                "read" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            val batch = db.batch()
            batch.set(reqRef, payload)
            batch.set(notifRef, notifPayload)
            batch.commit().await()

            val created = reqRef.get().await().toObject(
                SupportRequest::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            ) ?: SupportRequest(id = requestId, userId = uid)
            Result.success(created)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun updateSupportRequestStatus(
        request: SupportRequest,
        nextStatus: SupportRequestStatus,
        statusNote: String = ""
    ): Result<Unit> {
        val path = "supportRequests/${request.id}"
        return try {
            val user = currentUserOrThrow()
            val uid = user.uid
            val isRequesterCancel = uid == request.userId && nextStatus == SupportRequestStatus.CANCELLED
            val isProAction = uid == request.professionalUid

            if (!isRequesterCancel && !isProAction) {
                return Result.failure(IllegalStateException("Not authorized to update this support request."))
            }

            val reqRef = db.collection("supportRequests").document(request.id)
            val proRef = db.collection("professionals").document(request.professionalId)
            val notifId = "notif_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val notifRef = db.collection("notifications").document(notifId)

            val batch = db.batch()
            if (isRequesterCancel) {
                batch.update(
                    reqRef,
                    mapOf(
                        "status" to SupportRequestStatus.CANCELLED.name,
                        "statusNote" to statusNote.trim().take(300),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                batch.set(
                    notifRef,
                    mapOf(
                        "recipientUid" to request.professionalUid,
                        "senderUid" to uid,
                        "type" to NotificationType.SUPPORT_REQUEST_STATUS.name,
                        "title" to "Support Request Cancelled",
                        "body" to "${request.requesterName} cancelled request for ${request.vehicleBrand} ${request.vehicleModel}.",
                        "relatedId" to request.id,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            } else {
                val revealedPhone = if (nextStatus == SupportRequestStatus.ACCEPTED ||
                    nextStatus == SupportRequestStatus.IN_PROGRESS ||
                    nextStatus == SupportRequestStatus.COMPLETED
                ) {
                    val proPrivate = runCatching {
                        proRef.collection("contact").document("phone").get().await().getString("phoneNumber").orEmpty()
                    }.getOrDefault("")
                    proPrivate.ifBlank { user.phoneNumber.orEmpty() }.take(20)
                } else {
                    request.professionalPhoneRevealed
                }

                batch.update(
                    reqRef,
                    mapOf(
                        "status" to nextStatus.name,
                        "statusNote" to statusNote.trim().take(300),
                        "professionalPhoneRevealed" to revealedPhone,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )

                if (nextStatus == SupportRequestStatus.COMPLETED) {
                    val currentCompleted = (proRef.get().await().getLong("completedJobsCount") ?: 0L).toInt()
                    batch.update(
                        proRef,
                        mapOf(
                            "completedJobsCount" to (currentCompleted + 1),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }

                batch.set(
                    notifRef,
                    mapOf(
                        "recipientUid" to request.userId,
                        "senderUid" to uid,
                        "type" to NotificationType.SUPPORT_REQUEST_STATUS.name,
                        "title" to "Request ${nextStatus.label}",
                        "body" to "${request.professionalName} updated your ${request.vehicleBrand} ${request.vehicleModel} request to ${nextStatus.label}.",
                        "relatedId" to request.id,
                        "read" to false,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeProfessionalReviews(professionalId: String): Flow<List<ProfessionalReview>> {
        val path = "professionalReviews"
        return db.collection(path)
            .whereEqualTo("professionalId", professionalId)
            .whereEqualTo("moderationStatus", ModerationStatus.VISIBLE.name)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    ProfessionalReview::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val fsEx = unwrapFirestoreException(error)
                if (error is CancellationException && fsEx == null) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    suspend fun submitVerifiedReview(
        request: SupportRequest,
        overallRating: Int,
        serviceQualityRating: Int,
        serviceQualityFeedback: String,
        behaviourRating: Int,
        behaviourFeedback: String,
        technicalKnowledgeRating: Int,
        technicalKnowledgeFeedback: String,
        writtenReview: String
    ): Result<Unit> {
        val path = "professionalReviews/${request.id}"
        return try {
            val user = currentUserOrThrow()
            val uid = user.uid
            if (uid != request.userId || uid == request.professionalUid) {
                return Result.failure(IllegalStateException("Only the requesting user can review after completion."))
            }
            if (request.resolvedStatus != SupportRequestStatus.COMPLETED) {
                return Result.failure(IllegalStateException("Reviews unlock only after the job status is COMPLETED."))
            }
            if (request.reviewed) {
                return Result.failure(IllegalStateException("A review has already been submitted for this job."))
            }

            val proRef = db.collection("professionals").document(request.professionalId)
            val proSnap = proRef.get().await()
            val prevCount = (proSnap.getLong("reviewCount") ?: 0L).toInt().coerceAtLeast(0)
            val prevAvg = proSnap.getDouble("averageRating") ?: 0.0
            val clampedOverall = overallRating.coerceIn(1, 5)
            val newCount = prevCount + 1
            val newAvg = round(((prevAvg * prevCount) + clampedOverall) / newCount * 100.0) / 100.0

            val reviewRef = db.collection("professionalReviews").document(request.id)
            val reqRef = db.collection("supportRequests").document(request.id)
            val notifRef = db.collection("notifications")
                .document("notif_${UUID.randomUUID().toString().replace("-", "").take(16)}")

            val batch = db.batch()
            batch.set(
                reviewRef,
                mapOf(
                    "requestId" to request.id,
                    "professionalId" to request.professionalId,
                    "userId" to uid,
                    "reviewerName" to request.requesterName.ifBlank { user.displayName ?: "Verified User" }.take(100),
                    "overallRating" to clampedOverall,
                    "serviceQualityRating" to serviceQualityRating.coerceIn(1, 5),
                    "serviceQualityFeedback" to serviceQualityFeedback.trim().take(400),
                    "behaviourRating" to behaviourRating.coerceIn(1, 5),
                    "behaviourFeedback" to behaviourFeedback.trim().take(400),
                    "technicalKnowledgeRating" to technicalKnowledgeRating.coerceIn(1, 5),
                    "technicalKnowledgeFeedback" to technicalKnowledgeFeedback.trim().take(400),
                    "writtenReview" to writtenReview.trim().take(1000),
                    "moderationStatus" to ModerationStatus.VISIBLE.name,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                reqRef,
                mapOf(
                    "reviewed" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                proRef,
                mapOf(
                    "averageRating" to newAvg.coerceIn(0.0, 5.0),
                    "reviewCount" to newCount,
                    "lastReviewId" to request.id,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.set(
                notifRef,
                mapOf(
                    "recipientUid" to request.professionalUid,
                    "senderUid" to uid,
                    "type" to NotificationType.REVIEW_RECEIVED.name,
                    "title" to "New ${clampedOverall}★ Completed-Job Review",
                    "body" to "${request.requesterName} rated your ${request.vehicleBrand} ${request.vehicleModel} service $clampedOverall/5.",
                    "relatedId" to request.id,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )

            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeNotifications(uid: String): Flow<List<NetworkNotification>> {
        val path = "notifications"
        return db.collection(path)
            .whereEqualTo("recipientUid", uid)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    NetworkNotification::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val fsEx = unwrapFirestoreException(error)
                if (error is CancellationException && fsEx == null) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    suspend fun markNotificationRead(notificationId: String) {
        if (auth.currentUser == null || notificationId.isBlank()) return
        runCatching {
            db.collection("notifications").document(notificationId)
                .update(
                    mapOf(
                        "read" to true,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
        }
    }

    suspend fun submitModerationReport(
        targetType: ReportTargetType,
        targetId: String,
        professionalId: String,
        reason: String,
        details: String
    ): Result<Unit> {
        val path = "moderationReports"
        return try {
            val user = currentUserOrThrow()
            if (reason.trim().isEmpty()) {
                return Result.failure(IllegalArgumentException("Please select a reason for this report."))
            }
            val reportId = "rep_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            db.collection(path).document(reportId)
                .set(
                    mapOf(
                        "reporterUid" to user.uid,
                        "targetType" to targetType.name,
                        "targetId" to targetId,
                        "professionalId" to professionalId,
                        "reason" to reason.trim().take(120),
                        "details" to details.trim().take(800),
                        "status" to ReportStatus.OPEN.name,
                        "adminResolutionNote" to "",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    fun observeNetworkCatalog(): Flow<NetworkCatalogConfig> {
        val path = "networkCatalog/global"
        return db.collection("networkCatalog").document("global")
            .snapshots()
            .map { snap ->
                if (snap.exists()) {
                    snap.toObject(
                        NetworkCatalogConfig::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ) ?: NetworkCatalogConfig()
                } else {
                    NetworkCatalogConfig()
                }
            }
            .catch { error ->
                val fsEx = unwrapFirestoreException(error)
                if (error is CancellationException && fsEx == null) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.GET, path)
                emit(NetworkCatalogConfig())
            }
    }

    fun observeAllProfessionalsAdmin(): Flow<List<ProfessionalPublicProfile>> {
        val path = "professionals"
        return db.collection(path)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    ProfessionalPublicProfile::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val fsEx = unwrapFirestoreException(error)
                if (error is CancellationException && fsEx == null) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    fun observeModerationReportsAdmin(): Flow<List<ModerationReport>> {
        val path = "moderationReports"
        return db.collection(path)
            .snapshots()
            .map { snap ->
                snap.toObjects(
                    ModerationReport::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                val fsEx = unwrapFirestoreException(error)
                if (error is CancellationException && fsEx == null) throw error
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                emit(emptyList())
            }
    }

    suspend fun adminUpdateProfessionalModeration(
        professionalId: String,
        verificationStatus: VerificationStatus,
        documentsVerified: Boolean,
        accountStatus: AccountStatus,
        suspiciousFlagsCount: Int
    ): Result<Unit> {
        val path = "professionals/$professionalId"
        return try {
            val admin = currentUserOrThrow()
            if (!isVerifiedAdmin(admin)) {
                return Result.failure(SecurityException("Verified admin credentials required (${MechanicNetworkCatalog.ADMIN_EMAIL})."))
            }
            val batch = db.batch()
            batch.update(
                db.collection("professionals").document(professionalId),
                mapOf(
                    "verificationStatus" to verificationStatus.name,
                    "documentsVerified" to documentsVerified,
                    "accountStatus" to accountStatus.name,
                    "suspiciousFlagsCount" to suspiciousFlagsCount.coerceIn(0, 1000),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            val notifRef = db.collection("notifications")
                .document("notif_${UUID.randomUUID().toString().replace("-", "").take(16)}")
            batch.set(
                notifRef,
                mapOf(
                    "recipientUid" to professionalId,
                    "senderUid" to admin.uid,
                    "type" to NotificationType.ACCOUNT_MODERATION.name,
                    "title" to "Profile Status: ${verificationStatus.label}",
                    "body" to "Account is ${accountStatus.label}. Verification status updated to ${verificationStatus.label}.",
                    "relatedId" to professionalId,
                    "read" to false,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminResolveReport(
        report: ModerationReport,
        status: ReportStatus,
        resolutionNote: String,
        hideReportedReview: Boolean = false
    ): Result<Unit> {
        val path = "moderationReports/${report.id}"
        return try {
            val admin = currentUserOrThrow()
            if (!isVerifiedAdmin(admin)) {
                return Result.failure(SecurityException("Verified admin credentials required."))
            }
            val batch = db.batch()
            batch.update(
                db.collection("moderationReports").document(report.id),
                mapOf(
                    "status" to status.name,
                    "adminResolutionNote" to resolutionNote.trim().take(500),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            if (hideReportedReview && report.targetType == ReportTargetType.REVIEW.name) {
                batch.update(
                    db.collection("professionalReviews").document(report.targetId),
                    mapOf(
                        "moderationStatus" to ModerationStatus.HIDDEN.name,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun adminSaveCatalog(
        customBrands: List<String>,
        customSkills: List<String>
    ): Result<Unit> {
        val path = "networkCatalog/global"
        return try {
            val admin = currentUserOrThrow()
            if (!isVerifiedAdmin(admin)) {
                return Result.failure(SecurityException("Verified admin credentials required."))
            }
            db.collection("networkCatalog").document("global")
                .set(
                    mapOf(
                        "customBrands" to customBrands.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(100),
                        "customSkills" to customSkills.map { it.trim() }.filter { it.isNotBlank() }.distinct().take(150),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    companion object {
        fun filterAndSortProfessionals(
            professionals: List<ProfessionalPublicProfile>,
            filters: NetworkSearchFilters,
            userLat: Double?,
            userLon: Double?
        ): List<ProfessionalWithDistance> {
            val queryLower = filters.query.trim().lowercase()
            val manualLower = filters.manualCityOrPin.trim().lowercase()
            val hasUserGps = userLat != null && userLon != null && (userLat != 0.0 || userLon != 0.0)

            return professionals.mapNotNull { pro ->
                if (!pro.published || pro.resolvedAccountStatus != AccountStatus.ACTIVE) return@mapNotNull null

                val distanceKm = if (hasUserGps && pro.locationVisibility &&
                    (pro.approxLatitude != 0.0 || pro.approxLongitude != 0.0)
                ) {
                    GeohashUtil.haversineKm(userLat!!, userLon!!, pro.approxLatitude, pro.approxLongitude)
                } else null

                if (filters.maxDistanceKm != null) {
                    if (distanceKm == null || distanceKm > filters.maxDistanceKm) return@mapNotNull null
                }

                if (manualLower.isNotBlank()) {
                    val locMatch = pro.cityLower.contains(manualLower) ||
                        pro.district.lowercase().contains(manualLower) ||
                        pro.state.lowercase().contains(manualLower) ||
                        pro.pinCode.lowercase().contains(manualLower) ||
                        pro.publicServiceLocation.lowercase().contains(manualLower)
                    if (!locMatch) return@mapNotNull null
                }

                if (!filters.selectedCategory.isNullOrBlank()) {
                    if (pro.vehicleCategories.none { it.equals(filters.selectedCategory, ignoreCase = true) }) {
                        return@mapNotNull null
                    }
                }

                if (!filters.selectedBrand.isNullOrBlank()) {
                    if (pro.vehicleBrands.none { it.equals(filters.selectedBrand, ignoreCase = true) }) {
                        return@mapNotNull null
                    }
                }

                if (!filters.selectedSkill.isNullOrBlank()) {
                    if (pro.skills.none { it.equals(filters.selectedSkill, ignoreCase = true) }) {
                        return@mapNotNull null
                    }
                }

                if (filters.minExperienceYears > 0 && pro.experienceYears < filters.minExperienceYears) {
                    return@mapNotNull null
                }

                if (filters.availabilityFilter != null && pro.resolvedAvailability != filters.availabilityFilter) {
                    return@mapNotNull null
                }

                if (queryLower.isNotBlank()) {
                    val textMatch = pro.fullName.lowercase().contains(queryLower) ||
                        pro.resolvedTypeLabel.lowercase().contains(queryLower) ||
                        pro.workshopName.lowercase().contains(queryLower) ||
                        pro.cityLower.contains(queryLower) ||
                        pro.district.lowercase().contains(queryLower) ||
                        pro.pinCode.lowercase().contains(queryLower) ||
                        pro.shortDescription.lowercase().contains(queryLower) ||
                        pro.vehicleBrands.any { it.lowercase().contains(queryLower) } ||
                        pro.vehicleCategories.any { it.lowercase().contains(queryLower) } ||
                        pro.skills.any { it.lowercase().contains(queryLower) }
                    if (!textMatch) return@mapNotNull null
                }

                ProfessionalWithDistance(pro, distanceKm)
            }.sortedWith(
                compareBy<ProfessionalWithDistance> { it.distanceKm ?: Double.MAX_VALUE }
                    .thenByDescending { it.profile.averageRating }
                    .thenByDescending { it.profile.completedJobsCount }
                    .thenByDescending { it.profile.experienceYears }
            )
        }
    }
}
