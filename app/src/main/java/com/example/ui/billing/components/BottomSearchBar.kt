package com.example.ui.billing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.billing.LocalizedStrings
import com.example.ui.theme.LocalSonaliColors

@Composable
fun BottomSearchBar(
    searchQuery: String,
    strings: LocalizedStrings,
    onSearchQueryChange: (String) -> Unit,
    onOpenBarcodeScanner: () -> Unit,
    onOpenAddProduct: () -> Unit,
    onOpenCustomerEdit: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val focusManager = LocalFocusManager.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bottom_search_bar"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        tonalElevation = 6.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchQueryChange,
                placeholder = {
                    Text(
                        text = strings.searchMedicinesHint,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = strings.searchMedicinesHint,
                        tint = extendedColors.priceHighlight,
                    )
                },
                trailingIcon = if (searchQuery.isNotEmpty()) {
                    {
                        IconButton(
                            onClick = { onSearchQueryChange("") },
                            modifier = Modifier.testTag("clear_bottom_search_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = strings.cancel,
                                tint = extendedColors.mutedLabel,
                            )
                        }
                    }
                } else {
                    null
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extendedColors.inputWellBg,
                    unfocusedContainerColor = extendedColors.inputWellBg,
                    focusedBorderColor = extendedColors.priceHighlight,
                    unfocusedBorderColor = extendedColors.cardBorder,
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier
                    .weight(1f)
                    .testTag("bottom_search_input"),
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extendedColors.pillBackground,
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                IconButton(
                    onClick = onOpenBarcodeScanner,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("open_barcode_scanner_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = strings.scanBarcodeCd,
                        tint = extendedColors.priceHighlight,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extendedColors.brightAddBg,
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                IconButton(
                    onClick = onOpenAddProduct,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("open_add_product_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = strings.addProductCd,
                        tint = extendedColors.brightAddText,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extendedColors.pillBackground,
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
            ) {
                IconButton(
                    onClick = onOpenCustomerEdit,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("open_customer_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = strings.customerInfoCd,
                        tint = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}
