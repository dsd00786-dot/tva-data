package com.techvehicle.app.data.model

import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.VehicleEntity
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class VaultVehicleType(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    val shortLabel: String
) {
    CAR("CAR", "Car", "कार", "Car"),
    TWO_WHEELER("TWO_WHEELER", "Two-Wheeler", "दोपहिया वाहन", "2-Wheeler"),
    TRUCK("TRUCK", "Truck", "ट्रक", "Truck"),
    BUS("BUS", "Bus", "बस", "Bus"),
    JCB("JCB", "JCB / Backhoe Loader", "जेसीबी / बैकहो लोडर", "JCB / Equipment"),
    TRACTOR("TRACTOR", "Tractor", "ट्रैक्टर", "Tractor"),
    COMMERCIAL_VEHICLE("COMMERCIAL_VEHICLE", "Commercial Vehicle", "कमर्शियल वाहन", "Commercial"),
    ELECTRIC_VEHICLE("ELECTRIC_VEHICLE", "Electric Vehicle", "इलेक्ट्रिक वाहन (EV)", "EV"),
    OTHER("OTHER", "Other Vehicles", "अन्य वाहन", "Other");

    companion object {
        fun fromId(raw: String): VaultVehicleType {
            val normalized = raw.trim().uppercase()
            return entries.firstOrNull { it.id == normalized }
                ?: when {
                    normalized.contains("JCB") || normalized.contains("BACKHOE") -> JCB
                    normalized.contains("TWO") || normalized.contains("BIKE") -> TWO_WHEELER
                    normalized.contains("TRUCK") -> TRUCK
                    normalized.contains("BUS") -> BUS
                    normalized.contains("TRACTOR") -> TRACTOR
                    normalized.contains("COMMERCIAL") -> COMMERCIAL_VEHICLE
                    normalized.contains("EV") || normalized.contains("ELECTRIC") -> ELECTRIC_VEHICLE
                    normalized.contains("CAR") -> CAR
                    else -> OTHER
                }
        }
    }
}

object VaultCategoryCatalog {
    const val CUSTOM_CATEGORY_LABEL = "Other Custom Category"

    private val carAndEvCategories = listOf(
        "Registration Certificate (RC)",
        "Insurance Policy",
        "Pollution Under Control (PUC / Emission)",
        "Driving Licence",
        "Road Tax Receipt",
        "Fastag / Toll Account Details",
        "Service History & Invoices",
        "Warranty / Extended Warranty",
        "Purchase Invoice",
        "Hypothecation / Loan NOC",
        "Permit (if applicable)",
        "Roadside Assistance Policy",
        "Tyre / Battery Warranty",
        CUSTOM_CATEGORY_LABEL
    )

    private val evSpecificExtra = listOf(
        "EV Charger / HV Battery Safety Certificate"
    )

    private val twoWheelerCategories = listOf(
        "Registration Certificate (RC)",
        "Insurance Policy",
        "PUC Certificate",
        "Driving Licence",
        "Purchase Invoice",
        "Service Records",
        "Battery / Tyre Warranty",
        "Helmet / Safety Compliance (if applicable)",
        "Hypothecation / NOC",
        CUSTOM_CATEGORY_LABEL
    )

    private val commercialCategories = listOf(
        "Registration Certificate (RC)",
        "Insurance Policy",
        "Fitness Certificate",
        "National / State Permit",
        "Goods / Passenger Permit",
        "Pollution Under Control (PUC)",
        "Road Tax / State Tax Receipt",
        "Speed Governor Certificate",
        "Reflective Tape / AIS-140 GPS Certificate",
        "Driver Licence & Verification Docs",
        "Load / Weighment / Calibration Certificate",
        "Service / Repair Invoices",
        "Hypothecation / Finance NOC",
        CUSTOM_CATEGORY_LABEL
    )

