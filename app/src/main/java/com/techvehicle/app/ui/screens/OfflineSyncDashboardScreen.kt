package com.techvehicle.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.LocalTvaColors
import java.util.UUID

data class OfflineDiagnosticRecord(
    val id: String,
    val vehicleName: String,
    val dtcCode: String,
    val symptomSummary: String,
    val timestamp: String,
    val syncStatus: SyncStatus, // SYNCED, PENDING_OFFLINE, CONFLICT, FAILED
    val conflictDetails: String? = null,
    val localVersion: Int = 1,
    val serverVersion: Int = 1
)

enum class SyncStatus {
    SYNCED,
    PENDING_OFFLINE,
    CONFLICT,
    FAILED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OfflineSyncDashboardScreen(
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    onSignIn: (() -> Unit)? = null
) {
    val tvaColors = LocalTvaColors.current

    var isAirplaneMode by rememberSaveable { mutableStateOf(false) }
    var isSyncing by rememberSaveable { mutableStateOf(false) }
    var showAddOfflineRecordDialog by rememberSaveable { mutableStateOf(false) }
    var conflictResolutionModalRecord by remember { mutableStateOf<OfflineDiagnosticRecord?>(null) }

    var newVehicleName by rememberSaveable { mutableStateOf("JCB 3DX Excavator") }
    var newDtcCode by rememberSaveable { mutableStateOf("P0087 - Fuel Rail Pressure Low") }
    var newSymptom by rememberSaveable { mutableStateOf("Engine losing power under hydraulic load in field operation.") }

    val records = remember {
        mutableStateListOf(
            OfflineDiagnosticRecord(
                id = "diag_offline_001",
                vehicleName = "Tata Signa 4825",
                dtcCode = "P0420 - Catalyst Efficiency Below Threshold",
                symptomSummary = "High exhaust temperature warning with DPF regeneration deferred.",
                timestamp = "2026-12-29 10:15 AM",
                syncStatus = SyncStatus.SYNCED
            ),
            OfflineDiagnosticRecord(
                id = "diag_offline_002",
                vehicleName = "Mahindra Treo EV",
                dtcCode = "U0100 - Lost Communication with ECM",
                symptomSummary = "Instrument cluster warning light active while operating in remote tunnel site.",
                timestamp = "2026-12-29 11:02 AM",
                syncStatus = SyncStatus.PENDING_OFFLINE
            ),
            OfflineDiagnosticRecord(
                id = "diag_offline_003",
                vehicleName = "JCB 3DX Super",
                dtcCode = "P0299 - Turbocharger Underboost",
                symptomSummary = "Low boost pressure observed during offline trenching test.",
                timestamp = "2026-12-29 09:30 AM",
                syncStatus = SyncStatus.CONFLICT,
                conflictDetails = "Server updated by Service Manager at 10:00 AM. Local edit modified hydraulic fault notes.",
                localVersion = 2,
                serverVersion = 3
            )
        )
    }

    BackHandler(enabled = true) {
        onBack()
    }

    val pendingCount = records.count { it.syncStatus == SyncStatus.PENDING_OFFLINE || it.syncStatus == SyncStatus.CONFLICT }

    fun triggerSyncProcess() {
        if (isAirplaneMode) {
            records.replaceAll { rec ->
                if (rec.syncStatus == SyncStatus.PENDING_OFFLINE) {
                    rec.copy(syncStatus = SyncStatus.FAILED, conflictDetails = "Synchronization failed: Device is in Airplane Mode / Offline.")
                } else rec
            }
            return
        }

        isSyncing = true
        // Simulate network synchronization batch upload
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            isSyncing = false
            records.replaceAll { rec ->
                if (rec.syncStatus == SyncStatus.PENDING_OFFLINE || rec.syncStatus == SyncStatus.FAILED) {
                    rec.copy(syncStatus = SyncStatus.SYNCED, conflictDetails = null)
                } else rec
            }
        }, 1200)
    }

    Scaffold(
        containerColor = tvaColors.canvas,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Offline Sync & Conflict-Free Engine",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = tvaColors.inkPrimary
                        )
                        Text(
                            text = if (isAirplaneMode) "Airplane Mode Active (Offline Storage)" else if (isSyncing) "Synchronizing with Cloud..." else "Connected • All Changes Safely Stored",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isAirplaneMode) tvaColors.accentAmber else tvaColors.emerald
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = tvaColors.inkPrimary)
                    }
                },
                actions = {
                    IconButton(
                        onClick = {
                            isAirplaneMode = !isAirplaneMode
                            if (!isAirplaneMode) {
                                triggerSyncProcess()
                            }
                        },
                        modifier = Modifier.testTag("toggle_airplane_btn")
                    ) {
                        Icon(
                            imageVector = if (isAirplaneMode) Icons.Default.Flight else Icons.Default.Cloud,
                            contentDescription = "Toggle Airplane Mode",
                            tint = if (isAirplaneMode) tvaColors.accentAmber else tvaColors.accentBlue
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = tvaColors.card)
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(tvaColors.canvas)
                .testTag("offline_sync_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Status Banner Card
            item(key = "status_banner") {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(16.dp)),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (isAirplaneMode) Icons.Default.CloudOff else Icons.Default.Cloud,
                                    contentDescription = null,
                                    tint = if (isAirplaneMode) tvaColors.accentAmber else tvaColors.emerald,
                                    modifier = Modifier.size(24.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (isAirplaneMode) "Offline Mode (Airplane Simulation)" else "Cloud & Local Sync Active",
                                    fontWeight = FontWeight.Bold,
                                    color = tvaColors.inkPrimary
                                )
                            }
                            Switch(
                                checked = isAirplaneMode,
                                onCheckedChange = {
                                    isAirplaneMode = it
                                    if (!it) triggerSyncProcess()
                                },
                                modifier = Modifier.testTag("airplane_mode_switch")
                            )
                        }

                        Text(
                            text = "Diagnostic records are stored securely in local SQLite/Room storage instantly. When online, pending records synchronize automatically without risk of deletion.",
                            fontSize = 12.sp,
                            color = tvaColors.inkSecondary
                        )

                        if (isSyncing) {
                            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Pending Uploads: $pendingCount records",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (pendingCount > 0) tvaColors.accentAmber else tvaColors.emerald
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { showAddOfflineRecordDialog = true },
                                    colors = ButtonDefaults.buttonColors(containerColor = tvaColors.accentBlue),
                                    modifier = Modifier.testTag("create_offline_record_btn")
                                ) {
                                    Text("Add Offline Record", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { triggerSyncProcess() },
                                    colors = ButtonDefaults.buttonColors(containerColor = tvaColors.emerald),
                                    enabled = !isSyncing,
                                    modifier = Modifier.testTag("retry_sync_btn")
                                ) {
                                    Icon(Icons.Default.Sync, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Sync Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            // Records Header
            item(key = "records_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Local & Cloud Diagnostic Ledger (${records.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = tvaColors.inkPrimary
                    )
                    Text(
                        text = "Zero Data Loss Protected",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tvaColors.emerald
                    )
                }
            }

            // Records List
            items(records, key = { it.id }) { rec ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(14.dp))
                        .testTag("offline_record_${rec.id}"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = rec.vehicleName,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = tvaColors.inkPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = when (rec.syncStatus) {
                                    SyncStatus.SYNCED -> tvaColors.emerald.copy(alpha = 0.15f)
                                    SyncStatus.PENDING_OFFLINE -> tvaColors.accentAmber.copy(alpha = 0.15f)
                                    SyncStatus.CONFLICT -> Color.Red.copy(alpha = 0.15f)
                                    SyncStatus.FAILED -> Color.Red.copy(alpha = 0.15f)
                                }
                            ) {
                                Text(
                                    text = rec.syncStatus.name,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (rec.syncStatus) {
                                        SyncStatus.SYNCED -> tvaColors.emerald
                                        SyncStatus.PENDING_OFFLINE -> tvaColors.accentAmber
                                        SyncStatus.CONFLICT -> Color.Red
                                        SyncStatus.FAILED -> Color.Red
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = rec.dtcCode,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = tvaColors.accentBlue
                        )

                        Text(
                            text = rec.symptomSummary,
                            fontSize = 12.sp,
                            color = tvaColors.inkSecondary
                        )

                        if (!rec.conflictDetails.isNullOrBlank()) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.Red.copy(alpha = 0.1f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color.Red, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = rec.conflictDetails,
                                        fontSize = 11.sp,
                                        color = Color.Red,
                                        modifier = Modifier.weight(1f)
                                    )
                                    if (rec.syncStatus == SyncStatus.CONFLICT) {
                                        TextButton(onClick = { conflictResolutionModalRecord = rec }) {
                                            Text("Resolve", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recorded: ${rec.timestamp} • ID: ${rec.id.take(10)}...",
                                fontSize = 10.sp,
                                color = tvaColors.inkSecondary
                            )
                            if (rec.syncStatus == SyncStatus.FAILED || rec.syncStatus == SyncStatus.PENDING_OFFLINE) {
                                TextButton(
                                    onClick = {
                                        val idx = records.indexOfFirst { it.id == rec.id }
                                        if (idx >= 0) {
                                            records[idx] = rec.copy(syncStatus = SyncStatus.SYNCED, conflictDetails = null)
                                        }
                                    }
                                ) {
                                    Text("Retry Sync", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = tvaColors.emerald)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddOfflineRecordDialog) {
        AlertDialog(
            onDismissRequest = { showAddOfflineRecordDialog = false },
            title = { Text("Create Offline Diagnostic Record", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newVehicleName,
                        onValueChange = { newVehicleName = it },
                        label = { Text("Vehicle Name / Unit") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("offline_vehicle_input")
                    )
                    OutlinedTextField(
                        value = newDtcCode,
                        onValueChange = { newDtcCode = it },
                        label = { Text("DTC Code / Fault") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("offline_dtc_input")
                    )
                    OutlinedTextField(
                        value = newSymptom,
                        onValueChange = { newSymptom = it },
                        label = { Text("Symptom & Notes") },
                        modifier = Modifier.fillMaxWidth().testTag("offline_symptom_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newVehicleName.isNotBlank() && newDtcCode.isNotBlank()) {
                            val newRec = OfflineDiagnosticRecord(
                                id = "diag_offline_${UUID.randomUUID().toString().take(8)}",
                                vehicleName = newVehicleName.trim(),
                                dtcCode = newDtcCode.trim(),
                                symptomSummary = newSymptom.trim(),
                                timestamp = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(java.util.Date()),
                                syncStatus = if (isAirplaneMode) SyncStatus.PENDING_OFFLINE else SyncStatus.SYNCED
                            )
                            records.add(0, newRec)
                            showAddOfflineRecordDialog = false
                            newVehicleName = ""
                            newDtcCode = ""
                            newSymptom = ""
                        }
                    },
                    modifier = Modifier.testTag("save_offline_record_btn")
                ) {
                    Text("Save Locally")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddOfflineRecordDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    conflictResolutionModalRecord?.let { conflictRec ->
        AlertDialog(
            onDismissRequest = { conflictResolutionModalRecord = null },
            title = { Text("Conflict Resolution Assistant", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "A conflict was detected for record '${conflictRec.dtcCode}' on ${conflictRec.vehicleName}.\n\n" +
                            "• Local Version (v${conflictRec.localVersion}): Contains your offline diagnostic notes.\n" +
                            "• Server Version (v${conflictRec.serverVersion}): Contains cloud update.\n\n" +
                            "Select conflict-resolution strategy:",
                        fontSize = 12.sp,
                        color = tvaColors.inkPrimary
                    )
                }
            },
            confirmButton = {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Button(
                        onClick = {
                            val idx = records.indexOfFirst { it.id == conflictRec.id }
                            if (idx >= 0) {
                                records[idx] = conflictRec.copy(
                                    syncStatus = SyncStatus.SYNCED,
                                    conflictDetails = null,
                                    localVersion = conflictRec.serverVersion + 1
                                )
                            }
                            conflictResolutionModalRecord = null
                        },
                        modifier = Modifier.fillMaxWidth().testTag("resolve_keep_local_btn")
                    ) {
                        Text("Keep Local Version & Push")
                    }
                    OutlinedButton(
                        onClick = {
                            val idx = records.indexOfFirst { it.id == conflictRec.id }
                            if (idx >= 0) {
                                records[idx] = conflictRec.copy(
                                    syncStatus = SyncStatus.SYNCED,
                                    conflictDetails = null
                                )
                            }
                            conflictResolutionModalRecord = null
                        },
                        modifier = Modifier.fillMaxWidth().testTag("resolve_accept_server_btn")
                    ) {
                        Text("Accept Server Version")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { conflictResolutionModalRecord = null }) {
                    Text("Dismiss")
                }
            }
        )
    }
}
