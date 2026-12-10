package com.techvehicle.app.ui.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.techvehicle.app.data.network.AccountStatus
import com.techvehicle.app.data.network.AvailabilityStatus
import com.techvehicle.app.data.network.MechanicNetworkRepository
import com.techvehicle.app.data.network.MechanicNetworkRepository.Companion.filterAndSortProfessionals
import com.techvehicle.app.data.network.ModerationReport
import com.techvehicle.app.data.network.NetworkCatalogConfig
import com.techvehicle.app.data.network.NetworkNotification
import com.techvehicle.app.data.network.NetworkSearchFilters
import com.techvehicle.app.data.network.NetworkStreamState
import com.techvehicle.app.data.network.ProfessionalDraftInput
import com.techvehicle.app.data.network.ProfessionalPrivateDetails
import com.techvehicle.app.data.network.ProfessionalPublicProfile
import com.techvehicle.app.data.network.ProfessionalReview
import com.techvehicle.app.data.network.ProfessionalWithDistance
import com.techvehicle.app.data.network.ReportStatus
import com.techvehicle.app.data.network.ReportTargetType
import com.techvehicle.app.data.network.SupportRequest
import com.techvehicle.app.data.network.SupportRequestInput
import com.techvehicle.app.data.network.SupportRequestStatus
import com.techvehicle.app.data.network.VerificationStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class MechanicNetworkViewModel(
    private val repository: MechanicNetworkRepository,
    val currentUserId: String,
    val isSignedIn: Boolean,
    val isAdminUser: Boolean
) : ViewModel() {

    private val _searchFilters = MutableStateFlow(NetworkSearchFilters())
    val searchFilters: StateFlow<NetworkSearchFilters> = _searchFilters.asStateFlow()

    private val _userCoordinates = MutableStateFlow<Pair<Double, Double>?>(null)
    val userCoordinates: StateFlow<Pair<Double, Double>?> = _userCoordinates.asStateFlow()

    val publishedProfessionals: StateFlow<NetworkStreamState<List<ProfessionalPublicProfile>>> =
        repository.observePublishedProfessionals()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NetworkStreamState.Loading)

    val filteredProfessionals: StateFlow<List<ProfessionalWithDistance>> = combine(
        publishedProfessionals,
        _searchFilters,
        _userCoordinates
    ) { stream, filters, coords ->
        val pros = (stream as? NetworkStreamState.Success)?.data ?: emptyList()
        filterAndSortProfessionals(pros, filters, coords?.first, coords?.second)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val myProfessionalProfile: StateFlow<ProfessionalPublicProfile?> =
        if (isSignedIn && currentUserId.isNotBlank()) {
            repository.observeMyProfessionalProfile(currentUserId)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
        } else {
            MutableStateFlow<ProfessionalPublicProfile?>(null).asStateFlow()
        }

    private val _myPrivateDetails = MutableStateFlow<ProfessionalPrivateDetails?>(null)
    val myPrivateDetails: StateFlow<ProfessionalPrivateDetails?> = _myPrivateDetails.asStateFlow()

    val mySentRequests: StateFlow<List<SupportRequest>> =
        if (isSignedIn && currentUserId.isNotBlank()) {
            repository.observeMySentSupportRequests(currentUserId)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        } else {
            MutableStateFlow<List<SupportRequest>>(emptyList()).asStateFlow()
        }

    val incomingRequests: StateFlow<List<SupportRequest>> =
        if (isSignedIn && currentUserId.isNotBlank()) {
            repository.observeIncomingSupportRequests(currentUserId)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        } else {
            MutableStateFlow<List<SupportRequest>>(emptyList()).asStateFlow()
        }

    val notifications: StateFlow<List<NetworkNotification>> =
        if (isSignedIn && currentUserId.isNotBlank()) {
            repository.observeNotifications(currentUserId)
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        } else {
            MutableStateFlow<List<NetworkNotification>>(emptyList()).asStateFlow()
        }

    val unreadNotificationCount: StateFlow<Int> = notifications
        .map { list -> list.count { !it.read } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val networkCatalog: StateFlow<NetworkCatalogConfig> =
        repository.observeNetworkCatalog()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NetworkCatalogConfig())

    private val _selectedProfileId = MutableStateFlow<String?>(null)
    val selectedProfileReviews: StateFlow<List<ProfessionalReview>> = _selectedProfileId
        .flatMapLatest { proId ->
            if (proId.isNullOrBlank()) flowOf(emptyList())
            else repository.observeProfessionalReviews(proId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminProfessionals: StateFlow<List<ProfessionalPublicProfile>> =
        if (isSignedIn && isAdminUser) {
            repository.observeAllProfessionalsAdmin()
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        } else {
            MutableStateFlow<List<ProfessionalPublicProfile>>(emptyList()).asStateFlow()
        }

    val adminReports: StateFlow<List<ModerationReport>> =
        if (isSignedIn && isAdminUser) {
            repository.observeModerationReportsAdmin()
                .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
        } else {
            MutableStateFlow<List<ModerationReport>>(emptyList()).asStateFlow()
        }

    private val _consentedPhones = MutableStateFlow<Map<String, String>>(emptyMap())
    val consentedPhones: StateFlow<Map<String, String>> = _consentedPhones.asStateFlow()

    private val _isSavingProfile = MutableStateFlow(false)
    val isSavingProfile: StateFlow<Boolean> = _isSavingProfile.asStateFlow()

    private val _isUploadingPhoto = MutableStateFlow(false)
    val isUploadingPhoto: StateFlow<Boolean> = _isUploadingPhoto.asStateFlow()

    private val _isSubmittingRequest = MutableStateFlow(false)
    val isSubmittingRequest: StateFlow<Boolean> = _isSubmittingRequest.asStateFlow()

    private val _actionMessage = MutableStateFlow<String?>(null)
    val actionMessage: StateFlow<String?> = _actionMessage.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _authPromptReason = MutableStateFlow<String?>(null)
    val authPromptReason: StateFlow<String?> = _authPromptReason.asStateFlow()

    init {
        if (isSignedIn && currentUserId.isNotBlank()) {
            loadMyPrivateDetails()
        }
    }

    fun updateUserGps(latitude: Double?, longitude: Double?) {
        _userCoordinates.value = if (latitude != null && longitude != null &&
            (latitude != 0.0 || longitude != 0.0)
        ) {
            latitude to longitude
        } else null
    }

    fun updateFilters(transform: (NetworkSearchFilters) -> NetworkSearchFilters) {
        _searchFilters.value = transform(_searchFilters.value)
    }

    fun clearFilters() {
        _searchFilters.value = NetworkSearchFilters()
    }

    fun requestAuthPrompt(reason: String) {
        _authPromptReason.value = reason
    }

    fun dismissAuthPrompt() {
        _authPromptReason.value = null
    }

    fun clearMessages() {
        _actionMessage.value = null
        _errorMessage.value = null
    }

    fun loadMyPrivateDetails() {
        if (!isSignedIn || currentUserId.isBlank()) return
        viewModelScope.launch {
            repository.loadMyPrivateDetails(currentUserId)
                .onSuccess { _myPrivateDetails.value = it }
        }
    }

    fun uploadProfilePhoto(uri: Uri, onUrlReady: (String) -> Unit) {
        if (!isSignedIn) {
            requestAuthPrompt("Sign in to upload your professional profile photo.")
            return
        }
        viewModelScope.launch {
            _isUploadingPhoto.value = true
            _errorMessage.value = null
            repository.uploadAvatar(uri)
                .onSuccess { url ->
                    onUrlReady(url)
                    _actionMessage.value = "Profile photo uploaded."
                }
                .onFailure { err ->
                    _errorMessage.value = err.localizedMessage ?: "Failed to upload photo."
                }
            _isUploadingPhoto.value = false
        }
    }

    fun saveOrPublishProfile(
        draft: ProfessionalDraftInput,
        publishNow: Boolean,
        onSaved: (ProfessionalPublicProfile) -> Unit = {}
    ) {
        if (!isSignedIn) {
            requestAuthPrompt("Sign in with Google or verify your +91 mobile number to save your professional profile.")
            return
        }
        viewModelScope.launch {
            _isSavingProfile.value = true
            _errorMessage.value = null
            _actionMessage.value = null
            repository.saveProfessionalProfile(draft, publishNow)
                .onSuccess { saved ->
                    loadMyPrivateDetails()
                    _actionMessage.value = if (publishNow) {
                        "Professional profile published live (${saved.profileCompletionPct}% complete)."
                    } else {
                        "Draft saved (${saved.profileCompletionPct}% complete). You can finish & publish anytime."
                    }
                    onSaved(saved)
                }
                .onFailure { err ->
                    _errorMessage.value = err.localizedMessage ?: "Failed to save professional profile."
                }
            _isSavingProfile.value = false
        }
    }

    fun updateDashboardControls(
        availabilityStatus: AvailabilityStatus,
        pauseNewRequests: Boolean,
        serviceRadiusKm: Int,
        locationVisibility: Boolean,
        phoneVisibility: Boolean,
        exactLatitude: Double,
        exactLongitude: Double
    ) {
        if (!isSignedIn) {
            requestAuthPrompt("Sign in to update your dashboard availability.")
            return
        }
        viewModelScope.launch {
            repository.updateDashboardControls(
                availabilityStatus = availabilityStatus,
                pauseNewRequests = pauseNewRequests,
                serviceRadiusKm = serviceRadiusKm,
                locationVisibility = locationVisibility,
                phoneVisibility = phoneVisibility,
                exactLatitude = exactLatitude,
                exactLongitude = exactLongitude
            ).onSuccess {
                _actionMessage.value = "Dashboard status updated."
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "Failed updating dashboard controls."
            }
        }
    }

    fun openProfessionalProfile(professionalId: String) {
        _selectedProfileId.value = professionalId
        val target = (publishedProfessionals.value as? NetworkStreamState.Success)
            ?.data
            ?.firstOrNull { it.uid == professionalId || it.id == professionalId }
        if (target != null && isSignedIn) {
            viewModelScope.launch {
                repository.incrementProfileViews(target)
            }
        }
    }

    fun revealConsentedPhone(
        professionalId: String,
        onPhoneReady: (String) -> Unit
    ) {
        val cached = _consentedPhones.value[professionalId]
        if (!cached.isNullOrBlank()) {
            onPhoneReady(cached)
            return
        }
        if (!isSignedIn) {
            requestAuthPrompt("Sign in to view verified contact numbers or call professionals.")
            return
        }
        viewModelScope.launch {
            repository.fetchConsentedPhone(professionalId)
                .onSuccess { phone ->
                    _consentedPhones.value = _consentedPhones.value + (professionalId to phone)
                    onPhoneReady(phone)
                }
                .onFailure { err ->
                    _errorMessage.value = err.localizedMessage
                        ?: "Contact phone is private until a support request is accepted."
                }
        }
    }

    fun createSupportRequest(
        input: SupportRequestInput,
        photoUris: List<Uri>,
        onSuccess: (SupportRequest) -> Unit
    ) {
        if (!isSignedIn) {
            requestAuthPrompt("Sign in to send a Support Request and track live updates.")
            return
        }
        viewModelScope.launch {
            _isSubmittingRequest.value = true
            _errorMessage.value = null
            repository.createSupportRequest(input, photoUris)
                .onSuccess { req ->
                    _actionMessage.value = "Support request sent to ${input.professional.fullName}."
                    onSuccess(req)
                }
                .onFailure { err ->
                    _errorMessage.value = err.localizedMessage ?: "Could not submit support request."
                }
            _isSubmittingRequest.value = false
        }
    }

    fun updateSupportRequestStatus(
        request: SupportRequest,
        nextStatus: SupportRequestStatus,
        statusNote: String = ""
    ) {
        if (!isSignedIn) return
        viewModelScope.launch {
            repository.updateSupportRequestStatus(request, nextStatus, statusNote)
                .onSuccess {
                    _actionMessage.value = "Request marked ${nextStatus.label}."
                }
                .onFailure { err ->
                    _errorMessage.value = err.localizedMessage ?: "Failed updating request status."
                }
        }
    }

    fun submitVerifiedReview(
        request: SupportRequest,
        overallRating: Int,
        serviceQualityRating: Int,
        serviceQualityFeedback: String,
        behaviourRating: Int,
        behaviourFeedback: String,
        technicalKnowledgeRating: Int,
        technicalKnowledgeFeedback: String,
        writtenReview: String,
        onSuccess: () -> Unit
    ) {
        if (!isSignedIn) {
            requestAuthPrompt("Sign in to submit a verified completed-job review.")
            return
        }
        viewModelScope.launch {
            _isSubmittingRequest.value = true
            repository.submitVerifiedReview(
                request = request,
                overallRating = overallRating,
                serviceQualityRating = serviceQualityRating,
                serviceQualityFeedback = serviceQualityFeedback,
                behaviourRating = behaviourRating,
                behaviourFeedback = behaviourFeedback,
                technicalKnowledgeRating = technicalKnowledgeRating,
                technicalKnowledgeFeedback = technicalKnowledgeFeedback,
                writtenReview = writtenReview
            ).onSuccess {
                _actionMessage.value = "Verified review published. Thank you!"
                onSuccess()
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "Could not publish review."
            }
            _isSubmittingRequest.value = false
        }
    }

    fun markNotificationRead(notificationId: String) {
        viewModelScope.launch {
            repository.markNotificationRead(notificationId)
        }
    }

    fun submitModerationReport(
        targetType: ReportTargetType,
        targetId: String,
        professionalId: String,
        reason: String,
        details: String,
        onSuccess: () -> Unit
    ) {
        if (!isSignedIn) {
            requestAuthPrompt("Sign in to submit a moderation report.")
            return
        }
        viewModelScope.launch {
            repository.submitModerationReport(targetType, targetId, professionalId, reason, details)
                .onSuccess {
                    _actionMessage.value = "Report submitted for Admin review."
                    onSuccess()
                }
                .onFailure { err ->
                    _errorMessage.value = err.localizedMessage ?: "Failed to submit report."
                }
        }
    }

    fun adminUpdateProfessional(
        professionalId: String,
        verificationStatus: VerificationStatus,
        documentsVerified: Boolean,
        accountStatus: AccountStatus,
        suspiciousFlagsCount: Int
    ) {
        viewModelScope.launch {
            repository.adminUpdateProfessionalModeration(
                professionalId = professionalId,
                verificationStatus = verificationStatus,
                documentsVerified = documentsVerified,
                accountStatus = accountStatus,
                suspiciousFlagsCount = suspiciousFlagsCount
            ).onSuccess {
                _actionMessage.value = "Moderation status updated."
            }.onFailure { err ->
                _errorMessage.value = err.localizedMessage ?: "Admin update failed."
            }
        }
    }

    fun adminResolveReport(
        report: ModerationReport,
        status: ReportStatus,
        note: String,
        hideReview: Boolean = false
    ) {
        viewModelScope.launch {
            repository.adminResolveReport(report, status, note, hideReview)
                .onSuccess {
                    _actionMessage.value = "Report resolved (${status.label})."
                }
                .onFailure { err ->
                    _errorMessage.value = err.localizedMessage ?: "Failed resolving report."
                }
        }
    }

    fun adminAddCatalogItem(isBrand: Boolean, item: String) {
        val clean = item.trim()
        if (clean.isBlank()) return
        val current = networkCatalog.value
        val brands = if (isBrand) (current.customBrands + clean).distinct() else current.customBrands
        val skills = if (!isBrand) (current.customSkills + clean).distinct() else current.customSkills
        viewModelScope.launch {
            repository.adminSaveCatalog(brands, skills)
                .onSuccess { _actionMessage.value = "Catalog updated." }
                .onFailure { err -> _errorMessage.value = err.localizedMessage ?: "Catalog update failed." }
        }
    }

    fun adminRemoveCatalogItem(isBrand: Boolean, item: String) {
        val current = networkCatalog.value
        val brands = if (isBrand) current.customBrands.filterNot { it == item } else current.customBrands
        val skills = if (!isBrand) current.customSkills.filterNot { it == item } else current.customSkills
        viewModelScope.launch {
            repository.adminSaveCatalog(brands, skills)
                .onSuccess { _actionMessage.value = "Catalog updated." }
                .onFailure { err -> _errorMessage.value = err.localizedMessage ?: "Catalog update failed." }
        }
    }
}