    private val jcbConstructionCategories = listOf(
        "Machine Invoice / Ownership Proof",
        "Equipment Insurance",
        "Registration Certificate (if road-registered)",
        "Fitness / Safety Inspection Certificate",
        "PUC / Emission Certificate (Stage IV / Stage V)",
        "Operator Licence / Training Certificate",
        "AMC / Maintenance Contract",
        "Hydraulic / Engine Service Bills",
        "Warranty Documents",
        "Site Deployment Permit / Gate Pass",
        "Finance / Hypothecation Papers",
        CUSTOM_CATEGORY_LABEL
    )

    fun categoriesFor(vehicleType: VaultVehicleType, fuelType: String = ""): List<String> {
        val base = when (vehicleType) {
            VaultVehicleType.CAR -> {
                if (fuelType.equals("ELECTRIC", ignoreCase = true) || fuelType.equals("HYBRID", ignoreCase = true)) {
                    carAndEvCategories.dropLast(1) + evSpecificExtra + CUSTOM_CATEGORY_LABEL
                } else {
                    carAndEvCategories
                }
            }
            VaultVehicleType.ELECTRIC_VEHICLE -> carAndEvCategories.dropLast(1) + evSpecificExtra + CUSTOM_CATEGORY_LABEL
            VaultVehicleType.TWO_WHEELER -> twoWheelerCategories
            VaultVehicleType.TRUCK,
            VaultVehicleType.BUS,
            VaultVehicleType.TRACTOR,
            VaultVehicleType.COMMERCIAL_VEHICLE -> commercialCategories
            VaultVehicleType.JCB -> jcbConstructionCategories
            VaultVehicleType.OTHER -> (carAndEvCategories.dropLast(1) + listOf(
                "Fitness Certificate",
                "AMC / Maintenance Contract",
                "Operator Licence / Permit",
                CUSTOM_CATEGORY_LABEL
            )).distinct()
        }
        return base
    }

    fun toLegacyDocType(category: String, currentLegacy: String = ""): String {
        val norm = category.trim().uppercase()
        return when {
            norm.contains("RC") || norm.contains("REGISTRATION CERTIFICATE") -> "RC"
            norm.contains("INSURANCE") || norm.contains("ROADSIDE ASSISTANCE") -> "INSURANCE"
            norm.contains("PUC") || norm.contains("POLLUTION") || norm.contains("EMISSION") -> "POLLUTION"
            norm.contains("FITNESS") || norm.contains("PERMIT") || norm.contains("WARRANTY") -> "FITNESS_CERT"
            currentLegacy in setOf("RC", "INSURANCE", "POLLUTION", "FITNESS_CERT") -> currentLegacy
            else -> "CUSTOM"
        }
    }

    fun resolveDisplayCategory(doc: DocumentEntity): String {
        if (doc.docCategory.equals(CUSTOM_CATEGORY_LABEL, ignoreCase = true) && doc.customCategory.isNotBlank()) {
            return doc.customCategory.trim()
        }
        if (doc.docCategory.isNotBlank()) return doc.docCategory
        return when (doc.docType.trim().uppercase()) {
            "RC" -> "Registration Certificate (RC)"
            "INSURANCE" -> "Insurance Policy"
            "POLLUTION" -> "Pollution Under Control (PUC / Emission)"
            "FITNESS_CERT" -> "Fitness Certificate"
            else -> doc.docType.ifBlank { "Vehicle Document" }
        }
    }
}

enum class ExpiryReminderTier(
    val id: String,
    val labelEn: String,
    val labelHi: String,
    val isAlertWorthy: Boolean
) {
    EXPIRED("EXPIRED", "Expired", "समाप्त (Expired)", true),
    EXPIRES_TODAY("EXPIRES_TODAY", "Expires Today", "आज समाप्त हो रहा है", true),
    EXPIRES_1_7_DAYS("EXPIRES_1_7_DAYS", "Expires in 1–7 Days", "1–7 दिनों में समाप्त", true),
    EXPIRES_8_15_DAYS("EXPIRES_8_15_DAYS", "Expires in 8–15 Days", "8–15 दिनों में समाप्त", true),
    EXPIRES_16_30_DAYS("EXPIRES_16_30_DAYS", "Expires in 16–30 Days", "16–30 दिनों में समाप्त", true),
    VALID_OVER_30_DAYS("VALID_OVER_30_DAYS", "Active / Valid", "सक्रिय / वैध", false),
    NO_EXPIRY("NO_EXPIRY", "No Expiry Date", "कोई समाप्ति तिथि नहीं", false);

    val isExpiringSoon: Boolean
        get() = this == EXPIRES_TODAY ||
            this == EXPIRES_1_7_DAYS ||
            this == EXPIRES_8_15_DAYS ||
            this == EXPIRES_16_30_DAYS
}

