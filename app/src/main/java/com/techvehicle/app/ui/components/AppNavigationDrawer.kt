package com.techvehicle.app.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.techvehicle.app.ui.theme.LocalIsDarkTheme
import com.techvehicle.app.ui.theme.LocalThemeController
import com.techvehicle.app.ui.theme.TvaAmber400
import com.techvehicle.app.ui.theme.TvaBlue600
import com.techvehicle.app.ui.theme.TvaDarkSurface
import com.techvehicle.app.ui.theme.TvaGrayBorder

@Composable
fun AppSettingsDrawer(
    isOpen: Boolean,
    onClose: () -> Unit,
    isSignedIn: Boolean,
    userDisplayName: String?,
    accountInitials: String?,
    onOpenProfile: () -> Unit,
    onOpenThemeSettings: () -> Unit,
    onSignOut: (() -> Unit)?,
    onSignIn: (() -> Unit)?
) {
    val isDark = LocalIsDarkTheme.current
    val themeController = LocalThemeController.current
    val drawerBg = if (isDark) Color(0xFF12161E) else Color.White
    val contentColor = if (isDark) Color.White else Color(0xFF0F172A)
    val subtleColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)

    var showReferDialog by remember { mutableStateOf(false) }
    var showHelpDialog by remember { mutableStateOf(false) }

    if (isOpen) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f))
                .clickable(onClick = onClose)
                .testTag("app_settings_drawer_scrim"),
            contentAlignment = Alignment.CenterStart
        ) {
            Surface(
                color = drawerBg,
                contentColor = contentColor,
                shape = RoundedCornerShape(topEnd = 24.dp, bottomEnd = 24.dp),
                modifier = Modifier
                    .fillMaxHeight()
                    .width(320.dp)
                    .clickable(enabled = false) {} // Prevent click-through
                    .testTag("app_settings_drawer_content")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(20.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Drawer Header / User Badge
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    color = TvaBlue600,
                                    shape = CircleShape,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = accountInitials ?: "TVA",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = userDisplayName?.takeIf { it.isNotBlank() } ?: "Workshop Expert",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = if (isSignedIn) "Verified Member" else "Guest Mode",
                                        style = MaterialTheme.typography.bodySmall.copy(color = subtleColor)
                                    )
                                }
                            }
                            IconButton(onClick = onClose) {
                                Icon(imageVector = Icons.Rounded.Close, contentDescription = "Close Drawer")
                            }
                        }

                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

                        // Menu Options
                        DrawerMenuItem(
                            icon = Icons.Rounded.Person,
                            label = "My Profile & Account",
                            onClick = {
                                onClose()
                                onOpenProfile()
                            }
                        )

                        DrawerMenuItem(
                            icon = Icons.Rounded.DarkMode,
                            label = "App Theme & Appearance",
                            onClick = {
                                onClose()
                                onOpenThemeSettings()
                            }
                        )

                        DrawerMenuItem(
                            icon = Icons.Rounded.CardGiftcard,
                            label = "Refer & Win Rewards",
                            onClick = {
                                showReferDialog = true
                            }
                        )

                        DrawerMenuItem(
                            icon = Icons.Rounded.HelpCenter,
                            label = "Help & Support Hub",
                            onClick = {
                                showHelpDialog = true
                            }
                        )
                    }

                    // Bottom Sign In / Out action
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HorizontalDivider(color = Color.White.copy(alpha = 0.08f))
                        if (isSignedIn && onSignOut != null) {
                            Button(
                                onClick = {
                                    onClose()
                                    onSignOut()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(imageVector = Icons.Rounded.Logout, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sign Out", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        } else if (!isSignedIn && onSignIn != null) {
                            Button(
                                onClick = {
                                    onClose()
                                    onSignIn()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = TvaBlue600),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(imageVector = Icons.Rounded.Login, contentDescription = null, tint = Color.White)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Sign In with Google", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = "TechVehicle Automotive v2.4 • Pro Edition",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp, color = subtleColor),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                        )
                    }
                }
            }
        }
    }

    if (showReferDialog) {
        AlertDialog(
            onDismissRequest = { showReferDialog = false },
            title = { Text("Refer & Win Rewards", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Invite mechanic friends, fleet owners, or workshop partners to TechVehicle Automotive and win free diagnostic OBD credits and premium parts catalog passes!")
                    Surface(
                        color = Color(0xFF1E2633),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Your Referral Code", style = MaterialTheme.typography.labelSmall, color = Color(0xFF9CA3AF))
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("TVA-EXPERT-2026", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = TvaAmber400))
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { showReferDialog = false }) {
                    Text("Share Code")
                }
            },
            dismissButton = {
                TextButton(onClick = { showReferDialog = false }) {
                    Text("Close")
                }
            }
        )
    }

    if (showHelpDialog) {
        AlertDialog(
            onDismissRequest = { showHelpDialog = false },
            title = { Text("Help & Support Hub", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Need assistance with diagnostics, OEM cross-reference, or fleet management? Our automotive expert support team is available 24/7.")
                    Text("• Hotline: +91 98765 43210\n• Email: support@techvehicle.app\n• Live Workshop AI Assistant available on home screen.")
                }
            },
            confirmButton = {
                Button(onClick = { showHelpDialog = false }) {
                    Text("Close")
                }
            }
        )
    }
}

@Composable
fun DrawerMenuItem(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val itemHoverBg = if (isDark) Color(0xFF1E2633) else Color(0xFFF1F5F9)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = TvaBlue600,
            modifier = Modifier.size(24.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
        )
    }
}
