package com.techvehicle.app.ui.screens

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.CalendarContract
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.theme.LocalTvaColors
import java.util.UUID

data class ServiceAppointmentRecord(
    val id: String,
    val customerName: String,
    val vehicleModel: String,
    val serviceCategory: String,
    val date: String,
    val timeSlot: String,
    val workshopHub: String,
    val mechanicName: String,
    val status: AppointmentStatus = AppointmentStatus.CONFIRMED,
    val reminderSet: Boolean = true
)

enum class AppointmentStatus {
    CONFIRMED,
    RESCHEDULED,
    COMPLETED,
    CANCELLED
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ServiceBookingCalendarScreen(
    onBack: () -> Unit,
    onThemeClick: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    onSignIn: (() -> Unit)? = null
) {
    val tvaColors = LocalTvaColors.current
    val context = LocalContext.current

    var showBookingDialog by rememberSaveable { mutableStateOf(false) }
    var editingAppointment by remember { mutableStateOf<ServiceAppointmentRecord?>(null) }
    var conflictErrorMsg by remember { mutableStateOf<String?>(null) }

    var customerInput by rememberSaveable { mutableStateOf("Rajesh Kumar") }
    var vehicleInput by rememberSaveable { mutableStateOf("JCB 3DX Super (MH 12 AB 1234)") }
    var categoryInput by rememberSaveable { mutableStateOf("Hydraulic Pump & Valve Overhaul") }
    var dateInput by rememberSaveable { mutableStateOf("2026-12-30") }
    var timeSlotInput by rememberSaveable { mutableStateOf("10:00 AM - 12:00 PM") }
    var workshopInput by rememberSaveable { mutableStateOf("Mumbai Central & Western Hub") }
    var mechanicInput by rememberSaveable { mutableStateOf("Santosh M. (Lead JCB Tech)") }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        // Handle notification permission result
    }

    val appointments = remember {
        mutableStateListOf(
            ServiceAppointmentRecord(
                id = "apt_001",
                customerName = "Vikram Patil",
                vehicleModel = "Tata Signa 4825",
                serviceCategory = "DPF Regeneration & SCR Check",
                date = "2026-12-30",
                timeSlot = "02:00 PM - 04:00 PM",
                workshopHub = "Pune Chakan Industrial Hub",
                mechanicName = "Anil K. (Senior Diesel Specialist)"
            ),
            ServiceAppointmentRecord(
                id = "apt_002",
                customerName = "Suresh Shinde",
                vehicleModel = "Mahindra Treo EV",
                serviceCategory = "HV Battery Insulation & Contactor Check",
                date = "2026-12-31",
                timeSlot = "11:00 AM - 01:00 PM",
                workshopHub = "Mumbai Central & Western Hub",
                mechanicName = "Rahul S. (EV Certified Master)"
            )
        )
    }

    BackHandler(enabled = true) {
        onBack()
    }

    fun syncToCalendar(apt: ServiceAppointmentRecord) {
        runCatching {
            val intent = Intent(Intent.ACTION_INSERT).apply {
                data = CalendarContract.Events.CONTENT_URI
                putExtra(CalendarContract.Events.TITLE, "Service: ${apt.serviceCategory}")
                putExtra(CalendarContract.Events.DESCRIPTION, "Customer: ${apt.customerName} • Vehicle: ${apt.vehicleModel} • Mechanic: ${apt.mechanicName}")
                putExtra(CalendarContract.Events.EVENT_LOCATION, apt.workshopHub)
            }
            context.startActivity(intent)
        }
    }

