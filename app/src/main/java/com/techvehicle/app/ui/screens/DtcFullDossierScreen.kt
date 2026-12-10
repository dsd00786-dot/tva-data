package com.techvehicle.app.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Cable
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import com.techvehicle.app.data.model.GeminiWorkshopExplanation
import com.techvehicle.app.ui.viewmodel.AiLoadState
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.data.catalog.DtcHindiExplainer
import com.techvehicle.app.data.model.DtcClassification
import com.techvehicle.app.data.model.DtcDecoderRecord
import com.techvehicle.app.data.model.DtcRecord
import com.techvehicle.app.ui.components.SeverityBadge
import com.techvehicle.app.ui.components.openExternalUrl
import com.techvehicle.app.ui.theme.DevanagariFamily
import com.techvehicle.app.ui.theme.InterFamily
import com.techvehicle.app.ui.theme.LocalIsDarkTheme
import com.techvehicle.app.ui.theme.LocalTvaColors
import com.techvehicle.app.ui.theme.TvaAmber400
import com.techvehicle.app.ui.theme.TvaAmber900
import com.techvehicle.app.ui.theme.TvaBlue100
import com.techvehicle.app.ui.theme.TvaBlue600
import com.techvehicle.app.ui.theme.TvaDarkObsidian
import com.techvehicle.app.ui.theme.TvaDtcCodeStyle
import com.techvehicle.app.ui.theme.TvaEmerald100
import com.techvehicle.app.ui.theme.TvaEmerald500
import com.techvehicle.app.ui.theme.TvaEmerald900
import com.techvehicle.app.ui.theme.TvaRose100
import com.techvehicle.app.ui.theme.TvaRose600
import com.techvehicle.app.ui.theme.TvaRose900
import com.techvehicle.app.ui.theme.TvaSlate100
import com.techvehicle.app.ui.theme.TvaSlate200
import com.techvehicle.app.ui.theme.TvaSlate50
import com.techvehicle.app.ui.theme.TvaSlate500
import com.techvehicle.app.ui.theme.TvaSlate600
import com.techvehicle.app.ui.theme.TvaSlate800
import com.techvehicle.app.ui.theme.TvaSlate900
import kotlinx.coroutines.launch

@Composable
fun HeaderMetaChip(label: String, modifier: Modifier = Modifier) {
    Surface(
        color = TvaSlate800,
        shape = RoundedCornerShape(6.dp),
        border = BorderStroke(0.5.dp, TvaSlate600),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun DossierCard(
    title: String,
    cardColor: Color,
    borderColor: Color,
    content: @Composable () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = cardColor),
        border = BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            content()
        }
    }
}

