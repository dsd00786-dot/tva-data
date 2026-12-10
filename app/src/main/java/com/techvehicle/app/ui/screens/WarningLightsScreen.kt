package com.techvehicle.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.data.catalog.CarWarningLight
import com.techvehicle.app.data.catalog.WarningIndicatorColor
import com.techvehicle.app.data.catalog.WarningLevel
import com.techvehicle.app.data.catalog.WarningLightCategory
import com.techvehicle.app.data.catalog.WarningLightSeverity
import com.techvehicle.app.data.catalog.WarningLightsCatalog
import com.techvehicle.app.data.catalog.WarningLightsNoteStore
import com.techvehicle.app.ui.components.WarningLightVectorIcon
import com.techvehicle.app.ui.theme.DevanagariFamily
import com.techvehicle.app.ui.theme.InterFamily

private val AutoDarkBg = Color(0xFF070B14)
private val AutoDarkHeader = Color(0xFF0B1220)
private val AutoDarkSurface = Color(0xFF111827)
private val AutoDarkCard = Color(0xFF161F31)
private val AutoDarkBorder = Color(0xFF263248)
private val AutoTextPrimary = Color(0xFFF8FAFC)
private val AutoTextSecondary = Color(0xFF94A3B8)
private val AutoAmber = Color(0xFFF59E0B)
private val AutoRed = Color(0xFFEF4444)
private val AutoEmerald = Color(0xFF10B981)
private val AutoBlue = Color(0xFF3B82F6)

private data class WarningFilterTab(
    val key: String,
    val label: String,
    val dotColor: Color?
)