data class DocumentExpiryInfo(
    val parsedExpiryDate: LocalDate?,
    val daysRemaining: Long?,
    val tier: ExpiryReminderTier,
    val badgeText: String,
    val detailText: String
)

object VaultExpiryEngine {
    private val monthYearRegex = Regex(
        """(?i)(jan|january|feb|february|mar|march|apr|april|may|jun|june|jul|july|aug|august|sep|sept|september|oct|october|nov|november|dec|december)\s+(\d{4})"""
    )

    fun parseLocalDate(raw: String): LocalDate? {
        val clean = raw.trim()
        if (clean.isBlank()) return null

        val formatters = listOf(
            DateTimeFormatter.ISO_LOCAL_DATE,
            DateTimeFormatter.ofPattern("dd/MM/yyyy", Locale.US),
            DateTimeFormatter.ofPattern("dd-MM-yyyy", Locale.US),
            DateTimeFormatter.ofPattern("d MMM yyyy", Locale.US),
            DateTimeFormatter.ofPattern("dd MMM yyyy", Locale.US),
            DateTimeFormatter.ofPattern("yyyy/MM/dd", Locale.US)
        )
        for (fmt in formatters) {
            try {
                return LocalDate.parse(clean.take(16).trim(), fmt)
            } catch (_: DateTimeParseException) {
            }
        }

        // Support legacy strings like "Valid until Aug 2027"
        val match = monthYearRegex.find(clean)
        if (match != null) {
            val monthStr = match.groupValues[1].take(3).lowercase(Locale.US)
            val yearInt = match.groupValues[2].toIntOrNull()
            val monthNum = when (monthStr) {
                "jan" -> 1
                "feb" -> 2
                "mar" -> 3
                "apr" -> 4
                "may" -> 5
                "jun" -> 6
                "jul" -> 7
                "aug" -> 8
                "sep" -> 9
                "oct" -> 10
                "nov" -> 11
                "dec" -> 12
                else -> null
            }
            if (monthNum != null && yearInt != null) {
                return YearMonth.of(yearInt, monthNum).atEndOfMonth()
            }
        }
        return null
    }

