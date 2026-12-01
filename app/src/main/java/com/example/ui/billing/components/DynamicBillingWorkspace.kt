package com.example.ui.billing.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.example.domain.CatalogMedicine
import com.example.domain.MedicineForm
import com.example.domain.PosLayoutTheme
import com.example.domain.UnitMode
import com.example.ui.billing.LocalizedStrings
import com.example.ui.billing.formatLocalizedCurrency
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.billing.localizeDigits
import com.example.ui.billing.normalizeAsciiDigits
import com.example.ui.theme.LocalLayoutThemeSpec
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily

@Composable
fun DynamicBillingWorkspace(
    layoutTheme: PosLayoutTheme,
    isSearching: Boolean,
    searchQuery: String,
    cartItems: List<CartLineItem>,
    cartQuantityById: Map<Long, Int>,
    catalogMedicines: List<CatalogMedicine>,
    filteredCatalog: List<CatalogMedicine>,
    listState: LazyListState,
    language: AppLanguage,
    strings: LocalizedStrings,
    onAddCatalogMedicine: (CatalogMedicine) -> Unit,
    onEditCatalogMedicine: (CatalogMedicine) -> Unit,
    onOpenAddProduct: (String) -> Unit,
    onOpenBarcodeScanner: () -> Unit,
    onUnitModeChange: (Long, UnitMode) -> Unit,
    onDecrement: (Long) -> Unit,
    onIncrement: (Long) -> Unit,
    onQuantityTextChange: (Long, String) -> Unit,
    onDiscountPercentChange: (Long, String) -> Unit,
    onRemoveItem: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val gridState = rememberLazyGridState()
    val counterRowState = rememberLazyListState()
    val counterGridState = rememberLazyGridState()

    val routerKey: PosLayoutTheme? = if (isSearching) null else layoutTheme

    AnimatedContent(
        targetState = routerKey,
        transitionSpec = {
            (fadeIn(animationSpec = tween(180)) + scaleIn(initialScale = 0.985f, animationSpec = tween(180)))
                .togetherWith(fadeOut(animationSpec = tween(130)))
        },
        label = "DynamicLayoutTransition",
        modifier = modifier.fillMaxWidth(),
    ) { activeTheme ->
        when (activeTheme) {
            null -> {
                SearchResultsLazyFeed(
                    searchQuery = searchQuery,
                    filteredCatalog = filteredCatalog,
                    cartQuantityById = cartQuantityById,
                    language = language,
                    strings = strings,
                    onAddCatalogMedicine = onAddCatalogMedicine,
                    onEditCatalogMedicine = onEditCatalogMedicine,
                    onOpenAddProduct = onOpenAddProduct,
                )
            }

            PosLayoutTheme.COMPACT_LIST -> {
                CompactListBillingFeed(
                    listState = listState,
                    cartItems = cartItems,
                    catalogMedicines = catalogMedicines,
                    language = language,
                    strings = strings,
                    onAddCatalogMedicine = onAddCatalogMedicine,
                    onEditCatalogMedicine = onEditCatalogMedicine,
                    onOpenBarcodeScanner = onOpenBarcodeScanner,
                    onOpenAddProduct = { onOpenAddProduct("") },
                    onUnitModeChange = onUnitModeChange,
                    onDecrement = onDecrement,
                    onIncrement = onIncrement,
                    onQuantityTextChange = onQuantityTextChange,
                    onDiscountPercentChange = onDiscountPercentChange,
                    onRemoveItem = onRemoveItem,
                )
            }

            PosLayoutTheme.TWO_COLUMN_GRID -> {
                TwoColumnGridBillingFeed(
                    gridState = gridState,
                    cartItems = cartItems,
                    catalogMedicines = catalogMedicines,
                    language = language,
                    strings = strings,
                    onAddCatalogMedicine = onAddCatalogMedicine,
                    onOpenBarcodeScanner = onOpenBarcodeScanner,
                    onOpenAddProduct = { onOpenAddProduct("") },
                    onUnitModeChange = onUnitModeChange,
                    onDecrement = onDecrement,
                    onIncrement = onIncrement,
                    onQuantityTextChange = onQuantityTextChange,
                    onDiscountPercentChange = onDiscountPercentChange,
                    onRemoveItem = onRemoveItem,
                )
            }

            PosLayoutTheme.QUICK_COUNTER -> {
                QuickCounterBillingWorkspace(
                    rowState = counterRowState,
                    gridState = counterGridState,
                    cartItems = cartItems,
                    cartQuantityById = cartQuantityById,
                    catalogMedicines = catalogMedicines,
                    language = language,
                    strings = strings,
                    onAddCatalogMedicine = onAddCatalogMedicine,
                    onUnitModeChange = onUnitModeChange,
                    onDecrement = onDecrement,
                    onIncrement = onIncrement,
                    onQuantityTextChange = onQuantityTextChange,
                    onDiscountPercentChange = onDiscountPercentChange,
                    onRemoveItem = onRemoveItem,
                )
            }
        }
    }
}

