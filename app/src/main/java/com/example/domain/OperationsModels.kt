package com.example.domain

import androidx.compose.runtime.Immutable

enum class OperationsSection {
    COMPANIES,
    ORDERS_CALENDAR,
    SALES_REPS,
    CASHBOOK_REPORTS,
}

enum class OrderScheduleType {
    ONE_TIME,
    DAILY,
    MONTHLY,
}

enum class DeliveryStatus {
    DRAFT,
    ORDERED,
    IN_TRANSIT,
    PARTIALLY_RECEIVED,
    DELIVERED,
    CANCELLED;

    fun nextRecommended(): DeliveryStatus = when (this) {
        DRAFT -> ORDERED
        ORDERED -> IN_TRANSIT
        IN_TRANSIT -> DELIVERED
        PARTIALLY_RECEIVED -> DELIVERED
        DELIVERED -> DELIVERED
        CANCELLED -> CANCELLED
    }
}

enum class CompanyPaymentMethod {
    CASH,
    BANK,
    BKASH,
    NAGAD,
    ROCKET,
    CHEQUE,
}

enum class CashbookEntryType {
    CASH_IN,
    CASH_OUT,
}

enum class CashbookCategory {
    CUSTOMER_SALE,
    DUE_COLLECTION,
    COMPANY_PAYMENT,
    OPERATING_EXPENSE,
    OWNER_DEPOSIT,
    OWNER_WITHDRAWAL,
    MANUAL_CASH_SALE,
    STAFF_SALARY,
    RENT_UTILITIES,
    ELECTRICITY_INTERNET,
    SHOP_SUPPLIES,
    TRANSPORT_COURIER,
    TEA_REFRESHMENT,
    MAINTENANCE_REPAIR,
    OTHER;

    fun isOperatingExpense(): Boolean = when (this) {
        OPERATING_EXPENSE,
        RENT_UTILITIES,
        ELECTRICITY_INTERNET,
        SHOP_SUPPLIES,
        TRANSPORT_COURIER,
        TEA_REFRESHMENT,
        MAINTENANCE_REPAIR,
        STAFF_SALARY -> true
        else -> false
    }

    companion object {
        val CASH_IN_OPTIONS = listOf(
            MANUAL_CASH_SALE,
            DUE_COLLECTION,
            OWNER_DEPOSIT,
            OTHER,
        )

        val EXPENSE_OPTIONS = listOf(
            RENT_UTILITIES,
            ELECTRICITY_INTERNET,
            SHOP_SUPPLIES,
            TRANSPORT_COURIER,
            TEA_REFRESHMENT,
            MAINTENANCE_REPAIR,
            OPERATING_EXPENSE,
            COMPANY_PAYMENT,
            OWNER_WITHDRAWAL,
            OTHER,
        )
    }
}

enum class SalaryPaymentType {
    MONTHLY_SALARY,
    ADVANCE,
    BONUS,
}

enum class DayBookLedgerFilter {
    ALL,
    CASH_SALES,
    EXPENSES,
    SALARY,
}

enum class DayBookSubTab {
    LEDGER,
    EXPENSES,
    SALARY,
    SCHEDULE,
}

enum class VisitStatus {
    SCHEDULED,
    COMPLETED,
    FOLLOW_UP_DUE,
    CANCELLED,
}

enum class CommunicationChannel {
    CALL,
    WHATSAPP,
    SMS,
    IN_PERSON,
    NOTE,
}

enum class CommunicationDirection {
    OUTBOUND,
    INBOUND,
}

enum class ReportPeriod {
    TODAY,
    THIS_WEEK,
    THIS_MONTH,
    ALL_TIME,
    CUSTOM,
}

enum class JobCategory {
    BILLING_PRINT,
    RETURNS_DUES,
    SUPPLIER_ORDERS,
    CASH_REPORTS,
    STAFF_TASKS,
}

enum class JobPriority {
    NORMAL,
    HIGH,
    URGENT,
}

enum class JobStatus {
    PENDING,
    IN_PROGRESS,
    DONE,
}