@Composable
fun WarningLightsScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val noteStore = remember(context) { WarningLightsNoteStore(context) }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf("ALL") }
    var selectedIndicatorColor by rememberSaveable { mutableStateOf("ALL") }
    var selectedWarningLevel by rememberSaveable { mutableStateOf("ALL") }
    var selectedVehicleGroup by rememberSaveable { mutableStateOf("ALL") }
    var selectedCategoryId by rememberSaveable { mutableStateOf("ALL") }
    var showMoreFilters by rememberSaveable { mutableStateOf(false) }
    var selectedSymbolId by rememberSaveable { mutableStateOf<String?>(null) }
    var notedIds by remember { mutableStateOf(noteStore.getAllNotedIds()) }

    val allSymbols = WarningLightsCatalog.allSymbols
    val selectedSymbol = remember(selectedSymbolId, allSymbols) {
        selectedSymbolId?.let { id -> allSymbols.firstOrNull { it.id == id } }
    }

    val filterTabs = remember {
        listOf(
            WarningFilterTab("ALL", "All", null),
            WarningFilterTab("RED", "Red (Critical)", AutoRed),
            WarningFilterTab("YELLOW", "Yellow (Warning)", AutoAmber),
            WarningFilterTab("INFO", "Green/Blue (Info)", AutoEmerald)
        )
    }

    val activeSecondaryFilterCount = listOf(
        selectedIndicatorColor != "ALL",
        selectedWarningLevel != "ALL",
        selectedVehicleGroup != "ALL",
        selectedCategoryId != "ALL"
    ).count { it }

    val filteredSymbols = remember(
        searchQuery,
        selectedFilter,
        selectedIndicatorColor,
        selectedWarningLevel,
        selectedVehicleGroup,
        selectedCategoryId,
        allSymbols
    ) {
        val q = searchQuery.trim().replace(Regex("\\s+"), " ").lowercase()
        allSymbols.filter { symbol ->
            val matchesFilter = selectedFilter == "ALL" || symbol.severity.filterKey == selectedFilter
            val matchesColor = selectedIndicatorColor == "ALL" || symbol.indicatorColor.filterKey == selectedIndicatorColor
            val matchesLevel = selectedWarningLevel == "ALL" || symbol.warningLevel.filterKey == selectedWarningLevel
            val matchesVehicle = selectedVehicleGroup == "ALL" ||
                symbol.vehicleTypes.any { it.filterGroup == selectedVehicleGroup }
            val matchesCategory = selectedCategoryId == "ALL" || symbol.category.id == selectedCategoryId

            val matchesQuery = q.isEmpty() ||
                symbol.englishName.lowercase().contains(q) ||
                symbol.officialName.lowercase().contains(q) ||
                symbol.hindiName.lowercase().contains(q) ||
                symbol.shortTitle.lowercase().contains(q) ||
                symbol.category.displayName.lowercase().contains(q) ||
                symbol.colorName.lowercase().contains(q) ||
                symbol.indicatorColor.label.lowercase().contains(q) ||
                symbol.warningLevel.label.lowercase().contains(q) ||
                symbol.symbolType.label.lowercase().contains(q) ||
                symbol.vehicleTypes.any { it.label.lowercase().contains(q) } ||
                symbol.meaningEn.lowercase().contains(q) ||
                symbol.meaningHi.lowercase().contains(q) ||
                symbol.whyAppearsEn.lowercase().contains(q) ||
                symbol.whyAppearsHi.lowercase().contains(q) ||
                symbol.possibleCausesEn.any { it.lowercase().contains(q) } ||
                symbol.possibleCausesHi.any { it.lowercase().contains(q) } ||
                symbol.keywords.any { it.lowercase().contains(q) }
            matchesFilter && matchesColor && matchesLevel && matchesVehicle && matchesCategory && matchesQuery
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AutoDarkBg)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Top Dark Automotive Header
            Surface(
                color = AutoDarkHeader,
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .background(AutoDarkCard)
                                .testTag("warning_lights_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = AutoTextPrimary
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Warning Lights of Car",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = AutoTextPrimary
                            )
                            Text(
                                text = "Offline Dashboard Cluster Decoder",
                                style = MaterialTheme.typography.bodySmall,
                                color = AutoTextSecondary
                            )
                        }
                        Surface(
                            color = AutoAmber.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, AutoAmber.copy(alpha = 0.4f))
                        ) {
                            Text(
                                text = "${filteredSymbols.size}/${allSymbols.size}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = AutoAmber,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Search Bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("warning_lights_search_input"),
                        placeholder = {
                            Text(
                                text = "Search English, Hindi, or code (ABS, DPF, TPMS, JCB)...",
                                color = AutoTextSecondary,
                                style = MaterialTheme.typography.bodySmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search warning symbols",
                                tint = AutoAmber
                            )
                        },
                        trailingIcon = {
                            if (searchQuery.isNotBlank()) {
                                IconButton(
                                    onClick = { searchQuery = "" },
                                    modifier = Modifier.testTag("warning_lights_search_clear")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Clear,
                                        contentDescription = "Clear search",
                                        tint = AutoTextSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = AutoTextPrimary,
                            unfocusedTextColor = AutoTextPrimary,
                            focusedContainerColor = AutoDarkSurface,
                            unfocusedContainerColor = AutoDarkSurface,
                            focusedBorderColor = AutoAmber,
                            unfocusedBorderColor = AutoDarkBorder,
                            cursorColor = AutoAmber
                        )
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Color-coded filter tabs + More Filters Toggle
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        filterTabs.forEach { tab ->
                            val isSelected = selectedFilter == tab.key
                            val activeColor = tab.dotColor ?: AutoBlue
                            Surface(
                                color = if (isSelected) activeColor.copy(alpha = 0.2f) else AutoDarkCard,
                                shape = RoundedCornerShape(999.dp),
                                border = BorderStroke(
                                    width = if (isSelected) 1.5.dp else 1.dp,
                                    color = if (isSelected) activeColor else AutoDarkBorder
                                ),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable { selectedFilter = tab.key }
                                    .testTag("warning_filter_${tab.key}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (tab.dotColor != null) {
                                        Box(
                                            modifier = Modifier
                                                .size(9.dp)
                                                .clip(CircleShape)
                                                .background(tab.dotColor)
                                        )
                                    }
                                    Text(
                                        text = tab.label,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (isSelected) AutoTextPrimary else AutoTextSecondary,
                                        maxLines = 1
                                    )
                                }
                            }
                        }

                        // Secondary Filter Drawer Toggle (preserving existing chip style)
                        val moreActive = showMoreFilters || activeSecondaryFilterCount > 0
                        Surface(
                            color = if (moreActive) AutoAmber.copy(alpha = 0.18f) else AutoDarkCard,
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(
                                width = if (moreActive) 1.5.dp else 1.dp,
                                color = if (moreActive) AutoAmber else AutoDarkBorder
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { showMoreFilters = !showMoreFilters }
                                .testTag("warning_more_filters_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Tune,
                                    contentDescription = "Category and vehicle filters",
                                    tint = if (moreActive) AutoAmber else AutoTextSecondary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (activeSecondaryFilterCount > 0) {
                                        "Filters ($activeSecondaryFilterCount)"
                                    } else if (showMoreFilters) {
                                        "Hide Filters"
                                    } else {
                                        "Category & Vehicle"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (moreActive) FontWeight.Bold else FontWeight.Medium,
                                    color = if (moreActive) AutoAmber else AutoTextSecondary,
                                    maxLines = 1
                                )
                            }
                        }
                    }

                    // Expandable Secondary Filters (Color, Severity, Vehicle Type, Category)
                    AnimatedVisibility(visible = showMoreFilters) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 10.dp)
                                .heightIn(max = 220.dp)
                                .verticalScroll(rememberScrollState()),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Indicator Color Row
                            SecondaryFilterChipRow(
                                title = "Color",
                                items = listOf("ALL" to "All Colors") +
                                    WarningIndicatorColor.entries.map { it.filterKey to it.label },
                                selectedKey = selectedIndicatorColor,
                                dotColors = WarningIndicatorColor.entries.associate { it.filterKey to it.dotColor },
                                tagPrefix = "warning_color_filter",
                                onSelect = { selectedIndicatorColor = it }
                            )

                            // Warning Severity Row
                            SecondaryFilterChipRow(
                                title = "Severity",
                                items = listOf("ALL" to "All Levels") +
                                    WarningLevel.entries.map { it.filterKey to it.label },
                                selectedKey = selectedWarningLevel,
                                dotColors = emptyMap(),
                                tagPrefix = "warning_level_filter",
                                onSelect = { selectedWarningLevel = it }
                            )

                            // Vehicle Type Row
                            SecondaryFilterChipRow(
                                title = "Vehicle",
                                items = listOf(
                                    "ALL" to "All Vehicles",
                                    "CAR" to "Car (Petrol/CNG/Hybrid)",
                                    "DIESEL" to "Diesel / Exhaust",
                                    "EV" to "Electric (EV)",
                                    "JCB" to "JCB / Machinery"
                                ),
                                selectedKey = selectedVehicleGroup,
                                dotColors = emptyMap(),
                                tagPrefix = "warning_vehicle_filter",
                                onSelect = { selectedVehicleGroup = it }
                            )

                            // Category Row
                            SecondaryFilterChipRow(
                                title = "Category",
                                items = listOf("ALL" to "All Categories") +
                                    WarningLightCategory.entries.map { it.id to it.shortName },
                                selectedKey = selectedCategoryId,
                                dotColors = emptyMap(),
                                tagPrefix = "warning_category_filter",
                                onSelect = { selectedCategoryId = it }
                            )

                            if (activeSecondaryFilterCount > 0 || selectedFilter != "ALL" || searchQuery.isNotBlank()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End
                                ) {
                                    Text(
                                        text = "Reset All Filters",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = AutoAmber,
                                        modifier = Modifier
                                            .clickable {
                                                searchQuery = ""
                                                selectedFilter = "ALL"
                                                selectedIndicatorColor = "ALL"
                                                selectedWarningLevel = "ALL"
                                                selectedVehicleGroup = "ALL"
                                                selectedCategoryId = "ALL"
                                            }
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                            .testTag("warning_reset_all_filters")
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3-Column Symbols Grid
            if (filteredSymbols.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = AutoAmber,
                            modifier = Modifier.size(44.dp)
                        )
                        Text(
                            text = "No matching warning light found",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = AutoTextPrimary
                        )
                        Text(
                            text = "Try searching words like oil, brake, DPF, AdBlue, JCB, or reset filters.",
                            style = MaterialTheme.typography.bodySmall,
                            color = AutoTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        OutlinedButton(
                            onClick = {
                                searchQuery = ""
                                selectedFilter = "ALL"
                                selectedIndicatorColor = "ALL"
                                selectedWarningLevel = "ALL"
                                selectedVehicleGroup = "ALL"
                                selectedCategoryId = "ALL"
                            },
                            border = BorderStroke(1.dp, AutoAmber),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = AutoAmber)
                        ) {
                            Text("Reset Filters")
                        }
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 36.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .navigationBarsPadding()
                        .testTag("warning_lights_grid")
                ) {
                    items(filteredSymbols, key = { it.id }) { symbol ->
                        WarningSymbolGridCard(
                            symbol = symbol,
                            hasNote = notedIds.contains(symbol.id),
                            onClick = { selectedSymbolId = symbol.id }
                        )
                    }
                }
            }
        }

        // Detail Overlay when user taps any symbol
        AnimatedVisibility(
            visible = selectedSymbol != null,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            selectedSymbol?.let { symbol ->
                WarningSymbolDetailView(
                    symbol = symbol,
                    initialNote = noteStore.getNote(symbol.id),
                    onSaveNote = { newNote ->
                        noteStore.saveNote(symbol.id, newNote)
                        notedIds = noteStore.getAllNotedIds()
                    },
                    onBackToSymbols = { selectedSymbolId = null }
                )
            }
        }
    }
}

