package com.techvehicle.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.HomeRepairService
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.clickable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.Storefront
import com.techvehicle.app.R
import com.techvehicle.app.data.catalog.MarketplaceAndLibraryData
import com.techvehicle.app.data.local.ServiceBookingEntity
import com.techvehicle.app.data.model.FieldEngineer
import com.techvehicle.app.data.model.HomeServiceItem
import com.techvehicle.app.data.model.MapsLookupState
import com.techvehicle.app.data.model.NearbyProviderType
import com.techvehicle.app.data.model.NearbyServiceProvider
import com.techvehicle.app.data.network.NetworkCatalogConfig
import com.techvehicle.app.data.network.NetworkSearchFilters
import com.techvehicle.app.data.network.NetworkStreamState
import com.techvehicle.app.data.network.ProfessionalPublicProfile
import com.techvehicle.app.data.network.ProfessionalWithDistance
import com.techvehicle.app.location.DistanceCalculator
import com.techvehicle.app.location.LiveLocationState
import com.techvehicle.app.ui.components.LiveLocationSummaryCard
import com.techvehicle.app.ui.components.dialPhoneNumber
import com.techvehicle.app.ui.components.openExternalUrl
import com.techvehicle.app.ui.components.openGoogleMapsDirections
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.screens.network.mechanicNetworkDiscoverySection
import com.techvehicle.app.ui.theme.LocalTvaColors
import java.net.URLEncoder

