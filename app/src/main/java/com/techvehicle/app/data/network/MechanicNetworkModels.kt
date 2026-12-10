package com.techvehicle.app.data.network

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

@Keep
@IgnoreExtraProperties
data class ProfessionalPublicProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val fullName: String = "",
    val photoUrl: String = "",
    val professionalType: String = ProfessionalType.MECHANIC.name,
    val customProfessionalType: String = "",
    val phoneHash: String = "",
    val phoneLast4: String = "",
    val phoneVerified: Boolean = false,
    val phoneVisibility: Boolean = false,
    val state: String = "",
    val district: String = "",
    val city: String = "",
    val cityLower: String = "",
    val pinCode: String = "",
    val publicServiceLocation: String = "",
    val approxLatitude: Double = 0.0,
    val approxLongitude: Double = 0.0,
    val approxGeohash: String = "",
    val locationVisibility: Boolean = true,
    val experienceYears: Int = 0,
    val workshopName: String = "",
    val languagesKnown: List<String> = emptyList(),
    val availabilityStatus: String = AvailabilityStatus.ONLINE.name,
    val pauseNewRequests: Boolean = false,
    val serviceRadiusKm: Int = 25,
    val shortDescription: String = "",
    val vehicleCategories: List<String> = emptyList(),
    val vehicleBrands: List<String> = emptyList(),
    val skills: List<String> = emptyList(),
    val published: Boolean = false,
    val profileCompletionPct: Int = 0,
    val verificationStatus: String = VerificationStatus.UNVERIFIED.name,
    val documentsVerified: Boolean = false,
    val accountStatus: String = AccountStatus.ACTIVE.name,
    val suspiciousFlagsCount: Int = 0,
    val profileViews: Int = 0,
    val completedJobsCount: Int = 0,
    val averageRating: Double = 0.0,
    val reviewCount: Int = 0,
    val lastReviewId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedTypeLabel: String
        get() = if (professionalType == ProfessionalType.OTHER.name && customProfessionalType.isNotBlank()) {
            customProfessionalType
        } else {
            ProfessionalType.fromRaw(professionalType).label
        }

    val resolvedAvailability: AvailabilityStatus
        get() = AvailabilityStatus.fromRaw(availabilityStatus)

    val resolvedVerification: VerificationStatus
        get() = VerificationStatus.fromRaw(verificationStatus)

    val resolvedAccountStatus: AccountStatus
        get() = AccountStatus.fromRaw(accountStatus)
}

@Keep
@IgnoreExtraProperties
data class ProfessionalPrivateDetails(
    @DocumentId val id: String = "",
    val uid: String = "",
    val phoneNumber: String = "",
    val email: String = "",
    val privateAddress: String = "",
    val exactLatitude: Double = 0.0,
    val exactLongitude: Double = 0.0,
    val verificationDocUrls: List<String> = emptyList(),
    val adminNotes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ProfessionalContactPhone(
    @DocumentId val id: String = "",
    val uid: String = "",
    val phoneNumber: String = "",
    val whatsappEnabled: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class ProfessionalWithDistance(
    val profile: ProfessionalPublicProfile,
    val distanceKm: Double?
)

@Keep
@IgnoreExtraProperties
data class SupportRequest(
    @DocumentId val id: String = "",
    val userId: String = "",
    val requesterName: String = "",
    val requesterPhone: String = "",
    val professionalId: String = "",
    val professionalUid: String = "",
    val professionalName: String = "",
    val professionalPhoneRevealed: String = "",
    val vehicleCategory: String = "",
    val vehicleBrand: String = "",
    val vehicleModel: String = "",
    val vehicleYear: String = "",
    val problemDescription: String = "",
    val dtcCode: String = "",
    val photoUrls: List<String> = emptyList(),
    val locationText: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val supportType: String = SupportType.PHONE_CONSULTATION.name,
    val status: String = SupportRequestStatus.PENDING.name,
    val statusNote: String = "",
    val reviewed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val resolvedSupportType: SupportType
        get() = SupportType.fromRaw(supportType)

    val resolvedStatus: SupportRequestStatus
        get() = SupportRequestStatus.fromRaw(status)
}

@Keep
@IgnoreExtraProperties
data class ProfessionalReview(
    @DocumentId val id: String = "",
    val requestId: String = "",
    val professionalId: String = "",
    val userId: String = "",
    val reviewerName: String = "",
    val overallRating: Int = 5,
    val serviceQualityRating: Int = 5,
    val serviceQualityFeedback: String = "",
    val behaviourRating: Int = 5,
    val behaviourFeedback: String = "",
    val technicalKnowledgeRating: Int = 5,
    val technicalKnowledgeFeedback: String = "",
    val writtenReview: String = "",
    val moderationStatus: String = ModerationStatus.VISIBLE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NetworkNotification(
    @DocumentId val id: String = "",
    val recipientUid: String = "",
    val senderUid: String = "",
    val type: String = NotificationType.SUPPORT_REQUEST_NEW.name,
    val title: String = "",
    val body: String = "",
    val relatedId: String = "",
    val read: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class ModerationReport(
    @DocumentId val id: String = "",
    val reporterUid: String = "",
    val targetType: String = ReportTargetType.PROFESSIONAL.name,
    val targetId: String = "",
    val professionalId: String = "",
    val reason: String = "",
    val details: String = "",
    val status: String = ReportStatus.OPEN.name,
    val adminResolutionNote: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class NetworkCatalogConfig(
    @DocumentId val id: String = "",
    val customBrands: List<String> = emptyList(),
    val customSkills: List<String> = emptyList(),
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class NetworkSearchFilters(
    val query: String = "",
    val manualCityOrPin: String = "",
    val maxDistanceKm: Int? = null,
    val selectedCategory: String? = null,
    val selectedBrand: String? = null,
    val selectedSkill: String? = null,
    val minExperienceYears: Int = 0,
    val availabilityFilter: AvailabilityStatus? = null
)

data class ProfessionalDraftInput(
    val fullName: String = "",
    val photoUrl: String = "",
    val professionalType: ProfessionalType = ProfessionalType.MECHANIC,
    val customProfessionalType: String = "",
    val phoneNumber: String = "",
    val phoneVerified: Boolean = false,
    val phoneVisibility: Boolean = true,
    val email: String = "",
    val privateAddress: String = "",
    val state: String = "",
    val district: String = "",
    val city: String = "",
    val pinCode: String = "",
    val publicServiceLocation: String = "",
    val exactLatitude: Double = 0.0,
    val exactLongitude: Double = 0.0,
    val locationVisibility: Boolean = true,
    val experienceYears: Int = 0,
    val workshopName: String = "",
    val languagesKnown: List<String> = listOf("Hindi", "English"),
    val availabilityStatus: AvailabilityStatus = AvailabilityStatus.ONLINE,
    val pauseNewRequests: Boolean = false,
    val serviceRadiusKm: Int = 25,
    val shortDescription: String = "",
    val vehicleCategories: List<String> = emptyList(),
    val vehicleBrands: List<String> = emptyList(),
    val skills: List<String> = emptyList()
)

data class SupportRequestInput(
    val requesterName: String,
    val requesterPhone: String,
    val professional: ProfessionalPublicProfile,
    val vehicleCategory: String,
    val vehicleBrand: String,
    val vehicleModel: String,
    val vehicleYear: String,
    val problemDescription: String,
    val dtcCode: String,
    val locationText: String,
    val latitude: Double,
    val longitude: Double,
    val supportType: SupportType
)
