package com.techvehicle.app.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.data.catalog.DtcCatalogData
import com.techvehicle.app.data.catalog.DtcHindiExplainer
import com.techvehicle.app.data.local.RepairOrderEntity
import com.techvehicle.app.data.network.AvailabilityStatus
import com.techvehicle.app.data.network.NetworkCatalogConfig
import com.techvehicle.app.data.network.ProfessionalDraftInput
import com.techvehicle.app.data.network.ProfessionalPrivateDetails
import com.techvehicle.app.data.network.ProfessionalPublicProfile
import com.techvehicle.app.data.network.SupportRequest
import com.techvehicle.app.data.network.SupportRequestStatus
import com.techvehicle.app.location.LiveLocationState
import com.techvehicle.app.ui.components.SeverityBadge
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.screens.network.ProfessionalPortalScreen
import com.techvehicle.app.ui.theme.DevanagariFamily
import com.techvehicle.app.ui.theme.LocalLanguageController
import com.techvehicle.app.ui.theme.LocalTvaColors
import com.techvehicle.app.ui.theme.SupportedLanguage
import com.techvehicle.app.ui.theme.TvaDtcCodeStyle

@Composable
fun EngineerOnboardingScreen(
    defaultZone: String,
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null,
    isSignedIn: Boolean = false,
    myProfile: ProfessionalPublicProfile? = null,
    myPrivateDetails: ProfessionalPrivateDetails? = null,
    incomingRequests: List<SupportRequest> = emptyList(),
    catalog: NetworkCatalogConfig = NetworkCatalogConfig(),
    liveLocationState: LiveLocationState = LiveLocationState(),
    isSaving: Boolean = false,
    isUploadingPhoto: Boolean = false,
    actionMessage: String? = null,
    errorMessage: String? = null,
    onRequestLiveLocation: () -> Unit = {},
    onUploadPhoto: (Uri, (String) -> Unit) -> Unit = { _, _ -> },
    onSaveOrPublish: (ProfessionalDraftInput, Boolean) -> Unit = { _, _ -> },
    onUpdateDashboardControls: (AvailabilityStatus, Boolean, Int, Boolean, Boolean, Double, Double) -> Unit = { _, _, _, _, _, _, _ -> },
    onUpdateRequestStatus: (SupportRequest, SupportRequestStatus, String) -> Unit = { _, _, _ -> },
    onRequestAuth: (String) -> Unit = {},
    onClearMessages: () -> Unit = {}
) {
    ProfessionalPortalScreen(
        isSignedIn = isSignedIn,
        myProfile = myProfile,
        myPrivateDetails = myPrivateDetails,
        incomingRequests = incomingRequests,
        catalog = catalog,
        liveLocationState = liveLocationState,
        defaultZone = defaultZone,
        isSaving = isSaving,
        isUploadingPhoto = isUploadingPhoto,
        actionMessage = actionMessage,
        errorMessage = errorMessage,
        onRequestLiveLocation = onRequestLiveLocation,
        onUploadPhoto = onUploadPhoto,
        onSaveOrPublish = onSaveOrPublish,
        onUpdateDashboardControls = onUpdateDashboardControls,
        onUpdateRequestStatus = onUpdateRequestStatus,
        onRequestAuth = onRequestAuth,
        onClearMessages = onClearMessages,
        onBack = onBack,
        onThemeClick = onThemeClick
    )
}

