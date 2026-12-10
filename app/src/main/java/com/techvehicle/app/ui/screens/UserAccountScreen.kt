package com.techvehicle.app.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsBike
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ElectricCar
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.FolderShared
import androidx.compose.material.icons.filled.Handyman
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PrivacyTip
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.techvehicle.app.R
import com.techvehicle.app.data.local.BookmarkEntity
import com.techvehicle.app.data.local.DocumentEntity
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.MaintenanceEntity
import com.techvehicle.app.data.local.RepairOrderEntity
import com.techvehicle.app.data.local.ServiceBookingEntity
import com.techvehicle.app.data.local.UserProfileEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.local.VisionScanHistoryEntity
import com.techvehicle.app.data.network.ProfessionalPublicProfile
import com.techvehicle.app.ui.components.AccountSecurityAndLinkingDialog
import com.techvehicle.app.ui.components.LanguageSelectorDialog
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.theme.LocalIsDarkTheme
import com.techvehicle.app.ui.theme.LocalLanguageController
import com.techvehicle.app.ui.theme.LocalThemeController
import com.techvehicle.app.ui.theme.LocalTvaColors
import com.techvehicle.app.ui.theme.TvaAmber400
import com.techvehicle.app.ui.theme.TvaBlue100
import com.techvehicle.app.ui.theme.TvaBlue600
import com.techvehicle.app.ui.theme.TvaDarkSurface
import com.techvehicle.app.ui.theme.TvaEmerald500
import com.techvehicle.app.ui.theme.TvaGrayBorder
import com.techvehicle.app.ui.theme.TvaSlate100
import com.techvehicle.app.ui.theme.TvaSlate600
import com.techvehicle.app.ui.theme.TvaSlate800
import com.techvehicle.app.ui.theme.TvaSlate900
import com.techvehicle.app.ui.viewmodel.TvaViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val TVA_ACCOUNT_ROLES = listOf(
    "Vehicle / Machine Owner",
    "JCB & Fleet Operator",
    "Field Service Engineer",
    "Car & EV Technician",
    "Bike Mechanic",
    "Workshop Owner"
)

private val TVA_SERVICE_HUBS = listOf(
    "Mumbai Central & Western Hub",
    "Navi Mumbai & Panvel MIDC Industrial",
    "Pune Chakan Auto & Earthmover Belt",
    "Delhi NCR & Faridabad Heavy Spares Zone",
    "Bengaluru Peenya EV & CNC Corridor"
)

fun computeAccountInitials(displayName: String?): String {
    val parts = displayName.orEmpty().trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        parts.isEmpty() -> ""
        parts.size == 1 -> parts[0].take(2).uppercase(Locale.getDefault())
        else -> "${parts.first().first()}${parts.last().first()}".uppercase(Locale.getDefault())
    }
}

