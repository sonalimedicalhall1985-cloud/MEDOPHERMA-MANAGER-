package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "companies",
    indices = [Index(value = ["name"])],
)
data class CompanyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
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

@Entity(
    tableName = "purchase_orders",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["orderDateMillis"]),
        Index(value = ["expectedDeliveryDateMillis"]),
        Index(value = ["deliveryStatus"]),
    ],
)
data class PurchaseOrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val orderNumber: String,
    val companyId: Long,
    val companyName: String,
    val orderDateMillis: Long,
    val expectedDeliveryDateMillis: Long?,
    val scheduleType: String,
    val deliveryStatus: String,
    val itemsJson: String,
    val totalAmountCents: Long,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "order_schedules",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["nextRunDateMillis"]),
    ],
)
data class OrderScheduleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val companyId: Long,
    val companyName: String,
    val title: String,
    val scheduleType: String,
    val dayOfMonth: Int = 1,
    val nextRunDateMillis: Long,
    val expectedLeadDays: Int = 2,
    val itemsJson: String,
    val notes: String = "",
    val isActive: Boolean = true,
    val lastGeneratedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "company_invoices",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["purchaseOrderId"]),
        Index(value = ["invoiceDateMillis"]),
    ],
)
data class CompanyInvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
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

@Entity(
    tableName = "company_payments",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["invoiceId"]),
        Index(value = ["paidAtMillis"]),
    ],
)
data class CompanyPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val companyId: Long,
    val companyName: String,
    val invoiceId: Long? = null,
    val invoiceNumber: String = "",
    val amountCents: Long,
    val paymentMethod: String,
    val referenceNumber: String = "",
    val paidAtMillis: Long,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "cashbook_entries",
    indices = [
        Index(value = ["entryTimestampMillis"]),
        Index(value = ["entryType"]),
        Index(value = ["category"]),
    ],
)
data class CashbookEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val entryType: String,
    val category: String,
    val amountCents: Long,
    val paymentMethod: String,
    val referenceLabel: String = "",
    val note: String = "",
    val entryTimestampMillis: Long,
    val linkedEntityType: String = "",
    val linkedEntityId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "sales_reps",
    indices = [Index(value = ["companyId"]), Index(value = ["name"])],
)
data class SalesRepEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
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

@Entity(
    tableName = "rep_visits",
    indices = [
        Index(value = ["repId"]),
        Index(value = ["companyId"]),
        Index(value = ["visitTimestampMillis"]),
        Index(value = ["followUpDateMillis"]),
    ],
)
data class RepVisitEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val repId: Long,
    val repName: String,
    val companyId: Long,
    val companyName: String,
    val visitTimestampMillis: Long,
    val discussionSummary: String,
    val followUpDateMillis: Long? = null,
    val visitStatus: String,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "communication_logs",
    indices = [
        Index(value = ["companyId"]),
        Index(value = ["repId"]),
        Index(value = ["timestampMillis"]),
    ],
)
data class CommunicationLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val companyId: Long,
    val companyName: String,
    val repId: Long? = null,
    val repName: String = "",
    val channel: String,
    val direction: String,
    val summary: String,
    val timestampMillis: Long,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "staff_jobs",
    indices = [
        Index(value = ["status"]),
        Index(value = ["dueDateMillis"]),
        Index(value = ["category"]),
    ],
)
data class StaffJobEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val notes: String = "",
    val category: String,
    val assigneeName: String = "",
    val dueDateMillis: Long? = null,
    val priority: String,
    val status: String,
    val reminderEnabled: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "staff_members",
    indices = [
        Index(value = ["name"]),
        Index(value = ["isActive"]),
    ],
)
data class StaffMemberEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val role: String = "Counter Staff",
    val phone: String = "",
    val monthlySalaryCents: Long = 0L,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(
    tableName = "salary_payments",
    indices = [
        Index(value = ["staffId"]),
        Index(value = ["salaryMonth"]),
        Index(value = ["paidAtMillis"]),
    ],
)
data class SalaryPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val staffId: Long,
    val staffName: String,
    val salaryMonth: String,
    val paymentType: String = "MONTHLY_SALARY",
    val amountCents: Long,
    val paymentMethod: String = "CASH",
    val paidAtMillis: Long = System.currentTimeMillis(),
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)
