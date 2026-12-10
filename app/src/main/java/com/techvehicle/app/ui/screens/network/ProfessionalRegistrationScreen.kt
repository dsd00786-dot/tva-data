package com.techvehicle.app.ui.screens.network

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.techvehicle.app.data.firebase.AccountIdentityService
import com.techvehicle.app.data.network.AvailabilityStatus
import com.techvehicle.app.data.network.MechanicNetworkCatalog
import com.techvehicle.app.data.network.NetworkCatalogConfig
import com.techvehicle.app.data.network.ProfessionalDraftInput
import com.techvehicle.app.data.network.ProfessionalPrivateDetails
import com.techvehicle.app.data.network.ProfessionalPublicProfile
import com.techvehicle.app.data.network.ProfessionalType
import com.techvehicle.app.data.network.ProfileCompletionCalculator
import com.techvehicle.app.data.network.SupportRequest
import com.techvehicle.app.data.network.SupportRequestStatus
import com.techvehicle.app.location.LiveLocationState
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.theme.LocalTvaColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfessionalPortalScreen(
    isSignedIn: Boolean,
    myProfile: ProfessionalPublicProfile?,
    myPrivateDetails: ProfessionalPrivateDetails?,
    incomingRequests: List<SupportRequest>,
    catalog: NetworkCatalogConfig,
    liveLocationState: LiveLocationState,
    defaultZone: String,
    isSaving: Boolean,
    isUploadingPhoto: Boolean,
    actionMessage: String?,
    errorMessage: String?,
    onRequestLiveLocation: () -> Unit,
    onUploadPhoto: (Uri, (String) -> Unit) -> Unit,
    onSaveOrPublish: (ProfessionalDraftInput, Boolean) -> Unit,
    onUpdateDashboardControls: (AvailabilityStatus, Boolean, Int, Boolean, Boolean, Double, Double) -> Unit,
    onUpdateRequestStatus: (SupportRequest, SupportRequestStatus, String) -> Unit,
    onRequestAuth: (String) -> Unit,
    onClearMessages: () -> Unit,
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    val tvaColors = LocalTvaColors.current
    var activePortalTab by rememberSaveable(myProfile?.uid) {
        mutableStateOf(if (myProfile != null) "DASHBOARD" else "REGISTER")
    }

    // Form fields hydrated once profile/privateDetails load
    var fullName by rememberSaveable { mutableStateOf("") }
    var photoUrl by rememberSaveable { mutableStateOf("") }
    var selectedType by rememberSaveable { mutableStateOf(ProfessionalType.MECHANIC) }
    var customTypeText by rememberSaveable { mutableStateOf("") }
    var phoneInput by rememberSaveable { mutableStateOf("") }
    var phoneVerified by rememberSaveable { mutableStateOf(false) }
    var verifiedPhoneDisplay by rememberSaveable { mutableStateOf("") }
    var phoneVisibility by rememberSaveable { mutableStateOf(true) }
    var email by rememberSaveable { mutableStateOf("") }
    var privateAddress by rememberSaveable { mutableStateOf("") }
    var stateName by rememberSaveable { mutableStateOf("") }
    var district by rememberSaveable { mutableStateOf("") }
    var city by rememberSaveable { mutableStateOf("") }
    var pinCode by rememberSaveable { mutableStateOf("") }
    var publicLocation by rememberSaveable { mutableStateOf("") }
    var exactLat by rememberSaveable { mutableStateOf(0.0) }
    var exactLon by rememberSaveable { mutableStateOf(0.0) }
    var locationVisibility by rememberSaveable { mutableStateOf(true) }
    var expYearsText by rememberSaveable { mutableStateOf("") }
    var workshopName by rememberSaveable { mutableStateOf("") }
    var selectedLanguages by rememberSaveable { mutableStateOf(listOf("Hindi", "English")) }
    var availability by rememberSaveable { mutableStateOf(AvailabilityStatus.ONLINE) }
    var serviceRadiusKm by rememberSaveable { mutableStateOf(25) }
    var shortDescription by rememberSaveable { mutableStateOf("") }
    var selectedCategories by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var selectedBrands by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var selectedSkills by rememberSaveable { mutableStateOf(emptyList<String>()) }
    var customBrandDraft by rememberSaveable { mutableStateOf("") }
    var customSkillDraft by rememberSaveable { mutableStateOf("") }
    var skillSearchQuery by rememberSaveable { mutableStateOf("") }
    var hydratedUid by rememberSaveable { mutableStateOf("") }
    var formError by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(myProfile?.uid, myPrivateDetails?.uid) {
        val currentUser = runCatching { Firebase.auth.currentUser }.getOrNull()
        if (currentUser?.phoneNumber?.isNotBlank() == true) {
            phoneVerified = true
            verifiedPhoneDisplay = currentUser.phoneNumber.orEmpty()
            if (phoneInput.isBlank()) {
                phoneInput = AccountIdentityService.normalizeMobileDigits(currentUser.phoneNumber.orEmpty())
            }
        }
        if (myProfile != null && hydratedUid != myProfile.uid) {
            hydratedUid = myProfile.uid
            fullName = myProfile.fullName
            photoUrl = myProfile.photoUrl
            selectedType = ProfessionalType.fromRaw(myProfile.professionalType)
            customTypeText = myProfile.customProfessionalType
            phoneVerified = myProfile.phoneVerified || phoneVerified
            phoneVisibility = myProfile.phoneVisibility
            stateName = myProfile.state
            district = myProfile.district
            city = myProfile.city
            pinCode = myProfile.pinCode
            publicLocation = myProfile.publicServiceLocation
            locationVisibility = myProfile.locationVisibility
            expYearsText = if (myProfile.experienceYears > 0) myProfile.experienceYears.toString() else ""
            workshopName = myProfile.workshopName
            selectedLanguages = myProfile.languagesKnown.ifEmpty { listOf("Hindi", "English") }
            availability = myProfile.resolvedAvailability
            serviceRadiusKm = myProfile.serviceRadiusKm
            shortDescription = myProfile.shortDescription
            selectedCategories = myProfile.vehicleCategories
            selectedBrands = myProfile.vehicleBrands
            selectedSkills = myProfile.skills
        }
        if (myPrivateDetails != null) {
            if (myPrivateDetails.phoneNumber.isNotBlank()) {
                verifiedPhoneDisplay = myPrivateDetails.phoneNumber
                if (phoneInput.isBlank()) {
                    phoneInput = AccountIdentityService.normalizeMobileDigits(myPrivateDetails.phoneNumber)
                }
            }
            if (email.isBlank()) email = myPrivateDetails.email
            if (privateAddress.isBlank()) privateAddress = myPrivateDetails.privateAddress
            if (exactLat == 0.0 && myPrivateDetails.exactLatitude != 0.0) {
                exactLat = myPrivateDetails.exactLatitude
                exactLon = myPrivateDetails.exactLongitude
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onUploadPhoto(uri) { uploadedUrl -> photoUrl = uploadedUrl }
        }
    }

    val draftInput = ProfessionalDraftInput(
        fullName = fullName,
        photoUrl = photoUrl,
        professionalType = selectedType,
        customProfessionalType = customTypeText,
        phoneNumber = verifiedPhoneDisplay.ifBlank { phoneInput },
        phoneVerified = phoneVerified,
        phoneVisibility = phoneVisibility,
        email = email,
        privateAddress = privateAddress,
        state = stateName,
        district = district,
        city = city,
        pinCode = pinCode,
        publicServiceLocation = publicLocation,
        exactLatitude = exactLat,
        exactLongitude = exactLon,
        locationVisibility = locationVisibility,
        experienceYears = expYearsText.toIntOrNull() ?: 0,
        workshopName = workshopName,
        languagesKnown = selectedLanguages,
        availabilityStatus = availability,
        pauseNewRequests = myProfile?.pauseNewRequests ?: false,
        serviceRadiusKm = serviceRadiusKm,
        shortDescription = shortDescription,
        vehicleCategories = selectedCategories,
        vehicleBrands = selectedBrands,
        skills = selectedSkills
    )
    val completion = remember(draftInput) { ProfileCompletionCalculator.compute(draftInput) }
    val availableBrands = remember(catalog.customBrands, selectedBrands) {
        (MechanicNetworkCatalog.allBrands(catalog.customBrands) + selectedBrands).distinct()
    }
    val groupedSkills = remember(skillSearchQuery, catalog.customSkills, selectedSkills) {
        val customPool = (catalog.customSkills + selectedSkills).distinct()
        MechanicNetworkCatalog.searchGroupedSkills(skillSearchQuery, customPool)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = if (myProfile != null) "Professional Portal" else "Join Mechanic & Engineer Network",
            subtitle = if (myProfile != null) "Dashboard • Profile • Service Requests" else "Verified +91 Onboarding & Discovery",
            onBack = onBack,
            onThemeClick = onThemeClick
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("engineer_onboarding_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (myProfile != null) {
                item(key = "portal_tabs") {
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        SegmentedButton(
                            selected = activePortalTab == "DASHBOARD",
                            onClick = { activePortalTab = "DASHBOARD" },
                            shape = SegmentedButtonDefaults.itemShape(0, 2),
                            modifier = Modifier.testTag("pro_tab_dashboard")
                        ) { Text("Pro Dashboard") }
                        SegmentedButton(
                            selected = activePortalTab == "REGISTER",
                            onClick = { activePortalTab = "REGISTER" },
                            shape = SegmentedButtonDefaults.itemShape(1, 2),
                            modifier = Modifier.testTag("pro_tab_edit")
                        ) { Text("Edit Profile (${completion.percentage}%)") }
                    }
                }
            }

            if (!actionMessage.isNullOrBlank()) {
                item(key = "action_msg") {
                    Surface(color = tvaColors.successSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(actionMessage, style = MaterialTheme.typography.bodySmall, color = tvaColors.success, modifier = Modifier.weight(1f))
                            TextButton(onClick = onClearMessages) { Text("OK") }
                        }
                    }
                }
            }

            val combinedErr = formError ?: errorMessage
            if (!combinedErr.isNullOrBlank()) {
                item(key = "err_msg") {
                    Surface(color = tvaColors.dangerSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(combinedErr, style = MaterialTheme.typography.bodySmall, color = tvaColors.danger, modifier = Modifier.weight(1f))
                            TextButton(onClick = { formError = null; onClearMessages() }) { Text("Dismiss") }
                        }
                    }
                }
            }

            if (activePortalTab == "DASHBOARD" && myProfile != null) {
                item(key = "pro_dashboard_content") {
                    ProfessionalDashboardContent(
                        profile = myProfile,
                        privateDetails = myPrivateDetails,
                        incomingRequests = incomingRequests,
                        onEditProfile = { activePortalTab = "REGISTER" },
                        onUpdateControls = onUpdateDashboardControls,
                        onUpdateRequestStatus = onUpdateRequestStatus
                    )
                }
            } else {
                // Completion Progress Card
                item(key = "completion_card") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_completion_card")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Profile Completion", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${completion.percentage}%", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = tvaColors.infoBlue)
                            }
                            LinearProgressIndicator(
                                progress = { (completion.percentage / 100f).coerceIn(0f, 1f) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            if (completion.missingFields.isNotEmpty()) {
                                Text(
                                    text = "Remaining: ${completion.missingFields.take(4).joinToString(", ")}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Identity & Photo
                item(key = "identity_card") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("1. Professional Identity & Verified Mobile", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(tvaColors.infoBlueSoft),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (photoUrl.isNotBlank()) {
                                        AsyncImage(
                                            model = photoUrl,
                                            contentDescription = "Profile photo",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.size(64.dp)
                                        )
                                    } else {
                                        Icon(Icons.Default.Person, contentDescription = null, tint = tvaColors.infoBlue, modifier = Modifier.size(32.dp))
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        if (!isSignedIn) {
                                            onRequestAuth("Sign in first to upload your profile photo.")
                                        } else {
                                            photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        }
                                    },
                                    enabled = !isUploadingPhoto
                                ) {
                                    if (isUploadingPhoto) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        Spacer(modifier = Modifier.width(6.dp))
                                    } else {
                                        Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    Text(if (photoUrl.isBlank()) "Upload Profile Photo" else "Change Photo")
                                }
                            }

                            OutlinedTextField(
                                value = fullName,
                                onValueChange = { fullName = it; formError = null },
                                label = { Text("Full Name *") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_name_input")
                            )

                            Text("Professional Type *", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                ProfessionalType.entries.forEach { type ->
                                    FilterChip(
                                        selected = selectedType == type,
                                        onClick = { selectedType = type },
                                        label = { Text(type.label) },
                                        modifier = Modifier.testTag("pro_type_${type.name}")
                                    )
                                }
                            }
                            if (selectedType == ProfessionalType.OTHER) {
                                OutlinedTextField(
                                    value = customTypeText,
                                    onValueChange = { customTypeText = it },
                                    label = { Text("Specify Your Role") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }

                            HorizontalDivider()

                            PhoneOtpVerificationWidget(
                                phoneInput = phoneInput,
                                onPhoneInputChange = { phoneInput = it; formError = null },
                                isPhoneVerified = phoneVerified,
                                verifiedPhoneDisplay = verifiedPhoneDisplay,
                                isLinkingFlow = isSignedIn,
                                onVerifiedSuccess = { confirmedPhone ->
                                    phoneVerified = true
                                    verifiedPhoneDisplay = confirmedPhone
                                    phoneInput = AccountIdentityService.normalizeMobileDigits(confirmedPhone)
                                }
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Allow signed-in users to call verified number", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                Switch(checked = phoneVisibility, onCheckedChange = { phoneVisibility = it })
                            }

                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email Address (Optional, Private)") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // Location & Experience
                item(key = "location_experience_card") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("2. Location, GPS & Experience", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                            OutlinedButton(
                                onClick = {
                                    onRequestLiveLocation()
                                    val geo = liveLocationState.currentLocation
                                    if (geo != null) {
                                        exactLat = geo.latitude
                                        exactLon = geo.longitude
                                        if (city.isBlank()) city = geo.city
                                        if (district.isBlank()) district = geo.city
                                        if (stateName.isBlank()) stateName = geo.state
                                        if (pinCode.isBlank()) pinCode = geo.pinCode
                                        if (publicLocation.isBlank()) publicLocation = geo.shortLabel
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (exactLat != 0.0) "GPS Locked (${"%.2f".format(exactLat)}, ${"%.2f".format(exactLon)}) • Tap to Refresh"
                                    else "Capture Current GPS Location"
                                )
                            }

                            OutlinedTextField(
                                value = privateAddress,
                                onValueChange = { privateAddress = it },
                                label = { Text("Complete Address (Private — Never Shown Publicly)") },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = city,
                                    onValueChange = { city = it },
                                    label = { Text("City") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = district,
                                    onValueChange = { district = it },
                                    label = { Text("District") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = stateName,
                                    onValueChange = { stateName = it },
                                    label = { Text("State") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = pinCode,
                                    onValueChange = { pinCode = it.filter { c -> c.isDigit() }.take(6) },
                                    label = { Text("PIN Code") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(0.8f)
                                )
                            }

                            OutlinedTextField(
                                value = publicLocation,
                                onValueChange = { publicLocation = it },
                                placeholder = { Text(defaultZone) },
                                label = { Text("Public Service Area Label (e.g. Chakan MIDC, Pune)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Show approximate zone on discovery map", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                Switch(checked = locationVisibility, onCheckedChange = { locationVisibility = it })
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = expYearsText,
                                    onValueChange = { expYearsText = it.filter { c -> c.isDigit() }.take(2) },
                                    label = { Text("Experience (Yrs)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(0.75f)
                                )
                                OutlinedTextField(
                                    value = workshopName,
                                    onValueChange = { workshopName = it },
                                    label = { Text("Workshop / Company (Opt)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.25f)
                                )
                            }

                            Text("Service Availability", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                AvailabilityStatus.entries.forEach { avail ->
                                    FilterChip(
                                        selected = availability == avail,
                                        onClick = { availability = avail },
                                        label = { Text(avail.label) }
                                    )
                                }
                            }

                            Text("Service Radius (km)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                MechanicNetworkCatalog.SERVICE_RADII_KM.forEach { km ->
                                    FilterChip(
                                        selected = serviceRadiusKm == km,
                                        onClick = { serviceRadiusKm = km },
                                        label = { Text("$km km") }
                                    )
                                }
                            }

                            Text("Languages Known", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                MechanicNetworkCatalog.LANGUAGES_CATALOG.forEach { lang ->
                                    val chosen = lang in selectedLanguages
                                    FilterChip(
                                        selected = chosen,
                                        onClick = {
                                            selectedLanguages = if (chosen) selectedLanguages - lang else selectedLanguages + lang
                                        },
                                        label = { Text(lang) }
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = shortDescription,
                                onValueChange = { shortDescription = it.take(800) },
                                label = { Text("Short Professional Description") },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                // 3. Vehicle Categories & Brands (strictly independent of skills!)
                item(key = "categories_brands_card") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("3. Vehicle Categories & Supported Brands", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                MechanicNetworkCatalog.VEHICLE_CATEGORIES.forEach { cat ->
                                    val sel = cat in selectedCategories
                                    FilterChip(
                                        selected = sel,
                                        onClick = { selectedCategories = if (sel) selectedCategories - cat else selectedCategories + cat },
                                        label = { Text(cat) },
                                        modifier = Modifier.testTag("reg_cat_$cat")
                                    )
                                }
                            }

                            HorizontalDivider()

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Vehicle Brands (${selectedBrands.size} selected)", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                val allSelected = availableBrands.isNotEmpty() && selectedBrands.containsAll(availableBrands)
                                TextButton(
                                    onClick = {
                                        selectedBrands = if (allSelected) emptyList() else availableBrands
                                    },
                                    modifier = Modifier.testTag("brands_select_all_btn")
                                ) {
                                    Text(if (allSelected) "Clear All" else "Select All")
                                }
                            }

                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                availableBrands.forEach { brand ->
                                    val sel = brand in selectedBrands
                                    FilterChip(
                                        selected = sel,
                                        onClick = { selectedBrands = if (sel) selectedBrands - brand else selectedBrands + brand },
                                        label = { Text(brand) },
                                        modifier = Modifier.testTag("reg_brand_$brand")
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = customBrandDraft,
                                    onValueChange = { customBrandDraft = it },
                                    label = { Text("Add Custom Brand (Other)") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedButton(
                                    onClick = {
                                        val b = customBrandDraft.trim()
                                        if (b.isNotBlank() && b !in selectedBrands) {
                                            selectedBrands = selectedBrands + b
                                            customBrandDraft = ""
                                        }
                                    }
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text("Add")
                                }
                            }
                        }
                    }
                }

                // 4. Searchable Multi-Select Skills & Services
                item(key = "skills_card") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("4. Technical Skills & Services (${selectedSkills.size} selected)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            OutlinedTextField(
                                value = skillSearchQuery,
                                onValueChange = { skillSearchQuery = it },
                                placeholder = { Text("Search ECU, Hydraulic, EV BMS, DPF…") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("skills_search_input")
                            )

                            groupedSkills.forEach { group ->
                                Text(group.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = tvaColors.infoBlue)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    group.skills.forEach { skill ->
                                        val sel = skill in selectedSkills
                                        FilterChip(
                                            selected = sel,
                                            onClick = { selectedSkills = if (sel) selectedSkills - skill else selectedSkills + skill },
                                            label = { Text(skill) },
                                            modifier = Modifier.testTag("reg_skill_$skill")
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = customSkillDraft,
                                    onValueChange = { customSkillDraft = it },
                                    label = { Text("Add Custom Skill") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("custom_skill_input")
                                )
                                OutlinedButton(
                                    onClick = {
                                        val s = customSkillDraft.trim()
                                        if (s.isNotBlank() && s !in selectedSkills) {
                                            selectedSkills = selectedSkills + s
                                            customSkillDraft = ""
                                        }
                                    },
                                    modifier = Modifier.testTag("custom_skill_add_btn")
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Text("Add")
                                }
                            }
                        }
                    }
                }

                // Save Draft & Publish Actions
                item(key = "submit_actions") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (!isSignedIn) {
                                    onRequestAuth("Sign in with Google or Mobile OTP to save your draft profile.")
                                    return@OutlinedButton
                                }
                                if (fullName.trim().length < 2) {
                                    formError = "Please enter your full name (at least 2 characters)."
                                    return@OutlinedButton
                                }
                                formError = null
                                onSaveOrPublish(draftInput, false)
                            },
                            enabled = !isSaving,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("onboarding_save_draft_button")
                        ) {
                            Text("Save Draft")
                        }

                        Button(
                            onClick = {
                                if (!isSignedIn) {
                                    onRequestAuth("Sign in and verify your +91 mobile number via OTP before publishing.")
                                    return@Button
                                }
                                if (fullName.trim().length < 2) {
                                    formError = "Please enter your full name (at least 2 characters)."
                                    return@Button
                                }
                                if (!phoneVerified) {
                                    formError = "Complete Firebase SMS OTP mobile verification before publishing."
                                    return@Button
                                }
                                if (selectedCategories.isEmpty()) {
                                    formError = "Select at least one vehicle category."
                                    return@Button
                                }
                                if (selectedSkills.isEmpty()) {
                                    formError = "Select at least one technical skill."
                                    return@Button
                                }
                                formError = null
                                onSaveOrPublish(draftInput, true)
                            },
                            enabled = !isSaving,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = tvaColors.accentAmber,
                                contentColor = tvaColors.onAccentAmber
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.2f)
                                .testTag("onboarding_submit_button")
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                            } else {
                                Text("Publish Profile", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}
