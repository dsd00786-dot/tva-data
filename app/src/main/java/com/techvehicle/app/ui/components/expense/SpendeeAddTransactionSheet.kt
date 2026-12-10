package com.techvehicle.app.ui.components.expense

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Label
import androidx.compose.material.icons.rounded.LocalGasStation
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.techvehicle.app.data.analytics.ExpenseAnalyticsEngine
import com.techvehicle.app.data.local.ExpenseEntity
import com.techvehicle.app.data.local.VehicleEntity
import com.techvehicle.app.data.model.FintechCategoryCatalog
import com.techvehicle.app.data.model.FintechCategoryIconKey
import com.techvehicle.app.data.model.FintechCategorySpec
import com.techvehicle.app.data.model.FintechCurrencyOption
import com.techvehicle.app.data.model.FintechTransactionType
import java.time.LocalDate
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SpendeeAddTransactionSheet(
    initialExpense: ExpenseEntity?,
    vehicles: List<VehicleEntity>,
    preselectedVehicleId: String?,
    customCategories: List<String>,
    onAddCustomCategory: (String) -> Unit,
    onSwitchToFuelLog: () -> Unit,
    onSave: (ExpenseEntity) -> Unit,
    onDismiss: () -> Unit,
    isHindi: Boolean,
    initialTransactionType: FintechTransactionType = FintechTransactionType.EXPENSE
) {
    val fc = rememberFintechColors()

    BackHandler(onBack = onDismiss)

    var txType by rememberSaveable {
        mutableStateOf(
            initialExpense?.let { FintechTransactionType.fromId(it.transactionType) } ?: initialTransactionType
        )
    }
    var amountInput by rememberSaveable {
        mutableStateOf(
            initialExpense?.effectiveAmountInr?.takeIf { it > 0.0 }?.let {
                if (kotlin.math.abs(it - it.toLong()) < 0.01) it.toLong().toString()
                else String.format(Locale.US, "%.2f", it)
            } ?: ""
        )
    }
    var currencyCode by rememberSaveable {
        mutableStateOf(initialExpense?.currencyCode?.ifBlank { "INR" } ?: "INR")
    }
    var description by rememberSaveable { mutableStateOf(initialExpense?.title ?: "") }
    var selectedCategory by rememberSaveable {
        mutableStateOf(
            initialExpense?.category?.ifBlank { "Fuel" } ?: "Fuel"
        )
    }
    var selectedTags by rememberSaveable {
        mutableStateOf(initialExpense?.tags ?: emptyList())
    }
    var fromAccount by rememberSaveable {
        mutableStateOf(initialExpense?.accountName?.ifBlank { initialExpense.paymentMethod.ifBlank { "UPI" } } ?: "UPI")
    }
    var toAccount by rememberSaveable {
        mutableStateOf(initialExpense?.toAccountName?.ifBlank { "Bank" } ?: "Bank")
    }
    var selectedVehicleId by rememberSaveable {
        mutableStateOf(initialExpense?.vehicleId?.ifBlank { null } ?: preselectedVehicleId)
    }
    var date by rememberSaveable {
        mutableStateOf(initialExpense?.date?.ifBlank { LocalDate.now().toString() } ?: LocalDate.now().toString())
    }
    var receiptUri by rememberSaveable { mutableStateOf(initialExpense?.receiptUri ?: "") }
    var notes by rememberSaveable { mutableStateOf(initialExpense?.notes ?: "") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showCurrencyMenu by remember { mutableStateOf(false) }
    var showCustomCatDialog by remember { mutableStateOf(false) }
    var customCatDraft by remember { mutableStateOf("") }

    val expenseScroll = rememberScrollState()
    val incomeScroll = rememberScrollState()
    val transferScroll = rememberScrollState()

    val receiptPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            receiptUri = uri.toString()
        }
    }

    val activeCurrency = FintechCurrencyOption.fromCode(currencyCode)
    val builtInGrid = remember(txType) {
        when (txType) {
            FintechTransactionType.INCOME -> FintechCategoryCatalog.incomeCategories
            else -> FintechCategoryCatalog.expenseCategories
        }
    }
    val customGrid = remember(customCategories, builtInGrid, txType) {
        customCategories
            .filter { custom -> builtInGrid.none { it.id.equals(custom, ignoreCase = true) } }
            .map { custom ->
                FintechCategorySpec(
                    id = custom,
                    labelEn = custom,
                    labelHi = custom,
                    accentHex = if (txType == FintechTransactionType.INCOME) 0xFF00B87C else 0xFF6366F1,
                    iconKey = FintechCategoryIconKey.OTHER,
                    isIncome = txType == FintechTransactionType.INCOME
                )
            }
    }
    val categoryGrid = builtInGrid + customGrid
    val activeCategorySpec = FintechCategoryCatalog.resolveSpec(selectedCategory, txType)

    val typeAccentColor = when (txType) {
        FintechTransactionType.INCOME -> fc.emerald
        FintechTransactionType.TRANSFER -> fc.transferBlue
        FintechTransactionType.EXPENSE -> fc.coral
    }

    fun submitTransaction() {
        val rawAmount = amountInput.trim().toDoubleOrNull()
        if (rawAmount == null || rawAmount <= 0.0) {
            errorMessage = if (isHindi) "कृपया मान्य राशि दर्ज करें (> 0)।" else "Enter an amount greater than 0."
            return
        }
        if (ExpenseAnalyticsEngine.parseLocalDateOrNull(date) == null) {
            errorMessage = if (isHindi) "कृपया YYYY-MM-DD प्रारूप में तिथि लिखें।" else "Enter a valid date (YYYY-MM-DD)."
            return
        }
        if (txType == FintechTransactionType.TRANSFER && fromAccount.equals(toAccount, ignoreCase = true)) {
            errorMessage = if (isHindi) "स्रोत और गंतव्य खाता अलग होना चाहिए।" else "From and To accounts must be different."
            return
        }

        val amountInr = (rawAmount * activeCurrency.inrRate).coerceIn(0.0, 10_000_000.0)
        val vehicle = selectedVehicleId?.let { vid -> vehicles.firstOrNull { it.id == vid } }
        val resolvedTitle = description.trim().ifBlank {
            when (txType) {
                FintechTransactionType.TRANSFER -> "$fromAccount → $toAccount Transfer"
                FintechTransactionType.INCOME -> "${activeCategorySpec.labelEn} Income"
                FintechTransactionType.EXPENSE -> activeCategorySpec.labelEn
            }
        }
        val resolvedCategory = when (txType) {
            FintechTransactionType.TRANSFER -> "Transfer"
            else -> selectedCategory.ifBlank { activeCategorySpec.id }
        }

        val payload = ExpenseEntity(
            id = initialExpense?.id ?: "",
            userId = initialExpense?.userId ?: "",
            vehicleId = vehicle?.id ?: "",
            title = resolvedTitle,
            category = resolvedCategory,
            amountInr = kotlin.math.round(amountInr).toLong(),
            exactAmountInr = amountInr,
            date = date.trim(),
            vehicleName = vehicle?.let {
                if (it.registrationNumber.isNotBlank()) "${it.name} (${it.registrationNumber})" else it.name
            } ?: "Personal",
            vendor = if (txType == FintechTransactionType.TRANSFER) toAccount else fromAccount,
            invoiceNumber = initialExpense?.invoiceNumber ?: "",
            receiptUri = receiptUri,
            paymentMethod = fromAccount,
            transactionType = txType.id,
            currencyCode = activeCurrency.code,
            tags = selectedTags,
            accountName = fromAccount,
            toAccountName = if (txType == FintechTransactionType.TRANSFER) toAccount else "",
            notes = notes.trim()
        )
        onSave(payload)
    }

    Surface(
        color = fc.canvas,
        modifier = Modifier
            .fillMaxSize()
            .clipToBounds()
            .testTag("spendee_add_transaction_sheet")
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .clipToBounds()
        ) {
            val isCompactHeight = maxHeight < 560.dp
            val isNarrowWidth = maxWidth < 360.dp
            val horizontalPad = if (isNarrowWidth) 10.dp else 14.dp
            val amountFontSize = when {
                isCompactHeight && amountInput.length >= 8 -> 24.sp
                isCompactHeight -> 28.sp
                amountInput.length >= 10 -> 26.sp
                amountInput.length >= 7 -> 32.sp
                else -> 36.sp
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .clipToBounds()
            ) {
                // 1. Fixed, Aligned Full-Width Top Header
                Surface(
                    color = fc.card,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tx_top_header")
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 6.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("add_tx_close_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Close add transaction",
                                    tint = fc.inkPrimary
                                )
                            }

                            Text(
                                text = if (initialExpense != null) {
                                    if (isHindi) "लेन-देन संपादित करें" else "Edit Transaction"
                                } else {
                                    when (txType) {
                                        FintechTransactionType.EXPENSE -> if (isHindi) "खर्च जोड़ें" else "Add Expense"
                                        FintechTransactionType.INCOME -> if (isHindi) "आय जोड़ें" else "Add Income"
                                        FintechTransactionType.TRANSFER -> if (isHindi) "ट्रांसफर जोड़ें" else "Add Transfer"
                                    }
                                },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = fc.inkPrimary,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(horizontal = 4.dp)
                            )

                            Surface(
                                color = fc.emeraldSoft,
                                shape = RoundedCornerShape(999.dp),
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .clip(RoundedCornerShape(999.dp))
                                    .clickable(onClick = onSwitchToFuelLog)
                                    .testTag("switch_to_fuel_log_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.LocalGasStation,
                                        contentDescription = null,
                                        tint = fc.emerald,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (isHindi) "ईंधन" else "Fuel Log",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = fc.emerald,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = fc.border)
                    }
                }

                // 2. Main Content Area (Full available width; updates in-place on tab change with zero layout shift)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .clipToBounds()
                ) {
                    Crossfade(
                        targetState = txType,
                        animationSpec = tween(durationMillis = 140),
                        label = "tx_main_content_crossfade"
                    ) { activeType ->
                        val activeScrollState = when (activeType) {
                            FintechTransactionType.EXPENSE -> expenseScroll
                            FintechTransactionType.INCOME -> incomeScroll
                            FintechTransactionType.TRANSFER -> transferScroll
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(activeScrollState)
                                .padding(
                                    horizontal = horizontalPad,
                                    vertical = if (isCompactHeight) 8.dp else 12.dp
                                ),
                            verticalArrangement = Arrangement.spacedBy(if (isCompactHeight) 10.dp else 12.dp)
                        ) {
                            if (errorMessage != null) {
                                Surface(
                                    color = fc.coralSoft,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = errorMessage!!,
                                        color = fc.coral,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }

                            // 3. Centered & Responsive Transaction Amount Card (fixed left/right anchors so typing never shifts)
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = fc.card),
                                border = BorderStroke(1.dp, fc.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            horizontal = if (isNarrowWidth) 10.dp else 14.dp,
                                            vertical = if (isCompactHeight) 10.dp else 14.dp
                                        ),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FintechCategoryIconBadge(
                                        spec = activeCategorySpec,
                                        containerSize = if (isCompactHeight) 40.dp else 46.dp,
                                        iconSize = if (isCompactHeight) 20.dp else 23.dp,
                                        isTransfer = activeType == FintechTransactionType.TRANSFER
                                    )

                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Text(
                                            text = activeCurrency.symbol,
                                            fontSize = if (isCompactHeight) 22.sp else 26.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = typeAccentColor
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        BasicTextField(
                                            value = amountInput,
                                            onValueChange = { next ->
                                                val filtered = next.filter { it.isDigit() || it == '.' }
                                                if (filtered.count { it == '.' } <= 1) {
                                                    amountInput = filtered
                                                    errorMessage = null
                                                }
                                            },
                                            singleLine = true,
                                            keyboardOptions = KeyboardOptions(
                                                keyboardType = KeyboardType.Decimal,
                                                imeAction = ImeAction.Done
                                            ),
                                            keyboardActions = KeyboardActions(
                                                onDone = { submitTransaction() }
                                            ),
                                            cursorBrush = SolidColor(typeAccentColor),
                                            textStyle = TextStyle(
                                                fontSize = amountFontSize,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = typeAccentColor,
                                                textAlign = TextAlign.Start
                                            ),
                                            decorationBox = { innerTextField ->
                                                Box(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    contentAlignment = Alignment.CenterStart
                                                ) {
                                                    if (amountInput.isEmpty()) {
                                                        Text(
                                                            text = "0",
                                                            fontSize = amountFontSize,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = typeAccentColor.copy(alpha = 0.4f)
                                                        )
                                                    }
                                                    innerTextField()
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("tx_amount_input")
                                        )
                                    }

                                    Box {
                                        Surface(
                                            color = fc.cardSubtle,
                                            shape = RoundedCornerShape(999.dp),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(999.dp))
                                                .clickable { showCurrencyMenu = true }
                                                .testTag("tx_currency_selector")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = activeCurrency.code,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = fc.inkPrimary,
                                                    maxLines = 1,
                                                    softWrap = false
                                                )
                                                Icon(
                                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                                    contentDescription = "Select currency",
                                                    tint = fc.inkSecondary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        DropdownMenu(
                                            expanded = showCurrencyMenu,
                                            onDismissRequest = { showCurrencyMenu = false }
                                        ) {
                                            FintechCurrencyOption.entries.forEach { opt ->
                                                DropdownMenuItem(
                                                    text = { Text("${opt.code} • ${opt.label}") },
                                                    onClick = {
                                                        currencyCode = opt.code
                                                        showCurrencyMenu = false
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            // Note & Quick Tags (Wrapping FlowRow -> Zero horizontal scrolling)
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = fc.card),
                                border = BorderStroke(1.dp, fc.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    BasicTextField(
                                        value = description,
                                        onValueChange = { description = it },
                                        cursorBrush = SolidColor(fc.emerald),
                                        textStyle = TextStyle(
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = fc.inkPrimary
                                        ),
                                        decorationBox = { inner ->
                                            Box(modifier = Modifier.fillMaxWidth()) {
                                                if (description.isEmpty()) {
                                                    Text(
                                                        text = if (isHindi) "अपने लेन-देन का विवरण लिखें…" else "Describe your transaction",
                                                        color = fc.inkSecondary,
                                                        fontSize = 15.sp
                                                    )
                                                }
                                                inner()
                                            }
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 34.dp)
                                            .testTag("tx_description_input")
                                    )

                                    HorizontalDivider(color = fc.border)

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Label,
                                            contentDescription = "Quick tags",
                                            tint = fc.inkSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isHindi) "त्वरित टैग" else "Quick Tags",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = fc.inkSecondary,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    FlowRow(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        FintechCategoryCatalog.quickTags.forEach { tag ->
                                            val isPicked = selectedTags.contains(tag)
                                            Surface(
                                                color = if (isPicked) fc.emeraldSoft else fc.cardSubtle,
                                                shape = RoundedCornerShape(999.dp),
                                                border = BorderStroke(1.dp, if (isPicked) fc.emerald else Color.Transparent),
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(999.dp))
                                                    .clickable {
                                                        selectedTags = if (isPicked) {
                                                            selectedTags - tag
                                                        } else {
                                                            (selectedTags + tag).take(6)
                                                        }
                                                    }
                                            ) {
                                                Text(
                                                    text = tag,
                                                    fontSize = 12.sp,
                                                    fontWeight = if (isPicked) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isPicked) fc.emerald else fc.inkPrimary,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (receiptUri.isNotBlank()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            AsyncImage(
                                                model = Uri.parse(receiptUri),
                                                contentDescription = "Attached receipt preview",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier
                                                    .size(52.dp)
                                                    .clip(RoundedCornerShape(10.dp))
                                            )
                                            Text(
                                                text = if (isHindi) "रसीद फ़ोटो संलग्न है" else "Receipt photo attached",
                                                fontSize = 12.sp,
                                                color = fc.emerald,
                                                fontWeight = FontWeight.SemiBold,
                                                modifier = Modifier.weight(1f)
                                            )
                                            TextButton(onClick = { receiptUri = "" }) {
                                                Text(if (isHindi) "हटाएँ" else "Remove")
                                            }
                                        }
                                    }
                                }
                            }

                            // 4. Category Selection (Responsive Grid) OR Transfer Card
                            if (activeType == FintechTransactionType.TRANSFER) {
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = fc.card),
                                    border = BorderStroke(1.dp, fc.border),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("tx_transfer_card")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = if (isHindi) "खाते से खाते में ट्रांसफर" else "Transfer Between Accounts",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = fc.inkPrimary
                                        )
                                        Text(
                                            text = if (isHindi) "स्रोत खाता (From)" else "From Account",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = fc.inkSecondary
                                        )
                                        WalletAccountSelectorGrid(
                                            accounts = FintechCategoryCatalog.walletAccounts,
                                            selectedAccount = fromAccount,
                                            accentColor = fc.transferBlue,
                                            onSelect = { fromAccount = it }
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Surface(
                                                color = fc.transferSoft,
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .size(44.dp)
                                                    .clip(CircleShape)
                                                    .clickable {
                                                        val prev = fromAccount
                                                        fromAccount = toAccount
                                                        toAccount = prev
                                                    }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Rounded.SwapHoriz,
                                                        contentDescription = "Swap accounts",
                                                        tint = fc.transferBlue
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = if (isHindi) "गंतव्य खाता (To)" else "To Account",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = fc.inkSecondary
                                        )
                                        WalletAccountSelectorGrid(
                                            accounts = FintechCategoryCatalog.walletAccounts,
                                            selectedAccount = toAccount,
                                            accentColor = fc.transferBlue,
                                            onSelect = { toAccount = it }
                                        )
                                    }
                                }
                            } else {
                                Card(
                                    shape = RoundedCornerShape(18.dp),
                                    colors = CardDefaults.cardColors(containerColor = fc.card),
                                    border = BorderStroke(1.dp, fc.border),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Text(
                                            text = if (isHindi) "श्रेणी चुनें" else "Select category",
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = fc.inkPrimary
                                        )

                                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                            val categoryCols = when {
                                                maxWidth >= 560.dp -> 5
                                                maxWidth < 310.dp -> 3
                                                else -> 4
                                            }
                                            val rows = remember(categoryGrid, categoryCols) {
                                                val withAdd = categoryGrid + listOf<FintechCategorySpec?>(null)
                                                withAdd.chunked(categoryCols)
                                            }

                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                rows.forEach { rowItems ->
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        rowItems.forEach { item ->
                                                            if (item == null) {
                                                                Column(
                                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .clip(RoundedCornerShape(12.dp))
                                                                        .clickable { showCustomCatDialog = true }
                                                                        .padding(vertical = 4.dp, horizontal = 2.dp)
                                                                        .testTag("add_custom_category_button")
                                                                ) {
                                                                    Box(
                                                                        modifier = Modifier
                                                                            .size(46.dp)
                                                                            .clip(CircleShape)
                                                                            .background(fc.cardSubtle),
                                                                        contentAlignment = Alignment.Center
                                                                    ) {
                                                                        Icon(
                                                                            imageVector = Icons.Rounded.Add,
                                                                            contentDescription = "Add custom category",
                                                                            tint = fc.inkPrimary
                                                                        )
                                                                    }
                                                                    Text(
                                                                        text = if (isHindi) "कस्टम" else "Custom",
                                                                        fontSize = 11.sp,
                                                                        fontWeight = FontWeight.Medium,
                                                                        color = fc.inkSecondary,
                                                                        maxLines = 1,
                                                                        softWrap = false,
                                                                        overflow = TextOverflow.Ellipsis,
                                                                        textAlign = TextAlign.Center
                                                                    )
                                                                }
                                                            } else {
                                                                val isSelected = selectedCategory.equals(item.id, ignoreCase = true) ||
                                                                    selectedCategory.equals(item.labelEn, ignoreCase = true)
                                                                Column(
                                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                                    verticalArrangement = Arrangement.spacedBy(5.dp),
                                                                    modifier = Modifier
                                                                        .weight(1f)
                                                                        .clip(RoundedCornerShape(12.dp))
                                                                        .clickable { selectedCategory = item.id }
                                                                        .padding(vertical = 4.dp, horizontal = 2.dp)
                                                                        .testTag("tx_category_${item.id.replace(" ", "_")}")
                                                                ) {
                                                                    FintechCategoryIconBadge(
                                                                        spec = item,
                                                                        containerSize = 46.dp,
                                                                        iconSize = 21.dp,
                                                                        isSelected = isSelected
                                                                    )
                                                                    Text(
                                                                        text = if (isHindi) item.labelHi else item.labelEn,
                                                                        fontSize = 11.sp,
                                                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                                                        color = if (isSelected) fc.inkPrimary else fc.inkSecondary,
                                                                        maxLines = 1,
                                                                        softWrap = false,
                                                                        overflow = TextOverflow.Ellipsis,
                                                                        textAlign = TextAlign.Center
                                                                    )
                                                                }
                                                            }
                                                        }
                                                        repeat(categoryCols - rowItems.size) {
                                                            Spacer(modifier = Modifier.weight(1f))
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            // Account, Vehicle & Date Card (Non-scrolling responsive rows)
                            Card(
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = fc.card),
                                border = BorderStroke(1.dp, fc.border),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (activeType != FintechTransactionType.TRANSFER) {
                                        Text(
                                            text = if (isHindi) "भुगतान खाता" else "Account",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = fc.inkSecondary
                                        )
                                        WalletAccountSelectorGrid(
                                            accounts = FintechCategoryCatalog.walletAccounts,
                                            selectedAccount = fromAccount,
                                            accentColor = typeAccentColor,
                                            onSelect = { fromAccount = it }
                                        )
                                    }

                                    if (vehicles.isNotEmpty()) {
                                        Text(
                                            text = if (isHindi) "वाहन जोड़ें (वैकल्पिक)" else "Link Vehicle (Optional)",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = fc.inkSecondary
                                        )
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            FilterChip(
                                                selected = selectedVehicleId == null,
                                                onClick = { selectedVehicleId = null },
                                                label = { Text(if (isHindi) "व्यक्तिगत / सामान्य" else "Personal / None") }
                                            )
                                            vehicles.forEach { v ->
                                                FilterChip(
                                                    selected = selectedVehicleId == v.id,
                                                    onClick = { selectedVehicleId = v.id },
                                                    leadingIcon = {
                                                        Icon(Icons.Rounded.DirectionsCar, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    },
                                                    label = { Text(v.name, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                                                )
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = date,
                                        onValueChange = { date = it },
                                        label = { Text(if (isHindi) "तिथि (YYYY-MM-DD)" else "Date (YYYY-MM-DD)") },
                                        singleLine = true,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                    }
                }

                // 5. Fixed Bottom Action + 3-Tab Bottom Navigation (खर्च | आय | ट्रांसफर)
                Surface(
                    color = fc.card,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clipToBounds()
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HorizontalDivider(color = fc.border)

                        // Save Button + Quick Receipt Attachment Row
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = horizontalPad, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                color = fc.cardSubtle,
                                shape = CircleShape,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable {
                                        receiptPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    }
                                    .testTag("tx_attach_receipt_button")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.ReceiptLong,
                                        contentDescription = "Attach receipt photo",
                                        tint = if (receiptUri.isNotBlank()) fc.emerald else fc.inkPrimary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            Button(
                                onClick = { submitTransaction() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = fc.emerald,
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(14.dp),
                                contentPadding = PaddingValues(vertical = 12.dp, horizontal = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("save_tx_button")
                            ) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (initialExpense != null) {
                                        if (isHindi) "परिवर्तन सहेजें" else "Save Changes"
                                    } else {
                                        if (isHindi) "लेन-देन सहेजें" else "Save Transaction"
                                    },
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        HorizontalDivider(color = fc.border.copy(alpha = 0.7f))

                        // Fixed 3-Equal-Width Bottom Navigation: खर्च (Expense) | आय (Income) | ट्रांसफर (Transfer)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .padding(horizontal = 8.dp, vertical = 6.dp)
                                .clipToBounds()
                                .testTag("tx_bottom_nav_bar"),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val waterIndication = LocalIndication.current
                            listOf(
                                FintechTransactionType.EXPENSE,
                                FintechTransactionType.INCOME,
                                FintechTransactionType.TRANSFER
                            ).forEach { segType ->
                                val isSelected = txType == segType
                                val segColor = when (segType) {
                                    FintechTransactionType.EXPENSE -> fc.coral
                                    FintechTransactionType.INCOME -> fc.emerald
                                    FintechTransactionType.TRANSFER -> fc.transferBlue
                                }
                                val segSoft = when (segType) {
                                    FintechTransactionType.EXPENSE -> fc.coralSoft
                                    FintechTransactionType.INCOME -> fc.emeraldSoft
                                    FintechTransactionType.TRANSFER -> fc.transferSoft
                                }
                                val segIcon = when (segType) {
                                    FintechTransactionType.EXPENSE -> Icons.Rounded.ArrowUpward
                                    FintechTransactionType.INCOME -> Icons.Rounded.ArrowDownward
                                    FintechTransactionType.TRANSFER -> Icons.Rounded.SwapHoriz
                                }

                                Surface(
                                    color = if (isSelected) segSoft else fc.cardSubtle,
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(
                                        width = 1.2.dp,
                                        color = if (isSelected) segColor else Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(14.dp))
                                        .selectable(
                                            selected = isSelected,
                                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                                            indication = waterIndication,
                                            role = Role.Tab,
                                            onClick = {
                                                errorMessage = null
                                                txType = segType
                                                if (segType == FintechTransactionType.INCOME &&
                                                    FintechCategoryCatalog.incomeCategories.none {
                                                        it.id.equals(selectedCategory, ignoreCase = true)
                                                    }
                                                ) {
                                                    selectedCategory = FintechCategoryCatalog.incomeCategories.first().id
                                                } else if (segType == FintechTransactionType.EXPENSE &&
                                                    FintechCategoryCatalog.expenseCategories.none {
                                                        it.id.equals(selectedCategory, ignoreCase = true)
                                                    } &&
                                                    customCategories.none { it.equals(selectedCategory, ignoreCase = true) }
                                                ) {
                                                    selectedCategory = FintechCategoryCatalog.expenseCategories.first().id
                                                }
                                            }
                                        )
                                        .testTag("tx_type_${segType.id}")
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(horizontal = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = segIcon,
                                            contentDescription = null,
                                            tint = if (isSelected) segColor else fc.inkSecondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isHindi) segType.labelHi else segType.labelEn,
                                            fontSize = if (isNarrowWidth) 11.5.sp else 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) segColor else fc.inkSecondary,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomCatDialog) {
        AlertDialog(
            onDismissRequest = { showCustomCatDialog = false },
            title = { Text(if (isHindi) "नई कस्टम श्रेणी जोड़ें" else "Add Custom Category") },
            text = {
                OutlinedTextField(
                    value = customCatDraft,
                    onValueChange = { customCatDraft = it },
                    label = { Text(if (isHindi) "श्रेणी का नाम" else "Category Name") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_category_input")
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = customCatDraft.trim()
                        if (trimmed.isNotBlank()) {
                            onAddCustomCategory(trimmed)
                            selectedCategory = trimmed
                        }
                        customCatDraft = ""
                        showCustomCatDialog = false
                    },
                    modifier = Modifier.testTag("save_custom_category_button")
                ) {
                    Text(if (isHindi) "जोड़ें" else "Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomCatDialog = false }) {
                    Text(if (isHindi) "रद्द करें" else "Cancel")
                }
            }
        )
    }
}

@Composable
private fun WalletAccountSelectorGrid(
    accounts: List<String>,
    selectedAccount: String,
    accentColor: Color,
    onSelect: (String) -> Unit
) {
    val fc = rememberFintechColors()
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        accounts.forEach { acct ->
            val selected = selectedAccount.equals(acct, ignoreCase = true)
            Surface(
                color = if (selected) accentColor.copy(alpha = 0.14f) else fc.cardSubtle,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = 1.2.dp,
                    color = if (selected) accentColor else fc.border
                ),
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onSelect(acct) }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 9.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = acct,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) accentColor else fc.inkPrimary,
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