@Composable
fun AnalyticsTrendsScreen(
    repairOrders: List<RepairOrderEntity>,
    onOpenDtc: (domain: String, dtcCode: String) -> Unit,
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    val tvaColors = LocalTvaColors.current
    var selectedDomain by rememberSaveable { mutableStateOf("ALL") }

    val domainRecords = remember(selectedDomain) {
        DtcCatalogData.verifiedDtcRecords.filter {
            selectedDomain == "ALL" || it.domain.equals(selectedDomain, ignoreCase = true)
        }
    }

    val severityCounts = remember(domainRecords) {
        listOf("CRITICAL", "HIGH", "MEDIUM", "LOW").map { sev ->
            sev to domainRecords.count { it.severity.equals(sev, ignoreCase = true) }
        }
    }

    val familyCounts = remember(domainRecords) {
        listOf(
            "P" to "Powertrain (P)",
            "U" to "Network CAN (U)",
            "C" to "Chassis / Hydraulics (C)",
            "B" to "Body / Cab (B)"
        ).map { (fam, label) ->
            Triple(fam, label, domainRecords.count { it.categoryChar.equals(fam, ignoreCase = true) })
        }
    }

    val topRecurringDtcs = remember(selectedDomain, domainRecords) {
        when (selectedDomain) {
            "JCB" -> listOf("JCB-2001", "P0001-13", "P2000-00", "B00B7-29", "U1900-16")
            "EV" -> listOf("P0AA6", "P0A0F", "U0100")
            "CAR" -> listOf("P0400", "P0299", "P0341", "C0035", "U0100")
            else -> listOf("P0400", "JCB-2001", "P0299", "P0001-13", "P0AA6")
        }.mapNotNull { code ->
            domainRecords.firstOrNull { it.code.equals(code, ignoreCase = true) }
                ?: DtcCatalogData.verifiedDtcRecords.firstOrNull { it.code.equals(code, ignoreCase = true) }
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = "DTC Failure & Fleet Analytics",
            subtitle = "Recurring Fault Trends & Model Breakdown",
            onBack = onBack,
            onThemeClick = onThemeClick
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("analytics_trends_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val domains = listOf("ALL", "JCB", "CAR", "EV", "COMMERCIAL")
                    items(domains) { dom ->
                        FilterChip(
                            selected = selectedDomain == dom,
                            onClick = { selectedDomain = dom },
                            label = { Text(dom) },
                            modifier = Modifier.testTag("analytics_domain_$dom")
                        )
                    }
                }
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp),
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
                            Icon(Icons.Default.Analytics, contentDescription = null, tint = tvaColors.infoBlue)
                            Text(
                                text = "Catalog & Field Severity Breakdown (${domainRecords.size} Codes • ${repairOrders.size} Orders)",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        val total = domainRecords.size.coerceAtLeast(1)
                        severityCounts.forEach { (sev, count) ->
                            val ratio = count.toFloat() / total.toFloat()
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = sev, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    Text(text = "$count (${(ratio * 100).toInt()}%)", style = MaterialTheme.typography.labelSmall)
                                }
                                LinearProgressIndicator(
                                    progress = { ratio.coerceIn(0f, 1f) },
                                    color = when (sev) {
                                        "CRITICAL" -> tvaColors.danger
                                        "HIGH" -> tvaColors.warning
                                        "MEDIUM" -> tvaColors.infoBlue
                                        else -> tvaColors.success
                                    },
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                            }
                        }

                        HorizontalDivider()

                        Text(
                            text = "Diagnostic Code Family Distribution",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold
                        )
                        familyCounts.forEach { (_, label, count) ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = label, style = MaterialTheme.typography.bodySmall)
                                Text(
                                    text = "$count codes",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = tvaColors.infoBlue
                                )
                            }
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Top Recurring Fault Codes & TSB Insights",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(topRecurringDtcs, key = { "trend_${it.id}" }) { dtc ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onOpenDtc(dtc.domain, dtc.code) }
                        .testTag("analytics_dtc_card_${dtc.code}")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    color = if (dtc.domain == "JCB") tvaColors.accentAmber else tvaColors.infoBlue,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = dtc.code,
                                        style = TvaDtcCodeStyle.copy(fontSize = 13.sp),
                                        color = if (dtc.domain == "JCB") tvaColors.onAccentAmber else Color.White,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                SeverityBadge(dtc.severity)
                            }
                            val activeLang = LocalLanguageController.current.currentLanguage
                            if (activeLang == SupportedLanguage.HINDI) {
                                Text(
                                    text = DtcHindiExplainer.resolveRecordHindi(dtc),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontFamily = DevanagariFamily,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = dtc.faultDescription,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Text(
                                    text = dtc.faultDescription,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "${dtc.manufacturer} • ${dtc.affectedSystem}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = "Open DTC diagnostic",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
