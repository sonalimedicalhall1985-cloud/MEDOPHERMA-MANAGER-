package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.PharmacyRepository
import com.example.data.local.PharmacyDatabase
import com.example.data.preferences.AppPreferencesRepository
import com.example.domain.BillMode
import com.example.domain.CartLineItem
import com.example.domain.CustomerInfo
import com.example.domain.CustomerType
import com.example.domain.DiscountMode
import com.example.domain.MedicineForm
import com.example.domain.UnitMode
import com.example.security.KeystoreCryptoManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class CashierFirstPosTest {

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
            val context = ApplicationProvider.getApplicationContext<Context>()
            PharmacyDatabase.resetInstanceForTests()
            context.deleteDatabase("sonali_medical_encrypted_pos.db")
        }
    }

    @get:Rule
    val ruleChain: RuleChain = RuleChain.outerRule(resetRule).around(composeRule)

    @Test
    fun `cash mode is default, generates auto locked CB bill number, hides customer clutter, and locks saved cash bills against edit`() {
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("nav_bill").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nav_bill").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("finish_bill_button").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("finish_bill_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("bill_mode_cash").fetchSemanticsNodes().isNotEmpty()
        }

        // Default mode is Cash Bill with auto CB-yyMMdd-NNNN badge and no customer inputs
        composeRule.onNodeWithTag("bill_mode_cash").assertIsSelected()
        composeRule.onNodeWithTag("cash_bill_number_badge").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("finish_customer_name_input").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("finish_customer_mobile_input").fetchSemanticsNodes().isEmpty())
        assertTrue(composeRule.onAllNodesWithTag("finish_add_later_btn").fetchSemanticsNodes().isEmpty())

        // Blank cash in Cash mode settles as exact cash with ৳0.00 due
        composeRule.onNodeWithTag("settlement_due_text").assertIsDisplayed()

        // Partial cash in Cash mode triggers full-payment warning and prevents saving
        composeRule.onNodeWithTag("cash_tendered_input").performTextInput("100")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cash_mode_full_payment_error").assertIsDisplayed()
        composeRule.onNodeWithTag("save_bill_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("bill_mode_cash").assertIsDisplayed()

        // Clearing cash input restores exact cash settlement and allows 1-tap Cash save
        composeRule.onNodeWithTag("cash_tendered_input").performTextReplacement("")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_bill_button").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("save_bill_button").fetchSemanticsNodes().isEmpty()
        }

        // History shows Cash Locked badge, hides Edit button, and keeps Print/Share/Return enabled
        composeRule.onNodeWithTag("open_history_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("cash_locked_badge_1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("cash_locked_badge_1").assertIsDisplayed()
        assertTrue(composeRule.onAllNodesWithTag("edit_invoice_1").fetchSemanticsNodes().isEmpty())
        composeRule.onNodeWithTag("history_print_1").assertIsDisplayed()
        composeRule.onNodeWithTag("share_invoice_1").assertIsDisplayed()
        composeRule.onNodeWithTag("return_invoice_1").assertIsDisplayed()
    }

    @Test
    fun `credit mode requires only Customer Name and Mobile, and repository rejects overwriting locked cash bill`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val repo = PharmacyRepository(PharmacyDatabase.getInstance(context).pharmacyDao(), KeystoreCryptoManager())
        runBlocking {
            val savedCash = repo.saveEncryptedInvoice(
                customer = CustomerInfo(name = "Cash Customer", address = "", mobile = ""),
                customerType = CustomerType.REGULAR,
                discountMode = DiscountMode.AMOUNT,
                discountInputText = "0",
                items = listOf(CartLineItem(1L, "Ace Plus", "500+65", MedicineForm.TABLET, 225L, 10, UnitMode.PIECE)),
                cashTenderedCents = 2250L,
                isDraft = false,
                existingInvoiceId = null,
                billMode = BillMode.CASH,
            )
            assertTrue(savedCash.invoiceNumber.startsWith("CB-"))
            assertTrue(savedCash.isCashLocked)
            assertEquals(BillMode.CASH, savedCash.billMode)

            val savedCredit = repo.saveEncryptedInvoice(
                customer = CustomerInfo(name = "Rahim", address = "", mobile = "01712345678"),
                customerType = CustomerType.REGULAR,
                discountMode = DiscountMode.AMOUNT,
                discountInputText = "0",
                items = listOf(CartLineItem(1L, "Ace Plus", "500+65", MedicineForm.TABLET, 225L, 10, UnitMode.PIECE)),
                cashTenderedCents = 1000L,
                isDraft = false,
                existingInvoiceId = null,
                billMode = BillMode.CREDIT,
            )
            assertFalse(savedCredit.isCashLocked)
            assertEquals(BillMode.CREDIT, savedCredit.billMode)
            assertEquals(1250L, savedCredit.dueCents)

            // Repository immutability guard blocks post-save edit on Cash bill
            try {
                repo.saveEncryptedInvoice(
                    customer = CustomerInfo(name = "Tampered", address = "", mobile = ""),
                    customerType = CustomerType.REGULAR,
                    discountMode = DiscountMode.AMOUNT,
                    discountInputText = "0",
                    items = savedCash.items,
                    cashTenderedCents = 2250L,
                    isDraft = false,
                    existingInvoiceId = savedCash.id,
                    billMode = BillMode.CASH,
                )
                fail("Expected IllegalStateException when editing locked cash bill")
            } catch (_: IllegalStateException) {
                // Expected immutability guard
            }

            val reloaded = withTimeout(5_000L) { repo.recentInvoices.first { it.size >= 2 } }
            assertEquals("Cash Customer", reloaded.first { it.id == savedCash.id }.customer.name)
        }
    }
}
