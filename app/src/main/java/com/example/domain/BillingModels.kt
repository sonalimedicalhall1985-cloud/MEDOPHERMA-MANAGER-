package com.example.domain

import androidx.compose.runtime.Immutable

enum class AppLanguage {
    BN,
    EN,
}

enum class MainDestination {
    HOME,
    BILL,
    DASHBOARD,
    DUES,
    SETTINGS,
}

enum class PosLayoutTheme {
    COMPACT_LIST,
    TWO_COLUMN_GRID,
    QUICK_COUNTER;

    fun next(): PosLayoutTheme = when (this) {
        COMPACT_LIST -> TWO_COLUMN_GRID
        TWO_COLUMN_GRID -> QUICK_COUNTER
        QUICK_COUNTER -> COMPACT_LIST
    }
}

enum class ThermalPaperWidth(
    val widthMm: Int,
    val widthMils: Int,
    val pageWidthPt: Int,
    val horizontalMarginPt: Float,
) {
    MM_80(
        widthMm = 80,
        widthMils = 3150,
        pageWidthPt = 227,
        horizontalMarginPt = 10f,
    ),
    MM_58(
        widthMm = 58,
        widthMils = 2283,
        pageWidthPt = 164,
        horizontalMarginPt = 8f,
    ),
}

enum class MedicineForm {
    TABLET,
    CAPSULE,
    SYRUP,
}

enum class UnitMode(val multiplier: Int) {
    PIECE(1),
    PATA(10),
}

enum class CustomerType {
    PAIKARI,
    REGULAR,
}

enum class DiscountMode {
    PERCENTAGE,
    AMOUNT,
}

enum class BillMode {
    CASH,
    CREDIT,
}

@Immutable
data class CustomerInfo(
    val name: String = "",
    val address: String = "",
    val mobile: String = "",
)

@Immutable
data class CatalogMedicine(
    val id: Long,
    val name: String,
    val powerNumber: String,
    val formType: MedicineForm,
    val sellingPriceCents: Long,
    val barcode: String = "",
    val imagePath: String = "",
) {
    val formattedPower: String
        get() = formatPowerWithUnit(powerNumber, formType)
}

@Immutable
data class CartLineItem(
    val medicineId: Long,
    val name: String,
    val powerNumber: String,
    val formType: MedicineForm,
    val sellingPriceCents: Long,
    val quantity: Int,
    val unitMode: UnitMode = UnitMode.PIECE,
    val discountPercent: Int = 0,
    val imagePath: String = "",
) {
    val formattedPower: String
        get() = formatPowerWithUnit(powerNumber, formType)

    val effectivePieceCount: Int
        get() = quantity.coerceAtLeast(0) * unitMode.multiplier

    val grossLineCents: Long
        get() = BillingCalculator.grossLineTotalCents(sellingPriceCents, quantity, unitMode)

    val discountLineCents: Long
        get() = BillingCalculator.lineDiscountCents(grossLineCents, discountPercent)

    val lineTotalCents: Long
        get() = BillingCalculator.lineTotalCents(sellingPriceCents, quantity, unitMode, discountPercent)
}

fun formatPowerWithUnit(powerNumber: String, formType: MedicineForm): String {
    val clean = powerNumber.trim()
    if (clean.isEmpty()) return ""
    val unit = when (formType) {
        MedicineForm.TABLET, MedicineForm.CAPSULE -> "mg"
        MedicineForm.SYRUP -> "ml"
    }
    return if (clean.endsWith(unit, ignoreCase = true)) clean else "$clean$unit"
}

@Immutable
data class BillSettlement(
    val subtotalCents: Long,
    val discountCents: Long,
    val finalTotalCents: Long,
    val cashTenderedCents: Long,
    val dueCents: Long,
    val returnCents: Long,
    val discountPercentApplied: Int,
    val isPaid: Boolean,
)

@Immutable
data class DecryptedInvoice(
    val id: Long,
    val invoiceNumber: String,
    val createdAt: Long,
    val customer: CustomerInfo,
    val customerType: CustomerType,
    val discountMode: DiscountMode,
    val items: List<CartLineItem>,
    val subtotalCents: Long,
    val discountCents: Long,
    val totalNetCents: Long,
    val paidCents: Long,
    val dueCents: Long,
    val returnCents: Long,
    val overallDiscountPercent: Int,
    val isPaid: Boolean,
    val isDraft: Boolean = false,
    val isReturned: Boolean = false,
    val returnedCents: Long = 0L,
    val isEncryptedWithKeystore: Boolean,
    val billMode: BillMode = BillMode.CASH,
    val isCashLocked: Boolean = false,
)

data class ActiveBillingSession(
    val isOnBillPage: Boolean,
    val hasSavedCustomer: Boolean,
    val customer: CustomerInfo,
    val cartItems: List<CartLineItem>,
    val customerType: CustomerType,
    val discountMode: DiscountMode,
    val discountInputText: String,
    val cashTenderedText: String,
    val billMode: BillMode = BillMode.CASH,
    val editingInvoiceId: Long? = null,
    val editingInvoiceNumber: String? = null,
    val updatedAt: Long = System.currentTimeMillis(),
)

@Immutable
data class DashboardSummary(
    val todaySalesCents: Long = 0L,
    val todayCollectedCents: Long = 0L,
    val todayDueCents: Long = 0L,
    val todayBillCount: Int = 0,
    val todayPaikariCount: Int = 0,
    val todayRegularCount: Int = 0,
    val overallTotalDueCents: Long = 0L,
    val collectionPercent: Int = 100,
    val savedBillsCount: Int = 0,
    val draftBillsCount: Int = 0,
    val dueInvoices: List<DecryptedInvoice> = emptyList(),
)