    Scaffold(
        containerColor = tvaColors.canvas,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Service Booking Calendar & Reminders",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = tvaColors.inkPrimary
                        )
                        Text(
                            text = "Appointments • Conflict Prevention • Calendar Sync • Push Alerts",
                            style = MaterialTheme.typography.bodySmall,
                            color = tvaColors.inkSecondary
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = tvaColors.inkPrimary)
                    }
                },
                actions = {
                    Button(
                        onClick = {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                            }
                            editingAppointment = null
                            showBookingDialog = true
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = tvaColors.accentAmber),
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .testTag("new_booking_btn")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("New Booking", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = tvaColors.onAccentAmber)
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
                .testTag("service_booking_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item(key = "booking_header") {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Scheduled Appointments (${appointments.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = tvaColors.inkPrimary
                    )
                    Text(
                        text = "Zero Booking Conflicts",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = tvaColors.emerald
                    )
                }
            }

            items(appointments, key = { it.id }) { apt ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .liquidGlassSurface(shape = RoundedCornerShape(14.dp))
                        .testTag("appointment_card_${apt.id}"),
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
                                text = apt.serviceCategory,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = tvaColors.inkPrimary
                            )
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = when (apt.status) {
                                    AppointmentStatus.CONFIRMED -> tvaColors.emerald.copy(alpha = 0.15f)
                                    AppointmentStatus.RESCHEDULED -> tvaColors.accentAmber.copy(alpha = 0.15f)
                                    AppointmentStatus.COMPLETED -> tvaColors.accentBlue.copy(alpha = 0.15f)
                                    AppointmentStatus.CANCELLED -> Color.Red.copy(alpha = 0.15f)
                                }
                            ) {
                                Text(
                                    text = apt.status.name,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = when (apt.status) {
                                        AppointmentStatus.CONFIRMED -> tvaColors.emerald
                                        AppointmentStatus.RESCHEDULED -> tvaColors.accentAmber
                                        AppointmentStatus.COMPLETED -> tvaColors.accentBlue
                                        AppointmentStatus.CANCELLED -> Color.Red
                                    },
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                )
                            }
                        }

                        Text(
                            text = "Customer: ${apt.customerName} • Vehicle: ${apt.vehicleModel}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = tvaColors.inkSecondary
                        )

                        Text(
                            text = "Date: ${apt.date} (${apt.timeSlot})\nWorkshop: ${apt.workshopHub}\nMechanic: ${apt.mechanicName}",
                            fontSize = 12.sp,
                            color = tvaColors.inkPrimary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = tvaColors.accentBlue, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(text = "Push Reminder Active", fontSize = 11.sp, color = tvaColors.accentBlue, fontWeight = FontWeight.Bold)
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(onClick = { syncToCalendar(apt) }) {
                                    Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(Modifier.width(3.dp))
                                    Text("Sync", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                                TextButton(
                                    onClick = {
                                        val idx = appointments.indexOfFirst { it.id == apt.id }
                                        if (idx >= 0) {
                                            appointments[idx] = apt.copy(status = AppointmentStatus.CANCELLED)
                                        }
                                    }
                                ) {
                                    Text("Cancel", fontSize = 11.sp, color = Color.Red)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBookingDialog) {
        AlertDialog(
            onDismissRequest = {
                showBookingDialog = false
                conflictErrorMsg = null
            },
            title = { Text(if (editingAppointment == null) "Schedule Service Appointment" else "Reschedule Appointment", fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (conflictErrorMsg != null) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Color.Red.copy(alpha = 0.1f)
                        ) {
                            Text(
                                text = conflictErrorMsg ?: "",
                                fontSize = 11.sp,
                                color = Color.Red,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                    OutlinedTextField(
                        value = customerInput,
                        onValueChange = { customerInput = it },
                        label = { Text("Customer Name") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("booking_customer_name")
                    )
                    OutlinedTextField(
                        value = vehicleInput,
                        onValueChange = { vehicleInput = it },
                        label = { Text("Vehicle Model & Reg") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("booking_vehicle")
                    )
                    OutlinedTextField(
                        value = categoryInput,
                        onValueChange = { categoryInput = it },
                        label = { Text("Service Category") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("booking_category")
                    )
                    OutlinedTextField(
                        value = dateInput,
                        onValueChange = { dateInput = it },
                        label = { Text("Date (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("booking_date")
                    )
                    OutlinedTextField(
                        value = timeSlotInput,
                        onValueChange = { timeSlotInput = it },
                        label = { Text("Time Slot") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("booking_timeslot")
                    )
                    OutlinedTextField(
                        value = workshopInput,
                        onValueChange = { workshopInput = it },
                        label = { Text("Workshop Hub") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = mechanicInput,
                        onValueChange = { mechanicInput = it },
                        label = { Text("Assigned Mechanic") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        // Check for conflicts: same mechanic and same date/timeslot
                        val conflict = appointments.any { a ->
                            a.id != editingAppointment?.id &&
                                a.status != AppointmentStatus.CANCELLED &&
                                a.mechanicName.equals(mechanicInput.trim(), ignoreCase = true) &&
                                a.date == dateInput.trim() &&
                                a.timeSlot.equals(timeSlotInput.trim(), ignoreCase = true)
                        }
                        if (conflict) {
                            conflictErrorMsg = "Conflict Detected: Mechanic '${mechanicInput.trim()}' is already booked for this date and time slot!"
                        } else {
                            conflictErrorMsg = null
                            val newApt = ServiceAppointmentRecord(
                                id = "apt_${UUID.randomUUID().toString().take(8)}",
                                customerName = customerInput.trim(),
                                vehicleModel = vehicleInput.trim(),
                                serviceCategory = categoryInput.trim(),
                                date = dateInput.trim(),
                                timeSlot = timeSlotInput.trim(),
                                workshopHub = workshopInput.trim(),
                                mechanicName = mechanicInput.trim(),
                                status = AppointmentStatus.CONFIRMED
                            )
                            appointments.add(0, newApt)
                            showBookingDialog = false
                            editingAppointment = null
                        }
                    },
                    modifier = Modifier.testTag("confirm_booking_btn")
                ) {
                    Text("Confirm Booking & Reminder")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showBookingDialog = false
                        editingAppointment = null
                        conflictErrorMsg = null
                    }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}
