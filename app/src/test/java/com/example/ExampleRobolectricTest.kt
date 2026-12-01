package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.net.Uri
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentInfo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.PharmacyRepository
import com.example.data.ProductImageStorage
import com.example.data.local.PharmacyDatabase
import com.example.data.preferences.AppPreferencesRepository
import com.example.domain.AppLanguage
import com.example.domain.CartLineItem
import com.example.domain.CustomerInfo
import com.example.domain.CustomerType
import com.example.domain.MedicineForm
import com.example.domain.PosLayoutTheme
import com.example.domain.ThermalPaperWidth
import com.example.domain.UnitMode
import com.example.security.KeystoreCryptoManager
import com.example.ui.billing.PrintableReceiptPayload
import com.example.ui.billing.ReceiptActionHelper
import com.example.ui.billing.ThermalPdfDocumentSession
import com.example.ui.billing.ThermalPdfPrintDocumentAdapter
import com.example.ui.billing.ThermalReceiptPdfRenderer
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.ExternalResource
import org.junit.rules.RuleChain
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class ExampleRobolectricTest {

    private val composeRule = createAndroidComposeRule<MainActivity>()

    private val resetRule = object : ExternalResource() {
        override fun before() {
            val context = ApplicationProvider.getApplicationContext<Context>()
            PharmacyDatabase.resetInstanceForTests()
            context.deleteDatabase("sonali_medical_encrypted_pos.db")
            File(context.filesDir, "product_images").deleteRecursively()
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

    private fun navigateHomeToBillAndSwitchToEnglishIfNeeded(switchToEnglish: Boolean = true) {
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("home_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("home_quick_new_bill").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("top_total_bar").fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodesWithTag("medicine_card_1").fetchSemanticsNodes().isNotEmpty()
        }
        if (switchToEnglish) {
            composeRule.waitUntil(timeoutMillis = 5_000L) {
                composeRule.onAllNodes(
                    hasTestTag("total_payable_text") and hasText("Total", substring = true),
                ).fetchSemanticsNodes().isNotEmpty()
            }
        }
    }

    @Test
    fun `read string from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Sonali Medical", appName)
    }

    @Test
    fun `complete POS workflow with home start, bangla and english digits, category grouping, due collection, edit and return`() {
        // 1. Boots on Home Screen in Light Mode & English (EN) default with English digits
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("home_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("sonali_brand_header").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom_nav_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_badge_home", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("nav_badge_bill", useUnmergedTree = true).assertTextContains("3")
        composeRule.onNodeWithTag("home_kpi_sales").assertTextContains("৳0.00")
        composeRule.onNodeWithTag("home_kpi_orders").assertTextContains("0")
        composeRule.onNodeWithTag("home_kpi_profit").assertTextContains("৳0.00")
        composeRule.onNodeWithTag("home_live_order_card").assertIsDisplayed()

        // Navigate via Quick Action -> New Bill (Bottom Nav stays visible!)
        composeRule.onNodeWithTag("home_quick_new_bill").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("top_total_bar").fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodesWithTag("sticky_current_bill_bar").fetchSemanticsNodes().isNotEmpty() &&
                composeRule.onAllNodesWithTag("medicine_card_1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("bottom_nav_bar").assertIsDisplayed()
        // Category grouping headers (Tablets & Capsules) & English digits active by default
        composeRule.onNodeWithTag("category_header_TABLET").assertIsDisplayed()
        composeRule.onNodeWithTag("category_header_CAPSULE").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_system_time").assertIsDisplayed()
        composeRule.onNodeWithTag("top_theme_toggle_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("selling_price_1").assertTextContains("৳2.25/Piece")
        composeRule.onNodeWithTag("qty_input_1").assertTextContains("30")
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳295.50")
        composeRule.onNodeWithTag("sticky_bill_total").assertTextContains("৳295.50")

        // Switch EN -> BN -> Bangla digits appear cleanly (including Bottom Nav badge), then back to EN
        composeRule.onNodeWithTag("header_lang_toggle").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodes(
                hasTestTag("selling_price_1") and hasText("পিস", substring = true),
            ).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("selling_price_1").assertTextContains("৳২.২৫/পিস")
        composeRule.onNodeWithTag("qty_input_1").assertTextContains("৩০")
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳২৯৫.৫০")
        composeRule.onNodeWithTag("nav_badge_bill", useUnmergedTree = true).assertTextContains("৩")

        composeRule.onNodeWithTag("header_lang_toggle").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodes(
                hasTestTag("selling_price_1") and hasText("Piece", substring = true),
            ).fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nav_badge_bill", useUnmergedTree = true).assertTextContains("3")

        // 2. BackHandler guard on Bill Page displays Bengali Exit AlertDialog; No keeps user on Bill Page
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("exit_confirm_title").assertIsDisplayed()
        composeRule.onNodeWithTag("exit_confirm_no_button").performClick()
        composeRule.waitForIdle()

        // 3. Stepper +10 / -10, inline Qty edit, and per-product % discount
        composeRule.onNodeWithTag("increment_btn_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("qty_input_1").assertTextContains("40")
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳318.00")

        composeRule.onNodeWithTag("decrement_btn_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("qty_input_1").assertTextContains("30")
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳295.50")

        composeRule.onNodeWithTag("qty_input_1").performTextReplacement("10")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳250.50")

        composeRule.onNodeWithTag("item_discount_input_1").performTextReplacement("10")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("line_total_1").assertTextContains("৳20.25")
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳248.25")

        composeRule.onNodeWithTag("item_discount_input_1").performTextReplacement("0")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳250.50")

        // 4. Direct Search Tap-to-Cart: tapping search row adds Tuska Plus with default qty = 30
        composeRule.onNodeWithTag("bottom_search_input").performTextInput("Tuska")
        composeRule.waitForIdle()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("catalog_row_7").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("catalog_row_7").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳2800.50")

        // Verify Active Session auto-saved to Room
        val context = ApplicationProvider.getApplicationContext<Context>()
        runBlocking {
            val repo = PharmacyRepository(PharmacyDatabase.getInstance(context).pharmacyDao(), KeystoreCryptoManager())
            val session = repo.loadActiveSession()
            assertNotNull(session)
            assertTrue(session?.isOnBillPage == true)
        }

        // 5. Add Product modal (new product defaults to qty = 30)
        composeRule.onNodeWithTag("open_add_product_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("pick_product_photo_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("pick_product_photo_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("power_unit_suffix", useUnmergedTree = true).assertTextContains("mg")
        composeRule.onNodeWithTag("new_med_name_input").performTextInput("Zimax")
        composeRule.onNodeWithTag("new_med_power_input").performTextInput("500")
        composeRule.onNodeWithTag("new_med_price_input").performTextInput("35")
        composeRule.onNodeWithTag("save_new_medicine_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳3850.50")

        // 6. Finish Bill Sheet: mandatory name & mobile check, Draft Save & Resume
        composeRule.onNodeWithTag("sticky_checkout_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("finish_action_call").assertIsDisplayed()
        composeRule.onNodeWithTag("finish_action_whatsapp").assertIsDisplayed()
        composeRule.onNodeWithTag("finish_action_sms").assertIsDisplayed()
        composeRule.onNodeWithTag("finish_action_print").assertIsDisplayed()

        // Switch to Credit mode to test mandatory Name + Mobile validation, Draft Save & Resume, and partial-cash Due tracking
        composeRule.onNodeWithTag("bill_mode_credit").performClick()
        composeRule.waitForIdle()

        // Saving credit bill without customer name/mobile shows mandatory error
        composeRule.onNodeWithTag("save_bill_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("finish_customer_error").assertIsDisplayed()

        composeRule.onNodeWithTag("finish_customer_name_input").performTextReplacement("Karim Mia")
        composeRule.onNodeWithTag("finish_customer_mobile_input").performTextReplacement("01711000000")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_draft_button").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("save_draft_button").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳0.00")

        // Resume saved draft from History -> Drafts tab
        composeRule.onNodeWithTag("open_history_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("history_tab_drafts").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("resume_draft_1").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("resume_draft_1").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳3850.50")

        // Save Final Credit Bill with partial cash (due balance = ৳50.50)
        composeRule.onNodeWithTag("finish_bill_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cash_tendered_input").performTextReplacement("3800")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("settlement_due_text").assertTextContains("৳50.50")
        composeRule.onNodeWithTag("save_bill_button").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("save_bill_button").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("nav_badge_dues", useUnmergedTree = true).assertTextContains("1")

        // 7. Advance Dashboard: check metrics + minimalist infographic breakdown + Collect Due Payment
        composeRule.onNodeWithTag("open_dashboard_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("dashboard_today_sales").assertTextContains("৳3850.50")
        composeRule.onNodeWithTag("dashboard_cash_collected").assertTextContains("৳3800.00")
        composeRule.onNodeWithTag("dashboard_total_due").assertTextContains("৳50.50")
        composeRule.onNodeWithTag("dashboard_infographic_breakdown").assertIsDisplayed()
        composeRule.onNodeWithTag("due_call_2").assertIsDisplayed()
        composeRule.onNodeWithTag("due_sms_2").assertIsDisplayed()
        composeRule.onNodeWithTag("due_whatsapp_2").assertIsDisplayed()

        composeRule.onNodeWithTag("collect_due_2").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("collect_due_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("collect_due_amount_input").performTextReplacement("20.50")
        composeRule.onNodeWithTag("confirm_collect_due_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("collect_due_dialog").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("dashboard_total_due").assertTextContains("৳30.00")

        // 8. Open History -> Edit Invoice in place -> Save Updated Bill
        composeRule.onNodeWithTag("dashboard_open_history_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("history_total_bills_count").assertTextContains("1")
        composeRule.onNodeWithTag("edit_invoice_2").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("editing_invoice_badge").assertIsDisplayed()
        composeRule.onNodeWithTag("finish_bill_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("save_bill_button").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("save_bill_button").fetchSemanticsNodes().isEmpty()
        }

        // 9. History -> Return Invoice (Full Return) -> Total becomes ৳0.00
        composeRule.onNodeWithTag("open_history_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("return_invoice_2").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("return_invoice_dialog").assertIsDisplayed()
        composeRule.onNodeWithTag("full_return_btn").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("return_adjusted_total_text").assertTextContains("৳0.00")
        composeRule.onNodeWithTag("confirm_return_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("return_invoice_dialog").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("history_total_bills_count").assertTextContains("1")
    }

    @Test
    fun `home quick actions, live online order deliver, 5-tab navigation, and mandatory customer validation work cleanly`() {
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("home_screen").fetchSemanticsNodes().isNotEmpty()
        }
        // 1. Live online order Deliver action hides alert card and Home live dot badge
        composeRule.onNodeWithTag("home_live_order_card").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_badge_home", useUnmergedTree = true).assertIsDisplayed()
        composeRule.onNodeWithTag("home_order_deliver_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("home_live_order_card").fetchSemanticsNodes().isEmpty() &&
                composeRule.onAllNodesWithTag("nav_badge_home", useUnmergedTree = true).fetchSemanticsNodes().isEmpty()
        }

        // 2. Quick action: Company Orders Preview includes Beximco Pharmaceuticals
        composeRule.onNodeWithTag("home_quick_company_orders").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("company_orders_sheet").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Beximco Pharmaceuticals").assertIsDisplayed()
        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        // 3. Quick action: Medicine List catalog sheet
        composeRule.onNodeWithTag("home_quick_medicine_list").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("medicine_catalog_sheet").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.runOnUiThread { composeRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeRule.waitForIdle()

        // 4. Bottom Nav: Dues tab -> Settings tab -> Dashboard tab -> Bill tab (always visible & preserves cart!)
        composeRule.onNodeWithTag("nav_dues").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("dues_ledger_tab").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("dues_search_input").assertIsDisplayed()
        composeRule.onNodeWithTag("bottom_nav_bar").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("settings_tab_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("settings_payment_qr_preview").assertIsDisplayed()

        composeRule.onNodeWithTag("nav_dashboard").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("dashboard_today_sales").fetchSemanticsNodes().isNotEmpty()
        }

        // 5. Bill tab keeps Bottom Nav visible, preserves starter cart, and validates Customer Details
        composeRule.onNodeWithTag("nav_bill").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("open_customer_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("bottom_nav_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳295.50")
        composeRule.onNodeWithTag("open_customer_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("save_customer_button").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("save_customer_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("customer_mandatory_error").assertIsDisplayed()

        composeRule.onNodeWithTag("quick_walk_in_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("top_customer_pill").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("top_customer_pill").assertTextContains("Walk-in Customer", substring = true)
    }

    @Test
    fun `dynamic UI switches across Compact List, 2-Column Grid, and Quick Counter seamlessly and persists selection`() {
        navigateHomeToBillAndSwitchToEnglishIfNeeded(switchToEnglish = true)
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳295.50")

        // 1. Top Bar Switcher: Compact List -> 2-Column Grid
        composeRule.onNodeWithTag("layout_switcher_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("layout_two_column_grid_feed").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("grid_card_1").assertIsDisplayed()
        composeRule.onNodeWithTag("grid_inc_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳318.00")

        // 2. Top Bar Switcher: 2-Column Grid -> Quick Counter (state preserved!)
        composeRule.onNodeWithTag("layout_switcher_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("layout_quick_counter_feed").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("counter_cart_item_1").assertIsDisplayed()
        composeRule.onNodeWithTag("counter_qty_1").assertTextContains("40")
        composeRule.onNodeWithTag("quick_counter_catalog_grid")
            .performScrollToNode(hasTestTag("quick_counter_tile_7"))
        composeRule.onNodeWithTag("quick_counter_tile_7").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳2868.00")

        // 3. Top Bar Switcher cycles back to Compact List
        composeRule.onNodeWithTag("layout_switcher_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("layout_compact_list_feed").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳2868.00")

        // 4. Settings Tab selector switches to 2-Column Grid & persists in DataStore
        composeRule.onNodeWithTag("nav_settings").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("layout_theme_two_column_grid").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("layout_theme_two_column_grid").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("nav_bill").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("layout_two_column_grid_feed").fetchSemanticsNodes().isNotEmpty()
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        runBlocking {
            val prefs = withTimeout(5_000L) {
                AppPreferencesRepository(context).preferencesFlow.first()
            }
            assertEquals(PosLayoutTheme.TWO_COLUMN_GRID, prefs.layoutTheme)
        }
    }

    @Test
    fun `native thermal PDF renderer and PrintDocumentAdapter generate valid 80mm and 58mm PDFs`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val payload = PrintableReceiptPayload(
            invoiceNumber = "SM-241122-01",
            timestamp = 1_732_276_018_000L,
            customer = CustomerInfo("Karim Mia", "Niamati Bazar", "01711000000"),
            items = listOf(
                CartLineItem(1L, "Ace Plus", "500+65", MedicineForm.TABLET, 225L, 10, UnitMode.PIECE, discountPercent = 10),
                CartLineItem(2L, "Seclo", "20", MedicineForm.CAPSULE, 540L, 2, UnitMode.PATA, discountPercent = 0),
                CartLineItem(7L, "Tuska Plus", "100", MedicineForm.SYRUP, 8_500L, 1, UnitMode.PIECE, discountPercent = 5),
            ),
            subtotalCents = 20_900L,
            discountCents = 900L,
            totalCents = 20_000L,
            paidCents = 15_000L,
            dueCents = 5_000L,
            returnCents = 0L,
            isDraft = false,
            customerType = CustomerType.PAIKARI,
        )

        val plan80 = ThermalReceiptPdfRenderer.measurePlan(payload, ThermalPaperWidth.MM_80, AppLanguage.BN)
        val plan58 = ThermalReceiptPdfRenderer.measurePlan(payload, ThermalPaperWidth.MM_58, AppLanguage.EN)
        assertEquals(227, plan80.pages.first().widthPt)
        assertEquals(164, plan58.pages.first().widthPt)
        assertTrue(plan80.totalHeightPt >= 180)
        assertTrue(plan58.totalHeightPt >= 180)

        fun createTestSession(): ThermalPdfDocumentSession = object : ThermalPdfDocumentSession {
            private val pageSummaries = mutableListOf<String>()
            private var currentBitmap: Bitmap? = null

            override fun startPage(widthPt: Int, heightPt: Int, pageNumber: Int): Canvas {
                val bmp = Bitmap.createBitmap(widthPt, heightPt, Bitmap.Config.ARGB_8888)
                currentBitmap = bmp
                pageSummaries += "Page $pageNumber (${widthPt}x${heightPt})"
                return Canvas(bmp)
            }

            override fun finishPage() {
                currentBitmap?.recycle()
                currentBitmap = null
            }

            override fun writeTo(output: OutputStream) {
                val header = "%PDF-1.4\n% ${pageSummaries.joinToString("; ")}\n%%EOF\n"
                output.write(header.toByteArray(Charsets.US_ASCII))
            }

            override fun close() {
                currentBitmap?.recycle()
                currentBitmap = null
            }
        }

        val pdf80 = ThermalReceiptPdfRenderer.generatePdfBytes(payload, ThermalPaperWidth.MM_80, AppLanguage.BN, ::createTestSession)
        val pdf58 = ThermalReceiptPdfRenderer.generatePdfBytes(payload, ThermalPaperWidth.MM_58, AppLanguage.EN, ::createTestSession)
        assertTrue(String(pdf80, Charsets.US_ASCII).startsWith("%PDF-"))
        assertTrue(String(pdf80, Charsets.US_ASCII).contains("227x"))
        assertTrue(String(pdf58, Charsets.US_ASCII).startsWith("%PDF-"))
        assertTrue(String(pdf58, Charsets.US_ASCII).contains("164x"))

        val attr80 = ReceiptActionHelper.buildThermalPrintAttributes(payload, AppLanguage.BN, ThermalPaperWidth.MM_80)
        val attr58 = ReceiptActionHelper.buildThermalPrintAttributes(payload, AppLanguage.EN, ThermalPaperWidth.MM_58)
        assertEquals(3150, attr80.mediaSize?.widthMils)
        assertEquals(2283, attr58.mediaSize?.widthMils)
        assertEquals(PrintAttributes.COLOR_MODE_MONOCHROME, attr80.colorMode)

        val outFile = File(context.cacheDir, "thermal_adapter_test.pdf").apply { delete() }
        val pfd = ParcelFileDescriptor.open(
            outFile,
            ParcelFileDescriptor.MODE_CREATE or ParcelFileDescriptor.MODE_READ_WRITE or ParcelFileDescriptor.MODE_TRUNCATE,
        )
        try {
            val adapter = ThermalPdfPrintDocumentAdapter(
                jobName = "SM-241122-01",
                payload = payload,
                preferredPaperWidth = ThermalPaperWidth.MM_80,
                language = AppLanguage.BN,
                sessionFactory = ::createTestSession,
            )
            var layoutInfo: PrintDocumentInfo? = null
            var layoutChanged = false
            adapter.layoutDocument(
                oldAttributes = null,
                newAttributes = attr58,
                cancellationSignal = CancellationSignal(),
                onFinished = { info, changed ->
                    layoutInfo = info
                    layoutChanged = changed
                },
                onCancelled = {},
            )
            assertNotNull(layoutInfo)
            assertTrue(layoutChanged)
            assertEquals(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT, layoutInfo?.contentType)
            assertTrue((layoutInfo?.pageCount ?: 0) >= 1)

            var writeSucceeded = false
            adapter.writeDocument(
                pages = arrayOf(PageRange.ALL_PAGES),
                destination = pfd,
                cancellationSignal = CancellationSignal(),
                onFinished = { ranges -> writeSucceeded = ranges.isNotEmpty() },
                onCancelled = {},
                onFailed = {},
            )
            assertTrue(writeSucceeded)
        } finally {
            pfd.close()
        }

        val writtenText = String(outFile.readBytes(), Charsets.US_ASCII)
        assertTrue(writtenText.startsWith("%PDF-"))
        assertTrue(writtenText.contains("164x"))
        outFile.delete()
    }

    @Test
    fun `final billing view switches thermal roll width 80mm to 58mm, persists choice, and triggers print`() {
        navigateHomeToBillAndSwitchToEnglishIfNeeded(switchToEnglish = true)

        composeRule.onNodeWithTag("finish_bill_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("paper_width_58mm").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("paper_width_58mm").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodes(hasTestTag("paper_width_58mm") and isSelected())
                .fetchSemanticsNodes()
                .isNotEmpty()
        }

        val context = ApplicationProvider.getApplicationContext<Context>()
        runBlocking {
            val prefs = withTimeout(5_000L) {
                AppPreferencesRepository(context).preferencesFlow.first()
            }
            assertEquals(ThermalPaperWidth.MM_58, prefs.thermalPaperWidth)
        }

        composeRule.onNodeWithTag("finish_action_print").performClick()
        composeRule.waitForIdle()
    }

    @Test
    fun `barcode scanner searches by barcode, auto-adds matches, supports continuous scan, and prefills Add New for unknown codes`() {
        navigateHomeToBillAndSwitchToEnglishIfNeeded(switchToEnglish = true)
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳295.50")

        composeRule.onNodeWithTag("bottom_search_input").performTextInput("8901001000079")
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("catalog_row_7").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("clear_bottom_search_button").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("open_barcode_scanner_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("barcode_scanner_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("scanner_permission_card").assertIsDisplayed()
        composeRule.onNodeWithTag("manual_barcode_input").performTextInput("8901001000079")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("manual_barcode_submit_btn").assertIsEnabled()
        composeRule.onNodeWithTag("manual_barcode_submit_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("barcode_scanner_dialog").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳2845.50")

        composeRule.onNodeWithTag("open_barcode_scanner_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("barcode_scanner_dialog").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("manual_barcode_input").performTextInput("999000111222")
        composeRule.onNodeWithTag("manual_barcode_submit_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("unknown_barcode_card").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("unknown_barcode_value").assertTextContains("999000111222")
        composeRule.onNodeWithTag("unknown_barcode_add_btn").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("new_med_barcode_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("new_med_barcode_input").assertTextContains("999000111222")
        composeRule.onNodeWithTag("new_med_name_input").performTextInput("Napa Extend")
        composeRule.onNodeWithTag("new_med_power_input").performTextInput("665")
        composeRule.onNodeWithTag("new_med_price_input").performTextInput("15")
        composeRule.onNodeWithTag("save_new_medicine_button").performClick()

        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("save_new_medicine_button").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳3295.50")

        composeRule.onNodeWithTag("open_barcode_scanner_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("scanner_continuous_toggle").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("scanner_continuous_toggle").performClick()
        composeRule.onNodeWithTag("manual_barcode_input").performTextInput("999000111222")
        composeRule.onNodeWithTag("manual_barcode_submit_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("scanner_feedback_banner").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("scanner_feedback_banner").assertTextContains("Napa Extend", substring = true)
        composeRule.onNodeWithTag("scanner_close_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("barcode_scanner_dialog").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳3445.50")
    }

    @Test
    fun `discount sits side-by-side with quantity across layouts, plus light-to-dark toggle, catalog edit, and quick cash presets`() {
        navigateHomeToBillAndSwitchToEnglishIfNeeded(switchToEnglish = true)
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("qty_input_1").fetchSemanticsNodes().isNotEmpty()
        }

        // 1. Compact List places Discount % directly to the right of Quantity on the same row
        val qtyBounds = composeRule.onNodeWithTag("qty_input_1").getUnclippedBoundsInRoot()
        val discBounds = composeRule.onNodeWithTag("item_discount_input_1").getUnclippedBoundsInRoot()
        assertTrue(
            "Expected discount (${discBounds.left}) to sit to the right of qty (${qtyBounds.right})",
            discBounds.left >= qtyBounds.right,
        )
        assertTrue(
            "Expected qty and discount on same row",
            qtyBounds.top < discBounds.bottom && discBounds.top < qtyBounds.bottom,
        )

        // 2. Quick Counter has side-by-side editable Qty + Discount %
        composeRule.onNodeWithTag("layout_switcher_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("grid_discount_input_1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("layout_switcher_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("counter_discount_input_1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("counter_discount_input_1").performTextReplacement("10")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("counter_discount_input_1").performTextReplacement("0")
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("layout_switcher_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("layout_compact_list_feed").fetchSemanticsNodes().isNotEmpty()
        }

        // 3. Pata mode steps +10 / -10 cleanly
        composeRule.onNodeWithTag("unit_pata_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("increment_btn_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("qty_input_1").assertTextContains("40")
        composeRule.onNodeWithTag("pata_pieces_readout_1").assertTextContains("400", substring = true)
        composeRule.onNodeWithTag("decrement_btn_1").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("unit_piece_1").performClick()
        composeRule.waitForIdle()

        // 4. Catalog Search Edit updates medicine price in catalog & active cart
        composeRule.onNodeWithTag("bottom_search_input").performTextInput("Ace Plus")
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("edit_catalog_btn_1").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("edit_catalog_btn_1").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("new_med_price_input").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("new_med_price_input").performTextReplacement("3")
        composeRule.onNodeWithTag("save_new_medicine_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("save_new_medicine_button").fetchSemanticsNodes().isEmpty()
        }
        composeRule.onNodeWithTag("clear_bottom_search_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("total_payable_text").assertTextContains("৳318.00")

        // 5. Light Mode Default -> 1-Tap Dark Mode Toggle persists true in DataStore
        val context = ApplicationProvider.getApplicationContext<Context>()
        runBlocking {
            val prefs = withTimeout(5_000L) {
                AppPreferencesRepository(context).preferencesFlow.first()
            }
            assertFalse(prefs.isDarkTheme)
        }
        composeRule.onNodeWithTag("top_theme_toggle_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodes(hasTestTag("top_theme_toggle_btn") and isOn())
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        runBlocking {
            val prefs = withTimeout(5_000L) {
                AppPreferencesRepository(context).preferencesFlow.first()
            }
            assertTrue(prefs.isDarkTheme)
        }
        composeRule.onNodeWithTag("open_dashboard_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("dashboard_theme_toggle_btn").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("dashboard_infographic_breakdown").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_theme_toggle_btn").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodes(hasTestTag("dashboard_theme_toggle_btn") and isOff())
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        runBlocking {
            val prefs = withTimeout(5_000L) {
                AppPreferencesRepository(context).preferencesFlow.first()
            }
            assertFalse(prefs.isDarkTheme)
        }
        composeRule.runOnUiThread {
            composeRule.activity.onBackPressedDispatcher.onBackPressed()
        }
        composeRule.waitForIdle()

        // 6. Finish Bill Sheet quick discount & quick cash presets
        composeRule.onNodeWithTag("finish_bill_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("quick_discount_preset_10").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("quick_cash_50").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("cash_tendered_input").assertTextContains("50.00")
    }

    @Test
    fun `offline product image storage saves compressed JPEG and persists imagePath in Room`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val sourceFile = File(context.cacheDir, "sample_med.png")
        val bmp = Bitmap.createBitmap(120, 120, Bitmap.Config.ARGB_8888)
        FileOutputStream(sourceFile).use { out ->
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        bmp.recycle()

        runBlocking {
            val savedPath = ProductImageStorage.savePickedImage(context, Uri.fromFile(sourceFile)).getOrThrow()
            assertTrue(savedPath.isNotBlank())
            assertTrue(File(savedPath).exists())

            val repo = PharmacyRepository(PharmacyDatabase.getInstance(context).pharmacyDao(), KeystoreCryptoManager())
            val added = repo.addMedicine(
                name = "Sergel",
                powerNumber = "20",
                formType = MedicineForm.CAPSULE,
                sellingPriceCents = 700L,
                barcode = "8901001999999",
                imagePath = savedPath,
            )
            assertEquals(savedPath, added.imagePath)

            val reloaded = repo.catalogMedicines.first { list -> list.any { it.id == added.id } }
                .first { it.id == added.id }
            assertEquals(savedPath, reloaded.imagePath)
        }
        sourceFile.delete()
    }

    @Test
    @Config(qualifiers = "w840dp-h600dp-xxhdpi")
    fun `minimalist infographic adapts to expanded tablet landscape width with nav rail, 2-pane bento, and dark toggle`() {
        composeRule.waitUntil(timeoutMillis = 10_000L) {
            composeRule.onAllNodesWithTag("nav_rail").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("nav_rail").assertIsDisplayed()
        composeRule.onNodeWithTag("nav_dashboard").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("dashboard_expanded_bento").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("dashboard_expanded_bento").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_infographic_breakdown").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_theme_toggle_btn").assertIsDisplayed()
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp-xxhdpi")
    fun `minimalist infographic and top bar adapt cleanly to narrow 320dp mobile width`() {
        navigateHomeToBillAndSwitchToEnglishIfNeeded(switchToEnglish = false)
        composeRule.onNodeWithTag("top_theme_toggle_btn").assertIsDisplayed()
        composeRule.onNodeWithTag("finish_bill_button").assertIsDisplayed()
        composeRule.onNodeWithTag("sticky_current_bill_bar").assertIsDisplayed()
        composeRule.onNodeWithTag("open_dashboard_button").performClick()
        composeRule.waitUntil(timeoutMillis = 5_000L) {
            composeRule.onAllNodesWithTag("dashboard_infographic_breakdown").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("dashboard_infographic_breakdown").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_today_sales").assertIsDisplayed()
        composeRule.onNodeWithTag("dashboard_cash_collected").assertIsDisplayed()
    }
}
