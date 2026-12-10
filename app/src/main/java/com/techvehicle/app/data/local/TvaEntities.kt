package com.techvehicle.app.data.local

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.PropertyName
import com.google.firebase.firestore.ServerTimestamp

@IgnoreExtraProperties
data class UserProfileEntity(
    val userId: String = "",
    val publicUserId: String = "",
    val displayName: String = "",
    val email: String = "",
    val phoneNumber: String = "",
    val emailVerified: Boolean = false,
    val mobileVerified: Boolean = false,
    val termsAccepted: Boolean = false,
    val linkedProviders: List<String> = emptyList(),
    val accountType: String = "Vehicle / Machine Owner",
    val selectedHub: String = "Mumbai Central & Western Hub",
    val profileCompletedPercentage: Int = 85,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class RepairOrderEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val vehicleModel: String = "",
    val machineType: String = "",
    val operatingHoursOrKm: String = "",
    val symptomsSummary: String = "",
    val dtcCodes: String = "",
    val confirmedFaults: String = "",
    val repairPlanSummary: String = "",
    val severity: String = "MEDIUM",
    val status: String = "OPEN",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class VehicleEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val vehicleType: String = "CAR", // CAR, TWO_WHEELER, TRUCK, BUS, JCB, TRACTOR, COMMERCIAL_VEHICLE, ELECTRIC_VEHICLE, OTHER
    val name: String = "",
    val brand: String = "",
    val model: String = "",
    val registrationNumber: String = "",
    val fuelType: String = "PETROL", // PETROL, DIESEL, CNG, ELECTRIC, HYBRID, OTHER
    val photoUri: String = "",
    val purchaseDate: String = "",
    val currentOdometerKm: Double = 0.0,
    val currentEngineHours: Double = 0.0,
    val notes: String = "",
    val registrationYear: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class FuelEntryEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val vehicleId: String = "",
    val vehicleName: String = "",
    val vehicleType: String = "CAR",
    val fuelType: String = "PETROL",
    val dateTimeIso: String = "",
    val date: String = "",
    val quantity: Double = 0.0,
    val unit: String = "L", // L, KG, kWh
    val totalCostInr: Double = 0.0,
    val pricePerUnit: Double = 0.0,
    val odometerKm: Double? = null,
    val engineHours: Double? = null,
    val stationName: String = "",
    val paymentMethod: String = "UPI",
    @get:PropertyName("isFullTank")
    @set:PropertyName("isFullTank")
    var isFullTank: Boolean = true,
    val receiptUri: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class ExpenseEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val vehicleId: String = "",
    val title: String = "",
    val category: String = "",
    val amountInr: Long = 0L,
    val exactAmountInr: Double = 0.0,
    val date: String = "",
    val vehicleName: String = "",
    val vendor: String = "",
    val invoiceNumber: String = "",
    val receiptUri: String = "",
    val paymentMethod: String = "",
    val transactionType: String = "EXPENSE", // EXPENSE, INCOME, TRANSFER
    val currencyCode: String = "INR",
    val tags: List<String> = emptyList(),
    val accountName: String = "UPI",
    val toAccountName: String = "",
    val notes: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val effectiveAmountInr: Double
        get() = if (exactAmountInr > 0.0) exactAmountInr else amountInr.toDouble()

    val isExpenseTransaction: Boolean
        get() = transactionType.isBlank() || transactionType.equals("EXPENSE", ignoreCase = true)

    val isIncomeTransaction: Boolean
        get() = transactionType.equals("INCOME", ignoreCase = true)

    val isTransferTransaction: Boolean
        get() = transactionType.equals("TRANSFER", ignoreCase = true)
}

