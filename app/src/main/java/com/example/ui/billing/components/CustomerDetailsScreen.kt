package com.example.ui.billing.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CustomerInfo
import com.example.domain.CustomerType
import com.example.ui.billing.LocalizedStrings
import com.example.ui.billing.normalizeAsciiDigits
import com.example.ui.theme.LocalSonaliColors

@Composable
fun CustomerDetailsScreen(
    initialCustomer: CustomerInfo,
    initialCustomerType: CustomerType,
    canCancelToBilling: Boolean,
    strings: LocalizedStrings,
    onSaveCustomer: (CustomerInfo, CustomerType) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val focusManager = LocalFocusManager.current
    var name by remember(initialCustomer) { mutableStateOf(initialCustomer.name) }
    var address by remember(initialCustomer) { mutableStateOf(initialCustomer.address) }
    var mobile by remember(initialCustomer) { mutableStateOf(initialCustomer.mobile) }
    var selectedType by remember(initialCustomerType) { mutableStateOf(initialCustomerType) }
    var showMandatoryError by remember { mutableStateOf(false) }

    if (canCancelToBilling) {
        BackHandler(onBack = onCancel)
    }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = extendedColors.inputWellBg,
        unfocusedContainerColor = extendedColors.inputWellBg,
        focusedBorderColor = MaterialTheme.colorScheme.primary,
        unfocusedBorderColor = extendedColors.cardBorder,
        focusedLabelColor = MaterialTheme.colorScheme.primary,
        unfocusedLabelColor = extendedColors.mutedLabel,
    )

    val submitAction = {
        focusManager.clearFocus()
        val trimmedName = name.trim()
        val trimmedMobile = mobile.trim()
        if (trimmedName.isEmpty() || trimmedMobile.isEmpty()) {
            showMandatoryError = true
        } else {
            showMandatoryError = false
            onSaveCustomer(
                CustomerInfo(
                    name = trimmedName,
                    address = address.trim(),
                    mobile = trimmedMobile,
                ),
                selectedType,
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 16.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .widthIn(max = 520.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extendedColors.cardBorder),
            tonalElevation = 4.dp,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = extendedColors.badgePositiveBg,
                        border = BorderStroke(1.dp, extendedColors.badgePositiveText.copy(alpha = 0.35f)),
                    ) {
                        Text(
                            text = strings.storeTitle,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                            ),
                            color = extendedColors.badgePositiveText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        )
                    }

                    TextButton(
                        onClick = {
                            focusManager.clearFocus()
                            showMandatoryError = false
                            onSaveCustomer(
                                CustomerInfo(
                                    name = strings.walkInCustomerDefault,
                                    address = "",
                                    mobile = "",
                                ),
                                selectedType,
                            )
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("quick_walk_in_button"),
                    ) {
                        Text(
                            text = strings.addLaterAction,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                            ),
                            color = extendedColors.priceHighlight,
                            maxLines = 1,
                        )
                    }
                }

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = strings.customerDetailsTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("customer_screen_title"),
                    )
                    Text(
                        text = strings.customerDetailsSubtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = extendedColors.mutedLabel,
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = strings.customerTypeLabel,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.mutedLabel,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        CustomerTypeChoiceChip(
                            label = strings.regularKhuchra,
                            selected = selectedType == CustomerType.REGULAR,
                            onClick = { selectedType = CustomerType.REGULAR },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("customer_screen_type_regular"),
                        )
                        CustomerTypeChoiceChip(
                            label = strings.paikariWholesale,
                            selected = selectedType == CustomerType.PAIKARI,
                            onClick = { selectedType = CustomerType.PAIKARI },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("customer_screen_type_paikari"),
                        )
                    }
                }

                OutlinedTextField(
                    value = name,
                    onValueChange = {
                        name = it
                        if (showMandatoryError) showMandatoryError = false
                    },
                    label = { Text("${strings.customerNameLabel} *") },
                    placeholder = { Text(strings.walkInCustomerDefault) },
                    isError = showMandatoryError && name.trim().isEmpty(),
                    supportingText = {
                        Text(
                            text = strings.mobileOptionalWalkInHint,
                            style = MaterialTheme.typography.labelSmall,
                            color = extendedColors.mutedLabel,
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Person,
                            contentDescription = strings.customerNameLabel,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customer_name_input"),
                )

                OutlinedTextField(
                    value = mobile,
                    onValueChange = { input ->
                        mobile = normalizeAsciiDigits(input)
                            .filter { it.isDigit() || it == '+' || it == '-' || it == ' ' }
                            .take(18)
                        if (showMandatoryError) showMandatoryError = false
                    },
                    label = { Text("${strings.customerMobileLabel} *") },
                    isError = showMandatoryError && mobile.trim().isEmpty(),
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Phone,
                            contentDescription = strings.customerMobileLabel,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Phone,
                        imeAction = ImeAction.Next,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customer_mobile_input"),
                )

                OutlinedTextField(
                    value = address,
                    onValueChange = { address = it },
                    label = { Text(strings.customerAddressLabel) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.LocationOn,
                            contentDescription = strings.customerAddressLabel,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = fieldColors,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions(onDone = { submitAction() }),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customer_address_input"),
                )

                AnimatedVisibility(visible = showMandatoryError) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extendedColors.badgeDueBg,
                        border = BorderStroke(1.dp, extendedColors.badgeDueText.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("customer_mandatory_error"),
                    ) {
                        Text(
                            text = strings.customerMandatoryError,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = extendedColors.badgeDueText,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = submitAction,
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extendedColors.brightAddBg,
                        contentColor = extendedColors.brightAddText,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_customer_button"),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Text(
                            text = strings.saveAndStartBilling,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 17.sp,
                            ),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                if (canCancelToBilling) {
                    TextButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .align(Alignment.CenterHorizontally)
                            .testTag("cancel_customer_edit_button"),
                    ) {
                        Text(
                            text = strings.cancel,
                            color = extendedColors.mutedLabel,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomerTypeChoiceChip(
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
            .clickable(onClick = onClick),
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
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
