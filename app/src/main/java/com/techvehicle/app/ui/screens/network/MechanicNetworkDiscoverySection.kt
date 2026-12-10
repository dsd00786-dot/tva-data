package com.techvehicle.app.ui.screens.network

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.LocationCity
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.techvehicle.app.data.network.AvailabilityStatus
import com.techvehicle.app.data.network.MechanicNetworkCatalog
import com.techvehicle.app.data.network.NetworkCatalogConfig
import com.techvehicle.app.data.network.NetworkSearchFilters
import com.techvehicle.app.data.network.NetworkStreamState
import com.techvehicle.app.data.network.ProfessionalPublicProfile
import com.techvehicle.app.data.network.ProfessionalWithDistance
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.LocalTvaColors

@Suppress("LongParameterList")
fun LazyListScope.mechanicNetworkDiscoverySection(
    streamState: NetworkStreamState<List<ProfessionalPublicProfile>>,
    filteredPros: List<ProfessionalWithDistance>,
    filters: NetworkSearchFilters,
    catalog: NetworkCatalogConfig,
    isMapView: Boolean,
    showExpandedFilters: Boolean,
    userLat: Double?,
    userLon: Double?,
    unreadNotificationsCount: Int,
    hasMyProProfile: Boolean,
    isAdminUser: Boolean,
    onToggleMapView: (Boolean) -> Unit,
    onToggleFiltersPanel: () -> Unit,
    onUpdateFilters: ((NetworkSearchFilters) -> NetworkSearchFilters) -> Unit,
    onClearFilters: () -> Unit,
    onOpenProPortal: () -> Unit,
    onOpenRequestsAndAlerts: () -> Unit,
    onOpenAdmin: () -> Unit,
    onOpenProfile: (ProfessionalPublicProfile) -> Unit,
    onContactPro: (ProfessionalPublicProfile) -> Unit,
    onSendRequest: (ProfessionalPublicProfile) -> Unit
) {
    item(key = "network_header_strip") {
        NetworkQuickPortalStrip(
            hasMyProProfile = hasMyProProfile,
            unreadCount = unreadNotificationsCount,
            isAdminUser = isAdminUser,
            onOpenProPortal = onOpenProPortal,
            onOpenRequestsAndAlerts = onOpenRequestsAndAlerts,
            onOpenAdmin = onOpenAdmin
        )
    }

    item(key = "network_search_and_filters") {
        NetworkSearchAndFilterControls(
            filters = filters,
            catalog = catalog,
            isMapView = isMapView,
            showExpandedFilters = showExpandedFilters,
            hasGpsFix = userLat != null && userLon != null,
            onToggleMapView = onToggleMapView,
            onToggleFiltersPanel = onToggleFiltersPanel,
            onUpdateFilters = onUpdateFilters,
            onClearFilters = onClearFilters
        )
    }

    when (streamState) {
        is NetworkStreamState.Loading -> {
            item(key = "network_loading") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Text(
                            text = "Syncing verified Mechanic & Engineer Network…",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
        is NetworkStreamState.Error -> {
            item(key = "network_error") {
                Surface(
                    color = MaterialTheme.colorScheme.errorContainer,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = streamState.message,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
        is NetworkStreamState.Success -> {
            if (isMapView) {
                item(key = "network_map_view") {
                    NetworkInteractiveMapCard(
                        professionals = filteredPros,
                        userLat = userLat,
                        userLon = userLon,
                        radiusKm = filters.maxDistanceKm,
                        onViewProfile = onOpenProfile,
                        onSendRequest = onSendRequest
                    )
                }
            } else if (filteredPros.isEmpty()) {
                item(key = "network_empty") {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("network_empty_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "No published network professionals match yet",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Adjust your distance radius, search another City / PIN code, or register as a Mechanic / Engineer to appear live on the network.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = onClearFilters) {
                                    Text("Reset Filters")
                                }
                                Button(onClick = onOpenProPortal) {
                                    Text("Register as Pro")
                                }
                            }
                        }
                    }
                }
            } else {
                items(filteredPros, key = { "net_pro_${it.profile.uid}" }) { item ->
                    NetworkProfessionalCard(
                        item = item,
                        onViewProfile = { onOpenProfile(item.profile) },
                        onContact = { onContactPro(item.profile) },
                        onSendRequest = { onSendRequest(item.profile) }
                    )
                }
            }
        }
    }
}

@Composable
private fun NetworkQuickPortalStrip(
    hasMyProProfile: Boolean,
    unreadCount: Int,
    isAdminUser: Boolean,
    onOpenProPortal: () -> Unit,
    onOpenRequestsAndAlerts: () -> Unit,
    onOpenAdmin: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(16.dp), accentGlow = tvaColors.infoBlue)
            .testTag("network_portal_strip")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Mechanic & Engineer Network",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Verified +91 technicians, ECU & JCB experts",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (isAdminUser) {
                    OutlinedButton(
                        onClick = onOpenAdmin,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("network_admin_btn")
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Admin")
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onOpenProPortal,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tvaColors.accentAmber,
                        contentColor = tvaColors.onAccentAmber
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("network_pro_portal_btn")
                ) {
                    Icon(Icons.Default.Engineering, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (hasMyProProfile) "Pro Dashboard" else "Join Network",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onOpenRequestsAndAlerts,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("network_requests_btn")
                ) {
                    BadgedBox(
                        badge = {
                            if (unreadCount > 0) {
                                Badge { Text("$unreadCount") }
                            }
                        }
                    ) {
                        Icon(Icons.Default.Assignment, contentDescription = null, modifier = Modifier.size(16.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Requests", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun NetworkSearchAndFilterControls(
    filters: NetworkSearchFilters,
    catalog: NetworkCatalogConfig,
    isMapView: Boolean,
    showExpandedFilters: Boolean,
    hasGpsFix: Boolean,
    onToggleMapView: (Boolean) -> Unit,
    onToggleFiltersPanel: () -> Unit,
    onUpdateFilters: ((NetworkSearchFilters) -> NetworkSearchFilters) -> Unit,
    onClearFilters: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    val allBrands = MechanicNetworkCatalog.allBrands(catalog.customBrands)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = filters.query,
                onValueChange = { q -> onUpdateFilters { it.copy(query = q) } },
                placeholder = { Text("Search name, JCB, ECU, Tata, skill…", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (filters.query.isNotBlank()) {
                        IconButton(onClick = { onUpdateFilters { it.copy(query = "") } }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("network_search_input")
            )

            OutlinedButton(
                onClick = onToggleFiltersPanel,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.testTag("network_filters_toggle")
            ) {
                Icon(Icons.Default.FilterList, contentDescription = "Filters")
            }
        }

        // Manual City / District / PIN search fallback (always accessible, especially if GPS denied)
        OutlinedTextField(
            value = filters.manualCityOrPin,
            onValueChange = { loc -> onUpdateFilters { it.copy(manualCityOrPin = loc) } },
            placeholder = {
                Text(
                    if (hasGpsFix) "Optional: search another City, District or PIN…" else "Search by City, District or PIN Code…",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            },
            leadingIcon = { Icon(Icons.Default.LocationCity, contentDescription = null) },
            trailingIcon = {
                if (filters.manualCityOrPin.isNotBlank()) {
                    IconButton(onClick = { onUpdateFilters { it.copy(manualCityOrPin = "") } }) {
                        Icon(Icons.Default.Close, contentDescription = "Clear location")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("network_manual_city_input")
        )

        // Radius chips + List/Map toggle
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                item {
                    FilterChip(
                        selected = filters.maxDistanceKm == null,
                        onClick = { onUpdateFilters { it.copy(maxDistanceKm = null) } },
                        label = { Text("Any km") },
                        modifier = Modifier.testTag("radius_chip_any")
                    )
                }
                items(MechanicNetworkCatalog.SERVICE_RADII_KM) { km ->
                    FilterChip(
                        selected = filters.maxDistanceKm == km,
                        onClick = { onUpdateFilters { it.copy(maxDistanceKm = km) } },
                        label = { Text("$km km") },
                        modifier = Modifier.testTag("radius_chip_$km")
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                FilterChip(
                    selected = !isMapView,
                    onClick = { onToggleMapView(false) },
                    label = { Icon(Icons.AutoMirrored.Filled.List, contentDescription = "List View", modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("network_view_mode_list")
                )
                FilterChip(
                    selected = isMapView,
                    onClick = { onToggleMapView(true) },
                    label = { Icon(Icons.Default.Map, contentDescription = "Map View", modifier = Modifier.size(16.dp)) },
                    modifier = Modifier.testTag("network_view_mode_map")
                )
            }
        }

        if (showExpandedFilters) {
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Filter by Category, Brand, Skill & Experience", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        TextButton(onClick = onClearFilters) { Text("Clear All") }
                    }

                    Text("Vehicle Category", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(MechanicNetworkCatalog.VEHICLE_CATEGORIES) { cat ->
                            val selected = filters.selectedCategory == cat
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateFilters { it.copy(selectedCategory = if (selected) null else cat) } },
                                label = { Text(cat) }
                            )
                        }
                    }

                    Text("Brand", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(allBrands) { brand ->
                            val selected = filters.selectedBrand == brand
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateFilters { it.copy(selectedBrand = if (selected) null else brand) } },
                                label = { Text(brand) }
                            )
                        }
                    }

                    Text("Skill", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(MechanicNetworkCatalog.ALL_PREDEFINED_SKILLS + catalog.customSkills) { skill ->
                            val selected = filters.selectedSkill == skill
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateFilters { it.copy(selectedSkill = if (selected) null else skill) } },
                                label = { Text(skill) }
                            )
                        }
                    }

                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Min Exp:", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        listOf(0, 2, 5, 10).forEach { yrs ->
                            FilterChip(
                                selected = filters.minExperienceYears == yrs,
                                onClick = { onUpdateFilters { it.copy(minExperienceYears = yrs) } },
                                label = { Text(if (yrs == 0) "Any" else "${yrs}+ yrs") }
                            )
                        }
                    }

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(AvailabilityStatus.entries.filter { it != AvailabilityStatus.OFFLINE }) { status ->
                            val selected = filters.availabilityFilter == status
                            FilterChip(
                                selected = selected,
                                onClick = { onUpdateFilters { it.copy(availabilityFilter = if (selected) null else status) } },
                                label = { Text(status.label) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NetworkProfessionalCard(
    item: ProfessionalWithDistance,
    onViewProfile: () -> Unit,
    onContact: () -> Unit,
    onSendRequest: () -> Unit
) {
    val pro = item.profile
    val tvaColors = LocalTvaColors.current
    val avail = pro.resolvedAvailability
    val availColor = when (avail) {
        AvailabilityStatus.ONLINE, AvailabilityStatus.EMERGENCY_24X7 -> tvaColors.success
        AvailabilityStatus.WORKSHOP_HOURS -> tvaColors.infoBlue
        AvailabilityStatus.BUSY -> tvaColors.warning
        AvailabilityStatus.OFFLINE -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(16.dp))
            .clickable(onClick = onViewProfile)
            .testTag("network_pro_card_${pro.uid}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(tvaColors.infoBlueSoft),
                    contentAlignment = Alignment.Center
                ) {
                    if (pro.photoUrl.isNotBlank()) {
                        AsyncImage(
                            model = pro.photoUrl,
                            contentDescription = pro.fullName,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.size(52.dp)
                        )
                    } else {
                        Icon(
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = tvaColors.infoBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = pro.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${pro.resolvedTypeLabel} • ${pro.experienceYears} yrs exp",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    val publicLoc = pro.publicServiceLocation.ifBlank {
                        listOf(pro.city, pro.district, pro.state).filter { it.isNotBlank() }.joinToString(", ")
                    }
                    if (publicLoc.isNotBlank()) {
                        Text(
                            text = if (item.distanceKm != null) "$publicLoc • ${item.distanceKm} km" else publicLoc,
                            style = MaterialTheme.typography.bodySmall,
                            color = tvaColors.success,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Surface(color = tvaColors.accentAmberSoft, shape = RoundedCornerShape(8.dp)) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = tvaColors.accentAmber, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (pro.reviewCount > 0) "${pro.averageRating} (${pro.reviewCount})" else "New",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                    Text(
                        text = avail.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = availColor
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                VerificationStatusBadge(
                    status = pro.resolvedVerification,
                    phoneVerified = pro.phoneVerified
                )
                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
                    Text(
                        text = "${pro.completedJobsCount} Jobs • ${pro.serviceRadiusKm} km radius",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            if (pro.skills.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    pro.skills.take(4).forEach { skill ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = skill,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                            )
                        }
                    }
                    if (pro.skills.size > 4) {
                        Text(
                            text = "+${pro.skills.size - 4} more",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 3.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onViewProfile,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Profile", maxLines = 1)
                }
                OutlinedButton(
                    onClick = onContact,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Contact", maxLines = 1)
                }
                Button(
                    onClick = onSendRequest,
                    enabled = !pro.pauseNewRequests,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tvaColors.accentAmber,
                        contentColor = tvaColors.onAccentAmber
                    ),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.weight(1.1f)
                ) {
                    Text(
                        text = if (pro.pauseNewRequests) "Paused" else "Request",
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
