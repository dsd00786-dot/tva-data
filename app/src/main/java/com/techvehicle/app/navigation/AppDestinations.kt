package com.techvehicle.app.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

@Serializable
data class DiagnosticsRoute(
    val initialDomain: String = "ALL", // "ALL", "CAR", "EV", "JCB", "COMMERCIAL"
    val initialMode: String = "DASHBOARD", // "DASHBOARD", "DTC", "WIZARD", "RECORDS"
    val initialDtcCode: String = ""
)

@Serializable
data class SparePartsRoute(
    val initialCategory: String = "ALL",
    val initialQuery: String = ""
)

@Serializable
data class ServicesRoute(
    val initialTab: String = "ENGINEERS", // "ENGINEERS" or "HOME_REPAIRS"
    val prefillIssue: String = "",
    val initialProviderFilter: String = "ALL" // "ALL", "MECHANIC", "GARAGE", "SPARE_PARTS"
)

@Serializable
data class GarageVaultRoute(
    val initialSection: String = "DOCUMENTS" // "DOCUMENTS", "MAINTENANCE", "EXPENSES"
)

@Serializable
data object PhotoScannerRoute

@Serializable
data object ManualsLibraryRoute

@Serializable
data object VideoLibraryRoute

@Serializable
data object EngineerOnboardingRoute

@Serializable
data object AnalyticsTrendsRoute

@Serializable
data object WarningLightsRoute

@Serializable
data object VehicleExpenseRoute

@Serializable
data class VehicleKnowledgeRoute(
    val initialCategory: String = "JCB",
    val initialFolder: String = "DTC",
    val initialBrandId: String = "",
    val initialQuery: String = ""
)

@Serializable
data class ManufacturerHubRoute(
    val initialBrandId: String = ""
)

@Serializable
data class GlobalKnowledgeSearchRoute(
    val initialQuery: String = "",
    val initialCategory: String = "ALL"
)

@Serializable
data object KnowledgeAdminRoute

@Serializable
data object VehicleDashboardRoute

@Serializable
data class ProfessionalProfileRoute(
    val professionalId: String
)

@Serializable
data class SupportRequestsRoute(
    val initialProfessionalId: String = ""
)

@Serializable
data object NetworkAdminRoute

@Serializable
data class EvCarAnalyzerRoute(
    val initialTab: String = "CONNECTORS",
    val initialQuery: String = ""
)

@Serializable
data object CarServiceRoute

@Serializable
data object JcbServiceRoute

@Serializable
data object BikeServiceRoute

@Serializable
data object UserAccountRoute

@Serializable
data class PartsServiceGuideRoute(
    val initialVehicleType: String = "CAR"
)

@Serializable
data object VehicleSensorCatalogRoute

@Serializable
data class VehicleSensorCategoryRoute(
    val categoryId: String = "ALL"
)

@Serializable
data class VehicleSensorDetailRoute(
    val sensorId: String
)

@Serializable
data object OfflineSyncRoute

@Serializable
data object Vehicle3dDisassemblyRoute

@Serializable
data object TechnicalLibraryRoute

@Serializable
data object ReportExportRoute

@Serializable
data object RepairEstimateRoute

@Serializable
data object ServiceBookingRoute







