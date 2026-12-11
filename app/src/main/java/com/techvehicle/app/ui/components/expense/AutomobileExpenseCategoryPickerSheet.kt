package com.techvehicle.app.ui.components.expense

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingCart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class AutoExpenseCategoryItem(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val badgeColor: Color,
    val icon: ImageVector
)

val AutomobileExpenseCategories = listOf(
    AutoExpenseCategoryItem("Fuel", "Fuel", "इंधन", Color(0xFFF59E0B), Icons.Rounded.LocalGasStation),
    AutoExpenseCategoryItem("Car", "Car", "कार", Color(0xFF1A73E8), Icons.Rounded.DirectionsCar),
    AutoExpenseCategoryItem("Transport", "Transport", "परिवहन", Color(0xFF0D9488), Icons.Rounded.LocalShipping),
    AutoExpenseCategoryItem("Service", "Service", "सर्विस", Color(0xFF3B82F6), Icons.Rounded.Build),
    AutoExpenseCategoryItem("Spare Parts", "Spare Parts", "स्पेयर पार्ट्स", Color(0xFF6366F1), Icons.Rounded.Settings),
    AutoExpenseCategoryItem("Tyres", "Tyres", "टायर", Color(0xFF64748B), Icons.Rounded.ShoppingCart)
)

@Composable
fun AutomobileExpenseCategoryPickerSheet(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    isHindi: Boolean = false,
    modifier: Modifier = Modifier
) {
    val darkNavyBg = Color(0xFF040B16)
    val cardSurface = Color(0xFF0F172A)
    val amberHighlight = Color(0xFFF59E0B)

    Surface(
        color = darkNavyBg,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Text(
                text = if (isHindi) "श्रेणी चुनें" else "Select category",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.testTag("select_category_header")
            )

            // 3-column grid (2 rows of 3 items)
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .testTag("auto_expense_category_grid")
            ) {
                items(AutomobileExpenseCategories, key = { it.id }) { cat ->
                    val isSelected = selectedCategory.equals(cat.id, ignoreCase = true)

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onCategorySelected(cat.id) }
                            .padding(8.dp)
                            .testTag("category_item_${cat.id.replace(" ", "_")}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(56.dp)
                                .shadowBorderIf(isSelected, amberHighlight)
                        ) {
                            Surface(
                                color = cat.badgeColor,
                                shape = CircleShape,
                                border = if (isSelected) BorderStroke(2.5.dp, amberHighlight) else null,
                                modifier = Modifier.size(56.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = cat.icon,
                                        contentDescription = cat.nameEn,
                                        tint = Color.White,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = if (isHindi) cat.nameHi else cat.nameEn,
                            fontSize = 13.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = if (isSelected) amberHighlight else Color(0xFFCBD5E1),
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun Modifier.shadowBorderIf(condition: Boolean, color: Color): Modifier {
    return if (condition) {
        this.background(color.copy(alpha = 0.15f), CircleShape)
    } else {
        this
    }
}