    fun evaluate(doc: DocumentEntity, today: LocalDate = LocalDate.now()): DocumentExpiryInfo {
        val parsed = parseLocalDate(doc.expiryDate) ?: parseLocalDate(doc.expiryStatus)
        if (parsed == null) {
            val statusLower = doc.expiryStatus.trim().lowercase(Locale.US)
            return when {
                statusLower.contains("expired") -> DocumentExpiryInfo(
                    parsedExpiryDate = null,
                    daysRemaining = -1L,
                    tier = ExpiryReminderTier.EXPIRED,
                    badgeText = "Expired",
                    detailText = doc.expiryStatus.ifBlank { "Document expired" }
                )
                statusLower.contains("today") -> DocumentExpiryInfo(
                    parsedExpiryDate = today,
                    daysRemaining = 0L,
                    tier = ExpiryReminderTier.EXPIRES_TODAY,
                    badgeText = "Expires Today",
                    detailText = doc.expiryStatus.ifBlank { "Expires today" }
                )
                statusLower.contains("expir") || statusLower.contains("due") -> DocumentExpiryInfo(
                    parsedExpiryDate = null,
                    daysRemaining = 14L,
                    tier = ExpiryReminderTier.EXPIRES_8_15_DAYS,
                    badgeText = "Expiring Soon",
                    detailText = doc.expiryStatus
                )
                else -> DocumentExpiryInfo(
                    parsedExpiryDate = null,
                    daysRemaining = null,
                    tier = ExpiryReminderTier.NO_EXPIRY,
                    badgeText = if (doc.expiryStatus.isNotBlank()) doc.expiryStatus else "No Expiry Date",
                    detailText = if (doc.expiryStatus.isNotBlank()) doc.expiryStatus else "Permanent / No Expiry Date"
                )
            }
        }

        val days = ChronoUnit.DAYS.between(today, parsed)
        val tier = when {
            days < 0L -> ExpiryReminderTier.EXPIRED
            days == 0L -> ExpiryReminderTier.EXPIRES_TODAY
            days <= 7L -> ExpiryReminderTier.EXPIRES_1_7_DAYS
            days <= 15L -> ExpiryReminderTier.EXPIRES_8_15_DAYS
            days <= 30L -> ExpiryReminderTier.EXPIRES_16_30_DAYS
            else -> ExpiryReminderTier.VALID_OVER_30_DAYS
        }
        val badgeText = when {
            days < -1L -> "Expired ${-days}d ago"
            days == -1L -> "Expired 1d ago"
            days == 0L -> "Expires Today"
            days == 1L -> "Expires Tomorrow"
            days <= 30L -> "Expires in ${days}d"
            else -> "Valid • ${days}d left"
        }
        val detailText = when {
            days < 0L -> "Expired on $parsed (${-days} days overdue)"
            days == 0L -> "Expires today ($parsed)"
            days == 1L -> "Expires tomorrow ($parsed)"
            else -> "Valid until $parsed ($days days remaining)"
        }
        return DocumentExpiryInfo(
            parsedExpiryDate = parsed,
            daysRemaining = days,
            tier = tier,
            badgeText = badgeText,
            detailText = detailText
        )
    }

    fun formatExpiryStatusSummary(expiryDateIso: String, fallbackNote: String = "Active"): String {
        val date = parseLocalDate(expiryDateIso) ?: return fallbackNote.ifBlank { "No Expiry Date" }
        val days = ChronoUnit.DAYS.between(LocalDate.now(), date)
        return when {
            days < 0L -> "Expired on $date"
            days == 0L -> "Expires today ($date)"
            days <= 30L -> "Expiring on $date ($days days left)"
            else -> "Valid until $date"
        }
    }

    fun buildReminderAlerts(
        documents: List<DocumentEntity>,
        reminderDaysThreshold: List<Int> = listOf(30, 15, 7, 1),
        today: LocalDate = LocalDate.now()
    ): List<VaultReminderAlert> {
        val maxWindow = (reminderDaysThreshold.maxOrNull() ?: 30).toLong()
        return documents
            .filter { !it.isTrashed }
            .mapNotNull { doc ->
                val info = evaluate(doc, today)
                val days = info.daysRemaining
                val matchesThreshold = when {
                    info.tier == ExpiryReminderTier.EXPIRED -> true
                    info.tier == ExpiryReminderTier.EXPIRES_TODAY -> true
                    days != null && days in 1L..maxWindow -> {
                        val effectiveOffsets = doc.reminderOffsets.ifEmpty { reminderDaysThreshold }
                        val ceiling = (effectiveOffsets.maxOrNull() ?: 30).toLong()
                        days <= ceiling
                    }
                    else -> false
                }
                if (matchesThreshold) {
                    VaultReminderAlert(
                        document = doc,
                        expiryInfo = info
                    )
                } else {
                    null
                }
            }
            .sortedBy { it.expiryInfo.daysRemaining ?: Long.MAX_VALUE }
    }
}

data class VaultReminderAlert(
    val document: DocumentEntity,
    val expiryInfo: DocumentExpiryInfo
)

enum class VaultSection(
    val id: String,
    val labelEn: String,
    val labelHi: String
) {
    ALL("ALL", "All Documents", "सभी दस्तावेज़"),
    VEHICLES("VEHICLES", "My Vehicles", "मेरे वाहन"),
    EXPIRING_SOON("EXPIRING_SOON", "Expiring Soon", "जल्द समाप्त"),
    EXPIRED("EXPIRED", "Expired", "समाप्त"),
    RECENTLY_ADDED("RECENTLY_ADDED", "Recently Added", "हाल ही में जोड़े"),
    FAVOURITES("FAVOURITES", "Favourites", "पसंदीदा"),
    CUSTOM_FOLDERS("CUSTOM_FOLDERS", "Custom Folders", "कस्टम फ़ोल्डर"),
    TRASH("TRASH", "Trash", "ट्रैश (Trash)")
}

