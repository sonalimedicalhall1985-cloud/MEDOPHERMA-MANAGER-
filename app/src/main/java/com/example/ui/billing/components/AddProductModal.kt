package com.example.ui.billing.components

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ProductImageStorage
import com.example.domain.BillingCalculator
import com.example.domain.CatalogMedicine
import com.example.domain.MedicineForm
import com.example.ui.billing.LocalizedStrings
import com.example.ui.billing.normalizeAsciiDigits
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddProductBottomSheet(
    initialName: String,
    initialBarcode: String = "",
    editingMedicine: CatalogMedicine? = null,
    strings: LocalizedStrings,
    onSaveProduct: (
        name: String,
        powerNumber: String,
        formType: MedicineForm,
        sellingPriceText: String,
        barcode: String,
        imagePath: String,
    ) -> Unit,
    onDeleteMedicine: ((Long) -> Unit)? = null,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = LocalSonaliColors.current
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var productName by remember(editingMedicine?.id, initialName) {
        mutableStateOf(editingMedicine?.name ?: initialName)
    }
    var powerNumber by remember(editingMedicine?.id) {
        mutableStateOf(editingMedicine?.powerNumber ?: "")
    }
    var formType by remember(editingMedicine?.id) {
        mutableStateOf(editingMedicine?.formType ?: MedicineForm.TABLET)
    }
    var sellingPrice by remember(editingMedicine?.id) {
        mutableStateOf(
            editingMedicine?.let { BillingCalculator.formatAmountPlain(it.sellingPriceCents) } ?: "",
        )
    }
    var barcode by remember(editingMedicine?.id, initialBarcode) {
        mutableStateOf(editingMedicine?.barcode ?: initialBarcode)
    }
    var imagePath by remember(editingMedicine?.id) {
        mutableStateOf(editingMedicine?.imagePath ?: "")
    }
    var isUploadingImage by remember { mutableStateOf(false) }
    var photoStatusMessage by remember { mutableStateOf<String?>(null) }
    var photoStatusIsError by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember(editingMedicine?.id) { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            isUploadingImage = true
            photoStatusMessage = null
            photoStatusIsError = false
            coroutineScope.launch {
                val result = ProductImageStorage.savePickedImage(context, uri)
                isUploadingImage = false
                result.onSuccess { savedPath ->
                    if (imagePath.isNotBlank() && imagePath != editingMedicine?.imagePath) {
                        ProductImageStorage.deleteImageIfLocal(imagePath)
                    }
                    imagePath = savedPath
                    photoStatusMessage = strings.photoUploadedSuccessMsg
                    photoStatusIsError = false
                }.onFailure {
                    photoStatusMessage = strings.photoUploadErrorMsg
                    photoStatusIsError = true
                }
            }
        }
    }

    val autoUnitSuffix = if (formType == MedicineForm.SYRUP) "ml" else "mg"
    val canSave = productName.isNotBlank() &&
        BillingCalculator.parseTakaToCents(normalizeAsciiDigits(sellingPrice)) > 0L &&
        !isUploadingImage

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = extendedColors.inputWellBg,
        unfocusedContainerColor = extendedColors.inputWellBg,
        focusedBorderColor = extendedColors.priceHighlight,
        unfocusedBorderColor = extendedColors.cardBorder,
        focusedLabelColor = extendedColors.priceHighlight,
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
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text(
                text = if (editingMedicine != null) strings.editProductTitle else strings.addProductTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )

            // Offline Local Product Image Picker (Zero-permission Photo Picker)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = extendedColors.inputWellBg,
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        ProductThumbnail(
                            imagePath = imagePath,
                            formType = formType,
                            contentDescription = strings.productPhotoLabel,
                            size = 56.dp,
                            cornerRadius = 14.dp,
                            testTagName = "product_form_thumbnail_preview",
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            Text(
                                text = strings.productPhotoLabel,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            if (isUploadingImage) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = extendedColors.priceHighlight,
                                    )
                                    Text(
                                        text = strings.uploadingPhotoMsg,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = extendedColors.priceHighlight,
                                    )
                                }
                            } else {
                                OutlinedButton(
                                    onClick = {
                                        photoPickerLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, extendedColors.priceHighlight.copy(alpha = 0.65f)),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("pick_product_photo_btn"),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AddPhotoAlternate,
                                        contentDescription = strings.pickProductPhoto,
                                        tint = extendedColors.priceHighlight,
                                        modifier = Modifier.size(18.dp),
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (imagePath.isBlank()) strings.pickProductPhoto else strings.changeProductPhoto,
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = extendedColors.priceHighlight,
                                    )
                                }
                            }
                        }

                        if (imagePath.isNotBlank() && !isUploadingImage) {
                            IconButton(
                                onClick = {
                                    if (imagePath != editingMedicine?.imagePath) {
                                        ProductImageStorage.deleteImageIfLocal(imagePath)
                                    }
                                    imagePath = ""
                                    photoStatusMessage = null
                                },
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("remove_product_photo_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = strings.removeProductPhoto,
                                    tint = extendedColors.badgeDueText,
                                )
                            }
                        }
                    }

                    photoStatusMessage?.let { status ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = if (photoStatusIsError) extendedColors.badgeDueText else extendedColors.badgePositiveText,
                                modifier = Modifier.size(15.dp),
                            )
                            Text(
                                text = status,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (photoStatusIsError) extendedColors.badgeDueText else extendedColors.badgePositiveText,
                            )
                        }
                    }
                }
            }

            // Field 1: Product Name
            OutlinedTextField(
                value = productName,
                onValueChange = { productName = it },
                label = { Text(strings.productNameLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_med_name_input"),
            )

            // Field 2: Power (type number only, auto mg / ml)
            OutlinedTextField(
                value = powerNumber,
                onValueChange = { input ->
                    powerNumber = normalizeAsciiDigits(input)
                        .filter { it.isDigit() || it == '.' || it == '+' }
                        .take(10)
                },
                label = { Text(strings.powerNumberLabel) },
                trailingIcon = {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = extendedColors.pillBackground,
                        modifier = Modifier.padding(end = 8.dp),
                    ) {
                        Text(
                            text = autoUnitSuffix,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = extendedColors.priceHighlight,
                            modifier = Modifier
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                                .testTag("power_unit_suffix"),
                        )
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_med_power_input"),
            )

            // Field 3: Form Type (Tablet / Capsule / Syrup with icon)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = strings.formTypeLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = extendedColors.mutedLabel,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    FormTypeSelectorCard(
                        formType = MedicineForm.TABLET,
                        label = strings.formTablet,
                        selected = formType == MedicineForm.TABLET,
                        onClick = { formType = MedicineForm.TABLET },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("form_option_tablet"),
                    )
                    FormTypeSelectorCard(
                        formType = MedicineForm.CAPSULE,
                        label = strings.formCapsule,
                        selected = formType == MedicineForm.CAPSULE,
                        onClick = { formType = MedicineForm.CAPSULE },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("form_option_capsule"),
                    )
                    FormTypeSelectorCard(
                        formType = MedicineForm.SYRUP,
                        label = strings.formSyrup,
                        selected = formType == MedicineForm.SYRUP,
                        onClick = { formType = MedicineForm.SYRUP },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("form_option_syrup"),
                    )
                }
            }

            // Field 4: Bikroy Mulyo / Selling Price
            OutlinedTextField(
                value = sellingPrice,
                onValueChange = { input ->
                    sellingPrice = filterDecimalCurrency(input)
                },
                label = { Text(strings.sellingPriceLabel) },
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
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        if (canSave) {
                            onSaveProduct(productName, powerNumber, formType, sellingPrice, barcode, imagePath)
                        }
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_med_price_input"),
            )

            // Optional Barcode Field
            OutlinedTextField(
                value = barcode,
                onValueChange = { input -> barcode = normalizeAsciiDigits(input).take(40) },
                label = { Text(strings.barcodeOptionalLabel) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = fieldColors,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(
                    onDone = {
                        focusManager.clearFocus()
                        if (canSave) {
                            onSaveProduct(productName, powerNumber, formType, sellingPrice, barcode, imagePath)
                        }
                    },
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("new_med_barcode_input"),
            )

            Spacer(modifier = Modifier.height(4.dp))

            Button(
                onClick = {
                    focusManager.clearFocus()
                    if (canSave) {
                        onSaveProduct(productName, powerNumber, formType, sellingPrice, barcode, imagePath)
                    }
                },
                enabled = canSave,
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extendedColors.brightAddBg,
                    contentColor = extendedColors.brightAddText,
                    disabledContainerColor = extendedColors.brightAddDisabledBg,
                    disabledContentColor = extendedColors.mutedLabel,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_new_medicine_button"),
            ) {
                Text(
                    text = if (editingMedicine != null) strings.updateProductAction else strings.saveAndAdd,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp,
                    ),
                )
            }

            if (editingMedicine != null && onDeleteMedicine != null) {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, extendedColors.badgeDueText.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("delete_catalog_medicine_btn"),
                ) {
                    Text(
                        text = strings.deleteMedicineAction,
                        color = extendedColors.badgeDueText,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
    }

    if (showDeleteConfirm && editingMedicine != null && onDeleteMedicine != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = strings.deleteMedicineAction,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                )
            },
            text = {
                Text(
                    text = strings.deleteMedicineConfirmBody(editingMedicine.name),
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.mutedLabel,
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteMedicine(editingMedicine.id)
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extendedColors.badgeDueText,
                        contentColor = extendedColors.stepperButtonContent,
                    ),
                    modifier = Modifier.testTag("confirm_delete_medicine_btn"),
                ) {
                    Text(strings.delete, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showDeleteConfirm = false }) {
                    Text(strings.cancel)
                }
            },
        )
    }
}

@Composable
private fun FormTypeSelectorCard(
    formType: MedicineForm,
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val palette = extendedColors.categoryPaletteFor(formType)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) palette.containerBg else extendedColors.inputWellBg,
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) palette.accentInk else extendedColors.cardBorder,
        ),
        modifier = modifier
            .defaultMinSize(minHeight = 64.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            MedicineFormIcon(
                formType = formType,
                contentDescription = label,
                size = 24.dp,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                ),
                color = if (selected) palette.accentInk else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

internal fun filterDecimalCurrency(input: String): String = buildString {
    val ascii = normalizeAsciiDigits(input)
    var seenDot = false
    var decimals = 0
    for (ch in ascii) {
        if (ch.isDigit()) {
            if (!seenDot || decimals < 2) {
                append(ch)
                if (seenDot) decimals++
            }
        } else if (ch == '.' && !seenDot) {
            append(ch)
            seenDot = true
        }
    }
}
