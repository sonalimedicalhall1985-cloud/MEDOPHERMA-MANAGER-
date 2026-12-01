package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode
import java.util.Locale

object BillingCalculator {

    private val hundred = BigDecimal(100)

    /**
     * Computes exact gross and net line totals using per-piece selling price,
     * unit mode (Piece = x1, Pata = x10), and per-product discount percentage.
     */
    fun grossLineTotalCents(
        sellingPriceCents: Long,
        quantity: Int,
        unitMode: UnitMode = UnitMode.PIECE,
    ): Long {
        if (quantity <= 0 || sellingPriceCents <= 0L) return 0L
        return sellingPriceCents * quantity.toLong() * unitMode.multiplier.toLong()
    }

    fun lineDiscountCents(
        grossCents: Long,
        discountPercent: Int,
    ): Long {
        val clamped = discountPercent.coerceIn(0, 100)
        if (grossCents <= 0L || clamped == 0) return 0L
        return BigDecimal(grossCents)
            .multiply(BigDecimal(clamped))
            .divide(hundred, 0, RoundingMode.HALF_UP)
            .toLong()
            .coerceIn(0L, grossCents)
    }

    fun lineTotalCents(
        sellingPriceCents: Long,
        quantity: Int,
        unitMode: UnitMode = UnitMode.PIECE,
        discountPercent: Int = 0,
    ): Long {
        val gross = grossLineTotalCents(sellingPriceCents, quantity, unitMode)
        if (gross <= 0L) return 0L
        return (gross - lineDiscountCents(gross, discountPercent)).coerceAtLeast(0L)
    }

    fun calculateSubtotalCents(items: List<CartLineItem>): Long {
        return items.filter { it.quantity > 0 }.sumOf { it.lineTotalCents }
    }

    /**
     * Applies a single bill-level discount (% or Tk amount) on the TOTAL subtotal,
     * then computes due and return from cash tendered.
     */
    fun calculateSettlement(
        items: List<CartLineItem>,
        discountMode: DiscountMode,
        discountInputText: String,
        cashTenderedCents: Long,
    ): BillSettlement {
        val subtotalCents = calculateSubtotalCents(items)
        val discountCents = if (subtotalCents <= 0L) {
            0L
        } else {
            when (discountMode) {
                DiscountMode.PERCENTAGE -> {
                    val pct = (discountInputText.trim().toIntOrNull() ?: 0).coerceIn(0, 100)
                    if (pct == 0) {
                        0L
                    } else {
                        BigDecimal(subtotalCents)
                            .multiply(BigDecimal(pct))
                            .divide(hundred, 0, RoundingMode.HALF_UP)
                            .toLong()
                            .coerceIn(0L, subtotalCents)
                    }
                }
                DiscountMode.AMOUNT -> {
                    parseTakaToCents(discountInputText).coerceIn(0L, subtotalCents)
                }
            }
        }

        val finalTotalCents = (subtotalCents - discountCents).coerceAtLeast(0L)
        val sanitizedCash = cashTenderedCents.coerceAtLeast(0L)
        val dueCents = (finalTotalCents - sanitizedCash).coerceAtLeast(0L)
        val returnCents = (sanitizedCash - finalTotalCents).coerceAtLeast(0L)

        val discountPercentApplied = if (subtotalCents > 0L && discountCents > 0L) {
            BigDecimal(discountCents)
                .multiply(hundred)
                .divide(BigDecimal(subtotalCents), 0, RoundingMode.HALF_UP)
                .toInt()
                .coerceIn(0, 100)
        } else {
            0
        }

        val isPaid = finalTotalCents == 0L || dueCents == 0L

        return BillSettlement(
            subtotalCents = subtotalCents,
            discountCents = discountCents,
            finalTotalCents = finalTotalCents,
            cashTenderedCents = sanitizedCash,
            dueCents = dueCents,
            returnCents = returnCents,
            discountPercentApplied = discountPercentApplied,
            isPaid = isPaid,
        )
    }

    fun parseTakaToCents(input: String): Long {
        val cleaned = input.trim().replace(",", "")
        if (cleaned.isEmpty()) return 0L
        return try {
            val decimal = BigDecimal(cleaned)
            if (decimal < BigDecimal.ZERO) 0L
            else decimal.multiply(hundred).setScale(0, RoundingMode.HALF_UP).toLong()
        } catch (_: NumberFormatException) {
            0L
        }
    }

    fun formatCurrency(cents: Long): String {
        val taka = BigDecimal(cents).divide(hundred, 2, RoundingMode.HALF_UP)
        return String.format(Locale.US, "৳%.2f", taka)
    }

    fun formatAmountPlain(cents: Long): String {
        val taka = BigDecimal(cents).divide(hundred, 2, RoundingMode.HALF_UP)
        return String.format(Locale.US, "%.2f", taka)
    }

    fun calculateDashboardSummary(
        invoices: List<DecryptedInvoice>,
        referenceTimeMillis: Long = System.currentTimeMillis(),
    ): DashboardSummary {
        val savedBills = invoices.filterNot { it.isDraft }
        val draftBills = invoices.filter { it.isDraft }

        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = referenceTimeMillis
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        val startOfDayMillis = cal.timeInMillis
        cal.add(java.util.Calendar.DAY_OF_YEAR, 1)
        val endOfDayMillis = cal.timeInMillis

        val todayBills = savedBills.filter { it.createdAt in startOfDayMillis until endOfDayMillis }
        val todaySalesCents = todayBills.sumOf { it.totalNetCents }
        val todayDueCents = todayBills.sumOf { it.dueCents }
        val todayCollectedCents = todayBills.sumOf { (it.totalNetCents - it.dueCents).coerceAtLeast(0L) }
        val overallTotalDueCents = savedBills.sumOf { it.dueCents }

        val collectionPercent = if (todaySalesCents > 0L) {
            BigDecimal(todayCollectedCents)
                .multiply(hundred)
                .divide(BigDecimal(todaySalesCents), 0, RoundingMode.HALF_UP)
                .toInt()
                .coerceIn(0, 100)
        } else {
            100
        }

        val dueInvoices = savedBills
            .filter { it.dueCents > 0L }
            .sortedWith(
                compareByDescending<DecryptedInvoice> { it.dueCents }
                    .thenByDescending { it.createdAt },
            )

        return DashboardSummary(
            todaySalesCents = todaySalesCents,
            todayCollectedCents = todayCollectedCents,
            todayDueCents = todayDueCents,
            todayBillCount = todayBills.size,
            todayPaikariCount = todayBills.count { it.customerType == CustomerType.PAIKARI },
            todayRegularCount = todayBills.count { it.customerType == CustomerType.REGULAR },
            overallTotalDueCents = overallTotalDueCents,
            collectionPercent = collectionPercent,
            savedBillsCount = savedBills.size,
            draftBillsCount = draftBills.size,
            dueInvoices = dueInvoices,
        )
    }
}

