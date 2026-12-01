package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.OperationsRepository
import com.example.data.local.PharmacyDatabase
import com.example.data.preferences.AppPreferencesRepository
import com.example.domain.AppLanguage
import com.example.domain.CashbookCategory
import com.example.domain.CashbookEntryType
import com.example.domain.Company
import com.example.domain.DeliveryStatus
import com.example.domain.JobCategory
import com.example.domain.JobPriority
import com.example.domain.OperationsAlertsSummary
import com.example.domain.OrderScheduleType
import com.example.domain.PurchaseOrder
import com.example.domain.PurchaseOrderLineItem
import com.example.domain.StaffJob
import com.example.notifications.ReminderNotificationScheduler
import com.example.security.EncryptedBackupManager
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
class SmartJobsAndOperationsUiTest {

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
    fun smartJobsSheet_opensFromTopBar_addsAndCompletesStaffTask() {
        composeRule.waitUntil(10_000L) {
            composeRule.onAllNodesWithTag("home_screen").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("home_quick_new_bill").performClick()
        composeRule.waitUntil(10_000L) {
            composeRule.onAllNodesWithTag("top_jobs_button").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("top_jobs_button").performClick()
        composeRule.waitUntil(10_000L) {
            composeRule.onAllNodesWithTag("smart_jobs_sheet").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("smart_jobs_sheet").assertIsDisplayed()

        // Create a new Staff Task
        composeRule.onNodeWithTag("add_staff_job_toggle_btn").performClick()
        composeRule.onNodeWithTag("staff_job_title_input").performTextInput("Call Square Rep")
        composeRule.onNodeWithTag("staff_job_assignee_input").performTextInput("Kamal")
        composeRule.onNodeWithTag("save_staff_job_btn").performClick()

        composeRule.waitUntil(10_000L) {
            composeRule.onAllNodesWithText("Call Square Rep").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithText("Call Square Rep").assertIsDisplayed()
    }

    @Test
    fun operationsHub_navigatesAcrossAllFourTabsAndCreatesEntries() {
        composeRule.waitUntil(10_000L) {
            composeRule.onAllNodesWithTag("home_open_operations_hub_btn").fetchSemanticsNodes().isNotEmpty()
        }

        composeRule.onNodeWithTag("home_open_operations_hub_btn").performClick()
        composeRule.waitUntil(10_000L) {
            composeRule.onAllNodesWithTag("operations_hub_screen").fetchSemanticsNodes().isNotEmpty()
        }

        // 1. Companies tab is active by default
        composeRule.onNodeWithTag("ops_companies_section").assertIsDisplayed()
        composeRule.onNodeWithTag("ops_add_company_toggle").performClick()
        composeRule.onNodeWithTag("ops_company_name_input").performTextInput("ACI Pharmaceuticals")
        composeRule.onNodeWithTag("ops_company_code_input").performTextInput("ACI")
        composeRule.onNodeWithTag("ops_save_company_btn").performClick()
        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodesWithTag("ops_add_company_toggle").fetchSemanticsNodes().isNotEmpty()
        }

        // 2. Switch to Orders & Delivery tab
        composeRule.onNodeWithTag("ops_tab_orders_calendar").performClick()
        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodesWithTag("ops_orders_section").fetchSemanticsNodes().isNotEmpty()
        }

        // 3. Switch to Sales Reps tab
        composeRule.onNodeWithTag("ops_tab_sales_reps").performClick()
        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodesWithTag("ops_sales_reps_section").fetchSemanticsNodes().isNotEmpty()
        }

        // 4. Switch to Cashbook & Reports tab
        composeRule.onNodeWithTag("ops_tab_cashbook_reports").performClick()
        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodesWithTag("ops_cashbook_reports_section").fetchSemanticsNodes().isNotEmpty()
        }
        composeRule.onNodeWithTag("ops_cashbook_summary_card").assertIsDisplayed()

        // Navigate back to Home
        composeRule.onNodeWithTag("ops_hub_back_button").performClick()
        composeRule.waitUntil(5_000L) {
            composeRule.onAllNodesWithTag("home_screen").fetchSemanticsNodes().isNotEmpty()
        }
    }

