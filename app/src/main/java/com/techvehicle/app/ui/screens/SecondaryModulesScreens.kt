package com.techvehicle.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techvehicle.app.data.catalog.MarketplaceAndLibraryData
import com.techvehicle.app.data.local.BookmarkEntity
import com.techvehicle.app.data.model.TechnicalManual
import com.techvehicle.app.data.model.VideoMasterclass
import androidx.compose.ui.graphics.Color
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.components.openExternalUrl
import com.techvehicle.app.ui.theme.LocalTvaColors

@Composable
fun ManualsLibraryScreen(
    bookmarks: List<BookmarkEntity>,
    onToggleBookmark: (String, String, String, String) -> Unit,
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    var query by rememberSaveable { mutableStateOf("") }
    var expandedId by rememberSaveable { mutableStateOf(MarketplaceAndLibraryData.technicalManuals.firstOrNull()?.id) }

    val manuals = MarketplaceAndLibraryData.technicalManuals.filter { m ->
        val q = query.trim()
        q.isEmpty() ||
            m.title.contains(q, ignoreCase = true) ||
            m.category.contains(q, ignoreCase = true) ||
            m.modelCoverage.contains(q, ignoreCase = true) ||
            m.keyPinoutsAndSpecs.any { it.contains(q, ignoreCase = true) }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = "OEM Manuals & ECU Pinouts",
            subtitle = "JCB Stage V • 250-Bar Hydraulics • Bosch 94-Pin • EV Megger",
            onBack = onBack,
            onThemeClick = onThemeClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text("Search pinouts, J1939 address, MRV pressure...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search manuals") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("manuals_search_input")
                )
            }

            items(manuals, key = { it.id }) { manual ->
                val itemKey = "DOC:${manual.id}"
                val isBookmarked = bookmarks.any { it.itemKey == itemKey }
                ManualCard(
                    manual = manual,
                    isExpanded = expandedId == manual.id,
                    isBookmarked = isBookmarked,
                    onToggleExpand = { expandedId = if (expandedId == manual.id) null else manual.id },
                    onBookmark = {
                        onToggleBookmark(itemKey, "MANUAL", manual.title, manual.modelCoverage)
                    }
                )
            }
        }
    }
}

@Composable
private fun ManualCard(
    manual: TechnicalManual,
    isExpanded: Boolean,
    isBookmarked: Boolean,
    onToggleExpand: () -> Unit,
    onBookmark: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(16.dp))
            .clickable(onClick = onToggleExpand)
            .testTag("manual_card_${manual.id}"),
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
                Surface(
                    color = tvaColors.infoBlueSoft,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = "${manual.category} • ${manual.docType}",
                        style = MaterialTheme.typography.labelSmall,
                        color = tvaColors.infoBlue,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                IconButton(
                    onClick = onBookmark,
                    modifier = Modifier.testTag("bookmark_manual_${manual.id}")
                ) {
                    Icon(
                        imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                        contentDescription = "Bookmark manual"
                    )
                }
            }

            Text(
                text = manual.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "${manual.pages} Pages • ${manual.fileSize} • ${manual.modelCoverage}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = manual.description, style = MaterialTheme.typography.bodyMedium)

            if (isExpanded) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "Key Pinouts & Calibration Specs:",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(4.dp))
                manual.keyPinoutsAndSpecs.forEach { spec ->
                    Text(
                        text = "• $spec",
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                manual.safetyNotes.forEach { note ->
                    Surface(
                        color = tvaColors.warningSoft,
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Safety: $note",
                            style = MaterialTheme.typography.bodySmall,
                            color = tvaColors.warning,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun VideoLibraryScreen(
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    var selectedCategory by rememberSaveable { mutableStateOf("ALL") }

    val categories = listOf("ALL", "JCB", "SENSORS", "ENGINE", "TEARDOWN")
    val filteredVideos = MarketplaceAndLibraryData.videoMasterclasses.filter {
        selectedCategory == "ALL" || it.category == selectedCategory
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = "@techvehicle Video Masterclasses",
            subtitle = "Official Workshop Tutorials & Live Sensor Pinouts",
            onBack = onBack,
            onThemeClick = onThemeClick
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) },
                            modifier = Modifier.testTag("video_chip_$cat")
                        )
                    }
                }
            }

            items(filteredVideos, key = { it.videoId }) { video ->
                VideoMasterclassCard(
                    video = video,
                    onWatch = {
                        openExternalUrl(context, "https://www.youtube.com/watch?v=${video.youtubeId}")
                    }
                )
            }

            item {
                OutlinedButton(
                    onClick = { openExternalUrl(context, "https://www.youtube.com/@techvehicle") },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("open_official_channel_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Visit Official @techvehicle YouTube Channel")
                }
            }
        }
    }
}

@Composable
private fun VideoMasterclassCard(
    video: VideoMasterclass,
    onWatch: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(16.dp))
            .clickable(onClick = onWatch)
            .testTag("video_card_${video.videoId}"),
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
                Surface(
                    color = tvaColors.accentAmberSoft,
                    shape = RoundedCornerShape(6.dp)
                ) {
                    Text(
                        text = video.playlistTitle,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = tvaColors.warning,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = "${video.duration} • ${video.views}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = video.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = video.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onWatch,
                colors = ButtonDefaults.buttonColors(
                    containerColor = tvaColors.accentAmber,
                    contentColor = tvaColors.onAccentAmber
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(Icons.Default.PlayCircleFilled, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Watch Masterclass")
            }
        }
    }
}
