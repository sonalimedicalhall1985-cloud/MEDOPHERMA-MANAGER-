package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface OperationsDao {

    // Companies
    @Query("SELECT * FROM companies ORDER BY isActive DESC, name ASC")
    fun observeAllCompanies(): Flow<List<CompanyEntity>>

    @Query("SELECT COUNT(*) FROM companies")
    suspend fun countCompanies(): Int

    @Query("SELECT * FROM companies WHERE id = :id LIMIT 1")
    suspend fun getCompanyById(id: Long): CompanyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompany(entity: CompanyEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompanies(entities: List<CompanyEntity>)

    @Update
    suspend fun updateCompany(entity: CompanyEntity)

    @Query("DELETE FROM companies WHERE id = :id")
    suspend fun deleteCompanyById(id: Long)

    // Purchase Orders (unlimited history)
    @Query("SELECT * FROM purchase_orders ORDER BY orderDateMillis DESC, id DESC")
    fun observeAllPurchaseOrders(): Flow<List<PurchaseOrderEntity>>

    @Query("SELECT * FROM purchase_orders WHERE id = :id LIMIT 1")
    suspend fun getPurchaseOrderById(id: Long): PurchaseOrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPurchaseOrder(entity: PurchaseOrderEntity): Long

    @Update
    suspend fun updatePurchaseOrder(entity: PurchaseOrderEntity)

    @Query("DELETE FROM purchase_orders WHERE id = :id")
    suspend fun deletePurchaseOrderById(id: Long)

    // Order Schedules (Daily & Monthly)
    @Query("SELECT * FROM order_schedules ORDER BY isActive DESC, nextRunDateMillis ASC")
    fun observeAllOrderSchedules(): Flow<List<OrderScheduleEntity>>

    @Query("SELECT * FROM order_schedules WHERE id = :id LIMIT 1")
    suspend fun getOrderScheduleById(id: Long): OrderScheduleEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderSchedule(entity: OrderScheduleEntity): Long

    @Update
    suspend fun updateOrderSchedule(entity: OrderScheduleEntity)

    @Query("DELETE FROM order_schedules WHERE id = :id")
    suspend fun deleteOrderScheduleById(id: Long)

    // Company Invoices
    @Query("SELECT * FROM company_invoices ORDER BY invoiceDateMillis DESC, id DESC")
    fun observeAllCompanyInvoices(): Flow<List<CompanyInvoiceEntity>>

    @Query("SELECT * FROM company_invoices WHERE id = :id LIMIT 1")
    suspend fun getCompanyInvoiceById(id: Long): CompanyInvoiceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompanyInvoice(entity: CompanyInvoiceEntity): Long

    @Update
    suspend fun updateCompanyInvoice(entity: CompanyInvoiceEntity)

    @Query("DELETE FROM company_invoices WHERE id = :id")
    suspend fun deleteCompanyInvoiceById(id: Long)

    // Company Payments
    @Query("SELECT * FROM company_payments ORDER BY paidAtMillis DESC, id DESC")
    fun observeAllCompanyPayments(): Flow<List<CompanyPaymentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCompanyPayment(entity: CompanyPaymentEntity): Long

    @Query("DELETE FROM company_payments WHERE id = :id")
    suspend fun deleteCompanyPaymentById(id: Long)

    // Cashbook Entries
    @Query("SELECT * FROM cashbook_entries ORDER BY entryTimestampMillis DESC, id DESC")
    fun observeAllCashbookEntries(): Flow<List<CashbookEntryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCashbookEntry(entity: CashbookEntryEntity): Long

    @Query("DELETE FROM cashbook_entries WHERE id = :id")
    suspend fun deleteCashbookEntryById(id: Long)

    @Query("DELETE FROM cashbook_entries WHERE linkedEntityType = :linkedType AND linkedEntityId = :linkedId")
    suspend fun deleteCashbookEntryByLinkedEntity(linkedType: String, linkedId: Long)

    // Sales Representatives
    @Query("SELECT * FROM sales_reps ORDER BY isActive DESC, name ASC")
    fun observeAllSalesReps(): Flow<List<SalesRepEntity>>

    @Query("SELECT COUNT(*) FROM sales_reps")
    suspend fun countSalesReps(): Int

    @Query("SELECT * FROM sales_reps WHERE id = :id LIMIT 1")
    suspend fun getSalesRepById(id: Long): SalesRepEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalesRep(entity: SalesRepEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalesReps(entities: List<SalesRepEntity>)

    @Update
    suspend fun updateSalesRep(entity: SalesRepEntity)

    @Query("DELETE FROM sales_reps WHERE id = :id")
    suspend fun deleteSalesRepById(id: Long)

    // Sales Rep Visits
    @Query("SELECT * FROM rep_visits ORDER BY visitTimestampMillis DESC, id DESC")
    fun observeAllRepVisits(): Flow<List<RepVisitEntity>>

    @Query("SELECT * FROM rep_visits WHERE id = :id LIMIT 1")
    suspend fun getRepVisitById(id: Long): RepVisitEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRepVisit(entity: RepVisitEntity): Long

    @Update
    suspend fun updateRepVisit(entity: RepVisitEntity)

    @Query("DELETE FROM rep_visits WHERE id = :id")
    suspend fun deleteRepVisitById(id: Long)

    // Sales Communication Logs
    @Query("SELECT * FROM communication_logs ORDER BY timestampMillis DESC, id DESC")
    fun observeAllCommunicationLogs(): Flow<List<CommunicationLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCommunicationLog(entity: CommunicationLogEntity): Long

    @Query("DELETE FROM communication_logs WHERE id = :id")
    suspend fun deleteCommunicationLogById(id: Long)

    // Staff Jobs (Smart Job Management)
    @Query("SELECT * FROM staff_jobs ORDER BY CASE WHEN status = 'DONE' THEN 1 ELSE 0 END ASC, dueDateMillis ASC, updatedAt DESC")
    fun observeAllStaffJobs(): Flow<List<StaffJobEntity>>

    @Query("SELECT * FROM staff_jobs WHERE id = :id LIMIT 1")
    suspend fun getStaffJobById(id: Long): StaffJobEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaffJob(entity: StaffJobEntity): Long

    @Update
    suspend fun updateStaffJob(entity: StaffJobEntity)

    @Query("DELETE FROM staff_jobs WHERE id = :id")
    suspend fun deleteStaffJobById(id: Long)

    // Staff Members (Payroll Directory)
    @Query("SELECT * FROM staff_members ORDER BY isActive DESC, name ASC")
    fun observeAllStaffMembers(): Flow<List<StaffMemberEntity>>

    @Query("SELECT * FROM staff_members WHERE id = :id LIMIT 1")
    suspend fun getStaffMemberById(id: Long): StaffMemberEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaffMember(entity: StaffMemberEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaffMembers(entities: List<StaffMemberEntity>)

    @Update
    suspend fun updateStaffMember(entity: StaffMemberEntity)

    @Query("DELETE FROM staff_members WHERE id = :id")
    suspend fun deleteStaffMemberById(id: Long)

    // Salary Payments Ledger
    @Query("SELECT * FROM salary_payments ORDER BY paidAtMillis DESC, id DESC")
    fun observeAllSalaryPayments(): Flow<List<SalaryPaymentEntity>>

    @Query("SELECT * FROM salary_payments WHERE id = :id LIMIT 1")
    suspend fun getSalaryPaymentById(id: Long): SalaryPaymentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalaryPayment(entity: SalaryPaymentEntity): Long

    @Query("DELETE FROM salary_payments WHERE id = :id")
    suspend fun deleteSalaryPaymentById(id: Long)

    @Transaction
    suspend fun insertSalaryPaymentWithCashbook(
        payment: SalaryPaymentEntity,
        voucherPrefix: String,
        cashNote: String,
    ): Long {
        val paymentId = insertSalaryPayment(payment)
        insertCashbookEntry(
            CashbookEntryEntity(
                entryType = "CASH_OUT",
                category = "STAFF_SALARY",
                amountCents = payment.amountCents,
                paymentMethod = payment.paymentMethod,
                referenceLabel = "$voucherPrefix-$paymentId",
                note = cashNote,
                entryTimestampMillis = payment.paidAtMillis,
                linkedEntityType = "SALARY_PAYMENT",
                linkedEntityId = paymentId,
                createdAt = payment.createdAt,
            ),
        )
        return paymentId
    }

    @Transaction
    suspend fun deleteSalaryPaymentWithCashbook(paymentId: Long) {
        deleteCashbookEntryByLinkedEntity("SALARY_PAYMENT", paymentId)
        deleteSalaryPaymentById(paymentId)
    }

    // Snapshot & Restore Helpers (for Module 14 Backup/Sync)
    @Query("SELECT * FROM staff_jobs")
    suspend fun getAllStaffJobsOnce(): List<StaffJobEntity>

    @Query("SELECT * FROM companies")
    suspend fun getAllCompaniesOnce(): List<CompanyEntity>

    @Query("SELECT * FROM purchase_orders")
    suspend fun getAllPurchaseOrdersOnce(): List<PurchaseOrderEntity>

    @Query("SELECT * FROM order_schedules")
    suspend fun getAllOrderSchedulesOnce(): List<OrderScheduleEntity>

    @Query("SELECT * FROM company_invoices")
    suspend fun getAllCompanyInvoicesOnce(): List<CompanyInvoiceEntity>

    @Query("SELECT * FROM company_payments")
    suspend fun getAllCompanyPaymentsOnce(): List<CompanyPaymentEntity>

    @Query("SELECT * FROM cashbook_entries")
    suspend fun getAllCashbookEntriesOnce(): List<CashbookEntryEntity>

    @Query("SELECT * FROM sales_reps")
    suspend fun getAllSalesRepsOnce(): List<SalesRepEntity>

    @Query("SELECT * FROM rep_visits")
    suspend fun getAllRepVisitsOnce(): List<RepVisitEntity>

    @Query("SELECT * FROM communication_logs")
    suspend fun getAllCommunicationLogsOnce(): List<CommunicationLogEntity>

    @Query("SELECT * FROM staff_members")
    suspend fun getAllStaffMembersOnce(): List<StaffMemberEntity>

    @Query("SELECT * FROM salary_payments")
    suspend fun getAllSalaryPaymentsOnce(): List<SalaryPaymentEntity>

    @Query("DELETE FROM staff_jobs")
    suspend fun clearAllStaffJobs()

    @Query("DELETE FROM companies")
    suspend fun clearAllCompanies()

    @Query("DELETE FROM purchase_orders")
    suspend fun clearAllPurchaseOrders()

    @Query("DELETE FROM order_schedules")
    suspend fun clearAllOrderSchedules()

    @Query("DELETE FROM company_invoices")
    suspend fun clearAllCompanyInvoices()

    @Query("DELETE FROM company_payments")
    suspend fun clearAllCompanyPayments()

    @Query("DELETE FROM cashbook_entries")
    suspend fun clearAllCashbookEntries()

    @Query("DELETE FROM sales_reps")
    suspend fun clearAllSalesReps()

    @Query("DELETE FROM rep_visits")
    suspend fun clearAllRepVisits()

    @Query("DELETE FROM communication_logs")
    suspend fun clearAllCommunicationLogs()

    @Query("DELETE FROM staff_members")
    suspend fun clearAllStaffMembers()

    @Query("DELETE FROM salary_payments")
    suspend fun clearAllSalaryPayments()
}
