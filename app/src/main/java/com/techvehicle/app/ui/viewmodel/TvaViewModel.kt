package com.techvehicle.app.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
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
import com.techvehicle.app.data.catalog.DtcTranslationResult
import com.techvehicle.app.data.catalog.MarketplaceAndLibraryData
import com.techvehicle.app.data.firebase.AppCheckTokenException
import com.techvehicle.app.data.firebase.FirebaseAiConfig
import com.techvehicle.app.data.firebase.classifyFirebaseAiError
import com.techvehicle.app.data.model.AiVisionStructuredReport
import com.techvehicle.app.data.model.DtcRecord
import com.techvehicle.app.data.model.DtcTranslationUiState
import com.techvehicle.app.data.model.EngineFocusSystem
import com.techvehicle.app.data.model.FieldEngineer
import com.techvehicle.app.data.model.GeminiWorkshopExplanation
import com.techvehicle.app.data.model.MapsLookupState
import com.techvehicle.app.data.model.NearbyServiceProvider
import com.techvehicle.app.data.model.PhotoAnalysisResult
import com.techvehicle.app.data.model.PhotoPresetComponent
import com.techvehicle.app.data.model.ScanVehicleType
import com.techvehicle.app.data.model.VaultAiExtractionState
import com.techvehicle.app.data.model.VaultDashboardMetrics
import com.techvehicle.app.data.model.VaultExpiryEngine
import com.techvehicle.app.data.model.VaultReminderAlert
import com.techvehicle.app.data.model.VaultSearchEngine
import com.techvehicle.app.data.model.VaultSearchFilterState
import com.techvehicle.app.data.model.VaultUploadState
import com.techvehicle.app.data.model.VisionAnalysisUiState
import com.techvehicle.app.data.model.VisionFollowUpTurn
import com.techvehicle.app.data.model.VisionScanMode
import com.techvehicle.app.data.model.VisionScanStage
import com.techvehicle.app.data.repository.TvaRepository
import com.techvehicle.app.data.vault.VaultFileManager
import com.techvehicle.app.data.vision.VisionCatalogMatcher
import com.techvehicle.app.data.vision.VisionHistoryMapper
import com.techvehicle.app.data.vision.VisionImageUtils
import com.techvehicle.app.data.vision.VisionLocalHistoryStore
import com.techvehicle.app.location.LiveLocationService
import com.techvehicle.app.location.LiveLocationState
import com.techvehicle.app.location.LocationPermissionStatus
import com.techvehicle.app.location.UserGeoLocation
import com.techvehicle.app.data.knowledge.AdminImportDraftBundle
import com.techvehicle.app.data.knowledge.AdminImportEntityType
import com.techvehicle.app.data.knowledge.AiDiagnosticUiState
import com.techvehicle.app.data.knowledge.BulkCommitSummary
import com.techvehicle.app.data.knowledge.EnrichedDtcEntry
import com.techvehicle.app.data.knowledge.EnrichedSparePart
import com.techvehicle.app.data.knowledge.GlobalSearchFilters
import com.techvehicle.app.data.knowledge.GlobalSearchResultBundle
import com.techvehicle.app.data.knowledge.KnowledgeSnapshot
import com.techvehicle.app.data.knowledge.ManufacturerBrand
import com.techvehicle.app.data.knowledge.TechnicalDrawingItem
import com.techvehicle.app.data.knowledge.VehicleCategoryType
import com.techvehicle.app.data.knowledge.VehicleKnowledgeAiService
import com.techvehicle.app.data.knowledge.VehicleKnowledgeImportExport
import com.techvehicle.app.data.knowledge.VehicleKnowledgeRepository
import com.techvehicle.app.data.knowledge.VehicleModelSpec
import com.techvehicle.app.data.knowledge.VehicleWarningSymbol
import com.techvehicle.app.network.FirebaseAiWorkshopService
import com.techvehicle.app.ui.theme.SupportedLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import java.util.UUID

sealed interface AiLoadState<out T> {
    data object Idle : AiLoadState<Nothing>
    data object Loading : AiLoadState<Nothing>
    data class Success<T>(val data: T) : AiLoadState<T>
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

class TvaViewModel(
    private val repository: TvaRepository,
    private val currentUserId: String,
    userDisplayName: String = "",
    private val isGuestMode: Boolean = currentUserId.isBlank() || currentUserId == GUEST_USER_ID,
    private val localVisionHistoryStore: VisionLocalHistoryStore? = null,
    private val knowledgeRepository: VehicleKnowledgeRepository = VehicleKnowledgeRepository(),
    private val knowledgeAiService: VehicleKnowledgeAiService = VehicleKnowledgeAiService()
) : ViewModel() {

    val knowledgeSnapshot: StateFlow<KnowledgeSnapshot> = knowledgeRepository.snapshot
    private val _knowledgeAiState = MutableStateFlow<AiDiagnosticUiState>(AiDiagnosticUiState.Idle)
    val knowledgeAiState: StateFlow<AiDiagnosticUiState> = _knowledgeAiState.asStateFlow()

    private val _syncError = MutableStateFlow<String?>(null)
    val syncError: StateFlow<String?> = _syncError.asStateFlow()

    private val guestRepairOrders = MutableStateFlow<List<RepairOrderEntity>>(emptyList())
    private val guestExpenses = MutableStateFlow(defaultGuestExpenses())
    private val guestVehicles = MutableStateFlow<List<VehicleEntity>>(emptyList())
    private val guestFuelEntries = MutableStateFlow<List<FuelEntryEntity>>(emptyList())
    private val guestExpenseReports = MutableStateFlow<List<ExpenseReportEntity>>(emptyList())
    private val guestExpenseBudgets = MutableStateFlow<List<ExpenseBudgetEntity>>(emptyList())
    private val _customTransactionCategories = MutableStateFlow<List<String>>(emptyList())
    val customTransactionCategories: StateFlow<List<String>> = _customTransactionCategories.asStateFlow()
    private val guestDocuments = MutableStateFlow(defaultGuestDocuments())
    private val guestVaultFolders = MutableStateFlow<List<VaultFolderEntity>>(emptyList())
    private val guestVaultLogs = MutableStateFlow<List<VaultLogEntity>>(emptyList())
    private val guestVaultReminderPrefs = MutableStateFlow(
        VaultReminderPrefsEntity(userId = GUEST_USER_ID, reminderDays = listOf(30, 15, 7, 1), localNotificationsEnabled = true)
    )
    private val guestMaintenanceLogs = MutableStateFlow(defaultGuestMaintenanceLogs())
    private val guestBookings = MutableStateFlow<List<ServiceBookingEntity>>(emptyList())
    private val guestBookmarks = MutableStateFlow<List<BookmarkEntity>>(emptyList())
    private val guestVisionScans = MutableStateFlow(
        if (isGuestMode) localVisionHistoryStore?.loadAll().orEmpty() else emptyList()
    )
    private val guestUserProfile = MutableStateFlow(defaultGuestProfile(userDisplayName))

    val repairOrdersState: StateFlow<UiState<List<RepairOrderEntity>>> =
        if (isGuestMode) {
            guestRepairOrders
                .map<List<RepairOrderEntity>, UiState<List<RepairOrderEntity>>> { UiState.Success(it) }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Success(guestRepairOrders.value))
        } else {
            repository.observeRepairOrders(currentUserId)
                .map<List<RepairOrderEntity>, UiState<List<RepairOrderEntity>>> { UiState.Success(it) }
                .catch { error ->
                    Log.w(TAG, "Error observing repair orders", error)
                    _syncError.value = error.localizedMessage ?: "Failed to sync repair orders"
                    emit(UiState.Error(error.message ?: "Failed to observe repair orders"))
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)
        }

