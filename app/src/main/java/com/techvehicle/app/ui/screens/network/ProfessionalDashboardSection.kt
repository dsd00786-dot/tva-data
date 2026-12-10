package com.techvehicle.app.ui.screens.network

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.techvehicle.app.data.network.AvailabilityStatus
import com.techvehicle.app.data.network.MechanicNetworkCatalog
import com.techvehicle.app.data.network.ProfessionalPrivateDetails
import com.techvehicle.app.data.network.ProfessionalPublicProfile
import com.techvehicle.app.data.network.SupportRequest
import com.techvehicle.app.data.network.SupportRequestStatus
import com.techvehicle.app.ui.theme.LocalTvaColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfessionalDashboardContent(
    profile: ProfessionalPublicProfile,
    privateDetails: ProfessionalPrivateDetails?,
    incomingRequests: List<SupportRequest>,
    onEditProfile: () -> Unit,
    onUpdateControls: (
        availability: AvailabilityStatus,
        pauseNewRequests: Boolean,
        serviceRadiusKm: Int,
        locationVisibility: Boolean,
        phoneVisibility: Boolean,
        exactLat: Double,
        exactLon: Double
    ) -> Unit,
    onUpdateRequestStatus: (SupportRequest, SupportRequestStatus, String) -> Unit
) {
    val tvaColors = LocalTvaColors.current
    val newCount = incomingRequests.count { it.resolvedStatus == SupportRequestStatus.PENDING }
    val acceptedCount = incomingRequests.count {
        it.resolvedStatus == SupportRequestStatus.ACCEPTED ||
            it.resolvedStatus == SupportRequestStatus.IN_PROGRESS
    }
    val completedCount = incomingRequests.count { it.resolvedStatus == SupportRequestStatus.COMPLETED }
        .coerceAtLeast(profile.completedJobsCount)

    val exactLat = privateDetails?.exactLatitude ?: profile.approxLatitude
    val exactLon = privateDetails?.exactLongitude ?: profile.approxLongitude

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Overview & Status Card
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("pro_dashboard_overview_card")
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = profile.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${profile.resolvedTypeLabel} • ${if (profile.published) "Published Live" else "Draft (Private)"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = if (profile.published) tvaColors.success else tvaColors.warning
                        )
                    }
                    OutlinedButton(
                        onClick = onEditProfile,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.testTag("pro_dashboard_edit_btn")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit")
                    }
                }

                VerificationStatusBadge(
                    status = profile.resolvedVerification,
                    phoneVerified = profile.phoneVerified
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Profile Completion", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                        Text("${profile.profileCompletionPct}%", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    LinearProgressIndicator(
                        progress = { (profile.profileCompletionPct / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatBox("Views", "${profile.profileViews}", Modifier.weight(1f))
                    StatBox("New", "$newCount", Modifier.weight(1f))
                    StatBox("Active", "$acceptedCount", Modifier.weight(1f))
                    StatBox("Done", "$completedCount", Modifier.weight(1f))
                }

                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.Star, contentDescription = null, tint = tvaColors.accentAmber, modifier = Modifier.size(18.dp))
                    Text(
                        text = if (profile.reviewCount > 0) {
                            "${profile.averageRating} / 5.0 across ${profile.reviewCount} verified reviews"
                        } else {
                            "No verified reviews yet — complete a support job to collect ratings"
                        },
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }
        }

        // Quick Availability & Privacy Controls
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Availability, Radius & Privacy", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    AvailabilityStatus.entries.forEach { avail ->
                        FilterChip(
                            selected = profile.resolvedAvailability == avail,
                            onClick = {
                                onUpdateControls(
                                    avail,
                                    profile.pauseNewRequests,
                                    profile.serviceRadiusKm,
                                    profile.locationVisibility,
                                    profile.phoneVisibility,
                                    exactLat,
                                    exactLon
                                )
                            },
                            label = { Text(avail.label) }
                        )
                    }
                }

                Text("Service Radius (km)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MechanicNetworkCatalog.SERVICE_RADII_KM.forEach { km ->
                        FilterChip(
                            selected = profile.serviceRadiusKm == km,
                            onClick = {
                                onUpdateControls(
                                    profile.resolvedAvailability,
                                    profile.pauseNewRequests,
                                    km,
                                    profile.locationVisibility,
                                    profile.phoneVisibility,
                                    exactLat,
                                    exactLon
                                )
                            },
                            label = { Text("$km km") }
                        )
                    }
                }

                HorizontalDivider()

                ToggleControlRow(
                    title = "Pause New Support Requests",
                    subtitle = "Temporarily hide Request button without unpublishing",
                    checked = profile.pauseNewRequests,
                    onCheckedChange = { paused ->
                        onUpdateControls(
                            profile.resolvedAvailability,
                            paused,
                            profile.serviceRadiusKm,
                            profile.locationVisibility,
                            profile.phoneVisibility,
                            exactLat,
                            exactLon
                        )
                    }
                )
                ToggleControlRow(
                    title = "Show Approximate Map Zone",
                    subtitle = "Shows ~1 km approximate zone on map (never exact address)",
                    checked = profile.locationVisibility,
                    onCheckedChange = { locVis ->
                        onUpdateControls(
                            profile.resolvedAvailability,
                            profile.pauseNewRequests,
                            profile.serviceRadiusKm,
                            locVis,
                            profile.phoneVisibility,
                            exactLat,
                            exactLon
                        )
                    }
                )
                ToggleControlRow(
                    title = "Allow Direct Phone Contact",
                    subtitle = "Signed-in users can call your verified number directly",
                    checked = profile.phoneVisibility,
                    onCheckedChange = { phoneVis ->
                        onUpdateControls(
                            profile.resolvedAvailability,
                            profile.pauseNewRequests,
                            profile.serviceRadiusKm,
                            profile.locationVisibility,
                            phoneVis,
                            exactLat,
                            exactLon
                        )
                    }
                )
            }
        }

        // Incoming Support Requests Queue
        Text(
            text = "Incoming Support Requests (${incomingRequests.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        if (incomingRequests.isEmpty()) {
            Surface(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "No incoming support requests yet.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(14.dp)
                )
            }
        } else {
            incomingRequests.forEach { req ->
                val status = req.resolvedStatus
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
                            Text(
                                text = "${req.vehicleBrand} ${req.vehicleModel}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(color = tvaColors.infoBlueSoft, shape = RoundedCornerShape(8.dp)) {
                                Text(
                                    text = status.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = tvaColors.infoBlue,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = "${req.requesterName} • ${req.resolvedSupportType.label} • ${req.locationText}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(text = req.problemDescription, style = MaterialTheme.typography.bodySmall)
                        if (req.dtcCode.isNotBlank()) {
                            Text(
                                text = "DTC: ${req.dtcCode}",
                                style = MaterialTheme.typography.labelSmall,
                                color = tvaColors.warning,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (!status.isTerminal) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                when (status) {
                                    SupportRequestStatus.PENDING -> {
                                        OutlinedButton(
                                            onClick = { onUpdateRequestStatus(req, SupportRequestStatus.REJECTED, "Unavailable at this time") },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Reject") }
                                        Button(
                                            onClick = { onUpdateRequestStatus(req, SupportRequestStatus.ACCEPTED, "Accepted by technician") },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("Accept") }
                                    }
                                    SupportRequestStatus.ACCEPTED -> {
                                        OutlinedButton(
                                            onClick = { onUpdateRequestStatus(req, SupportRequestStatus.IN_PROGRESS, "Work started") },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("In Progress") }
                                        Button(
                                            onClick = { onUpdateRequestStatus(req, SupportRequestStatus.COMPLETED, "Job completed") },
                                            colors = ButtonDefaults.buttonColors(containerColor = tvaColors.success),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Complete")
                                        }
                                    }
                                    SupportRequestStatus.IN_PROGRESS -> {
                                        Button(
                                            onClick = { onUpdateRequestStatus(req, SupportRequestStatus.COMPLETED, "Job completed") },
                                            colors = ButtonDefaults.buttonColors(containerColor = tvaColors.success),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Mark Job Completed")
                                        }
                                    }
                                    else -> Unit
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ToggleControlRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
            Text(text = title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