@IgnoreExtraProperties
data class ExpenseBudgetEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val category: String = "ALL",
    val monthlyLimitInr: Double = 0.0,
    val monthKey: String = "ALL",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class ExpenseReportEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val vehicleId: String = "",
    val vehicleLabel: String = "",
    val periodType: String = "",
    val startDate: String = "",
    val endDate: String = "",
    val totalAmountInr: Double = 0.0,
    val fuelCount: Int = 0,
    val expenseCount: Int = 0,
    val fileName: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class DocumentEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val docType: String = "RC",
    val vehicleNumber: String = "",
    val expiryStatus: String = "",
    val imageUri: String = "",
    val vehicleId: String = "",
    val vehicleName: String = "",
    val vehicleType: String = "CAR",
    val docCategory: String = "",
    val customCategory: String = "",
    val documentNumber: String = "",
    val issueDate: String = "",
    val expiryDate: String = "",
    val issuingAuthority: String = "",
    val description: String = "",
    val fileName: String = "",
    val mimeType: String = "",
    val fileExtension: String = "",
    val fileSizeBytes: Long = 0L,
    val localFilePath: String = "",
    val thumbnailBase64: String = "",
    val pageCount: Int = 1,
    val folderId: String = "",
    @get:PropertyName("isFavourite")
    @set:PropertyName("isFavourite")
    var isFavourite: Boolean = false,
    @get:PropertyName("isTrashed")
    @set:PropertyName("isTrashed")
    var isTrashed: Boolean = false,
    val trashedAtIso: String = "",
    val contentHash: String = "",
    val uploadStatus: String = "SAVED",
    val reminderOffsets: List<Int> = listOf(30, 15, 7, 1),
    @get:PropertyName("aiExtracted")
    @set:PropertyName("aiExtracted")
    var aiExtracted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class VaultFolderEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val description: String = "",
    val colorKey: String = "BLUE",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class VaultLogEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val actionType: String = "UPLOAD", // UPLOAD, DOWNLOAD, SHARE, REPLACE, TRASH, RESTORE, EXPORT, REMINDER
    val documentId: String = "",
    val documentTitle: String = "",
    val vehicleNumber: String = "",
    val details: String = "",
    val eventDateIso: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class VaultReminderPrefsEntity(
    @DocumentId val id: String = "preferences",
    val userId: String = "",
    val reminderDays: List<Int> = listOf(30, 15, 7, 1),
    @get:PropertyName("localNotificationsEnabled")
    @set:PropertyName("localNotificationsEnabled")
    var localNotificationsEnabled: Boolean = true,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class MaintenanceEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val vehicleName: String = "",
    val category: String = "",
    val taskTitle: String = "",
    val dueSchedule: String = "",
    val intervalHoursOrKm: String = "",
    val estimatedCostInr: Long = 0L,
    @get:PropertyName("isCompleted")
    @set:PropertyName("isCompleted")
    var isCompleted: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class ServiceBookingEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val bookingType: String = "MOBILE_ENGINEER",
    val providerOrServiceName: String = "",
    val machineOrCategory: String = "",
    val issueSummary: String = "",
    val customerLocation: String = "",
    val urgency: String = "SCHEDULED",
    val status: String = "CONFIRMED",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class BookmarkEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val itemKey: String = "",
    val itemType: String = "MANUAL",
    val title: String = "",
    val subtitle: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@IgnoreExtraProperties
data class VisionScanHistoryEntity(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val technicalName: String = "",
    val commonName: String = "",
    val category: String = "",
    val vehicleType: String = "CAR",
    val scanMode: String = "COMPONENT_INSPECTION",
    val confidence: String = "MEDIUM",
    val severity: String = "CAUTION",
    val languageCode: String = "en",
    val immediateAction: String = "",
    val userNotes: String = "",
    val localImagePath: String = "",
    val thumbnailBase64: String = "",
    val reportPayload: Map<String, Any> = emptyMap(),
    val followUpHistory: List<Map<String, Any>> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

fun sanitizeFirestoreId(rawKey: String): String {
    val cleaned = rawKey.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(100)
    return cleaned.ifBlank { "item_default" }
}
