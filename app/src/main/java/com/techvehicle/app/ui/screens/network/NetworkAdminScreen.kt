package com.techvehicle.app.ui.screens.network

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techvehicle.app.data.network.AccountStatus
import com.techvehicle.app.data.network.MechanicNetworkCatalog
import com.techvehicle.app.data.network.ModerationReport
import com.techvehicle.app.data.network.NetworkCatalogConfig
import com.techvehicle.app.data.network.ProfessionalPublicProfile
import com.techvehicle.app.data.network.ReportStatus
import com.techvehicle.app.data.network.ReportTargetType
import com.techvehicle.app.data.network.VerificationStatus
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.theme.LocalTvaColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NetworkAdminScreen(
    isAdminUser: Boolean,
    professionals: List<ProfessionalPublicProfile>,
    reports: List<ModerationReport>,
    catalog: NetworkCatalogConfig,
    actionMessage: String?,
    errorMessage: String?,
    onRequestAdminSignIn: () -> Unit,
    onUpdateProfessional: (String, VerificationStatus, Boolean, AccountStatus, Int) -> Unit,
    onResolveReport: (ModerationReport, ReportStatus, String, Boolean) -> Unit,
    onAddCatalogItem: (Boolean, String) -> Unit,
    onRemoveCatalogItem: (Boolean, String) -> Unit,
    onClearMessages: () -> Unit,
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    val tvaColors = LocalTvaColors.current
    var activeTab by rememberSaveable { mutableStateOf("PROS") }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var newBrandInput by rememberSaveable { mutableStateOf("") }
    var newSkillInput by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = "Network Admin & Moderation",
            subtitle = "Verify Professionals • Resolve Reports • Manage Catalog",
            onBack = onBack,
            onThemeClick = onThemeClick
        )

        if (!isAdminUser) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = tvaColors.infoBlue, modifier = Modifier.size(44.dp))
                        Text("Verified Admin Sign-In Required", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text(
                            text = "Sign in with verified admin Gmail (${MechanicNetworkCatalog.ADMIN_EMAIL}) to moderate professionals, inspect suspicious flags, and resolve reports.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(onClick = onRequestAdminSignIn, modifier = Modifier.testTag("admin_sign_in_btn")) {
                            Text("Sign In as Admin")
                        }
                    }
                }
            }
            return
        }

        val filteredPros = remember(professionals, searchQuery) {
            val q = searchQuery.trim().lowercase()
            if (q.isBlank()) professionals
            else professionals.filter { pro ->
                pro.fullName.lowercase().contains(q) ||
                    pro.phoneLast4.contains(q) ||
                    pro.cityLower.contains(q) ||
                    pro.skills.any { it.lowercase().contains(q) } ||
                    pro.vehicleBrands.any { it.lowercase().contains(q) }
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("network_admin_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!actionMessage.isNullOrBlank()) {
                item {
                    Surface(color = tvaColors.successSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(actionMessage, style = MaterialTheme.typography.bodySmall, color = tvaColors.success, modifier = Modifier.weight(1f))
                            TextButton(onClick = onClearMessages) { Text("OK") }
                        }
                    }
                }
            }
            if (!errorMessage.isNullOrBlank()) {
                item {
                    Surface(color = tvaColors.dangerSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = tvaColors.danger, modifier = Modifier.weight(1f))
                            TextButton(onClick = onClearMessages) { Text("Dismiss") }
                        }
                    }
                }
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = activeTab == "PROS",
                        onClick = { activeTab = "PROS" },
                        shape = SegmentedButtonDefaults.itemShape(0, 3)
                    ) { Text("Pros (${professionals.size})", maxLines = 1) }
                    SegmentedButton(
                        selected = activeTab == "REPORTS",
                        onClick = { activeTab = "REPORTS" },
                        shape = SegmentedButtonDefaults.itemShape(1, 3)
                    ) { Text("Reports (${reports.count { it.status == ReportStatus.OPEN.name }})", maxLines = 1) }
                    SegmentedButton(
                        selected = activeTab == "CATALOG",
                        onClick = { activeTab = "CATALOG" },
                        shape = SegmentedButtonDefaults.itemShape(2, 3)
                    ) { Text("Catalog", maxLines = 1) }
                }
            }

            when (activeTab) {
                "PROS" -> {
                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Search name, phone last 4, city, or skill…") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_pro_search_input")
                        )
                    }
                    items(filteredPros, key = { "adm_${it.uid}" }) { pro ->
                        val isSuspended = pro.resolvedAccountStatus == AccountStatus.SUSPENDED
                        val isAdminReviewed = pro.resolvedVerification == VerificationStatus.ADMIN_REVIEWED
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(pro.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${pro.resolvedTypeLabel} • ${pro.city} • ••••${pro.phoneLast4}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Surface(
                                        color = if (isSuspended) tvaColors.dangerSoft else tvaColors.successSoft,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = pro.resolvedAccountStatus.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSuspended) tvaColors.danger else tvaColors.success,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    VerificationStatusBadge(status = pro.resolvedVerification, phoneVerified = pro.phoneVerified)
                                    if (pro.suspiciousFlagsCount > 0) {
                                        Text(
                                            text = "Flags: ${pro.suspiciousFlagsCount}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = tvaColors.danger,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = {
                                            val nextVerif = if (isAdminReviewed) {
                                                VerificationStatus.ADDITIONAL_DOCS_PENDING
                                            } else {
                                                VerificationStatus.ADMIN_REVIEWED
                                            }
                                            onUpdateProfessional(
                                                pro.uid,
                                                nextVerif,
                                                nextVerif == VerificationStatus.ADMIN_REVIEWED,
                                                pro.resolvedAccountStatus,
                                                pro.suspiciousFlagsCount
                                            )
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_verify_pro_${pro.uid}")
                                    ) {
                                        Icon(Icons.Default.VerifiedUser, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isAdminReviewed) "Docs Pending" else "Approve Docs", maxLines = 1)
                                    }
                                    Button(
                                        onClick = {
                                            val nextStatus = if (isSuspended) AccountStatus.ACTIVE else AccountStatus.SUSPENDED
                                            onUpdateProfessional(
                                                pro.uid,
                                                pro.resolvedVerification,
                                                pro.documentsVerified,
                                                nextStatus,
                                                pro.suspiciousFlagsCount
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (isSuspended) tvaColors.success else tvaColors.danger
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("admin_suspend_pro_${pro.uid}")
                                    ) {
                                        Icon(if (isSuspended) Icons.Default.CheckCircle else Icons.Default.Block, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isSuspended) "Reactivate" else "Suspend")
                                    }
                                }
                            }
                        }
                    }
                }
                "REPORTS" -> {
                    if (reports.isEmpty()) {
                        item { Text("No moderation reports filed.", style = MaterialTheme.typography.bodySmall) }
                    } else {
                        items(reports, key = { "rep_${it.id}" }) { rep ->
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${rep.targetType} • ${rep.reason}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(rep.status, style = MaterialTheme.typography.labelSmall, color = tvaColors.warning, fontWeight = FontWeight.Bold)
                                    }
                                    if (rep.details.isNotBlank()) {
                                        Text(rep.details, style = MaterialTheme.typography.bodySmall)
                                    }
                                    if (rep.status == ReportStatus.OPEN.name) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            OutlinedButton(
                                                onClick = { onResolveReport(rep, ReportStatus.DISMISSED, "Dismissed by admin", false) },
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Dismiss") }
                                            Button(
                                                onClick = {
                                                    onResolveReport(
                                                        rep,
                                                        ReportStatus.ACTION_TAKEN,
                                                        "Action taken by admin",
                                                        rep.targetType == ReportTargetType.REVIEW.name
                                                    )
                                                },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Text(if (rep.targetType == ReportTargetType.REVIEW.name) "Hide Review" else "Mark Action")
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    item {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Custom Vehicle Brands", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = newBrandInput,
                                        onValueChange = { newBrandInput = it },
                                        label = { Text("New Brand Name") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(onClick = {
                                        onAddCatalogItem(true, newBrandInput)
                                        newBrandInput = ""
                                    }) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Text("Add")
                                    }
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    catalog.customBrands.forEach { brand ->
                                        FilterChip(
                                            selected = true,
                                            onClick = { onRemoveCatalogItem(true, brand) },
                                            label = { Text(brand) },
                                            trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Remove $brand", modifier = Modifier.size(14.dp)) }
                                        )
                                    }
                                }

                                Text("Custom Skills", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                    OutlinedTextField(
                                        value = newSkillInput,
                                        onValueChange = { newSkillInput = it },
                                        label = { Text("New Skill Name") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Button(onClick = {
                                        onAddCatalogItem(false, newSkillInput)
                                        newSkillInput = ""
                                    }) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Text("Add")
                                    }
                                }
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    catalog.customSkills.forEach { skill ->
                                        FilterChip(
                                            selected = true,
                                            onClick = { onRemoveCatalogItem(false, skill) },
                                            label = { Text(skill) },
                                            trailingIcon = { Icon(Icons.Default.Close, contentDescription = "Remove $skill", modifier = Modifier.size(14.dp)) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
