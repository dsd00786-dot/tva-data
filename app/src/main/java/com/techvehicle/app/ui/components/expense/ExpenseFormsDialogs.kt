package com.techvehicle.app.ui.components.expense

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.techvehicle.app.data.analytics.ExpenseAnalyticsEngine
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.FuelEntryEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.ExpenseCategory
import com.techvehicle.app.data.model.ExpenseDateFilterPreset
import com.techvehicle.app.data.model.ManagedFuelType
import com.techvehicle.app.data.model.ManagedVehicleType
import com.techvehicle.app.data.model.PaymentMethodOption
import com.techvehicle.app.data.model.PdfReportConfig
import com.techvehicle.app.data.model.StatementPeriodTab
import com.techvehicle.app.data.model.formatInr
import com.techvehicle.app.data.model.formatQuantity
import com.techvehicle.app.ui.theme.LocalTvaColors
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
private fun ExpenseFormModalShell(
    title: String,
    onDismiss: () -> Unit,
    headerIcon: (@Composable () -> Unit)? = null,
    footer: @Composable () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            val modalMaxHeight = (maxHeight * 0.94f).coerceAtMost(680.dp)
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = AlertDialogDefaults.containerColor,
                tonalElevation = AlertDialogDefaults.TonalElevation,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 560.dp)
                    .heightIn(max = modalMaxHeight)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (headerIcon != null) {
                            headerIcon()
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        content = content
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    footer()
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VehicleProfileFormDialog(
    initialVehicle: VehicleEntity?,
    isHindi: Boolean,
    onSave: (VehicleEntity) -> Unit,
    onDismiss: () -> Unit
) {
    var vehicleType by rememberSaveable { mutableStateOf(initialVehicle?.vehicleType ?: ManagedVehicleType.CAR.id) }
    var name by rememberSaveable { mutableStateOf(initialVehicle?.name ?: "") }
    var brand by rememberSaveable { mutableStateOf(initialVehicle?.brand ?: "") }
    var model by rememberSaveable { mutableStateOf(initialVehicle?.model ?: "") }
    var regNumber by rememberSaveable { mutableStateOf(initialVehicle?.registrationNumber ?: "") }
    var fuelType by rememberSaveable { mutableStateOf(initialVehicle?.fuelType ?: ManagedFuelType.PETROL.id) }
    var photoUri by rememberSaveable { mutableStateOf(initialVehicle?.photoUri ?: "") }
    var purchaseDate by rememberSaveable { mutableStateOf(initialVehicle?.purchaseDate ?: "") }
    var odometerText by rememberSaveable {
        mutableStateOf(
            initialVehicle?.currentOdometerKm?.takeIf { it > 0.0 }?.let { formatQuantity(it) } ?: ""
        )
    }
    var engineHoursText by rememberSaveable {
        mutableStateOf(
            initialVehicle?.currentEngineHours?.takeIf { it > 0.0 }?.let { formatQuantity(it) } ?: ""
        )
    }
    var notes by rememberSaveable { mutableStateOf(initialVehicle?.notes ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            photoUri = uri.toString()
        }
    }

    ExpenseFormModalShell(
        title = if (initialVehicle == null) {
            if (isHindi) "नया वाहन जोड़ें" else "Add Vehicle Profile"
        } else {
            if (isHindi) "वाहन संपादित करें" else "Edit Vehicle Profile"
        },
        onDismiss = onDismiss,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(if (isHindi) "रद्द करें" else "Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val odo = odometerText.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull() ?: 0.0
                        val hrs = engineHoursText.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull() ?: 0.0
                        val validation = ExpenseAnalyticsEngine.validateVehicleInput(name, odo, hrs)
                        if (!validation.isValid) {
                            errorMsg = validation.errorMessage
                            return@Button
                        }
                        onSave(
                            VehicleEntity(
                                id = initialVehicle?.id ?: "",
                                userId = initialVehicle?.userId ?: "",
                                vehicleType = vehicleType,
                                name = name.trim(),
                                brand = brand.trim(),
                                model = model.trim(),
                                registrationNumber = regNumber.trim().uppercase(),
                                fuelType = fuelType,
                                photoUri = photoUri,
                                purchaseDate = purchaseDate.trim(),
                                currentOdometerKm = odo,
                                currentEngineHours = hrs,
                                notes = notes.trim()
                            )
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("save_vehicle_button")
                ) {
                    Text(if (isHindi) "सहेजें" else "Save Vehicle")
                }
            }
        }
    ) {
        Text(
            text = if (isHindi) "वाहन का प्रकार" else "Vehicle Type",
            style = MaterialTheme.typography.labelLarge
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
                    ManagedVehicleType.entries.forEach { type ->
                        FilterChip(
                            selected = vehicleType == type.id,
                            onClick = {
                                vehicleType = type.id
                                if (type == ManagedVehicleType.JCB && fuelType == ManagedFuelType.PETROL.id) {
                                    fuelType = ManagedFuelType.DIESEL.id
                                }
                            },
                            label = {
                                Text(
                                    if (isHindi) type.labelHi else type.shortLabelEn,
                                    style = MaterialTheme.typography.labelSmall
                                )
                            },
                            modifier = Modifier.testTag("vehicle_type_chip_${type.id}")
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it; errorMsg = null },
                    label = { Text(if (isHindi) "वाहन का नाम *" else "Vehicle Name *") },
                    placeholder = { Text("e.g. Swift Dzire / JCB 3DX") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vehicle_name_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = brand,
                        onValueChange = { brand = it },
                        label = { Text(if (isHindi) "ब्रांड / कंपनी" else "Brand") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = model,
                        onValueChange = { model = it },
                        label = { Text(if (isHindi) "मॉडल" else "Model") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = regNumber,
                        onValueChange = { regNumber = it.uppercase() },
                        label = { Text(if (isHindi) "रजिस्ट्रेशन नंबर" else "Reg. Number") },
                        placeholder = { Text("MH-12-AB-1234") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vehicle_reg_input")
                    )
                    OutlinedTextField(
                        value = purchaseDate,
                        onValueChange = { purchaseDate = it },
                        label = { Text(if (isHindi) "खरीद तिथि (ऐच्छिक)" else "Purchase Date") },
                        placeholder = { Text("YYYY-MM-DD") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Text(
                    text = if (isHindi) "ईंधन का प्रकार" else "Fuel Type",
                    style = MaterialTheme.typography.labelLarge
                )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
                    ManagedFuelType.entries.forEach { fType ->
                        FilterChip(
                            selected = fuelType == fType.id,
                            onClick = { fuelType = fType.id },
                            label = { Text(if (isHindi) fType.labelHi else fType.labelEn, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("vehicle_fuel_chip_${fType.id}")
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = odometerText,
                        onValueChange = { odometerText = it; errorMsg = null },
                        label = { Text(if (isHindi) "वर्तमान ओडोमीटर (KM)" else "Odometer (KM)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vehicle_odometer_input")
                    )
                    OutlinedTextField(
                        value = engineHoursText,
                        onValueChange = { engineHoursText = it; errorMsg = null },
                        label = { Text(if (isHindi) "इंजन घंटे (JCB)" else "Engine Hours") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("vehicle_hours_input")
                    )
                }

                // Vehicle Photo Picker (zero storage permission)
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        if (photoUri.isBlank()) {
                            if (isHindi) "वाहन की फ़ोटो चुनें (ऐच्छिक)" else "Attach Vehicle Photo (Optional)"
                        } else {
                            if (isHindi) "फ़ोटो संलग्न • बदलें" else "Photo Attached • Tap to Change"
                        }
                    )
                }
                if (photoUri.isNotBlank()) {
                    AsyncImage(
                        model = photoUri,
                        contentDescription = "Selected vehicle photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(if (isHindi) "नोट्स" else "Notes") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

        if (errorMsg != null) {
            Text(
                text = errorMsg ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FuelEntryFormDialog(
    initialEntry: FuelEntryEntity?,
    vehicles: List<VehicleEntity>,
    preselectedVehicleId: String?,
    existingFuelEntries: List<FuelEntryEntity>,
    isHindi: Boolean,
    onSave: (FuelEntryEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    val initialVehicle = remember(initialEntry, preselectedVehicleId, vehicles) {
        vehicles.firstOrNull { it.id == (initialEntry?.vehicleId ?: preselectedVehicleId) }
            ?: vehicles.firstOrNull()
    }
    var selectedVehicleId by rememberSaveable { mutableStateOf(initialVehicle?.id ?: "") }
    val selectedVehicle = vehicles.firstOrNull { it.id == selectedVehicleId }

    val nowDate = remember { LocalDate.now().toString() }
    val nowTime = remember { LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm")) }

    var date by rememberSaveable { mutableStateOf(initialEntry?.date ?: nowDate) }
    var time by rememberSaveable {
        mutableStateOf(
            initialEntry?.dateTimeIso?.substringAfter(" ", nowTime)?.take(5) ?: nowTime
        )
    }
    var fuelType by rememberSaveable {
        mutableStateOf(initialEntry?.fuelType ?: initialVehicle?.fuelType ?: ManagedFuelType.PETROL.id)
    }
    var quantityText by rememberSaveable {
        mutableStateOf(initialEntry?.quantity?.takeIf { it > 0.0 }?.let { formatQuantity(it) } ?: "")
    }
    var totalCostText by rememberSaveable {
        mutableStateOf(initialEntry?.totalCostInr?.takeIf { it > 0.0 }?.let { formatQuantity(it) } ?: "")
    }
    var odometerText by rememberSaveable {
        mutableStateOf(initialEntry?.odometerKm?.let { formatQuantity(it) } ?: "")
    }
    var engineHoursText by rememberSaveable {
        mutableStateOf(initialEntry?.engineHours?.let { formatQuantity(it) } ?: "")
    }
    var stationName by rememberSaveable { mutableStateOf(initialEntry?.stationName ?: "") }
    var paymentMethod by rememberSaveable { mutableStateOf(initialEntry?.paymentMethod ?: PaymentMethodOption.UPI.label) }
    var isFullTank by rememberSaveable { mutableStateOf(initialEntry?.isFullTank ?: true) }
    var receiptUri by rememberSaveable { mutableStateOf(initialEntry?.receiptUri ?: "") }
    var notes by rememberSaveable { mutableStateOf(initialEntry?.notes ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val receiptPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) receiptUri = uri.toString()
    }

    val parsedQty = quantityText.trim().toDoubleOrNull()
    val parsedCost = totalCostText.trim().toDoubleOrNull()
    val unit = ManagedFuelType.fromId(fuelType).defaultUnit
    val autoPricePerUnit = if (parsedQty != null && parsedQty > 0.0 && parsedCost != null && parsedCost >= 0.0) {
        parsedCost / parsedQty
    } else null

    ExpenseFormModalShell(
        title = if (initialEntry == null) {
            if (isHindi) "ईंधन प्रविष्टि जोड़ें" else "Add Fuel / Charging Entry"
        } else {
            if (isHindi) "ईंधन लॉग संपादित करें" else "Edit Fuel Entry"
        },
        onDismiss = onDismiss,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(if (isHindi) "रद्द करें" else "Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    enabled = vehicles.isNotEmpty(),
                    onClick = {
                        val odoVal = odometerText.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                        if (odometerText.trim().isNotEmpty() && odoVal == null) {
                            errorMsg = "Enter a valid numeric odometer reading."
                            return@Button
                        }
                        val hrsVal = engineHoursText.trim().takeIf { it.isNotEmpty() }?.toDoubleOrNull()
                        if (engineHoursText.trim().isNotEmpty() && hrsVal == null) {
                            errorMsg = "Enter a valid numeric engine hour reading."
                            return@Button
                        }
                        val dateTimeIso = "${date.trim()} ${time.trim().ifBlank { "12:00" }}"
                        val validation = ExpenseAnalyticsEngine.validateFuelEntryInput(
                            vehicle = selectedVehicle,
                            date = date.trim(),
                            dateTimeIso = dateTimeIso,
                            quantity = parsedQty,
                            totalCostInr = parsedCost,
                            odometerKm = odoVal,
                            engineHours = hrsVal,
                            existingEntriesForVehicle = existingFuelEntries,
                            editingEntryId = initialEntry?.id
                        )
                        if (!validation.isValid) {
                            errorMsg = validation.errorMessage
                            return@Button
                        }
                        val vehicle = selectedVehicle!!
                        val safeQty = parsedQty!!
                        val safeCost = parsedCost!!
                        onSave(
                            FuelEntryEntity(
                                id = initialEntry?.id ?: "",
                                userId = initialEntry?.userId ?: "",
                                vehicleId = vehicle.id,
                                vehicleName = vehicle.name,
                                vehicleType = vehicle.vehicleType,
                                fuelType = fuelType,
                                dateTimeIso = dateTimeIso,
                                date = date.trim(),
                                quantity = safeQty,
                                unit = unit,
                                totalCostInr = safeCost,
                                pricePerUnit = safeCost / safeQty,
                                odometerKm = odoVal,
                                engineHours = hrsVal,
                                stationName = stationName.trim(),
                                paymentMethod = paymentMethod,
                                isFullTank = isFullTank,
                                receiptUri = receiptUri,
                                notes = notes.trim()
                            )
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("save_fuel_entry_button")
                ) {
                    Text(if (isHindi) "ईंधन लॉग सहेजें" else "Save Fuel Log")
                }
            }
        }
    ) {
        if (vehicles.isEmpty()) {
            Text(
                text = if (isHindi) "कृपया पहले वाहन जोड़ें।" else "Please add a vehicle first before logging fuel.",
                color = MaterialTheme.colorScheme.error
            )
        } else {
            Text(
                text = if (isHindi) "वाहन चुनें" else "Select Vehicle",
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                vehicles.forEach { v ->
                    FilterChip(
                        selected = selectedVehicleId == v.id,
                        onClick = {
                            selectedVehicleId = v.id
                            fuelType = v.fuelType
                            errorMsg = null
                        },
                        label = { Text(v.name, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = date,
                    onValueChange = { date = it; errorMsg = null },
                    label = { Text(if (isHindi) "तिथि (YYYY-MM-DD)" else "Date (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f)
                )
                OutlinedTextField(
                    value = time,
                    onValueChange = { time = it },
                    label = { Text(if (isHindi) "समय" else "Time") },
                    singleLine = true,
                    modifier = Modifier.weight(0.7f)
                )
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                        ManagedFuelType.entries.forEach { ft ->
                            FilterChip(
                                selected = fuelType == ft.id,
                                onClick = { fuelType = ft.id },
                                label = { Text("${ft.labelEn} (${ft.defaultUnit})", style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = quantityText,
                            onValueChange = { quantityText = it; errorMsg = null },
                            label = { Text("Qty ($unit) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fuel_quantity_input")
                        )
                        OutlinedTextField(
                            value = totalCostText,
                            onValueChange = { totalCostText = it; errorMsg = null },
                            label = { Text("Total Cost (₹) *") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fuel_cost_input")
                        )
                    }

                    if (autoPricePerUnit != null) {
                        Surface(
                            color = tvaColors.infoBlueSoft,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Auto Price / $unit: ${formatInr(autoPricePerUnit)}",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = tvaColors.infoBlue,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = odometerText,
                            onValueChange = { odometerText = it; errorMsg = null },
                            label = { Text("Odometer (KM)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fuel_odometer_input")
                        )
                        OutlinedTextField(
                            value = engineHoursText,
                            onValueChange = { engineHoursText = it; errorMsg = null },
                            label = { Text("Engine Hours") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("fuel_hours_input")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isHindi) "फुल टैंक / 100% चार्ज" else "Full Tank / 100% Charge",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Text(
                                text = if (isFullTank) "Used for full-tank-to-full-tank mileage" else "Partial refill (combined into next full tank)",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isFullTank,
                            onCheckedChange = { isFullTank = it },
                            modifier = Modifier.testTag("fuel_full_tank_switch")
                        )
                    }

                    OutlinedTextField(
                        value = stationName,
                        onValueChange = { stationName = it },
                        label = { Text(if (isHindi) "पंप / चार्जिंग स्टेशन" else "Fuel Station / Charger") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PaymentMethodOption.entries.forEach { method ->
                            FilterChip(
                                selected = paymentMethod == method.label,
                                onClick = { paymentMethod = method.label },
                                label = { Text(method.label, style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            receiptPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (receiptUri.isBlank()) "Attach Fuel Receipt Photo" else "Receipt Attached • Change")
                    }

                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text(if (isHindi) "टिप्पणी / नोट्स" else "Notes") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

        if (errorMsg != null) {
            Text(
                text = errorMsg ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExpenseFormDialog(
    initialExpense: ExpenseEntity?,
    vehicles: List<VehicleEntity>,
    preselectedVehicleId: String?,
    isHindi: Boolean,
    onSave: (ExpenseEntity) -> Unit,
    onDismiss: () -> Unit
) {
    val initialVehicle = remember(initialExpense, preselectedVehicleId, vehicles) {
        vehicles.firstOrNull {
            it.id == (initialExpense?.vehicleId?.takeIf { id -> id.isNotBlank() } ?: preselectedVehicleId)
        } ?: vehicles.firstOrNull()
    }
    var selectedVehicleId by rememberSaveable { mutableStateOf(initialVehicle?.id ?: "") }
    var customVehicleName by rememberSaveable { mutableStateOf(initialExpense?.vehicleName ?: "") }
    var date by rememberSaveable { mutableStateOf(initialExpense?.date ?: LocalDate.now().toString()) }
    var category by rememberSaveable {
        mutableStateOf(
            initialExpense?.category?.takeIf { it.isNotBlank() }
                ?: ExpenseCategory.SERVICE_MAINTENANCE.labelEn
        )
    }
    var title by rememberSaveable { mutableStateOf(initialExpense?.title ?: "") }
    var amountText by rememberSaveable {
        mutableStateOf(
            initialExpense?.effectiveAmountInr?.takeIf { it > 0.0 }?.let { formatQuantity(it) } ?: ""
        )
    }
    var vendor by rememberSaveable { mutableStateOf(initialExpense?.vendor ?: "") }
    var invoiceNumber by rememberSaveable { mutableStateOf(initialExpense?.invoiceNumber ?: "") }
    var paymentMethod by rememberSaveable { mutableStateOf(initialExpense?.paymentMethod?.ifBlank { "UPI" } ?: "UPI") }
    var receiptUri by rememberSaveable { mutableStateOf(initialExpense?.receiptUri ?: "") }
    var notes by rememberSaveable { mutableStateOf(initialExpense?.notes ?: "") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val receiptPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) receiptUri = uri.toString()
    }

    ExpenseFormModalShell(
        title = if (initialExpense == null) {
            if (isHindi) "नया खर्च जोड़ें" else "Add Vehicle Expense"
        } else {
            if (isHindi) "खर्च संपादित करें" else "Edit Expense"
        },
        onDismiss = onDismiss,
        footer = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text(if (isHindi) "रद्द करें" else "Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        val matchedV = vehicles.firstOrNull { it.id == selectedVehicleId }
                        val vName = matchedV?.name ?: customVehicleName.trim()
                        val amt = amountText.trim().toDoubleOrNull()
                        val validation = ExpenseAnalyticsEngine.validateExpenseInput(title, date.trim(), amt, vName)
                        if (!validation.isValid) {
                            errorMsg = validation.errorMessage
                            return@Button
                        }
                        val safeExact = amt!!
                        onSave(
                            ExpenseEntity(
                                id = initialExpense?.id ?: "",
                                userId = initialExpense?.userId ?: "",
                                vehicleId = matchedV?.id ?: initialExpense?.vehicleId ?: "",
                                title = title.trim(),
                                category = category,
                                amountInr = kotlin.math.round(safeExact).toLong(),
                                exactAmountInr = safeExact,
                                date = date.trim(),
                                vehicleName = vName,
                                vendor = vendor.trim().ifBlank { "Workshop Vendor" },
                                invoiceNumber = invoiceNumber.trim(),
                                receiptUri = receiptUri,
                                paymentMethod = paymentMethod,
                                notes = notes.trim()
                            )
                        )
                    },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("save_expense_button")
                ) {
                    Text(if (isHindi) "खर्च सहेजें" else "Save Expense")
                }
            }
        }
    ) {
        if (vehicles.isNotEmpty()) {
            Text(
                text = if (isHindi) "वाहन चुनें" else "Vehicle",
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                vehicles.forEach { v ->
                    FilterChip(
                        selected = selectedVehicleId == v.id,
                        onClick = { selectedVehicleId = v.id },
                        label = { Text(v.name, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
        } else {
            OutlinedTextField(
                value = customVehicleName,
                onValueChange = { customVehicleName = it; errorMsg = null },
                label = { Text(if (isHindi) "वाहन का नाम *" else "Vehicle Name *") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Text(
            text = if (isHindi) "खर्च श्रेणी (14 श्रेणियाँ)" else "Expense Category",
            style = MaterialTheme.typography.labelLarge
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
                    ExpenseCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = ExpenseCategory.fromLabel(category) == cat,
                            onClick = { category = cat.labelEn },
                            label = { Text(if (isHindi) cat.labelHi else cat.labelEn, style = MaterialTheme.typography.labelSmall) },
                            modifier = Modifier.testTag("expense_cat_${cat.name}")
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it; errorMsg = null },
                    label = { Text(if (isHindi) "खर्च विवरण *" else "Description *") },
                    placeholder = { Text("e.g. 10,000 KM periodic oil & filter service") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("expense_title_input")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it; errorMsg = null },
                        label = { Text("Amount (₹) *") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("expense_amount_input")
                    )
                    OutlinedTextField(
                        value = date,
                        onValueChange = { date = it; errorMsg = null },
                        label = { Text("Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = vendor,
                        onValueChange = { vendor = it },
                        label = { Text(if (isHindi) "दुकान / वर्कशॉप" else "Vendor / Workshop") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = invoiceNumber,
                        onValueChange = { invoiceNumber = it },
                        label = { Text(if (isHindi) "बिल नंबर (ऐच्छिक)" else "Invoice No.") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PaymentMethodOption.entries.forEach { method ->
                        FilterChip(
                            selected = paymentMethod == method.label,
                            onClick = { paymentMethod = method.label },
                            label = { Text(method.label, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                OutlinedButton(
                    onClick = {
                        receiptPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Rounded.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (receiptUri.isBlank()) "Attach Bill / Receipt Image" else "Receipt Attached • Change")
                }

                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(if (isHindi) "टिप्पणी / रिमार्क्स" else "Remarks / Notes") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )

        if (errorMsg != null) {
            Text(
                text = errorMsg ?: "",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PdfExportConfigDialog(
    vehicles: List<VehicleEntity>,
    initialVehicleId: String?,
    initialStartDate: String,
    initialEndDate: String,
    isHindi: Boolean,
    isGenerating: Boolean,
    onGenerateAndDownload: (PdfReportConfig) -> Unit,
    onGenerateAndShare: (PdfReportConfig) -> Unit,
    onDismiss: () -> Unit
) {
    var selectedVehicleId by rememberSaveable { mutableStateOf(initialVehicleId) }
    var periodType by rememberSaveable { mutableStateOf(StatementPeriodTab.MONTHLY) }
    var startDate by rememberSaveable {
        mutableStateOf(
            initialStartDate.ifBlank {
                ExpenseAnalyticsEngine.resolveDateWindow(ExpenseDateFilterPreset.THIS_MONTH).startDate ?: LocalDate.now().toString()
            }
        )
    }
    var endDate by rememberSaveable {
        mutableStateOf(initialEndDate.ifBlank { LocalDate.now().toString() })
    }
    var includeFuel by rememberSaveable { mutableStateOf(true) }
    var includeOther by rememberSaveable { mutableStateOf(true) }
    var includeMileage by rememberSaveable { mutableStateOf(true) }
    var includeGraphs by rememberSaveable { mutableStateOf(true) }
    var includeCategories by rememberSaveable { mutableStateOf(true) }
    var includeReceipts by rememberSaveable { mutableStateOf(true) }

    fun buildConfig() = PdfReportConfig(
        vehicleId = selectedVehicleId,
        periodType = periodType,
        startDate = startDate.trim(),
        endDate = endDate.trim(),
        includeFuelDetails = includeFuel,
        includeOtherExpenses = includeOther,
        includeMileageAnalysis = includeMileage,
        includeExpenseGraphs = includeGraphs,
        includeCategorySummary = includeCategories,
        includeReceiptInfo = includeReceipts
    )

    ExpenseFormModalShell(
        title = if (isHindi) "PDF रिपोर्ट निर्यात विकल्प" else "Export 4-Page PDF Expense Report",
        onDismiss = onDismiss,
        headerIcon = {
            Icon(
                imageVector = Icons.Rounded.PictureAsPdf,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        footer = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        enabled = !isGenerating,
                        onClick = { onGenerateAndDownload(buildConfig()) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("pdf_download_button")
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHindi) "डाउनलोड PDF" else "Download PDF")
                    }
                    Button(
                        enabled = !isGenerating,
                        onClick = { onGenerateAndShare(buildConfig()) },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("pdf_share_button")
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isHindi) "शेयर रिपोर्ट" else "Share Report")
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(if (isHindi) "बंद करें" else "Close")
                    }
                }
            }
        }
    ) {
        Text(
            text = if (isHindi) "वाहन चुनें" else "Vehicle Scope",
            style = MaterialTheme.typography.labelLarge
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedVehicleId == null,
                onClick = { selectedVehicleId = null },
                label = { Text(if (isHindi) "सभी वाहन" else "All Vehicles", style = MaterialTheme.typography.labelSmall) }
            )
            vehicles.forEach { v ->
                FilterChip(
                    selected = selectedVehicleId == v.id,
                    onClick = { selectedVehicleId = v.id },
                    label = { Text(v.name, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        Text(
            text = if (isHindi) "रिपोर्ट अवधि" else "Report Period",
            style = MaterialTheme.typography.labelLarge
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
                    StatementPeriodTab.entries.forEach { tab ->
                        FilterChip(
                            selected = periodType == tab,
                            onClick = {
                                periodType = tab
                                val today = LocalDate.now()
                                when (tab) {
                                    StatementPeriodTab.DAILY -> {
                                        startDate = today.toString(); endDate = today.toString()
                                    }
                                    StatementPeriodTab.WEEKLY -> {
                                        startDate = today.minusDays(6).toString(); endDate = today.toString()
                                    }
                                    StatementPeriodTab.MONTHLY -> {
                                        startDate = today.withDayOfMonth(1).toString(); endDate = today.toString()
                                    }
                                    StatementPeriodTab.YEARLY -> {
                                        startDate = today.withDayOfYear(1).toString(); endDate = today.toString()
                                    }
                                    StatementPeriodTab.CUSTOM -> Unit
                                }
                            },
                            label = { Text(if (isHindi) tab.labelHi else tab.labelEn, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = startDate,
                        onValueChange = { startDate = it },
                        label = { Text("From Date") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = endDate,
                        onValueChange = { endDate = it },
                        label = { Text("To Date") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                HorizontalDivider()
                Text(
                    text = if (isHindi) "रिपोर्ट में शामिल करें:" else "Include Sections:",
                    style = MaterialTheme.typography.labelLarge
                )

                PdfOptionCheckboxRow("Fuel Details", includeFuel) { includeFuel = it }
                PdfOptionCheckboxRow("Other Expenses", includeOther) { includeOther = it }
                PdfOptionCheckboxRow("Mileage Analysis", includeMileage) { includeMileage = it }
                PdfOptionCheckboxRow("Expense Graphs", includeGraphs) { includeGraphs = it }
                PdfOptionCheckboxRow("Category-wise Summary", includeCategories) { includeCategories = it }
        PdfOptionCheckboxRow("Receipt Info", includeReceipts) { includeReceipts = it }
    }
}

@Composable
private fun PdfOptionCheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
        Checkbox(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
fun ConfirmDeleteDialog(
    title: String,
    message: String,
    isHindi: Boolean,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ),
                modifier = Modifier.testTag("confirm_delete_button")
            ) {
                Text(if (isHindi) "हटाएँ" else "Delete")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isHindi) "रद्द करें" else "Cancel")
            }
        }
    )
}