@Composable
private fun CategorySectionHeader(
    form: MedicineForm,
    count: Int,
    language: AppLanguage,
    strings: LocalizedStrings,
    testTagName: String,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val palette = extendedColors.categoryPaletteFor(form)
    val title = when (form) {
        MedicineForm.TABLET -> strings.categoryTabletsTitle
        MedicineForm.CAPSULE -> strings.categoryCapsulesTitle
        MedicineForm.SYRUP -> strings.categorySyrupsTitle
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = palette.containerBg,
        border = BorderStroke(1.dp, palette.border),
        modifier = modifier
            .fillMaxWidth()
            .testTag(testTagName),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                MedicineFormIcon(formType = form, contentDescription = title, size = 18.dp)
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                    ),
                    color = palette.accentInk,
                )
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = palette.accentInk.copy(alpha = 0.14f),
            ) {
                Text(
                    text = formatLocalizedInt(count, language),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = NumericMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = palette.accentInk,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
private fun SearchResultsLazyFeed(
    searchQuery: String,
    filteredCatalog: List<CatalogMedicine>,
    cartQuantityById: Map<Long, Int>,
    language: AppLanguage,
    strings: LocalizedStrings,
    onAddCatalogMedicine: (CatalogMedicine) -> Unit,
    onEditCatalogMedicine: (CatalogMedicine) -> Unit,
    onOpenAddProduct: (String) -> Unit,
) {
    val extendedColors = LocalSonaliColors.current
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(top = 4.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (filteredCatalog.isEmpty()) {
            item(key = "no_search_matches", contentType = "empty_search") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = strings.noMatchingDrug,
                            style = MaterialTheme.typography.titleSmall,
                            color = extendedColors.mutedLabel,
                        )
                        Button(
                            onClick = { onOpenAddProduct(searchQuery) },
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = extendedColors.brightAddBg,
                                contentColor = extendedColors.brightAddText,
                            ),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("add_from_empty_search_btn"),
                        ) {
                            Text(
                                text = strings.addSearchQueryAsNew(searchQuery.trim()),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                }
            }
        } else {
            items(
                items = filteredCatalog,
                key = { "search_${it.id}" },
                contentType = { "search_row" },
            ) { medicine ->
                CatalogSearchResultRow(
                    medicine = medicine,
                    inCartQuantity = cartQuantityById[medicine.id],
                    language = language,
                    strings = strings,
                    onAdd = { onAddCatalogMedicine(medicine) },
                    onEdit = { onEditCatalogMedicine(medicine) },
                    tagPrefix = "catalog_row",
                )
            }
        }
    }
}

