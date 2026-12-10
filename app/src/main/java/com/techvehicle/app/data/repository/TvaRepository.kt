package com.techvehicle.app.data.repository

import android.content.Context
import android.graphics.Bitmap
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.techvehicle.app.R
import com.techvehicle.app.data.firebase.OperationType
import com.techvehicle.app.data.firebase.handleFirestoreError
import com.techvehicle.app.data.local.BookmarkEntity
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.ExpenseBudgetEntity
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.ExpenseReportEntity
import com.techvehicle.app.data.local.FuelEntryEntity
import com.techvehicle.app.data.local.MaintenanceEntity
import com.techvehicle.app.data.local.RepairOrderEntity
import com.techvehicle.app.data.local.ServiceBookingEntity
import com.techvehicle.app.data.local.UserProfileEntity
import com.techvehicle.app.data.local.VaultFolderEntity
import com.techvehicle.app.data.local.VaultLogEntity
import com.techvehicle.app.data.local.VaultReminderPrefsEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.local.VisionScanHistoryEntity
import com.techvehicle.app.data.local.sanitizeFirestoreId
import com.techvehicle.app.data.catalog.DtcTranslationRepository
import com.techvehicle.app.data.catalog.DtcTranslationResult
import com.techvehicle.app.data.model.AiVisionStructuredReport
import com.techvehicle.app.data.model.DtcRecord
import com.techvehicle.app.data.model.EngineFocusSystem
import com.techvehicle.app.data.model.GeminiWorkshopExplanation
import com.techvehicle.app.data.model.MapsSearchResult
import com.techvehicle.app.data.model.PhotoAnalysisResult
import com.techvehicle.app.data.model.PhotoPresetComponent
import com.techvehicle.app.data.model.ScanVehicleType
import com.techvehicle.app.data.model.VaultAiExtractedMetadata
import com.techvehicle.app.data.model.VaultVehicleType
import com.techvehicle.app.data.model.VisionFollowUpTurn
import com.techvehicle.app.data.model.VisionScanMode
import com.techvehicle.app.data.model.VisionScanStage
import com.techvehicle.app.data.vault.VaultFileManager
import com.techvehicle.app.data.vault.VaultGeminiExtractor
import com.techvehicle.app.data.vision.VisionImageUtils
import com.techvehicle.app.network.FirebaseAiVisionService
import com.techvehicle.app.network.FirebaseAiWorkshopService
import com.techvehicle.app.network.GeminiWorkshopClient
import com.techvehicle.app.ui.theme.SupportedLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import java.util.UUID

