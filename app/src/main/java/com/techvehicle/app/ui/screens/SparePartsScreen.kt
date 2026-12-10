package com.techvehicle.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.CompareArrows
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Directions
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.ui.res.stringResource
import com.techvehicle.app.R
import com.techvehicle.app.data.catalog.JcbEnginePartsCatalog
import com.techvehicle.app.data.catalog.MarketplaceAndLibraryData
import com.techvehicle.app.data.model.MarketplaceOffer
import com.techvehicle.app.data.model.NearbyProviderType
import com.techvehicle.app.data.model.NearbyServiceProvider
import com.techvehicle.app.data.model.SparePartItem
import com.techvehicle.app.location.DistanceCalculator
import androidx.compose.ui.graphics.Color
import com.techvehicle.app.ui.components.EmptyStateCard
import com.techvehicle.app.ui.components.TvaTopHeader
import com.techvehicle.app.ui.components.dialPhoneNumber
import com.techvehicle.app.ui.components.liquidGlassSurface
import com.techvehicle.app.ui.components.openExternalUrl
import com.techvehicle.app.ui.components.openGoogleMapsDirections
import com.techvehicle.app.ui.theme.LocalTvaColors
import java.text.NumberFormat
import java.util.Locale

@Composable
fun SparePartsScreen(
    initialCategory: String = "ALL",
    initialQuery: String = "",
    onThemeClick: (() -> Unit)? = null,
    selectedLocationLabel: String = "Mumbai Central & Western Hub",
    nearbySpareShops: List<NearbyServiceProvider> = MarketplaceAndLibraryData.nearbyProviders.filter {
        it.providerType == NearbyProviderType.SPARE_PARTS
    }
) {
    val context = LocalContext.current
    val tvaColors = LocalTvaColors.current
    val currencyFormatter = NumberFormat.getNumberInstance(Locale("en", "IN"))

    var selectedCategory by rememberSaveable(initialCategory) { mutableStateOf(initialCategory) }
    var searchQuery by rememberSaveable(initialQuery) { mutableStateOf(initialQuery) }
    var expandedPartId by rememberSaveable { mutableStateOf(MarketplaceAndLibraryData.sparePartsCatalog.firstOrNull()?.id) }

    val categories = listOf(
        "ALL" to "All Parts",
        "JCB" to "JCB & Hydraulic",
        "CAR" to "Car & CRDi",
        "EV" to "EV High-Voltage",
        "CONSUMABLES" to "Cylinders & Seals"
    )

    val filteredParts = MarketplaceAndLibraryData.sparePartsCatalog.filter { part ->
        val catMatch = selectedCategory == "ALL" || part.category.equals(selectedCategory, ignoreCase = true)
        val q = searchQuery.trim()
        val queryMatch = q.isEmpty() ||
            part.name.contains(q, ignoreCase = true) ||
            part.partNumber.contains(q, ignoreCase = true) ||
            part.oemNumber.contains(q, ignoreCase = true) ||
            part.compatibleModels.contains(q, ignoreCase = true) ||
            part.brand.contains(q, ignoreCase = true)
        catMatch && queryMatch
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TvaTopHeader(
            title = "OEM Spare Parts & Compare",
            subtitle = "Near $selectedLocationLabel • Boodmo • Autozilla",
            locationLabel = selectedLocationLabel,
            onThemeClick = onThemeClick
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("spare_parts_lazy_column"),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search OEM number (25/222658), model, or brand...") },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = "Search OEM parts")
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { searchQuery = "" },
                                modifier = Modifier.testTag("parts_clear_search_button")
                            ) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("parts_search_input")
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { (key, label) ->
                        FilterChip(
                            selected = selectedCategory.equals(key, ignoreCase = true),
                            onClick = { selectedCategory = key },
                            label = { Text(label) },
                            modifier = Modifier.testTag("parts_category_chip_$key")
                        )
                    }
                }
            }

            if (filteredParts.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.ShoppingCart,
                        title = "No matching OEM parts found",
                        tip = "Try clearing the filter or searching by OEM code such as 25/222658 or 0445110273."
                    )
                }
            } else {
                items(filteredParts, key = { it.id }) { part ->
                    SparePartCard(
                        part = part,
                        isExpanded = expandedPartId == part.id,
                        onToggleExpand = {
                            expandedPartId = if (expandedPartId == part.id) null else part.id
                        },
                        currencyFormatter = currencyFormatter,
                        onOpenOffer = { url -> openExternalUrl(context, url) }
                    )
                }
            }

            if (nearbySpareShops.isNotEmpty()) {
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Storefront,
                                contentDescription = null,
                                tint = tvaColors.success,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.nearby_spare_shops_title),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            items(nearbySpareShops, key = { it.id }) { shop ->
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .width(268.dp)
                                        .liquidGlassSurface(shape = RoundedCornerShape(14.dp))
                                        .testTag("parts_nearby_shop_${shop.id}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${shop.area}, ${shop.city}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = tvaColors.infoBlue,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Surface(
                                                color = tvaColors.successSoft,
                                                shape = RoundedCornerShape(6.dp)
                                            ) {
                                                Text(
                                                    text = DistanceCalculator.formatDistance(shop.distanceKm),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = tvaColors.success,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = shop.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 2
                                        )
                                        Text(
                                            text = "${shop.address} • ${shop.pinCode}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = { dialPhoneNumber(context, shop.phoneNumber) },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(stringResource(R.string.home_call_cta), style = MaterialTheme.typography.labelSmall)
                                            }
                                            Button(
                                                onClick = {
                                                    openGoogleMapsDirections(context, shop.latitude, shop.longitude, shop.name)
                                                },
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                shape = RoundedCornerShape(8.dp),
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Icon(Icons.Default.Directions, contentDescription = null, modifier = Modifier.size(14.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(stringResource(R.string.nearby_directions_cta), style = MaterialTheme.typography.labelSmall)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Surface(
                    color = tvaColors.infoBlueSoft,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CompareArrows,
                            contentDescription = null,
                            tint = tvaColors.infoBlue,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Multi-marketplace comparison verifies OEM cross-reference numbers before redirecting to B2B or retail vendor portals.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SparePartCard(
    part: SparePartItem,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    currencyFormatter: NumberFormat,
    onOpenOffer: (String) -> Unit
) {
    val tvaColors = LocalTvaColors.current
    val lowestPrice = part.offers.mapNotNull { it.priceInr }.minOrNull()

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .liquidGlassSurface(shape = RoundedCornerShape(16.dp))
            .testTag("spare_part_card_${part.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = part.imageRes),
                    contentDescription = part.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(12.dp))
                )

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isJcbPart = part.category.equals("JCB", ignoreCase = true)
                        Surface(
                            color = tvaColors.accentAmberSoft,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = if (isJcbPart) "${JcbEnginePartsCatalog.OFFICIAL_COMPANY} • ${part.oemNumber}" else "OEM ${part.oemNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            color = tvaColors.infoBlueSoft,
                            shape = RoundedCornerShape(6.dp)
                        ) {
                            Text(
                                text = part.category,
                                style = MaterialTheme.typography.labelSmall,
                                color = tvaColors.infoBlue,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = part.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = if (part.category.equals("JCB", ignoreCase = true)) "${JcbEnginePartsCatalog.OFFICIAL_COMPANY} • ${part.warranty}" else "${part.brand} • ${part.warranty}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (lowestPrice != null) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "From ₹${currencyFormatter.format(lowestPrice)} across ${part.offers.size} vendors",
                            style = MaterialTheme.typography.labelLarge,
                            color = tvaColors.success,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Fits: ${part.compatibleModels}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = part.description,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onToggleExpand,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("toggle_offers_${part.id}"),
                shape = RoundedCornerShape(10.dp)
            ) {
                Icon(
                    imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    if (isExpanded) "Hide Marketplace Offers (${part.offers.size})"
                    else "Compare ${part.offers.size} Marketplace Prices"
                )
            }

            if (isExpanded) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider()
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    part.offers.forEach { offer ->
                        MarketplaceOfferRow(
                            offer = offer,
                            currencyFormatter = currencyFormatter,
                            onOpen = { onOpenOffer(offer.productUrl) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MarketplaceOfferRow(
    offer: MarketplaceOffer,
    currencyFormatter: NumberFormat,
    onOpen: () -> Unit
) {
    val tvaColors = LocalTvaColors.current
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = offer.marketplace,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    if (offer.isVerifiedOem) {
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Verified OEM vendor",
                            tint = tvaColors.success,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
                Text(
                    text = "${offer.sellerName} • ${offer.availability}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (offer.note.isNotBlank()) {
                    Text(
                        text = offer.note,
                        style = MaterialTheme.typography.labelSmall,
                        color = tvaColors.infoBlue
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = if (offer.priceInr != null) {
                        "₹${currencyFormatter.format(offer.priceInr)}"
                    } else {
                        "B2B Quote"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (offer.shippingInr > 0) {
                    Text(
                        text = "+₹${offer.shippingInr} ship",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else if (offer.priceInr != null) {
                    Text(
                        text = "Free Delivery",
                        style = MaterialTheme.typography.labelSmall,
                        color = tvaColors.success
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Button(
                    onClick = onOpen,
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = tvaColors.accentAmber,
                        contentColor = tvaColors.onAccentAmber
                    ),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.testTag("buy_offer_${offer.marketplace.lowercase().replace(" ", "_")}")
                ) {
                    Text(
                        text = if (offer.priceInr != null) "View Deal" else "Get Quote",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
        }
    }
}
