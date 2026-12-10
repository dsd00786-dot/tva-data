package com.techvehicle.app.ui.components.expense

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.BusinessCenter
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.ChildFriendly
import androidx.compose.material.icons.rounded.Commute
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.ElectricBolt
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.FlightTakeoff
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LocalCarWash
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalGroceryStore
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.LocalParking
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.OilBarrel
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.TireRepair
import androidx.compose.material.icons.rounded.Toll
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.techvehicle.app.data.model.FintechCategoryIconKey
import com.techvehicle.app.data.model.FintechCategorySpec
import com.techvehicle.app.ui.theme.LocalIsDarkTheme

@Immutable
data class FintechColors(
    val canvas: Color,
    val card: Color,
    val cardSubtle: Color,
    val border: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val emerald: Color,
    val emeraldSoft: Color,
    val coral: Color,
    val coralSoft: Color,
    val amber: Color,
    val amberSoft: Color,
    val transferBlue: Color,
    val transferSoft: Color,
    val navBarBg: Color,
    val isDark: Boolean
)

@Composable
fun rememberFintechColors(): FintechColors {
    val isDark = LocalIsDarkTheme.current
    return remember(isDark) {
        if (isDark) {
            FintechColors(
                canvas = Color(0xFF0B1120),
                card = Color(0xFF131C31),
                cardSubtle = Color(0xFF1B2741),
                border = Color(0xFF24324D),
                inkPrimary = Color(0xFFF8FAFC),
                inkSecondary = Color(0xFF94A3B8),
                emerald = Color(0xFF10B981),
                emeraldSoft = Color(0xFF064E3B).copy(alpha = 0.6f),
                coral = Color(0xFFF87171),
                coralSoft = Color(0xFF7F1D1D).copy(alpha = 0.55f),
                amber = Color(0xFFFBBF24),
                amberSoft = Color(0xFF78350F).copy(alpha = 0.55f),
                transferBlue = Color(0xFF38BDF8),
                transferSoft = Color(0xFF0C4A6E).copy(alpha = 0.55f),
                navBarBg = Color(0xFF0F172A),
                isDark = true
            )
        } else {
            FintechColors(
                canvas = Color(0xFFF4F5F7),
                card = Color(0xFFFFFFFF),
                cardSubtle = Color(0xFFF1F3F6),
                border = Color(0xFFE6E8EC),
                inkPrimary = Color(0xFF1A1D1F),
                inkSecondary = Color(0xFF6B7280),
                emerald = Color(0xFF00B87C),
                emeraldSoft = Color(0xFFE8FAF3),
                coral = Color(0xFFF05252),
                coralSoft = Color(0xFFFEECEC),
                amber = Color(0xFFF59E0B),
                amberSoft = Color(0xFFFEF3C7),
                transferBlue = Color(0xFF0284C7),
                transferSoft = Color(0xFFE0F2FE),
                navBarBg = Color(0xFFFFFFFF),
                isDark = false
            )
        }
    }
}

fun categoryIconForKey(key: FintechCategoryIconKey): ImageVector = when (key) {
    FintechCategoryIconKey.FOOD_DRINK -> Icons.Rounded.Restaurant
    FintechCategoryIconKey.SHOPPING -> Icons.Rounded.ShoppingBag
    FintechCategoryIconKey.TRANSPORT -> Icons.Rounded.Commute
    FintechCategoryIconKey.HOME -> Icons.Rounded.Home
    FintechCategoryIconKey.BILLS_FEES -> Icons.Rounded.ReceiptLong
    FintechCategoryIconKey.ENTERTAINMENT -> Icons.Rounded.Movie
    FintechCategoryIconKey.CAR -> Icons.Rounded.DirectionsCar
    FintechCategoryIconKey.TRAVEL -> Icons.Rounded.FlightTakeoff
    FintechCategoryIconKey.FAMILY -> Icons.Rounded.FamilyRestroom
    FintechCategoryIconKey.HEALTHCARE -> Icons.Rounded.LocalHospital
    FintechCategoryIconKey.EDUCATION -> Icons.Rounded.School
    FintechCategoryIconKey.GROCERIES -> Icons.Rounded.LocalGroceryStore
    FintechCategoryIconKey.FUEL -> Icons.Rounded.LocalGasStation
    FintechCategoryIconKey.BATTERY -> Icons.Rounded.ElectricBolt
    FintechCategoryIconKey.ENGINE_OIL -> Icons.Rounded.OilBarrel
    FintechCategoryIconKey.SERVICE -> Icons.Rounded.Build
    FintechCategoryIconKey.SPARE_PARTS -> Icons.Rounded.Settings
    FintechCategoryIconKey.TYRES -> Icons.Rounded.TireRepair
    FintechCategoryIconKey.REPAIRS -> Icons.Rounded.Build
    FintechCategoryIconKey.INSURANCE -> Icons.Rounded.Shield
    FintechCategoryIconKey.TOLL -> Icons.Rounded.Toll
    FintechCategoryIconKey.PARKING -> Icons.Rounded.LocalParking
    FintechCategoryIconKey.CLEANING -> Icons.Rounded.LocalCarWash
    FintechCategoryIconKey.SALARY -> Icons.Rounded.Payments
    FintechCategoryIconKey.BUSINESS -> Icons.Rounded.BusinessCenter
    FintechCategoryIconKey.GIFTS -> Icons.Rounded.CardGiftcard
    FintechCategoryIconKey.EXTRA_INCOME -> Icons.Rounded.TrendingUp
    FintechCategoryIconKey.LOAN -> Icons.Rounded.AccountBalance
    FintechCategoryIconKey.PARENTAL_LEAVE -> Icons.Rounded.ChildFriendly
    FintechCategoryIconKey.RECONCILIATION -> Icons.Rounded.SwapHoriz
    FintechCategoryIconKey.OTHER -> Icons.Rounded.Category
}

@Composable
fun FintechCategoryIconBadge(
    spec: FintechCategorySpec,
    containerSize: Dp = 44.dp,
    iconSize: Dp = 22.dp,
    isSelected: Boolean = false,
    isTransfer: Boolean = false,
    modifier: Modifier = Modifier
) {
    val accentColor = if (isTransfer) Color(0xFF0284C7) else Color(spec.accentHex)
    val icon = if (isTransfer) Icons.Rounded.SwapHoriz else categoryIconForKey(spec.iconKey)
    Box(
        modifier = modifier
            .size(containerSize)
            .clip(CircleShape)
            .background(accentColor.copy(alpha = if (isSelected) 0.22f else 0.12f))
            .then(
                if (isSelected) Modifier.border(2.dp, accentColor, CircleShape)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(iconSize)
        )
    }
}

@Composable
fun FintechWalletIconBadge(
    accountName: String,
    containerSize: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val accent = when {
        accountName.equals("UPI", ignoreCase = true) -> Color(0xFF00B87C)
        accountName.equals("Cash", ignoreCase = true) -> Color(0xFFF59E0B)
        accountName.equals("Card", ignoreCase = true) -> Color(0xFF6366F1)
        accountName.equals("Bank", ignoreCase = true) -> Color(0xFF0284C7)
        else -> Color(0xFF8B5CF6)
    }
    val icon = when {
        accountName.equals("Bank", ignoreCase = true) -> Icons.Rounded.AccountBalance
        accountName.equals("Cash", ignoreCase = true) -> Icons.Rounded.Payments
        else -> Icons.Rounded.AccountBalanceWallet
    }
    Box(
        modifier = modifier
            .size(containerSize)
            .clip(CircleShape)
            .background(accent.copy(alpha = 0.12f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(22.dp)
        )
    }
}