class TvaRepository(
    private val db: FirebaseFirestore,
    private val geminiClient: GeminiWorkshopClient = GeminiWorkshopClient(),
    private val firebaseAiService: FirebaseAiWorkshopService = FirebaseAiWorkshopService(),
    private val dtcTranslationRepository: DtcTranslationRepository = DtcTranslationRepository(),
    private val firebaseAiVisionService: FirebaseAiVisionService = FirebaseAiVisionService(),
    private val vaultGeminiExtractor: VaultGeminiExtractor = VaultGeminiExtractor()
) {
    private val vehicleExpenseRepo = VehicleExpenseRepository(db)

    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        dtcTranslationRepository = DtcTranslationRepository(context.applicationContext)
    )

    private fun requireUserId(): String {
        return Firebase.auth.currentUser?.uid
            ?: error("User must be signed in with Google before accessing Firestore.")
    }

    private fun userDoc(uid: String) = db.collection("users").document(uid)

    fun observeUserProfile(userId: String): Flow<UserProfileEntity?> {
        val path = "users/$userId"
        return userDoc(userId)
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        UserProfileEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else {
                    null
                }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.GET, path)
                throw error
            }
    }

    fun observeRepairOrders(userId: String): Flow<List<RepairOrderEntity>> {
        val path = "users/$userId/repair_orders"
        return userDoc(userId).collection("repair_orders")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    RepairOrderEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeExpenses(userId: String): Flow<List<ExpenseEntity>> {
        val path = "users/$userId/fleet_expenses"
        return userDoc(userId).collection("fleet_expenses")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ExpenseEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeVehicles(userId: String): Flow<List<VehicleEntity>> =
        vehicleExpenseRepo.observeVehicles(userId)

    fun observeFuelEntries(userId: String): Flow<List<FuelEntryEntity>> =
        vehicleExpenseRepo.observeFuelEntries(userId)

    fun observeExpenseReports(userId: String): Flow<List<ExpenseReportEntity>> =
        vehicleExpenseRepo.observeExpenseReports(userId)

    suspend fun saveVehicle(vehicle: VehicleEntity): String =
        vehicleExpenseRepo.saveVehicle(vehicle)

    suspend fun deleteVehicle(vehicleId: String) =
        vehicleExpenseRepo.deleteVehicle(vehicleId)

    suspend fun saveFuelEntry(entry: FuelEntryEntity): String =
        vehicleExpenseRepo.saveFuelEntry(entry)

    suspend fun deleteFuelEntry(entryId: String) =
        vehicleExpenseRepo.deleteFuelEntry(entryId)

    suspend fun updateExpense(expense: ExpenseEntity) =
        vehicleExpenseRepo.updateExpense(expense)

    suspend fun saveExpenseReport(report: ExpenseReportEntity): String =
        vehicleExpenseRepo.saveExpenseReport(report)

    fun observeExpenseBudgets(userId: String): Flow<List<ExpenseBudgetEntity>> =
        vehicleExpenseRepo.observeExpenseBudgets(userId)

    suspend fun saveExpenseBudget(budget: ExpenseBudgetEntity): String =
        vehicleExpenseRepo.saveExpenseBudget(budget)

    suspend fun deleteExpenseBudget(budgetId: String) =
        vehicleExpenseRepo.deleteExpenseBudget(budgetId)

    fun observeDocuments(userId: String): Flow<List<DocumentEntity>> {
        val path = "users/$userId/vehicle_documents"
        return userDoc(userId).collection("vehicle_documents")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    DocumentEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeVaultFolders(userId: String): Flow<List<VaultFolderEntity>> {
        val path = "users/$userId/vault_folders"
        return userDoc(userId).collection("vault_folders")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    VaultFolderEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedBy { it.name.lowercase() }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeVaultLogs(userId: String): Flow<List<VaultLogEntity>> {
        val path = "users/$userId/vault_logs"
        return userDoc(userId).collection("vault_logs")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    VaultLogEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeVaultReminderPrefs(userId: String): Flow<VaultReminderPrefsEntity?> {
        val path = "users/$userId/vault_settings/preferences"
        return userDoc(userId).collection("vault_settings").document("preferences")
            .snapshots()
            .map { snapshot ->
                if (snapshot.exists()) {
                    snapshot.toObject(
                        VaultReminderPrefsEntity::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                } else {
                    null
                }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.GET, path)
                throw error
            }
    }

    fun observeMaintenanceLogs(userId: String): Flow<List<MaintenanceEntity>> {
        val path = "users/$userId/maintenance_logs"
        return userDoc(userId).collection("maintenance_logs")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    MaintenanceEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeBookings(userId: String): Flow<List<ServiceBookingEntity>> {
        val path = "users/$userId/service_bookings"
        return userDoc(userId).collection("service_bookings")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    ServiceBookingEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    fun observeBookmarks(userId: String): Flow<List<BookmarkEntity>> {
        val path = "users/$userId/bookmarks"
        return userDoc(userId).collection("bookmarks")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    BookmarkEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    suspend fun ensureUserInitializedAndSeedIfEmpty(displayName: String) {
        val user = Firebase.auth.currentUser
            ?: error("User must be signed in before accessing Firestore.")
        val uid = user.uid
        val profileRef = userDoc(uid)
        try {
            val profileSnap = profileRef.get().await()
            val hasPublicId = !profileSnap.getString("publicUserId").isNullOrBlank()
            if (!profileSnap.exists() || !hasPublicId) {
                val safeName = displayName.trim().ifBlank {
                    user.displayName?.takeIf { it.isNotBlank() } ?: "TVA Field Technician"
                }.take(100)
                com.techvehicle.app.data.firebase.AccountIdentityService
                    .ensureVerifiedProfileAndClaimIdentities(
                        db = db,
                        user = user,
                        displayNameOverride = safeName
                    )
            }

            if (!profileSnap.exists()) {
                // Seed starter workshop fleet ledger & documents for first-time account setup
                saveExpense(
                    ExpenseEntity(
                        userId = uid,
                        title = "Hydraulic Return Filter & HP-46 Oil Top-up",
                        category = "Spare Parts",
                        amountInr = 14850L,
                        date = "2026-10-18",
                        vehicleName = "JCB 3DX EcoMAX (MH-14-EA-9821)",
                        vendor = "JCB Authorized Spares Depot",
                        paymentMethod = "UPI",
                        notes = "500-hour scheduled hydraulic return element replacement."
                    )
                )
                saveExpense(
                    ExpenseEntity(
                        userId = uid,
                        title = "High-Speed DC Fast Charging (60kW CCS2)",
                        category = "EV Charging",
                        amountInr = 1280L,
                        date = "2026-10-21",
                        vehicleName = "Tata Nexon EV Max (MH-02-EV-4410)",
                        vendor = "Tata Power EZ Charge Hub",
                        paymentMethod = "UPI",
                        notes = "20% to 90% highway turnaround charge."
                    )
                )
                saveDocument(
                    DocumentEntity(
                        userId = uid,
                        title = "Heavy Earthmover Comprehensive Insurance",
                        docType = "INSURANCE",
                        vehicleNumber = "MH-14-EA-9821",
                        expiryStatus = "Valid until Aug 2027",
                        imageUri = ""
                    )
                )
                saveMaintenanceLog(
                    MaintenanceEntity(
                        userId = uid,
                        vehicleName = "JCB 3DX EcoMAX",
                        category = "Hydraulics PM",
                        taskTitle = "Check 250-Bar MRV Stall Pressure & Clean Strainer",
                        dueSchedule = "In 35 Operating Hours",
                        intervalHoursOrKm = "Every 500 Hours",
                        estimatedCostInr = 4500L,
                        isCompleted = false
                    )
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, profileRef.path)
            throw e
        }
    }

    suspend fun updateSelectedHub(hub: String) {
        val user = Firebase.auth.currentUser
            ?: error("User must be signed in before accessing Firestore.")
        val uid = user.uid
        val ref = userDoc(uid)
        try {
            val snap = ref.get().await()
            if (snap.exists()) {
                ref.update(
                    mapOf(
                        "selectedHub" to hub.take(120),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                com.techvehicle.app.data.firebase.AccountIdentityService
                    .ensureVerifiedProfileAndClaimIdentities(
                        db = db,
                        user = user,
                        selectedHub = hub.take(120)
                    )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            throw e
        }
    }

    suspend fun updateUserProfileDetails(
        displayName: String,
        email: String,
        phoneNumber: String,
        accountType: String,
        selectedHub: String
    ) {
        val user = Firebase.auth.currentUser
            ?: error("User must be signed in before accessing Firestore.")
        val uid = user.uid
        val ref = userDoc(uid)
        try {
            val snap = ref.get().await()
            val cleanName = displayName.trim().ifBlank { "TVA Member" }.take(100)
            val cleanHub = selectedHub.trim().ifBlank { "Mumbai Central & Western Hub" }.take(120)
            val cleanType = accountType.trim().ifBlank { "Vehicle / Machine Owner" }.take(80)

            // Preserve verified email/phone if already verified on server
            val existingEmail = snap.getString("email").orEmpty()
            val existingPhone = snap.getString("phoneNumber").orEmpty()
            val isEmailVerified = snap.getBoolean("emailVerified") == true
            val isPhoneVerified = snap.getBoolean("mobileVerified") == true

            val resolvedEmail = if (isEmailVerified && existingEmail.isNotBlank()) {
                existingEmail
            } else {
                email.trim().take(120)
            }
            val resolvedPhone = if (isPhoneVerified && existingPhone.isNotBlank()) {
                existingPhone
            } else {
                phoneNumber.trim().take(40)
            }

            var score = 20
            if (cleanName.isNotBlank()) score += 20
            if (isEmailVerified) score += 20 else if (resolvedEmail.isNotBlank()) score += 10
            if (isPhoneVerified) score += 20 else if (resolvedPhone.isNotBlank()) score += 10
            if (cleanHub.isNotBlank()) score += 20
            val completedPercentage = score.coerceIn(20, 100)

            val updates = mapOf(
                "displayName" to cleanName,
                "email" to resolvedEmail,
                "phoneNumber" to resolvedPhone,
                "accountType" to cleanType,
                "selectedHub" to cleanHub,
                "profileCompletedPercentage" to completedPercentage,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (snap.exists()) {
                ref.update(updates).await()
            } else {
                com.techvehicle.app.data.firebase.AccountIdentityService
                    .ensureVerifiedProfileAndClaimIdentities(
                        db = db,
                        user = user,
                        displayNameOverride = cleanName,
                        emailOverride = resolvedEmail,
                        phoneOverride = resolvedPhone,
                        accountType = cleanType,
                        selectedHub = cleanHub
                    )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, ref.path)
            throw e
        }
    }

    suspend fun saveRepairOrder(order: RepairOrderEntity): String {
        val uid = requireUserId()
        val docId = order.id.ifBlank { "ro_${UUID.randomUUID().toString().replace("-", "").take(20)}" }
        val docRef = userDoc(uid).collection("repair_orders").document(docId)
        val payload = order.copy(
            id = docId,
            userId = uid,
            vehicleModel = order.vehicleModel.ifBlank { "Workshop Unit" }.take(150),
            machineType = order.machineType.ifBlank { "JCB" }.take(40),
            operatingHoursOrKm = order.operatingHoursOrKm.ifBlank { "N/A" }.take(80),
            symptomsSummary = order.symptomsSummary.ifBlank { "Inspection logged" }.take(1000),
            dtcCodes = order.dtcCodes.take(300),
            confirmedFaults = order.confirmedFaults.ifBlank { "Pending bench verification" }.take(1500),
            repairPlanSummary = order.repairPlanSummary.ifBlank { "Standard OEM procedure" }.take(2000),
            status = "OPEN",
            createdAt = null,
            updatedAt = null
        )
        try {
            docRef.set(payload).await()
            return docId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    suspend fun getRepairOrderById(ownerUserId: String, orderId: String): RepairOrderEntity? {
        val docRef = userDoc(ownerUserId).collection("repair_orders").document(orderId)
        return try {
            docRef.get().await().toObject(
                RepairOrderEntity::class.java,
                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }
    }

    suspend fun markRepairOrderResolved(orderId: String) {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("repair_orders").document(orderId)
        try {
            docRef.update(
                mapOf(
                    "status" to "RESOLVED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun deleteRepairOrder(orderId: String) {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("repair_orders").document(orderId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    suspend fun saveExpense(expense: ExpenseEntity): String {
        val uid = requireUserId()
        val docId = expense.id.ifBlank { "exp_${UUID.randomUUID().toString().replace("-", "").take(20)}" }
        val docRef = userDoc(uid).collection("fleet_expenses").document(docId)
        val exactAmount = if (expense.exactAmountInr > 0.0) {
            expense.exactAmountInr.coerceIn(0.0, 10_000_000.0)
        } else {
            expense.amountInr.coerceIn(0L, 10_000_000L).toDouble()
        }
        val roundedAmount = kotlin.math.round(exactAmount).toLong().coerceIn(0L, 10_000_000L)
        val safeType = when (expense.transactionType.trim().uppercase()) {
            "INCOME" -> "INCOME"
            "TRANSFER" -> "TRANSFER"
            else -> "EXPENSE"
        }
        val safeCurrency = expense.currencyCode.trim().uppercase().ifBlank { "INR" }.take(10)
        val safeTags = expense.tags.map { it.trim().take(32) }.filter { it.isNotBlank() }.distinct().take(12)
        val safeAccount = expense.accountName.trim().ifBlank { expense.paymentMethod.ifBlank { "UPI" } }.take(60)
        val safeToAccount = expense.toAccountName.trim().take(60)
        val payload = expense.copy(
            id = docId,
            userId = uid,
            vehicleId = expense.vehicleId.take(128),
            title = expense.title.ifBlank { "Workshop Expense" }.take(160),
            category = expense.category.ifBlank { "Spare Parts" }.take(80),
            amountInr = roundedAmount,
            exactAmountInr = exactAmount,
            date = expense.date.ifBlank { java.time.LocalDate.now().toString() }.take(40),
            vehicleName = expense.vehicleName.ifBlank { "Fleet Vehicle" }.take(120),
            vendor = expense.vendor.ifBlank { "Workshop Vendor" }.take(120),
            invoiceNumber = expense.invoiceNumber.take(80),
            receiptUri = expense.receiptUri.take(1000),
            paymentMethod = expense.paymentMethod.ifBlank { safeAccount }.take(60),
            transactionType = safeType,
            currencyCode = safeCurrency,
            tags = safeTags,
            accountName = safeAccount,
            toAccountName = safeToAccount,
            notes = expense.notes.take(500),
            createdAt = null,
            updatedAt = null
        )
        try {
            docRef.set(payload).await()
            return docId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    suspend fun deleteExpense(expenseId: String) {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("fleet_expenses").document(expenseId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    suspend fun saveDocument(doc: DocumentEntity): String {
        val uid = requireUserId()
        val isNew = doc.id.isBlank()
        val docId = doc.id.ifBlank { "doc_${UUID.randomUUID().toString().replace("-", "").take(20)}" }
        val docRef = userDoc(uid).collection("vehicle_documents").document(docId)
        try {
            if (isNew) {
                docRef.set(toCreateDocumentMap(uid, doc)).await()
            } else {
                docRef.update(toUpdateDocumentMap(doc)).await()
            }
            return docId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun updateDocument(doc: DocumentEntity) {
        val uid = requireUserId()
        require(doc.id.isNotBlank()) { "Document ID is required for update." }
        val docRef = userDoc(uid).collection("vehicle_documents").document(doc.id)
        try {
            docRef.update(toUpdateDocumentMap(doc)).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun toggleDocumentFavourite(documentId: String, isFavourite: Boolean) {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("vehicle_documents").document(documentId)
        try {
            docRef.update(
                mapOf(
                    "isFavourite" to isFavourite,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun moveDocumentToTrash(documentId: String, trashedAtIso: String) {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("vehicle_documents").document(documentId)
        try {
            docRef.update(
                mapOf(
                    "isTrashed" to true,
                    "trashedAtIso" to trashedAtIso.take(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun restoreDocumentFromTrash(documentId: String) {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("vehicle_documents").document(documentId)
        try {
            docRef.update(
                mapOf(
                    "isTrashed" to false,
                    "trashedAtIso" to "",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun unlinkVehicleFromDocuments(vehicleId: String) {
        val uid = requireUserId()
        val docsRef = userDoc(uid).collection("vehicle_documents")
        try {
            val matched = docsRef
                .whereEqualTo("userId", uid)
                .whereEqualTo("vehicleId", vehicleId)
                .get()
                .await()
            matched.documents.forEach { snap ->
                snap.reference.update(
                    mapOf(
                        "vehicleId" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docsRef.path)
            throw e
        }
    }

    suspend fun deleteDocument(documentId: String, localFilePath: String = "") {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("vehicle_documents").document(documentId)
        try {
            docRef.delete().await()
            if (localFilePath.isNotBlank()) {
                VaultFileManager.deleteLocalFile(localFilePath)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    suspend fun saveVaultFolder(folder: VaultFolderEntity): String {
        val uid = requireUserId()
        val isNew = folder.id.isBlank()
        val folderId = folder.id.ifBlank { "fld_${UUID.randomUUID().toString().replace("-", "").take(20)}" }
        val docRef = userDoc(uid).collection("vault_folders").document(folderId)
        val safeColor = if (folder.colorKey in setOf("BLUE", "AMBER", "EMERALD", "ROSE", "VIOLET", "SLATE")) {
            folder.colorKey
        } else {
            "BLUE"
        }
        try {
            if (isNew) {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "name" to folder.name.trim().ifBlank { "Vehicle Folder" }.take(80),
                        "description" to folder.description.trim().take(200),
                        "colorKey" to safeColor,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.update(
                    mapOf(
                        "name" to folder.name.trim().ifBlank { "Vehicle Folder" }.take(80),
                        "description" to folder.description.trim().take(200),
                        "colorKey" to safeColor,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            return folderId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, if (isNew) OperationType.CREATE else OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun deleteVaultFolder(folderId: String) {
        val uid = requireUserId()
        val folderRef = userDoc(uid).collection("vault_folders").document(folderId)
        val docsRef = userDoc(uid).collection("vehicle_documents")
        try {
            val docsInFolder = docsRef
                .whereEqualTo("userId", uid)
                .whereEqualTo("folderId", folderId)
                .get()
                .await()
            docsInFolder.documents.forEach { snap ->
                snap.reference.update(
                    mapOf(
                        "folderId" to "",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            folderRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, folderRef.path)
            throw e
        }
    }

    suspend fun addVaultLog(log: VaultLogEntity): String {
        val uid = requireUserId()
        val logId = log.id.ifBlank { "vlog_${UUID.randomUUID().toString().replace("-", "").take(20)}" }
        val docRef = userDoc(uid).collection("vault_logs").document(logId)
        val safeAction = if (log.actionType in setOf("UPLOAD", "DOWNLOAD", "SHARE", "REPLACE", "TRASH", "RESTORE", "DELETE", "EXPORT", "REMINDER")) {
            log.actionType
        } else {
            "UPLOAD"
        }
        try {
            docRef.set(
                mapOf(
                    "userId" to uid,
                    "actionType" to safeAction,
                    "documentId" to log.documentId.take(128),
                    "documentTitle" to log.documentTitle.trim().ifBlank { "Vault Action" }.take(160),
                    "vehicleNumber" to log.vehicleNumber.trim().take(60),
                    "details" to log.details.trim().take(400),
                    "eventDateIso" to log.eventDateIso.ifBlank { java.time.Instant.now().toString() }.take(40),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            return logId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    suspend fun saveVaultReminderPrefs(prefs: VaultReminderPrefsEntity) {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("vault_settings").document("preferences")
        val cleanDays = prefs.reminderDays.filter { it in 1..365 }.distinct().sortedDescending().take(10)
        try {
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.update(
                    mapOf(
                        "reminderDays" to cleanDays,
                        "localNotificationsEnabled" to prefs.localNotificationsEnabled,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "reminderDays" to cleanDays,
                        "localNotificationsEnabled" to prefs.localNotificationsEnabled,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            throw e
        }
    }

    suspend fun extractDocumentMetadataWithGemini(
        bitmap: Bitmap?,
        filePath: String,
        mimeType: String,
        userAuthorized: Boolean,
        forceRefreshAppCheck: Boolean = false
    ): VaultAiExtractedMetadata {
        return vaultGeminiExtractor.extractMetadata(
            bitmap = bitmap,
            filePath = filePath,
            mimeType = mimeType,
            userAuthorized = userAuthorized,
            forceRefreshAppCheck = forceRefreshAppCheck
        )
    }

    private fun toCreateDocumentMap(uid: String, doc: DocumentEntity): Map<String, Any> {
        val allowedDocTypes = setOf(
            "RC", "INSURANCE", "POLLUTION", "FITNESS_CERT",
            "CUSTOM", "PERMIT", "DRIVING_LICENCE", "ROAD_TAX", "INVOICE", "WARRANTY", "AMC"
        )
        val safeDocType = doc.docType.trim().uppercase().takeIf { it in allowedDocTypes } ?: "CUSTOM"
        val safeUploadStatus = if (doc.uploadStatus in setOf("SAVED", "LOCAL_ONLY", "FAILED")) doc.uploadStatus else "SAVED"
        val safeOffsets = doc.reminderOffsets.filter { it in 1..365 }.distinct().take(10)
        return linkedMapOf<String, Any>(
            "userId" to uid,
            "title" to doc.title.trim().ifBlank { "Compliance Certificate" }.take(160),
            "docType" to safeDocType,
            "vehicleNumber" to doc.vehicleNumber.trim().ifBlank { "MH-01-TV-1001" }.take(60),
            "expiryStatus" to doc.expiryStatus.trim().ifBlank { "Active" }.take(120),
            "imageUri" to doc.imageUri.take(1000),
            "vehicleId" to doc.vehicleId.take(128),
            "vehicleName" to doc.vehicleName.trim().take(120),
            "vehicleType" to VaultVehicleType.fromId(doc.vehicleType).id,
            "docCategory" to doc.docCategory.trim().take(120),
            "customCategory" to doc.customCategory.trim().take(100),
            "documentNumber" to doc.documentNumber.trim().take(80),
            "issueDate" to doc.issueDate.trim().take(30),
            "expiryDate" to doc.expiryDate.trim().take(30),
            "issuingAuthority" to doc.issuingAuthority.trim().take(120),
            "description" to doc.description.trim().take(600),
            "fileName" to doc.fileName.trim().take(160),
            "mimeType" to doc.mimeType.trim().take(120),
            "fileExtension" to doc.fileExtension.trim().take(12),
            "fileSizeBytes" to doc.fileSizeBytes.coerceIn(0L, 25_000_000L),
            "localFilePath" to doc.localFilePath.take(500),
            "thumbnailBase64" to doc.thumbnailBase64.take(120_000),
            "pageCount" to doc.pageCount.coerceIn(1, 500),
            "folderId" to doc.folderId.take(128),
            "isFavourite" to doc.isFavourite,
            "isTrashed" to doc.isTrashed,
            "trashedAtIso" to doc.trashedAtIso.take(40),
            "contentHash" to doc.contentHash.take(128),
            "uploadStatus" to safeUploadStatus,
            "reminderOffsets" to safeOffsets,
            "aiExtracted" to doc.aiExtracted,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    private fun toUpdateDocumentMap(doc: DocumentEntity): Map<String, Any> {
        val allowedDocTypes = setOf(
            "RC", "INSURANCE", "POLLUTION", "FITNESS_CERT",
            "CUSTOM", "PERMIT", "DRIVING_LICENCE", "ROAD_TAX", "INVOICE", "WARRANTY", "AMC"
        )
        val safeDocType = doc.docType.trim().uppercase().takeIf { it in allowedDocTypes } ?: "CUSTOM"
        val safeUploadStatus = if (doc.uploadStatus in setOf("SAVED", "LOCAL_ONLY", "FAILED")) doc.uploadStatus else "SAVED"
        val safeOffsets = doc.reminderOffsets.filter { it in 1..365 }.distinct().take(10)
        return linkedMapOf<String, Any>(
            "title" to doc.title.trim().ifBlank { "Compliance Certificate" }.take(160),
            "docType" to safeDocType,
            "vehicleNumber" to doc.vehicleNumber.trim().ifBlank { "MH-01-TV-1001" }.take(60),
            "expiryStatus" to doc.expiryStatus.trim().ifBlank { "Active" }.take(120),
            "imageUri" to doc.imageUri.take(1000),
            "vehicleId" to doc.vehicleId.take(128),
            "vehicleName" to doc.vehicleName.trim().take(120),
            "vehicleType" to VaultVehicleType.fromId(doc.vehicleType).id,
            "docCategory" to doc.docCategory.trim().take(120),
            "customCategory" to doc.customCategory.trim().take(100),
            "documentNumber" to doc.documentNumber.trim().take(80),
            "issueDate" to doc.issueDate.trim().take(30),
            "expiryDate" to doc.expiryDate.trim().take(30),
            "issuingAuthority" to doc.issuingAuthority.trim().take(120),
            "description" to doc.description.trim().take(600),
            "fileName" to doc.fileName.trim().take(160),
            "mimeType" to doc.mimeType.trim().take(120),
            "fileExtension" to doc.fileExtension.trim().take(12),
            "fileSizeBytes" to doc.fileSizeBytes.coerceIn(0L, 25_000_000L),
            "localFilePath" to doc.localFilePath.take(500),
            "thumbnailBase64" to doc.thumbnailBase64.take(120_000),
            "pageCount" to doc.pageCount.coerceIn(1, 500),
            "folderId" to doc.folderId.take(128),
            "isFavourite" to doc.isFavourite,
            "isTrashed" to doc.isTrashed,
            "trashedAtIso" to doc.trashedAtIso.take(40),
            "contentHash" to doc.contentHash.take(128),
            "uploadStatus" to safeUploadStatus,
            "reminderOffsets" to safeOffsets,
            "aiExtracted" to doc.aiExtracted,
            "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    suspend fun saveMaintenanceLog(item: MaintenanceEntity): String {
        val uid = requireUserId()
        val docId = item.id.ifBlank { "pm_${UUID.randomUUID().toString().replace("-", "").take(20)}" }
        val docRef = userDoc(uid).collection("maintenance_logs").document(docId)
        val payload = item.copy(
            id = docId,
            userId = uid,
            vehicleName = item.vehicleName.ifBlank { "Fleet Unit" }.take(120),
            category = item.category.ifBlank { "Preventive PM" }.take(80),
            taskTitle = item.taskTitle.ifBlank { "Scheduled Service" }.take(200),
            dueSchedule = item.dueSchedule.ifBlank { "Upcoming" }.take(120),
            intervalHoursOrKm = item.intervalHoursOrKm.ifBlank { "500 Hours" }.take(80),
            estimatedCostInr = item.estimatedCostInr.coerceIn(0L, 10_000_000L),
            createdAt = null,
            updatedAt = null
        )
        try {
            docRef.set(payload).await()
            return docId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    suspend fun toggleMaintenanceComplete(item: MaintenanceEntity) {
        val uid = requireUserId()
        require(item.id.isNotBlank()) { "Maintenance log ID must not be blank" }
        val docRef = userDoc(uid).collection("maintenance_logs").document(item.id)
        try {
            docRef.update(
                mapOf(
                    "isCompleted" to !item.isCompleted,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun deleteMaintenanceLog(logId: String) {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("maintenance_logs").document(logId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    suspend fun addServiceBooking(booking: ServiceBookingEntity): String {
        val uid = requireUserId()
        val docId = booking.id.ifBlank { "bk_${UUID.randomUUID().toString().replace("-", "").take(20)}" }
        val docRef = userDoc(uid).collection("service_bookings").document(docId)
        val payload = booking.copy(
            id = docId,
            userId = uid,
            providerOrServiceName = booking.providerOrServiceName.ifBlank { "Field Specialist" }.take(160),
            machineOrCategory = booking.machineOrCategory.ifBlank { "Heavy Equipment" }.take(120),
            issueSummary = booking.issueSummary.ifBlank { "Field inspection requested" }.take(1000),
            customerLocation = booking.customerLocation.ifBlank { "Mumbai Central & Western Hub" }.take(160),
            status = "CONFIRMED",
            createdAt = null,
            updatedAt = null
        )
        try {
            docRef.set(payload).await()
            return docId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    suspend fun deleteServiceBooking(bookingId: String) {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("service_bookings").document(bookingId)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    suspend fun toggleBookmark(itemKey: String, itemType: String, title: String, subtitle: String) {
        val uid = requireUserId()
        val docId = sanitizeFirestoreId(itemKey)
        val docRef = userDoc(uid).collection("bookmarks").document(docId)
        try {
            val snap = docRef.get().await()
            if (snap.exists()) {
                docRef.delete().await()
            } else {
                docRef.set(
                    BookmarkEntity(
                        id = docId,
                        userId = uid,
                        itemKey = itemKey.take(160),
                        itemType = itemType,
                        title = title.ifBlank { itemKey }.take(200),
                        subtitle = subtitle.take(300),
                        createdAt = null,
                        updatedAt = null
                    )
                ).await()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            throw e
        }
    }

    suspend fun explainDtc(record: DtcRecord, languageCode: String): GeminiWorkshopExplanation {
        return geminiClient.explainDtcFault(record, languageCode)
    }

    suspend fun translateDtc(
        record: DtcRecord,
        language: SupportedLanguage,
        forceRefresh: Boolean = false
    ): DtcTranslationResult {
        return dtcTranslationRepository.translateDtcRecord(record, language, forceRefresh)
    }

    suspend fun analyzePhoto(
        bitmap: Bitmap?,
        preset: PhotoPresetComponent,
        notes: String
    ): PhotoAnalysisResult {
        return geminiClient.analyzeComponentPhoto(bitmap, preset, notes)
    }

    suspend fun analyzeEngineScan(
        bitmap: Bitmap?,
        focusSystem: EngineFocusSystem,
        preset: PhotoPresetComponent?,
        notes: String
    ): PhotoAnalysisResult {
        return geminiClient.analyzeEngineComponentScan(bitmap, focusSystem, preset, notes)
    }

    suspend fun searchNearbyWithMapsGrounding(
        query: String,
        hubName: String,
        userLat: Double? = null,
        userLng: Double? = null,
        forceRefreshAppCheck: Boolean = false
    ): MapsSearchResult {
        return firebaseAiService.searchNearbyWithMapsGrounding(
            query = query,
            hubName = hubName,
            userLat = userLat,
            userLng = userLng,
            forceRefreshAppCheck = forceRefreshAppCheck
        )
    }

    suspend fun analyzeVehicleImageWithGemini(
        bitmap: Bitmap,
        vehicleType: ScanVehicleType,
        scanMode: VisionScanMode,
        userDescription: String,
        languageCode: String,
        forceRefreshAppCheck: Boolean = false,
        onStageUpdate: (VisionScanStage) -> Unit = {}
    ): AiVisionStructuredReport {
        return firebaseAiVisionService.analyzeVehicleImage(
            bitmap = bitmap,
            vehicleType = vehicleType,
            scanMode = scanMode,
            userDescription = userDescription,
            languageCode = languageCode,
            forceRefreshAppCheck = forceRefreshAppCheck,
            onStageUpdate = onStageUpdate
        )
    }

    suspend fun askVisionFollowUp(
        bitmap: Bitmap?,
        report: AiVisionStructuredReport,
        priorTurns: List<VisionFollowUpTurn>,
        question: String,
        languageCode: String,
        forceRefreshAppCheck: Boolean = false
    ): String {
        return firebaseAiVisionService.askFollowUpQuestion(
            bitmap = bitmap,
            report = report,
            priorTurns = priorTurns,
            question = question,
            languageCode = languageCode,
            forceRefreshAppCheck = forceRefreshAppCheck
        )
    }

    fun observeVisionScans(userId: String): Flow<List<VisionScanHistoryEntity>> {
        val path = "users/$userId/vision_scans"
        return userDoc(userId).collection("vision_scans")
            .whereEqualTo("userId", userId)
            .snapshots()
            .map { snapshot ->
                snapshot.toObjects(
                    VisionScanHistoryEntity::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                ).sortedByDescending { it.updatedAt ?: it.createdAt ?: Timestamp(0, 0) }
            }
            .catch { error ->
                if (error is Exception) handleFirestoreError(error, OperationType.LIST, path)
                throw error
            }
    }

    suspend fun saveVisionScan(entity: VisionScanHistoryEntity): String {
        val uid = requireUserId()
        val docId = entity.id.ifBlank { "vscan_${UUID.randomUUID().toString().replace("-", "").take(20)}" }
        val docRef = userDoc(uid).collection("vision_scans").document(docId)
        val payload = entity.copy(
            id = docId,
            userId = uid,
            title = entity.title.ifBlank { "Vehicle Scan" }.take(200),
            technicalName = entity.technicalName.take(200),
            commonName = entity.commonName.take(200),
            category = entity.category.ifBlank { "Automotive System" }.take(120),
            immediateAction = entity.immediateAction.take(1000),
            userNotes = entity.userNotes.take(1000),
            localImagePath = entity.localImagePath.take(500),
            createdAt = null,
            updatedAt = null
        )
        try {
            docRef.set(payload).await()
            return docId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    suspend fun updateVisionScanDetails(
        scanId: String,
        userNotes: String,
        followUpHistory: List<Map<String, Any>>
    ) {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("vision_scans").document(scanId)
        try {
            docRef.update(
                mapOf(
                    "userNotes" to userNotes.take(1000),
                    "followUpHistory" to followUpHistory.takeLast(40),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docRef.path)
            throw e
        }
    }

    suspend fun deleteVisionScan(scanId: String, localImagePath: String = "") {
        val uid = requireUserId()
        val docRef = userDoc(uid).collection("vision_scans").document(scanId)
        try {
            docRef.delete().await()
            if (localImagePath.isNotBlank()) {
                VisionImageUtils.deletePrivateScanImage(localImagePath)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }
}
