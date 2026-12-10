package com.techvehicle.app.data.network

enum class ProfessionalType(val label: String) {
    MECHANIC("Mechanic"),
    AUTOMOTIVE_ENGINEER("Automotive Engineer"),
    ELECTRICAL_TECHNICIAN("Electrical Technician"),
    VEHICLE_DIAGNOSTIC_EXPERT("Vehicle Diagnostic Expert"),
    JCB_HEAVY_EQUIPMENT_TECHNICIAN("JCB / Heavy Equipment Technician"),
    EV_TECHNICIAN("EV Technician"),
    AC_TECHNICIAN("AC Technician"),
    DIESEL_ENGINE_SPECIALIST("Diesel Engine Specialist"),
    SERVICE_TECHNICIAN("Service Technician"),
    WORKSHOP_OWNER("Workshop Owner"),
    OTHER("Other");

    companion object {
        fun fromRaw(raw: String?): ProfessionalType =
            entries.firstOrNull { it.name == raw } ?: MECHANIC
    }
}

enum class AvailabilityStatus(val label: String) {
    ONLINE("Online / Available"),
    WORKSHOP_HOURS("Workshop Hours"),
    EMERGENCY_24X7("24x7 Emergency"),
    BUSY("Busy / On Job"),
    OFFLINE("Offline");

    companion object {
        fun fromRaw(raw: String?): AvailabilityStatus =
            entries.firstOrNull { it.name == raw } ?: ONLINE
    }
}

enum class VerificationStatus(val label: String) {
    UNVERIFIED("Unverified"),
    PHONE_VERIFIED("Verified Phone"),
    PROFILE_COMPLETE("Profile Complete"),
    ADDITIONAL_DOCS_PENDING("Additional Docs Pending"),
    ADMIN_REVIEWED("Admin Reviewed");

    companion object {
        fun fromRaw(raw: String?): VerificationStatus =
            entries.firstOrNull { it.name == raw } ?: UNVERIFIED
    }
}

enum class AccountStatus(val label: String) {
    ACTIVE("Active"),
    SUSPENDED("Suspended");

