package com.techvehicle.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.techvehicle.app.data.catalog.SymptomWizardData
import com.techvehicle.app.data.model.RecordedBenchTest
import com.techvehicle.app.ui.components.SeverityBadge
import com.techvehicle.app.ui.theme.LocalTvaColors

@Composable
fun SymptomWizardView(
    onSaveWorkOrder: (
        vehicleModel: String,
        machineType: String,
        hoursOrKm: String,
        symptoms: String,
        dtcs: String,
        confirmedFaults: String,
        repairPlan: String,
        severity: String
    ) -> Unit,
    onRequestMechanic: (issueSummary: String) -> Unit
) {
    val tvaColors = LocalTvaColors.current
    var currentStep by rememberSaveable { mutableIntStateOf(1) }
    var machineType by rememberSaveable { mutableStateOf("JCB") }
    var selectedModelId by rememberSaveable { mutableStateOf("jcb-3dx-super") }
    var hoursOrKm by rememberSaveable { mutableStateOf("3,850 Hours / 52,000 km") }
    val selectedSymptomIds = remember { mutableStateListOf<String>("sym-jcb-slow-boom") }
    var dtcCodesInput by rememberSaveable { mutableStateOf("JCB-2001") }
    val recordedTests = remember { mutableStateListOf<RecordedBenchTest>() }
    var selectedBenchId by rememberSaveable { mutableStateOf("bench-jcb-mrv") }
    var measuredReadingInput by rememberSaveable { mutableStateOf("185") }
    var savedBannerVisible by rememberSaveable { mutableStateOf(false) }

    val availableModels = SymptomWizardData.verifiedModels.filter { it.machineType == machineType }
    val activeModel = availableModels.firstOrNull { it.id == selectedModelId } ?: availableModels.first()

    val relevantSymptoms = SymptomWizardData.symptomCatalog.filter {
        it.applicableTo == machineType || it.applicableTo == "BOTH"
    }
    val relevantBenchmarks = SymptomWizardData.testBenchmarks.filter {
        it.applicableTo == machineType || it.applicableTo == "BOTH"
    }
    val activeBenchmark = relevantBenchmarks.firstOrNull { it.id == selectedBenchId } ?: relevantBenchmarks.first()

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Progress Card
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Step $currentStep of 4 • Guided Symptom Triage",
                        style = MaterialTheme.typography.titleSmall,
                        color = tvaColors.infoBlue
                    )
                    Text(
                        text = activeModel.name,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { currentStep / 4f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp),
                    color = tvaColors.accentAmber
                )
            }
        }

        when (currentStep) {
            1 -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("1. Select Equipment & Verify OEM Specs", style = MaterialTheme.typography.titleMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = machineType == "JCB",
                                onClick = {
                                    machineType = "JCB"
                                    selectedModelId = "jcb-3dx-super"
                                    selectedBenchId = "bench-jcb-mrv"
                                },
                                label = { Text("JCB Heavy Machinery") }
                            )
                            FilterChip(
                                selected = machineType == "CAR",
                                onClick = {
                                    machineType = "CAR"
                                    selectedModelId = "car-mahindra-scorpio"
                                    selectedBenchId = "bench-crdi-rail"
                                },
                                label = { Text("Cars & Electric Vehicles") }
                            )
                        }

                        availableModels.forEach { model ->
                            val isSelected = model.id == activeModel.id
                            Surface(
                                color = if (isSelected) tvaColors.infoBlueSoft else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) tvaColors.infoBlue else MaterialTheme.colorScheme.outline
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedModelId = model.id }
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(model.name, style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "${model.powertrain} (${model.yearRange})",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = hoursOrKm,
                            onValueChange = { hoursOrKm = it },
                            label = { Text("Operating Hours / Odometer") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text("OEM Nominal Reference", style = MaterialTheme.typography.labelLarge)
                                Text("• Voltage: ${activeModel.systemVoltage}", style = MaterialTheme.typography.bodySmall)
                                Text("• Target Spec: ${activeModel.nominalPressureOrBoost}", style = MaterialTheme.typography.bodySmall)
                                Text("• CAN Bus: ${activeModel.canBusSpec}", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            2 -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("2. Select Observed Symptoms & Fault Codes", style = MaterialTheme.typography.titleMedium)
                        relevantSymptoms.forEach { sym ->
                            val checked = sym.id in selectedSymptomIds
                            Surface(
                                color = if (checked) tvaColors.accentAmberSoft else MaterialTheme.colorScheme.surfaceVariant,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        if (checked) selectedSymptomIds.remove(sym.id) else selectedSymptomIds.add(sym.id)
                                    }
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = checked,
                                        onCheckedChange = {
                                            if (it) selectedSymptomIds.add(sym.id) else selectedSymptomIds.remove(sym.id)
                                        }
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(sym.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${sym.category} • Linked: ${sym.linkedDtcCodes.joinToString()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = dtcCodesInput,
                            onValueChange = { dtcCodesInput = it },
                            label = { Text("Active DTC / SPN Codes (comma separated)") },
                            placeholder = { Text("e.g., P0400, JCB-2001, P0AA6") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                    }
                }
            }

            3 -> {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text("3. Physical Test Workbench (Gauge / DMM)", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "Compare measured workshop values against OEM nominal tolerances to confirm root cause.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        relevantBenchmarks.forEach { bench ->
                            val active = bench.id == activeBenchmark.id
                            FilterChip(
                                selected = active,
                                onClick = { selectedBenchId = bench.id },
                                label = {
                                    Text("${bench.name} (${bench.minNominal}-${bench.maxNominal} ${bench.unit})")
                                }
                            )
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = measuredReadingInput,
                                onValueChange = { measuredReadingInput = it },
                                label = { Text("Measured (${activeBenchmark.unit})") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            Button(
                                onClick = {
                                    val parsed = measuredReadingInput.toDoubleOrNull()
                                    if (parsed != null) {
                                        recordedTests.removeAll { it.benchmark.id == activeBenchmark.id }
                                        recordedTests.add(RecordedBenchTest(activeBenchmark, parsed))
                                    }
                                },
                                modifier = Modifier.testTag("wizard_record_test_button")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Log Test")
                            }
                        }

                        recordedTests.forEach { test ->
                            Surface(
                                color = if (test.isOutOfSpec) tvaColors.dangerSoft else tvaColors.successSoft,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = test.benchmark.name,
                                            style = MaterialTheme.typography.titleSmall
                                        )
                                        Text(
                                            text = test.deviationSummary,
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                    IconButton(onClick = { recordedTests.remove(test) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Remove test")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            else -> {
                val chosenSymptoms = relevantSymptoms.filter { it.id in selectedSymptomIds }
                val enteredCodes = dtcCodesInput.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                val dossier = SymptomWizardData.synthesizeDossier(
                    model = activeModel,
                    selectedSymptoms = chosenSymptoms,
                    enteredDtcs = enteredCodes,
                    benchTests = recordedTests.toList()
                )

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("4. Diagnostic Synthesis Dossier", style = MaterialTheme.typography.titleMedium)
                            SeverityBadge(dossier.overallSeverity)
                        }

                        if (dossier.confirmedFaults.isNotEmpty()) {
                            Surface(
                                color = tvaColors.dangerSoft,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        "Confirmed Faults (Test / Verified DTC)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = tvaColors.danger
                                    )
                                    dossier.confirmedFaults.forEach { fault ->
                                        Text("• $fault", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }

                        Text("Suspected Root-Cause Hypotheses", style = MaterialTheme.typography.titleSmall)
                        dossier.possibleHypotheses.forEach { hyp ->
                            Text("• $hyp", style = MaterialTheme.typography.bodySmall)
                        }

                        HorizontalDivider()
                        Text("Prioritized Corrective Sequence", style = MaterialTheme.typography.titleSmall)
                        dossier.prioritizedSteps.forEachIndexed { index, step ->
                            Text("${index + 1}. $step", style = MaterialTheme.typography.bodySmall)
                        }

                        if (dossier.recommendedParts.isNotEmpty()) {
                            Text(
                                text = "Recommended OEM Spares: ${dossier.recommendedParts.joinToString()}",
                                style = MaterialTheme.typography.labelLarge,
                                color = tvaColors.infoBlue
                            )
                        }

                        Surface(
                            color = tvaColors.warningSoft,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = tvaColors.warning)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = dossier.safetyPrecautions.first(),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }

                        if (savedBannerVisible) {
                            Surface(
                                color = tvaColors.successSoft,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = tvaColors.success)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Work Order saved to Field Records Database!",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = tvaColors.success
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = {
                                    onSaveWorkOrder(
                                        activeModel.name,
                                        activeModel.machineType,
                                        hoursOrKm,
                                        chosenSymptoms.joinToString { it.label }.ifBlank { "Routine Triage" },
                                        enteredCodes.joinToString().ifBlank { "None" },
                                        dossier.confirmedFaults.joinToString("; ").ifBlank { dossier.possibleHypotheses.first() },
                                        dossier.prioritizedSteps.joinToString(" -> "),
                                        dossier.overallSeverity
                                    )
                                    savedBannerVisible = true
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wizard_save_work_order_button"),
                                contentPadding = PaddingValues(vertical = 10.dp)
                            ) {
                                Icon(Icons.Default.Save, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Save Work Order")
                            }

                            OutlinedButton(
                                onClick = {
                                    onRequestMechanic("${activeModel.name}: ${dossier.confirmedFaults.firstOrNull() ?: dossier.possibleHypotheses.first()}")
                                },
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(vertical = 10.dp)
                            ) {
                                Icon(Icons.Default.Engineering, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Dispatch Tech")
                            }
                        }
                    }
                }
            }
        }

        // Wizard Stepper Navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            OutlinedButton(
                onClick = { if (currentStep > 1) currentStep-- },
                enabled = currentStep > 1
            ) {
                Text("Previous")
            }
            if (currentStep < 4) {
                Button(
                    onClick = { currentStep++ },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tvaColors.accentAmber,
                        contentColor = tvaColors.onAccentAmber
                    ),
                    modifier = Modifier.testTag("wizard_next_step_button")
                ) {
                    Text(if (currentStep == 3) "Synthesize Dossier" else "Next Step")
                }
            } else {
                OutlinedButton(
                    onClick = {
                        currentStep = 1
                        savedBannerVisible = false
                    }
                ) {
                    Text("Start New Triage")
                }
            }
        }
    }
}
