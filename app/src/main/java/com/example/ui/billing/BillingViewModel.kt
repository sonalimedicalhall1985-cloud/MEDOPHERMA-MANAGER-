package com.example.ui.billing

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.PharmacyRepository
import com.example.data.preferences.AppPreferencesRepository
import com.example.domain.ActiveBillingSession
import com.example.domain.AppLanguage
import com.example.domain.BillMode
import com.example.domain.BillSettlement
import com.example.domain.BillingCalculator
import com.example.domain.CartLineItem
import com.example.domain.CatalogMedicine
import com.example.domain.CustomerInfo
import com.example.domain.CustomerType
import com.example.domain.DashboardSummary
import com.example.domain.DecryptedInvoice
import com.example.domain.DiscountMode
import com.example.domain.MainDestination
import com.example.domain.MedicineForm
import com.example.domain.PosLayoutTheme
import com.example.domain.ThermalPaperWidth
import com.example.domain.UnitMode
import com.example.ui.billing.components.filterDecimalCurrency
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ActiveModal {
    NONE,
    ADD_PRODUCT,
    BARCODE_SCANNER,
    FINISH_BILL,
    DASHBOARD,
    HISTORY,
    SETTINGS,
    COMPANY_ORDERS_PREVIEW,
    MEDICINE_CATALOG,
}

enum class PendingExitTarget {
    NONE,
    EXIT_APP,
    CUSTOMER_SCREEN,
}

@Immutable
data class BillingUiState(
    val isLoading: Boolean = true,
    val currentDestination: MainDestination = MainDestination.HOME,
    val customer: CustomerInfo = CustomerInfo(),
    val hasSavedCustomer: Boolean = false,
    val isCustomerScreenVisible: Boolean = false,
    val pendingExitTarget: PendingExitTarget = PendingExitTarget.NONE,
    val cartItems: List<CartLineItem> = emptyList(),
    val cartQuantityById: Map<Long, Int> = emptyMap(),
    val catalogMedicines: List<CatalogMedicine> = emptyList(),
    val bottomSearchQuery: String = "",
    val filteredCatalog: List<CatalogMedicine> = emptyList(),
    val subtotalCents: Long = 0L,
    val customerType: CustomerType = CustomerType.REGULAR,
    val discountMode: DiscountMode = DiscountMode.AMOUNT,
    val discountInputText: String = "0",
    val cashTenderedText: String = "",
    val billMode: BillMode = BillMode.CASH,
    val previewCashBillNumber: String = "",
    val settlement: BillSettlement = BillSettlement(0L, 0L, 0L, 0L, 0L, 0L, 0, true),
    val editingInvoiceId: Long? = null,
    val editingInvoiceNumber: String? = null,
    val activeDueInvoice: DecryptedInvoice? = null,
    val activeReturnInvoice: DecryptedInvoice? = null,
    val addProductPrefillName: String = "",
    val addProductPrefillBarcode: String = "",
    val editingCatalogMedicine: CatalogMedicine? = null,
    val pendingUnknownBarcode: String? = null,
    val continuousScanEnabled: Boolean = false,
    val lastScannedFeedback: String? = null,
    val scrollToTopTrigger: Int = 0,
    val recentInvoices: List<DecryptedInvoice> = emptyList(),
    val dashboardSummary: DashboardSummary = DashboardSummary(),
    val liveOnlineOrderPending: Boolean = true,
    val isDarkTheme: Boolean = false,
    val language: AppLanguage = AppLanguage.EN,
    val layoutTheme: PosLayoutTheme = PosLayoutTheme.COMPACT_LIST,
    val thermalPaperWidth: ThermalPaperWidth = ThermalPaperWidth.MM_80,
    val setupGuideDismissed: Boolean = false,
    val activeModal: ActiveModal = ActiveModal.NONE,
    val lastSavedInvoice: DecryptedInvoice? = null,
    val statusMessage: String? = null,
)

private data class InternalBillingState(
    val isInitialized: Boolean = false,
    val currentDestination: MainDestination = MainDestination.HOME,
    val customer: CustomerInfo = CustomerInfo(),
    val hasSavedCustomer: Boolean = false,
    val isCustomerScreenVisible: Boolean = false,
    val pendingExitTarget: PendingExitTarget = PendingExitTarget.NONE,
    val cartItems: List<CartLineItem> = emptyList(),
    val bottomSearchQuery: String = "",
    val customerType: CustomerType = CustomerType.REGULAR,
    val discountMode: DiscountMode = DiscountMode.AMOUNT,
    val discountInputText: String = "0",
    val cashTenderedText: String = "",
    val billMode: BillMode = BillMode.CASH,
    val previewCashBillNumber: String = "",
    val editingInvoiceId: Long? = null,
    val editingInvoiceNumber: String? = null,
    val activeDueInvoiceId: Long? = null,
    val activeReturnInvoiceId: Long? = null,
    val returnToModalAfterDialog: ActiveModal = ActiveModal.NONE,
    val addProductPrefillName: String = "",
    val addProductPrefillBarcode: String = "",
    val editingCatalogMedicine: CatalogMedicine? = null,
    val pendingUnknownBarcode: String? = null,
    val continuousScanEnabled: Boolean = false,
    val lastScannedFeedback: String? = null,
    val scrollToTopTrigger: Int = 0,
    val liveOnlineOrderPending: Boolean = true,
    val activeModal: ActiveModal = ActiveModal.NONE,
    val lastSavedInvoice: DecryptedInvoice? = null,
    val statusMessage: String? = null,
)

