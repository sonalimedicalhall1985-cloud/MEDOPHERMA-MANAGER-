package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.OperationsRepository
import com.example.data.local.PharmacyDatabase
import com.example.domain.CashbookCategory
import com.example.domain.CashbookEntryType
import com.example.domain.CommunicationChannel
import com.example.domain.CommunicationDirection
import com.example.domain.Company
import com.example.domain.CompanyPaymentMethod
import com.example.domain.DeliveryStatus
import com.example.domain.JobCategory
import com.example.domain.JobPriority
import com.example.domain.JobStatus
import com.example.domain.OperationsCalculator
import com.example.domain.OrderScheduleType
import com.example.domain.PurchaseOrderLineItem
import com.example.domain.ReportPeriod
import com.example.domain.SalesRep
import com.example.domain.StaffJob
import com.example.domain.VisitStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OperationsDataLayerTest {

    private lateinit var context: Context
    private lateinit var database: PharmacyDatabase
    private lateinit var repository: OperationsRepository

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        PharmacyDatabase.resetInstanceForTests()
        context.deleteDatabase("sonali_medical_encrypted_pos.db")
        database = PharmacyDatabase.getInstance(context)
        repository = OperationsRepository(database.operationsDao())
    }

    @After
    fun tearDown() {
        PharmacyDatabase.resetInstanceForTests()
    }

    @Test
    fun `order workflow persists company, purchase order, delivery tracking, invoice, payment, and cashbook`() = runBlocking {
        repository.ensureSeeded()
        val companies = repository.companies.first()
        assertTrue(companies.size >= 4)

        val customCompany = repository.saveCompany(
            Company(
                name = "Acme Laboratories",
                shortCode = "ACM",
                phone = "01711998877",
                address = "Dhaka Depot",
                paymentTerms = "15 Days",
            ),
        )
        assertTrue(customCompany.id > 0L)

        val now = System.currentTimeMillis()
        val expectedDelivery = now + 2 * 86_400_000L
        val order = repository.savePurchaseOrder(
            company = customCompany,
            orderDateMillis = now,
            expectedDeliveryDateMillis = expectedDelivery,
            scheduleType = OrderScheduleType.ONE_TIME,
            deliveryStatus = DeliveryStatus.ORDERED,
            items = listOf(
                PurchaseOrderLineItem(
                    medicineId = 1L,
                    medicineName = "Ace Plus",
                    powerText = "500+65mg",
                    unitLabel = "Box",
                    unitPurchasePriceCents = 18_000L,
                    quantity = 5,
                ),
            ),
            notes = "Urgent stock refill",
        )
        assertEquals(90_000L, order.totalAmountCents)
        assertEquals(DeliveryStatus.ORDERED, order.deliveryStatus)

        val updatedOrder = repository.updatePurchaseOrderDelivery(
            orderId = order.id,
            newStatus = DeliveryStatus.DELIVERED,
        )
        assertNotNull(updatedOrder)
        assertEquals(DeliveryStatus.DELIVERED, updatedOrder?.deliveryStatus)

        val invoice = repository.saveCompanyInvoice(
            invoiceNumber = "INV-ACM-901",
            company = customCompany,
            purchaseOrderId = order.id,
            purchaseOrderNumber = order.orderNumber,
            invoiceDateMillis = now,
            dueDateMillis = now + 10 * 86_400_000L,
            subtotalCents = 90_000L,
            discountCents = 2_000L,
            notes = "Verified invoice",
        )
        assertEquals(88_000L, invoice.netTotalCents)

        val payment = repository.recordCompanyPayment(
            company = customCompany,
            invoice = invoice,
            amountCents = 50_000L,
            paymentMethod = CompanyPaymentMethod.BKASH,
            referenceNumber = "TXN998811",
            paidAtMillis = now,
            recordInCashbook = true,
            notes = "Partial bKash payment",
        )
        assertEquals(50_000L, payment.amountCents)

        val invoices = repository.companyInvoices.first()
        val payments = repository.companyPayments.first()
        val invoiceDueList = OperationsCalculator.computeInvoicesWithDue(invoices, payments)
        val matched = invoiceDueList.first { it.invoice.id == invoice.id }
        assertEquals(50_000L, matched.paidCents)
        assertEquals(38_000L, matched.outstandingDueCents)

        val cashEntries = repository.cashbookEntries.first()
        assertEquals(1, cashEntries.size)
        assertEquals(CashbookEntryType.CASH_OUT, cashEntries.first().entryType)
        assertEquals(CashbookCategory.COMPANY_PAYMENT, cashEntries.first().category)
        assertEquals(50_000L, cashEntries.first().amountCents)
    }

    @Test
    fun `daily and monthly order schedules generate orders and advance next run date`() = runBlocking {
        repository.ensureSeeded()
        val company = repository.companies.first().first()
        val now = System.currentTimeMillis()

        val schedule = repository.saveOrderSchedule(
            company = company,
            title = "Monthly Beximco Order",
            scheduleType = OrderScheduleType.MONTHLY,
            dayOfMonth = 15,
            nextRunDateMillis = now,
            expectedLeadDays = 3,
            items = listOf(
                PurchaseOrderLineItem(
                    medicineName = "Napa Extra",
                    unitLabel = "Box",
                    unitPurchasePriceCents = 15_000L,
                    quantity = 4,
                ),
            ),
            notes = "Regular monthly order",
        )
        assertEquals(60_000L, schedule.estimatedTotalCents)

        val generatedOrder = repository.generateOrderFromSchedule(schedule.id)
        assertNotNull(generatedOrder)
        assertEquals(60_000L, generatedOrder?.totalAmountCents)
        assertEquals(OrderScheduleType.MONTHLY, generatedOrder?.scheduleType)

        val updatedSchedule = repository.orderSchedules.first().first { it.id == schedule.id }
        assertNotNull(updatedSchedule.lastGeneratedAt)
        assertTrue(updatedSchedule.nextRunDateMillis > now)
    }

    @Test
    fun `sales rep workflow records visits, follow-up alerts, and communication history`() = runBlocking {
        repository.ensureSeeded()
        val company = repository.companies.first().first()
        val rep = repository.saveSalesRep(
            SalesRep(
                companyId = company.id,
                companyName = company.name,
                name = "Kamrul Hasan",
                phone = "01911002233",
                territory = "Niamati",
            ),
        )
        assertTrue(rep.id > 0L)

        val now = System.currentTimeMillis()
        val followUpDueToday = now - 3_600_000L
        val visit = repository.saveRepVisit(
            rep = rep,
            visitTimestampMillis = now,
            discussionSummary = "Discussed monthly discount slab and fast delivery",
            followUpDateMillis = followUpDueToday,
            visitStatus = VisitStatus.FOLLOW_UP_DUE,
        )
        assertEquals(rep.id, visit.repId)

        val comms = repository.communicationLogs.first()
        assertTrue(comms.any { it.repId == rep.id && it.channel == CommunicationChannel.IN_PERSON })

        repository.addCommunicationLog(
            companyId = company.id,
            companyName = company.name,
            repId = rep.id,
            repName = rep.name,
            channel = CommunicationChannel.WHATSAPP,
            direction = CommunicationDirection.OUTBOUND,
            summary = "Sent updated order list on WhatsApp",
        )
        val allComms = repository.communicationLogs.first()
        assertEquals(2, allComms.size)

        val alerts = OperationsCalculator.buildAlertsSummary(
            orders = emptyList(),
            schedules = emptyList(),
            invoicesWithDue = emptyList(),
            visits = repository.repVisits.first(),
            referenceTimeMillis = now,
        )
        assertEquals(1, alerts.dueFollowUpVisits.size)
    }

    @Test
    fun `cashbook balances and financial report aggregate period totals accurately`() = runBlocking {
        val now = System.currentTimeMillis()
        repository.addCashbookEntry(
            entryType = CashbookEntryType.CASH_IN,
            category = CashbookCategory.OWNER_DEPOSIT,
            amountCents = 200_000L,
            paymentMethod = "CASH",
            note = "Opening counter cash",
            entryTimestampMillis = now - 2 * 86_400_000L,
        )
        repository.addCashbookEntry(
            entryType = CashbookEntryType.CASH_IN,
            category = CashbookCategory.CUSTOMER_SALE,
            amountCents = 45_000L,
            paymentMethod = "BKASH",
            note = "Morning sales",
            entryTimestampMillis = now,
        )
        repository.addCashbookEntry(
            entryType = CashbookEntryType.CASH_OUT,
            category = CashbookCategory.OPERATING_EXPENSE,
            amountCents = 15_000L,
            paymentMethod = "CASH",
            note = "Electricity bill",
            entryTimestampMillis = now,
        )

        val entries = repository.cashbookEntries.first()
        val (todayStart, todayEnd) = OperationsCalculator.dayRangeMillis(now)
        val todayCashSummary = OperationsCalculator.calculateCashbookSummary(
            allEntries = entries,
            periodStartMillis = todayStart,
            periodEndMillis = todayEnd,
        )
        assertEquals(200_000L, todayCashSummary.openingBalanceCents)
        assertEquals(45_000L, todayCashSummary.totalCashInCents)
        assertEquals(15_000L, todayCashSummary.totalCashOutCents)
        assertEquals(230_000L, todayCashSummary.closingBalanceCents)

        val report = OperationsCalculator.buildFinancialReport(
            period = ReportPeriod.TODAY,
            customerInvoices = emptyList(),
            purchaseOrders = emptyList(),
            companyLedgers = emptyList(),
            companyInvoices = emptyList(),
            companyPayments = emptyList(),
            cashbookEntries = entries,
            referenceTimeMillis = now,
        )
        assertEquals(15_000L, report.operatingExpensesCents)
        assertEquals(230_000L, report.netCashPositionCents)
    }

    @Test
    fun `staff jobs support assignment, due date reminders, and status transitions`() = runBlocking {
        val now = System.currentTimeMillis()
        val job = repository.saveStaffJob(
            StaffJob(
                title = "Verify Beximco bill & settle due",
                notes = "Match invoice total before payment",
                category = JobCategory.SUPPLIER_ORDERS,
                assigneeName = "Rahim",
                dueDateMillis = now,
                priority = JobPriority.HIGH,
                status = JobStatus.PENDING,
                reminderEnabled = true,
            ),
        )
        assertTrue(job.id > 0L)

        val alertsDue = OperationsCalculator.buildAlertsSummary(
            orders = emptyList(),
            schedules = emptyList(),
            invoicesWithDue = emptyList(),
            visits = emptyList(),
            staffJobs = repository.staffJobs.first(),
            referenceTimeMillis = now,
        )
        assertEquals(1, alertsDue.dueStaffJobs.size)

        repository.updateStaffJobStatus(job.id, JobStatus.DONE)
        val afterDone = OperationsCalculator.buildAlertsSummary(
            orders = emptyList(),
            schedules = emptyList(),
            invoicesWithDue = emptyList(),
            visits = emptyList(),
            staffJobs = repository.staffJobs.first(),
            referenceTimeMillis = now,
        )
        assertEquals(0, afterDone.dueStaffJobs.size)
    }
}