    companion object {
        fun fromRaw(raw: String?): AccountStatus =
            entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class SupportType(val label: String) {
    PHONE_CONSULTATION("Phone Consultation"),
    ONLINE_TECH_SUPPORT("Online Tech Support"),
    WORKSHOP_VISIT("Workshop Visit"),
    ON_SITE_SERVICE("On-Site Service"),
    EMERGENCY_ROADSIDE("Emergency Roadside");

    companion object {
        fun fromRaw(raw: String?): SupportType =
            entries.firstOrNull { it.name == raw } ?: PHONE_CONSULTATION
    }
}

enum class SupportRequestStatus(val label: String) {
    PENDING("Pending"),
    ACCEPTED("Accepted"),
    IN_PROGRESS("In Progress"),
    COMPLETED("Completed"),
    REJECTED("Rejected"),
    CANCELLED("Cancelled");

    val isTerminal: Boolean
        get() = this == COMPLETED || this == REJECTED || this == CANCELLED

    companion object {
        fun fromRaw(raw: String?): SupportRequestStatus =
            entries.firstOrNull { it.name == raw } ?: PENDING
    }
}

enum class ModerationStatus {
    VISIBLE, FLAGGED, HIDDEN;

    companion object {
        fun fromRaw(raw: String?): ModerationStatus =
            entries.firstOrNull { it.name == raw } ?: VISIBLE
    }
}

enum class ReportTargetType {
    PROFESSIONAL, REVIEW;

    companion object {
        fun fromRaw(raw: String?): ReportTargetType =
            entries.firstOrNull { it.name == raw } ?: PROFESSIONAL
    }
}

enum class ReportStatus(val label: String) {
    OPEN("Open"),
    REVIEWED("Reviewed"),
    DISMISSED("Dismissed"),
    ACTION_TAKEN("Action Taken");

    companion object {
        fun fromRaw(raw: String?): ReportStatus =
            entries.firstOrNull { it.name == raw } ?: OPEN
    }
}

enum class NotificationType {
    SUPPORT_REQUEST_NEW,
    SUPPORT_REQUEST_STATUS,
    REVIEW_RECEIVED,
    ACCOUNT_MODERATION;

    companion object {
        fun fromRaw(raw: String?): NotificationType =
            entries.firstOrNull { it.name == raw } ?: SUPPORT_REQUEST_NEW
    }
}

data class SkillGroup(
    val id: String,
    val title: String,
    val skills: List<String>
)

object MechanicNetworkCatalog {
    const val ADMIN_EMAIL = "dsd00786@gmail.com"

    val SERVICE_RADII_KM = listOf(5, 10, 25, 50, 100)

    val VEHICLE_CATEGORIES = listOf(
        "JCB / Construction Equipment",
        "Cars",
        "Trucks",
        "Buses",
        "Bikes",
        "Tractors",
        "Electric Vehicles",
        "Commercial Vehicles",
        "Other Vehicles"
    )

    val VEHICLE_BRANDS = listOf(
        "JCB",
        "Tata Motors",
        "Mahindra",
        "Maruti Suzuki",
        "Hyundai",
        "Kia",
        "Toyota",
        "Honda",
        "MG Motor",
        "Ashok Leyland",
        "Eicher",
        "BharatBenz",
        "Volvo",
        "Caterpillar",
        "Komatsu",
        "John Deere",
        "Escorts Kubota",
        "TVS",
        "Bajaj",
        "Hero",
        "Royal Enfield",
        "Ather",
        "Ola Electric",
        "Other"
    )

    val SKILL_GROUPS = listOf(
        SkillGroup(
            id = "mechanical",
            title = "Mechanical",
            skills = listOf(
                "Engine Repair",
                "Transmission & Gearbox",
                "Hydraulic System",
                "Brake System",
                "Suspension & Steering",
                "Clutch & Axle",
                "Fuel Injection System",
                "Turbocharger",
                "Cooling & Radiator",
                "Diesel Engine Overhaul",
                "Heavy Machinery Hydraulics",
                "Loader & Excavator Repair"
            )
        ),
        SkillGroup(
            id = "electrical_diagnostics",
            title = "Electrical & Diagnostics",
            skills = listOf(
                "ECU Diagnostics",
                "OBD Scanning",
                "Wiring Harness Repair",
                "Sensor Testing",
                "Battery & Alternator",
                "Starter Motor",
                "CAN Bus Troubleshooting",
                "Lighting & Relay Systems",
                "Dashboard Warning Lights",
                "AC Electrical & Compressor",
                "ECM / BCM Programming",
                "Immobilizer & Key Coding",
                "AdBlue / DEF / DPF / SCR Troubleshooting"
            )
        ),
        SkillGroup(
            id = "ev",
            title = "EV",
            skills = listOf(
                "EV High Voltage Battery Diagnostics",
                "Motor & Inverter Diagnostics",
                "Charging System Repair",
                "BMS Diagnostics",
                "Thermal Management",
                "DC-DC Converter Diagnostics"
            )
        ),
        SkillGroup(
            id = "other_services",
            title = "Other Services",
            skills = listOf(
                "Roadside Assistance",
                "Emergency Breakdown Support",
                "On-Site Inspection",
                "Periodic Maintenance",
                "Pre-Purchase Inspection",
                "Spare Parts Consultation",
                "Fleet Maintenance Support",
                "Online Technical Support",
                "Phone Diagnostic Guidance",
                "DTC Code Troubleshooting"
            )
        )
    )

    val ALL_PREDEFINED_SKILLS: List<String> = SKILL_GROUPS.flatMap { it.skills }

    val LANGUAGES_CATALOG = listOf(
        "Hindi",
        "English",
        "Marathi",
        "Gujarati",
        "Tamil",
        "Telugu",
        "Kannada",
        "Malayalam",
        "Bengali",
        "Punjabi",
        "Odia",
        "Urdu"
    )

    val REPORT_REASONS = listOf(
        "Fake or misleading qualifications",
        "Wrong location or unresponsive contact",
        "Abusive or unprofessional behaviour",
        "Overcharging or fraudulent claim",
        "Spam or irrelevant review",
        "Other safety concern"
    )

    fun allBrands(customBrands: List<String>): List<String> {
        val merged = linkedSetOf<String>()
        merged.addAll(VEHICLE_BRANDS.filter { it != "Other" })
        customBrands.map { it.trim() }.filter { it.isNotBlank() }.forEach { merged.add(it) }
        merged.add("Other")
        return merged.toList()
    }

    fun searchGroupedSkills(
        query: String,
        customSkills: List<String> = emptyList()
    ): List<SkillGroup> {
        val q = query.trim().lowercase()
        val baseGroups = SKILL_GROUPS.map { group ->
            val filtered = if (q.isBlank()) {
                group.skills
            } else {
                group.skills.filter { it.lowercase().contains(q) }
            }
            group.copy(skills = filtered)
        }.filter { it.skills.isNotEmpty() }

        val cleanedCustom = customSkills
            .map { it.trim() }
            .filter { it.isNotBlank() && ALL_PREDEFINED_SKILLS.none { p -> p.equals(it, ignoreCase = true) } }
            .distinct()
            .filter { q.isBlank() || it.lowercase().contains(q) }

        return if (cleanedCustom.isNotEmpty()) {
            baseGroups + SkillGroup(id = "custom", title = "Custom Added Skills", skills = cleanedCustom)
        } else {
            baseGroups
        }
    }
}