class BillingViewModel(
    private val pharmacyRepository: PharmacyRepository,
    private val preferencesRepository: AppPreferencesRepository,
) : ViewModel() {

    private val internalState = MutableStateFlow(InternalBillingState())

    val uiState: StateFlow<BillingUiState> = combine(
        internalState,
        pharmacyRepository.catalogMedicines,
        pharmacyRepository.recentInvoices,
        preferencesRepository.preferencesFlow,
    ) { state, catalog, invoices, prefs ->
        val query = state.bottomSearchQuery.trim().lowercase(Locale.US)
        val filtered = if (query.isEmpty()) {
            catalog
        } else {
            catalog.filter {
                it.name.lowercase(Locale.US).contains(query) ||
                    it.formattedPower.lowercase(Locale.US).contains(query) ||
                    it.powerNumber.lowercase(Locale.US).contains(query) ||
                    (it.barcode.isNotBlank() && it.barcode.lowercase(Locale.US).contains(query))
            }
        }

        val enteredCashCents = BillingCalculator.parseTakaToCents(state.cashTenderedText)
        val prelimSettlement = BillingCalculator.calculateSettlement(
            items = state.cartItems,
            discountMode = state.discountMode,
            discountInputText = state.discountInputText,
            cashTenderedCents = enteredCashCents,
        )
        val effectiveCashCents = if (
            state.billMode == BillMode.CASH &&
            state.cashTenderedText.isBlank() &&
            prelimSettlement.finalTotalCents > 0L
        ) {
            prelimSettlement.finalTotalCents
        } else {
            enteredCashCents
        }
        val settlement = BillingCalculator.calculateSettlement(
            items = state.cartItems,
            discountMode = state.discountMode,
            discountInputText = state.discountInputText,
            cashTenderedCents = effectiveCashCents,
        )
        val dashboardSummary = BillingCalculator.calculateDashboardSummary(invoices)
        val activeDueInvoice = state.activeDueInvoiceId?.let { id -> invoices.firstOrNull { it.id == id } }
        val activeReturnInvoice = state.activeReturnInvoiceId?.let { id -> invoices.firstOrNull { it.id == id } }
        val cartQuantityById = state.cartItems.associate { it.medicineId to it.quantity }

        BillingUiState(
            isLoading = !state.isInitialized,
            currentDestination = state.currentDestination,
            customer = state.customer,
            hasSavedCustomer = state.hasSavedCustomer,
            isCustomerScreenVisible = state.isCustomerScreenVisible,
            pendingExitTarget = state.pendingExitTarget,
            cartItems = state.cartItems,
            cartQuantityById = cartQuantityById,
            catalogMedicines = catalog,
            bottomSearchQuery = state.bottomSearchQuery,
            filteredCatalog = filtered,
            subtotalCents = settlement.subtotalCents,
            customerType = state.customerType,
            discountMode = state.discountMode,
            discountInputText = state.discountInputText,
            cashTenderedText = state.cashTenderedText,
            billMode = state.billMode,
            previewCashBillNumber = state.previewCashBillNumber,
            settlement = settlement,
            editingInvoiceId = state.editingInvoiceId,
            editingInvoiceNumber = state.editingInvoiceNumber,
            activeDueInvoice = activeDueInvoice,
            activeReturnInvoice = activeReturnInvoice,
            addProductPrefillName = state.addProductPrefillName,
            addProductPrefillBarcode = state.addProductPrefillBarcode,
            editingCatalogMedicine = state.editingCatalogMedicine,
            pendingUnknownBarcode = state.pendingUnknownBarcode,
            continuousScanEnabled = state.continuousScanEnabled,
            lastScannedFeedback = state.lastScannedFeedback,
            scrollToTopTrigger = state.scrollToTopTrigger,
            recentInvoices = invoices,
            dashboardSummary = dashboardSummary,
            liveOnlineOrderPending = state.liveOnlineOrderPending,
            isDarkTheme = prefs.isDarkTheme,
            language = prefs.language,
            layoutTheme = prefs.layoutTheme,
            thermalPaperWidth = prefs.thermalPaperWidth,
            setupGuideDismissed = prefs.setupGuideDismissed,
            activeModal = state.activeModal,
            lastSavedInvoice = state.lastSavedInvoice,
            statusMessage = state.statusMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = BillingUiState(),
    )

    init {
        viewModelScope.launch {
            pharmacyRepository.ensureSeeded()
            val savedSession = pharmacyRepository.loadActiveSession()
            val nextCashNo = pharmacyRepository.generateNextCashBillNumber()
            if (savedSession != null) {
                internalState.update { state ->
                    if (state.isInitialized) state
                    else state.copy(
                        isInitialized = true,
                        currentDestination = if (savedSession.isOnBillPage) MainDestination.BILL else MainDestination.HOME,
                        customer = savedSession.customer,
                        hasSavedCustomer = savedSession.hasSavedCustomer,
                        isCustomerScreenVisible = false,
                        cartItems = savedSession.cartItems,
                        customerType = savedSession.customerType,
                        discountMode = savedSession.discountMode,
                        discountInputText = savedSession.discountInputText,
                        cashTenderedText = savedSession.cashTenderedText,
                        billMode = savedSession.billMode,
                        previewCashBillNumber = nextCashNo,
                        editingInvoiceId = savedSession.editingInvoiceId,
                        editingInvoiceNumber = savedSession.editingInvoiceNumber,
                    )
                }
            } else {
                val seededCatalog = pharmacyRepository.catalogMedicines.first { it.isNotEmpty() }
                val starterCart = pharmacyRepository.buildDefaultStarterCart(seededCatalog)
                internalState.update { state ->
                    if (state.isInitialized) state
                    else state.copy(
                        isInitialized = true,
                        cartItems = starterCart,
                        previewCashBillNumber = nextCashNo,
                    )
                }
            }
        }

        // Continuously auto-save active billing session across device reboots / kills
        viewModelScope.launch {
            internalState
                .map(::buildActiveSessionSnapshot)
                .distinctUntilChanged()
                .collectLatest { session ->
                    if (session != null) {
                        pharmacyRepository.saveActiveSession(session)
                    }
                }
        }
    }

    private fun refreshPreviewCashBillNumber() {
        viewModelScope.launch {
            val nextNumber = pharmacyRepository.generateNextCashBillNumber()
            internalState.update { it.copy(previewCashBillNumber = nextNumber) }
        }
    }

    private fun buildActiveSessionSnapshot(state: InternalBillingState): ActiveBillingSession? {
        if (!state.isInitialized) {
            return null
        }
        return ActiveBillingSession(
            isOnBillPage = state.currentDestination == MainDestination.BILL,
            hasSavedCustomer = state.hasSavedCustomer,
            customer = state.customer,
            cartItems = state.cartItems,
            customerType = state.customerType,
            discountMode = state.discountMode,
            discountInputText = state.discountInputText,
            cashTenderedText = state.cashTenderedText,
            billMode = state.billMode,
            editingInvoiceId = state.editingInvoiceId,
            editingInvoiceNumber = state.editingInvoiceNumber,
        )
    }

    // --- 5-Tab Navigation & Home Quick Actions ---

    fun navigateTo(destination: MainDestination) {
        internalState.update { state ->
            state.copy(
                currentDestination = destination,
                isCustomerScreenVisible = false,
                activeModal = ActiveModal.NONE,
            )
        }
    }

    fun searchFromHomeAndOpenBill(query: String) {
        internalState.update { state ->
            state.copy(
                currentDestination = MainDestination.BILL,
                bottomSearchQuery = query,
                isCustomerScreenVisible = false,
                activeModal = ActiveModal.NONE,
            )
        }
    }

    fun markOnlineOrderDelivered(message: String) {
        internalState.update { state ->
            state.copy(
                liveOnlineOrderPending = false,
                statusMessage = message,
            )
        }
    }

    fun loadOnlineOrderAndBuildPayload(): PrintableReceiptPayload {
        val currentCatalog = uiState.value.catalogMedicines
        val napa = currentCatalog.firstOrNull { it.name.contains("Napa Extra", ignoreCase = true) }
        val seclo = currentCatalog.firstOrNull { it.name.contains("Seclo", ignoreCase = true) }
        val items = listOfNotNull(
            napa?.let {
                CartLineItem(
                    medicineId = it.id,
                    name = it.name,
                    powerNumber = it.powerNumber,
                    formType = it.formType,
                    sellingPriceCents = it.sellingPriceCents,
                    quantity = DEFAULT_QTY,
                    imagePath = it.imagePath,
                )
            },
            seclo?.let {
                CartLineItem(
                    medicineId = it.id,
                    name = it.name,
                    powerNumber = it.powerNumber,
                    formType = it.formType,
                    sellingPriceCents = it.sellingPriceCents,
                    quantity = DEFAULT_QTY,
                    imagePath = it.imagePath,
                )
            },
        )
        val total = items.sumOf { it.lineTotalCents }
        return PrintableReceiptPayload(
            invoiceNumber = "ON-104",
            timestamp = System.currentTimeMillis(),
            customer = CustomerInfo(name = "Online Customer #104", address = "Niamati", mobile = "01700000104"),
            items = items,
            subtotalCents = total,
            discountCents = 0L,
            totalCents = total,
            paidCents = total,
            dueCents = 0L,
            returnCents = 0L,
            isDraft = false,
            customerType = CustomerType.REGULAR,
        )
    }

    // --- Customer Details Gate & Exit Permission Lock ---

    fun saveCustomerDetails(info: CustomerInfo, customerType: CustomerType) {
        val resolvedName = info.name.trim().ifEmpty { DEFAULT_WALK_IN_CUSTOMER }
        val sanitized = info.copy(
            name = resolvedName,
            address = info.address.trim(),
            mobile = info.mobile.trim(),
        )
        internalState.update { state ->
            val nextDiscountMode = if (customerType == CustomerType.PAIKARI) {
                DiscountMode.PERCENTAGE
            } else {
                DiscountMode.AMOUNT
            }
            state.copy(
                customer = sanitized,
                customerType = customerType,
                discountMode = nextDiscountMode,
                hasSavedCustomer = true,
                isCustomerScreenVisible = false,
                currentDestination = MainDestination.BILL,
                pendingExitTarget = PendingExitTarget.NONE,
            )
        }
    }

    fun updateActiveCustomerName(name: String) {
        internalState.update { state ->
            state.copy(
                customer = state.customer.copy(name = name),
                hasSavedCustomer = true,
            )
        }
    }

    fun updateActiveCustomerMobile(mobile: String) {
        val cleaned = mobile.filter { it.isDigit() || it == '+' || it == '-' || it == ' ' }.take(18)
        internalState.update { state ->
            state.copy(
                customer = state.customer.copy(mobile = cleaned),
                hasSavedCustomer = true,
            )
        }
    }

    fun requestExitApp() {
        internalState.update { it.copy(pendingExitTarget = PendingExitTarget.EXIT_APP) }
    }

    fun requestOpenCustomerScreen() {
        internalState.update {
            it.copy(
                isCustomerScreenVisible = true,
                activeModal = ActiveModal.NONE,
                pendingExitTarget = PendingExitTarget.NONE,
            )
        }
    }

    fun dismissExitConfirm() {
        internalState.update { it.copy(pendingExitTarget = PendingExitTarget.NONE) }
    }

    fun confirmExitPermission(onExitApp: () -> Unit) {
        val target = internalState.value.pendingExitTarget
        internalState.update { it.copy(pendingExitTarget = PendingExitTarget.NONE) }
        when (target) {
            PendingExitTarget.EXIT_APP -> {
                val snapshot = buildActiveSessionSnapshot(internalState.value)
                viewModelScope.launch {
                    if (snapshot != null) {
                        pharmacyRepository.saveActiveSession(snapshot)
                    }
                    onExitApp()
                }
            }
            PendingExitTarget.CUSTOMER_SCREEN -> {
                internalState.update {
                    it.copy(
                        isCustomerScreenVisible = true,
                        activeModal = ActiveModal.NONE,
                    )
                }
            }
            PendingExitTarget.NONE -> Unit
        }
    }

    fun cancelCustomerEditor() {
        internalState.update { state ->
            if (state.hasSavedCustomer) {
                state.copy(isCustomerScreenVisible = false)
            } else {
                state
            }
        }
    }

    // --- Product Quantity (+/-10), Discount %, & Piece/Pata Mutations ---

    fun incrementQuantity(medicineId: Long) {
        internalState.update { state ->
            state.copy(
                cartItems = state.cartItems.map { item ->
                    if (item.medicineId == medicineId) {
                        item.copy(quantity = (item.quantity + STEP_TEN).coerceAtMost(99_999))
                    } else {
                        item
                    }
                },
            )
        }
    }

    fun decrementQuantity(medicineId: Long) {
        internalState.update { state ->
            state.copy(
                cartItems = state.cartItems.map { item ->
                    if (item.medicineId == medicineId) {
                        item.copy(quantity = (item.quantity - STEP_TEN).coerceAtLeast(0))
                    } else {
                        item
                    }
                },
            )
        }
    }

    fun setItemQuantityFromText(medicineId: Long, rawText: String) {
        val digits = normalizeAsciiDigits(rawText).filter { it.isDigit() }.take(5)
        val parsedQty = if (digits.isEmpty()) 0 else digits.toIntOrNull()?.coerceIn(0, 99_999) ?: 0
        internalState.update { state ->
            state.copy(
                cartItems = state.cartItems.map { item ->
                    if (item.medicineId == medicineId) item.copy(quantity = parsedQty) else item
                },
            )
        }
    }

    fun setItemDiscountPercent(medicineId: Long, rawText: String) {
        val digits = normalizeAsciiDigits(rawText).filter { it.isDigit() }.take(3)
        val parsed = if (digits.isEmpty()) 0 else (digits.toIntOrNull() ?: 0).coerceIn(0, 100)
        internalState.update { state ->
            state.copy(
                cartItems = state.cartItems.map { item ->
                    if (item.medicineId == medicineId) item.copy(discountPercent = parsed) else item
                },
            )
        }
    }

    fun setItemUnitMode(medicineId: Long, unitMode: UnitMode) {
        internalState.update { state ->
            state.copy(
                cartItems = state.cartItems.map { item ->
                    if (item.medicineId == medicineId) item.copy(unitMode = unitMode) else item
                },
            )
        }
    }

    fun removeFromCart(medicineId: Long) {
        internalState.update { state ->
            state.copy(cartItems = state.cartItems.filterNot { it.medicineId == medicineId })
        }
    }

    // --- Bottom Search (Direct Tap-to-Cart) & 4-Field Add Product ---

    fun updateBottomSearchQuery(query: String) {
        internalState.update { it.copy(bottomSearchQuery = query) }
    }

    fun addCatalogMedicineToCart(medicine: CatalogMedicine) {
        internalState.update { state ->
            val updatedItems = upsertCatalogMedicineInCart(state.cartItems, medicine)
            state.copy(
                cartItems = updatedItems,
                bottomSearchQuery = "",
                scrollToTopTrigger = state.scrollToTopTrigger + 1,
            )
        }
    }

    private fun upsertCatalogMedicineInCart(
        currentCart: List<CartLineItem>,
        medicine: CatalogMedicine,
    ): List<CartLineItem> {
        val existing = currentCart.firstOrNull { it.medicineId == medicine.id }
        return if (existing != null) {
            currentCart.map { item ->
                if (item.medicineId == medicine.id) {
                    item.copy(
                        quantity = (item.quantity + STEP_TEN).coerceAtMost(99_999),
                        imagePath = medicine.imagePath.ifBlank { item.imagePath },
                    )
                } else {
                    item
                }
            }
        } else {
            val newItem = CartLineItem(
                medicineId = medicine.id,
                name = medicine.name,
                powerNumber = medicine.powerNumber,
                formType = medicine.formType,
                sellingPriceCents = medicine.sellingPriceCents,
                quantity = DEFAULT_QTY,
                unitMode = UnitMode.PIECE,
                discountPercent = 0,
                imagePath = medicine.imagePath,
            )
            listOf(newItem) + currentCart
        }
    }

    fun openBarcodeScanner() {
        internalState.update {
            it.copy(
                activeModal = ActiveModal.BARCODE_SCANNER,
                pendingUnknownBarcode = null,
                lastScannedFeedback = null,
            )
        }
    }

    fun setContinuousScanEnabled(enabled: Boolean) {
        internalState.update { it.copy(continuousScanEnabled = enabled) }
    }

    fun onBarcodeScanned(
        rawBarcode: String,
        addedStatusFormatter: (String) -> String,
    ) {
        val normalized = rawBarcode.trim()
        if (normalized.isEmpty()) return

        val liveCatalog = uiState.value.catalogMedicines
        if (liveCatalog.isNotEmpty()) {
            resolveScannedBarcode(liveCatalog, normalized, addedStatusFormatter)
        } else {
            viewModelScope.launch {
                val catalog = pharmacyRepository.catalogMedicines.first()
                resolveScannedBarcode(catalog, normalized, addedStatusFormatter)
            }
        }
    }

    private fun resolveScannedBarcode(
        catalog: List<CatalogMedicine>,
        normalized: String,
        addedStatusFormatter: (String) -> String,
    ) {
        val matched = catalog.firstOrNull { med ->
            med.barcode.isNotBlank() && med.barcode.equals(normalized, ignoreCase = true)
        }
        if (matched != null) {
            val feedback = addedStatusFormatter(matched.name)
            internalState.update { state ->
                val updatedItems = upsertCatalogMedicineInCart(state.cartItems, matched)
                val stayInScanner = state.continuousScanEnabled
                state.copy(
                    cartItems = updatedItems,
                    bottomSearchQuery = "",
                    pendingUnknownBarcode = null,
                    lastScannedFeedback = if (stayInScanner) feedback else null,
                    activeModal = if (stayInScanner) ActiveModal.BARCODE_SCANNER else ActiveModal.NONE,
                    statusMessage = if (stayInScanner) null else feedback,
                    scrollToTopTrigger = state.scrollToTopTrigger + 1,
                )
            }
        } else {
            internalState.update { state ->
                state.copy(
                    activeModal = ActiveModal.BARCODE_SCANNER,
                    pendingUnknownBarcode = normalized,
                    lastScannedFeedback = null,
                )
            }
        }
    }

    fun dismissUnknownBarcodePrompt() {
        internalState.update { it.copy(pendingUnknownBarcode = null) }
    }

    fun startAddProductFromBarcode(barcode: String) {
        val clean = barcode.trim()
        internalState.update {
            it.copy(
                activeModal = ActiveModal.ADD_PRODUCT,
                addProductPrefillName = "",
                addProductPrefillBarcode = clean,
                editingCatalogMedicine = null,
                pendingUnknownBarcode = null,
                lastScannedFeedback = null,
            )
        }
    }

    fun openAddProductModal(prefillName: String = "", prefillBarcode: String = "") {
        internalState.update {
            it.copy(
                activeModal = ActiveModal.ADD_PRODUCT,
                addProductPrefillName = prefillName.trim(),
                addProductPrefillBarcode = prefillBarcode.trim(),
                editingCatalogMedicine = null,
                pendingUnknownBarcode = null,
                lastScannedFeedback = null,
            )
        }
    }

    fun openEditMedicineModal(medicine: CatalogMedicine) {
        internalState.update {
            it.copy(
                activeModal = ActiveModal.ADD_PRODUCT,
                addProductPrefillName = medicine.name,
                addProductPrefillBarcode = medicine.barcode,
                editingCatalogMedicine = medicine,
                pendingUnknownBarcode = null,
                lastScannedFeedback = null,
            )
        }
    }

    fun createAndAddProduct(
        name: String,
        powerNumber: String,
        formType: MedicineForm,
        sellingPriceText: String,
        barcode: String = "",
        imagePath: String = "",
    ) {
        val trimmedName = name.trim()
        if (trimmedName.isEmpty()) return
        val normalizedPriceText = normalizeAsciiDigits(sellingPriceText)
        val sellingPriceCents = BillingCalculator.parseTakaToCents(normalizedPriceText)
        if (sellingPriceCents <= 0L) return

        val editingTarget = internalState.value.editingCatalogMedicine
        viewModelScope.launch {
            if (editingTarget != null) {
                val updated = pharmacyRepository.updateMedicine(
                    id = editingTarget.id,
                    name = trimmedName,
                    powerNumber = powerNumber.trim(),
                    formType = formType,
                    sellingPriceCents = sellingPriceCents,
                    barcode = barcode.trim(),
                    imagePath = imagePath.trim(),
                )
                if (updated != null) {
                    internalState.update { state ->
                        val refreshedCart = state.cartItems.map { item ->
                            if (item.medicineId == updated.id) {
                                item.copy(
                                    name = updated.name,
                                    powerNumber = updated.powerNumber,
                                    formType = updated.formType,
                                    sellingPriceCents = updated.sellingPriceCents,
                                    imagePath = updated.imagePath,
                                )
                            } else {
                                item
                            }
                        }
                        state.copy(
                            cartItems = refreshedCart,
                            activeModal = ActiveModal.NONE,
                            addProductPrefillName = "",
                            addProductPrefillBarcode = "",
                            editingCatalogMedicine = null,
                            pendingUnknownBarcode = null,
                            lastScannedFeedback = null,
                        )
                    }
                }
            } else {
                val saved = pharmacyRepository.addMedicine(
                    name = trimmedName,
                    powerNumber = powerNumber.trim(),
                    formType = formType,
                    sellingPriceCents = sellingPriceCents,
                    barcode = barcode.trim(),
                    imagePath = imagePath.trim(),
                )
                internalState.update { state ->
                    val newItem = CartLineItem(
                        medicineId = saved.id,
                        name = saved.name,
                        powerNumber = saved.powerNumber,
                        formType = saved.formType,
                        sellingPriceCents = saved.sellingPriceCents,
                        quantity = DEFAULT_QTY,
                        unitMode = UnitMode.PIECE,
                        discountPercent = 0,
                        imagePath = saved.imagePath,
                    )
                    state.copy(
                        cartItems = listOf(newItem) + state.cartItems,
                        activeModal = ActiveModal.NONE,
                        addProductPrefillName = "",
                        addProductPrefillBarcode = "",
                        editingCatalogMedicine = null,
                        pendingUnknownBarcode = null,
                        lastScannedFeedback = null,
                        bottomSearchQuery = "",
                        scrollToTopTrigger = state.scrollToTopTrigger + 1,
                    )
                }
            }
        }
    }

    fun deleteCatalogMedicine(medicineId: Long, deletedMessage: String) {
        viewModelScope.launch {
            pharmacyRepository.deleteMedicine(medicineId)
            internalState.update { state ->
                state.copy(
                    cartItems = state.cartItems.filterNot { it.medicineId == medicineId },
                    activeModal = ActiveModal.NONE,
                    addProductPrefillName = "",
                    addProductPrefillBarcode = "",
                    editingCatalogMedicine = null,
                    statusMessage = deletedMessage,
                )
            }
        }
    }

    // --- End-of-Bill Discount, Drafts & Payment Sheet ---

    fun openFinishBillSheet() {
        refreshPreviewCashBillNumber()
        internalState.update { state ->
            if (state.cartItems.none { it.quantity > 0 }) state
            else state.copy(activeModal = ActiveModal.FINISH_BILL)
        }
    }

    fun onBillModeChange(mode: BillMode) {
        if (mode == BillMode.CASH) {
            refreshPreviewCashBillNumber()
        }
        internalState.update { state ->
            state.copy(billMode = mode)
        }
    }

    fun onCustomerTypeChange(type: CustomerType) {
        internalState.update { state ->
            when (type) {
                CustomerType.PAIKARI -> state.copy(
                    customerType = CustomerType.PAIKARI,
                    discountMode = DiscountMode.PERCENTAGE,
                )
                CustomerType.REGULAR -> state.copy(
                    customerType = CustomerType.REGULAR,
                    discountMode = DiscountMode.AMOUNT,
                )
            }
        }
    }

    fun onDiscountModeChange(mode: DiscountMode) {
        internalState.update { state ->
            if (state.customerType != CustomerType.PAIKARI) {
                state.copy(discountMode = DiscountMode.AMOUNT)
            } else {
                state.copy(discountMode = mode)
            }
        }
    }

    fun onDiscountInputChange(rawText: String) {
        internalState.update { state ->
            val sanitized = if (state.discountMode == DiscountMode.PERCENTAGE) {
                val digits = normalizeAsciiDigits(rawText).filter { it.isDigit() }.take(3)
                if (digits.isEmpty()) "" else (digits.toIntOrNull() ?: 0).coerceIn(0, 100).toString()
            } else {
                filterDecimalCurrency(rawText)
            }
            state.copy(discountInputText = sanitized)
        }
    }

    fun updateCashReceived(text: String) {
        internalState.update { it.copy(cashTenderedText = filterDecimalCurrency(text)) }
    }

    fun addQuickCashAmount(addCents: Long) {
        if (addCents <= 0L) return
        internalState.update { state ->
            val currentCents = BillingCalculator.parseTakaToCents(state.cashTenderedText)
            val updated = (currentCents + addCents).coerceAtMost(99_999_999L)
            state.copy(cashTenderedText = BillingCalculator.formatAmountPlain(updated))
        }
    }

    fun setExactCash() {
        val currentSettlement = uiState.value.settlement
        val exactText = BillingCalculator.formatAmountPlain(currentSettlement.finalTotalCents)
        internalState.update { it.copy(cashTenderedText = exactText) }
    }

    fun saveCurrentBill(
        savedMessage: String,
        updatedMessage: String = savedMessage,
        isDraft: Boolean = false,
        cashFullPaymentError: String? = null,
    ) {
        val snapshot = internalState.value
        val activeItems = snapshot.cartItems.filter { it.quantity > 0 }
        if (activeItems.isEmpty()) return
        val editTargetId = if (isDraft) null else snapshot.editingInvoiceId
        val existingInv = editTargetId?.let { id -> uiState.value.recentInvoices.firstOrNull { it.id == id } }
        if (existingInv != null && existingInv.isCashLocked && !isDraft) {
            return
        }

        val parsedCashCents = BillingCalculator.parseTakaToCents(snapshot.cashTenderedText)
        val preSettlement = BillingCalculator.calculateSettlement(
            items = activeItems,
            discountMode = snapshot.discountMode,
            discountInputText = snapshot.discountInputText,
            cashTenderedCents = parsedCashCents,
        )
        val isCashSale = !isDraft && snapshot.billMode == BillMode.CASH
        if (isCashSale && snapshot.cashTenderedText.isNotBlank() && parsedCashCents < preSettlement.finalTotalCents) {
            internalState.update {
                it.copy(statusMessage = cashFullPaymentError ?: "Cash bill requires full payment.")
            }
            return
        }
        val effectiveCashCents = if (isCashSale && snapshot.cashTenderedText.isBlank()) {
            preSettlement.finalTotalCents
        } else {
            parsedCashCents
        }

        val sanitizedCustomer = if (isCashSale) {
            snapshot.customer.copy(
                name = snapshot.customer.name.trim().ifEmpty { DEFAULT_CASH_CUSTOMER },
                address = "",
                mobile = snapshot.customer.mobile.trim(),
            )
        } else {
            snapshot.customer.copy(
                name = snapshot.customer.name.trim().ifEmpty { DEFAULT_WALK_IN_CUSTOMER },
                address = "",
                mobile = snapshot.customer.mobile.trim(),
            )
        }

        viewModelScope.launch {
            val savedInvoice = pharmacyRepository.saveEncryptedInvoice(
                customer = sanitizedCustomer,
                customerType = snapshot.customerType,
                discountMode = snapshot.discountMode,
                discountInputText = snapshot.discountInputText,
                items = activeItems,
                cashTenderedCents = effectiveCashCents,
                isDraft = isDraft,
                existingInvoiceId = editTargetId,
                billMode = snapshot.billMode,
            )
            internalState.update { state ->
                state.copy(
                    lastSavedInvoice = savedInvoice,
                    statusMessage = if (editTargetId != null) updatedMessage else savedMessage,
                    cartItems = emptyList(),
                    cashTenderedText = "",
                    discountInputText = DEFAULT_EXTRA_DISCOUNT,
                    billMode = BillMode.CASH,
                    editingInvoiceId = null,
                    editingInvoiceNumber = null,
                    activeModal = ActiveModal.NONE,
                )
            }
            refreshPreviewCashBillNumber()
        }
    }

    fun startEditInvoice(invoice: DecryptedInvoice, lockedMessage: String? = null) {
        if (invoice.isCashLocked) {
            internalState.update {
                it.copy(statusMessage = lockedMessage ?: "Cash bills are locked after saving and cannot be edited.")
            }
            return
        }
        val restoredDiscountText = when (invoice.discountMode) {
            DiscountMode.PERCENTAGE -> invoice.overallDiscountPercent.toString()
            DiscountMode.AMOUNT -> {
                if (invoice.discountCents > 0L) BillingCalculator.formatAmountPlain(invoice.discountCents)
                else DEFAULT_EXTRA_DISCOUNT
            }
        }
        val restoredCashText = if (invoice.paidCents > 0L) {
            BillingCalculator.formatAmountPlain(invoice.paidCents)
        } else {
            ""
        }
        internalState.update { state ->
            state.copy(
                customer = invoice.customer,
                hasSavedCustomer = true,
                isCustomerScreenVisible = false,
                cartItems = invoice.items,
                customerType = invoice.customerType,
                discountMode = invoice.discountMode,
                discountInputText = restoredDiscountText,
                cashTenderedText = restoredCashText,
                billMode = invoice.billMode,
                editingInvoiceId = invoice.id,
                editingInvoiceNumber = invoice.invoiceNumber,
                currentDestination = MainDestination.BILL,
                activeModal = ActiveModal.NONE,
                scrollToTopTrigger = state.scrollToTopTrigger + 1,
            )
        }
    }

    fun cancelEditInvoice() {
        internalState.update { state ->
            state.copy(
                cartItems = emptyList(),
                cashTenderedText = "",
                discountInputText = DEFAULT_EXTRA_DISCOUNT,
                billMode = BillMode.CASH,
                editingInvoiceId = null,
                editingInvoiceNumber = null,
            )
        }
    }

    fun openCollectDueDialog(invoice: DecryptedInvoice) {
        internalState.update { state ->
            state.copy(
                activeDueInvoiceId = invoice.id,
                returnToModalAfterDialog = state.activeModal,
                activeModal = ActiveModal.NONE,
            )
        }
    }

    fun closeCollectDueDialog() {
        internalState.update { state ->
            state.copy(
                activeDueInvoiceId = null,
                activeModal = state.returnToModalAfterDialog,
                returnToModalAfterDialog = ActiveModal.NONE,
            )
        }
    }

    fun collectDuePayment(
        invoice: DecryptedInvoice,
        amountText: String,
        successMessage: String,
    ) {
        val collectedCents = BillingCalculator.parseTakaToCents(amountText)
        if (collectedCents <= 0L) return
        viewModelScope.launch {
            pharmacyRepository.collectDuePayment(invoice.id, collectedCents)
            internalState.update { state ->
                state.copy(
                    activeDueInvoiceId = null,
                    activeModal = state.returnToModalAfterDialog,
                    returnToModalAfterDialog = ActiveModal.NONE,
                    statusMessage = successMessage,
                )
            }
        }
    }

    fun openReturnInvoiceDialog(invoice: DecryptedInvoice) {
        internalState.update { state ->
            state.copy(
                activeReturnInvoiceId = invoice.id,
                returnToModalAfterDialog = state.activeModal,
                activeModal = ActiveModal.NONE,
            )
        }
    }

    fun closeReturnInvoiceDialog() {
        internalState.update { state ->
            state.copy(
                activeReturnInvoiceId = null,
                activeModal = state.returnToModalAfterDialog,
                returnToModalAfterDialog = ActiveModal.NONE,
            )
        }
    }

    fun processInvoiceReturn(
        invoice: DecryptedInvoice,
        returnedQuantitiesByIndex: Map<Int, Int>,
        successMessage: String,
    ) {
        if (returnedQuantitiesByIndex.values.none { it > 0 }) return
        viewModelScope.launch {
            pharmacyRepository.processInvoiceReturn(invoice.id, returnedQuantitiesByIndex)
            internalState.update { state ->
                state.copy(
                    activeReturnInvoiceId = null,
                    activeModal = state.returnToModalAfterDialog,
                    returnToModalAfterDialog = ActiveModal.NONE,
                    statusMessage = successMessage,
                )
            }
        }
    }

    fun resumeDraft(draft: DecryptedInvoice, resumedMessage: String) {
        viewModelScope.launch {
            pharmacyRepository.deleteInvoice(draft.id)
            val restoredDiscountText = when (draft.discountMode) {
                DiscountMode.PERCENTAGE -> draft.overallDiscountPercent.toString()
                DiscountMode.AMOUNT -> {
                    if (draft.discountCents > 0L) BillingCalculator.formatAmountPlain(draft.discountCents)
                    else DEFAULT_EXTRA_DISCOUNT
                }
            }
            val restoredCashText = if (draft.paidCents > 0L) {
                BillingCalculator.formatAmountPlain(draft.paidCents)
            } else {
                ""
            }
            internalState.update { state ->
                state.copy(
                    customer = draft.customer,
                    hasSavedCustomer = true,
                    isCustomerScreenVisible = false,
                    cartItems = draft.items,
                    customerType = draft.customerType,
                    discountMode = draft.discountMode,
                    discountInputText = restoredDiscountText,
                    cashTenderedText = restoredCashText,
                    billMode = draft.billMode,
                    editingInvoiceId = null,
                    editingInvoiceNumber = null,
                    currentDestination = MainDestination.BILL,
                    activeModal = ActiveModal.NONE,
                    statusMessage = resumedMessage,
                    scrollToTopTrigger = state.scrollToTopTrigger + 1,
                )
            }
        }
    }

    fun deleteInvoice(id: Long) {
        viewModelScope.launch {
            pharmacyRepository.deleteInvoice(id)
        }
    }

    fun openModal(modal: ActiveModal) {
        internalState.update { it.copy(activeModal = modal) }
    }

    fun closeModal() {
        internalState.update {
            it.copy(
                activeModal = ActiveModal.NONE,
                addProductPrefillName = "",
                addProductPrefillBarcode = "",
                editingCatalogMedicine = null,
                pendingUnknownBarcode = null,
                lastScannedFeedback = null,
            )
        }
    }

    fun showStatusMessage(message: String) {
        internalState.update { it.copy(statusMessage = message) }
    }

    fun clearStatusMessage() {
        internalState.update { it.copy(statusMessage = null) }
    }

    fun toggleTheme(isDark: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setDarkTheme(isDark)
        }
    }

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            preferencesRepository.setLanguage(language)
        }
    }

    fun setLayoutTheme(theme: PosLayoutTheme) {
        viewModelScope.launch {
            preferencesRepository.setLayoutTheme(theme)
        }
    }

    fun cycleLayoutTheme() {
        val nextTheme = uiState.value.layoutTheme.next()
        setLayoutTheme(nextTheme)
    }

    fun setThermalPaperWidth(width: ThermalPaperWidth) {
        viewModelScope.launch {
            preferencesRepository.setThermalPaperWidth(width)
        }
    }

    fun setSetupGuideDismissed(dismissed: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setSetupGuideDismissed(dismissed)
        }
    }

    fun buildCurrentPrintablePayload(): PrintableReceiptPayload {
        val current = uiState.value
        val activeItems = current.cartItems.filter { it.quantity > 0 }
        val defaultInvoiceNo = if (current.billMode == BillMode.CASH) {
            current.previewCashBillNumber.ifBlank {
                "CB-${SimpleDateFormat("yyMMdd", Locale.US).format(Date())}-0001"
            }
        } else {
            "SM-${SimpleDateFormat("yyMMdd-HHmm", Locale.US).format(Date())}"
        }
        return PrintableReceiptPayload(
            invoiceNumber = current.editingInvoiceNumber ?: defaultInvoiceNo,
            timestamp = System.currentTimeMillis(),
            customer = if (current.billMode == BillMode.CASH && current.customer.name.isBlank()) {
                current.customer.copy(name = DEFAULT_CASH_CUSTOMER)
            } else {
                current.customer
            },
            items = activeItems,
            subtotalCents = current.settlement.subtotalCents,
            discountCents = current.settlement.discountCents,
            totalCents = current.settlement.finalTotalCents,
            paidCents = current.settlement.cashTenderedCents,
            dueCents = current.settlement.dueCents,
            returnCents = current.settlement.returnCents,
            isDraft = false,
            customerType = current.customerType,
        )
    }

    fun buildInvoicePrintablePayload(invoice: DecryptedInvoice): PrintableReceiptPayload {
        return PrintableReceiptPayload(
            invoiceNumber = invoice.invoiceNumber,
            timestamp = invoice.createdAt,
            customer = invoice.customer,
            items = invoice.items,
            subtotalCents = invoice.subtotalCents,
            discountCents = invoice.discountCents,
            totalCents = invoice.totalNetCents,
            paidCents = invoice.paidCents,
            dueCents = invoice.dueCents,
            returnCents = invoice.returnCents,
            isDraft = invoice.isDraft,
            customerType = invoice.customerType,
        )
    }

    fun formatReceiptText(invoice: DecryptedInvoice, language: AppLanguage): String {
        return ReceiptActionHelper.buildCustomerReceiptMessage(
            payload = buildInvoicePrintablePayload(invoice),
            language = language,
        )
    }

    companion object {
        const val DEFAULT_QTY = 30
        const val STEP_TEN = 10
        const val DEFAULT_EXTRA_DISCOUNT = "0"
        const val DEFAULT_WALK_IN_CUSTOMER = "Walk-in Customer"
        const val DEFAULT_CASH_CUSTOMER = "Cash Customer"
    }

    class Factory(
        private val pharmacyRepository: PharmacyRepository,
        private val preferencesRepository: AppPreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return BillingViewModel(pharmacyRepository, preferencesRepository) as T
        }
    }
}
