package com.example.ui.billing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.domain.AppLanguage
import com.example.domain.BillingCalculator
import com.example.domain.DecryptedInvoice
import com.example.ui.billing.LocalizedStrings
import com.example.ui.billing.formatLocalizedCurrency
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CollectDueDialog(
    invoice: DecryptedInvoice,
    language: AppLanguage,
    strings: LocalizedStrings,
    onConfirmCollect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = LocalSonaliColors.current
    var amountText by remember(invoice.id) {
        mutableStateOf(BillingCalculator.formatAmountPlain(invoice.dueCents))
    }
    val customerName = invoice.customer.name.ifBlank { strings.walkInCustomerDefault }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
                .testTag("collect_due_dialog"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = strings.collectDueTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )

            Text(
                text = "$customerName • ${invoice.invoiceNumber}",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = extendedColors.mutedLabel,
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extendedColors.badgeDueBg.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, extendedColors.badgeDueText.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.dueLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = formatLocalizedCurrency(invoice.dueCents, language),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = extendedColors.badgeDueText,
                    )
                }
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = filterDecimalCurrency(it) },
                label = { Text(strings.collectDueAmountLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extendedColors.inputWellBg,
                    unfocusedContainerColor = extendedColors.inputWellBg,
                    focusedBorderColor = extendedColors.priceHighlight,
                    unfocusedBorderColor = extendedColors.cardBorder,
                ),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("collect_due_amount_input"),
            )

            TextButton(
                onClick = { amountText = BillingCalculator.formatAmountPlain(invoice.dueCents) },
                modifier = Modifier.testTag("full_due_chip"),
            ) {
                Text(
                    text = "${strings.fullDueChip}: ${formatLocalizedCurrency(invoice.dueCents, language)}",
                    color = extendedColors.priceHighlight,
                    fontWeight = FontWeight.Bold,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text(strings.cancel, color = MaterialTheme.colorScheme.onSurface)
                }

                Button(
                    onClick = { onConfirmCollect(amountText) },
                    enabled = BillingCalculator.parseTakaToCents(amountText) > 0L,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extendedColors.brightAddBg,
                        contentColor = extendedColors.brightAddText,
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("confirm_collect_due_btn"),
                ) {
                    Text(strings.confirmCollectDue, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReturnInvoiceDialog(
    invoice: DecryptedInvoice,
    language: AppLanguage,
    strings: LocalizedStrings,
    onConfirmReturn: (Map<Int, Int>) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = LocalSonaliColors.current
    val returnedByIndex = remember(invoice.id) {
        mutableStateMapOf<Int, Int>().apply {
            invoice.items.forEachIndexed { idx, _ -> put(idx, 0) }
        }
    }

    val remainingItems = invoice.items.mapIndexedNotNull { idx, item ->
        val ret = (returnedByIndex[idx] ?: 0).coerceIn(0, item.quantity)
        val rem = (item.quantity - ret).coerceAtLeast(0)
        if (rem > 0) item.copy(quantity = rem) else null
    }
    val newSubtotal = BillingCalculator.calculateSubtotalCents(remainingItems)
    val newDiscount = if (newSubtotal <= 0L) {
        0L
    } else if (invoice.subtotalCents > 0L && invoice.discountCents > 0L) {
        java.math.BigDecimal(invoice.discountCents)
            .multiply(java.math.BigDecimal(newSubtotal))
            .divide(java.math.BigDecimal(invoice.subtotalCents), 0, java.math.RoundingMode.HALF_UP)
            .toLong()
            .coerceIn(0L, newSubtotal)
    } else {
        0L
    }
    val newTotalNet = (newSubtotal - newDiscount).coerceAtLeast(0L)
    val returnDeduction = (invoice.totalNetCents - newTotalNet).coerceAtLeast(0L)
    val hasAnyReturn = returnedByIndex.values.any { it > 0 }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
                .testTag("return_invoice_dialog"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.returnInvoiceTitle,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    onClick = {
                        invoice.items.forEachIndexed { idx, item ->
                            returnedByIndex[idx] = item.quantity
                        }
                    },
                    modifier = Modifier.testTag("full_return_btn"),
                ) {
                    Text(
                        text = strings.fullReturnAction,
                        color = extendedColors.warningAccent,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                itemsIndexed(invoice.items) { idx, item ->
                    val retQty = (returnedByIndex[idx] ?: 0).coerceIn(0, item.quantity)
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = extendedColors.inputWellBg,
                        border = BorderStroke(1.dp, extendedColors.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${item.name} (${item.formattedPower})",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${strings.totalLabel}: ${formatLocalizedInt(item.quantity, language)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extendedColors.mutedLabel,
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = extendedColors.stepperButtonBg,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(enabled = retQty > 0) {
                                            returnedByIndex[idx] = (retQty - 1).coerceAtLeast(0)
                                        }
                                        .testTag("return_qty_minus_$idx"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Remove,
                                            contentDescription = strings.removeItem,
                                            tint = extendedColors.stepperButtonContent,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                                Text(
                                    text = formatLocalizedInt(retQty, language),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = NumericMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    modifier = Modifier.testTag("return_qty_val_$idx"),
                                )
                                Surface(
                                    shape = CircleShape,
                                    color = extendedColors.stepperButtonBg,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(enabled = retQty < item.quantity) {
                                            returnedByIndex[idx] = (retQty + 1).coerceAtMost(item.quantity)
                                        }
                                        .testTag("return_qty_plus_$idx"),
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Add,
                                            contentDescription = strings.addProductCd,
                                            tint = extendedColors.stepperButtonContent,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = extendedColors.cardBorder)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(strings.returnDeductionLabel, style = MaterialTheme.typography.bodySmall, color = extendedColors.mutedLabel)
                Text(
                    text = "-${formatLocalizedCurrency(returnDeduction, language)}",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = NumericMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = extendedColors.warningAccent,
                    modifier = Modifier.testTag("return_deduction_text"),
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(strings.newBillTotalLabel, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold))
                Text(
                    text = formatLocalizedCurrency(newTotalNet, language),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = NumericMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = extendedColors.priceHighlight,
                    modifier = Modifier.testTag("return_adjusted_total_text"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                ) {
                    Text(strings.cancel, color = MaterialTheme.colorScheme.onSurface)
                }

                Button(
                    onClick = { onConfirmReturn(returnedByIndex.toMap()) },
                    enabled = hasAnyReturn,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extendedColors.warningAccent,
                        contentColor = Color.Black,
                    ),
                    modifier = Modifier
                        .weight(1.4f)
                        .height(50.dp)
                        .testTag("confirm_return_btn"),
                ) {
                    Text(strings.confirmReturnAction, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