@Composable
private fun WarningSymbolGridCard(
    symbol: CarWarningLight,
    hasNote: Boolean,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = AutoDarkCard),
        border = BorderStroke(1.dp, AutoDarkBorder),
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("warning_light_card_${symbol.id}")
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (hasNote) {
                Icon(
                    imageVector = Icons.Default.Bookmark,
                    contentDescription = "Saved personal note",
                    tint = AutoAmber,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(14.dp)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(62.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    symbol.iconColor.copy(alpha = 0.24f),
                                    Color(0xFF060911)
                                )
                            )
                        )
                        .padding(2.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        color = Color.Transparent,
                        shape = CircleShape,
                        border = BorderStroke(1.5.dp, symbol.iconColor.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            WarningLightVectorIcon(
                                symbolId = symbol.id,
                                tintColor = symbol.iconColor,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }
                }
                Text(
                    text = symbol.shortTitle,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = InterFamily,
                        fontSize = 12.sp,
                        lineHeight = 15.sp
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = AutoTextPrimary,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    color = symbol.iconColor.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(999.dp)
                ) {
                    Text(
                        text = symbol.colorName,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        fontWeight = FontWeight.Bold,
                        color = symbol.iconColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun WarningSymbolDetailView(
    symbol: CarWarningLight,
    initialNote: String,
    onSaveNote: (String) -> Unit,
    onBackToSymbols: () -> Unit
) {
    BackHandler { onBackToSymbols() }

    var noteText by remember(symbol.id) { mutableStateOf(initialNote) }
    var noteSavedFeedback by remember(symbol.id) { mutableStateOf(false) }

    LaunchedEffect(symbol.id, initialNote) {
        noteText = initialNote
        noteSavedFeedback = false
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(AutoDarkBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("warning_detail_screen")
    ) {
        // Detail Top App Bar
        Surface(
            color = AutoDarkHeader,
            tonalElevation = 4.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                IconButton(
                    onClick = onBackToSymbols,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .background(AutoDarkCard)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Symbols",
                        tint = AutoTextPrimary
                    )
                }
                Text(
                    text = symbol.shortTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = AutoTextPrimary,
                    modifier = Modifier.weight(1f)
                )
                OutlinedButton(
                    onClick = onBackToSymbols,
                    border = BorderStroke(1.dp, AutoDarkBorder),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AutoTextPrimary),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("warning_detail_top_back_btn")
                ) {
                    Text(
                        text = "Back to Symbols",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("warning_detail_lazy_column"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hero Icon + Bilingual Title + Severity Badge + Metadata Pills
            item(key = "hero") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AutoDarkSurface),
                    border = BorderStroke(1.dp, symbol.iconColor.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(22.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(124.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(
                                            symbol.iconColor.copy(alpha = 0.28f),
                                            Color(0xFF050810)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = Color.Transparent,
                                shape = CircleShape,
                                border = BorderStroke(2.dp, symbol.iconColor.copy(alpha = 0.65f)),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    WarningLightVectorIcon(
                                        symbolId = symbol.id,
                                        tintColor = symbol.iconColor,
                                        modifier = Modifier.size(82.dp)
                                    )
                                }
                            }
                        }

                        Surface(
                            color = symbol.iconColor.copy(alpha = 0.18f),
                            shape = RoundedCornerShape(999.dp),
                            border = BorderStroke(1.dp, symbol.iconColor.copy(alpha = 0.65f)),
                            modifier = Modifier.testTag("warning_detail_severity_badge")
                        ) {
                            Text(
                                text = symbol.severity.badgeText,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.ExtraBold,
                                color = symbol.iconColor,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }

                        Text(
                            text = symbol.englishName,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = AutoTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = symbol.hindiName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = DevanagariFamily,
                                lineHeight = 26.sp
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = AutoAmber,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Official: ${symbol.officialName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = AutoTextSecondary,
                            textAlign = TextAlign.Center
                        )

                        // Metadata Pills (Category, Color, Level, Type)
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp)
                                .testTag("warning_detail_metadata_pills")
                        ) {
                            DetailMetaPill(text = symbol.category.displayName, accent = AutoBlue)
                            DetailMetaPill(text = "Color: ${symbol.indicatorColor.label}", accent = symbol.iconColor)
                            DetailMetaPill(
                                text = "Level: ${symbol.warningLevel.label} (${symbol.warningLevel.hindiLabel})",
                                accent = AutoAmber
                            )
                            DetailMetaPill(
                                text = "Type: ${symbol.symbolType.label} (${symbol.symbolType.hindiLabel})",
                                accent = AutoEmerald
                            )
                        }

                        // Applicable Vehicle Types
                        Text(
                            text = "Applicable Vehicles: ${symbol.vehicleTypes.joinToString(" • ") { it.label }}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFCBD5E1),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("warning_detail_vehicles")
                        )
                    }
                }
            }

            // Section 1: Meaning (Iska Matlab), Why It Appears & Possible Causes
            item(key = "meaning") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AutoDarkCard),
                    border = BorderStroke(1.dp, AutoDarkBorder),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("warning_detail_meaning")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = AutoBlue,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "1. Meaning (Iska Matlab)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = AutoTextPrimary
                            )
                        }
                        Text(
                            text = symbol.meaningHi,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = DevanagariFamily,
                                lineHeight = 23.sp
                            ),
                            color = Color(0xFFE2E8F0)
                        )
                        Text(
                            text = symbol.meaningEn,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                            color = AutoTextSecondary
                        )

                        HorizontalDivider(color = AutoDarkBorder)

                        Text(
                            text = "Why It Appears (यह लाइट क्यों आती है?)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = AutoAmber
                        )
                        Text(
                            text = symbol.whyAppearsHi,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = DevanagariFamily,
                                lineHeight = 20.sp
                            ),
                            color = Color(0xFFE2E8F0)
                        )
                        Text(
                            text = symbol.whyAppearsEn,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                            color = AutoTextSecondary
                        )

                        HorizontalDivider(color = AutoDarkBorder)

                        Text(
                            text = "Possible Causes (संभावित कारण)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = AutoBlue,
                            modifier = Modifier.testTag("warning_detail_causes")
                        )
                        symbol.possibleCausesEn.forEachIndexed { idx, causeEn ->
                            val causeHi = symbol.possibleCausesHi.getOrNull(idx)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "• $causeEn",
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                    color = AutoTextPrimary
                                )
                                if (!causeHi.isNullOrBlank()) {
                                    Text(
                                        text = "  $causeHi",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = DevanagariFamily,
                                            lineHeight = 19.sp
                                        ),
                                        color = AutoTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Section 2: Immediate Action (Kya Karein)
            item(key = "action") {
                val actionColor = when (symbol.severity) {
                    WarningLightSeverity.CRITICAL_RED -> AutoRed
                    WarningLightSeverity.WARNING_YELLOW -> AutoAmber
                    WarningLightSeverity.INFO_GREEN_BLUE -> AutoEmerald
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = actionColor.copy(alpha = 0.10f)),
                    border = BorderStroke(1.dp, actionColor.copy(alpha = 0.5f)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("warning_detail_action")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = actionColor,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "2. Immediate Action (Kya Karein)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = actionColor
                            )
                        }
                        Surface(
                            color = actionColor.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, actionColor.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = symbol.driveabilitySummaryEn,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = actionColor
                                )
                                Text(
                                    text = symbol.driveabilitySummaryHi,
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = DevanagariFamily),
                                    color = AutoTextPrimary
                                )
                            }
                        }
                        Text(
                            text = symbol.immediateActionHi,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = DevanagariFamily,
                                lineHeight = 23.sp
                            ),
                            fontWeight = FontWeight.Medium,
                            color = AutoTextPrimary
                        )
                        Text(
                            text = symbol.immediateActionEn,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 20.sp),
                            color = Color(0xFFCBD5E1)
                        )
                    }
                }
            }

            // Section 3: Step-by-Step Solution (Theek Karne ka Tarika)
            item(key = "steps") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AutoDarkCard),
                    border = BorderStroke(1.dp, AutoDarkBorder),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("warning_detail_steps")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Build,
                                contentDescription = null,
                                tint = AutoEmerald,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "3. Step-by-Step Solution (Theek Karne ka Tarika)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = AutoTextPrimary
                            )
                        }

                        symbol.troubleshootingSteps.forEachIndexed { index, step ->
                            val stepHi = symbol.troubleshootingStepsHi.getOrNull(index)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Surface(
                                    color = AutoEmerald.copy(alpha = 0.2f),
                                    shape = CircleShape,
                                    border = BorderStroke(1.dp, AutoEmerald.copy(alpha = 0.55f)),
                                    modifier = Modifier.size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = "${index + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = AutoEmerald
                                        )
                                    }
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = step,
                                        style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 21.sp),
                                        color = Color(0xFFE2E8F0)
                                    )
                                    if (!stepHi.isNullOrBlank()) {
                                        Text(
                                            text = stepHi,
                                            style = MaterialTheme.typography.bodySmall.copy(
                                                fontFamily = DevanagariFamily,
                                                lineHeight = 19.sp
                                            ),
                                            color = AutoTextSecondary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Section 4: Prevention Tips & Manufacturer Note
            item(key = "prevention") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AutoDarkCard),
                    border = BorderStroke(1.dp, AutoDarkBorder),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("warning_detail_prevention")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.VerifiedUser,
                                contentDescription = null,
                                tint = AutoAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "4. Prevention & OEM Notes (बचाव व निर्माता नोट)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = AutoTextPrimary
                            )
                        }

                        symbol.preventionTipsEn.forEachIndexed { idx, tipEn ->
                            val tipHi = symbol.preventionTipsHi.getOrNull(idx)
                            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = "• $tipEn",
                                    style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                                    color = AutoTextPrimary
                                )
                                if (!tipHi.isNullOrBlank()) {
                                    Text(
                                        text = "  $tipHi",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontFamily = DevanagariFamily,
                                            lineHeight = 19.sp
                                        ),
                                        color = AutoTextSecondary
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = AutoDarkBorder)

                        Text(
                            text = "Manufacturer Note (निर्माता विशेष नोट)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = AutoAmber
                        )
                        Text(
                            text = symbol.manufacturerNoteHi,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = DevanagariFamily,
                                lineHeight = 20.sp
                            ),
                            color = Color(0xFFE2E8F0)
                        )
                        Text(
                            text = symbol.manufacturerNoteEn,
                            style = MaterialTheme.typography.bodySmall.copy(lineHeight = 19.sp),
                            color = AutoTextSecondary
                        )
                    }
                }
            }

            // Personal Offline Mechanic / Driver Repair Note
            item(key = "notes") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AutoDarkSurface),
                    border = BorderStroke(1.dp, AutoDarkBorder),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EditNote,
                                contentDescription = null,
                                tint = AutoAmber,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Personal Repair Note (Offline)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = AutoTextPrimary
                            )
                        }
                        OutlinedTextField(
                            value = noteText,
                            onValueChange = {
                                noteText = it
                                noteSavedFeedback = false
                            },
                            placeholder = {
                                Text(
                                    text = "Write customer vehicle model, sensor ohm reading, or fix note...",
                                    color = AutoTextSecondary,
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            minLines = 3,
                            maxLines = 5,
                            shape = RoundedCornerShape(12.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = AutoTextPrimary,
                                unfocusedTextColor = AutoTextPrimary,
                                focusedContainerColor = AutoDarkCard,
                                unfocusedContainerColor = AutoDarkCard,
                                focusedBorderColor = AutoAmber,
                                unfocusedBorderColor = AutoDarkBorder,
                                cursorColor = AutoAmber
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("warning_detail_note_input")
                        )

                        if (noteSavedFeedback) {
                            Surface(
                                color = AutoEmerald.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, AutoEmerald.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("warning_detail_note_saved_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = AutoEmerald,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Note saved locally",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = AutoEmerald,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    onSaveNote(noteText)
                                    noteSavedFeedback = true
                                },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = AutoAmber,
                                    contentColor = Color(0xFF0F172A)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("warning_detail_save_note_btn")
                            ) {
                                Text(
                                    text = "Save Note",
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = onBackToSymbols,
                                border = BorderStroke(1.dp, AutoDarkBorder),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = AutoTextPrimary),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("warning_detail_back_to_symbols_btn")
                            ) {
                                Text(
                                    text = "Back to Symbols",
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SecondaryFilterChipRow(
    title: String,
    items: List<Pair<String, String>>,
    selectedKey: String,
    dotColors: Map<String, Color>,
    tagPrefix: String,
    onSelect: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = "$title:",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = AutoTextSecondary,
            modifier = Modifier.padding(end = 2.dp)
        )
        items.forEach { (key, label) ->
            val isSelected = selectedKey == key
            val dotColor = dotColors[key]
            val activeAccent = dotColor ?: AutoAmber
            Surface(
                color = if (isSelected) activeAccent.copy(alpha = 0.20f) else AutoDarkCard,
                shape = RoundedCornerShape(999.dp),
                border = BorderStroke(
                    width = if (isSelected) 1.4.dp else 1.dp,
                    color = if (isSelected) activeAccent else AutoDarkBorder
                ),
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .clickable { onSelect(key) }
                    .testTag("${tagPrefix}_$key")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (dotColor != null) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(dotColor)
                        )
                    }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) AutoTextPrimary else AutoTextSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailMetaPill(
    text: String,
    accent: Color
) {
    Surface(
        color = accent.copy(alpha = 0.14f),
        shape = RoundedCornerShape(999.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = AutoTextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