@Composable
fun UserAccountScreen(
    userProfile: UserProfileEntity?,
    isSignedIn: Boolean,
    activeLocationLabel: String,
    vehicles: List<VehicleEntity>,
    repairOrders: List<RepairOrderEntity>,
    documents: List<DocumentEntity>,
    expenses: List<ExpenseEntity>,
    maintenanceLogs: List<MaintenanceEntity>,
    serviceBookings: List<ServiceBookingEntity>,
    bookmarks: List<BookmarkEntity>,
    visionScanHistory: List<VisionScanHistoryEntity>,
    myProfessionalProfile: ProfessionalPublicProfile? = null,
    onUpdateProfile: (
        displayName: String,
        email: String,
        phoneNumber: String,
        accountType: String,
        selectedHub: String,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) -> Unit,
    onOpenLocationPicker: () -> Unit,
    onOpenThemePicker: () -> Unit,
    onOpenVehicles: () -> Unit,
    onOpenDiagnosticsRecords: () -> Unit,
    onOpenDocLocker: () -> Unit,
    onOpenExpenses: () -> Unit,
    onOpenBookings: () -> Unit,
    onOpenAiScanner: () -> Unit,
    onOpenMaintenance: () -> Unit,
    onOpenEngineerOnboarding: () -> Unit,
    onSignIn: (() -> Unit)? = null,
    onSignOut: (() -> Unit)? = null,
    onBack: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    val isDark = LocalIsDarkTheme.current
    val themeController = LocalThemeController.current
    val languageController = LocalLanguageController.current

    val currentUser = remember { runCatching { Firebase.auth.currentUser }.getOrNull() }
    val isGuestOrLocal = !isSignedIn ||
        userProfile?.userId == TvaViewModel.GUEST_USER_ID ||
        (currentUser == null && userProfile?.userId.isNullOrBlank())

    val resolvedName = userProfile?.displayName?.ifBlank { currentUser?.displayName }
        ?: currentUser?.displayName
        ?: "TVA Field Member"
    val resolvedInitials = remember(resolvedName) { computeAccountInitials(resolvedName) }
    val resolvedPublicId = if (isGuestOrLocal) {
        "LOCAL"
    } else {
        userProfile?.publicUserId?.ifBlank { "VD-SYNC" } ?: "VD-SYNC"
    }
    val resolvedEmail = userProfile?.email?.ifBlank { currentUser?.email }
        ?: currentUser?.email
        ?: ""
    val resolvedPhone = userProfile?.phoneNumber?.ifBlank { currentUser?.phoneNumber }
        ?: currentUser?.phoneNumber
        ?: ""
    val isEmailVerified = userProfile?.emailVerified == true || (currentUser?.isEmailVerified == true)
    val isPhoneVerified = userProfile?.mobileVerified == true || (!currentUser?.phoneNumber.isNullOrBlank())
    val resolvedRole = userProfile?.accountType?.ifBlank { TVA_ACCOUNT_ROLES.first() }
        ?: TVA_ACCOUNT_ROLES.first()
    val resolvedHub = userProfile?.selectedHub?.ifBlank { activeLocationLabel }
        ?: activeLocationLabel
    val completionPct = (userProfile?.profileCompletedPercentage ?: if (isGuestOrLocal) 60 else 85)
        .coerceIn(20, 100)

    val memberSinceText = remember(userProfile?.createdAt, currentUser?.metadata?.creationTimestamp, isGuestOrLocal) {
        val createdDate: Date? = userProfile?.createdAt?.toDate()
            ?: currentUser?.metadata?.creationTimestamp?.let { Date(it) }
        when {
            createdDate != null -> SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(createdDate)
            isGuestOrLocal -> "Local Workspace"
            else -> "Verified Member"
        }
    }

    val activeDocumentsCount = remember(documents) { documents.count { !it.isTrashed } }
    val openRepairsCount = remember(repairOrders) {
        repairOrders.count { !it.status.equals("RESOLVED", ignoreCase = true) }
    }
    val totalSpendInr = remember(expenses) {
        expenses.filter { it.isExpenseTransaction }.sumOf { it.effectiveAmountInr }
    }
    val formattedSpend = remember(totalSpendInr) {
        val indiaLocale = Locale.Builder().setLanguage("en").setRegion("IN").build()
        val nf = NumberFormat.getNumberInstance(indiaLocale)
        nf.maximumFractionDigits = 0
        "₹${nf.format(totalSpendInr)}"
    }

    var showEditProfileDialog by rememberSaveable { mutableStateOf(false) }
    var showSecurityDialog by rememberSaveable { mutableStateOf(false) }
    var showLanguageDialog by rememberSaveable { mutableStateOf(false) }
    var showPrivacyDialog by rememberSaveable { mutableStateOf(false) }
    var statusBannerMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var statusBannerIsError by rememberSaveable { mutableStateOf(false) }

    val cardBg = if (isDark) TvaDarkSurface else Color.White
    val cardBorder = if (isDark) TvaSlate800 else TvaGrayBorder
    val primaryBlue = if (isDark) Color(0xFF60A5FA) else TvaBlue600

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TvaTopHeader(
                title = stringResource(R.string.user_account_title),
                subtitle = stringResource(R.string.user_account_subtitle),
                onBack = onBack,
                onThemeClick = onOpenThemePicker,
                onSignOutClick = if (!isGuestOrLocal) onSignOut else null,
                onSignInClick = if (isGuestOrLocal) onSignIn else null
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .testTag("user_account_lazy_column"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Status feedback banner
                item(key = "status_banner") {
                    AnimatedVisibility(visible = statusBannerMessage != null) {
                        statusBannerMessage?.let { msg ->
                            val tint = if (statusBannerIsError) tvaColors.danger else tvaColors.success
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = tint.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, tint.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("account_status_banner")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = msg,
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = tint,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { statusBannerMessage = null }) {
                                        Text("OK", color = tint, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                // 1. TVA Digital Member Pass (Hero Identity Card)
                item(key = "hero_member_pass") {
                    Card(
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = if (isDark) 0.dp else 4.dp,
                                shape = RoundedCornerShape(20.dp),
                                ambientColor = Color(0x140F172A),
                                spotColor = Color(0x1A0F172A)
                            )
                            .testTag("account_hero_card")
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            // Branded top header band
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = if (isDark) {
                                                listOf(Color(0xFF0F2557), Color(0xFF1D4ED8))
                                            } else {
                                                listOf(Color(0xFF1D4ED8), TvaBlue600)
                                            }
                                        )
                                    )
                                    .padding(horizontal = 16.dp, vertical = 12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.account_member_pass_label),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp,
                                        color = Color.White.copy(alpha = 0.9f)
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (isGuestOrLocal) {
                                            TvaAmber400.copy(alpha = 0.22f)
                                        } else {
                                            TvaEmerald500.copy(alpha = 0.25f)
                                        },
                                        border = BorderStroke(
                                            1.dp,
                                            if (isGuestOrLocal) TvaAmber400 else Color(0xFF6EE7B7)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (isGuestOrLocal) Icons.Default.CloudOff else Icons.Default.CloudDone,
                                                contentDescription = null,
                                                tint = if (isGuestOrLocal) Color(0xFFFDE68A) else Color(0xFFA7F3D0),
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = stringResource(
                                                    if (isGuestOrLocal) R.string.account_local_mode else R.string.account_cloud_verified
                                                ),
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                modifier = Modifier.testTag("account_sync_badge")
                                            )
                                        }
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                // Avatar + Name + Member ID + Role
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier.size(64.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.linearGradient(
                                                        listOf(
                                                            primaryBlue.copy(alpha = 0.16f),
                                                            primaryBlue.copy(alpha = 0.06f)
                                                        )
                                                    )
                                                )
                                                .border(
                                                    width = 2.dp,
                                                    color = if (isGuestOrLocal) TvaAmber400 else primaryBlue,
                                                    shape = CircleShape
                                                ),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (resolvedInitials.isNotBlank()) {
                                                Text(
                                                    text = resolvedInitials,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = primaryBlue
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.Person,
                                                    contentDescription = resolvedName,
                                                    tint = primaryBlue,
                                                    modifier = Modifier.size(30.dp)
                                                )
                                            }
                                        }
                                        // Live status badge dot
                                        Box(
                                            modifier = Modifier
                                                .align(Alignment.BottomEnd)
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .background(cardBg)
                                                .padding(2.dp)
                                                .clip(CircleShape)
                                                .background(if (isGuestOrLocal) TvaAmber400 else TvaEmerald500)
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = resolvedName,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontSize = 18.5.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.testTag("account_display_name")
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isDark) TvaSlate800 else TvaBlue100
                                            ) {
                                                Text(
                                                    text = resolvedPublicId,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = primaryBlue,
                                                    modifier = Modifier
                                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                                        .testTag("account_public_id_badge")
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isDark) TvaSlate800 else TvaSlate100
                                            ) {
                                                Text(
                                                    text = resolvedRole,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier
                                                        .padding(horizontal = 8.dp, vertical = 3.dp)
                                                        .testTag("account_role_badge")
                                                )
                                            }
                                        }
                                    }
                                }

                                // Contact & Service Hub details
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isDark) TvaSlate800.copy(alpha = 0.6f) else Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, cardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AccountIdentityRow(
                                            icon = Icons.Default.Email,
                                            label = resolvedEmail.ifBlank { "Email not linked" },
                                            badgeText = when {
                                                resolvedEmail.isBlank() -> null
                                                isEmailVerified -> "Verified"
                                                else -> "Unverified"
                                            },
                                            badgePositive = isEmailVerified
                                        )
                                        AccountIdentityRow(
                                            icon = Icons.Default.Phone,
                                            label = resolvedPhone.ifBlank { "Mobile number not linked" },
                                            badgeText = when {
                                                resolvedPhone.isBlank() -> null
                                                isPhoneVerified -> "OTP Verified"
                                                else -> "Pending"
                                            },
                                            badgePositive = isPhoneVerified
                                        )
                                        AccountIdentityRow(
                                            icon = Icons.Default.LocationOn,
                                            label = resolvedHub,
                                            badgeText = memberSinceText,
                                            badgePositive = !isGuestOrLocal
                                        )
                                    }
                                }

                                // Profile Completion Bar
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = stringResource(R.string.account_profile_completion),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = "$completionPct%",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (completionPct >= 80) tvaColors.success else primaryBlue
                                        )
                                    }
                                    LinearProgressIndicator(
                                        progress = { completionPct / 100f },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(7.dp)
                                            .clip(RoundedCornerShape(999.dp)),
                                        color = if (completionPct >= 80) tvaColors.success else primaryBlue,
                                        trackColor = if (isDark) TvaSlate800 else TvaSlate100
                                    )
                                }

                                // Primary Member Actions
                                if (isGuestOrLocal && onSignIn != null) {
                                    Button(
                                        onClick = onSignIn,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = TvaBlue600,
                                            contentColor = Color.White
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("account_sign_in_cta")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Login,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = stringResource(R.string.account_sign_in_cloud),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { showEditProfileDialog = true },
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, primaryBlue.copy(alpha = 0.5f)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 48.dp)
                                            .testTag("account_edit_profile_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = null,
                                            tint = primaryBlue,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.account_edit_profile),
                                            fontWeight = FontWeight.SemiBold,
                                            color = primaryBlue,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }

                                    if (!isGuestOrLocal) {
                                        OutlinedButton(
                                            onClick = { showSecurityDialog = true },
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(1.dp, cardBorder),
                                            modifier = Modifier
                                                .weight(1f)
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("account_security_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Security,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(R.string.account_security_linking),
                                                fontWeight = FontWeight.SemiBold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 2. My TVA Activity & Fleet Snapshot (Live 2-column grid of real counts)
                item(key = "activity_snapshot") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("account_stats_section"),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.account_snapshot_title),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 18.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AccountMetricCard(
                                title = stringResource(R.string.account_stat_vehicles),
                                value = vehicles.size.toString(),
                                subtitle = if (vehicles.isEmpty()) "Add Car, Bike, JCB" else "Active garage fleet",
                                icon = Icons.Default.DirectionsCar,
                                accentColor = primaryBlue,
                                cardBg = cardBg,
                                cardBorder = cardBorder,
                                isDark = isDark,
                                onClick = onOpenVehicles,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("account_stat_vehicles")
                            )
                            AccountMetricCard(
                                title = stringResource(R.string.account_stat_repairs),
                                value = repairOrders.size.toString(),
                                subtitle = "$openRepairsCount open diagnostics",
                                icon = Icons.Default.Build,
                                accentColor = Color(0xFFD97706),
                                cardBg = cardBg,
                                cardBorder = cardBorder,
                                isDark = isDark,
                                onClick = onOpenDiagnosticsRecords,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("account_stat_repairs")
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AccountMetricCard(
                                title = stringResource(R.string.account_stat_documents),
                                value = activeDocumentsCount.toString(),
                                subtitle = "RC, Insurance & PUC",
                                icon = Icons.Default.FolderShared,
                                accentColor = Color(0xFF059669),
                                cardBg = cardBg,
                                cardBorder = cardBorder,
                                isDark = isDark,
                                onClick = onOpenDocLocker,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("account_stat_documents")
                            )
                            AccountMetricCard(
                                title = stringResource(R.string.account_stat_expenses),
                                value = formattedSpend,
                                subtitle = "${expenses.size} logged entries",
                                icon = Icons.Default.AccountBalanceWallet,
                                accentColor = Color(0xFF7C3AED),
                                cardBg = cardBg,
                                cardBorder = cardBorder,
                                isDark = isDark,
                                onClick = onOpenExpenses,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("account_stat_expenses")
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            AccountMetricCard(
                                title = stringResource(R.string.account_stat_bookings),
                                value = serviceBookings.size.toString(),
                                subtitle = "Field & garage jobs",
                                icon = Icons.Default.Handyman,
                                accentColor = Color(0xFF0284C7),
                                cardBg = cardBg,
                                cardBorder = cardBorder,
                                isDark = isDark,
                                onClick = onOpenBookings,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("account_stat_bookings")
                            )
                            AccountMetricCard(
                                title = stringResource(R.string.account_stat_scans),
                                value = (visionScanHistory.size + bookmarks.size).toString(),
                                subtitle = "${visionScanHistory.size} AI scans • ${bookmarks.size} saved",
                                icon = Icons.Default.CameraAlt,
                                accentColor = Color(0xFFDC2626),
                                cardBg = cardBg,
                                cardBorder = cardBorder,
                                isDark = isDark,
                                onClick = onOpenAiScanner,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .testTag("account_stat_scans")
                            )
                        }
                    }
                }

                // 3. Registered Fleet Preview Card
                item(key = "registered_fleet") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = if (isDark) 0.dp else 3.dp,
                                shape = RoundedCornerShape(18.dp),
                                ambientColor = Color(0x120F172A),
                                spotColor = Color(0x160F172A)
                            )
                            .testTag("account_fleet_preview_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(R.string.account_fleet_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                TextButton(
                                    onClick = onOpenVehicles,
                                    modifier = Modifier.testTag("account_manage_fleet_button")
                                ) {
                                    Text(
                                        text = if (vehicles.isEmpty()) {
                                            stringResource(R.string.account_add_vehicle)
                                        } else {
                                            stringResource(R.string.account_manage_fleet)
                                        },
                                        fontWeight = FontWeight.Bold,
                                        color = primaryBlue
                                    )
                                }
                            }

                            if (vehicles.isEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isDark) TvaSlate800.copy(alpha = 0.55f) else Color(0xFFF8FAFC),
                                    border = BorderStroke(1.dp, cardBorder),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Text(
                                            text = stringResource(R.string.account_fleet_empty),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        OutlinedButton(
                                            onClick = onOpenVehicles,
                                            shape = RoundedCornerShape(12.dp),
                                            modifier = Modifier
                                                .defaultMinSize(minHeight = 48.dp)
                                                .testTag("account_add_vehicle_button")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = null,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = stringResource(R.string.account_add_vehicle),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            } else {
                                vehicles.take(3).forEachIndexed { index, vehicle ->
                                    if (index > 0) {
                                        HorizontalDivider(color = cardBorder.copy(alpha = 0.7f))
                                    }
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onOpenVehicles() }
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(42.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(primaryBlue.copy(alpha = 0.12f)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = vehicleIconForType(vehicle.vehicleType),
                                                contentDescription = vehicle.vehicleType,
                                                tint = primaryBlue,
                                                modifier = Modifier.size(22.dp)
                                            )
                                        }
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = vehicle.name.ifBlank { "${vehicle.brand} ${vehicle.model}".trim() }
                                                    .ifBlank { vehicle.vehicleType },
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            val meta = buildString {
                                                if (vehicle.registrationNumber.isNotBlank()) append(vehicle.registrationNumber)
                                                if (vehicle.fuelType.isNotBlank()) {
                                                    if (isNotEmpty()) append(" • ")
                                                    append(vehicle.fuelType)
                                                }
                                                if (vehicle.currentOdometerKm > 0.0) {
                                                    if (isNotEmpty()) append(" • ")
                                                    append("${vehicle.currentOdometerKm.toInt()} km")
                                                } else if (vehicle.currentEngineHours > 0.0) {
                                                    if (isNotEmpty()) append(" • ")
                                                    append("${vehicle.currentEngineHours.toInt()} hrs")
                                                }
                                            }
                                            if (meta.isNotBlank()) {
                                                Text(
                                                    text = meta,
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // 4. TVA Technician / Workshop Account Card
                item(key = "professional_account") {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        border = BorderStroke(1.dp, cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(
                                elevation = if (isDark) 0.dp else 3.dp,
                                shape = RoundedCornerShape(18.dp),
                                ambientColor = Color(0x120F172A),
                                spotColor = Color(0x160F172A)
                            )
                            .testTag("account_engineer_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFF059669).copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Engineering,
                                        contentDescription = null,
                                        tint = Color(0xFF059669),
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (myProfessionalProfile != null) {
                                            stringResource(R.string.account_pro_title)
                                        } else {
                                            stringResource(R.string.account_pro_join_title)
                                        },
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    if (myProfessionalProfile != null) {
                                        Text(
                                            text = "${myProfessionalProfile.resolvedTypeLabel} • ${myProfessionalProfile.city.ifBlank { resolvedHub }}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                if (myProfessionalProfile != null) {
                                    val isVerifiedPro = myProfessionalProfile.verificationStatus.equals("VERIFIED", ignoreCase = true)
                                    Surface(
                                        shape = RoundedCornerShape(999.dp),
                                        color = if (isVerifiedPro) tvaColors.success.copy(alpha = 0.15f) else TvaAmber400.copy(alpha = 0.2f)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Verified,
                                                contentDescription = null,
                                                tint = if (isVerifiedPro) tvaColors.success else Color(0xFFD97706),
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = myProfessionalProfile.verificationStatus,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isVerifiedPro) tvaColors.success else Color(0xFFD97706)
                                            )
                                        }
                                    }
                                }
                            }

                            Text(
                                text = if (myProfessionalProfile != null) {
                                    "Workshop: ${myProfessionalProfile.workshopName.ifBlank { "Independent Field Service" }} • Completed Jobs: ${myProfessionalProfile.completedJobsCount}"
                                } else {
                                    stringResource(R.string.account_pro_join_desc)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            OutlinedButton(
                                onClick = onOpenEngineerOnboarding,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, Color(0xFF059669).copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag(
                                        if (myProfessionalProfile != null) "account_manage_engineer_button"
                                        else "account_join_engineer_button"
                                    )
                            ) {
                                Text(
                                    text = stringResource(
                                        if (myProfessionalProfile != null) R.string.account_pro_manage_cta
                                        else R.string.account_pro_join_cta
                                    ),
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF059669)
                                )
                            }
                        }
                    }
                }

                // 5. Account Security & App Preferences
                item(key = "account_preferences") {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.account_controls_title),
                            style = MaterialTheme.typography.headlineSmall.copy(
                                fontSize = 18.5.sp,
                                fontWeight = FontWeight.Bold
                            ),
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        Card(
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = cardBg),
                            border = BorderStroke(1.dp, cardBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .shadow(
                                    elevation = if (isDark) 0.dp else 3.dp,
                                    shape = RoundedCornerShape(18.dp),
                                    ambientColor = Color(0x120F172A),
                                    spotColor = Color(0x160F172A)
                                )
                                .testTag("account_settings_card")
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                AccountSettingRow(
                                    icon = Icons.Default.LocationOn,
                                    iconTint = primaryBlue,
                                    title = stringResource(R.string.account_pref_hub),
                                    subtitle = activeLocationLabel,
                                    onClick = onOpenLocationPicker,
                                    testTag = "account_setting_hub"
                                )
                                HorizontalDivider(color = cardBorder.copy(alpha = 0.7f))
                                AccountSettingRow(
                                    icon = Icons.Default.Security,
                                    iconTint = Color(0xFF059669),
                                    title = stringResource(R.string.account_pref_security),
                                    subtitle = if (isGuestOrLocal) {
                                        "Sign in to link Google, Mobile OTP & Password"
                                    } else {
                                        val providers = userProfile?.linkedProviders.orEmpty()
                                        if (providers.isEmpty()) "Google / Mobile OTP / Password"
                                        else "${providers.size} linked sign-in method(s)"
                                    },
                                    onClick = {
                                        if (isGuestOrLocal && onSignIn != null) {
                                            onSignIn()
                                        } else {
                                            showSecurityDialog = true
                                        }
                                    },
                                    testTag = "account_setting_security"
                                )
                                HorizontalDivider(color = cardBorder.copy(alpha = 0.7f))
                                AccountSettingRow(
                                    icon = Icons.Default.Translate,
                                    iconTint = Color(0xFF7C3AED),
                                    title = stringResource(R.string.account_pref_language),
                                    subtitle = "${languageController.currentLanguage.nativeName} (${languageController.currentLanguage.englishName})",
                                    onClick = { showLanguageDialog = true },
                                    testTag = "account_setting_language"
                                )
                                HorizontalDivider(color = cardBorder.copy(alpha = 0.7f))
                                AccountSettingRow(
                                    icon = if (isDark) Icons.Default.DarkMode else Icons.Default.LightMode,
                                    iconTint = Color(0xFFD97706),
                                    title = stringResource(R.string.account_pref_theme),
                                    subtitle = themeController.currentThemeMode.name.lowercase()
                                        .replaceFirstChar { it.uppercase() },
                                    onClick = onOpenThemePicker,
                                    testTag = "account_setting_theme"
                                )
                                HorizontalDivider(color = cardBorder.copy(alpha = 0.7f))
                                AccountSettingRow(
                                    icon = Icons.Default.NotificationsActive,
                                    iconTint = Color(0xFF0284C7),
                                    title = stringResource(R.string.account_pref_maintenance),
                                    subtitle = "${maintenanceLogs.size} scheduled reminders",
                                    onClick = onOpenMaintenance,
                                    testTag = "account_setting_maintenance"
                                )
                                HorizontalDivider(color = cardBorder.copy(alpha = 0.7f))
                                AccountSettingRow(
                                    icon = Icons.Default.PrivacyTip,
                                    iconTint = TvaSlate600,
                                    title = stringResource(R.string.account_pref_privacy),
                                    subtitle = "VD Member ID & encrypted cloud sync",
                                    onClick = { showPrivacyDialog = true },
                                    testTag = "account_setting_privacy"
                                )
                            }
                        }
                    }
                }

                // 6. Session Footer (Sign Out when signed in)
                if (!isGuestOrLocal && onSignOut != null) {
                    item(key = "session_footer") {
                        OutlinedButton(
                            onClick = onSignOut,
                            shape = RoundedCornerShape(14.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 50.dp)
                                .testTag("account_sign_out_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.account_sign_out_cta),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditProfileDialog) {
        val savedMessage = stringResource(R.string.account_profile_saved)
        EditTvaAccountDialog(
            initialName = resolvedName,
            initialEmail = resolvedEmail,
            initialPhone = resolvedPhone,
            initialRole = resolvedRole,
            initialHub = resolvedHub,
            isEmailLocked = isEmailVerified && resolvedEmail.isNotBlank(),
            isPhoneLocked = isPhoneVerified && resolvedPhone.isNotBlank(),
            onDismiss = { showEditProfileDialog = false },
            onSave = { name, email, phone, role, hub ->
                onUpdateProfile(
                    name,
                    email,
                    phone,
                    role,
                    hub,
                    {
                        showEditProfileDialog = false
                        statusBannerIsError = false
                        statusBannerMessage = savedMessage
                    },
                    { err ->
                        showEditProfileDialog = false
                        statusBannerIsError = true
                        statusBannerMessage = err
                    }
                )
            }
        )
    }

    if (showSecurityDialog) {
        AccountSecurityAndLinkingDialog(
            userProfile = userProfile,
            onDismiss = { showSecurityDialog = false }
        )
    }

    if (showLanguageDialog) {
        LanguageSelectorDialog(
            selectedLanguage = languageController.currentLanguage,
            onSelectLanguage = { lang ->
                languageController.onLanguageChange(lang)
                showLanguageDialog = false
            },
            onDismiss = { showLanguageDialog = false }
        )
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.PrivacyTip,
                    contentDescription = null,
                    tint = primaryBlue
                )
            },
            title = { Text(stringResource(R.string.account_pref_privacy)) },
            text = {
                Text(
                    text = "Your TVA Assist profile ($resolvedPublicId), vehicles, repair dossiers, document locker entries, and expense records are scoped exclusively to your signed-in account. You can sign in with Google to enable real-time multi-device cloud sync or edit your profile details at any time."
                )
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) {
                    Text("Got it", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
private fun AccountIdentityRow(
    icon: ImageVector,
    label: String,
    badgeText: String?,
    badgePositive: Boolean
) {
    val tvaColors = LocalTvaColors.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        if (!badgeText.isNullOrBlank()) {
            val badgeColor = if (badgePositive) tvaColors.success else Color(0xFFD97706)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (badgePositive) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = badgeColor,
                        modifier = Modifier.size(12.dp)
                    )
                }
                Text(
                    text = badgeText,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = badgeColor,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun AccountMetricCard(
    title: String,
    value: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color,
    cardBg: Color,
    cardBorder: Color,
    isDark: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        border = BorderStroke(1.dp, cardBorder),
        modifier = modifier
            .shadow(
                elevation = if (isDark) 0.dp else 3.dp,
                shape = RoundedCornerShape(16.dp),
                ambientColor = Color(0x100F172A),
                spotColor = Color(0x160F172A)
            )
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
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
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(11.dp))
                        .background(accentColor.copy(alpha = 0.13f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AccountSettingRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 60.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun EditTvaAccountDialog(
    initialName: String,
    initialEmail: String,
    initialPhone: String,
    initialRole: String,
    initialHub: String,
    isEmailLocked: Boolean,
    isPhoneLocked: Boolean,
    onDismiss: () -> Unit,
    onSave: (name: String, email: String, phone: String, role: String, hub: String) -> Unit
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var email by rememberSaveable { mutableStateOf(initialEmail) }
    var phone by rememberSaveable { mutableStateOf(initialPhone) }
    var selectedRole by rememberSaveable { mutableStateOf(initialRole) }
    var selectedHub by rememberSaveable { mutableStateOf(initialHub) }
    var nameError by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .widthIn(max = 560.dp)
                .testTag("account_edit_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(R.string.account_edit_dialog_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        nameError = null
                    },
                    label = { Text("Full Name") },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = nameError?.let { err -> { Text(err) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_edit_name_input")
                )

                OutlinedTextField(
                    value = email,
                    onValueChange = { if (!isEmailLocked) email = it },
                    label = { Text(if (isEmailLocked) "Email (Verified)" else "Email Address") },
                    enabled = !isEmailLocked,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_edit_email_input")
                )

                OutlinedTextField(
                    value = phone,
                    onValueChange = { if (!isPhoneLocked) phone = it },
                    label = { Text(if (isPhoneLocked) "Mobile (OTP Verified)" else "Mobile Number") },
                    enabled = !isPhoneLocked,
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("account_edit_phone_input")
                )

                Text(
                    text = stringResource(R.string.account_role_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TVA_ACCOUNT_ROLES.chunked(2).forEach { rowRoles ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            rowRoles.forEach { role ->
                                val selected = selectedRole == role
                                FilterChip(
                                    selected = selected,
                                    onClick = { selectedRole = role },
                                    label = {
                                        Text(
                                            text = role,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = TvaBlue600,
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag(
                                            "account_role_chip_${role.lowercase().replace(Regex("[^a-z0-9]+"), "_")}"
                                        )
                                )
                            }
                            if (rowRoles.size == 1) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }

                Text(
                    text = stringResource(R.string.account_hub_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    TVA_SERVICE_HUBS.forEach { hub ->
                        val isSelected = selectedHub == hub
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isSelected) TvaBlue600.copy(alpha = 0.12f) else Color.Transparent,
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) TvaBlue600 else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { selectedHub = hub }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = hub,
                                    style = MaterialTheme.typography.bodySmall,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    color = if (isSelected) TvaBlue600 else MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = TvaBlue600,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val trimmedName = name.trim()
                            if (trimmedName.length < 2) {
                                nameError = "Please enter at least 2 characters."
                            } else {
                                onSave(trimmedName, email.trim(), phone.trim(), selectedRole, selectedHub)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TvaBlue600,
                            contentColor = Color.White
                        ),
                        modifier = Modifier.testTag("account_save_profile_button")
                    ) {
                        Text(
                            text = stringResource(R.string.account_save_changes),
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun vehicleIconForType(vehicleType: String): ImageVector = when (vehicleType.uppercase(Locale.US)) {
    "TWO_WHEELER", "BIKE" -> Icons.AutoMirrored.Filled.DirectionsBike
    "JCB", "TRACTOR", "EXCAVATOR" -> Icons.Default.Construction
    "ELECTRIC_VEHICLE", "EV" -> Icons.Default.ElectricCar
    "TRUCK", "BUS", "COMMERCIAL_VEHICLE" -> Icons.Default.LocalShipping
    else -> Icons.Default.DirectionsCar
}
