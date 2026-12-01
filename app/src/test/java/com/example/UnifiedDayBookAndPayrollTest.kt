package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.OperationsRepository
import com.example.data.PharmacyRepository
import com.example.data.local.PharmacyDatabase
import com.example.data.preferences.AppPreferencesRepository
import com.example.domain.BillMode
import com.example.domain.CartLineItem
import com.example.domain.CashbookCategory
import com.example.domain.CustomerInfo
import com.example.domain.CustomerType
import com.example.domain.DeliveryStatus
import com.example.domain.DiscountMode
import com.example.domain.MedicineForm
import com.example.domain.OperationsCalculator
import com.example.domain.OrderScheduleType
import com.example.domain.PurchaseOrder
import com.example.domain.ReportPeriod
import com.example.domain.SalaryPaymentType
import com.example.domain.StaffMember
import com.example.domain.UnitMode
import com.example.security.EncryptedBackupManager
import com.example.security.KeystoreCryptoManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class UnifiedDayBookAndPayrollTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    private val resetRule = object : ExternalResource() {
        override fun before() {
            val context = ApplicationProvider.getApplicationContext<Context>()
            PharmacyDatabase.resetInstanceForTests()
            context.deleteDatabase("sonali_medical_encrypted_pos.db")
            runBlocking {
                AppPreferencesRepository(context).resetForTests()
            }
        }

        override fun after() {
            PharmacyDatabase.resetInstanceForTests()
        }
    }

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(resetRule).around(composeRule)

    @Test
    fun posSales_doNotAutoPostToDayBookCashbook() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = PharmacyDatabase.getInstance(context)
        val pharmacyRepo = PharmacyRepository(db.pharmacyDao(), KeystoreCryptoManager())
        val opsRepo = OperationsRepository(db.operationsDao())

        val lineItem = CartLineItem(
            medicineId = 1L,
            name = "Ace Plus",
            powerNumber = "500+65",
            formType = MedicineForm.TABLET,
            sellingPriceCents = 250L,
            quantity = 10,
            unitMode = UnitMode.PIECE,
            discountPercent = 0,
        )

        val cashInvoice = pharmacyRepo.saveEncryptedInvoice(
            customer = CustomerInfo(name = "Counter Customer"),
            customerType = CustomerType.REGULAR,
            discountMode = DiscountMode.AMOUNT,
            discountInputText = "0",
            items = listOf(lineItem),
            cashTenderedCents = 2500L,
            isDraft = false,
            billMode = BillMode.CASH,
        )
        assertTrue(cashInvoice.invoiceNumber.startsWith("CB-"))

        val creditInvoice = pharmacyRepo.saveEncryptedInvoice(
            customer = CustomerInfo(name = "Baki Customer", mobile = "01711000001"),
            customerType = CustomerType.REGULAR,
            discountMode = DiscountMode.AMOUNT,
            discountInputText = "0",
            items = listOf(lineItem),
            cashTenderedCents = 1000L,
            isDraft = false,
            billMode = BillMode.CREDIT,
        )
        assertTrue(creditInvoice.dueCents > 0L)

        // Strict rule: App POS sales NEVER auto-post into cashbook_entries
        val entries = opsRepo.cashbookEntries.first()
        assertEquals(0, entries.size)
    }

    @Test
    fun dayBook_manualCashSaleExpensesAtomicSalaryAndCalculatorsWorkEndToEnd() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = PharmacyDatabase.getInstance(context)
        val opsRepo = OperationsRepository(db.operationsDao())
        val now = System.currentTimeMillis()
        val month = OperationsCalculator.currentYearMonth(now)

        // Yesterday opening balance seed: +2000.00
        opsRepo.recordManualCashSale(
            amountCents = 200_000L,
            paymentMethod = "CASH",
            note = "Yesterday closing cash",
            timestampMillis = now - 86_400_000L,
        )

        // Today manual cash sale: +500.00
        opsRepo.recordManualCashSale(
            amountCents = 50_000L,
            paymentMethod = "BKASH",
            note = "Morning manual counter cash",
            timestampMillis = now,
        )

        // Today categorized shop expenses: Rent 100.00 + Tea 20.00
        opsRepo.recordCategorizedExpense(
            category = CashbookCategory.RENT_UTILITIES,
            amountCents = 10_000L,
            paymentMethod = "CASH",
            note = "Shop rent installment",
            timestampMillis = now,
        )
        opsRepo.recordCategorizedExpense(
            category = CashbookCategory.TEA_REFRESHMENT,
            amountCents = 2_000L,
            paymentMethod = "CASH",
            note = "Counter tea",
            timestampMillis = now,
        )

        // Staff + atomic salary payment: monthly 1200.00, pay 400.00 monthly + 100.00 advance
        val staff = opsRepo.saveStaffMember(
            StaffMember(
                name = "Kamal Hossain",
                role = "Counter Staff",
                phone = "01711223344",
                monthlySalaryCents = 120_000L,
                isActive = true,
            ),
        )
        val monthlyPay = opsRepo.recordSalaryPayment(
            staff = staff,
            salaryMonth = month,
            paymentType = SalaryPaymentType.MONTHLY_SALARY,
            amountCents = 40_000L,
            paymentMethod = "CASH",
            note = "Part 1",
            paidAtMillis = now,
        )
        val advancePay = opsRepo.recordSalaryPayment(
            staff = staff,
            salaryMonth = month,
            paymentType = SalaryPaymentType.ADVANCE,
            amountCents = 10_000L,
            paymentMethod = "BKASH",
            note = "Advance",
            paidAtMillis = now,
        )

        // Verify atomic linked cashbook entries created
        val cashAfterSalary = opsRepo.cashbookEntries.first()
        assertEquals(2, cashAfterSalary.count { it.linkedEntityType == "SALARY_PAYMENT" })

        val payrolls = OperationsCalculator.computeStaffPayrollSummaries(
            staffMembers = opsRepo.staffMembers.first(),
            salaryPayments = opsRepo.salaryPayments.first(),
            salaryMonth = month,
        )
        assertEquals(1, payrolls.size)
        assertEquals(40_000L, payrolls.first().paidMonthlyCents)
        assertEquals(10_000L, payrolls.first().paidAdvanceCents)
        assertEquals(70_000L, payrolls.first().remainingMonthlySalaryCents)

        val daySummary = OperationsCalculator.calculateDayBookSummary(
            cashbookEntries = cashAfterSalary,
            staffMembers = opsRepo.staffMembers.first(),
            salaryPayments = opsRepo.salaryPayments.first(),
            purchaseOrders = listOf(
                PurchaseOrder(
                    id = 1L,
                    orderNumber = "PO-1",
                    companyId = 1L,
                    companyName = "Beximco",
                    orderDateMillis = now,
                    expectedDeliveryDateMillis = now,
                    scheduleType = OrderScheduleType.ONE_TIME,
                    deliveryStatus = DeliveryStatus.ORDERED,
                    totalAmountCents = 10_000L,
                ),
            ),
            orderSchedules = emptyList(),
            period = ReportPeriod.TODAY,
            salaryMonth = month,
            referenceTimeMillis = now,
        )
        assertEquals(200_000L, daySummary.openingBalanceCents)
        assertEquals(50_000L, daySummary.manualCashSalesCents)
        assertEquals(50_000L, daySummary.staffSalaryPaidCents)
        assertEquals(12_000L, daySummary.shopExpensesCents)
        assertEquals(62_000L, daySummary.totalCashOutCents)
        assertEquals(188_000L, daySummary.closingBalanceCents)
        assertEquals(1, daySummary.todayDeliveriesCount)
        assertEquals(120_000L, daySummary.monthSalaryBudgetCents)
        assertEquals(50_000L, daySummary.monthSalaryPaidCents)
        assertEquals(70_000L, daySummary.monthSalaryRemainingCents)
        assertTrue(daySummary.expenseBreakdowns.isNotEmpty())

        // Delete advance salary payment atomically removes linked cashbook entry
        opsRepo.deleteSalaryPayment(advancePay.id)
        val afterDeletePayments = opsRepo.salaryPayments.first()
        val afterDeleteCash = opsRepo.cashbookEntries.first()
        assertEquals(1, afterDeletePayments.size)
        assertEquals(monthlyPay.id, afterDeletePayments.first().id)
        assertEquals(1, afterDeleteCash.count { it.linkedEntityType == "SALARY_PAYMENT" })

        // Backup round-trip preserves staff_members and salary_payments
        val backupManager = EncryptedBackupManager(db)
        val (envelope, exportSummary) = backupManager.createEncryptedBackupEnvelope()
        assertEquals(1, exportSummary.staffMembersCount)
        assertEquals(1, exportSummary.salaryPaymentsCount)

        db.operationsDao().clearAllSalaryPayments()
        db.operationsDao().clearAllStaffMembers()
        assertEquals(0, opsRepo.staffMembers.first().size)

        val restored = backupManager.restoreFromEncryptedBackupEnvelope(envelope)
        assertEquals(1, restored.staffMembersCount)
        assertEquals(1, restored.salaryPaymentsCount)
        assertEquals("Kamal Hossain", opsRepo.staffMembers.first().first().name)
    }

    @Test
    fun homeDayBookQuickEntry_andOperationsHubSubTabs_workEndToEnd() {
        composeRule.waitUntil(10_000L) {
            composeRule.onAllNodesWithTag("home_daybook_card").fetchSemanticsNodes().isNotEmpty()
        }

        // Scroll to Quick +Cash Sale button on Home and open Quick Entry bottom sheet
        composeRule.onNodeWithTag("home_daybook_add_cash_sale_btn")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodesWithTag("daybook_quick_entry_sheet").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("daybook_sheet_amount_input").performTextInput("750")
        composeRule.onNodeWithTag("daybook_sheet_note_input").performTextInput("Evening Cash Total")
        composeRule.onNodeWithTag("daybook_sheet_save_btn").performClick()

        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodesWithTag("daybook_quick_entry_sheet").fetchSemanticsNodes().isEmpty()
        }

        // Open Day-Book from Home directly to Cashbook & Reports section
        composeRule.onNodeWithTag("home_daybook_open_btn")
            .performScrollTo()
            .performClick()

        composeRule.waitUntil(10_000L) {
            composeRule.onAllNodesWithTag("ops_cashbook_reports_section").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Evening Cash Total").assertIsDisplayed()

        // Switch through Salary, Expenses, and Schedule Day-Book sub-tabs
        composeRule.onNodeWithTag("daybook_subtab_salary").performClick()
        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodesWithTag("ops_staff_payroll_panel").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("ops_add_staff_toggle").performClick()
        composeRule.onNodeWithTag("ops_staff_name_input").performTextInput("Jamal")
        composeRule.onNodeWithTag("ops_staff_salary_input").performTextInput("10000")
        composeRule.onNodeWithTag("ops_save_staff_btn").performClick()

        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodesWithTag("staff_payroll_card_1").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("daybook_subtab_expenses").performClick()
        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodesWithTag("daybook_expense_breakdown_card").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("daybook_subtab_schedule").performClick()
        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodesWithTag("daybook_delivery_schedule_strip").fetchSemanticsNodes().isNotEmpty()
        }
    }
}
