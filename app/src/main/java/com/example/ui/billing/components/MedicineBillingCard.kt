package com.example.ui.billing.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.AppLanguage
import com.example.domain.CartLineItem
import com.example.domain.MedicineForm
import com.example.domain.UnitMode
import com.example.ui.billing.LocalizedStrings
import com.example.ui.billing.formatLocalizedCurrency
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.billing.localizeDigits
import com.example.ui.billing.normalizeAsciiDigits
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily

@Composable
fun MedicineBillingCard(
    item: CartLineItem,
    language: AppLanguage,
    strings: LocalizedStrings,
    onUnitModeChange: (UnitMode) -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onQuantityTextChange: (String) -> Unit,
    onDiscountPercentChange: (String) -> Unit,
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val focusManager = LocalFocusManager.current
    var isQtyFocused by remember { mutableStateOf(false) }
    var isDiscountFocused by remember { mutableStateOf(false) }

    val initialQtyText = remember(item.medicineId, language) {
        formatLocalizedInt(item.quantity, language)
    }
    val initialDiscText = remember(item.medicineId, language) {
        formatLocalizedInt(item.discountPercent, language)
    }

    var qtyFieldValue by remember(item.medicineId) {
        mutableStateOf(
            TextFieldValue(
                text = initialQtyText,
                selection = TextRange(initialQtyText.length),
            ),
        )
    }
    var discountFieldValue by remember(item.medicineId) {
        mutableStateOf(
            TextFieldValue(
                text = initialDiscText,
                selection = TextRange(initialDiscText.length),
            ),
        )
    }

    LaunchedEffect(item.quantity, language) {
        val target = formatLocalizedInt(item.quantity, language)
        if (qtyFieldValue.text != target && !(isQtyFocused && qtyFieldValue.text.isEmpty() && item.quantity == 0)) {
            qtyFieldValue = TextFieldValue(
                text = target,
                selection = if (isQtyFocused) TextRange(0, target.length) else TextRange(target.length),
            )
        }
    }

    LaunchedEffect(item.discountPercent, language) {
        val target = formatLocalizedInt(item.discountPercent, language)
        if (discountFieldValue.text != target && !(isDiscountFocused && discountFieldValue.text.isEmpty() && item.discountPercent == 0)) {
            discountFieldValue = TextFieldValue(
                text = target,
                selection = if (isDiscountFocused) TextRange(0, target.length) else TextRange(target.length),
            )
        }
    }

    LaunchedEffect(isQtyFocused) {
        if (isQtyFocused) {
            val currentText = qtyFieldValue.text.ifEmpty { formatLocalizedInt(item.quantity, language) }
            qtyFieldValue = TextFieldValue(
                text = currentText,
                selection = TextRange(0, currentText.length),
            )
        } else if (qtyFieldValue.text.isEmpty()) {
            val resetText = formatLocalizedInt(item.quantity, language)
            qtyFieldValue = TextFieldValue(text = resetText, selection = TextRange(resetText.length))
        }
    }

    LaunchedEffect(isDiscountFocused) {
        if (isDiscountFocused) {
            val currentText = discountFieldValue.text.ifEmpty { formatLocalizedInt(item.discountPercent, language) }
            discountFieldValue = TextFieldValue(
                text = currentText,
                selection = TextRange(0, currentText.length),
            )
        } else if (discountFieldValue.text.isEmpty()) {
            val resetText = formatLocalizedInt(item.discountPercent, language)
            discountFieldValue = TextFieldValue(text = resetText, selection = TextRange(resetText.length))
        }
    }

    val formLabel = when (item.formType) {
        MedicineForm.TABLET -> strings.formTablet
        MedicineForm.CAPSULE -> strings.formCapsule
        MedicineForm.SYRUP -> strings.formSyrup
    }
    val categoryPalette = extendedColors.categoryPaletteFor(item.formType)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
            .testTag("medicine_card_${item.medicineId}"),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, categoryPalette.border.copy(alpha = 0.7f)),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
        ) {
            // Top Row: Product Thumbnail + Product Name + Dose/Power | Selling Price + Remove
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 36.dp)
                        .padding(horizontal = 2.dp, vertical = 2.dp)
                        .testTag("product_name_btn_${item.medicineId}"),
                ) {
                    ProductThumbnail(
                        imagePath = item.imagePath,
                        formType = item.formType,
                        contentDescription = formLabel,
                        size = 38.dp,
                        cornerRadius = 10.dp,
                        testTagName = "cart_thumb_${item.medicineId}",
                    )
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (item.formattedPower.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = categoryPalette.containerBg,
                        ) {
                            Text(
                                text = localizeDigits(item.formattedPower, language),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = NumericMonoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.sp,
                                ),
                                color = categoryPalette.accentInk,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "${formatLocalizedCurrency(item.sellingPriceCents, language)}/${strings.unitPiece}",
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        ),
                        color = extendedColors.priceHighlight,
                        modifier = Modifier.testTag("selling_price_${item.medicineId}"),
                    )
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("remove_item_${item.medicineId}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = strings.removeItem,
                            tint = extendedColors.mutedLabel,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Middle Row: Piece/Pata Toggle + Line Total & Effective Pieces Readout
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extendedColors.inputWellBg,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                ) {
                    Row(modifier = Modifier.padding(2.dp)) {
                        UnitModeChip(
                            label = strings.unitPiece,
                            selected = item.unitMode == UnitMode.PIECE,
                            onClick = { onUnitModeChange(UnitMode.PIECE) },
                            modifier = Modifier.testTag("unit_piece_${item.medicineId}"),
                        )
                        UnitModeChip(
                            label = "${strings.unitPata} (${localizeDigits("x10", language)})",
                            selected = item.unitMode == UnitMode.PATA,
                            onClick = { onUnitModeChange(UnitMode.PATA) },
                            modifier = Modifier.testTag("unit_pata_${item.medicineId}"),
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = formatLocalizedCurrency(item.lineTotalCents, language),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 19.sp,
                        ),
                        color = extendedColors.priceHighlight,
                        modifier = Modifier.testTag("line_total_${item.medicineId}"),
                    )
                    val unitReadoutText = buildString {
                        if (item.unitMode == UnitMode.PATA) {
                            append(
                                "${formatLocalizedInt(item.quantity, language)} ${strings.unitPata} = " +
                                    "${formatLocalizedInt(item.effectivePieceCount, language)} ${strings.unitPiece}",
                            )
                        } else {
                            append("${formatLocalizedInt(item.quantity, language)} ${strings.unitPiece}")
                        }
                        if (item.discountPercent > 0) {
                            append(" • -${formatLocalizedInt(item.discountPercent, language)}%")
                        }
                    }
                    Text(
                        text = unitReadoutText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = if (item.discountPercent > 0) extendedColors.warningAccent else extendedColors.mutedLabel,
                        modifier = Modifier.testTag("pata_pieces_readout_${item.medicineId}"),
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Bottom Row: Ergonomic Quantity Stepper (-10 / Qty / +10) paired side-by-side with Discount % box
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = extendedColors.stepperContainerBg,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier.weight(1f),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 3.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val decreaseCd = stringResource(R.string.cd_decrease_qty)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(extendedColors.stepperButtonBg)
                                .semantics { this.contentDescription = decreaseCd }
                                .clickable(role = Role.Button, onClick = onDecrement)
                                .testTag("decrement_btn_${item.medicineId}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = localizeDigits("-10", language),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = NumericMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                ),
                                color = extendedColors.stepperButtonContent,
                                maxLines = 1,
                            )
                        }

                        BasicTextField(
                            value = qtyFieldValue,
                            onValueChange = { newValue ->
                                val asciiDigits = normalizeAsciiDigits(newValue.text)
                                    .filter { it.isDigit() }
                                    .take(5)
                                val displayText = localizeDigits(asciiDigits, language)
                                qtyFieldValue = newValue.copy(
                                    text = displayText,
                                    selection = TextRange(
                                        newValue.selection.start.coerceIn(0, displayText.length),
                                        newValue.selection.end.coerceIn(0, displayText.length),
                                    ),
                                )
                                onQuantityTextChange(asciiDigits)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Next,
                            ),
                            keyboardActions = KeyboardActions(
                                onDone = { focusManager.clearFocus() },
                                onNext = { focusManager.clearFocus() },
                            ),
                            cursorBrush = SolidColor(extendedColors.priceHighlight),
                            textStyle = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 19.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .onFocusChanged { focusState -> isQtyFocused = focusState.isFocused }
                                .padding(horizontal = 6.dp, vertical = 10.dp)
                                .testTag("qty_input_${item.medicineId}"),
                        )

                        val increaseCd = stringResource(R.string.cd_increase_qty)
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(extendedColors.stepperButtonBg)
                                .semantics { this.contentDescription = increaseCd }
                                .clickable(role = Role.Button, onClick = onIncrement)
                                .testTag("increment_btn_${item.medicineId}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = localizeDigits("+10", language),
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontFamily = NumericMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 13.sp,
                                ),
                                color = extendedColors.stepperButtonContent,
                                maxLines = 1,
                            )
                        }
                    }
                }

                // Per-Product Discount % Control directly beside Quantity box
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (item.discountPercent > 0) {
                        extendedColors.warningAccent.copy(alpha = 0.14f)
                    } else {
                        extendedColors.inputWellBg
                    },
                    border = BorderStroke(
                        1.dp,
                        if (item.discountPercent > 0) extendedColors.warningAccent.copy(alpha = 0.65f)
                        else extendedColors.cardBorder,
                    ),
                    modifier = Modifier.defaultMinSize(minHeight = 52.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 52.dp)
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                    ) {
                        Text(
                            text = strings.itemDiscountChipLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 11.sp,
                            ),
                            color = if (item.discountPercent > 0) extendedColors.warningAccent else extendedColors.mutedLabel,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        BasicTextField(
                            value = discountFieldValue,
                            onValueChange = { newValue ->
                                val digits = normalizeAsciiDigits(newValue.text)
                                    .filter { it.isDigit() }
                                    .take(3)
                                val clampedAscii = if (digits.isEmpty()) "" else (digits.toIntOrNull() ?: 0).coerceIn(0, 100).toString()
                                val displayText = localizeDigits(clampedAscii, language)
                                discountFieldValue = newValue.copy(
                                    text = displayText,
                                    selection = TextRange(
                                        newValue.selection.start.coerceIn(0, displayText.length),
                                        newValue.selection.end.coerceIn(0, displayText.length),
                                    ),
                                )
                                onDiscountPercentChange(clampedAscii)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(
                                keyboardType = KeyboardType.Number,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            cursorBrush = SolidColor(extendedColors.warningAccent),
                            textStyle = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 15.sp,
                                color = if (item.discountPercent > 0) extendedColors.warningAccent else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            ),
                            modifier = Modifier
                                .width(32.dp)
                                .defaultMinSize(minHeight = 36.dp)
                                .onFocusChanged { isDiscountFocused = it.isFocused }
                                .testTag("item_discount_input_${item.medicineId}"),
                        )
                        Text(
                            text = "%",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (item.discountPercent > 0) extendedColors.warningAccent else extendedColors.mutedLabel,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun UnitModeChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(9.dp),
        color = if (selected) extendedColors.stepperButtonBg else Color.Transparent,
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 12.sp,
                ),
                color = if (selected) extendedColors.selectedChipText else extendedColors.mutedLabel,
            )
        }
    }
}