@Composable
fun ServicesScreen(
    initialTab: String = "ENGINEERS",
    prefillIssue: String = "",
    selectedLocationHub: String,
    bookings: List<ServiceBookingEntity>,
    onCreateBooking: (
        bookingType: String,
        providerOrServiceName: String,
        machineOrCategory: String,
        issueSummary: String,
        urgency: String
    ) -> Unit,
    onDeleteBooking: (String) -> Unit,
    mapsLookupState: MapsLookupState = MapsLookupState.Idle,
    onSearchMapsGrounding: (String) -> Unit = {},
    onClearMapsGrounding: () -> Unit = {},
    onThemeClick: (() -> Unit)? = null,
    liveLocationState: LiveLocationState = LiveLocationState(),
    nearbyEngineers: List<FieldEngineer> = MarketplaceAndLibraryData.fieldEngineers,
    nearbyProviders: List<NearbyServiceProvider> = MarketplaceAndLibraryData.nearbyProviders,
    onRequestLiveLocation: () -> Unit = {},
    onOpenLocationPicker: (() -> Unit)? = null,
    initialProviderFilter: String = "ALL",
    networkStreamState: NetworkStreamState<List<ProfessionalPublicProfile>>? = null,
    networkFilteredPros: List<ProfessionalWithDistance> = emptyList(),
    networkFilters: NetworkSearchFilters = NetworkSearchFilters(),
    networkCatalog: NetworkCatalogConfig = NetworkCatalogConfig(),
    unreadNetworkNotificationsCount: Int = 0,
    hasMyProProfile: Boolean = false,
    isAdminUser: Boolean = false,
    onUpdateNetworkFilters: ((NetworkSearchFilters) -> NetworkSearchFilters) -> Unit = {},
    onClearNetworkFilters: () -> Unit = {},
    onOpenProPortal: () -> Unit = {},
    onOpenRequestsAndAlerts: () -> Unit = {},
    onOpenNetworkAdmin: () -> Unit = {},
    onOpenProProfile: (ProfessionalPublicProfile) -> Unit = {},
    onContactNetworkPro: (ProfessionalPublicProfile) -> Unit = {},
    onSendNetworkRequest: (ProfessionalPublicProfile) -> Unit = {}
) {
    val context = LocalContext.current
    val tvaColors = LocalTvaColors.current

    var activeTab by rememberSaveable(initialTab) { mutableStateOf(initialTab) } // ENGINEERS or HOME_REPAIRS
    var selectedHomeCategory by rememberSaveable { mutableStateOf("ALL") }
    var selectedProviderFilter by rememberSaveable(initialProviderFilter) { mutableStateOf(initialProviderFilter) } // ALL, MECHANIC, GARAGE, SPARE_PARTS
    var mapsQueryInput by rememberSaveable { mutableStateOf("") }
    var isNetworkMapView by rememberSaveable { mutableStateOf(false) }
    var showNetworkFilters by rememberSaveable { mutableStateOf(false) }

    var pendingEngineer by remember { mutableStateOf<FieldEngineer?>(null) }
    var pendingProvider by remember { mutableStateOf<NearbyServiceProvider?>(null) }
    var pendingHomeService by remember { mutableStateOf<HomeServiceItem?>(null) }

    // Auto-open dispatch dialog if prefillIssue was passed from Diagnostics/SOS
    var showPrefillDispatch by rememberSaveable(prefillIssue) {
        mutableStateOf(prefillIssue.isNotBlank())
    }

    val homeCategories = listOf(
        "ALL" to "All Repairs",
        "ELECTRICAL" to "Electrical",
        "HVAC" to "AC & Cooling",
        "PLUMBING" to "Plumbing",
        "GENERATOR_SOLAR" to "Solar & Genset"
    )

    val filteredHomeServices = MarketplaceAndLibraryData.homeRepairServices.filter { item ->
        selectedHomeCategory == "ALL" || item.category == selectedHomeCategory
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = stringResource(R.string.services_title),
            subtitle = selectedLocationHub,
            locationLabel = selectedLocationHub,
            onLocationClick = onOpenLocationPicker,
            onThemeClick = onThemeClick
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("services_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LiveLocationSummaryCard(
                    liveLocationState = liveLocationState,
                    selectedHub = selectedLocationHub,
                    onRequestLiveLocation = onRequestLiveLocation,
                    onOpenHubPicker = onOpenLocationPicker,
                    modifier = Modifier.testTag("services_live_location_card")
                )
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = activeTab == "ENGINEERS",
                        onClick = { activeTab = "ENGINEERS" },
                        shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                        icon = {
                            Icon(Icons.Default.Engineering, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        modifier = Modifier.testTag("services_tab_engineers")
                    ) {
                        Text(stringResource(R.string.services_tab_engineers), maxLines = 1)
                    }
                    SegmentedButton(
                        selected = activeTab == "HOME_REPAIRS",
                        onClick = { activeTab = "HOME_REPAIRS" },
                        shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                        icon = {
                            Icon(Icons.Default.HomeRepairService, contentDescription = null, modifier = Modifier.size(18.dp))
                        },
                        modifier = Modifier.testTag("services_tab_home_repairs")
                    ) {
                        Text(stringResource(R.string.services_tab_home_repairs), maxLines = 1)
                    }
                }
            }

            // Live Google Maps Grounding Card (gemini-4-hydrogen + Tool.googleMaps)
            item(key = "maps_grounding_section") {
                GoogleMapsGroundingCard(
                    selectedLocationHub = selectedLocationHub,
                    queryInput = mapsQueryInput,
                    onQueryChange = { mapsQueryInput = it },
                    lookupState = mapsLookupState,
                    onSearch = { query ->
                        val effective = query.trim().ifBlank { "Authorized automotive & JCB heavy equipment workshops" }
                        mapsQueryInput = effective
                        onSearchMapsGrounding(effective)
                    },
                    onClear = {
                        mapsQueryInput = ""
                        onClearMapsGrounding()
                    },
                    onOpenPlaceUrl = { url -> openExternalUrl(context, url) }
                )
            }

            if (bookings.isNotEmpty()) {
                item {
                    Surface(
                        color = tvaColors.successSoft,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = tvaColors.success,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Active Dispatch & Service Bookings (${bookings.size})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            bookings.forEach { booking ->
                                BookingTrackerItem(
                                    booking = booking,
                                    onCancel = { onDeleteBooking(booking.id) }
                                )
                            }
                        }
                    }
                }
            }

            if (activeTab == "ENGINEERS") {
                item {
                    val providerFilters = listOf(
                        "ALL" to stringResource(R.string.nearby_filter_all),
                        "MECHANIC" to stringResource(R.string.nearby_filter_mechanics),
                        "GARAGE" to stringResource(R.string.nearby_filter_garages),
                        "SPARE_PARTS" to stringResource(R.string.nearby_filter_spare_parts)
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(providerFilters) { (key, label) ->
                            FilterChip(
                                selected = selectedProviderFilter == key,
                                onClick = { selectedProviderFilter = key },
                                label = { Text(label) },
                                modifier = Modifier.testTag("nearby_filter_$key")
                            )
                        }
                    }
                }

                if (networkStreamState != null &&
                    (selectedProviderFilter == "ALL" || selectedProviderFilter == "MECHANIC")
                ) {
                    mechanicNetworkDiscoverySection(
                        streamState = networkStreamState,
                        filteredPros = networkFilteredPros,
                        filters = networkFilters,
                        catalog = networkCatalog,
                        isMapView = isNetworkMapView,
                        showExpandedFilters = showNetworkFilters,
                        userLat = liveLocationState.currentLocation?.latitude,
                        userLon = liveLocationState.currentLocation?.longitude,
                        unreadNotificationsCount = unreadNetworkNotificationsCount,
                        hasMyProProfile = hasMyProProfile,
                        isAdminUser = isAdminUser,
                        onToggleMapView = { isNetworkMapView = it },
                        onToggleFiltersPanel = { showNetworkFilters = !showNetworkFilters },
                        onUpdateFilters = onUpdateNetworkFilters,
                        onClearFilters = onClearNetworkFilters,
                        onOpenProPortal = onOpenProPortal,
                        onOpenRequestsAndAlerts = onOpenRequestsAndAlerts,
                        onOpenAdmin = onOpenNetworkAdmin,
                        onOpenProfile = onOpenProProfile,
                        onContactPro = onContactNetworkPro,
                        onSendRequest = onSendNetworkRequest
                    )
                }

                val filteredNearbyProviders = nearbyProviders.filter { provider ->
                    when (selectedProviderFilter) {
                        "MECHANIC" -> provider.providerType == NearbyProviderType.MECHANIC
                        "GARAGE" -> provider.providerType == NearbyProviderType.GARAGE
                        "SPARE_PARTS" -> provider.providerType == NearbyProviderType.SPARE_PARTS
                        else -> true
                    }
                }

                items(filteredNearbyProviders, key = { it.id }) { provider ->
                    NearbyServiceProviderCard(
                        provider = provider,
                        onCall = { dialPhoneNumber(context, provider.phoneNumber) },
                        onDirections = {
                            openGoogleMapsDirections(
                                context = context,
                                latitude = provider.latitude,
                                longitude = provider.longitude,
                                label = provider.name
                            )
                        },
                        onBookOrContact = { pendingProvider = provider }
                    )
                }

                if (selectedProviderFilter == "ALL" || selectedProviderFilter == "MECHANIC") {
                    items(nearbyEngineers, key = { it.id }) { engineer ->
                        EngineerCard(
                            engineer = engineer,
                            onCall = { dialPhoneNumber(context, engineer.phoneNumber) },
                            onWhatsApp = {
                                val cleanPhone = engineer.phoneNumber.replace("+", "")
                                val msg = URLEncoder.encode(
                                    "Hello ${engineer.name}, requesting TVA field assistance near $selectedLocationHub.",
                                    "UTF-8"
                                )
                                openExternalUrl(context, "https://wa.me/$cleanPhone?text=$msg")
                            },
                            onDispatch = { pendingEngineer = engineer }
                        )
                    }
                }
            } else {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(homeCategories) { (key, label) ->
                            FilterChip(
                                selected = selectedHomeCategory == key,
                                onClick = { selectedHomeCategory = key },
                                label = { Text(label) },
                                modifier = Modifier.testTag("home_service_chip_$key")
                            )
                        }
                    }
                }

                items(filteredHomeServices, key = { it.id }) { service ->
                    HomeServiceCard(
                        service = service,
                        onBook = { pendingHomeService = service }
                    )
                }
            }
        }
    }

    if (showPrefillDispatch) {
        val leadEngineer = MarketplaceAndLibraryData.fieldEngineers.first()
        ServiceBookingDialog(
            title = "Dispatch Recovery Van",
            providerLabel = "${leadEngineer.name} (${leadEngineer.role})",
            defaultMachineOrCategory = "JCB / EV / CRDi Breakdown",
            defaultIssue = prefillIssue,
            defaultEmergency = true,
            onDismiss = { showPrefillDispatch = false },
            onConfirm = { machine, issue, isEmergency ->
                onCreateBooking(
                    "MOBILE_ENGINEER",
                    leadEngineer.name,
                    machine,
                    issue,
                    if (isEmergency) "EMERGENCY" else "SCHEDULED"
                )
                showPrefillDispatch = false
            }
        )
    }

    pendingEngineer?.let { engineer ->
        ServiceBookingDialog(
            title = "Book Field Engineer",
            providerLabel = "${engineer.name} • ${engineer.zoneName}",
            defaultMachineOrCategory = engineer.specialties.firstOrNull() ?: "Heavy / Automotive",
            defaultIssue = prefillIssue,
            defaultEmergency = false,
            onDismiss = { pendingEngineer = null },
            onConfirm = { machine, issue, isEmergency ->
                onCreateBooking(
                    "MOBILE_ENGINEER",
                    engineer.name,
                    machine,
                    issue,
                    if (isEmergency) "EMERGENCY" else "SCHEDULED"
                )
                pendingEngineer = null
            }
        )
    }

    pendingProvider?.let { provider ->
        ServiceBookingDialog(
            title = when (provider.providerType) {
                NearbyProviderType.MECHANIC -> "Dispatch Mechanic"
                NearbyProviderType.GARAGE -> "Book Garage Bay"
                NearbyProviderType.SPARE_PARTS -> "Reserve Spare Parts"
            },
            providerLabel = "${provider.name} • ${provider.area}, ${provider.city} (${DistanceCalculator.formatDistance(provider.distanceKm)})",
            defaultMachineOrCategory = provider.specialties.firstOrNull() ?: "Automotive / JCB",
            defaultIssue = prefillIssue,
            defaultEmergency = false,
            onDismiss = { pendingProvider = null },
            onConfirm = { machine, issue, isEmergency ->
                onCreateBooking(
                    provider.providerType.name,
                    provider.name,
                    machine,
                    issue,
                    if (isEmergency) "EMERGENCY" else "SCHEDULED"
                )
                pendingProvider = null
            }
        )
    }

    pendingHomeService?.let { service ->
        ServiceBookingDialog(
            title = "Schedule Home / Workshop Service",
            providerLabel = "${service.name} (${service.estimatedCostRange})",
            defaultMachineOrCategory = service.categoryLabel,
            defaultIssue = service.shortDesc,
            defaultEmergency = false,
            onDismiss = { pendingHomeService = null },
            onConfirm = { category, issue, isEmergency ->
                onCreateBooking(
                    "HOME_REPAIR",
                    service.name,
                    category,
                    issue,
                    if (isEmergency) "EMERGENCY" else "SCHEDULED"
                )
                pendingHomeService = null
            }
        )
    }
}