enum class VaultValidityFilter(val id: String, val labelEn: String) {
    ALL("ALL", "All Status"),
    VALID("VALID", "Valid / Active"),
    EXPIRING_SOON("EXPIRING_SOON", "Expiring Soon"),
    EXPIRED("EXPIRED", "Expired"),
    NO_EXPIRY("NO_EXPIRY", "No Expiry")
}

enum class VaultFileTypeFilter(val id: String, val labelEn: String) {
    ALL("ALL", "All Files"),
    PDF("PDF", "PDF"),
    IMAGE("IMAGE", "Image"),
    OTHER("OTHER", "Other")
}

enum class VaultSortOrder(val id: String, val labelEn: String) {
    NEWEST_FIRST("NEWEST_FIRST", "Newest Uploaded"),
    OLDEST_FIRST("OLDEST_FIRST", "Oldest First"),
    EXPIRY_SOONEST("EXPIRY_SOONEST", "Expiry Soonest"),
    NAME_ASC("NAME_ASC", "Name A–Z"),
    NAME_DESC("NAME_DESC", "Name Z–A"),
    SIZE_DESC("SIZE_DESC", "Largest File")
}

data class VaultSearchFilterState(
    val query: String = "",
    val section: VaultSection = VaultSection.ALL,
    val selectedVehicleId: String? = null,
    val selectedCategory: String? = null,
    val validityFilter: VaultValidityFilter = VaultValidityFilter.ALL,
    val fileTypeFilter: VaultFileTypeFilter = VaultFileTypeFilter.ALL,
    val selectedFolderId: String? = null,
    val dateFromIso: String = "",
    val dateToIso: String = "",
    val sortOrder: VaultSortOrder = VaultSortOrder.NEWEST_FIRST
)

data class VaultDashboardMetrics(
    val totalVehicles: Int,
    val totalDocuments: Int,
    val activeValidDocuments: Int,
    val expiringSoonDocuments: Int,
    val expiredDocuments: Int,
    val recentlyAddedDocuments: Int,
    val trashedDocuments: Int,
    val totalStorageBytes: Long
)

data class VaultAiExtractedMetadata(
    val documentType: String = "",
    val vehicleRegistrationNumber: String = "",
    val issueDate: String = "",
    val expiryDate: String = "",
    val issuingAuthority: String = "",
    val vehicleMakeModel: String = "",
    val confidenceNote: String = ""
)

sealed interface VaultAiExtractionState {
    data object Idle : VaultAiExtractionState
    data class Extracting(val message: String) : VaultAiExtractionState
    data class ReviewReady(val extracted: VaultAiExtractedMetadata) : VaultAiExtractionState
    data class Error(
        val message: String,
        val troubleshootingHint: String = "",
        val isAppCheckError: Boolean = false
    ) : VaultAiExtractionState
}

sealed interface VaultUploadState {
    data object Idle : VaultUploadState
    data class InProgress(val progress: Float, val statusLabel: String) : VaultUploadState
    data class Success(val message: String, val documentId: String = "") : VaultUploadState
    data class Failed(val message: String, val canRetry: Boolean = true) : VaultUploadState
}

object VaultSearchEngine {
    const val TRASH_RETENTION_DAYS = 30
    const val MAX_UPLOAD_SIZE_BYTES = 20L * 1024L * 1024L // 20 MB

