package com.example.ui.billing.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AppLanguage
import com.example.domain.BillMode
import com.example.domain.BillSettlement
import com.example.domain.CustomerInfo
import com.example.domain.CustomerType
import com.example.domain.DiscountMode
import com.example.domain.ThermalPaperWidth
import com.example.ui.billing.LocalizedStrings
import com.example.ui.billing.formatLocalizedCurrency
import com.example.ui.billing.localizeDigits
import com.example.ui.billing.normalizeAsciiDigits
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FinishBillBottomSheet(
    customer: CustomerInfo,
    customerType: CustomerType,
    discountMode: DiscountMode,
    discountInputText: String,
    cashTenderedText: String,
    billMode: BillMode,
    previewCashBillNumber: String,
    settlement: BillSettlement,
    thermalPaperWidth: ThermalPaperWidth,
    language: AppLanguage,
    strings: LocalizedStrings,
    onBillModeChange: (BillMode) -> Unit,
    onCustomerNameChange: (String) -> Unit,
    onCustomerMobileChange: (String) -> Unit,
    onCustomerTypeChange: (CustomerType) -> Unit,
    onDiscountModeChange: (DiscountMode) -> Unit,
    onDiscountInputChange: (String) -> Unit,
    onCashTenderedChange: (String) -> Unit,
    onAddQuickCash: (Long) -> Unit,
    onSetExactCash: () -> Unit,
    onThermalPaperWidthChange: (ThermalPaperWidth) -> Unit,
    onCallCustomer: () -> Unit,
    onWhatsAppBill: () -> Unit,
    onSmsBill: () -> Unit,
    onPrintBill: () -> Unit,
    onSaveDraft: () -> Unit,
    onSaveBill: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = LocalSonaliColors.current
    val focusManager = LocalFocusManager.current
    var showCustomerError by remember { mutableStateOf(false) }
    var showCashFullError by remember { mutableStateOf(false) }
    val hasPartialCashInCashMode =
        billMode == BillMode.CASH && cashTenderedText.isNotBlank() && settlement.dueCents > 0L

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = extendedColors.inputWellBg,
        unfocusedContainerColor = extendedColors.inputWellBg,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = extendedColors.cardBorder,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = extendedColors.mutedLabel,
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.finishSheetTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = billMode == BillMode.CASH,
                    onClick = {
                        showCustomerError = false
                        showCashFullError = false
                        onBillModeChange(BillMode.CASH)
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("bill_mode_cash"),
                ) {
                    Text(
                        text = strings.billModeCash,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                SegmentedButton(
                    selected = billMode == BillMode.CREDIT,
                    onClick = {
                        showCustomerError = false
                        showCashFullError = false
                        onBillModeChange(BillMode.CREDIT)
                    },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("bill_mode_credit"),
                ) {
                    Text(
                        text = strings.billModeCredit,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (billMode == BillMode.CASH) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = extendedColors.badgePositiveBg.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, extendedColors.badgePositiveText.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cash_bill_number_badge"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = strings.cashBillNumberLabel,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = extendedColors.badgePositiveText,
                            )
                            Text(
                                text = strings.cashBillLockedHint,
                                style = MaterialTheme.typography.labelSmall,
                                color = extendedColors.mutedLabel,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, extendedColors.badgePositiveText.copy(alpha = 0.4f)),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = strings.cashLockedBadge,
                                    tint = extendedColors.badgePositiveText,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = previewCashBillNumber.ifBlank { "CB-AUTO" },
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = NumericMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = extendedColors.badgePositiveText,
                                )
                            }
                        }
                    }
                }
            } else {
                Text(
                    text = strings.creditCustomerFieldsHint,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = extendedColors.mutedLabel,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    OutlinedTextField(
                        value = customer.name,
                        onValueChange = {
                            if (showCustomerError) showCustomerError = false
                            onCustomerNameChange(it)
                        },
                        label = { Text("${strings.customerNameLabel} *") },
                        placeholder = { Text(strings.walkInCustomerDefault) },
                        isError = showCustomerError && customer.name.trim().isEmpty(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Words,
                            imeAction = ImeAction.Next,
                        ),
                        modifier = Modifier
                            .weight(1.1f)
                            .testTag("finish_customer_name_input"),
                    )
                    OutlinedTextField(
                        value = customer.mobile,
                        onValueChange = {
                            if (showCustomerError) showCustomerError = false
                            onCustomerMobileChange(normalizeAsciiDigits(it))
                        },
                        label = { Text("${strings.customerMobileLabel} *") },
                        isError = showCustomerError && customer.mobile.trim().isEmpty(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = fieldColors,
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Phone,
                            imeAction = ImeAction.Next,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("finish_customer_mobile_input"),
                    )
                }

                AnimatedVisibility(visible = showCustomerError) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extendedColors.badgeDueBg,
                        border = BorderStroke(1.dp, extendedColors.badgeDueText.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("finish_customer_error"),
                    ) {
                        Text(
                            text = strings.customerMandatoryError,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = extendedColors.badgeDueText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.customerTypeLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = extendedColors.mutedLabel,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    ChoicePill(
                        label = strings.paikariWholesale,
                        selected = customerType == CustomerType.PAIKARI,
                        onClick = { onCustomerTypeChange(CustomerType.PAIKARI) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("customer_type_paikari"),
                    )
                    ChoicePill(
                        label = strings.regularKhuchra,
                        selected = customerType == CustomerType.REGULAR,
                        onClick = { onCustomerTypeChange(CustomerType.REGULAR) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("customer_type_regular"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedTextField(
                    value = localizeDigits(discountInputText, language),
                    onValueChange = { onDiscountInputChange(normalizeAsciiDigits(it)) },
                    label = { Text(strings.discountInputLabel) },
                    suffix = {
                        Text(
                            text = if (discountMode == DiscountMode.PERCENTAGE) strings.percentSymbol else strings.amountSymbol,
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = extendedColors.priceHighlight,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = if (discountMode == DiscountMode.PERCENTAGE) KeyboardType.Number else KeyboardType.Decimal,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("bill_discount_input"),
                )

                if (customerType == CustomerType.PAIKARI) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = extendedColors.inputWellBg,
                        border = BorderStroke(1.dp, extendedColors.cardBorder),
                    ) {
                        Row(modifier = Modifier.padding(4.dp)) {
                            ChoicePill(
                                label = "%",
                                selected = discountMode == DiscountMode.PERCENTAGE,
                                onClick = { onDiscountModeChange(DiscountMode.PERCENTAGE) },
                                modifier = Modifier.testTag("discount_mode_percent"),
                            )
                            ChoicePill(
                                label = "৳",
                                selected = discountMode == DiscountMode.AMOUNT,
                                onClick = { onDiscountModeChange(DiscountMode.AMOUNT) },
                                modifier = Modifier.testTag("discount_mode_amount"),
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = strings.quickDiscountLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = extendedColors.mutedLabel,
                )
                val presets = if (discountMode == DiscountMode.PERCENTAGE) {
                    listOf(
                        "0" to localizeDigits("0%", language),
                        "5" to localizeDigits("5%", language),
                        "10" to localizeDigits("10%", language),
                        "12" to localizeDigits("12%", language),
                    )
                } else {
                    listOf(
                        "0" to localizeDigits("৳0", language),
                        "10" to localizeDigits("৳10", language),
                        "20" to localizeDigits("৳20", language),
                        "50" to localizeDigits("৳50", language),
                    )
                }
                presets.forEach { (value, label) ->
                    ChoicePill(
                        label = label,
                        selected = discountInputText == value,
                        onClick = { onDiscountInputChange(value) },
                        modifier = Modifier.testTag("quick_discount_preset_$value"),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = extendedColors.inputWellBg,
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    SummaryAmountRow(
                        label = strings.subtotalLabel,
                        amountText = formatLocalizedCurrency(settlement.subtotalCents, language),
                        valueColor = extendedColors.mutedLabel,
                        testTag = "settlement_subtotal_text",
                    )
                    SummaryAmountRow(
                        label = strings.discountLabel,
                        amountText = "-${formatLocalizedCurrency(settlement.discountCents, language)}",
                        valueColor = extendedColors.warningAccent,
                        testTag = "settlement_discount_text",
                    )
                    HorizontalDivider(color = extendedColors.cardBorder)
                    SummaryAmountRow(
                        label = strings.totalLabel,
                        amountText = formatLocalizedCurrency(settlement.finalTotalCents, language),
                        valueColor = extendedColors.priceHighlight,
                        isLarge = true,
                        testTag = "settlement_total_text",
                    )
                    SummaryAmountRow(
                        label = strings.dueLabel,
                        amountText = formatLocalizedCurrency(settlement.dueCents, language),
                        valueColor = if (settlement.dueCents > 0L) extendedColors.badgeDueText else extendedColors.mutedLabel,
                        testTag = "settlement_due_text",
                    )
                    SummaryAmountRow(
                        label = strings.returnLabel,
                        amountText = formatLocalizedCurrency(settlement.returnCents, language),
                        valueColor = if (settlement.returnCents > 0L) extendedColors.badgePositiveText else extendedColors.mutedLabel,
                        testTag = "settlement_return_text",
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedTextField(
                    value = localizeDigits(cashTenderedText, language),
                    onValueChange = {
                        showCashFullError = false
                        onCashTenderedChange(normalizeAsciiDigits(it))
                    },
                    label = { Text(strings.cashReceivedLabel) },
                    placeholder = if (billMode == BillMode.CASH) {
                        { Text(formatLocalizedCurrency(settlement.finalTotalCents, language)) }
                    } else {
                        null
                    },
                    prefix = {
                        Text(
                            text = "৳ ",
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            color = extendedColors.priceHighlight,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(
                        onDone = { focusManager.clearFocus() },
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("cash_tendered_input"),
                )

                TextButton(
                    onClick = {
                        showCashFullError = false
                        onSetExactCash()
                    },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("exact_cash_button"),
                ) {
                    Text(
                        text = strings.exactCash,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.priceHighlight,
                    )
                }
            }

            AnimatedVisibility(visible = showCashFullError || hasPartialCashInCashMode) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extendedColors.badgeDueBg,
                    border = BorderStroke(1.dp, extendedColors.badgeDueText.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("cash_mode_full_payment_error"),
                ) {
                    Text(
                        text = strings.cashFullPaymentRequired,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = extendedColors.badgeDueText,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = strings.quickCashLabel,
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = extendedColors.mutedLabel,
                )
                listOf(
                    5_000L to localizeDigits("+৳50", language),
                    10_000L to localizeDigits("+৳100", language),
                    50_000L to localizeDigits("+৳500", language),
                ).forEach { (cents, label) ->
                    ChoicePill(
                        label = label,
                        selected = false,
                        onClick = {
                            showCashFullError = false
                            onAddQuickCash(cents)
                        },
                        modifier = Modifier.testTag("quick_cash_${cents / 100}"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = strings.thermalPaperWidthLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = extendedColors.mutedLabel,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                ChoicePill(
                    label = localizeDigits(strings.paperWidth80mm, language),
                    selected = thermalPaperWidth == ThermalPaperWidth.MM_80,
                    onClick = { onThermalPaperWidthChange(ThermalPaperWidth.MM_80) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("paper_width_80mm"),
                )
                ChoicePill(
                    label = localizeDigits(strings.paperWidth58mm, language),
                    selected = thermalPaperWidth == ThermalPaperWidth.MM_58,
                    onClick = { onThermalPaperWidthChange(ThermalPaperWidth.MM_58) },
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("paper_width_58mm"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                SheetActionTile(
                    icon = Icons.Rounded.Call,
                    label = strings.callAction,
                    onClick = onCallCustomer,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("finish_action_call"),
                )
                SheetActionTile(
                    icon = Icons.AutoMirrored.Rounded.Chat,
                    label = strings.whatsAppAction,
                    onClick = onWhatsAppBill,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("finish_action_whatsapp"),
                )
                SheetActionTile(
                    icon = Icons.AutoMirrored.Rounded.Send,
                    label = strings.smsAction,
                    onClick = onSmsBill,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("finish_action_sms"),
                )
                SheetActionTile(
                    icon = Icons.Rounded.Print,
                    label = strings.printAction,
                    onClick = onPrintBill,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("finish_action_print"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = {
                        focusManager.clearFocus()
                        onSaveDraft()
                    },
                    enabled = settlement.subtotalCents > 0L,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .height(54.dp)
                        .testTag("save_draft_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BookmarkAdd,
                        contentDescription = null,
                        tint = extendedColors.priceHighlight,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.saveDraft,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                }

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        if (billMode == BillMode.CASH) {
                            if (hasPartialCashInCashMode) {
                                showCashFullError = true
                            } else {
                                showCashFullError = false
                                onSaveBill()
                            }
                        } else {
                            val hasNameAndMobile = customer.name.trim().isNotEmpty() && customer.mobile.trim().isNotEmpty()
                            if (hasNameAndMobile) {
                                showCustomerError = false
                                onSaveBill()
                            } else {
                                showCustomerError = true
                            }
                        }
                    },
                    enabled = settlement.subtotalCents > 0L,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extendedColors.brightAddBg,
                        contentColor = extendedColors.brightAddText,
                        disabledContainerColor = extendedColors.brightAddDisabledBg,
                        disabledContentColor = extendedColors.mutedLabel,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(54.dp)
                        .testTag("save_bill_button"),
                ) {
                    Text(
                        text = if (billMode == BillMode.CASH) strings.saveCashBill else strings.saveCreditBill,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 17.sp,
                        ),
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun SheetActionTile(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = extendedColors.pillBackground,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = extendedColors.priceHighlight,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ChoicePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) extendedColors.stepperButtonBg else extendedColors.inputWellBg,
        border = BorderStroke(
            width = 1.dp,
            color = if (selected) extendedColors.priceHighlight else extendedColors.cardBorder,
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .semantics { this.selected = selected }
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                ),
                color = if (selected) extendedColors.selectedChipText else extendedColors.mutedLabel,
            )
        }
    }
}

@Composable
private fun SummaryAmountRow(
    label: String,
    amountText: String,
    valueColor: Color,
    testTag: String,
    isLarge: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = if (isLarge) {
                MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
            } else {
                MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold)
            },
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = amountText,
            style = if (isLarge) {
                MaterialTheme.typography.titleLarge.copy(
                    fontFamily = NumericMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 21.sp,
                )
            } else {
                MaterialTheme.typography.titleSmall.copy(
                    fontFamily = NumericMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                )
            },
            color = valueColor,
            modifier = Modifier.testTag(testTag),
        )
    }
}