@Composable
private fun BookingTrackerItem(
    booking: ServiceBookingEntity,
    onCancel: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(12.dp))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = booking.providerOrServiceName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(
                        color = if (booking.urgency == "EMERGENCY") tvaColors.dangerSoft else tvaColors.infoBlueSoft,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = booking.urgency,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (booking.urgency == "EMERGENCY") tvaColors.danger else tvaColors.infoBlue,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = "${booking.machineOrCategory} • ${booking.customerLocation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (booking.issueSummary.isNotBlank()) {
                    Text(
                        text = booking.issueSummary,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
            IconButton(
                onClick = onCancel,
                modifier = Modifier.testTag("cancel_booking_${booking.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Cancel booking",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EngineerCard(
    engineer: FieldEngineer,
    onCall: () -> Unit,
    onWhatsApp: () -> Unit,
    onDispatch: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(16.dp))
            .testTag("engineer_card_${engineer.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = engineer.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (engineer.verified) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Verified specialist",
                                tint = tvaColors.infoBlue,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Text(
                        text = engineer.role,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "${engineer.zoneName} • ${DistanceCalculator.formatDistance(engineer.distanceKm)} away",
                        style = MaterialTheme.typography.bodySmall,
                        color = tvaColors.success,
                        fontWeight = FontWeight.Medium
                    )
                }

                Surface(
                    color = tvaColors.accentAmberSoft,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = tvaColors.accentAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${engineer.rating} (${engineer.reviewCount})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                engineer.specialties.forEach { spec ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = spec,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("call_engineer_${engineer.id}"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Call")
                }
                OutlinedButton(
                    onClick = onWhatsApp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("whatsapp_engineer_${engineer.id}"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("WhatsApp")
                }
                Button(
                    onClick = onDispatch,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tvaColors.accentAmber,
                        contentColor = tvaColors.onAccentAmber
                    ),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("dispatch_engineer_${engineer.id}"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Dispatch")
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NearbyServiceProviderCard(
    provider: NearbyServiceProvider,
    onCall: () -> Unit,
    onDirections: () -> Unit,
    onBookOrContact: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    val typeLabel = when (provider.providerType) {
        NearbyProviderType.MECHANIC -> stringResource(R.string.nearby_filter_mechanics)
        NearbyProviderType.GARAGE -> stringResource(R.string.nearby_filter_garages)
        NearbyProviderType.SPARE_PARTS -> stringResource(R.string.nearby_filter_spare_parts)
    }
    val typeBg = when (provider.providerType) {
        NearbyProviderType.MECHANIC -> tvaColors.accentAmberSoft
        NearbyProviderType.GARAGE -> tvaColors.infoBlueSoft
        NearbyProviderType.SPARE_PARTS -> tvaColors.successSoft
    }
    val typeFg = when (provider.providerType) {
        NearbyProviderType.MECHANIC -> tvaColors.warning
        NearbyProviderType.GARAGE -> tvaColors.infoBlue
        NearbyProviderType.SPARE_PARTS -> tvaColors.success
    }
    val typeIcon = when (provider.providerType) {
        NearbyProviderType.MECHANIC -> Icons.Default.Engineering
        NearbyProviderType.GARAGE -> Icons.Default.Garage
        NearbyProviderType.SPARE_PARTS -> Icons.Default.Storefront
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(16.dp))
            .testTag("nearby_provider_card_${provider.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = typeBg,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = typeIcon,
                                contentDescription = null,
                                tint = typeFg,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = typeLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = typeFg
                            )
                        }
                    }

                    if (provider.isOpen24x7) {
                        Surface(
                            color = tvaColors.successSoft,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.nearby_open_24x7),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = tvaColors.success,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                Surface(
                    color = tvaColors.successSoft,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = DistanceCalculator.formatDistance(provider.distanceKm),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = tvaColors.success,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                            .testTag("provider_distance_${provider.id}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = provider.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                if (provider.verified) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.Verified,
                        contentDescription = "Verified",
                        tint = tvaColors.infoBlue,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = provider.specialtyRole,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${provider.address}, ${provider.area}, ${provider.city}, ${provider.state} - ${provider.pinCode}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Star,
                    contentDescription = null,
                    tint = tvaColors.accentAmber,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "${provider.rating} (${provider.reviewCount} reviews)",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                provider.specialties.forEach { spec ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = spec,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCall,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("call_provider_${provider.id}"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.home_call_cta))
                }
                OutlinedButton(
                    onClick = onDirections,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("directions_provider_${provider.id}"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.nearby_directions_cta), maxLines = 1)
                }
                Button(
                    onClick = onBookOrContact,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tvaColors.accentAmber,
                        contentColor = tvaColors.onAccentAmber
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("book_provider_${provider.id}"),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = if (provider.providerType == NearbyProviderType.SPARE_PARTS) "Reserve" else "Book",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeServiceCard(
    service: HomeServiceItem,
    onBook: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(16.dp))
            .testTag("home_service_card_${service.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        color = tvaColors.infoBlueSoft,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = service.categoryLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = tvaColors.infoBlue,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = service.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = service.estimatedCostRange,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = tvaColors.success
                    )
                    Text(
                        text = service.turnaroundTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = service.shortDesc,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))
            service.inclusions.forEach { inc ->
                Text(
                    text = "• $inc",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${service.warrantyDays}-Day Service Warranty",
                    style = MaterialTheme.typography.labelMedium,
                    color = tvaColors.infoBlue
                )
                Button(
                    onClick = onBook,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tvaColors.accentAmber,
                        contentColor = tvaColors.onAccentAmber
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("book_home_service_${service.id}")
                ) {
                    Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Book Technician")
                }
            }
        }
    }
}

@Composable
private fun ServiceBookingDialog(
    title: String,
    providerLabel: String,
    defaultMachineOrCategory: String,
    defaultIssue: String,
    defaultEmergency: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (machineOrCategory: String, issue: String, isEmergency: Boolean) -> Unit
) {
    var machineField by rememberSaveable { mutableStateOf(defaultMachineOrCategory) }
    var issueField by rememberSaveable { mutableStateOf(defaultIssue) }
    var isEmergency by rememberSaveable { mutableStateOf(defaultEmergency) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = providerLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedTextField(
                    value = machineField,
                    onValueChange = { machineField = it },
                    label = { Text("Machine / Equipment / System") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_machine_input")
                )
                OutlinedTextField(
                    value = issueField,
                    onValueChange = { issueField = it },
                    label = { Text("Fault / Symptoms / Instructions") },
                    minLines = 2,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_issue_input")
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Priority Emergency Dispatch", style = MaterialTheme.typography.bodyMedium)
                    Switch(
                        checked = isEmergency,
                        onCheckedChange = { isEmergency = it },
                        modifier = Modifier.testTag("booking_emergency_switch")
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirm(
                        machineField.ifBlank { defaultMachineOrCategory },
                        issueField.ifBlank { "Standard inspection & troubleshooting requested" },
                        isEmergency
                    )
                },
                modifier = Modifier.testTag("booking_confirm_button")
            ) {
                Text("Confirm Dispatch")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
private fun GoogleMapsGroundingCard(
    selectedLocationHub: String,
    queryInput: String,
    onQueryChange: (String) -> Unit,
    lookupState: MapsLookupState,
    onSearch: (String) -> Unit,
    onClear: () -> Unit,
    onOpenPlaceUrl: (String) -> Unit
) {
    val tvaColors = LocalTvaColors.current
    val quickCategories = listOf(
        "JCB Hydraulic Workshop",
        "EV Fast Chargers",
        "OEM Spares Dealer",
        "24/7 Truck Towing"
    )

    Card(
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(
                shape = RoundedCornerShape(18.dp),
                accentGlow = tvaColors.success
            )
            .testTag("maps_grounding_card")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = tvaColors.success,
                        modifier = Modifier.size(22.dp)
                    )
                    Column {
                        Text(
                            text = "Live Google Maps Locator",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Near $selectedLocationHub • ${com.techvehicle.app.data.firebase.FirebaseAiConfig.Models.MAPS_GROUNDING}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Surface(
                    color = tvaColors.successSoft,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "MAPS LIVE",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = tvaColors.success,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = queryInput,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("maps_search_input"),
                    placeholder = {
                        Text(
                            text = "Find workshops, EV chargers, spares...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp))
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = { onSearch(queryInput) }
                    ),
                    shape = RoundedCornerShape(12.dp)
                )

                Button(
                    onClick = { onSearch(queryInput) },
                    enabled = lookupState !is MapsLookupState.Loading,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tvaColors.success,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("maps_search_button")
                ) {
                    Text("Find", fontWeight = FontWeight.Bold)
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(quickCategories.size) { index ->
                    val label = quickCategories[index]
                    FilterChip(
                        selected = queryInput.equals(label, ignoreCase = true),
                        onClick = { onSearch(label) },
                        label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                        modifier = Modifier.testTag("maps_quick_chip_$index")
                    )
                }
            }

            when (lookupState) {
                is MapsLookupState.Idle -> {
                    Text(
                        text = "Tap a category or enter a query for real-time Google Maps results grounded to $selectedLocationHub.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                is MapsLookupState.Loading -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.testTag("maps_loading_indicator")
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = tvaColors.success
                        )
                        Text(
                            text = "Querying live Google Maps places near $selectedLocationHub...",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }

                is MapsLookupState.Error -> {
                    Surface(
                        color = tvaColors.dangerSoft,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, tvaColors.danger.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("maps_error_banner")
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = tvaColors.danger,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = lookupState.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = tvaColors.danger,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { onSearch(queryInput) },
                                modifier = Modifier.testTag("maps_retry_button")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Retry")
                            }
                        }
                    }
                }

                is MapsLookupState.Success -> {
                    val result = lookupState.result
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Results for \"${result.query}\"",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = tvaColors.success
                        )
                        IconButton(
                            onClick = onClear,
                            modifier = Modifier.testTag("maps_clear_button")
                        ) {
                            Icon(Icons.Default.Close, contentDescription = "Clear Maps results")
                        }
                    }

                    Text(
                        text = result.summaryText,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    result.places.forEachIndexed { idx, place ->
                        Surface(
                            color = tvaColors.successSoft,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, tvaColors.success.copy(alpha = 0.4f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    val encoded = URLEncoder.encode(place.title, "UTF-8")
                                    val target = place.uri.ifBlank {
                                        "https://www.google.com/maps/search/?api=1&query=$encoded"
                                    }
                                    onOpenPlaceUrl(target)
                                }
                                .testTag("maps_result_place_$idx")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.LocationOn,
                                    contentDescription = null,
                                    tint = tvaColors.success,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = place.title,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                    contentDescription = "Open place in Google Maps",
                                    tint = tvaColors.infoBlue,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
