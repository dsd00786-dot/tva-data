package com.techvehicle.app.ui.screens.network

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.techvehicle.app.data.network.MechanicNetworkCatalog
import com.techvehicle.app.data.network.ProfessionalPublicProfile
import com.techvehicle.app.data.network.ProfessionalReview
import com.techvehicle.app.data.network.ReportTargetType
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.dialPhoneNumber
import com.techvehicle.app.ui.theme.LocalTvaColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfessionalProfileScreen(
    profile: ProfessionalPublicProfile?,
    reviews: List<ProfessionalReview>,
    revealedPhone: String?,
    currentUserId: String,
    isSignedIn: Boolean,
    errorMessage: String?,
    onBack: () -> Unit,
    onEditOwnProfile: () -> Unit,
    onRevealAndCall: (String) -> Unit,
    onSendSupportRequest: (ProfessionalPublicProfile) -> Unit,
    onReportTarget: (ReportTargetType, String, String, String, String) -> Unit,
    onThemeClick: (() -> Unit)? = null
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val tvaColors = LocalTvaColors.current

    var reportTarget by rememberSaveable { mutableStateOf<Pair<ReportTargetType, String>?>(null) }
    var reportReason by rememberSaveable { mutableStateOf(MechanicNetworkCatalog.REPORT_REASONS.first()) }
    var reportDetails by rememberSaveable { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = profile?.fullName ?: "Professional Profile",
            subtitle = profile?.resolvedTypeLabel ?: "Verified Network Member",
            onBack = onBack,
            onThemeClick = onThemeClick
        )

        if (profile == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Professional profile unavailable or unpublished.", style = MaterialTheme.typography.bodyMedium)
            }
            return
        }

        val isOwner = isSignedIn && currentUserId == profile.uid
        val publicArea = profile.publicServiceLocation.ifBlank {
            listOf(profile.city, profile.district, profile.state, profile.pinCode)
                .filter { it.isNotBlank() }
                .joinToString(", ")
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("professional_profile_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!errorMessage.isNullOrBlank()) {
                item {
                    Surface(color = tvaColors.dangerSoft, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(errorMessage, style = MaterialTheme.typography.bodySmall, color = tvaColors.danger, modifier = Modifier.padding(12.dp))
                    }
                }
            }

            // Hero Header Card
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(CircleShape)
                                    .background(tvaColors.infoBlueSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                if (profile.photoUrl.isNotBlank()) {
                                    AsyncImage(
                                        model = profile.photoUrl,
                                        contentDescription = profile.fullName,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.size(70.dp)
                                    )
                                } else {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = tvaColors.infoBlue, modifier = Modifier.size(36.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(profile.fullName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                Text(profile.resolvedTypeLabel, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (profile.workshopName.isNotBlank()) {
                                    Text(profile.workshopName, style = MaterialTheme.typography.bodySmall, color = tvaColors.infoBlue, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        VerificationStatusBadge(
                            status = profile.resolvedVerification,
                            phoneVerified = profile.phoneVerified
                        )

                        if (publicArea.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Default.LocationOn, contentDescription = null, tint = tvaColors.success, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "$publicArea • Service Radius: ${profile.serviceRadiusKm} km",
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ProfileMetricChip("${profile.experienceYears} yrs Exp", Modifier.weight(1f))
                            ProfileMetricChip("${profile.completedJobsCount} Verified Jobs", Modifier.weight(1f))
                            ProfileMetricChip(
                                if (profile.reviewCount > 0) "${profile.averageRating}★ (${profile.reviewCount})" else "No Ratings",
                                Modifier.weight(1f)
                            )
                        }

                        if (profile.shortDescription.isNotBlank()) {
                            Text(profile.shortDescription, style = MaterialTheme.typography.bodyMedium)
                        }

                        // Primary Actions
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (isOwner) {
                                Button(
                                    onClick = onEditOwnProfile,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_edit_own_btn")
                                ) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Edit Profile & Dashboard")
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        if (!revealedPhone.isNullOrBlank()) {
                                            dialPhoneNumber(context, revealedPhone)
                                        } else {
                                            onRevealAndCall(profile.uid)
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_contact_btn")
                                ) {
                                    Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (!revealedPhone.isNullOrBlank()) "Call $revealedPhone" else "Contact Pro")
                                }
                                Button(
                                    onClick = { onSendSupportRequest(profile) },
                                    enabled = !profile.pauseNewRequests,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = tvaColors.accentAmber,
                                        contentColor = tvaColors.onAccentAmber
                                    ),
                                    modifier = Modifier
                                        .weight(1.1f)
                                        .testTag("profile_send_request_btn")
                                ) {
                                    Icon(Icons.Default.Build, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (profile.pauseNewRequests) "Paused" else "Send Request", fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            TextButton(
                                onClick = {
                                    val shareText = "${profile.fullName} (${profile.resolvedTypeLabel}) - $publicArea | " +
                                        "Skills: ${profile.skills.take(5).joinToString(", ")} via Tech Vehicle Network"
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Professional Profile"))
                                },
                                modifier = Modifier.testTag("profile_share_btn")
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Share Profile")
                            }

                            if (!isOwner) {
                                TextButton(
                                    onClick = { reportTarget = ReportTargetType.PROFESSIONAL to profile.uid },
                                    modifier = Modifier.testTag("profile_report_btn")
                                ) {
                                    Icon(Icons.Default.Flag, contentDescription = null, tint = tvaColors.danger, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Report Profile", color = tvaColors.danger)
                                }
                            }
                        }
                    }
                }
            }

            // Categories, Brands, Skills, Languages
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Vehicle Categories (${profile.vehicleCategories.size})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            profile.vehicleCategories.forEach { TagPill(it) }
                        }

                        Text("Supported Brands (${profile.vehicleBrands.size})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            profile.vehicleBrands.forEach { TagPill(it) }
                        }

                        Text("Technical Skills & Services (${profile.skills.size})", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            profile.skills.forEach { TagPill(it) }
                        }

                        if (profile.languagesKnown.isNotEmpty()) {
                            Text("Languages: ${profile.languagesKnown.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            // Ratings Breakdown & Verified Reviews
            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Verified Completed-Job Reviews (${reviews.size})",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (reviews.isNotEmpty()) {
                            val avgQual = reviews.map { it.serviceQualityRating }.average()
                            val avgBeh = reviews.map { it.behaviourRating }.average()
                            val avgTech = reviews.map { it.technicalKnowledgeRating }.average()
                            Text(
                                text = "Service Quality: ${"%.1f".format(avgQual)}★ • Behaviour: ${"%.1f".format(avgBeh)}★ • Technical Knowledge: ${"%.1f".format(avgTech)}★",
                                style = MaterialTheme.typography.bodySmall,
                                color = tvaColors.infoBlue,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            Text(
                                text = "No reviews yet. Only users with a completed support request can rate.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            items(reviews, key = { it.id }) { rev ->
                Card(
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(rev.reviewerName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = tvaColors.accentAmber, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("${rev.overallRating}.0", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = "Quality ${rev.serviceQualityRating}★ • Behaviour ${rev.behaviourRating}★ • Tech ${rev.technicalKnowledgeRating}★",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (rev.writtenReview.isNotBlank()) {
                            Text(rev.writtenReview, style = MaterialTheme.typography.bodySmall)
                        }
                        if (!isOwner) {
                            TextButton(
                                onClick = { reportTarget = ReportTargetType.REVIEW to rev.id },
                                contentPadding = PaddingValues(0.dp)
                            ) {
                                Text("Report Review", style = MaterialTheme.typography.labelSmall, color = tvaColors.danger)
                            }
                        }
                    }
                }
            }
        }
    }

    reportTarget?.let { (targetType, targetId) ->
        AlertDialog(
            onDismissRequest = { reportTarget = null },
            title = { Text("Report ${if (targetType == ReportTargetType.PROFESSIONAL) "Professional" else "Review"}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    MechanicNetworkCatalog.REPORT_REASONS.forEach { reason ->
                        FilterChip(
                            selected = reportReason == reason,
                            onClick = { reportReason = reason },
                            label = { Text(reason) }
                        )
                    }
                    OutlinedTextField(
                        value = reportDetails,
                        onValueChange = { reportDetails = it.take(800) },
                        label = { Text("Additional details (optional)") },
                        minLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onReportTarget(targetType, targetId, profile?.uid.orEmpty(), reportReason, reportDetails)
                        reportDetails = ""
                        reportTarget = null
                    }
                ) { Text("Submit Report") }
            },
            dismissButton = {
                TextButton(onClick = { reportTarget = null }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ProfileMetricChip(text: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun TagPill(label: String) {
    Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = RoundedCornerShape(8.dp)) {
        Text(label, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
    }
}
