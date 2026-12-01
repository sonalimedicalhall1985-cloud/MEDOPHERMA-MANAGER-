package com.example

import com.example.domain.AppLanguage
import com.example.domain.BillingCalculator
import com.example.domain.CartLineItem
import com.example.domain.CustomerInfo
import com.example.domain.DiscountMode
import com.example.domain.MedicineForm
import com.example.domain.UnitMode
import com.example.security.KeystoreCryptoManager
import com.example.ui.billing.PrintableReceiptPayload
import com.example.ui.billing.ReceiptActionHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BillingCalculatorAndCryptoTest {

    @Test
    fun `line item math uses per-piece selling price, Piece or Pata x10 multiplier, and per-item discount percent`() {
        val acePlusSingle = CartLineItem(
            medicineId = 1L,
            name = "Ace Plus",
            powerNumber = "500+65",
            formType = MedicineForm.TABLET,
            sellingPriceCents = 225L,
            quantity = 1,
            unitMode = UnitMode.PIECE,
        )
        assertEquals("500+65mg", acePlusSingle.formattedPower)
        assertEquals(1, acePlusSingle.effectivePieceCount)
        assertEquals(225L, acePlusSingle.lineTotalCents)

        val acePlusPieceDiscounted = acePlusSingle.copy(quantity = 10, discountPercent = 10)
        assertEquals(2_250L, acePlusPieceDiscounted.grossLineCents)
        assertEquals(225L, acePlusPieceDiscounted.discountLineCents)
        assertEquals(2_025L, acePlusPieceDiscounted.lineTotalCents)

        val acePlusPata = acePlusSingle.copy(quantity = 3, unitMode = UnitMode.PATA, discountPercent = 0)
        assertEquals(30, acePlusPata.effectivePieceCount)
        assertEquals(6_750L, acePlusPata.lineTotalCents)

        val tuskaSyrup = CartLineItem(
            medicineId = 7L,
            name = "Tuska Plus",
            powerNumber = "100",
            formType = MedicineForm.SYRUP,
            sellingPriceCents = 8_500L,
            quantity = 2,
            unitMode = UnitMode.PIECE,
            discountPercent = 5,
        )
        assertEquals("100ml", tuskaSyrup.formattedPower)
        assertEquals(17_000L, tuskaSyrup.grossLineCents)
        assertEquals(850L, tuskaSyrup.discountLineCents)
        assertEquals(16_150L, tuskaSyrup.lineTotalCents)
    }

    @Test
    fun `end of bill settlement applies Paikari percentage or Regular amount discount on total only`() {
        val items = listOf(
            CartLineItem(1L, "Ace Plus", "500+65", MedicineForm.TABLET, 225L, 40, UnitMode.PIECE),
            CartLineItem(2L, "Seclo", "20", MedicineForm.CAPSULE, 540L, 10, UnitMode.PATA),
        )
        val paikari = BillingCalculator.calculateSettlement(
            items = items,
            discountMode = DiscountMode.PERCENTAGE,
            discountInputText = "12",
            cashTenderedCents = 60_000L,
        )
        assertEquals(63_000L, paikari.subtotalCents)
        assertEquals(7_560L, paikari.discountCents)
        assertEquals(55_440L, paikari.finalTotalCents)
        assertEquals(0L, paikari.dueCents)
        assertEquals(4_560L, paikari.returnCents)
        assertTrue(paikari.isPaid)

        val regular = BillingCalculator.calculateSettlement(
            items = items,
            discountMode = DiscountMode.AMOUNT,
            discountInputText = "20",
            cashTenderedCents = 50_000L,
        )
        assertEquals(63_000L, regular.subtotalCents)
        assertEquals(2_000L, regular.discountCents)
        assertEquals(61_000L, regular.finalTotalCents)
        assertEquals(11_000L, regular.dueCents)
        assertEquals(0L, regular.returnCents)
        assertFalse(regular.isPaid)
    }

    @Test
    fun `phone normalization and receipt message builder format Bangladesh numbers for WhatsApp and SMS`() {
        assertEquals("8801711000000", ReceiptActionHelper.normalizeBangladeshMobileForWhatsApp("01711-000000"))
        assertEquals("8801812345678", ReceiptActionHelper.normalizeBangladeshMobileForWhatsApp("+880 1812-345678"))
        assertEquals("+8801812345678", ReceiptActionHelper.normalizePhoneForDial("+880 1812-345678"))

        val payload = PrintableReceiptPayload(
            invoiceNumber = "SM-101",
            timestamp = 1_700_000_000_000L,
            customer = CustomerInfo("Karim Mia", "Niamati", "01711000000"),
            items = listOf(
                CartLineItem(1L, "Ace Plus", "500+65", MedicineForm.TABLET, 225L, 10, UnitMode.PIECE, discountPercent = 10),
            ),
            subtotalCents = 2_025L,
            discountCents = 25L,
            totalCents = 2_000L,
            paidCents = 1_500L,
            dueCents = 500L,
            returnCents = 0L,
        )
        val msg = ReceiptActionHelper.buildCustomerReceiptMessage(payload, AppLanguage.BN)
        assertTrue(msg.contains("Karim Mia"))
        assertTrue(msg.contains("Ace Plus"))
        assertTrue(msg.contains("[-10%]"))
        assertTrue(msg.contains("মোট: ৳20.00"))
        assertTrue(msg.contains("বাকি: ৳5.00"))
    }

    @Test
    fun `aes gcm crypto manager encrypts and decrypts customer and invoice payload cleanly`() {
        val crypto = KeystoreCryptoManager()
        val sensitivePayload = """{"invoice":"SM-001","customerName":"Karim","total":55440,"items":["Ace Plus"]}"""
        val encrypted = crypto.encrypt(sensitivePayload)

        assertNotEquals(sensitivePayload, encrypted.cipherTextBase64)
        assertTrue(encrypted.ivBase64.isNotBlank())

        val decrypted = crypto.decrypt(encrypted.cipherTextBase64, encrypted.ivBase64)
        assertEquals(sensitivePayload, decrypted)
    }

    @Test
    fun `dashboard summary aggregates today sales, collected cash, due total, and reminder message`() {
        val now = 1_700_000_000_000L
        val yesterday = now - 86_400_000L * 2
        val todayPaid = com.example.domain.DecryptedInvoice(
            id = 1L,
            invoiceNumber = "SM-101",
            createdAt = now,
            customer = CustomerInfo("Karim Mia", "Niamati", "01711000000"),
            customerType = com.example.domain.CustomerType.PAIKARI,
            discountMode = DiscountMode.PERCENTAGE,
            items = emptyList(),
            subtotalCents = 10_000L,
            discountCents = 0L,
            totalNetCents = 10_000L,
            paidCents = 12_000L,
            dueCents = 0L,
            returnCents = 2_000L,
            overallDiscountPercent = 0,
            isPaid = true,
            isDraft = false,
            isEncryptedWithKeystore = false,
        )
        val todayDue = todayPaid.copy(
            id = 2L,
            invoiceNumber = "SM-102",
            customerType = com.example.domain.CustomerType.REGULAR,
            totalNetCents = 5_000L,
            paidCents = 2_000L,
            dueCents = 3_000L,
            returnCents = 0L,
            isPaid = false,
        )
        val oldDue = todayDue.copy(
            id = 3L,
            invoiceNumber = "SM-099",
            createdAt = yesterday,
            totalNetCents = 4_000L,
            paidCents = 0L,
            dueCents = 4_000L,
        )
        val draft = todayPaid.copy(id = 4L, invoiceNumber = "DRF-1", isDraft = true)

        val summary = BillingCalculator.calculateDashboardSummary(
            invoices = listOf(todayPaid, todayDue, oldDue, draft),
            referenceTimeMillis = now,
        )
        assertEquals(15_000L, summary.todaySalesCents)
        assertEquals(12_000L, summary.todayCollectedCents)
        assertEquals(3_000L, summary.todayDueCents)
        assertEquals(7_000L, summary.overallTotalDueCents)
        assertEquals(80, summary.collectionPercent)
        assertEquals(2, summary.todayBillCount)
        assertEquals(1, summary.todayPaikariCount)
        assertEquals(1, summary.todayRegularCount)
        assertEquals(3, summary.savedBillsCount)
        assertEquals(1, summary.draftBillsCount)
        assertEquals(listOf(3L, 2L), summary.dueInvoices.map { it.id })

        val reminder = ReceiptActionHelper.buildDueReminderMessage(todayDue, AppLanguage.BN)
        assertTrue(reminder.contains("SM-102"))
        assertTrue(reminder.contains("৳30.00"))
    }

    @Test
    fun `pos layout theme cycles across all three distinct modes cleanly`() {
        val first = com.example.domain.PosLayoutTheme.COMPACT_LIST
        val second = first.next()
        val third = second.next()
        assertEquals(com.example.domain.PosLayoutTheme.TWO_COLUMN_GRID, second)
        assertEquals(com.example.domain.PosLayoutTheme.QUICK_COUNTER, third)
        assertEquals(first, third.next())
    }

    @Test
    fun `thermal paper width presets match 80mm and 58mm roll point and mil dimensions`() {
        val roll80 = com.example.domain.ThermalPaperWidth.MM_80
        val roll58 = com.example.domain.ThermalPaperWidth.MM_58
        assertEquals(80, roll80.widthMm)
        assertEquals(3150, roll80.widthMils)
        assertEquals(227, roll80.pageWidthPt)
        assertEquals(58, roll58.widthMm)
        assertEquals(2283, roll58.widthMils)
        assertEquals(164, roll58.pageWidthPt)
    }
}