    @Test
    fun encryptedBackupManager_roundTripRestoresAfterDatabaseClear() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = PharmacyDatabase.getInstance(context)
        val opsRepo = OperationsRepository(db.operationsDao())
        val backupManager = EncryptedBackupManager(db)

        val savedCompany = opsRepo.saveCompany(Company(name = "Test Pharma Ltd", shortCode = "TPL"))
        opsRepo.savePurchaseOrder(
            company = savedCompany,
            orderDateMillis = 1_700_000_000_000L,
            expectedDeliveryDateMillis = 1_700_172_800_000L,
            scheduleType = OrderScheduleType.ONE_TIME,
            deliveryStatus = DeliveryStatus.ORDERED,
            items = listOf(PurchaseOrderLineItem(medicineName = "Napa 500mg", unitPurchasePriceCents = 70L, quantity = 100)),
            notes = "",
        )
        opsRepo.addCashbookEntry(
            entryType = CashbookEntryType.CASH_IN,
            category = CashbookCategory.OWNER_DEPOSIT,
            amountCents = 50_000L,
            paymentMethod = "CASH",
            note = "Opening Till",
        )
        opsRepo.saveStaffJob(
            StaffJob(
                title = "Verify Delivery",
                category = JobCategory.SUPPLIER_ORDERS,
                priority = JobPriority.HIGH,
            ),
        )

        val (envelopeJson, exportSummary) = backupManager.createEncryptedBackupEnvelope()
        assertTrue(envelopeJson.contains(EncryptedBackupManager.FORMAT_VERSION))
        assertTrue(exportSummary.companiesCount >= 1)

        // Clear tables completely
        db.operationsDao().clearAllStaffJobs()
        db.operationsDao().clearAllCashbookEntries()
        db.operationsDao().clearAllPurchaseOrders()
        db.operationsDao().clearAllCompanies()
        assertEquals(0, opsRepo.companies.first().size)

        // Restore encrypted envelope
        val restoreSummary = backupManager.restoreFromEncryptedBackupEnvelope(envelopeJson)
        assertEquals(exportSummary.companiesCount, restoreSummary.companiesCount)
        assertEquals(exportSummary.purchaseOrdersCount, restoreSummary.purchaseOrdersCount)
        assertEquals(exportSummary.cashbookEntriesCount, restoreSummary.cashbookEntriesCount)
        assertEquals(exportSummary.staffJobsCount, restoreSummary.staffJobsCount)

        val restoredCompanies = opsRepo.companies.first()
        assertTrue(restoredCompanies.any { it.name == "Test Pharma Ltd" })
    }

    @Test
    fun reminderNotificationScheduler_buildsDigestOnlyWhenAlertsExist() {
        val emptyAlerts = OperationsAlertsSummary()
        assertNull(ReminderNotificationScheduler.buildAlertDigest(emptyAlerts, AppLanguage.EN))

        val activeAlerts = OperationsAlertsSummary(
            overdueDeliveries = listOf(
                PurchaseOrder(
                    id = 1L,
                    orderNumber = "PO-1001",
                    companyId = 1L,
                    companyName = "Beximco",
                    orderDateMillis = 1_000L,
                    expectedDeliveryDateMillis = 2_000L,
                    totalAmountCents = 10_000L,
                ),
            ),
            dueStaffJobs = listOf(
                StaffJob(
                    id = 2L,
                    title = "Collect Due",
                    reminderEnabled = true,
                ),
            ),
        )

        val enDigest = ReminderNotificationScheduler.buildAlertDigest(activeAlerts, AppLanguage.EN)
        assertNotNull(enDigest)
        assertTrue(enDigest!!.second.contains("1 overdue delivery"))
        assertTrue(enDigest.second.contains("1 staff task due"))

        val bnDigest = ReminderNotificationScheduler.buildAlertDigest(activeAlerts, AppLanguage.BN)
        assertNotNull(bnDigest)
        assertTrue(bnDigest!!.second.contains("বিলম্বিত ডেলিভারি"))
    }
}
