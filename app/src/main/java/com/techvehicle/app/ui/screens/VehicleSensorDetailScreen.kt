package com.techvehicle.app.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.data.sensor.VehicleSensorCatalog
import com.techvehicle.app.data.sensor.VehicleSensorItem
import com.techvehicle.app.ui.theme.DevanagariFamily
import com.techvehicle.app.ui.theme.LocalIsDarkTheme

private val AutoDarkBg = Color(0xFF070B14)
private val AutoDarkCard = Color(0xFF111827)
private val AutoDarkBorder = Color(0xFF1F2937)
private val AutoBlue = Color(0xFF3B82F6)
private val AutoEmerald = Color(0xFF10B981)
private val AutoAmber = Color(0xFFF59E0B)
private val AutoRed = Color(0xFFEF4444)

@Composable
fun VehicleSensorDetailScreen(
    sensorId: String,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)
    val isDark = LocalIsDarkTheme.current
    val bg = if (isDark) AutoDarkBg else Color(0xFFF8FAFC)
    val cardBg = if (isDark) AutoDarkCard else Color.White
    val borderColor = if (isDark) AutoDarkBorder else Color(0xFFE2E8F0)
    val textColor = if (isDark) Color.White else Color(0xFF0F172A)
    val secondaryColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    val sensor = remember(sensorId) {
        VehicleSensorCatalog.sensors.firstOrNull { it.id.equals(sensorId, true) }
            ?: VehicleSensorCatalog.sensors.first()
    }

    var expandedDtcCode by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(
        containerColor = bg,
        topBar = {
            Surface(
                color = if (isDark) Color(0xFF0B1220) else Color.White,
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = textColor)
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(color = AutoBlue.copy(alpha = 0.16f), shape = RoundedCornerShape(6.dp)) {
                                Text(
                                    text = sensor.shortName,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = AutoBlue,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = sensor.name,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = textColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Text(
                            text = "${sensor.categoryTitle} • ${sensor.sensorType}",
                            style = MaterialTheme.typography.bodySmall,
                            color = secondaryColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // SECTION 01 - SENSOR IDENTITY
            item {
                SensorSectionCard(title = "SECTION 01 - SENSOR IDENTITY", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        IdentityRow(label = "Full Sensor Name", value = sensor.name, textColor = textColor, secondaryColor = secondaryColor)
                        IdentityRow(label = "Short Name / Abbr", value = sensor.shortName, textColor = textColor, secondaryColor = secondaryColor)
                        IdentityRow(label = "Sensor Category", value = sensor.categoryTitle, textColor = textColor, secondaryColor = secondaryColor)
                        IdentityRow(label = "Sensor Type", value = sensor.sensorType, textColor = textColor, secondaryColor = secondaryColor)
                        IdentityRow(label = "Application", value = sensor.application, textColor = textColor, secondaryColor = secondaryColor)
                        IdentityRow(label = "Vehicle System", value = sensor.vehicleSystem, textColor = textColor, secondaryColor = secondaryColor)
                    }
                }
            }

            // SECTION 02 - WHAT IS THIS SENSOR?
            item {
                SensorSectionCard(title = "SECTION 02 - WHAT IS THIS SENSOR?", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(text = "Hindi Explanation (हिंदी)", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = AutoAmber)
                        Text(text = sensor.whatIsItHi, style = MaterialTheme.typography.bodyMedium.copy(fontFamily = DevanagariFamily), color = textColor)
                        HorizontalDivider(color = borderColor)
                        Text(text = "Technical English Explanation", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = AutoBlue)
                        Text(text = sensor.whatIsItEn, style = MaterialTheme.typography.bodyMedium, color = textColor)
                    }
                }
            }

            // SECTION 03 - WHY IS IT USED?
            item {
                SensorSectionCard(title = "SECTION 03 - WHY IS IT USED?", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sensor.whyUsed.forEach { point ->
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = AutoEmerald, modifier = Modifier.size(18.dp).padding(top = 2.dp))
                                Text(text = point, style = MaterialTheme.typography.bodyMedium, color = textColor, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // SECTION 04 - HOW DOES IT WORK?
            item {
                SensorSectionCard(title = "SECTION 04 - HOW DOES IT WORK?", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sensor.howItWorks.forEachIndexed { idx, step ->
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(color = AutoBlue.copy(alpha = 0.2f), shape = CircleShape, modifier = Modifier.size(20.dp)) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(text = "${idx + 1}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = AutoBlue)
                                    }
                                }
                                Text(text = step, style = MaterialTheme.typography.bodyMedium, color = textColor, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // SECTION 05 - SENSOR LOCATION
            item {
                SensorSectionCard(title = "SECTION 05 - SENSOR LOCATION", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = AutoBlue, modifier = Modifier.size(24.dp))
                        Text(text = sensor.sensorLocation, style = MaterialTheme.typography.bodyMedium, color = textColor, modifier = Modifier.weight(1f))
                    }
                }
            }

            // SECTION 06 - INTERNAL CONSTRUCTION
            item {
                SensorSectionCard(title = "SECTION 06 - INTERNAL CONSTRUCTION", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        sensor.internalConstruction.forEach { item ->
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(text = "•", color = AutoBlue, fontWeight = FontWeight.Bold)
                                Text(text = item, style = MaterialTheme.typography.bodyMedium, color = textColor)
                            }
                        }
                    }
                }
            }

            // SECTION 07 - TECHNICAL SPECIFICATIONS
            item {
                SensorSectionCard(title = "SECTION 07 - TECHNICAL SPECIFICATIONS", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SpecRow("Operating Principle", sensor.technicalSpecs.operatingPrinciple, textColor, secondaryColor)
                        SpecRow("Sensor Type", sensor.technicalSpecs.sensorType, textColor, secondaryColor)
                        SpecRow("Supply Voltage", sensor.technicalSpecs.supplyVoltage, textColor, secondaryColor)
                        SpecRow("Reference Voltage", sensor.technicalSpecs.referenceVoltage, textColor, secondaryColor)
                        SpecRow("Signal Output", sensor.technicalSpecs.signalOutput, textColor, secondaryColor)
                        SpecRow("Resistance", sensor.technicalSpecs.resistance, textColor, secondaryColor)
                        SpecRow("Frequency", sensor.technicalSpecs.frequency, textColor, secondaryColor)
                        SpecRow("Operating Temp", sensor.technicalSpecs.operatingTemperature, textColor, secondaryColor)
                        SpecRow("Range / Limit", sensor.technicalSpecs.range, textColor, secondaryColor)
                        SpecRow("Connector Details", sensor.technicalSpecs.connectorDetails, textColor, secondaryColor)
                    }
                }
            }

            // SECTION 08 - CONNECTOR PINOUT
            item {
                SensorSectionCard(title = "SECTION 08 - CONNECTOR PINOUT", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        sensor.pinouts.forEach { pin ->
                            Surface(
                                color = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(text = pin.pinNumber, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = AutoBlue)
                                        Text(text = "Wire: ${pin.wireColour}", style = MaterialTheme.typography.labelSmall, color = secondaryColor)
                                    }
                                    Text(text = "Function: ${pin.pinFunction}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = textColor)
                                    Text(text = "Power/Gnd: ${pin.powerSupply.ifBlank { pin.ground }}", style = MaterialTheme.typography.bodySmall, color = secondaryColor)
                                    Text(text = "Signal/Test: ${pin.signal.ifBlank { pin.testingMethod }}", style = MaterialTheme.typography.bodySmall, color = secondaryColor)
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 09 - WORKING SIGNAL
            item {
                SensorSectionCard(title = "SECTION 09 - WORKING SIGNAL", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        SpecRow("Signal Type", sensor.signalType, textColor, secondaryColor)
                        SpecRow("Input Signal", sensor.workingSignalInput, textColor, secondaryColor)
                        SpecRow("Output Signal", sensor.workingSignalOutput, textColor, secondaryColor)
                        SpecRow("Normal Behavior", sensor.normalBehavior, textColor, secondaryColor)
                        SpecRow("Abnormal Behavior", sensor.abnormalBehavior, textColor, secondaryColor)
                    }
                }
            }

            // SECTION 10 - RELATED DTC CODES (EXTREMELY IMPORTANT)
            item {
                SensorSectionCard(title = "SECTION 10 - RELATED DTC CODES", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (sensor.dtcMappings.isEmpty()) {
                            Text(text = "No direct DTC fault codes linked to this sensor.", style = MaterialTheme.typography.bodySmall, color = secondaryColor)
                        } else {
                            sensor.dtcMappings.forEach { dtc ->
                                val isExpanded = expandedDtcCode == dtc.code
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFF8FAFC)),
                                    border = BorderStroke(1.dp, if (isExpanded) AutoRed else borderColor),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { expandedDtcCode = if (isExpanded) null else dtc.code }
                                        .testTag("sensor_dtc_${dtc.code}")
                                ) {
                                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Surface(color = AutoRed.copy(alpha = 0.15f), shape = RoundedCornerShape(6.dp)) {
                                                    Text(
                                                        text = dtc.code,
                                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                                        color = AutoRed,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Text(
                                                    text = dtc.classification,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = secondaryColor
                                                )
                                            }
                                            Icon(
                                                imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                                contentDescription = null,
                                                tint = secondaryColor
                                            )
                                        }

                                        Text(
                                            text = dtc.description,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                            color = textColor
                                        )

                                        if (isExpanded) {
                                            HorizontalDivider(color = borderColor)
                                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                                DtcDetailItem("Fault Meaning", dtc.faultMeaning, textColor, secondaryColor)
                                                DtcDetailList("Possible Causes", dtc.possibleCauses, textColor, secondaryColor)
                                                DtcDetailList("Common Symptoms", dtc.commonSymptoms, textColor, secondaryColor)
                                                DtcDetailList("Related Wiring Circuits", dtc.relatedWiringCircuits, textColor, secondaryColor)
                                                DtcDetailItem("Multimeter Checks", dtc.multimeterChecks, textColor, secondaryColor)
                                                DtcDetailItem("Scanner Live-Data Checks", dtc.scannerLiveDataChecks, textColor, secondaryColor)
                                                DtcDetailItem("Repair Recommendations", dtc.repairRecommendations, textColor, secondaryColor)
                                                DtcDetailItem("Verification After Repair", dtc.verificationAfterRepair, textColor, secondaryColor)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // SECTION 11 - COMMON FAILURE SYMPTOMS
            item {
                SensorSectionCard(title = "SECTION 11 - COMMON FAILURE SYMPTOMS", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        sensor.failureSymptoms.forEach { symptom ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(modifier = Modifier.size(6.dp).background(AutoAmber, CircleShape))
                                Text(text = symptom, style = MaterialTheme.typography.bodyMedium, color = textColor)
                            }
                        }
                    }
                }
            }

            // SECTION 12 - ROOT CAUSE ANALYSIS
            item {
                SensorSectionCard(title = "SECTION 12 - ROOT CAUSE ANALYSIS", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        sensor.rootCauses.forEach { cause ->
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = "•", color = AutoRed, fontWeight = FontWeight.Bold)
                                Text(text = cause, style = MaterialTheme.typography.bodyMedium, color = textColor)
                            }
                        }
                    }
                }
            }

            // SECTION 13 - TESTING PROCEDURE
            item {
                SensorSectionCard(title = "SECTION 13 - TESTING PROCEDURE", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        sensor.testingProcedures.forEachIndexed { idx, test ->
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(text = "${idx + 1}.", color = AutoBlue, fontWeight = FontWeight.Bold)
                                Text(text = test, style = MaterialTheme.typography.bodyMedium, color = textColor, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // SECTION 14 - TROUBLESHOOTING
            item {
                SensorSectionCard(title = "SECTION 14 - TROUBLESHOOTING", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        sensor.troubleshootingSteps.forEach { step ->
                            Text(text = step, style = MaterialTheme.typography.bodyMedium, color = textColor)
                        }
                    }
                }
            }

            // SECTION 15 - REPAIR & REPLACEMENT
            item {
                SensorSectionCard(title = "SECTION 15 - REPAIR & REPLACEMENT", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        sensor.repairAndReplacement.forEach { rep ->
                            Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null, tint = AutoEmerald, modifier = Modifier.size(16.dp).padding(top = 2.dp))
                                Text(text = rep, style = MaterialTheme.typography.bodyMedium, color = textColor, modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // SECTION 16 - VEHICLE APPLICATION
            item {
                SensorSectionCard(title = "SECTION 16 - VEHICLE APPLICATION", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        sensor.vehicleApplications.forEach { app ->
                            Surface(color = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9), shape = RoundedCornerShape(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Text(text = app, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = textColor, modifier = Modifier.padding(10.dp))
                            }
                        }
                    }
                }
            }

            // SECTION 17 - TECHNICAL REFERENCES
            item {
                SensorSectionCard(title = "SECTION 17 - TECHNICAL REFERENCES", cardBg = cardBg, borderColor = borderColor, textColor = textColor) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        sensor.technicalReferences.forEach { ref ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(imageVector = Icons.Default.Info, contentDescription = null, tint = secondaryColor, modifier = Modifier.size(16.dp))
                                Text(text = ref, style = MaterialTheme.typography.bodySmall, color = secondaryColor)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SensorSectionCard(
    title: String,
    cardBg: Color,
    borderColor: Color,
    textColor: Color,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, borderColor),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                color = AutoBlue
            )
            HorizontalDivider(color = borderColor)
            content()
        }
    }
}

@Composable
fun IdentityRow(label: String, value: String, textColor: Color, secondaryColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = secondaryColor)
        Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = textColor)
    }
}

@Composable
fun SpecRow(label: String, value: String, textColor: Color, secondaryColor: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodySmall, color = secondaryColor, modifier = Modifier.weight(1f))
        Text(text = value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = textColor, modifier = Modifier.weight(1f))
    }
}

@Composable
fun DtcDetailItem(label: String, value: String, textColor: Color, secondaryColor: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = secondaryColor)
        Text(text = value, style = MaterialTheme.typography.bodySmall, color = textColor)
    }
}

@Composable
fun DtcDetailList(label: String, items: List<String>, textColor: Color, secondaryColor: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(text = label, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = secondaryColor)
        items.forEach { item ->
            Text(text = "• $item", style = MaterialTheme.typography.bodySmall, color = textColor)
        }
    }
}