    fun computeMetrics(
        vehicles: List<VehicleEntity>,
        documents: List<DocumentEntity>,
        today: LocalDate = LocalDate.now()
    ): VaultDashboardMetrics {
        val activeDocs = documents.filter { !it.isTrashed }
        val trashedCount = documents.count { it.isTrashed }
        var validCount = 0
        var expiringCount = 0
        var expiredCount = 0
        var recentCount = 0
        var totalBytes = 0L

        activeDocs.forEach { doc ->
            totalBytes += doc.fileSizeBytes.coerceAtLeast(0L)
            val info = VaultExpiryEngine.evaluate(doc, today)
            when {
                info.tier == ExpiryReminderTier.EXPIRED -> expiredCount++
                info.tier.isExpiringSoon -> expiringCount++
                else -> validCount++
            }
            if (isRecentlyAdded(doc, today)) {
                recentCount++
            }
        }

        val uniqueVehicleNumbers = activeDocs
            .map { it.vehicleNumber.trim().uppercase(Locale.US) }
            .filter { it.isNotBlank() }
            .toSet()
        val effectiveVehiclesCount = maxOf(vehicles.size, uniqueVehicleNumbers.size)

        return VaultDashboardMetrics(
            totalVehicles = effectiveVehiclesCount,
            totalDocuments = activeDocs.size,
            activeValidDocuments = validCount,
            expiringSoonDocuments = expiringCount,
            expiredDocuments = expiredCount,
            recentlyAddedDocuments = recentCount,
            trashedDocuments = trashedCount,
            totalStorageBytes = totalBytes
        )
    }

    fun isRecentlyAdded(doc: DocumentEntity, today: LocalDate = LocalDate.now()): Boolean {
        val created = doc.createdAt?.toDate()?.toInstant() ?: return true
        val createdDate = created.atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        return ChronoUnit.DAYS.between(createdDate, today) <= 14L
    }

    fun inferFileKind(doc: DocumentEntity): VaultFileTypeFilter {
        val mime = doc.mimeType.lowercase(Locale.US)
        val ext = doc.fileExtension.lowercase(Locale.US)
        val name = (doc.fileName + " " + doc.localFilePath + " " + doc.imageUri).lowercase(Locale.US)
        return when {
            mime == "application/pdf" || ext == "pdf" || name.endsWith(".pdf") -> VaultFileTypeFilter.PDF
            mime.startsWith("image/") || ext in setOf("jpg", "jpeg", "png", "webp", "heic") ||
                (doc.imageUri.isNotBlank() && ext.isBlank()) -> VaultFileTypeFilter.IMAGE
            doc.localFilePath.isNotBlank() || doc.imageUri.isNotBlank() -> VaultFileTypeFilter.OTHER
            else -> VaultFileTypeFilter.OTHER
        }
    }