@Composable
private fun CompactListBillingFeed(
    listState: LazyListState,
    cartItems: List<CartLineItem>,
    catalogMedicines: List<CatalogMedicine>,
    language: AppLanguage,
    strings: LocalizedStrings,
    onAddCatalogMedicine: (CatalogMedicine) -> Unit,
    onEditCatalogMedicine: (CatalogMedicine) -> Unit,
    onOpenBarcodeScanner: () -> Unit,
    onOpenAddProduct: () -> Unit,
    onUnitModeChange: (Long, UnitMode) -> Unit,
    onDecrement: (Long) -> Unit,
    onIncrement: (Long) -> Unit,
    onQuantityTextChange: (Long, String) -> Unit,
    onDiscountPercentChange: (Long, String) -> Unit,
    onRemoveItem: (Long) -> Unit,
) {
    val groupedCatalog = remember(catalogMedicines) {
        MedicineForm.entries.mapNotNull { form ->
            val meds = catalogMedicines.filter { it.formType == form }
            if (meds.isEmpty()) null else form to meds
        }
    }
    val groupedCart = remember(cartItems) {
        MedicineForm.entries.mapNotNull { form ->
            val items = cartItems.filter { it.formType == form }
            if (items.isEmpty()) null else form to items
        }
    }

    LazyColumn(
        state = listState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("layout_compact_list_feed"),
        contentPadding = PaddingValues(top = 4.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (cartItems.isEmpty()) {
            item(key = "empty_cart_banner", contentType = "empty_banner") {
                EmptyCartBanner(
                    strings = strings,
                    onOpenBarcodeScanner = onOpenBarcodeScanner,
                    onOpenAddProduct = onOpenAddProduct,
                )
            }
            groupedCatalog.forEach { (form, meds) ->
                item(key = "empty_cat_hdr_${form.name}", contentType = "category_header") {
                    CategorySectionHeader(
                        form = form,
                        count = meds.size,
                        language = language,
                        strings = strings,
                        testTagName = "category_header_${form.name}",
                    )
                }
                items(
                    items = meds,
                    key = { "quick_${it.id}" },
                    contentType = { "catalog_row" },
                ) { medicine ->
                    CatalogSearchResultRow(
                        medicine = medicine,
                        inCartQuantity = null,
                        language = language,
                        strings = strings,
                        onAdd = { onAddCatalogMedicine(medicine) },
                        onEdit = { onEditCatalogMedicine(medicine) },
                        tagPrefix = "quick_cat_row",
                    )
                }
            }
        } else {
            groupedCart.forEach { (form, itemsInGroup) ->
                item(key = "cart_cat_hdr_${form.name}", contentType = "category_header") {
                    CategorySectionHeader(
                        form = form,
                        count = itemsInGroup.size,
                        language = language,
                        strings = strings,
                        testTagName = "category_header_${form.name}",
                    )
                }
                items(
                    items = itemsInGroup,
                    key = { it.medicineId },
                    contentType = { "compact_card" },
                ) { item ->
                    MedicineBillingCard(
                        item = item,
                        language = language,
                        strings = strings,
                        onUnitModeChange = { mode -> onUnitModeChange(item.medicineId, mode) },
                        onDecrement = { onDecrement(item.medicineId) },
                        onIncrement = { onIncrement(item.medicineId) },
                        onQuantityTextChange = { text -> onQuantityTextChange(item.medicineId, text) },
                        onDiscountPercentChange = { text -> onDiscountPercentChange(item.medicineId, text) },
                        onRemove = { onRemoveItem(item.medicineId) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TwoColumnGridBillingFeed(
    gridState: androidx.compose.foundation.lazy.grid.LazyGridState,
    cartItems: List<CartLineItem>,
    catalogMedicines: List<CatalogMedicine>,
    language: AppLanguage,
    strings: LocalizedStrings,
    onAddCatalogMedicine: (CatalogMedicine) -> Unit,
    onOpenBarcodeScanner: () -> Unit,
    onOpenAddProduct: () -> Unit,
    onUnitModeChange: (Long, UnitMode) -> Unit,
    onDecrement: (Long) -> Unit,
    onIncrement: (Long) -> Unit,
    onQuantityTextChange: (Long, String) -> Unit,
    onDiscountPercentChange: (Long, String) -> Unit,
    onRemoveItem: (Long) -> Unit,
) {
    val layoutSpec = LocalLayoutThemeSpec.current
    val groupedCatalog = remember(catalogMedicines) {
        MedicineForm.entries.mapNotNull { form ->
            val meds = catalogMedicines.filter { it.formType == form }
            if (meds.isEmpty()) null else form to meds
        }
    }
    val groupedCart = remember(cartItems) {
        MedicineForm.entries.mapNotNull { form ->
            val items = cartItems.filter { it.formType == form }
            if (items.isEmpty()) null else form to items
        }
    }

    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 168.dp),
        state = gridState,
        modifier = Modifier
            .fillMaxSize()
            .testTag("layout_two_column_grid_feed"),
        contentPadding = PaddingValues(top = 4.dp, bottom = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(layoutSpec.gridSpacingDp),
        verticalArrangement = Arrangement.spacedBy(layoutSpec.gridSpacingDp),
    ) {
        if (cartItems.isEmpty()) {
            item(
                key = "grid_empty_banner",
                contentType = "empty_banner",
                span = { GridItemSpan(maxLineSpan) },
            ) {
                EmptyCartBanner(
                    strings = strings,
                    onOpenBarcodeScanner = onOpenBarcodeScanner,
                    onOpenAddProduct = onOpenAddProduct,
                )
            }
            groupedCatalog.forEach { (form, meds) ->
                item(
                    key = "grid_empty_hdr_${form.name}",
                    contentType = "category_header",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    CategorySectionHeader(
                        form = form,
                        count = meds.size,
                        language = language,
                        strings = strings,
                        testTagName = "grid_category_header_${form.name}",
                    )
                }
                items(
                    items = meds,
                    key = { "grid_cat_${it.id}" },
                    contentType = { "grid_catalog_tile" },
                ) { medicine ->
                    QuickCatalogTile(
                        medicine = medicine,
                        inCartQty = 0,
                        language = language,
                        strings = strings,
                        onClick = { onAddCatalogMedicine(medicine) },
                        tagPrefix = "grid_catalog_tile",
                    )
                }
            }
        } else {
            groupedCart.forEach { (form, itemsInGroup) ->
                item(
                    key = "grid_cart_hdr_${form.name}",
                    contentType = "category_header",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    CategorySectionHeader(
                        form = form,
                        count = itemsInGroup.size,
                        language = language,
                        strings = strings,
                        testTagName = "grid_category_header_${form.name}",
                    )
                }
                items(
                    items = itemsInGroup,
                    key = { it.medicineId },
                    contentType = { "grid_tile" },
                ) { item ->
                    MedicineGridTile(
                        item = item,
                        language = language,
                        strings = strings,
                        onUnitModeToggle = {
                            val nextMode = if (item.unitMode == UnitMode.PIECE) UnitMode.PATA else UnitMode.PIECE
                            onUnitModeChange(item.medicineId, nextMode)
                        },
                        onDecrement = { onDecrement(item.medicineId) },
                        onIncrement = { onIncrement(item.medicineId) },
                        onQuantityTextChange = { text -> onQuantityTextChange(item.medicineId, text) },
                        onDiscountPercentChange = { text -> onDiscountPercentChange(item.medicineId, text) },
                        onRemove = { onRemoveItem(item.medicineId) },
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickCounterBillingWorkspace(
    rowState: LazyListState,
    gridState: androidx.compose.foundation.lazy.grid.LazyGridState,
    cartItems: List<CartLineItem>,
    cartQuantityById: Map<Long, Int>,
    catalogMedicines: List<CatalogMedicine>,
    language: AppLanguage,
    strings: LocalizedStrings,
    onAddCatalogMedicine: (CatalogMedicine) -> Unit,
    onUnitModeChange: (Long, UnitMode) -> Unit,
    onDecrement: (Long) -> Unit,
    onIncrement: (Long) -> Unit,
    onQuantityTextChange: (Long, String) -> Unit,
    onDiscountPercentChange: (Long, String) -> Unit,
    onRemoveItem: (Long) -> Unit,
) {
    val extendedColors = LocalSonaliColors.current
    val layoutSpec = LocalLayoutThemeSpec.current
    val groupedCatalog = remember(catalogMedicines) {
        MedicineForm.entries.mapNotNull { form ->
            val meds = catalogMedicines.filter { it.formType == form }
            if (meds.isEmpty()) null else form to meds
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("layout_quick_counter_feed"),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (cartItems.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${strings.activeCartStripTitle} (${formatLocalizedInt(cartItems.count { it.quantity > 0 }, language)})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = layoutSpec.badgeAccent,
                    modifier = Modifier.padding(horizontal = 2.dp),
                )
                LazyRow(
                    state = rowState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("quick_counter_cart_row"),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(
                        items = cartItems,
                        key = { it.medicineId },
                        contentType = { "counter_cart_chip" },
                    ) { item ->
                        QuickCounterCartCard(
                            item = item,
                            language = language,
                            strings = strings,
                            onUnitToggle = {
                                val next = if (item.unitMode == UnitMode.PIECE) UnitMode.PATA else UnitMode.PIECE
                                onUnitModeChange(item.medicineId, next)
                            },
                            onDecrement = { onDecrement(item.medicineId) },
                            onIncrement = { onIncrement(item.medicineId) },
                            onQuantityTextChange = { text -> onQuantityTextChange(item.medicineId, text) },
                            onDiscountPercentChange = { text -> onDiscountPercentChange(item.medicineId, text) },
                            onRemove = { onRemoveItem(item.medicineId) },
                        )
                    }
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 2.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Bolt,
                contentDescription = null,
                tint = layoutSpec.badgeAccent,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = strings.quickCounterTapHint,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = extendedColors.mutedLabel,
            )
        }

        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 148.dp),
            state = gridState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("quick_counter_catalog_grid"),
            contentPadding = PaddingValues(bottom = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            groupedCatalog.forEach { (form, meds) ->
                item(
                    key = "qc_hdr_${form.name}",
                    contentType = "category_header",
                    span = { GridItemSpan(maxLineSpan) },
                ) {
                    CategorySectionHeader(
                        form = form,
                        count = meds.size,
                        language = language,
                        strings = strings,
                        testTagName = "qc_category_header_${form.name}",
                    )
                }
                items(
                    items = meds,
                    key = { "qc_${it.id}" },
                    contentType = { "counter_catalog_tile" },
                ) { medicine ->
                    QuickCatalogTile(
                        medicine = medicine,
                        inCartQty = cartQuantityById[medicine.id] ?: 0,
                        language = language,
                        strings = strings,
                        onClick = { onAddCatalogMedicine(medicine) },
                        tagPrefix = "quick_counter_tile",
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyCartBanner(
    strings: LocalizedStrings,
    onOpenBarcodeScanner: () -> Unit,
    onOpenAddProduct: () -> Unit,
) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = strings.emptyCartTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = strings.emptyCartSubtitle,
                style = MaterialTheme.typography.bodySmall,
                color = extendedColors.mutedLabel,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onOpenBarcodeScanner,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, extendedColors.priceHighlight.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("empty_cart_scan_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.QrCodeScanner,
                        contentDescription = null,
                        tint = extendedColors.priceHighlight,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.emptyCartScanAction,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                }
                Button(
                    onClick = onOpenAddProduct,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extendedColors.brightAddBg,
                        contentColor = extendedColors.brightAddText,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("empty_cart_add_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = strings.emptyCartAddAction,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun MedicineGridTile(
    item: CartLineItem,
    language: AppLanguage,
    strings: LocalizedStrings,
    onUnitModeToggle: () -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onQuantityTextChange: (String) -> Unit,
    onDiscountPercentChange: (String) -> Unit,
    onRemove: () -> Unit,
) {
    val extendedColors = LocalSonaliColors.current
    val layoutSpec = LocalLayoutThemeSpec.current
    val focusManager = LocalFocusManager.current
    var isQtyFocused by remember { mutableStateOf(false) }

    val initialQtyText = remember(item.medicineId, language) { formatLocalizedInt(item.quantity, language) }
    val initialDiscText = remember(item.medicineId, language) { formatLocalizedInt(item.discountPercent, language) }

    var qtyFieldValue by remember(item.medicineId) {
        mutableStateOf(TextFieldValue(initialQtyText, TextRange(initialQtyText.length)))
    }
    var discountFieldValue by remember(item.medicineId) {
        mutableStateOf(TextFieldValue(initialDiscText, TextRange(initialDiscText.length)))
    }

    LaunchedEffect(item.quantity, language) {
        val target = formatLocalizedInt(item.quantity, language)
        if (qtyFieldValue.text != target && !(isQtyFocused && qtyFieldValue.text.isEmpty() && item.quantity == 0)) {
            qtyFieldValue = TextFieldValue(target, TextRange(target.length))
        }
    }
    LaunchedEffect(item.discountPercent, language) {
        val target = formatLocalizedInt(item.discountPercent, language)
        if (discountFieldValue.text != target) {
            discountFieldValue = TextFieldValue(target, TextRange(target.length))
        }
    }

    val formLabel = when (item.formType) {
        MedicineForm.TABLET -> strings.formTablet
        MedicineForm.CAPSULE -> strings.formCapsule
        MedicineForm.SYRUP -> strings.formSyrup
    }
    val categoryPalette = extendedColors.categoryPaletteFor(item.formType)

    Surface(
        shape = RoundedCornerShape(layoutSpec.cardCornerDp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, categoryPalette.border.copy(alpha = 0.75f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("grid_card_${item.medicineId}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(layoutSpec.cardInnerPaddingDp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    ProductThumbnail(
                        imagePath = item.imagePath,
                        formType = item.formType,
                        contentDescription = formLabel,
                        size = 28.dp,
                        cornerRadius = 8.dp,
                        testTagName = "grid_thumb_${item.medicineId}",
                    )
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("grid_remove_${item.medicineId}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.removeItem,
                        tint = extendedColors.mutedLabel,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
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
                                fontSize = 10.sp,
                            ),
                            color = categoryPalette.accentInk,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = formatLocalizedCurrency(item.sellingPriceCents, language),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontFamily = NumericMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = extendedColors.mutedLabel,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = extendedColors.inputWellBg,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onUnitModeToggle)
                        .testTag("grid_unit_toggle_${item.medicineId}"),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)) {
                        Text(
                            text = if (item.unitMode == UnitMode.PATA) "${strings.unitPata} ${localizeDigits("x10", language)}" else strings.unitPiece,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.sp),
                            color = layoutSpec.badgeAccent,
                            maxLines = 1,
                        )
                    }
                }

                Text(
                    text = formatLocalizedCurrency(item.lineTotalCents, language),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = NumericMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = extendedColors.priceHighlight,
                    textAlign = TextAlign.End,
                    modifier = Modifier.testTag("grid_total_${item.medicineId}"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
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
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        val decreaseCd = stringResource(R.string.cd_decrease_qty)
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 38.dp, minHeight = 48.dp)
                                .clip(CircleShape)
                                .background(extendedColors.stepperButtonBg)
                                .semantics { this.contentDescription = decreaseCd }
                                .clickable(role = Role.Button, onClick = onDecrement)
                                .padding(horizontal = 6.dp)
                                .testTag("grid_dec_${item.medicineId}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = localizeDigits("-10", language),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = NumericMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                ),
                                color = extendedColors.stepperButtonContent,
                                maxLines = 1,
                            )
                        }

                        BasicTextField(
                            value = qtyFieldValue,
                            onValueChange = { nv ->
                                val ascii = normalizeAsciiDigits(nv.text).filter { it.isDigit() }.take(5)
                                val display = localizeDigits(ascii, language)
                                qtyFieldValue = nv.copy(text = display, selection = TextRange(display.length))
                                onQuantityTextChange(ascii)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            cursorBrush = SolidColor(extendedColors.priceHighlight),
                            textStyle = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .onFocusChanged { isQtyFocused = it.isFocused }
                                .padding(vertical = 12.dp)
                                .testTag("grid_qty_${item.medicineId}"),
                        )

                        val increaseCd = stringResource(R.string.cd_increase_qty)
                        Box(
                            modifier = Modifier
                                .defaultMinSize(minWidth = 38.dp, minHeight = 48.dp)
                                .clip(CircleShape)
                                .background(extendedColors.stepperButtonBg)
                                .semantics { this.contentDescription = increaseCd }
                                .clickable(role = Role.Button, onClick = onIncrement)
                                .padding(horizontal = 6.dp)
                                .testTag("grid_inc_${item.medicineId}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = localizeDigits("+10", language),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = NumericMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 11.sp,
                                ),
                                color = extendedColors.stepperButtonContent,
                                maxLines = 1,
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (item.discountPercent > 0) extendedColors.warningAccent.copy(alpha = 0.14f) else extendedColors.inputWellBg,
                    border = BorderStroke(
                        1.dp,
                        if (item.discountPercent > 0) extendedColors.warningAccent.copy(alpha = 0.6f) else extendedColors.cardBorder,
                    ),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                    ) {
                        BasicTextField(
                            value = discountFieldValue,
                            onValueChange = { nv ->
                                val digits = normalizeAsciiDigits(nv.text).filter { it.isDigit() }.take(3)
                                val clamped = if (digits.isEmpty()) "" else (digits.toIntOrNull() ?: 0).coerceIn(0, 100).toString()
                                val display = localizeDigits(clamped, language)
                                discountFieldValue = nv.copy(text = display, selection = TextRange(display.length))
                                onDiscountPercentChange(clamped)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            cursorBrush = SolidColor(extendedColors.warningAccent),
                            textStyle = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (item.discountPercent > 0) extendedColors.warningAccent else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            ),
                            modifier = Modifier
                                .width(24.dp)
                                .testTag("grid_discount_input_${item.medicineId}"),
                        )
                        Text(
                            text = "%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (item.discountPercent > 0) extendedColors.warningAccent else extendedColors.mutedLabel,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickCounterCartCard(
    item: CartLineItem,
    language: AppLanguage,
    strings: LocalizedStrings,
    onUnitToggle: () -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onQuantityTextChange: (String) -> Unit,
    onDiscountPercentChange: (String) -> Unit,
    onRemove: () -> Unit,
) {
    val extendedColors = LocalSonaliColors.current
    val layoutSpec = LocalLayoutThemeSpec.current
    val focusManager = LocalFocusManager.current

    val initialQtyText = remember(item.medicineId, language) { formatLocalizedInt(item.quantity, language) }
    val initialDiscText = remember(item.medicineId, language) { formatLocalizedInt(item.discountPercent, language) }

    var qtyFieldValue by remember(item.medicineId) {
        mutableStateOf(TextFieldValue(initialQtyText, TextRange(initialQtyText.length)))
    }
    var discountFieldValue by remember(item.medicineId) {
        mutableStateOf(TextFieldValue(initialDiscText, TextRange(initialDiscText.length)))
    }

    LaunchedEffect(item.quantity, language) {
        val target = formatLocalizedInt(item.quantity, language)
        if (qtyFieldValue.text != target) {
            qtyFieldValue = TextFieldValue(target, TextRange(target.length))
        }
    }
    LaunchedEffect(item.discountPercent, language) {
        val target = formatLocalizedInt(item.discountPercent, language)
        if (discountFieldValue.text != target) {
            discountFieldValue = TextFieldValue(target, TextRange(target.length))
        }
    }

    val formLabel = when (item.formType) {
        MedicineForm.TABLET -> strings.formTablet
        MedicineForm.CAPSULE -> strings.formCapsule
        MedicineForm.SYRUP -> strings.formSyrup
    }

    Surface(
        shape = RoundedCornerShape(layoutSpec.cardCornerDp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, layoutSpec.badgeAccent.copy(alpha = 0.45f)),
        modifier = Modifier
            .width(236.dp)
            .testTag("counter_cart_item_${item.medicineId}"),
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    ProductThumbnail(
                        imagePath = item.imagePath,
                        formType = item.formType,
                        contentDescription = formLabel,
                        size = 26.dp,
                        cornerRadius = 7.dp,
                        testTagName = "counter_thumb_${item.medicineId}",
                    )
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                }
                IconButton(
                    onClick = onRemove,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .testTag("counter_remove_${item.medicineId}"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = strings.removeItem,
                        tint = extendedColors.mutedLabel,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = extendedColors.pillBackground,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onUnitToggle),
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                        Text(
                            text = if (item.unitMode == UnitMode.PATA) strings.unitPata else strings.unitPiece,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = extendedColors.badgePositiveText,
                        )
                    }
                }
                Text(
                    text = formatLocalizedCurrency(item.lineTotalCents, language),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = NumericMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = extendedColors.priceHighlight,
                    modifier = Modifier.testTag("counter_total_${item.medicineId}"),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.weight(1f),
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
                            .testTag("counter_dec_${item.medicineId}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = localizeDigits("-10", language),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                            ),
                            color = extendedColors.stepperButtonContent,
                            maxLines = 1,
                        )
                    }

                    BasicTextField(
                        value = qtyFieldValue,
                        onValueChange = { nv ->
                            val ascii = normalizeAsciiDigits(nv.text).filter { it.isDigit() }.take(5)
                            val display = localizeDigits(ascii, language)
                            qtyFieldValue = nv.copy(text = display, selection = TextRange(display.length))
                            onQuantityTextChange(ascii)
                        },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Next),
                        keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                        cursorBrush = SolidColor(extendedColors.priceHighlight),
                        textStyle = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(vertical = 12.dp)
                            .testTag("counter_qty_${item.medicineId}"),
                    )

                    val increaseCd = stringResource(R.string.cd_increase_qty)
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(extendedColors.stepperButtonBg)
                            .semantics { this.contentDescription = increaseCd }
                            .clickable(role = Role.Button, onClick = onIncrement)
                            .testTag("counter_inc_${item.medicineId}"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = localizeDigits("+10", language),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                            ),
                            color = extendedColors.stepperButtonContent,
                            maxLines = 1,
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (item.discountPercent > 0) extendedColors.warningAccent.copy(alpha = 0.14f) else extendedColors.inputWellBg,
                    border = BorderStroke(
                        1.dp,
                        if (item.discountPercent > 0) extendedColors.warningAccent.copy(alpha = 0.6f) else extendedColors.cardBorder,
                    ),
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .padding(horizontal = 6.dp, vertical = 6.dp),
                    ) {
                        BasicTextField(
                            value = discountFieldValue,
                            onValueChange = { nv ->
                                val digits = normalizeAsciiDigits(nv.text).filter { it.isDigit() }.take(3)
                                val clamped = if (digits.isEmpty()) "" else (digits.toIntOrNull() ?: 0).coerceIn(0, 100).toString()
                                val display = localizeDigits(clamped, language)
                                discountFieldValue = nv.copy(text = display, selection = TextRange(display.length))
                                onDiscountPercentChange(clamped)
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                            cursorBrush = SolidColor(extendedColors.warningAccent),
                            textStyle = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                color = if (item.discountPercent > 0) extendedColors.warningAccent else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            ),
                            modifier = Modifier
                                .width(24.dp)
                                .testTag("counter_discount_input_${item.medicineId}"),
                        )
                        Text(
                            text = "%",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (item.discountPercent > 0) extendedColors.warningAccent else extendedColors.mutedLabel,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QuickCatalogTile(
    medicine: CatalogMedicine,
    inCartQty: Int,
    language: AppLanguage,
    strings: LocalizedStrings,
    onClick: () -> Unit,
    tagPrefix: String,
) {
    val extendedColors = LocalSonaliColors.current
    val layoutSpec = LocalLayoutThemeSpec.current
    val formLabel = when (medicine.formType) {
        MedicineForm.TABLET -> strings.formTablet
        MedicineForm.CAPSULE -> strings.formCapsule
        MedicineForm.SYRUP -> strings.formSyrup
    }
    val categoryPalette = extendedColors.categoryPaletteFor(medicine.formType)

    Surface(
        shape = RoundedCornerShape(layoutSpec.cardCornerDp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = if (inCartQty > 0) layoutSpec.badgeAccent.copy(alpha = 0.65f) else categoryPalette.border,
        ),
        modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 96.dp)
            .clip(RoundedCornerShape(layoutSpec.cardCornerDp))
            .clickable(onClick = onClick)
            .testTag("${tagPrefix}_${medicine.id}"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ProductThumbnail(
                    imagePath = medicine.imagePath,
                    formType = medicine.formType,
                    contentDescription = formLabel,
                    size = 32.dp,
                    cornerRadius = 8.dp,
                    testTagName = "${tagPrefix}_thumb_${medicine.id}",
                )
                if (inCartQty > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = extendedColors.brightAddBg,
                    ) {
                        Text(
                            text = "x${formatLocalizedInt(inCartQty, language)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = extendedColors.brightAddText,
                            modifier = Modifier
                                .padding(horizontal = 7.dp, vertical = 2.dp)
                                .testTag("${tagPrefix}_badge_${medicine.id}"),
                        )
                    }
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = strings.addProductCd,
                        tint = extendedColors.priceHighlight,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }

            Text(
                text = medicine.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = localizeDigits(medicine.formattedPower, language),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = NumericMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = extendedColors.mutedLabel,
                    maxLines = 1,
                )
                Text(
                    text = formatLocalizedCurrency(medicine.sellingPriceCents, language),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontFamily = NumericMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = extendedColors.priceHighlight,
                )
            }
        }
    }
}
