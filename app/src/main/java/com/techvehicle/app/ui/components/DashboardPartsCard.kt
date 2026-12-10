package com.techvehicle.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.techvehicle.app.R
import com.techvehicle.app.data.catalog.MarketplaceAndLibraryData
import com.techvehicle.app.data.model.SparePartItem
import com.techvehicle.app.ui.theme.LocalTvaColors
import java.text.NumberFormat
import java.util.Locale

private data class PartsCategoryShortcut(
    val id: String,
    val title: String,
    val specSubtitle: String,
    @DrawableRes val iconRes: Int,
    val accentTone: Tva3dAccentTone
)

@Composable
fun PartsCatalogShortcutsCard(
    onOpenPartsCategory: (category: String, query: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val tvaColors = LocalTvaColors.current
    val partsCatalog = MarketplaceAndLibraryData.sparePartsCatalog
    val currencyFormatter = remember { NumberFormat.getNumberInstance(Locale("en", "IN")) }

    val shortcuts = remember {
        listOf(
            PartsCategoryShortcut(
                id = "JCB",
                title = "JCB & Hydraulics",
                specSubtitle = "250-Bar MRV & MECU",
                iconRes = R.drawable.ic_3d_jcb_service,
                accentTone = Tva3dAccentTone.YELLOW
            ),
            PartsCategoryShortcut(
                id = "CAR",
                title = "Car & CRDi",
                specSubtitle = "VGT Turbo & Injectors",
                iconRes = R.drawable.ic_3d_car_obd,
                accentTone = Tva3dAccentTone.GREEN
            ),
            PartsCategoryShortcut(
                id = "EV",
                title = "EV High-Voltage",
                specSubtitle = "500A Contactor & IMD",
                iconRes = R.drawable.ic_3d_cat_ev,
                accentTone = Tva3dAccentTone.BLUE
            ),
            PartsCategoryShortcut(
                id = "CONSUMABLES",
                title = "Cylinders & Seals",
                specSubtitle = "Rams & Wiper Kits",
                iconRes = R.drawable.ic_3d_spare_parts,
                accentTone = Tva3dAccentTone.STEEL
            )
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(20.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("parts_catalog_shortcuts_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Tva3dRoundedIconContainer(
                        drawableRes = R.drawable.ic_3d_spare_parts,
                        contentDescription = null,
                        accentTone = Tva3dAccentTone.YELLOW,
                        containerSize = 44.dp,
                        iconSize = 30.dp,
                        cornerRadius = 13.dp
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.dashboard_parts_card_title),
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = stringResource(R.string.dashboard_parts_card_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                TextButton(
                    onClick = { onOpenPartsCategory("ALL", "") },
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("parts_card_view_all_button")
                ) {
                    Text("Catalog (${partsCatalog.size})")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Open full spare parts catalog",
                        modifier = Modifier.size(16.dp)
                    )
                }
            }

            shortcuts.chunked(2).forEach { rowShortcuts ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowShortcuts.forEach { shortcut ->
                        val itemCount = partsCatalog.count {
                            it.category.equals(shortcut.id, ignoreCase = true)
                        }
                        val interactionSource = remember { MutableInteractionSource() }
                        val isPressed by interactionSource.collectIsPressedAsState()
                        val isHovered by interactionSource.collectIsHoveredAsState()
                        val scale by animateFloatAsState(
                            targetValue = if (isPressed) 0.96f else 1f,
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessMedium
                            ),
                            label = "shortcut_scale_${shortcut.id}"
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .graphicsLayer {
                                    scaleX = scale
                                    scaleY = scale
                                }
                                .clip(RoundedCornerShape(14.dp))
                                .clickable(
                                    interactionSource = interactionSource,
                                    indication = androidx.compose.material3.ripple(bounded = true),
                                    onClick = { onOpenPartsCategory(shortcut.id, "") }
                                )
                                .heightIn(min = 68.dp)
                                .testTag("shortcut_parts_category_${shortcut.id.lowercase()}")
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Tva3dRoundedIconContainer(
                                    drawableRes = shortcut.iconRes,
                                    contentDescription = null,
                                    accentTone = shortcut.accentTone,
                                    containerSize = 42.dp,
                                    iconSize = 30.dp,
                                    cornerRadius = 12.dp,
                                    isPressed = isPressed,
                                    isHovered = isHovered
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = shortcut.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "$itemCount",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = tvaColors.infoBlue
                                        )
                                    }
                                    Text(
                                        text = shortcut.specSubtitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Text(
                text = "Fast-Track OEM Replacements",
                style = MaterialTheme.typography.titleMedium
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.testTag("dashboard_featured_parts_row")
            ) {
                items(partsCatalog, key = { it.id }) { part ->
                    FeaturedPartShortcutTile(
                        part = part,
                        currencyFormatter = currencyFormatter,
                        onClick = { onOpenPartsCategory(part.category, part.oemNumber) }
                    )
                }
            }
        }
    }
}

@Composable
private fun FeaturedPartShortcutTile(
    part: SparePartItem,
    currencyFormatter: NumberFormat,
    onClick: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    val lowestPrice = part.offers.mapNotNull { it.priceInr }.minOrNull()
    val hasVerifiedOem = part.offers.any { it.isVerifiedOem }

    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .width(236.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("shortcut_part_item_${part.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(104.dp)
            ) {
                Image(
                    painter = painterResource(id = part.imageRes),
                    contentDescription = part.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp)
                )
                Surface(
                    color = tvaColors.headerBg.copy(alpha = 0.86f),
                    shape = RoundedCornerShape(6.dp),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = part.oemNumber,
                        style = MaterialTheme.typography.labelMedium,
                        color = tvaColors.accentAmber,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = part.name,
                    style = MaterialTheme.typography.titleSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = part.brand,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (lowestPrice != null) {
                            "From ₹${currencyFormatter.format(lowestPrice)}"
                        } else {
                            "Live Quote"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = tvaColors.success
                    )
                    if (hasVerifiedOem) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Verified,
                                contentDescription = "Verified OEM offer",
                                tint = tvaColors.infoBlue,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "${part.offers.size} offers",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}