    val repairOrders: StateFlow<List<RepairOrderEntity>> =
        repairOrdersState
            .map { (it as? UiState.Success)?.data ?: emptyList() }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    val expenses: StateFlow<List<ExpenseEntity>> =
        if (isGuestMode) {
            guestExpenses.asStateFlow()
        } else {
            repository.observeExpenses(currentUserId)
                .catch { error ->
                    Log.w(TAG, "Error observing expenses", error)
                    _syncError.value = error.localizedMessage ?: "Failed to sync fleet expenses"
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val vehicles: StateFlow<List<VehicleEntity>> =
        if (isGuestMode) {
            guestVehicles.asStateFlow()
        } else {
            repository.observeVehicles(currentUserId)
                .catch { error ->
                    Log.w(TAG, "Error observing vehicles", error)
                    _syncError.value = error.localizedMessage ?: "Failed to sync vehicle profiles"
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val fuelEntries: StateFlow<List<FuelEntryEntity>> =
        if (isGuestMode) {
            guestFuelEntries.asStateFlow()
        } else {
            repository.observeFuelEntries(currentUserId)
                .catch { error ->
                    Log.w(TAG, "Error observing fuel entries", error)
                    _syncError.value = error.localizedMessage ?: "Failed to sync fuel logs"
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val expenseReports: StateFlow<List<ExpenseReportEntity>> =
        if (isGuestMode) {
            guestExpenseReports.asStateFlow()
        } else {
            repository.observeExpenseReports(currentUserId)
                .catch { error ->
                    Log.w(TAG, "Error observing expense reports", error)
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val expenseBudgets: StateFlow<List<ExpenseBudgetEntity>> =
        if (isGuestMode) {
            guestExpenseBudgets.asStateFlow()
        } else {
            repository.observeExpenseBudgets(currentUserId)
                .catch { error ->
                    Log.w(TAG, "Error observing expense budgets", error)
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val documents: StateFlow<List<DocumentEntity>> =
        if (isGuestMode) {
            guestDocuments.asStateFlow()
        } else {
            repository.observeDocuments(currentUserId)
                .catch { error ->
                    Log.w(TAG, "Error observing documents", error)
                    _syncError.value = error.localizedMessage ?: "Failed to sync vehicle documents"
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val vaultFolders: StateFlow<List<VaultFolderEntity>> =
        if (isGuestMode) {
            guestVaultFolders.asStateFlow()
        } else {
            repository.observeVaultFolders(currentUserId)
                .catch { error ->
                    Log.w(TAG, "Error observing vault folders", error)
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val vaultLogs: StateFlow<List<VaultLogEntity>> =
        if (isGuestMode) {
            guestVaultLogs.asStateFlow()
        } else {
            repository.observeVaultLogs(currentUserId)
                .catch { error ->
                    Log.w(TAG, "Error observing vault logs", error)
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val vaultReminderPrefs: StateFlow<VaultReminderPrefsEntity> =
        if (isGuestMode) {
            guestVaultReminderPrefs.asStateFlow()
        } else {
            repository.observeVaultReminderPrefs(currentUserId)
                .map { it ?: VaultReminderPrefsEntity(userId = currentUserId) }
                .catch { error ->
                    Log.w(TAG, "Error observing vault reminder preferences", error)
                    emit(VaultReminderPrefsEntity(userId = currentUserId))
                }
                .stateIn(
                    viewModelScope,
                    SharingStarted.WhileSubscribed(5000L),
                    VaultReminderPrefsEntity(userId = currentUserId)
                )
        }

    val maintenanceLogs: StateFlow<List<MaintenanceEntity>> =
        if (isGuestMode) {
            guestMaintenanceLogs.asStateFlow()
        } else {
            repository.observeMaintenanceLogs(currentUserId)
                .catch { error ->
                    Log.w(TAG, "Error observing maintenance logs", error)
                    _syncError.value = error.localizedMessage ?: "Failed to sync maintenance schedule"
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val serviceBookings: StateFlow<List<ServiceBookingEntity>> =
        if (isGuestMode) {
            guestBookings.asStateFlow()
        } else {
            repository.observeBookings(currentUserId)
                .catch { error ->
                    Log.w(TAG, "Error observing bookings", error)
                    _syncError.value = error.localizedMessage ?: "Failed to sync service bookings"
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val bookmarks: StateFlow<List<BookmarkEntity>> =
        if (isGuestMode) {
            guestBookmarks.asStateFlow()
        } else {
            repository.observeBookmarks(currentUserId)
                .catch { error ->
                    Log.w(TAG, "Error observing bookmarks", error)
                    _syncError.value = error.localizedMessage ?: "Failed to sync bookmarks"
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val visionScanHistory: StateFlow<List<VisionScanHistoryEntity>> =
        if (isGuestMode) {
            guestVisionScans.asStateFlow()
        } else {
            repository.observeVisionScans(currentUserId)
                .catch { error ->
                    Log.w(TAG, "Error observing vision scan history", error)
                    _syncError.value = error.localizedMessage ?: "Failed to sync vision scan history"
                    emit(emptyList())
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())
        }

    val userProfile: StateFlow<UserProfileEntity?> =
        if (isGuestMode) {
            guestUserProfile.asStateFlow()
        } else {
            repository.observeUserProfile(currentUserId)
                .catch { error ->
                    Log.w(TAG, "Error observing user profile", error)
                    emit(null)
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), null)
        }

    val selectedLocationHub: StateFlow<String> =
        if (isGuestMode) {
            guestUserProfile
                .map { it.selectedHub.ifBlank { DEFAULT_HUB } }
                .stateIn(viewModelScope, SharingStarted.Eagerly, DEFAULT_HUB)
        } else {
            repository.observeUserProfile(currentUserId)
                .map { it?.selectedHub?.ifBlank { DEFAULT_HUB } ?: DEFAULT_HUB }
                .catch { error ->
                    Log.w(TAG, "Error observing user profile", error)
                    emit(DEFAULT_HUB)
                }
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), DEFAULT_HUB)
        }

    private val _liveLocationState = MutableStateFlow(LiveLocationState())
    val liveLocationState: StateFlow<LiveLocationState> = _liveLocationState.asStateFlow()

    private val _manualHubOverride = MutableStateFlow(false)
    private var lastSyncedHub: String = DEFAULT_HUB

    private val _activeLocationLabel = MutableStateFlow(DEFAULT_HUB)
    val activeLocationLabel: StateFlow<String> = _activeLocationLabel.asStateFlow()

    private val _activeCoordinates = MutableStateFlow(hubCoordinatesPair(DEFAULT_HUB))
    val activeCoordinates: StateFlow<Pair<Double, Double>> = _activeCoordinates.asStateFlow()

    private val _nearbyEngineers = MutableStateFlow(
        MarketplaceAndLibraryData.sortedEngineersForLocation(19.0760, 72.8777)
    )
    val nearbyEngineers: StateFlow<List<FieldEngineer>> = _nearbyEngineers.asStateFlow()

    private val _nearbyProviders = MutableStateFlow(
        MarketplaceAndLibraryData.sortedProvidersForLocation(19.0760, 72.8777)
    )
    val nearbyProviders: StateFlow<List<NearbyServiceProvider>> = _nearbyProviders.asStateFlow()

    private fun recomputeLocationOutputs(hubOverride: String? = null) {
        val currentHub = hubOverride?.takeIf { it.isNotBlank() }
            ?: if (isGuestMode) {
                guestUserProfile.value.selectedHub.ifBlank { DEFAULT_HUB }
            } else {
                lastSyncedHub.ifBlank { DEFAULT_HUB }
            }
        val detected = _liveLocationState.value.currentLocation
        val useDetected = !_manualHubOverride.value && detected != null

        val nextLabel = if (useDetected && detected!!.shortLabel.isNotBlank()) {
            detected.shortLabel
        } else {
            currentHub
        }
        val nextCoords = if (useDetected) {
            detected!!.latitude to detected.longitude
        } else {
            hubCoordinatesPair(currentHub)
        }

        _activeLocationLabel.value = nextLabel
        _activeCoordinates.value = nextCoords
        _nearbyEngineers.value = MarketplaceAndLibraryData.sortedEngineersForLocation(
            nextCoords.first,
            nextCoords.second
        )
        _nearbyProviders.value = MarketplaceAndLibraryData.sortedProvidersForLocation(
            nextCoords.first,
            nextCoords.second
        )
    }

    private val _isGlobalLoading = MutableStateFlow(false)
    val isGlobalLoading: StateFlow<Boolean> = _isGlobalLoading.asStateFlow()

    private val _dtcAiState = MutableStateFlow<AiLoadState<GeminiWorkshopExplanation>>(AiLoadState.Idle)
    val dtcAiState: StateFlow<AiLoadState<GeminiWorkshopExplanation>> = _dtcAiState.asStateFlow()

    private val _dtcTranslationState = MutableStateFlow<DtcTranslationUiState>(DtcTranslationUiState.Idle)
    val dtcTranslationState: StateFlow<DtcTranslationUiState> = _dtcTranslationState.asStateFlow()

    private val _photoScanState = MutableStateFlow<AiLoadState<PhotoAnalysisResult>>(AiLoadState.Idle)
    val photoScanState: StateFlow<AiLoadState<PhotoAnalysisResult>> = _photoScanState.asStateFlow()

    private val _visionScanState = MutableStateFlow<VisionAnalysisUiState>(VisionAnalysisUiState.Idle)
    val visionScanState: StateFlow<VisionAnalysisUiState> = _visionScanState.asStateFlow()

    private val _visionFollowUpTurns = MutableStateFlow<List<VisionFollowUpTurn>>(emptyList())
    val visionFollowUpTurns: StateFlow<List<VisionFollowUpTurn>> = _visionFollowUpTurns.asStateFlow()

    private val _isVisionFollowUpLoading = MutableStateFlow(false)
    val isVisionFollowUpLoading: StateFlow<Boolean> = _isVisionFollowUpLoading.asStateFlow()

    private val _visionFollowUpError = MutableStateFlow<String?>(null)
    val visionFollowUpError: StateFlow<String?> = _visionFollowUpError.asStateFlow()

    private val _visionActionMessage = MutableStateFlow<String?>(null)
    val visionActionMessage: StateFlow<String?> = _visionActionMessage.asStateFlow()

    private val _mapsLookupState = MutableStateFlow<MapsLookupState>(MapsLookupState.Idle)
    val mapsLookupState: StateFlow<MapsLookupState> = _mapsLookupState.asStateFlow()

    private val _vaultSearchFilter = MutableStateFlow(VaultSearchFilterState())
    val vaultSearchFilter: StateFlow<VaultSearchFilterState> = _vaultSearchFilter.asStateFlow()

    private val _vaultUploadState = MutableStateFlow<VaultUploadState>(VaultUploadState.Idle)
    val vaultUploadState: StateFlow<VaultUploadState> = _vaultUploadState.asStateFlow()

    private val _vaultAiExtractionState = MutableStateFlow<VaultAiExtractionState>(VaultAiExtractionState.Idle)
    val vaultAiExtractionState: StateFlow<VaultAiExtractionState> = _vaultAiExtractionState.asStateFlow()

    private val _vaultActionMessage = MutableStateFlow<String?>(null)
    val vaultActionMessage: StateFlow<String?> = _vaultActionMessage.asStateFlow()

    val vaultMetrics: StateFlow<VaultDashboardMetrics> =
        combine(vehicles, documents) { vehList, docList ->
            VaultSearchEngine.computeMetrics(vehList, docList)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            VaultSearchEngine.computeMetrics(emptyList(), emptyList())
        )

    val filteredVaultDocuments: StateFlow<List<DocumentEntity>> =
        combine(documents, _vaultSearchFilter) { docList, filter ->
            VaultSearchEngine.filterAndSort(docList, filter)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            emptyList()
        )

    val vaultReminderAlerts: StateFlow<List<VaultReminderAlert>> =
        combine(documents, vaultReminderPrefs) { docList, prefs ->
            VaultExpiryEngine.buildReminderAlerts(docList, prefs.reminderDays)
        }.stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000L),
            emptyList()
        )

    private var activeTranslationJob: Job? = null
    private var activeVisionJob: Job? = null
    private var activeVisionFollowUpJob: Job? = null
    private var activeVaultAiJob: Job? = null
    private var lastFollowUpQuestion: String? = null

    init {
        if (!isGuestMode) {
            viewModelScope.launch {
                runCatching {
                    repository.ensureUserInitializedAndSeedIfEmpty(userDisplayName)
                }.onFailure { error ->
                    Log.w(TAG, "Initial user seed check failed", error)
                }
            }
            viewModelScope.launch {
                selectedLocationHub.collect { syncedHub ->
                    lastSyncedHub = syncedHub
                    recomputeLocationOutputs()
                }
            }
        }
    }

    fun dismissSyncError() {
        _syncError.value = null
    }

    fun selectLocationHub(hub: String) {
        _manualHubOverride.value = true
        lastSyncedHub = hub.take(120)
        if (isGuestMode) {
            guestUserProfile.value = guestUserProfile.value.copy(selectedHub = hub.take(120))
            recomputeLocationOutputs(hubOverride = hub.take(120))
            return
        }
        recomputeLocationOutputs(hubOverride = hub.take(120))
        viewModelScope.launch {
            _isGlobalLoading.value = true
            runCatching { repository.updateSelectedHub(hub) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Unable to update hub" }
            _isGlobalLoading.value = false
        }
    }

    fun setLocationPermissionStatus(granted: Boolean, isGpsEnabled: Boolean = true) {
        _liveLocationState.value = _liveLocationState.value.copy(
            permissionStatus = if (granted) LocationPermissionStatus.GRANTED else LocationPermissionStatus.DENIED,
            isGpsEnabled = isGpsEnabled,
            isDetecting = if (!granted) false else _liveLocationState.value.isDetecting,
            errorMessage = if (granted) null else "Location permission required for live GPS & nearby distances"
        )
    }

    fun setLocationDetecting(detecting: Boolean, error: String? = null) {
        _liveLocationState.value = _liveLocationState.value.copy(
            isDetecting = detecting,
            errorMessage = error
        )
    }

    fun applyDetectedGeoLocation(geoLocation: UserGeoLocation) {
        _manualHubOverride.value = false
        _liveLocationState.value = _liveLocationState.value.copy(
            permissionStatus = LocationPermissionStatus.GRANTED,
            isDetecting = false,
            isGpsEnabled = true,
            currentLocation = geoLocation,
            errorMessage = null
        )
        if (isGuestMode && geoLocation.shortLabel.isNotBlank()) {
            guestUserProfile.value = guestUserProfile.value.copy(selectedHub = geoLocation.shortLabel.take(120))
        }
        recomputeLocationOutputs()
    }

    fun updateCoordinates(
        latitude: Double,
        longitude: Double,
        area: String = "",
        city: String = "",
        state: String = "",
        pinCode: String = "",
        accuracyMeters: Float? = null
    ) {
        val parts = listOf(area, city, state).filter { it.isNotBlank() }.distinct()
        val formattedAddress = if (parts.isNotEmpty()) {
            val base = parts.joinToString(", ")
            if (pinCode.isNotBlank()) "$base - $pinCode" else base
        } else {
            LiveLocationService.formatCoordinateString(latitude, longitude)
        }
        val shortParts = listOf(area, city).filter { it.isNotBlank() }.distinct()
        val shortLabel = when {
            shortParts.isNotEmpty() && pinCode.isNotBlank() -> "${shortParts.joinToString(", ")} • $pinCode"
            shortParts.isNotEmpty() -> shortParts.joinToString(", ")
            city.isNotBlank() -> city
            else -> LiveLocationService.formatCoordinateString(latitude, longitude)
        }
        applyDetectedGeoLocation(
            UserGeoLocation(
                latitude = latitude,
                longitude = longitude,
                accuracyMeters = accuracyMeters,
                area = area,
                city = city,
                state = state,
                pinCode = pinCode,
                formattedAddress = formattedAddress,
                shortLabel = shortLabel,
                updatedAtMillis = System.currentTimeMillis(),
                isLiveGps = true
            )
        )
    }

    fun updateUserProfile(
        displayName: String,
        email: String,
        phoneNumber: String,
        accountType: String,
        selectedHub: String,
        onSuccess: () -> Unit = {},
        onError: (String) -> Unit = {}
    ) {
        if (isGuestMode) {
            var score = 0
            if (displayName.isNotBlank()) score += 20
            if (email.isNotBlank()) score += 20
            if (phoneNumber.isNotBlank()) score += 20
            if (accountType.isNotBlank()) score += 20
            if (selectedHub.isNotBlank()) score += 20
            guestUserProfile.value = guestUserProfile.value.copy(
                displayName = displayName.ifBlank { "TVA Field Technician" }.take(100),
                email = email.take(120),
                phoneNumber = phoneNumber.take(40),
                accountType = accountType.take(80),
                selectedHub = selectedHub.ifBlank { DEFAULT_HUB }.take(120),
                profileCompletedPercentage = score.coerceIn(20, 100)
            )
            recomputeLocationOutputs()
            onSuccess()
            return
        }
        viewModelScope.launch {
            _isGlobalLoading.value = true
            runCatching {
                repository.updateUserProfileDetails(
                    displayName = displayName,
                    email = email,
                    phoneNumber = phoneNumber,
                    accountType = accountType,
                    selectedHub = selectedHub
                )
            }.onSuccess {
                _isGlobalLoading.value = false
                onSuccess()
            }.onFailure { error ->
                _isGlobalLoading.value = false
                val msg = error.localizedMessage ?: "Failed to update profile"
                _syncError.value = msg
                onError(msg)
            }
        }
    }

    fun resetDtcAiExplanation() {
        _dtcAiState.value = AiLoadState.Idle
    }

    fun generateDtcExplanation(record: DtcRecord, languageCode: String) {
        _dtcAiState.value = AiLoadState.Loading
        viewModelScope.launch {
            val result = repository.explainDtc(record, languageCode)
            _dtcAiState.value = AiLoadState.Success(result)
        }
    }

    fun translateDtcRecord(
        record: DtcRecord,
        languageCode: String,
        forceRefresh: Boolean = false
    ) {
        val targetLang = SupportedLanguage.fromCode(languageCode)
        activeTranslationJob?.cancel()
        _dtcTranslationState.value = DtcTranslationUiState.Loading(record.code, targetLang.code)
        activeTranslationJob = viewModelScope.launch {
            when (val res = repository.translateDtc(record, targetLang, forceRefresh)) {
                is DtcTranslationResult.Success -> {
                    _dtcTranslationState.value = DtcTranslationUiState.Success(res.bundle)
                }
                is DtcTranslationResult.Error -> {
                    _dtcTranslationState.value = DtcTranslationUiState.Error(
                        dtcCode = record.code,
                        languageCode = targetLang.code,
                        message = res.message,
                        fallbackBundle = res.fallbackBundle
                    )
                }
            }
        }
    }

    fun resetDtcTranslationState() {
        activeTranslationJob?.cancel()
        _dtcTranslationState.value = DtcTranslationUiState.Idle
    }

    fun analyzeComponentImage(bitmap: Bitmap?, preset: PhotoPresetComponent, notes: String) {
        _photoScanState.value = AiLoadState.Loading
        viewModelScope.launch {
            val result = repository.analyzePhoto(bitmap, preset, notes)
            _photoScanState.value = AiLoadState.Success(result)
        }
    }

    fun analyzeEngineScan(
        bitmap: Bitmap?,
        focusSystem: EngineFocusSystem,
        preset: PhotoPresetComponent?,
        notes: String
    ) {
        _photoScanState.value = AiLoadState.Loading
        viewModelScope.launch {
            val result = repository.analyzeEngineScan(bitmap, focusSystem, preset, notes)
            _photoScanState.value = AiLoadState.Success(result)
        }
    }

    fun clearPhotoScan() {
        _photoScanState.value = AiLoadState.Idle
    }

    fun dismissVisionActionMessage() {
        _visionActionMessage.value = null
    }

    fun clearVisionScan() {
        activeVisionJob?.cancel()
        activeVisionJob = null
        activeVisionFollowUpJob?.cancel()
        activeVisionFollowUpJob = null
        _visionScanState.value = VisionAnalysisUiState.Idle
        _visionFollowUpTurns.value = emptyList()
        _isVisionFollowUpLoading.value = false
        _visionFollowUpError.value = null
        _photoScanState.value = AiLoadState.Idle
    }

    fun cancelVisionScan() {
        activeVisionJob?.cancel()
        activeVisionJob = null
        _visionScanState.value = VisionAnalysisUiState.Idle
    }

    fun startVisionScan(
        bitmap: Bitmap?,
        vehicleType: ScanVehicleType,
        scanMode: VisionScanMode,
        userDescription: String,
        languageCode: String,
        forceRefreshAppCheck: Boolean = false
    ) {
        if (bitmap == null || bitmap.isRecycled) {
            _visionScanState.value = VisionAnalysisUiState.Error(
                userMessage = "Please capture or upload a clear vehicle image first.",
                isQualityIssue = true,
                canRetry = false
            )
            return
        }

        activeVisionJob?.cancel()
        activeVisionFollowUpJob?.cancel()
        _visionFollowUpTurns.value = emptyList()
        _visionFollowUpError.value = null
        _isVisionFollowUpLoading.value = false
        _visionScanState.value = VisionAnalysisUiState.Loading(VisionScanStage.PREPARING_IMAGE)

        activeVisionJob = viewModelScope.launch {
            val tickerJob = launch {
                delay(700L)
                val middleStages = listOf(
                    VisionScanStage.ANALYSING_VISUAL,
                    VisionScanStage.IDENTIFYING_SYSTEM,
                    VisionScanStage.CHECKING_FAULTS,
                    VisionScanStage.PREPARING_DIAGNOSIS
                )
                for (stage in middleStages) {
                    val current = _visionScanState.value
                    if (current !is VisionAnalysisUiState.Loading) break
                    _visionScanState.value = VisionAnalysisUiState.Loading(stage)
                    delay(1800L)
                }
            }

            try {
                val report = repository.analyzeVehicleImageWithGemini(
                    bitmap = bitmap,
                    vehicleType = vehicleType,
                    scanMode = scanMode,
                    userDescription = userDescription,
                    languageCode = languageCode,
                    forceRefreshAppCheck = forceRefreshAppCheck,
                    onStageUpdate = { stage ->
                        if (_visionScanState.value is VisionAnalysisUiState.Loading) {
                            _visionScanState.value = VisionAnalysisUiState.Loading(stage)
                        }
                    }
                )
                tickerJob.cancel()

                if (!report.isAutomotiveRelated) {
                    _visionScanState.value = VisionAnalysisUiState.Error(
                        userMessage = "No automotive part or dashboard warning symbol was recognized in this image.",
                        troubleshootingHint = report.clarificationNeeded.ifBlank {
                            "Please capture or upload a clear photo of a JCB, excavator, truck, car, bike, tractor component, or dashboard indicator."
                        },
                        isNonAutomotive = true,
                        canRetry = true
                    )
                    return@launch
                }

                val catalogBundle = VisionCatalogMatcher.match(report)
                _visionScanState.value = VisionAnalysisUiState.Success(
                    report = report,
                    relatedCatalog = catalogBundle,
                    savedScanId = null
                )
            } catch (cancelled: CancellationException) {
                tickerJob.cancel()
                throw cancelled
            } catch (e: Exception) {
                tickerJob.cancel()
                val diagnostics = if (e is AppCheckTokenException) {
                    e.diagnostics
                } else {
                    classifyFirebaseAiError(e, FirebaseAiConfig.Models.GENERAL)
                }
                val isQuality = e is IllegalArgumentException
                Log.w(TAG, "Vision scan failed: ${diagnostics.logSummary}", e)
                _visionScanState.value = VisionAnalysisUiState.Error(
                    userMessage = if (isQuality) (e.message ?: diagnostics.userMessage) else diagnostics.userMessage,
                    troubleshootingHint = if (isQuality) "" else diagnostics.troubleshootingHint,
                    isAppCheckError = diagnostics.isAppCheckError,
                    isQualityIssue = isQuality,
                    canRetry = diagnostics.isRetryable
                )
            }
        }
    }

    fun askVisionFollowUp(
        bitmap: Bitmap?,
        question: String,
        languageCode: String,
        forceRefreshAppCheck: Boolean = false
    ) {
        val currentSuccess = _visionScanState.value as? VisionAnalysisUiState.Success ?: return
        val cleanQuestion = question.trim()
        if (cleanQuestion.isBlank() || _isVisionFollowUpLoading.value) return

        lastFollowUpQuestion = cleanQuestion
        _visionFollowUpError.value = null
        val priorTurns = _visionFollowUpTurns.value.filter { !it.isError }
        val userTurn = VisionFollowUpTurn(
            id = "vf_u_${UUID.randomUUID().toString().replace("-", "").take(10)}",
            isUser = true,
            text = cleanQuestion,
            languageCode = languageCode
        )
        _visionFollowUpTurns.value = _visionFollowUpTurns.value + userTurn
        _isVisionFollowUpLoading.value = true

        activeVisionFollowUpJob?.cancel()
        activeVisionFollowUpJob = viewModelScope.launch {
            try {
                val answer = repository.askVisionFollowUp(
                    bitmap = bitmap,
                    report = currentSuccess.report,
                    priorTurns = priorTurns,
                    question = cleanQuestion,
                    languageCode = languageCode,
                    forceRefreshAppCheck = forceRefreshAppCheck
                )
                val aiTurn = VisionFollowUpTurn(
                    id = "vf_a_${UUID.randomUUID().toString().replace("-", "").take(10)}",
                    isUser = false,
                    text = answer,
                    languageCode = languageCode
                )
                val updatedTurns = _visionFollowUpTurns.value + aiTurn
                _visionFollowUpTurns.value = updatedTurns
                _isVisionFollowUpLoading.value = false

                currentSuccess.savedScanId?.let { scanId ->
                    persistFollowUpUpdate(scanId, updatedTurns)
                }
            } catch (cancelled: CancellationException) {
                _isVisionFollowUpLoading.value = false
                throw cancelled
            } catch (e: Exception) {
                _isVisionFollowUpLoading.value = false
                val diagnostics = if (e is AppCheckTokenException) {
                    e.diagnostics
                } else {
                    classifyFirebaseAiError(e, FirebaseAiConfig.Models.GENERAL)
                }
                _visionFollowUpError.value = diagnostics.userMessage
            }
        }
    }

    fun retryLastVisionFollowUp(bitmap: Bitmap?, languageCode: String, forceRefreshAppCheck: Boolean = false) {
        val q = lastFollowUpQuestion ?: return
        _visionFollowUpTurns.value = _visionFollowUpTurns.value.dropLastWhile { it.isUser && it.text == q }
        askVisionFollowUp(bitmap, q, languageCode, forceRefreshAppCheck)
    }

    private fun persistFollowUpUpdate(scanId: String, updatedTurns: List<VisionFollowUpTurn>) {
        if (isGuestMode) {
            val serialized = VisionHistoryMapper.serializeFollowUpTurns(updatedTurns)
            val updatedList = guestVisionScans.value.map { item ->
                if (item.id == scanId) item.copy(followUpHistory = serialized) else item
            }
            guestVisionScans.value = updatedList
            localVisionHistoryStore?.saveAll(updatedList)
            return
        }
        val existingNotes = visionScanHistory.value.firstOrNull { it.id == scanId }?.userNotes.orEmpty()
        viewModelScope.launch {
            runCatching {
                repository.updateVisionScanDetails(
                    scanId = scanId,
                    userNotes = existingNotes,
                    followUpHistory = VisionHistoryMapper.serializeFollowUpTurns(updatedTurns)
                )
            }.onFailure { err ->
                Log.w(TAG, "Failed to update follow-up history in Firestore", err)
            }
        }
    }

    fun saveCurrentVisionScan(
        scanId: String,
        localImagePath: String,
        thumbnailBase64: String,
        userNotes: String
    ) {
        val currentSuccess = _visionScanState.value as? VisionAnalysisUiState.Success ?: return
        val effectiveUserId = if (isGuestMode) GUEST_USER_ID else currentUserId
        val entity = VisionHistoryMapper.toEntity(
            scanId = scanId,
            userId = effectiveUserId,
            report = currentSuccess.report,
            userNotes = userNotes,
            localImagePath = localImagePath,
            thumbnailBase64 = thumbnailBase64,
            followUpTurns = _visionFollowUpTurns.value
        )

        if (isGuestMode) {
            val updatedList = listOf(entity) + guestVisionScans.value.filterNot { it.id == entity.id }
            guestVisionScans.value = updatedList
            localVisionHistoryStore?.saveAll(updatedList)
            _visionScanState.value = currentSuccess.copy(savedScanId = entity.id)
            _visionActionMessage.value = "Scan report saved to device history."
            return
        }

        viewModelScope.launch {
            runCatching {
                repository.saveVisionScan(entity)
            }.onSuccess { savedId ->
                _visionScanState.value = currentSuccess.copy(savedScanId = savedId)
                _visionActionMessage.value = "Scan saved securely to your TVA cloud history."
            }.onFailure { err ->
                _syncError.value = err.localizedMessage ?: "Failed to save scan to cloud history."
            }
        }
    }

    fun openSavedVisionScan(entity: VisionScanHistoryEntity) {
        activeVisionJob?.cancel()
        activeVisionFollowUpJob?.cancel()
        val report = VisionHistoryMapper.toReport(entity)
        val catalogBundle = VisionCatalogMatcher.match(report)
        _visionFollowUpTurns.value = VisionHistoryMapper.toFollowUpTurns(entity)
        _visionFollowUpError.value = null
        _isVisionFollowUpLoading.value = false
        _visionScanState.value = VisionAnalysisUiState.Success(
            report = report,
            relatedCatalog = catalogBundle,
            savedScanId = entity.id
        )
    }

    fun updateSavedVisionScanNotes(scanId: String, newNotes: String) {
        if (isGuestMode) {
            val updatedList = guestVisionScans.value.map { item ->
                if (item.id == scanId) item.copy(userNotes = newNotes.take(1000)) else item
            }
            guestVisionScans.value = updatedList
            localVisionHistoryStore?.saveAll(updatedList)
            _visionActionMessage.value = "Scan notes updated."
            return
        }
        val currentTurns = visionScanHistory.value.firstOrNull { it.id == scanId }?.followUpHistory
            ?: VisionHistoryMapper.serializeFollowUpTurns(_visionFollowUpTurns.value)
        viewModelScope.launch {
            runCatching {
                repository.updateVisionScanDetails(
                    scanId = scanId,
                    userNotes = newNotes,
                    followUpHistory = currentTurns
                )
            }.onSuccess {
                _visionActionMessage.value = "Scan notes updated."
            }.onFailure { err ->
                _syncError.value = err.localizedMessage ?: "Failed to update scan notes."
            }
        }
    }

    fun deleteSavedVisionScan(scanId: String, localImagePath: String = "") {
        val currentSuccess = _visionScanState.value as? VisionAnalysisUiState.Success
        if (currentSuccess?.savedScanId == scanId) {
            _visionScanState.value = currentSuccess.copy(savedScanId = null)
        }
        if (isGuestMode) {
            VisionImageUtils.deletePrivateScanImage(localImagePath)
            val updatedList = guestVisionScans.value.filterNot { it.id == scanId }
            guestVisionScans.value = updatedList
            localVisionHistoryStore?.saveAll(updatedList)
            _visionActionMessage.value = "Saved scan deleted."
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.deleteVisionScan(scanId, localImagePath)
            }.onSuccess {
                _visionActionMessage.value = "Saved scan deleted."
            }.onFailure { err ->
                _syncError.value = err.localizedMessage ?: "Failed to delete saved scan."
            }
        }
    }

    fun searchNearbyMapsGrounding(query: String) {
        val cleanQuery = query.trim().ifBlank { "Authorized automotive & JCB workshops" }
        _mapsLookupState.value = MapsLookupState.Loading
        val (activeLat, activeLng) = activeCoordinates.value
        val locationLabel = activeLocationLabel.value
        viewModelScope.launch {
            try {
                val result = withTimeout(FirebaseAiConfig.Timeouts.AI_REQUEST_TIMEOUT_MS) {
                    repository.searchNearbyWithMapsGrounding(
                        query = cleanQuery,
                        hubName = locationLabel,
                        userLat = activeLat,
                        userLng = activeLng
                    )
                }
                _mapsLookupState.value = MapsLookupState.Success(result)
            } catch (timeout: TimeoutCancellationException) {
                val diagnostics = classifyFirebaseAiError(timeout, FirebaseAiConfig.Models.MAPS_GROUNDING)
                Log.w(TAG, "${diagnostics.logSummary} | ${diagnostics.troubleshootingHint}")
                _mapsLookupState.value = MapsLookupState.Error(diagnostics.userMessage)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception) {
                val diagnostics = classifyFirebaseAiError(e, FirebaseAiConfig.Models.MAPS_GROUNDING)
                if (diagnostics.isAppCheckError) {
                    Log.e(
                        TAG,
                        "Google Maps grounding App Check failure: ${diagnostics.logSummary}\n${diagnostics.troubleshootingHint}"
                    )
                } else {
                    Log.w(
                        TAG,
                        "Google Maps grounding unavailable: ${diagnostics.logSummary} | ${diagnostics.troubleshootingHint}"
                    )
                }
                _mapsLookupState.value = MapsLookupState.Error(diagnostics.userMessage)
            }
        }
    }

    fun clearMapsGrounding() {
        _mapsLookupState.value = MapsLookupState.Idle
    }

    fun saveRepairOrder(
        vehicleModel: String,
        machineType: String,
        hoursOrKm: String,
        symptoms: String,
        dtcs: String,
        confirmedFaults: String,
        repairPlan: String,
        severity: String
    ) {
        val order = RepairOrderEntity(
            id = if (isGuestMode) "ro_${UUID.randomUUID().toString().replace("-", "").take(16)}" else "",
            userId = currentUserId,
            vehicleModel = vehicleModel.ifBlank { "Workshop Unit" }.take(150),
            machineType = machineType.ifBlank { "JCB" }.take(40),
            operatingHoursOrKm = hoursOrKm.ifBlank { "N/A" }.take(80),
            symptomsSummary = symptoms.ifBlank { "Inspection logged" }.take(1000),
            dtcCodes = dtcs.take(300),
            confirmedFaults = confirmedFaults.ifBlank { "Pending bench verification" }.take(1500),
            repairPlanSummary = repairPlan.ifBlank { "Standard OEM procedure" }.take(2000),
            severity = severity,
            status = "OPEN"
        )
        if (isGuestMode) {
            guestRepairOrders.value = listOf(order) + guestRepairOrders.value
            return
        }
        viewModelScope.launch {
            runCatching { repository.saveRepairOrder(order) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to save repair order" }
        }
    }

    fun resolveRepairOrder(id: String) {
        if (isGuestMode) {
            guestRepairOrders.value = guestRepairOrders.value.map {
                if (it.id == id) it.copy(status = "RESOLVED") else it
            }
            return
        }
        viewModelScope.launch {
            runCatching { repository.markRepairOrderResolved(id) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to update repair order" }
        }
    }

    fun deleteRepairOrder(id: String) {
        if (isGuestMode) {
            guestRepairOrders.value = guestRepairOrders.value.filterNot { it.id == id }
            return
        }
        viewModelScope.launch {
            runCatching { repository.deleteRepairOrder(id) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to delete repair order" }
        }
    }

    fun addExpense(
        title: String,
        category: String,
        amountInr: Int,
        date: String,
        vehicleName: String,
        vendor: String,
        paymentMethod: String,
        notes: String
    ) {
        val expense = ExpenseEntity(
            id = if (isGuestMode) "exp_${UUID.randomUUID().toString().replace("-", "").take(16)}" else "",
            userId = currentUserId,
            title = title.ifBlank { "Workshop Expense" }.take(160),
            category = category.ifBlank { "Spare Parts" }.take(80),
            amountInr = amountInr.toLong().coerceIn(0L, 10_000_000L),
            date = date.ifBlank { "2026-10-25" }.take(40),
            vehicleName = vehicleName.ifBlank { "Fleet Vehicle" }.take(120),
            vendor = vendor.ifBlank { "Workshop Vendor" }.take(120),
            paymentMethod = paymentMethod.ifBlank { "UPI" }.take(60),
            notes = notes.take(500)
        )
        if (isGuestMode) {
            guestExpenses.value = listOf(expense) + guestExpenses.value
            return
        }
        viewModelScope.launch {
            runCatching { repository.saveExpense(expense) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to record expense" }
        }
    }

    fun deleteExpense(id: String) {
        if (isGuestMode) {
            guestExpenses.value = guestExpenses.value.filterNot { it.id == id }
            return
        }
        viewModelScope.launch {
            runCatching { repository.deleteExpense(id) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to delete expense" }
        }
    }

    fun saveOrUpdateManagedExpense(
        expense: ExpenseEntity,
        onResult: (Result<String>) -> Unit = {}
    ) {
        val isNew = expense.id.isBlank()
        if (isGuestMode) {
            val id = expense.id.ifBlank { "exp_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
            val record = expense.copy(
                id = id,
                userId = currentUserId,
                amountInr = kotlin.math.round(expense.effectiveAmountInr).toLong()
            )
            guestExpenses.value = if (isNew) {
                listOf(record) + guestExpenses.value
            } else {
                guestExpenses.value.map { if (it.id == id) record else it }
            }
            onResult(Result.success(id))
            return
        }
        viewModelScope.launch {
            _isGlobalLoading.value = true
            val result = runCatching {
                if (isNew) {
                    repository.saveExpense(expense.copy(userId = currentUserId))
                } else {
                    repository.updateExpense(expense.copy(userId = currentUserId))
                    expense.id
                }
            }
            _isGlobalLoading.value = false
            result.onFailure { _syncError.value = it.localizedMessage ?: "Failed to save expense" }
            onResult(result)
        }
    }

    fun saveOrUpdateVehicle(
        vehicle: VehicleEntity,
        onResult: (Result<String>) -> Unit = {}
    ) {
        val isNew = vehicle.id.isBlank()
        if (isGuestMode) {
            val id = vehicle.id.ifBlank { "veh_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
            val record = vehicle.copy(id = id, userId = currentUserId)
            guestVehicles.value = if (isNew) {
                listOf(record) + guestVehicles.value
            } else {
                guestVehicles.value.map { if (it.id == id) record else it }
            }
            onResult(Result.success(id))
            return
        }
        viewModelScope.launch {
            _isGlobalLoading.value = true
            val result = runCatching { repository.saveVehicle(vehicle.copy(userId = currentUserId)) }
            _isGlobalLoading.value = false
            result.onFailure { _syncError.value = it.localizedMessage ?: "Failed to save vehicle" }
            onResult(result)
        }
    }

    fun deleteVehicle(vehicleId: String) {
        if (isGuestMode) {
            guestVehicles.value = guestVehicles.value.filterNot { it.id == vehicleId }
            guestFuelEntries.value = guestFuelEntries.value.filterNot { it.vehicleId == vehicleId }
            guestExpenses.value = guestExpenses.value.filterNot { it.vehicleId == vehicleId }
            return
        }
        viewModelScope.launch {
            _isGlobalLoading.value = true
            runCatching {
                fuelEntries.value.filter { it.vehicleId == vehicleId }.forEach { entry ->
                    if (entry.id.isNotBlank()) repository.deleteFuelEntry(entry.id)
                }
                expenses.value.filter { it.vehicleId == vehicleId }.forEach { exp ->
                    if (exp.id.isNotBlank()) repository.deleteExpense(exp.id)
                }
                repository.deleteVehicle(vehicleId)
            }.onFailure { _syncError.value = it.localizedMessage ?: "Failed to delete vehicle" }
            _isGlobalLoading.value = false
        }
    }

    fun saveOrUpdateFuelEntry(
        entry: FuelEntryEntity,
        onResult: (Result<String>) -> Unit = {}
    ) {
        val isNew = entry.id.isBlank()
        val matchedVehicle = vehicles.value.firstOrNull { it.id == entry.vehicleId }
        val updatedVehicle = matchedVehicle?.let { v ->
            val nextOdo = maxOf(v.currentOdometerKm, entry.odometerKm ?: v.currentOdometerKm)
            val nextHours = maxOf(v.currentEngineHours, entry.engineHours ?: v.currentEngineHours)
            if (nextOdo > v.currentOdometerKm || nextHours > v.currentEngineHours) {
                v.copy(currentOdometerKm = nextOdo, currentEngineHours = nextHours)
            } else {
                null
            }
        }

        if (isGuestMode) {
            val id = entry.id.ifBlank { "fuel_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
            val record = entry.copy(id = id, userId = currentUserId)
            guestFuelEntries.value = if (isNew) {
                listOf(record) + guestFuelEntries.value
            } else {
                guestFuelEntries.value.map { if (it.id == id) record else it }
            }
            if (updatedVehicle != null) {
                guestVehicles.value = guestVehicles.value.map {
                    if (it.id == updatedVehicle.id) updatedVehicle else it
                }
            }
            onResult(Result.success(id))
            return
        }
        viewModelScope.launch {
            _isGlobalLoading.value = true
            val result = runCatching {
                val id = repository.saveFuelEntry(entry.copy(userId = currentUserId))
                if (updatedVehicle != null) {
                    repository.saveVehicle(updatedVehicle)
                }
                id
            }
            _isGlobalLoading.value = false
            result.onFailure { _syncError.value = it.localizedMessage ?: "Failed to save fuel log" }
            onResult(result)
        }
    }

    fun deleteFuelEntry(entryId: String) {
        if (isGuestMode) {
            guestFuelEntries.value = guestFuelEntries.value.filterNot { it.id == entryId }
            return
        }
        viewModelScope.launch {
            runCatching { repository.deleteFuelEntry(entryId) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to delete fuel entry" }
        }
    }

    fun recordGeneratedReport(report: ExpenseReportEntity) {
        if (isGuestMode) {
            val record = report.copy(
                id = report.id.ifBlank { "rpt_${UUID.randomUUID().toString().replace("-", "").take(16)}" },
                userId = currentUserId
            )
            guestExpenseReports.value = listOf(record) + guestExpenseReports.value
            return
        }
        viewModelScope.launch {
            runCatching { repository.saveExpenseReport(report.copy(userId = currentUserId)) }
                .onFailure { Log.w(TAG, "Failed to log generated report metadata", it) }
        }
    }

    fun saveOrUpdateExpenseBudget(
        budget: ExpenseBudgetEntity,
        onResult: (Result<String>) -> Unit = {}
    ) {
        val isNew = budget.id.isBlank()
        if (isGuestMode) {
            val id = budget.id.ifBlank { "bdg_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
            val record = budget.copy(id = id, userId = currentUserId)
            guestExpenseBudgets.value = if (isNew) {
                listOf(record) + guestExpenseBudgets.value
            } else {
                guestExpenseBudgets.value.map { if (it.id == id) record else it }
            }
            onResult(Result.success(id))
            return
        }
        viewModelScope.launch {
            val result = runCatching { repository.saveExpenseBudget(budget.copy(userId = currentUserId)) }
            result.onFailure { _syncError.value = it.localizedMessage ?: "Failed to save budget" }
            onResult(result)
        }
    }

    fun deleteExpenseBudget(budgetId: String) {
        if (isGuestMode) {
            guestExpenseBudgets.value = guestExpenseBudgets.value.filterNot { it.id == budgetId }
            return
        }
        viewModelScope.launch {
            runCatching { repository.deleteExpenseBudget(budgetId) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to delete budget" }
        }
    }

    fun addCustomTransactionCategory(name: String) {
        val cleaned = name.trim().take(48)
        if (cleaned.isBlank()) return
        if (_customTransactionCategories.value.none { it.equals(cleaned, ignoreCase = true) }) {
            _customTransactionCategories.value = _customTransactionCategories.value + cleaned
        }
    }

    fun updateVaultSearchFilter(transform: (VaultSearchFilterState) -> VaultSearchFilterState) {
        _vaultSearchFilter.value = transform(_vaultSearchFilter.value)
    }

    fun resetVaultFilters() {
        _vaultSearchFilter.value = VaultSearchFilterState(section = _vaultSearchFilter.value.section)
    }

    fun dismissVaultActionMessage() {
        _vaultActionMessage.value = null
    }

    fun postVaultMessage(message: String) {
        _vaultActionMessage.value = message
    }

    fun setVaultUploadState(state: VaultUploadState) {
        _vaultUploadState.value = state
    }

    fun resetVaultUploadState() {
        _vaultUploadState.value = VaultUploadState.Idle
    }

    fun removeVehicleKeepDocuments(vehicleId: String) {
        val targetVehicle = vehicles.value.firstOrNull { it.id == vehicleId }
        val regLabel = targetVehicle?.registrationNumber.orEmpty()
        val nameLabel = targetVehicle?.name ?: "Vehicle Profile"

        if (isGuestMode) {
            guestVehicles.value = guestVehicles.value.filterNot { it.id == vehicleId }
            guestDocuments.value = guestDocuments.value.map { doc ->
                if (doc.vehicleId == vehicleId) doc.copy(vehicleId = "") else doc
            }
            recordLocalVaultLog(
                actionType = "DELETE",
                documentId = "",
                documentTitle = "Removed vehicle folder: $nameLabel",
                vehicleNumber = regLabel,
                details = "Vehicle profile removed; all linked documents were safely preserved."
            )
            _vaultActionMessage.value = "$nameLabel removed. Stored documents were preserved safely."
            return
        }
        viewModelScope.launch {
            _isGlobalLoading.value = true
            runCatching {
                repository.unlinkVehicleFromDocuments(vehicleId)
                repository.deleteVehicle(vehicleId)
                repository.addVaultLog(
                    VaultLogEntity(
                        userId = currentUserId,
                        actionType = "DELETE",
                        documentId = "",
                        documentTitle = "Removed vehicle folder: $nameLabel",
                        vehicleNumber = regLabel,
                        details = "Vehicle profile removed; all linked documents preserved.",
                        eventDateIso = java.time.Instant.now().toString()
                    )
                )
            }.onSuccess {
                _vaultActionMessage.value = "$nameLabel removed. Stored documents were preserved safely."
            }.onFailure {
                _syncError.value = it.localizedMessage ?: "Failed to remove vehicle profile"
            }
            _isGlobalLoading.value = false
        }
    }

    fun saveOrUpdateVaultDocument(
        doc: DocumentEntity,
        isReplacement: Boolean = false,
        onResult: (Result<String>) -> Unit = {}
    ) {
        val isNew = doc.id.isBlank()
        val resolvedExpiryStatus = if (doc.expiryDate.isNotBlank()) {
            VaultExpiryEngine.formatExpiryStatusSummary(doc.expiryDate, doc.expiryStatus)
        } else {
            doc.expiryStatus.ifBlank { "No Expiry Date" }
        }
        val normalizedDoc = doc.copy(
            userId = currentUserId,
            vehicleNumber = doc.vehicleNumber.trim().uppercase().ifBlank { "UNASSIGNED" },
            expiryStatus = resolvedExpiryStatus,
            uploadStatus = if (doc.uploadStatus.isBlank()) "SAVED" else doc.uploadStatus
        )

        if (isGuestMode) {
            val id = normalizedDoc.id.ifBlank { "doc_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
            val record = normalizedDoc.copy(id = id)
            guestDocuments.value = if (isNew) {
                listOf(record) + guestDocuments.value
            } else {
                guestDocuments.value.map { if (it.id == id) record else it }
            }
            val action = when {
                isReplacement -> "REPLACE"
                isNew -> "UPLOAD"
                else -> "UPLOAD"
            }
            recordLocalVaultLog(
                actionType = action,
                documentId = id,
                documentTitle = record.title,
                vehicleNumber = record.vehicleNumber,
                details = if (isReplacement) "Replaced attached file (${record.fileName})"
                else if (isNew) "Added to Smart Document Vault (${record.fileName.ifBlank { "metadata" }})"
                else "Updated document metadata"
            )
            _vaultUploadState.value = VaultUploadState.Success("Saved '${record.title}' to Vault.", id)
            _vaultActionMessage.value = "Saved '${record.title}'."
            onResult(Result.success(id))
            return
        }

        viewModelScope.launch {
            _vaultUploadState.value = VaultUploadState.InProgress(0.75f, "Syncing document metadata to Vault...")
            val result = runCatching {
                val savedId = repository.saveDocument(normalizedDoc)
                repository.addVaultLog(
                    VaultLogEntity(
                        userId = currentUserId,
                        actionType = if (isReplacement) "REPLACE" else "UPLOAD",
                        documentId = savedId,
                        documentTitle = normalizedDoc.title,
                        vehicleNumber = normalizedDoc.vehicleNumber,
                        details = when {
                            isReplacement -> "Replaced file (${normalizedDoc.fileName})"
                            isNew -> "Uploaded (${normalizedDoc.fileName.ifBlank { "record" }})"
                            else -> "Edited metadata"
                        },
                        eventDateIso = java.time.Instant.now().toString()
                    )
                )
                savedId
            }
            result.onSuccess { savedId ->
                _vaultUploadState.value = VaultUploadState.Success("Saved '${normalizedDoc.title}' securely.", savedId)
                _vaultActionMessage.value = "Saved '${normalizedDoc.title}'."
            }.onFailure { error ->
                val msg = error.localizedMessage ?: "Failed to save document."
                _vaultUploadState.value = VaultUploadState.Failed(msg, canRetry = true)
                _syncError.value = msg
            }
            onResult(result)
        }
    }

    fun toggleDocumentFavourite(doc: DocumentEntity) {
        val nextFav = !doc.isFavourite
        if (isGuestMode) {
            guestDocuments.value = guestDocuments.value.map {
                if (it.id == doc.id) it.copy(isFavourite = nextFav) else it
            }
            _vaultActionMessage.value = if (nextFav) "Added '${doc.title}' to Favourites." else "Removed from Favourites."
            return
        }
        viewModelScope.launch {
            runCatching { repository.toggleDocumentFavourite(doc.id, nextFav) }
                .onSuccess {
                    _vaultActionMessage.value = if (nextFav) "Added '${doc.title}' to Favourites." else "Removed from Favourites."
                }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to update favourite status" }
        }
    }

    fun moveDocumentToTrash(doc: DocumentEntity) {
        val trashedIso = java.time.LocalDate.now().toString()
        if (isGuestMode) {
            guestDocuments.value = guestDocuments.value.map {
                if (it.id == doc.id) it.copy(isTrashed = true, trashedAtIso = trashedIso) else it
            }
            recordLocalVaultLog("TRASH", doc.id, doc.title, doc.vehicleNumber, "Moved to Trash (30-day recovery window)")
            _vaultActionMessage.value = "Moved '${doc.title}' to Trash. Recoverable for 30 days."
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.moveDocumentToTrash(doc.id, trashedIso)
                repository.addVaultLog(
                    VaultLogEntity(
                        userId = currentUserId,
                        actionType = "TRASH",
                        documentId = doc.id,
                        documentTitle = doc.title,
                        vehicleNumber = doc.vehicleNumber,
                        details = "Moved to Trash (30-day recovery)",
                        eventDateIso = java.time.Instant.now().toString()
                    )
                )
            }.onSuccess {
                _vaultActionMessage.value = "Moved '${doc.title}' to Trash. Recoverable for 30 days."
            }.onFailure { _syncError.value = it.localizedMessage ?: "Failed to move document to Trash" }
        }
    }

    fun restoreDocumentFromTrash(doc: DocumentEntity) {
        if (isGuestMode) {
            guestDocuments.value = guestDocuments.value.map {
                if (it.id == doc.id) it.copy(isTrashed = false, trashedAtIso = "") else it
            }
            recordLocalVaultLog("RESTORE", doc.id, doc.title, doc.vehicleNumber, "Restored from Trash")
            _vaultActionMessage.value = "Restored '${doc.title}' from Trash."
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.restoreDocumentFromTrash(doc.id)
                repository.addVaultLog(
                    VaultLogEntity(
                        userId = currentUserId,
                        actionType = "RESTORE",
                        documentId = doc.id,
                        documentTitle = doc.title,
                        vehicleNumber = doc.vehicleNumber,
                        details = "Restored from Trash",
                        eventDateIso = java.time.Instant.now().toString()
                    )
                )
            }.onSuccess {
                _vaultActionMessage.value = "Restored '${doc.title}' from Trash."
            }.onFailure { _syncError.value = it.localizedMessage ?: "Failed to restore document" }
        }
    }

    fun permanentlyDeleteDocument(doc: DocumentEntity) {
        if (isGuestMode) {
            VaultFileManager.deleteLocalFile(doc.localFilePath)
            guestDocuments.value = guestDocuments.value.filterNot { it.id == doc.id }
            recordLocalVaultLog("DELETE", doc.id, doc.title, doc.vehicleNumber, "Permanently deleted")
            _vaultActionMessage.value = "Permanently deleted '${doc.title}'."
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.deleteDocument(doc.id, doc.localFilePath)
                repository.addVaultLog(
                    VaultLogEntity(
                        userId = currentUserId,
                        actionType = "DELETE",
                        documentId = doc.id,
                        documentTitle = doc.title,
                        vehicleNumber = doc.vehicleNumber,
                        details = "Permanently deleted from Vault",
                        eventDateIso = java.time.Instant.now().toString()
                    )
                )
            }.onSuccess {
                _vaultActionMessage.value = "Permanently deleted '${doc.title}'."
            }.onFailure { _syncError.value = it.localizedMessage ?: "Failed to permanently delete document" }
        }
    }

    fun saveOrUpdateVaultFolder(
        folder: VaultFolderEntity,
        onResult: (Result<String>) -> Unit = {}
    ) {
        val isNew = folder.id.isBlank()
        if (isGuestMode) {
            val id = folder.id.ifBlank { "fld_${UUID.randomUUID().toString().replace("-", "").take(16)}" }
            val record = folder.copy(id = id, userId = currentUserId)
            guestVaultFolders.value = if (isNew) {
                listOf(record) + guestVaultFolders.value
            } else {
                guestVaultFolders.value.map { if (it.id == id) record else it }
            }
            _vaultActionMessage.value = "Folder '${record.name}' saved."
            onResult(Result.success(id))
            return
        }
        viewModelScope.launch {
            val res = runCatching { repository.saveVaultFolder(folder.copy(userId = currentUserId)) }
            res.onSuccess {
                _vaultActionMessage.value = "Folder '${folder.name}' saved."
            }.onFailure {
                _syncError.value = it.localizedMessage ?: "Failed to save folder"
            }
            onResult(res)
        }
    }

    fun deleteVaultFolder(folderId: String) {
        if (isGuestMode) {
            guestDocuments.value = guestDocuments.value.map {
                if (it.folderId == folderId) it.copy(folderId = "") else it
            }
            guestVaultFolders.value = guestVaultFolders.value.filterNot { it.id == folderId }
            _vaultActionMessage.value = "Folder deleted. Documents remain safely in All Documents."
            return
        }
        viewModelScope.launch {
            runCatching { repository.deleteVaultFolder(folderId) }
                .onSuccess {
                    _vaultActionMessage.value = "Folder deleted. Documents remain safely in All Documents."
                }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to delete folder" }
        }
    }

    fun saveVaultReminderPrefs(reminderDays: List<Int>, localNotificationsEnabled: Boolean) {
        val cleanDays = reminderDays.filter { it in 1..365 }.distinct().sortedDescending().take(10)
        if (isGuestMode) {
            guestVaultReminderPrefs.value = guestVaultReminderPrefs.value.copy(
                reminderDays = cleanDays,
                localNotificationsEnabled = localNotificationsEnabled
            )
            _vaultActionMessage.value = "Reminder preferences updated."
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.saveVaultReminderPrefs(
                    VaultReminderPrefsEntity(
                        userId = currentUserId,
                        reminderDays = cleanDays,
                        localNotificationsEnabled = localNotificationsEnabled
                    )
                )
            }.onSuccess {
                _vaultActionMessage.value = "Reminder preferences saved."
            }.onFailure { _syncError.value = it.localizedMessage ?: "Failed to save reminder settings" }
        }
    }

    fun logVaultActivity(
        actionType: String,
        documentId: String,
        documentTitle: String,
        vehicleNumber: String,
        details: String
    ) {
        if (isGuestMode) {
            recordLocalVaultLog(actionType, documentId, documentTitle, vehicleNumber, details)
            return
        }
        viewModelScope.launch {
            runCatching {
                repository.addVaultLog(
                    VaultLogEntity(
                        userId = currentUserId,
                        actionType = actionType,
                        documentId = documentId,
                        documentTitle = documentTitle,
                        vehicleNumber = vehicleNumber,
                        details = details,
                        eventDateIso = java.time.Instant.now().toString()
                    )
                )
            }.onFailure { Log.w(TAG, "Failed to log vault activity", it) }
        }
    }

    private fun recordLocalVaultLog(
        actionType: String,
        documentId: String,
        documentTitle: String,
        vehicleNumber: String,
        details: String
    ) {
        val entry = VaultLogEntity(
            id = "vlog_${UUID.randomUUID().toString().replace("-", "").take(12)}",
            userId = currentUserId,
            actionType = actionType,
            documentId = documentId,
            documentTitle = documentTitle,
            vehicleNumber = vehicleNumber,
            details = details,
            eventDateIso = java.time.Instant.now().toString()
        )
        guestVaultLogs.value = (listOf(entry) + guestVaultLogs.value).take(50)
    }

    fun extractDocumentMetadataWithGemini(
        bitmap: Bitmap?,
        filePath: String,
        mimeType: String,
        userAuthorized: Boolean,
        forceRefreshAppCheck: Boolean = false
    ) {
        if (!userAuthorized) {
            _vaultAiExtractionState.value = VaultAiExtractionState.Error(
                message = "Please confirm AI extraction permission before sending this file to Gemini AI."
            )
            return
        }
        activeVaultAiJob?.cancel()
        _vaultAiExtractionState.value = VaultAiExtractionState.Extracting("Analyzing document with Gemini AI for your review...")
        activeVaultAiJob = viewModelScope.launch {
            try {
                val extracted = repository.extractDocumentMetadataWithGemini(
                    bitmap = bitmap,
                    filePath = filePath,
                    mimeType = mimeType,
                    userAuthorized = true,
                    forceRefreshAppCheck = forceRefreshAppCheck
                )
                _vaultAiExtractionState.value = VaultAiExtractionState.ReviewReady(extracted)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (e: Exception) {
                val diag = if (e is AppCheckTokenException) {
                    e.diagnostics
                } else {
                    classifyFirebaseAiError(e, FirebaseAiConfig.Models.GENERAL)
                }
                Log.w(TAG, "Vault AI extraction error: ${diag.logSummary}", e)
                _vaultAiExtractionState.value = VaultAiExtractionState.Error(
                    message = diag.userMessage,
                    troubleshootingHint = diag.troubleshootingHint,
                    isAppCheckError = diag.isAppCheckError
                )
            }
        }
    }

    fun clearVaultAiExtraction() {
        activeVaultAiJob?.cancel()
        activeVaultAiJob = null
        _vaultAiExtractionState.value = VaultAiExtractionState.Idle
    }

    fun addDocument(
        title: String,
        docType: String,
        vehicleNumber: String,
        expiryStatus: String,
        imageUri: String?
    ) {
        val document = DocumentEntity(
            id = if (isGuestMode) "doc_${UUID.randomUUID().toString().replace("-", "").take(16)}" else "",
            userId = currentUserId,
            title = title.ifBlank { "Compliance Certificate" }.take(160),
            docType = docType,
            vehicleNumber = vehicleNumber.ifBlank { "MH-01-TV-1001" }.take(60),
            expiryStatus = expiryStatus.ifBlank { "Active" }.take(120),
            imageUri = (imageUri ?: "").take(1000)
        )
        if (isGuestMode) {
            guestDocuments.value = listOf(document) + guestDocuments.value
            return
        }
        viewModelScope.launch {
            runCatching { repository.saveDocument(document) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to save document" }
        }
    }

    fun deleteDocument(id: String) {
        val target = documents.value.firstOrNull { it.id == id }
        if (isGuestMode) {
            if (target != null) VaultFileManager.deleteLocalFile(target.localFilePath)
            guestDocuments.value = guestDocuments.value.filterNot { it.id == id }
            return
        }
        viewModelScope.launch {
            runCatching { repository.deleteDocument(id, target?.localFilePath.orEmpty()) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to delete document" }
        }
    }

    fun addMaintenanceReminder(
        vehicleName: String,
        category: String,
        taskTitle: String,
        dueSchedule: String,
        intervalHoursOrKm: String,
        estimatedCostInr: Int
    ) {
        val item = MaintenanceEntity(
            id = if (isGuestMode) "pm_${UUID.randomUUID().toString().replace("-", "").take(16)}" else "",
            userId = currentUserId,
            vehicleName = vehicleName.ifBlank { "Fleet Unit" }.take(120),
            category = category.ifBlank { "Preventive PM" }.take(80),
            taskTitle = taskTitle.ifBlank { "Scheduled Service" }.take(200),
            dueSchedule = dueSchedule.ifBlank { "Upcoming" }.take(120),
            intervalHoursOrKm = intervalHoursOrKm.ifBlank { "500 Hours" }.take(80),
            estimatedCostInr = estimatedCostInr.toLong().coerceIn(0L, 10_000_000L)
        )
        if (isGuestMode) {
            guestMaintenanceLogs.value = listOf(item) + guestMaintenanceLogs.value
            return
        }
        viewModelScope.launch {
            runCatching { repository.saveMaintenanceLog(item) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to add maintenance reminder" }
        }
    }

    fun toggleMaintenanceComplete(item: MaintenanceEntity) {
        if (isGuestMode) {
            guestMaintenanceLogs.value = guestMaintenanceLogs.value.map {
                if (it.id == item.id) it.copy(isCompleted = !it.isCompleted) else it
            }
            return
        }
        viewModelScope.launch {
            runCatching { repository.toggleMaintenanceComplete(item) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to update maintenance status" }
        }
    }

    fun deleteMaintenance(id: String) {
        if (isGuestMode) {
            guestMaintenanceLogs.value = guestMaintenanceLogs.value.filterNot { it.id == id }
            return
        }
        viewModelScope.launch {
            runCatching { repository.deleteMaintenanceLog(id) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to delete maintenance reminder" }
        }
    }

    fun createServiceBooking(
        bookingType: String,
        providerOrServiceName: String,
        machineOrCategory: String,
        issueSummary: String,
        urgency: String
    ) {
        val booking = ServiceBookingEntity(
            id = if (isGuestMode) "bk_${UUID.randomUUID().toString().replace("-", "").take(16)}" else "",
            userId = currentUserId,
            bookingType = bookingType,
            providerOrServiceName = providerOrServiceName.ifBlank { "Field Specialist" }.take(160),
            machineOrCategory = machineOrCategory.ifBlank { "Heavy Equipment" }.take(120),
            issueSummary = issueSummary.ifBlank { "Field inspection requested" }.take(1000),
            customerLocation = activeLocationLabel.value,
            urgency = urgency,
            status = "CONFIRMED"
        )
        if (isGuestMode) {
            guestBookings.value = listOf(booking) + guestBookings.value
            return
        }
        viewModelScope.launch {
            runCatching { repository.addServiceBooking(booking) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to confirm booking" }
        }
    }

    fun deleteBooking(id: String) {
        if (isGuestMode) {
            guestBookings.value = guestBookings.value.filterNot { it.id == id }
            return
        }
        viewModelScope.launch {
            runCatching { repository.deleteServiceBooking(id) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to cancel booking" }
        }
    }

    fun toggleBookmark(itemKey: String, itemType: String, title: String, subtitle: String) {
        if (isGuestMode) {
            val docId = sanitizeFirestoreId(itemKey)
            val existing = guestBookmarks.value.any { it.id == docId }
            guestBookmarks.value = if (existing) {
                guestBookmarks.value.filterNot { it.id == docId }
            } else {
                listOf(
                    BookmarkEntity(
                        id = docId,
                        userId = currentUserId,
                        itemKey = itemKey.take(160),
                        itemType = itemType,
                        title = title.ifBlank { itemKey }.take(200),
                        subtitle = subtitle.take(300)
                    )
                ) + guestBookmarks.value
            }
            return
        }
        viewModelScope.launch {
            runCatching { repository.toggleBookmark(itemKey, itemType, title, subtitle) }
                .onFailure { _syncError.value = it.localizedMessage ?: "Failed to update bookmark" }
        }
    }

    // ==================== VEHICLE KNOWLEDGE SYSTEM & ADMIN ====================

    fun searchKnowledgeGlobal(query: String, filters: GlobalSearchFilters): GlobalSearchResultBundle =
        knowledgeRepository.searchGlobal(query, filters)

    fun askKnowledgeAiAssistant(
        query: String,
        category: VehicleCategoryType?,
        brandName: String,
        modelName: String,
        matchedResults: GlobalSearchResultBundle
    ) {
        val clean = query.trim()
        if (clean.isBlank()) return
        _knowledgeAiState.value = AiDiagnosticUiState.Loading(clean)
        viewModelScope.launch {
            try {
                val advisory = knowledgeAiService.analyzeWithPriority(
                    query = clean,
                    category = category,
                    brandName = brandName,
                    modelName = modelName,
                    matchedResults = matchedResults
                )
                _knowledgeAiState.value = AiDiagnosticUiState.Success(advisory)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _knowledgeAiState.value = AiDiagnosticUiState.Error(
                    query = clean,
                    message = e.localizedMessage ?: "AI Assistant unavailable."
                )
            }
        }
    }

    fun verifyKnowledgeAdminPin(pin: String): Boolean = knowledgeRepository.verifyAdminPin(pin)

    fun upsertKnowledgeDtc(entry: EnrichedDtcEntry): Result<EnrichedDtcEntry> =
        knowledgeRepository.upsertDtc(entry)

    fun upsertKnowledgePart(part: EnrichedSparePart): Result<EnrichedSparePart> =
        knowledgeRepository.upsertSparePart(part)

    fun upsertKnowledgeSymbol(symbol: VehicleWarningSymbol): Result<VehicleWarningSymbol> =
        knowledgeRepository.upsertSymbol(symbol)

    fun upsertKnowledgeDrawing(drawing: TechnicalDrawingItem): Result<TechnicalDrawingItem> =
        knowledgeRepository.upsertDrawing(drawing)

    fun upsertKnowledgeBrand(brand: ManufacturerBrand): Result<ManufacturerBrand> =
        knowledgeRepository.upsertBrand(brand)

    fun upsertKnowledgeModel(model: VehicleModelSpec): Result<VehicleModelSpec> =
        knowledgeRepository.upsertModel(model)

    fun deleteKnowledgeRecord(id: String) = knowledgeRepository.deleteEntryById(id)

    fun parseKnowledgeImportUri(
        context: Context,
        uri: Uri,
        entityType: AdminImportEntityType,
        defaultCategory: VehicleCategoryType
    ): AdminImportDraftBundle = VehicleKnowledgeImportExport.buildDraftFromUri(
        context = context,
        uri = uri,
        entityType = entityType,
        repository = knowledgeRepository,
        defaultCategory = defaultCategory
    )

    fun commitKnowledgeImportDraft(bundle: AdminImportDraftBundle): BulkCommitSummary =
        knowledgeRepository.commitBulkImportDraft(bundle)

    fun exportKnowledgeJson(): String = knowledgeRepository.exportDatabaseAsJson()

    fun exportKnowledgeCsv(): String = knowledgeRepository.exportPartsAndDtcAsCsv()

    companion object {
        private const val TAG = "TvaViewModel"
        private const val DEFAULT_HUB = "Mumbai Central & Western Hub"
        const val GUEST_USER_ID = "guest_local"

        fun hubCoordinatesPair(hubName: String): Pair<Double, Double> = when {
            hubName.contains("Panvel", ignoreCase = true) ||
                hubName.contains("Navi Mumbai", ignoreCase = true) -> 19.0330 to 73.0297
            hubName.contains("Pune", ignoreCase = true) ||
                hubName.contains("Chakan", ignoreCase = true) -> 18.7606 to 73.8636
            hubName.contains("Delhi", ignoreCase = true) ||
                hubName.contains("Faridabad", ignoreCase = true) -> 28.4089 to 77.3178
            hubName.contains("Bengaluru", ignoreCase = true) ||
                hubName.contains("Peenya", ignoreCase = true) -> 13.0285 to 77.5197
            else -> 19.0760 to 72.8777
        }

        private fun defaultGuestProfile(displayName: String): UserProfileEntity =
            UserProfileEntity(
                userId = GUEST_USER_ID,
                displayName = displayName.ifBlank { "TVA Field Technician" },
                email = "Direct Local Mode • Optional Cloud Sync",
                accountType = "Vehicle / Machine Owner",
                selectedHub = DEFAULT_HUB,
                profileCompletedPercentage = 60
            )

        private fun defaultGuestExpenses(): List<ExpenseEntity> = listOf(
            ExpenseEntity(
                id = "guest_exp_1",
                userId = GUEST_USER_ID,
                title = "Hydraulic Return Filter & HP-46 Oil Top-up",
                category = "Spare Parts",
                amountInr = 14850L,
                date = "2026-10-18",
                vehicleName = "JCB 3DX EcoMAX (MH-14-EA-9821)",
                vendor = "JCB Authorized Spares Depot",
                paymentMethod = "UPI",
                notes = "500-hour scheduled hydraulic return element replacement."
            ),
            ExpenseEntity(
                id = "guest_exp_2",
                userId = GUEST_USER_ID,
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

        private fun defaultGuestDocuments(): List<DocumentEntity> = listOf(
            DocumentEntity(
                id = "guest_doc_1",
                userId = GUEST_USER_ID,
                title = "Heavy Earthmover Comprehensive Insurance",
                docType = "INSURANCE",
                vehicleNumber = "MH-14-EA-9821",
                expiryStatus = "Valid until Aug 2027",
                imageUri = ""
            )
        )

        private fun defaultGuestMaintenanceLogs(): List<MaintenanceEntity> = listOf(
            MaintenanceEntity(
                id = "guest_pm_1",
                userId = GUEST_USER_ID,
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
}
