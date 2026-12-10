package com.techvehicle.app.ui.screens.network

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.techvehicle.app.data.network.AvailabilityStatus
import com.techvehicle.app.data.network.ProfessionalPublicProfile
import com.techvehicle.app.data.network.ProfessionalWithDistance
import com.techvehicle.app.ui.components.openGoogleMapsDirections
import com.techvehicle.app.ui.theme.LocalTvaColors
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun NetworkInteractiveMapCard(
    professionals: List<ProfessionalWithDistance>,
    userLat: Double?,
    userLon: Double?,
    radiusKm: Int?,
    onViewProfile: (ProfessionalPublicProfile) -> Unit,
    onSendRequest: (ProfessionalPublicProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val tvaColors = LocalTvaColors.current
    var selectedId by remember(professionals) {
        mutableStateOf(professionals.firstOrNull()?.profile?.uid)
    }
    val selectedItem = professionals.firstOrNull { it.profile.uid == selectedId }
        ?: professionals.firstOrNull()

    val centerLat = userLat ?: professionals.firstOrNull { it.profile.approxLatitude != 0.0 }?.profile?.approxLatitude ?: 18.52
    val centerLon = userLon ?: professionals.firstOrNull { it.profile.approxLongitude != 0.0 }?.profile?.approxLongitude ?: 73.85
    val maxRange = (radiusKm ?: 50).toFloat().coerceAtLeast(10f)

    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .fillMaxWidth()
            .testTag("network_interactive_map_card")
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Default.LocationOn, contentDescription = null, tint = tvaColors.infoBlue, modifier = Modifier.size(18.dp))
                    Text(
                        text = "Nearby Network Geo-Map (${professionals.size} pros)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "Approx Zones Only",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(tvaColors.infoBlueSoft.copy(alpha = 0.45f))
            ) {
                val widthPx = constraints.maxWidth.toFloat()
                val heightPx = constraints.maxHeight.toFloat()
                val ringColor = tvaColors.infoBlue.copy(alpha = 0.35f)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    val c = Offset(size.width / 2f, size.height / 2f)
                    val maxR = size.minDimension * 0.44f
                    val dash = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    listOf(0.35f, 0.7f, 1.0f).forEach { factor ->
                        drawCircle(
                            color = ringColor,
                            radius = maxR * factor,
                            center = c,
                            style = Stroke(width = 2f, pathEffect = dash)
                        )
                    }
                    drawLine(ringColor.copy(alpha = 0.25f), Offset(0f, c.y), Offset(size.width, c.y), strokeWidth = 1.5f)
                    drawLine(ringColor.copy(alpha = 0.25f), Offset(c.x, 0f), Offset(c.x, size.height), strokeWidth = 1.5f)
                }

                // Center User Pin
                Surface(
                    color = tvaColors.infoBlue,
                    shape = CircleShape,
                    shadowElevation = 4.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(28.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.MyLocation,
                            contentDescription = "Your approximate center",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Professional Pins (approximate coordinates or angular distribution if location hidden)
                professionals.take(18).forEachIndexed { index, item ->
                    val pro = item.profile
                    val (dxRatio, dyRatio) = if (pro.locationVisibility &&
                        (pro.approxLatitude != 0.0 || pro.approxLongitude != 0.0)
                    ) {
                        val dLatKm = (pro.approxLatitude - centerLat) * 111.0
                        val dLonKm = (pro.approxLongitude - centerLon) * 111.0 * cos(Math.toRadians(centerLat))
                        val rx = (dLonKm / maxRange).toFloat().coerceIn(-0.85f, 0.85f)
                        val ry = (-dLatKm / maxRange).toFloat().coerceIn(-0.85f, 0.85f)
                        rx to ry
                    } else {
                        val angle = (index * 47.0) * (Math.PI / 180.0)
                        (cos(angle).toFloat() * 0.55f) to (sin(angle).toFloat() * 0.55f)
                    }

                    val pinX = (widthPx * 0.5f + dxRatio * widthPx * 0.40f).roundToInt() - 28
                    val pinY = (heightPx * 0.5f + dyRatio * heightPx * 0.40f).roundToInt() - 28
                    val isSelected = selectedItem?.profile?.uid == pro.uid
                    val pinColor = when {
                        isSelected -> tvaColors.accentAmber
                        pro.resolvedAvailability == AvailabilityStatus.EMERGENCY_24X7 -> tvaColors.danger
                        pro.resolvedAvailability == AvailabilityStatus.ONLINE -> tvaColors.success
                        else -> tvaColors.infoBlue
                    }

                    Surface(
                        color = pinColor,
                        shape = RoundedCornerShape(999.dp),
                        shadowElevation = if (isSelected) 6.dp else 2.dp,
                        border = BorderStroke(if (isSelected) 2.dp else 1.dp, Color.White),
                        modifier = Modifier
                            .offset { IntOffset(pinX.coerceIn(8, (widthPx - 64).roundToInt().coerceAtLeast(8)), pinY.coerceIn(8, (heightPx - 64).roundToInt().coerceAtLeast(8))) }
                            .clickable { selectedId = pro.uid }
                            .testTag("map_pin_${pro.uid}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Default.Build, contentDescription = null, tint = Color.White, modifier = Modifier.size(11.dp))
                            Text(
                                text = pro.fullName.split(" ").firstOrNull().orEmpty().take(8),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) tvaColors.onAccentAmber else Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            if (selectedItem != null) {
                val pro = selectedItem.profile
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = pro.fullName,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${pro.resolvedTypeLabel} • ${pro.city.ifBlank { pro.publicServiceLocation }}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (selectedItem.distanceKm != null) {
                                Text(
                                    text = "${selectedItem.distanceKm} km",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = tvaColors.success
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(start = 8.dp)) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = tvaColors.accentAmber, modifier = Modifier.size(14.dp))
                                Text(
                                    text = if (pro.reviewCount > 0) "${pro.averageRating}" else "New",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onViewProfile(pro) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Profile")
                            }
                            if (pro.locationVisibility && (pro.approxLatitude != 0.0 || pro.approxLongitude != 0.0)) {
                                OutlinedButton(
                                    onClick = {
                                        openGoogleMapsDirections(
                                            context = context,
                                            latitude = pro.approxLatitude,
                                            longitude = pro.approxLongitude,
                                            label = pro.publicServiceLocation.ifBlank { pro.fullName }
                                        )
                                    },
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(15.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Map")
                                }
                            }
                            Button(
                                onClick = { onSendRequest(pro) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = tvaColors.accentAmber,
                                    contentColor = tvaColors.onAccentAmber
                                ),
                                modifier = Modifier.weight(1.1f),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Request", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = "No published professionals match the active radius/filters on map.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