@Composable
fun EnglishDescriptionBlock(record: DtcDecoderRecord) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dossier_description_en"),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Text(
            text = "ENGLISH DIAGNOSTIC DEFINITION",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = TvaSlate500
        )
        Text(
            text = record.descriptionEn,
            fontFamily = InterFamily,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun HindiDescriptionBlock(
    hindiText: String,
    isSyncing: Boolean,
    onSyncHindi: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dossier_description_hi"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "हिन्दी वर्कशॉप विवरण (HINDI)",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Bold,
                color = tvaColors.infoBlue
            )
            Surface(
                color = tvaColors.infoBlueSoft,
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier
                    .clickable(enabled = !isSyncing) { onSyncHindi() }
                    .testTag("dossier_sync_hindi_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(modifier = Modifier.size(12.dp), strokeWidth = 1.5.dp)
                    } else {
                        Icon(
                            imageVector = Icons.Default.Sync,
                            contentDescription = "Refresh Hindi Translation",
                            tint = tvaColors.infoBlue,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isSyncing) "Syncing..." else "API Hindi",
                        style = MaterialTheme.typography.labelSmall,
                        color = tvaColors.infoBlue,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
        Text(
            text = hindiText,
            fontFamily = DevanagariFamily,
            fontSize = 16.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DtcFullDossierScreen(
    record: DtcDecoderRecord,
    isBookmarked: Boolean,
    onToggleBookmark: () -> Unit,
    onClose: () -> Unit,
    onSelectRelatedCode: (String) -> Unit,
    onFetchRemoteHindi: suspend (DtcDecoderRecord) -> String,
    onNavigateParts: (String) -> Unit,
    onRequestMechanic: (String) -> Unit,
    dtcAiState: AiLoadState<GeminiWorkshopExplanation>? = null,
    onExplainDtc: ((com.techvehicle.app.data.model.DtcRecord, String) -> Unit)? = null
) {
    BackHandler { onClose() }

    val isDark = LocalIsDarkTheme.current
    val tvaColors = LocalTvaColors.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var preferHindi by rememberSaveable(record.id) { mutableStateOf(true) }
    var liveHindiText by remember(record.id) {
        mutableStateOf(DtcHindiExplainer.resolveDecoderHindi(record))
    }
    var isSyncingHindi by remember(record.id) { mutableStateOf(false) }

    val pageBackground = if (isDark) TvaDarkObsidian else TvaSlate50
    val cardContainer = if (isDark) MaterialTheme.colorScheme.surface else Color.White
    val cardBorder = if (isDark) MaterialTheme.colorScheme.outline else TvaSlate200

    val categoryTitle = when (record.category.uppercase()) {
        "P" -> "P • Powertrain"
        "B" -> "B • Body"
        "C" -> "C • Chassis"
        "U" -> "U • Network"
        else -> record.category
    }

    val verificationColors = when (record.verificationStatus.uppercase()) {
        "OEM_OFFICIAL" -> Triple(TvaBlue100, TvaBlue600, DtcClassification.friendlyVerificationLabel(record.verificationStatus))
        "VERIFIED" -> Triple(TvaEmerald100, TvaEmerald900, DtcClassification.friendlyVerificationLabel(record.verificationStatus))
        else -> Triple(tvaColors.accentAmberSoft, TvaAmber900, DtcClassification.friendlyVerificationLabel(record.verificationStatus))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBackground)
            .navigationBarsPadding()
            .testTag("dtc_full_dossier_screen")
    ) {
        // High-Contrast Deep Slate Industrial Header (#0F172A) with JCB Safety Yellow (#FACC15) Highlights
        Surface(
            color = TvaSlate900,
            contentColor = Color.White,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("dossier_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back to DTC Search",
                                tint = TvaAmber400
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Surface(
                            color = TvaAmber400,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                text = record.code,
                                style = TvaDtcCodeStyle.copy(fontSize = 20.sp),
                                color = TvaSlate900,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("dossier_code_header")
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Surface(
                            color = if (preferHindi) TvaAmber400 else TvaSlate800,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, TvaAmber400),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clickable { preferHindi = !preferHindi }
                                .testTag("dossier_language_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Translate,
                                    contentDescription = "Toggle English and Hindi",
                                    tint = if (preferHindi) TvaSlate900 else TvaAmber400,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (preferHindi) "हिन्दी / EN" else "EN / हिं",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (preferHindi) TvaSlate900 else Color.White
                                )
                            }
                        }

                        IconButton(
                            onClick = onToggleBookmark,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = "Bookmark Fault Dossier",
                                tint = TvaAmber400
                            )
                        }
                    }
                }

                Text(
                    text = record.standardTitle,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.testTag("dossier_standard_title")
                )

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SeverityBadge(record.severity)
                    if (record.spn != null) {
                        HeaderMetaChip(
                            label = "SPN: ${record.spn}",
                            modifier = Modifier.testTag("dossier_spn_chip")
                        )
                    }
                    if (record.fmi != null) {
                        HeaderMetaChip(
                            label = "FMI: ${record.fmi}",
                            modifier = Modifier.testTag("dossier_fmi_chip")
                        )
                    }
                    if (record.ecuName.isNotBlank()) {
                        HeaderMetaChip(
                            label = "ECU: ${record.ecuName}",
                            modifier = Modifier.testTag("dossier_ecu_chip")
                        )
                    }
                    HeaderMetaChip(label = "Base: ${record.baseCode}")
                    if (record.failureTypeByte.isNotBlank()) {
                        HeaderMetaChip(label = "FTB: 0x${record.failureTypeByte}")
                    }
                    HeaderMetaChip(label = categoryTitle)
                    Surface(
                        color = verificationColors.first,
                        shape = RoundedCornerShape(6.dp),
                        modifier = Modifier.testTag("dossier_verification_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = null,
                                tint = verificationColors.second,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = verificationColors.third,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = verificationColors.second
                            )
                        }
                    }
                    HeaderMetaChip(label = DtcClassification.friendlyLabel(record.classification))
                }
            }
        }

        // Scrollable Full Dossier Sections
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("dossier_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Bilingual Technical Description (English + Hindi)
            item {
                DossierCard(
                    title = if (preferHindi) "तकनीकी विवरण (Hindi + English)" else "Technical Description (EN + HI)",
                    cardColor = cardContainer,
                    borderColor = cardBorder
                ) {
                    if (record.spn != null || record.fmi != null || record.ecuName.isNotBlank()) {
                        Surface(
                            color = if (isDark) TvaSlate900 else TvaSlate50,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, cardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("dossier_spn_fmi_ecu_card")
                        ) {
                            FlowRow(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (record.spn != null) {
                                    Column {
                                        Text(
                                            text = "SPN",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TvaSlate500
                                        )
                                        Text(
                                            text = record.spn.toString(),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                if (record.fmi != null) {
                                    Column {
                                        Text(
                                            text = "FMI",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TvaSlate500
                                        )
                                        Text(
                                            text = record.fmi.toString(),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = "DTC CODE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TvaSlate500
                                    )
                                    Text(
                                        text = record.code,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                if (record.ecuName.isNotBlank()) {
                                    Column {
                                        Text(
                                            text = "ECU CONTROLLER",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = TvaSlate500
                                        )
                                        Text(
                                            text = record.ecuName,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = tvaColors.infoBlue
                                        )
                                    }
                                }
                            }
                        }
                    }
                    if (preferHindi) {
                        HindiDescriptionBlock(
                            hindiText = liveHindiText,
                            isSyncing = isSyncingHindi,
                            onSyncHindi = {
                                scope.launch {
                                    isSyncingHindi = true
                                    val remote = onFetchRemoteHindi(record)
                                    liveHindiText = if (DtcHindiExplainer.hasMeaningfulHindi(remote)) {
                                        remote
                                    } else {
                                        DtcHindiExplainer.resolveDecoderHindi(record)
                                    }
                                    isSyncingHindi = false
                                }
                            }
                        )
                        HorizontalDivider(color = cardBorder)
                        EnglishDescriptionBlock(record)
                    } else {
                        EnglishDescriptionBlock(record)
                        HorizontalDivider(color = cardBorder)
                        HindiDescriptionBlock(
                            hindiText = liveHindiText,
                            isSyncing = isSyncingHindi,
                            onSyncHindi = {
                                scope.launch {
                                    isSyncingHindi = true
                                    val remote = onFetchRemoteHindi(record)
                                    liveHindiText = if (DtcHindiExplainer.hasMeaningfulHindi(remote)) {
                                        remote
                                    } else {
                                        DtcHindiExplainer.resolveDecoderHindi(record)
                                    }
                                    isSyncingHindi = false
                                }
                            }
                        )
                    }
                }
            }

            // 2. Affected Components & Warning Lights
            item {
                DossierCard(
                    title = if (preferHindi) "प्रभावित सिस्टम, पुर्जे और वार्निंग लाइट" else "Affected Components & Warning Lights",
                    cardColor = cardContainer,
                    borderColor = cardBorder
                ) {
                    Text(
                        text = if (preferHindi) "सिस्टम / सबसिस्टम: ${record.systemSubsystem}" else "System / Subsystem: ${record.systemSubsystem}",
                        style = MaterialTheme.typography.labelLarge,
                        fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                        fontWeight = FontWeight.Bold,
                        color = tvaColors.infoBlue
                    )
                    if (record.affectedComponents.isNotEmpty()) {
                        Text(
                            text = "Affected Components",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            record.affectedComponents.forEach { comp ->
                                Surface(
                                    color = if (isDark) TvaSlate800 else TvaSlate100,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, cardBorder)
                                ) {
                                    Text(
                                        text = comp,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (record.warningLights.isNotEmpty()) {
                        Text(
                            text = "Dashboard Warning Lights",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            record.warningLights.forEach { lamp ->
                                Surface(
                                    color = tvaColors.accentAmberSoft,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, TvaAmber400)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = TvaAmber900,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = lamp,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = TvaAmber900
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 3. Symptoms List
            item {
                if (record.symptoms.isNotEmpty()) {
                    DossierCard(
                        title = if (preferHindi) "गाड़ी / मशीन में दिखने वाले लक्षण (Symptoms)" else "Observed Vehicle / Machine Symptoms",
                        cardColor = cardContainer,
                        borderColor = cardBorder
                    ) {
                        record.symptoms.forEach { sym ->
                            val symText = if (preferHindi) DtcHindiExplainer.translateSymptomToHindi(sym, record.code) else sym
                            Row(
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .padding(top = 6.dp)
                                        .size(6.dp)
                                        .background(TvaAmber400, CircleShape)
                                )
                                Text(
                                    text = symText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                    lineHeight = if (preferHindi) 22.sp else 20.sp
                                )
                            }
                        }
                    }
                }
            }

            // 4. Possible Causes with HIGH / MEDIUM / LOW Likelihood Badges
            item {
                if (record.possibleCauses.isNotEmpty()) {
                    DossierCard(
                        title = if (preferHindi) "संभावित कारण (Possible Causes)" else "Possible Causes (Likelihood Ranking)",
                        cardColor = cardContainer,
                        borderColor = cardBorder
                    ) {
                        record.possibleCauses.forEach { cause ->
                            val (badgeBg, badgeFg) = when (cause.likelihood.uppercase()) {
                                "HIGH" -> TvaRose100 to TvaRose900
                                "LOW" -> TvaEmerald100 to TvaEmerald900
                                else -> tvaColors.accentAmberSoft to TvaAmber900
                            }
                            Surface(
                                color = if (isDark) TvaSlate900 else TvaSlate50,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            color = badgeBg,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = cause.likelihood.uppercase(),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = badgeFg,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = cause.system,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = if (preferHindi) DtcHindiExplainer.translateCauseToHindi(cause.text) else cause.text,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                        lineHeight = if (preferHindi) 22.sp else 20.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Required Tools & Safety Precautions
            item {
                DossierCard(
                    title = if (preferHindi) "जरूरी टूल्स और सुरक्षा सावधानियां (Tools & Safety)" else "Required Tools & Safety Precautions",
                    cardColor = cardContainer,
                    borderColor = cardBorder
                ) {
                    record.requiredTools.forEach { toolItem ->
                        Surface(
                            color = if (isDark) TvaSlate900 else TvaSlate50,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, cardBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Build,
                                        contentDescription = null,
                                        tint = tvaColors.infoBlue,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = toolItem.tool,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = "Spec: ${toolItem.specification}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = if (preferHindi) "अपेक्षित मान: ${toolItem.expectedMeasurement}" else "Expected: ${toolItem.expectedMeasurement}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                    color = TvaEmerald500,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    if (record.safetyPrecautions.isNotEmpty()) {
                        Surface(
                            color = tvaColors.dangerSoft,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TvaRose600.copy(alpha = 0.4f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = tvaColors.danger,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (preferHindi) "सुरक्षा सावधानियां (Safety Precautions)" else "Safety Precautions",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                        fontWeight = FontWeight.Bold,
                                        color = tvaColors.danger
                                    )
                                }
                                record.safetyPrecautions.forEach { warn ->
                                    Text(
                                        text = "• ${if (preferHindi) DtcHindiExplainer.translateSafetyToHindi(warn) else warn}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                        lineHeight = if (preferHindi) 20.sp else 17.sp,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 6. Step-by-Step Diagnostic Procedure
            item {
                if (record.diagnosticProcedure.isNotEmpty()) {
                    DossierCard(
                        title = if (preferHindi) "स्टेप-बाय-स्टेप जांच प्रक्रिया (Diagnostic Steps)" else "Step-by-Step Diagnostic Procedure",
                        cardColor = cardContainer,
                        borderColor = cardBorder
                    ) {
                        record.diagnosticProcedure.forEach { step ->
                            Surface(
                                color = if (isDark) TvaSlate900 else TvaSlate50,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, cardBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .background(TvaSlate900, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = step.step.toString(),
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = TvaAmber400
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = step.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = if (preferHindi) {
                                            DtcHindiExplainer.translateDiagnosticStepToHindi(
                                                stepNum = step.step,
                                                title = step.title,
                                                procedure = step.procedure,
                                                toolRequired = step.toolRequired,
                                                expectedReading = step.expectedReading
                                            )
                                        } else step.procedure,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                        lineHeight = if (preferHindi) 22.sp else 20.sp
                                    )
                                    Text(
                                        text = if (preferHindi) "टूल: ${step.toolRequired}" else "Tool: ${step.toolRequired}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                        color = tvaColors.infoBlue
                                    )
                                    Text(
                                        text = if (preferHindi) "अपेक्षित रीडिंग: ${step.expectedReading}" else "Expected Reading: ${step.expectedReading}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                        color = TvaEmerald500,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 7. Wiring Harness Checks & Multimeter / Scan Tool Instructions
            item {
                if (record.wiringHarnessChecks.isNotEmpty() || record.multimeterScanToolInstructions.isNotEmpty()) {
                    DossierCard(
                        title = if (preferHindi) "वायरिंग हार्नेस व मल्टीमीटर जांच" else "Wiring Harness & Multimeter / Scan Tool Checks",
                        cardColor = cardContainer,
                        borderColor = cardBorder
                    ) {
                        if (record.wiringHarnessChecks.isNotEmpty()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Cable, contentDescription = null, tint = tvaColors.infoBlue, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (preferHindi) "वायरिंग हार्नेस जांच (Wiring Harness)" else "Wiring Harness Checks",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            record.wiringHarnessChecks.forEachIndexed { i, check ->
                                Text(
                                    text = "${i + 1}. ${if (preferHindi) DtcHindiExplainer.translateHarnessCheckToHindi(check) else check}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                    lineHeight = if (preferHindi) 20.sp else 17.sp
                                )
                            }
                        }
                        if (record.multimeterScanToolInstructions.isNotEmpty()) {
                            HorizontalDivider(color = cardBorder)
                            Text(
                                text = if (preferHindi) "मल्टीमीटर व स्कैन टूल निर्देश" else "Multimeter & Scan Tool Instructions",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                fontWeight = FontWeight.Bold
                            )
                            record.multimeterScanToolInstructions.forEach { inst ->
                                Text(
                                    text = "• ${if (preferHindi) DtcHindiExplainer.translateHarnessCheckToHindi(inst) else inst}",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                    lineHeight = if (preferHindi) 20.sp else 17.sp
                                )
                            }
                        }
                    }
                }
            }

            // 8. Recommended Repair Actions & Post-Repair Verification
            item {
                DossierCard(
                    title = if (preferHindi) "सुझाई गई मरम्मत व टेस्ट सत्यापन (Repairs & Verification)" else "Recommended Repairs & Post-Repair Verification",
                    cardColor = cardContainer,
                    borderColor = cardBorder
                ) {
                    if (record.recommendedRepairActions.isNotEmpty()) {
                        Text(
                            text = if (preferHindi) "मरम्मत के कदम (Recommended Repairs)" else "Recommended Repair Actions",
                            style = MaterialTheme.typography.titleSmall,
                            fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                            fontWeight = FontWeight.Bold
                        )
                        record.recommendedRepairActions.forEachIndexed { idx, action ->
                            Text(
                                text = "${idx + 1}. ${if (preferHindi) DtcHindiExplainer.translateRepairToHindi(action) else action}",
                                style = MaterialTheme.typography.bodyMedium,
                                fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                lineHeight = if (preferHindi) 22.sp else 20.sp
                            )
                        }
                    }
                    if (record.postRepairVerification.isNotEmpty()) {
                        HorizontalDivider(color = cardBorder)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = TvaEmerald500, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (preferHindi) "मरम्मत के बाद जांच (Post-Repair Verification)" else "Post-Repair Verification",
                                style = MaterialTheme.typography.titleSmall,
                                fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                fontWeight = FontWeight.Bold,
                                color = TvaEmerald500
                            )
                        }
                        record.postRepairVerification.forEach { step ->
                            Text(
                                text = "✓ ${if (preferHindi) DtcHindiExplainer.translatePostVerificationToHindi(step, record.code) else step}",
                                style = MaterialTheme.typography.bodySmall,
                                fontFamily = if (preferHindi) DevanagariFamily else InterFamily,
                                lineHeight = if (preferHindi) 20.sp else 17.sp
                            )
                        }
                    }
                }
            }

            // 9. Compatible Models, Applicable Years & Clickable Related Codes
            item {
                DossierCard(
                    title = if (preferHindi) "सपोर्टेड मॉडल और संबंधित कोड (Coverage & Related DTCs)" else "Vehicle Coverage & Related Fault Codes",
                    cardColor = cardContainer,
                    borderColor = cardBorder
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Default.DirectionsCar, contentDescription = null, tint = tvaColors.infoBlue, modifier = Modifier.size(18.dp))
                        Text(
                            text = "${record.manufacturer} • Years: ${record.applicableYears}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (record.compatibleModels.isNotEmpty()) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            record.compatibleModels.forEach { model ->
                                Surface(
                                    color = if (isDark) TvaSlate800 else TvaSlate100,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = model,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                    if (record.relatedCodes.isNotEmpty()) {
                        HorizontalDivider(color = cardBorder)
                        Text(
                            text = "Related DTCs (Tap to inspect dossier)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            record.relatedCodes.forEach { rel ->
                                Surface(
                                    color = TvaSlate900,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, TvaAmber400),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .clickable { onSelectRelatedCode(rel) }
                                        .testTag("dossier_related_code_$rel")
                                ) {
                                    Text(
                                        text = rel,
                                        style = TvaDtcCodeStyle.copy(fontSize = 13.sp),
                                        color = TvaAmber400,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 10. Workshop Dispatch / Parts / AI Copilot Actions
            item {
                val baseRecord: DtcRecord = remember(record.id) { record.toDtcRecord() }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onNavigateParts(baseRecord.recommendedOemPart.take(14)) },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("OEM Part", maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = { onRequestMechanic("${record.code}: ${record.standardTitle}") },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.Engineering, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Mechanic", maxLines = 1)
                    }
                    if (record.youtubeId != null) {
                        Button(
                            onClick = { openExternalUrl(context, "https://www.youtube.com/watch?v=${record.youtubeId}") },
                            colors = ButtonDefaults.buttonColors(containerColor = TvaRose600)
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Watch repair video", modifier = Modifier.size(16.dp))
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
