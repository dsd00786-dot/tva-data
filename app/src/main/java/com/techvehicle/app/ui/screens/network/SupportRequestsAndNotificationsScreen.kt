package com.techvehicle.app.ui.screens.network

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RateReview
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.techvehicle.app.data.network.MechanicNetworkCatalog
import com.techvehicle.app.data.network.NetworkCatalogConfig
import com.techvehicle.app.data.network.NetworkNotification
import com.techvehicle.app.data.network.ProfessionalPublicProfile
import com.techvehicle.app.data.network.SupportRequest
import com.techvehicle.app.data.network.SupportRequestInput
import com.techvehicle.app.data.network.SupportRequestStatus
import com.techvehicle.app.data.network.SupportType
import com.techvehicle.app.location.LiveLocationState
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.dialPhoneNumber
import com.techvehicle.app.ui.theme.LocalTvaColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SupportRequestsAndNotificationsScreen(
    targetProfessional: ProfessionalPublicProfile?,
    catalog: NetworkCatalogConfig,
    liveLocationState: LiveLocationState,
    defaultLocationLabel: String,
    mySentRequests: List<SupportRequest>,
    incomingRequests: List<SupportRequest>,
    notifications: List<NetworkNotification>,
    currentUserId: String,
    isSignedIn: Boolean,
    defaultUserName: String,
    defaultUserPhone: String,
    isSubmitting: Boolean,
    actionMessage: String?,
    errorMessage: String?,
    onCreateSupportRequest: (SupportRequestInput, List<Uri>, () -> Unit) -> Unit,
    onUpdateRequestStatus: (SupportRequest, SupportRequestStatus, String) -> Unit,
    onSubmitReview: (
        request: SupportRequest,
        overall: Int,
        quality: Int,
        qualityNote: String,
        behaviour: Int,
        behaviourNote: String,
        tech: Int,
        techNote: String,
        written: String,
        onSuccess: () -> Unit
    ) -> Unit,
    onMarkNotificationRead: (String) -> Unit,
    onClearMessages: () -> Unit,
    onRequestAuth: (String) -> Unit,
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val tvaColors = LocalTvaColors.current
    var activeTab by rememberSaveable { mutableStateOf("SENT") }
    var reviewTargetRequest by remember { mutableStateOf<SupportRequest?>(null) }

    // Composer fields when opened with targetProfessional
    var showComposer by rememberSaveable(targetProfessional?.uid) {
        mutableStateOf(targetProfessional != null)
    }
    var requesterName by rememberSaveable { mutableStateOf(defaultUserName) }
    var requesterPhone by rememberSaveable { mutableStateOf(defaultUserPhone) }
    var selectedCategory by rememberSaveable { mutableStateOf(targetProfessional?.vehicleCategories?.firstOrNull() ?: MechanicNetworkCatalog.VEHICLE_CATEGORIES.first()) }
    var selectedBrand by rememberSaveable { mutableStateOf(targetProfessional?.vehicleBrands?.firstOrNull() ?: MechanicNetworkCatalog.VEHICLE_BRANDS.first()) }
    var vehicleModel by rememberSaveable { mutableStateOf("") }
    var vehicleYear by rememberSaveable { mutableStateOf("") }
    var problemDescription by rememberSaveable { mutableStateOf("") }
    var dtcCode by rememberSaveable { mutableStateOf("") }
    var locationText by rememberSaveable {
        mutableStateOf(liveLocationState.currentLocation?.shortLabel?.ifBlank { defaultLocationLabel } ?: defaultLocationLabel)
    }
    var supportType by rememberSaveable { mutableStateOf(SupportType.ON_SITE_SERVICE) }
    var attachedUris by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var localError by rememberSaveable { mutableStateOf<String?>(null) }

    val mediaLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(5)
    ) { uris ->
        if (uris.isNotEmpty()) attachedUris = uris.take(5)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = "Support Requests & Alerts",
            subtitle = targetProfessional?.let { "Requesting ${it.fullName}" } ?: "Live Job Tracking & Notifications",
            onBack = onBack,
            onThemeClick = onThemeClick
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("support_requests_lazy_column"),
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
            val combinedError = localError ?: errorMessage
            if (!combinedError.isNullOrBlank()) {
                item {
                    Surface(color = tvaColors.dangerSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(combinedError, style = MaterialTheme.typography.bodySmall, color = tvaColors.danger, modifier = Modifier.weight(1f))
                            TextButton(onClick = { localError = null; onClearMessages() }) { Text("Dismiss") }
                        }
                    }
                }
            }

            if (targetProfessional != null && showComposer) {
                item(key = "request_composer") {
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, tvaColors.accentAmber),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("support_request_composer")
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Send Request to ${targetProfessional.fullName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                TextButton(onClick = { showComposer = false }) { Text("Hide") }
                            }

                            Text("Support Type", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SupportType.entries.forEach { st ->
                                    FilterChip(
                                        selected = supportType == st,
                                        onClick = { supportType = st },
                                        label = { Text(st.label) }
                                    )
                                }
                            }

                            Text("Vehicle Category", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                MechanicNetworkCatalog.VEHICLE_CATEGORIES.forEach { cat ->
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text(cat) }
                                    )
                                }
                            }

                            Text("Vehicle Brand", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                MechanicNetworkCatalog.allBrands(catalog.customBrands).take(12).forEach { brand ->
                                    FilterChip(
                                        selected = selectedBrand == brand,
                                        onClick = { selectedBrand = brand },
                                        label = { Text(brand) }
                                    )
                                }
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = vehicleModel,
                                    onValueChange = { vehicleModel = it },
                                    label = { Text("Vehicle Model *") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.3f).testTag("req_model_input")
                                )
                                OutlinedTextField(
                                    value = vehicleYear,
                                    onValueChange = { vehicleYear = it.filter { c -> c.isDigit() }.take(4) },
                                    label = { Text("Year (Opt)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(0.7f)
                                )
                            }

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = requesterName,
                                    onValueChange = { requesterName = it },
                                    label = { Text("Your Name") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = requesterPhone,
                                    onValueChange = { requesterPhone = it.take(15) },
                                    label = { Text("Phone (Opt)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            OutlinedTextField(
                                value = dtcCode,
                                onValueChange = { dtcCode = it.take(40) },
                                label = { Text("DTC Fault Code (Optional, e.g. P0299 / JCB-2001)") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedTextField(
                                value = problemDescription,
                                onValueChange = { problemDescription = it.take(1500) },
                                label = { Text("Problem Description *") },
                                minLines = 3,
                                modifier = Modifier.fillMaxWidth().testTag("req_problem_input")
                            )

                            OutlinedTextField(
                                value = locationText,
                                onValueChange = { locationText = it.take(200) },
                                label = { Text("Service Location *") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )

                            OutlinedButton(
                                onClick = {
                                    mediaLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    if (attachedUris.isEmpty()) "Attach Issue Photos / Screenshots (Max 5)"
                                    else "${attachedUris.size} Photo(s) Attached"
                                )
                            }

                            Button(
                                onClick = {
                                    if (!isSignedIn) {
                                        onRequestAuth("Sign in to submit your Support Request.")
                                        return@Button
                                    }
                                    if (vehicleModel.trim().isEmpty() || problemDescription.trim().isEmpty() || locationText.trim().isEmpty()) {
                                        localError = "Enter Vehicle Model, Problem Description, and Location."
                                        return@Button
                                    }
                                    localError = null
                                    val geo = liveLocationState.currentLocation
                                    onCreateSupportRequest(
                                        SupportRequestInput(
                                            requesterName = requesterName.ifBlank { "TVA User" },
                                            requesterPhone = requesterPhone,
                                            professional = targetProfessional,
                                            vehicleCategory = selectedCategory,
                                            vehicleBrand = selectedBrand,
                                            vehicleModel = vehicleModel,
                                            vehicleYear = vehicleYear,
                                            problemDescription = problemDescription,
                                            dtcCode = dtcCode,
                                            locationText = locationText,
                                            latitude = geo?.latitude ?: 0.0,
                                            longitude = geo?.longitude ?: 0.0,
                                            supportType = supportType
                                        ),
                                        attachedUris
                                    ) {
                                        showComposer = false
                                        vehicleModel = ""
                                        problemDescription = ""
                                        dtcCode = ""
                                        attachedUris = emptyList()
                                    }
                                },
                                enabled = !isSubmitting,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = tvaColors.accentAmber,
                                    contentColor = tvaColors.onAccentAmber
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("req_submit_btn")
                            ) {
                                if (isSubmitting) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Submit Support Request", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }

            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = activeTab == "SENT",
                        onClick = { activeTab = "SENT" },
                        shape = SegmentedButtonDefaults.itemShape(0, 3)
                    ) { Text("Sent (${mySentRequests.size})", maxLines = 1) }
                    SegmentedButton(
                        selected = activeTab == "INCOMING",
                        onClick = { activeTab = "INCOMING" },
                        shape = SegmentedButtonDefaults.itemShape(1, 3)
                    ) { Text("Jobs (${incomingRequests.size})", maxLines = 1) }
                    SegmentedButton(
                        selected = activeTab == "ALERTS",
                        onClick = { activeTab = "ALERTS" },
                        shape = SegmentedButtonDefaults.itemShape(2, 3)
                    ) { Text("Alerts (${notifications.count { !it.read }})", maxLines = 1) }
                }
            }

            when (activeTab) {
                "SENT" -> {
                    if (mySentRequests.isEmpty()) {
                        item {
                            Text(
                                text = "You haven't sent any support requests yet.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(mySentRequests, key = { "sent_${it.id}" }) { req ->
                            val status = req.resolvedStatus
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${req.professionalName} • ${req.vehicleBrand} ${req.vehicleModel}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Surface(color = tvaColors.infoBlueSoft, shape = RoundedCornerShape(8.dp)) {
                                            Text(status.label, style = MaterialTheme.typography.labelSmall, color = tvaColors.infoBlue, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                        }
                                    }
                                    Text("${req.resolvedSupportType.label} • ${req.locationText}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(req.problemDescription, style = MaterialTheme.typography.bodySmall)
                                    if (req.statusNote.isNotBlank()) {
                                        Text("Update: ${req.statusNote}", style = MaterialTheme.typography.labelSmall, color = tvaColors.infoBlue)
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        if (req.professionalPhoneRevealed.isNotBlank()) {
                                            OutlinedButton(
                                                onClick = { dialPhoneNumber(context, req.professionalPhoneRevealed) },
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Call Pro")
                                            }
                                        }
                                        if (status == SupportRequestStatus.PENDING || status == SupportRequestStatus.ACCEPTED) {
                                            OutlinedButton(
                                                onClick = { onUpdateRequestStatus(req, SupportRequestStatus.CANCELLED, "Cancelled by user") },
                                                modifier = Modifier.weight(1f)
                                            ) { Text("Cancel") }
                                        }
                                        // Verified Review strictly gated to COMPLETED jobs by the requester
                                        if (status == SupportRequestStatus.COMPLETED && !req.reviewed && req.userId == currentUserId) {
                                            Button(
                                                onClick = { reviewTargetRequest = req },
                                                colors = ButtonDefaults.buttonColors(containerColor = tvaColors.accentAmber, contentColor = tvaColors.onAccentAmber),
                                                modifier = Modifier
                                                    .weight(1.2f)
                                                    .testTag("open_review_dialog_${req.id}")
                                            ) {
                                                Icon(Icons.Default.RateReview, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text("Rate & Review", fontWeight = FontWeight.Bold)
                                            }
                                        } else if (req.reviewed) {
                                            Text("✓ Reviewed", style = MaterialTheme.typography.labelMedium, color = tvaColors.success, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                "INCOMING" -> {
                    if (incomingRequests.isEmpty()) {
                        item {
                            Text("No incoming professional jobs.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        items(incomingRequests, key = { "inc_${it.id}" }) { req ->
                            val status = req.resolvedStatus
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text("${req.requesterName} • ${req.vehicleBrand} ${req.vehicleModel}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                        Text(status.label, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = tvaColors.infoBlue)
                                    }
                                    Text(req.problemDescription, style = MaterialTheme.typography.bodySmall)
                                    if (!status.isTerminal) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            if (status == SupportRequestStatus.PENDING) {
                                                OutlinedButton(
                                                    onClick = { onUpdateRequestStatus(req, SupportRequestStatus.REJECTED, "Unavailable") },
                                                    modifier = Modifier.weight(1f)
                                                ) { Text("Reject") }
                                                Button(
                                                    onClick = { onUpdateRequestStatus(req, SupportRequestStatus.ACCEPTED, "Accepted") },
                                                    modifier = Modifier.weight(1f)
                                                ) { Text("Accept") }
                                            } else {
                                                Button(
                                                    onClick = { onUpdateRequestStatus(req, SupportRequestStatus.COMPLETED, "Completed successfully") },
                                                    colors = ButtonDefaults.buttonColors(containerColor = tvaColors.success),
                                                    modifier = Modifier.fillMaxWidth()
                                                ) { Text("Complete Job") }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    if (notifications.isEmpty()) {
                        item {
                            Text("No network notifications yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    } else {
                        items(notifications, key = { "notif_${it.id}" }) { notif ->
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (notif.read) MaterialTheme.colorScheme.surface else tvaColors.infoBlueSoft
                                ),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onMarkNotificationRead(notif.id) }
                            ) {
                                Row(modifier = Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Icon(Icons.Default.Notifications, contentDescription = null, tint = tvaColors.infoBlue, modifier = Modifier.size(18.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(notif.title, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        Text(notif.body, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    reviewTargetRequest?.let { req ->
        CompletedJobReviewDialog(
            request = req,
            onDismiss = { reviewTargetRequest = null },
            onSubmit = { overall, qual, qualNote, beh, behNote, tech, techNote, written ->
                onSubmitReview(req, overall, qual, qualNote, beh, behNote, tech, techNote, written) {
                    reviewTargetRequest = null
                }
            }
        )
    }
}

@Composable
private fun CompletedJobReviewDialog(
    request: SupportRequest,
    onDismiss: () -> Unit,
    onSubmit: (Int, Int, String, Int, String, Int, String, String) -> Unit
) {
    var overall by rememberSaveable { mutableIntStateOf(5) }
    var serviceQuality by rememberSaveable { mutableIntStateOf(5) }
    var serviceQualityNote by rememberSaveable { mutableStateOf("") }
    var behaviour by rememberSaveable { mutableIntStateOf(5) }
    var behaviourNote by rememberSaveable { mutableStateOf("") }
    var techKnowledge by rememberSaveable { mutableIntStateOf(5) }
    var techKnowledgeNote by rememberSaveable { mutableStateOf("") }
    var writtenReview by rememberSaveable { mutableStateOf("") }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .widthIn(max = 520.dp)
                .heightIn(max = 580.dp),
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Rate ${request.professionalName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StarRatingSelector("Overall Rating", overall) { overall = it }
                    StarRatingSelector("Service Quality", serviceQuality) { serviceQuality = it }
                    OutlinedTextField(
                        value = serviceQualityNote,
                        onValueChange = { serviceQualityNote = it.take(400) },
                        label = { Text("Service Quality Feedback (Opt)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    StarRatingSelector("Professional Behaviour", behaviour) { behaviour = it }
                    OutlinedTextField(
                        value = behaviourNote,
                        onValueChange = { behaviourNote = it.take(400) },
                        label = { Text("Behaviour Feedback (Opt)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    StarRatingSelector("Technical Knowledge", techKnowledge) { techKnowledge = it }
                    OutlinedTextField(
                        value = techKnowledgeNote,
                        onValueChange = { techKnowledgeNote = it.take(400) },
                        label = { Text("Technical Knowledge Feedback (Opt)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = writtenReview,
                        onValueChange = { writtenReview = it.take(1000) },
                        label = { Text("Written Review") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onSubmit(
                                overall,
                                serviceQuality,
                                serviceQualityNote,
                                behaviour,
                                behaviourNote,
                                techKnowledge,
                                techKnowledgeNote,
                                writtenReview
                            )
                        },
                        modifier = Modifier.testTag("submit_review_btn")
                    ) { Text("Publish Review") }
                }
            }
        }
    }
}

@Composable
private fun StarRatingSelector(label: String, rating: Int, onChange: (Int) -> Unit) {
    val tvaColors = LocalTvaColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
        Row {
            (1..5).forEach { star ->
                IconButton(onClick = { onChange(star) }, modifier = Modifier.size(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "$star stars",
                        tint = if (star <= rating) tvaColors.accentAmber else MaterialTheme.colorScheme.outlineVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}