@Immutable
data class StaffJob(
    val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val category: JobCategory = JobCategory.STAFF_TASKS,
    val assigneeName: String = "",
    val dueDateMillis: Long? = null,
    val priority: JobPriority = JobPriority.NORMAL,
    val status: JobStatus = JobStatus.PENDING,
    val reminderEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Immutable
data class Company(
    val id: Long = 0L,
    val name: String,
    val shortCode: String = "",
    val phone: String = "",
    val email: String = "",
    val address: String = "",
    val paymentTerms: String = "",
    val notes: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Immutable
data class PurchaseOrderLineItem(
    val medicineId: Long = 0L,
    val medicineName: String,
    val powerText: String = "",
    val unitLabel: String = "Piece",
    val unitPurchasePriceCents: Long,
    val quantity: Int,
) {
    val lineTotalCents: Long
        get() = if (quantity > 0 && unitPurchasePriceCents > 0L) {
            unitPurchasePriceCents * quantity.toLong()
        } else {
            0L
        }
}

@Immutable
data class PurchaseOrder(
    val id: Long = 0L,
    val orderNumber: String,
    val companyId: Long,
    val companyName: String,
    val orderDateMillis: Long,
    val expectedDeliveryDateMillis: Long?,
    val scheduleType: OrderScheduleType = OrderScheduleType.ONE_TIME,
    val deliveryStatus: DeliveryStatus = DeliveryStatus.ORDERED,
    val items: List<PurchaseOrderLineItem> = emptyList(),
    val totalAmountCents: Long,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Immutable
data class OrderSchedule(
    val id: Long = 0L,
    val companyId: Long,
    val companyName: String,
    val title: String,
    val scheduleType: OrderScheduleType,
    val dayOfMonth: Int = 1,
    val nextRunDateMillis: Long,
    val expectedLeadDays: Int = 2,
    val items: List<PurchaseOrderLineItem> = emptyList(),
    val notes: String = "",
    val isActive: Boolean = true,
    val lastGeneratedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val estimatedTotalCents: Long
        get() = items.sumOf { it.lineTotalCents }
}

@Immutable
data class CompanyInvoice(
    val id: Long = 0L,
    val invoiceNumber: String,
    val companyId: Long,
    val companyName: String,
    val purchaseOrderId: Long? = null,
    val purchaseOrderNumber: String = "",
    val invoiceDateMillis: Long,
    val dueDateMillis: Long? = null,
    val subtotalCents: Long,
    val discountCents: Long = 0L,
    val netTotalCents: Long,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Immutable
data class CompanyPayment(
    val id: Long = 0L,
    val companyId: Long,
    val companyName: String,
    val invoiceId: Long? = null,
    val invoiceNumber: String = "",
    val amountCents: Long,
    val paymentMethod: CompanyPaymentMethod = CompanyPaymentMethod.CASH,
    val referenceNumber: String = "",
    val paidAtMillis: Long,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Immutable
data class CompanyInvoiceWithDue(
    val invoice: CompanyInvoice,
    val paidCents: Long,
    val outstandingDueCents: Long,
) {
    val isSettled: Boolean get() = outstandingDueCents <= 0L
}

@Immutable
data class CompanyLedgerSummary(
    val company: Company,
    val ordersCount: Int,
    val openOrdersCount: Int,
    val totalInvoicedCents: Long,
    val totalPaidCents: Long,
    val outstandingDueCents: Long,
    val repsCount: Int,
)

@Immutable
data class CashbookEntry(
    val id: Long = 0L,
    val entryType: CashbookEntryType,
    val category: CashbookCategory,
    val amountCents: Long,
    val paymentMethod: String = "CASH",
    val referenceLabel: String = "",
    val note: String = "",
    val entryTimestampMillis: Long,
    val linkedEntityType: String = "",
    val linkedEntityId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Immutable
data class CashbookSummary(
    val openingBalanceCents: Long = 0L,
    val totalCashInCents: Long = 0L,
    val totalCashOutCents: Long = 0L,
    val netChangeCents: Long = 0L,
    val closingBalanceCents: Long = 0L,
)

@Immutable
data class SalesRep(
    val id: Long = 0L,
    val companyId: Long,
    val companyName: String,
    val name: String,
    val phone: String = "",
    val whatsappPhone: String = "",
    val territory: String = "",
    val designation: String = "Medical Representative",
    val notes: String = "",
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Immutable
data class RepVisit(
    val id: Long = 0L,
    val repId: Long,
    val repName: String,
    val companyId: Long,
    val companyName: String,
    val visitTimestampMillis: Long,
    val discussionSummary: String,
    val followUpDateMillis: Long? = null,
    val visitStatus: VisitStatus = VisitStatus.COMPLETED,
    val createdAt: Long = System.currentTimeMillis(),
)

@Immutable
data class CommunicationLog(
    val id: Long = 0L,
    val companyId: Long,
    val companyName: String,
    val repId: Long? = null,
    val repName: String = "",
    val channel: CommunicationChannel,
    val direction: CommunicationDirection = CommunicationDirection.OUTBOUND,
    val summary: String,
    val timestampMillis: Long,
    val createdAt: Long = System.currentTimeMillis(),
)

@Immutable
data class FinancialReportSummary(
    val period: ReportPeriod = ReportPeriod.THIS_MONTH,
    val startDateMillis: Long = 0L,
    val endDateMillis: Long = 0L,
    val customerSalesCents: Long = 0L,
    val customerCollectedCents: Long = 0L,
    val customerDueCents: Long = 0L,
    val customerBillsCount: Int = 0,
    val purchaseOrdersTotalCents: Long = 0L,
    val purchaseOrdersCount: Int = 0,
    val companyInvoicedCents: Long = 0L,
    val companyPaidCents: Long = 0L,
    val companyOutstandingDueCents: Long = 0L,
    val operatingExpensesCents: Long = 0L,
    val cashbookInCents: Long = 0L,
    val cashbookOutCents: Long = 0L,
    val netCashPositionCents: Long = 0L,
    val topCompanyPayables: List<CompanyLedgerSummary> = emptyList(),
)

@Immutable
data class OperationsAlertsSummary(
    val overdueDeliveries: List<PurchaseOrder> = emptyList(),
    val todayDeliveries: List<PurchaseOrder> = emptyList(),
    val upcomingDeliveries: List<PurchaseOrder> = emptyList(),
    val dueOrderSchedules: List<OrderSchedule> = emptyList(),
    val overdueCompanyInvoices: List<CompanyInvoiceWithDue> = emptyList(),
    val dueFollowUpVisits: List<RepVisit> = emptyList(),
    val dueStaffJobs: List<StaffJob> = emptyList(),
) {
    val totalAlertCount: Int
        get() = overdueDeliveries.size +
            todayDeliveries.size +
            dueOrderSchedules.size +
            overdueCompanyInvoices.size +
            dueFollowUpVisits.size +
            dueStaffJobs.size
}

@Immutable
data class StaffMember(
    val id: Long = 0L,
    val name: String,
    val role: String = "Counter Staff",
    val phone: String = "",
    val monthlySalaryCents: Long = 0L,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Immutable
data class SalaryPayment(
    val id: Long = 0L,
    val staffId: Long,
    val staffName: String,
    val salaryMonth: String,
    val paymentType: SalaryPaymentType = SalaryPaymentType.MONTHLY_SALARY,
    val amountCents: Long,
    val paymentMethod: String = "CASH",
    val paidAtMillis: Long = System.currentTimeMillis(),
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Immutable
data class StaffPayrollSummary(
    val staff: StaffMember,
    val salaryMonth: String,
    val paidMonthlyCents: Long,
    val paidAdvanceCents: Long,
    val paidBonusCents: Long,
    val totalPaidThisMonthCents: Long,
    val remainingMonthlySalaryCents: Long,
    val recentPayments: List<SalaryPayment> = emptyList(),
)

@Immutable
data class ExpenseCategoryBreakdown(
    val category: CashbookCategory,
    val totalCents: Long,
    val entryCount: Int,
    val shareFraction: Float,
)

@Immutable
data class DayBookSummary(
    val period: ReportPeriod = ReportPeriod.TODAY,
    val openingBalanceCents: Long = 0L,
    val manualCashSalesCents: Long = 0L,
    val otherCashInCents: Long = 0L,
    val totalCashInCents: Long = 0L,
    val staffSalaryPaidCents: Long = 0L,
    val shopExpensesCents: Long = 0L,
    val companyPaymentsOutCents: Long = 0L,
    val totalCashOutCents: Long = 0L,
    val netCashFlowCents: Long = 0L,
    val closingBalanceCents: Long = 0L,
    val todayDeliveriesCount: Int = 0,
    val overdueDeliveriesCount: Int = 0,
    val dueSchedulesCount: Int = 0,
    val monthSalaryBudgetCents: Long = 0L,
    val monthSalaryPaidCents: Long = 0L,
    val monthSalaryRemainingCents: Long = 0L,
    val expenseBreakdowns: List<ExpenseCategoryBreakdown> = emptyList(),
)