    fun filterAndSort(
        documents: List<DocumentEntity>,
        filter: VaultSearchFilterState,
        today: LocalDate = LocalDate.now()
    ): List<DocumentEntity> {
        val normalizedQuery = filter.query.trim().lowercase(Locale.US)
        val fromDate = VaultExpiryEngine.parseLocalDate(filter.dateFromIso)
        val toDate = VaultExpiryEngine.parseLocalDate(filter.dateToIso)

        val baseList = documents.filter { doc ->
            // Section gate
            val sectionMatch = when (filter.section) {
                VaultSection.TRASH -> doc.isTrashed
                VaultSection.EXPIRED -> !doc.isTrashed && VaultExpiryEngine.evaluate(doc, today).tier == ExpiryReminderTier.EXPIRED
                VaultSection.EXPIRING_SOON -> !doc.isTrashed && VaultExpiryEngine.evaluate(doc, today).tier.isExpiringSoon
                VaultSection.RECENTLY_ADDED -> !doc.isTrashed && isRecentlyAdded(doc, today)
                VaultSection.FAVOURITES -> !doc.isTrashed && doc.isFavourite
                VaultSection.CUSTOM_FOLDERS -> !doc.isTrashed && (filter.selectedFolderId == null || doc.folderId == filter.selectedFolderId)
                VaultSection.ALL, VaultSection.VEHICLES -> !doc.isTrashed
            }
            if (!sectionMatch) return@filter false

            // Vehicle filter
            if (!filter.selectedVehicleId.isNullOrBlank()) {
                val selectedVeh = filter.selectedVehicleId.trim()
                val matchesVehId = doc.vehicleId == selectedVeh ||
                    doc.vehicleNumber.equals(selectedVeh, ignoreCase = true)
                if (!matchesVehId) return@filter false
            }

            // Folder filter
            if (!filter.selectedFolderId.isNullOrBlank() && filter.section != VaultSection.CUSTOM_FOLDERS) {
                if (doc.folderId != filter.selectedFolderId) return@filter false
            }

            // Category filter
            if (!filter.selectedCategory.isNullOrBlank()) {
                val resolvedCat = VaultCategoryCatalog.resolveDisplayCategory(doc)
                val catMatches = resolvedCat.equals(filter.selectedCategory, ignoreCase = true) ||
                    doc.docCategory.equals(filter.selectedCategory, ignoreCase = true) ||
                    doc.docType.equals(filter.selectedCategory, ignoreCase = true)
                if (!catMatches) return@filter false
            }

            // Validity status filter
            val expiryInfo = VaultExpiryEngine.evaluate(doc, today)
            val validityMatches = when (filter.validityFilter) {
                VaultValidityFilter.ALL -> true
                VaultValidityFilter.VALID -> expiryInfo.tier == ExpiryReminderTier.VALID_OVER_30_DAYS || expiryInfo.tier == ExpiryReminderTier.NO_EXPIRY
                VaultValidityFilter.EXPIRING_SOON -> expiryInfo.tier.isExpiringSoon
                VaultValidityFilter.EXPIRED -> expiryInfo.tier == ExpiryReminderTier.EXPIRED
                VaultValidityFilter.NO_EXPIRY -> expiryInfo.tier == ExpiryReminderTier.NO_EXPIRY
            }
            if (!validityMatches) return@filter false

            // File type filter
            val fileTypeMatches = when (filter.fileTypeFilter) {
                VaultFileTypeFilter.ALL -> true
                else -> inferFileKind(doc) == filter.fileTypeFilter
            }
            if (!fileTypeMatches) return@filter false

            // Custom Date Range filter (checks expiryDate or issueDate)
            if (fromDate != null || toDate != null) {
                val targetDate = expiryInfo.parsedExpiryDate ?: VaultExpiryEngine.parseLocalDate(doc.issueDate)
                if (targetDate == null) return@filter false
                if (fromDate != null && targetDate.isBefore(fromDate)) return@filter false
                if (toDate != null && targetDate.isAfter(toDate)) return@filter false
            }

            // Search query across vehicle reg, vehicle name, doc name, doc category, doc number, authority
            if (normalizedQuery.isNotEmpty()) {
                val searchable = listOf(
                    doc.title,
                    doc.vehicleNumber,
                    doc.vehicleName,
                    doc.docType,
                    doc.docCategory,
                    doc.customCategory,
                    VaultCategoryCatalog.resolveDisplayCategory(doc),
                    doc.documentNumber,
                    doc.issuingAuthority,
                    doc.description,
                    doc.fileName
                ).joinToString(" ").lowercase(Locale.US)
                if (!searchable.contains(normalizedQuery)) return@filter false
            }

            true
        }

        return when (filter.sortOrder) {
            VaultSortOrder.NEWEST_FIRST -> baseList.sortedByDescending {
                it.updatedAt?.seconds ?: it.createdAt?.seconds ?: 0L
            }
            VaultSortOrder.OLDEST_FIRST -> baseList.sortedBy {
                it.createdAt?.seconds ?: Long.MAX_VALUE
            }
            VaultSortOrder.EXPIRY_SOONEST -> baseList.sortedBy { doc ->
                VaultExpiryEngine.evaluate(doc, today).daysRemaining ?: Long.MAX_VALUE
            }
            VaultSortOrder.NAME_ASC -> baseList.sortedBy { it.title.lowercase(Locale.US) }
            VaultSortOrder.NAME_DESC -> baseList.sortedByDescending { it.title.lowercase(Locale.US) }
            VaultSortOrder.SIZE_DESC -> baseList.sortedByDescending { it.fileSizeBytes }
        }
    }

    fun formatBytes(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format(Locale.US, "%.2f MB", mb)
            else -> String.format(Locale.US, "%.0f KB", kotlin.math.max(1.0, kb))
        }
    }
}
