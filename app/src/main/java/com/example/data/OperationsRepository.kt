package com.example.data

import com.example.data.local.CashbookEntryEntity
import com.example.data.local.CompanyEntity
import com.example.data.local.CompanyInvoiceEntity
import com.example.data.local.CompanyPaymentEntity
import com.example.data.local.OperationsDao
import com.example.data.local.OrderScheduleEntity
import com.example.data.local.PurchaseOrderEntity
import com.example.data.local.RepVisitEntity
import com.example.data.local.SalesRepEntity
import com.example.data.local.CommunicationLogEntity
import com.example.data.local.StaffJobEntity
import com.example.domain.CashbookCategory
import com.example.domain.CashbookEntry
import com.example.domain.CashbookEntryType
import com.example.domain.CommunicationChannel
import com.example.domain.CommunicationDirection
import com.example.domain.CommunicationLog
import com.example.domain.Company
import com.example.domain.CompanyInvoice
import com.example.domain.CompanyPayment
import com.example.domain.CompanyPaymentMethod
import com.example.domain.DeliveryStatus
import com.example.domain.JobCategory
import com.example.domain.JobPriority
import com.example.domain.JobStatus
import com.example.domain.OperationsCalculator
import com.example.domain.OrderSchedule
import com.example.domain.OrderScheduleType
import com.example.domain.PurchaseOrder
import com.example.domain.PurchaseOrderLineItem
import com.example.domain.RepVisit
import com.example.domain.SalaryPayment
import com.example.domain.SalaryPaymentType
import com.example.domain.SalesRep
import com.example.domain.StaffJob
import com.example.domain.StaffMember
import com.example.domain.VisitStatus
import com.example.data.local.SalaryPaymentEntity
import com.example.data.local.StaffMemberEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class OperationsRepository(
    private val dao: OperationsDao,
) {
    val companies: Flow<List<Company>> = dao.observeAllCompanies().map { list ->
        list.map { it.toDomain() }
    }

    val purchaseOrders: Flow<List<PurchaseOrder>> = dao.observeAllPurchaseOrders().map { list ->
        list.map { it.toDomain() }
    }

    val orderSchedules: Flow<List<OrderSchedule>> = dao.observeAllOrderSchedules().map { list ->
        list.map { it.toDomain() }
    }

    val companyInvoices: Flow<List<CompanyInvoice>> = dao.observeAllCompanyInvoices().map { list ->
        list.map { it.toDomain() }
    }

    val companyPayments: Flow<List<CompanyPayment>> = dao.observeAllCompanyPayments().map { list ->
        list.map { it.toDomain() }
    }

    val cashbookEntries: Flow<List<CashbookEntry>> = dao.observeAllCashbookEntries().map { list ->
        list.map { it.toDomain() }
    }

    val salesReps: Flow<List<SalesRep>> = dao.observeAllSalesReps().map { list ->
        list.map { it.toDomain() }
    }

    val repVisits: Flow<List<RepVisit>> = dao.observeAllRepVisits().map { list ->
        list.map { it.toDomain() }
    }

    val communicationLogs: Flow<List<CommunicationLog>> = dao.observeAllCommunicationLogs().map { list ->
        list.map { it.toDomain() }
    }

    val staffJobs: Flow<List<StaffJob>> = dao.observeAllStaffJobs().map { list ->
        list.map { it.toDomain() }
    }

    val staffMembers: Flow<List<StaffMember>> = dao.observeAllStaffMembers().map { list ->
        list.map { it.toDomain() }
    }

    val salaryPayments: Flow<List<SalaryPayment>> = dao.observeAllSalaryPayments().map { list ->
        list.map { it.toDomain() }
    }

    suspend fun ensureSeeded(): Unit = withContext(Dispatchers.IO) {
        if (dao.countCompanies() == 0) {
            dao.insertCompanies(defaultSeedCompanies())
        }
        if (dao.countSalesReps() == 0 && dao.countCompanies() > 0) {
            val allCompanies = dao.getAllCompaniesOnce()
            val seeds = buildList {
                allCompanies.firstOrNull { it.shortCode == "BEX" }?.let { comp ->
                    add(
                        SalesRepEntity(
                            companyId = comp.id,
                            companyName = comp.name,
                            name = "Md. Tariqul Islam",
                            phone = "01711223344",
                            whatsappPhone = "01711223344",
                            territory = "Niamati & Bakerganj",
                            designation = "Senior Medical Representative",
                        ),
                    )
                }
                allCompanies.firstOrNull { it.shortCode == "SQR" }?.let { comp ->
                    add(
                        SalesRepEntity(
                            companyId = comp.id,
                            companyName = comp.name,
                            name = "Farhana Rahman",
                            phone = "01812334455",
                            whatsappPhone = "01812334455",
                            territory = "Barishal South",
                            designation = "Territory Officer",
                        ),
                    )
                }
            }
            if (seeds.isNotEmpty()) {
                dao.insertSalesReps(seeds)
            }
        }
    }

    // --- Module 1: Companies ---

    suspend fun saveCompany(company: Company): Company = withContext(Dispatchers.IO) {
        val entity = CompanyEntity(
            id = company.id,
            name = company.name.trim(),
            shortCode = company.shortCode.trim(),
            phone = company.phone.trim(),
            email = company.email.trim(),
            address = company.address.trim(),
            paymentTerms = company.paymentTerms.trim(),
            notes = company.notes.trim(),
            isActive = company.isActive,
            createdAt = company.createdAt,
        )
        val savedId = if (entity.id > 0L) {
            dao.updateCompany(entity)
            entity.id
        } else {
            dao.insertCompany(entity)
        }
        entity.copy(id = savedId).toDomain()
    }

    suspend fun deleteCompany(companyId: Long) = withContext(Dispatchers.IO) {
        dao.deleteCompanyById(companyId)
    }

    // --- Modules 2, 11, 12: Purchase Orders & Delivery Tracking ---

    suspend fun savePurchaseOrder(
        id: Long = 0L,
        company: Company,
        orderDateMillis: Long,
        expectedDeliveryDateMillis: Long?,
        scheduleType: OrderScheduleType,
        deliveryStatus: DeliveryStatus,
        items: List<PurchaseOrderLineItem>,
        notes: String,
    ): PurchaseOrder = withContext(Dispatchers.IO) {
        val cleanItems = items.filter { it.quantity > 0 && it.medicineName.isNotBlank() }
        val totalCents = cleanItems.sumOf { it.lineTotalCents }
        val existing = if (id > 0L) dao.getPurchaseOrderById(id) else null
        val now = System.currentTimeMillis()
        val orderNumber = existing?.orderNumber ?: generateOrderNumber(now)
        val entity = PurchaseOrderEntity(
            id = existing?.id ?: 0L,
            orderNumber = orderNumber,
            companyId = company.id,
            companyName = company.name,
            orderDateMillis = orderDateMillis,
            expectedDeliveryDateMillis = expectedDeliveryDateMillis,
            scheduleType = scheduleType.name,
            deliveryStatus = deliveryStatus.name,
            itemsJson = orderItemsToJson(cleanItems),
            totalAmountCents = totalCents,
            notes = notes.trim(),
            createdAt = existing?.createdAt ?: now,
            updatedAt = now,
        )
        val savedId = dao.insertPurchaseOrder(entity)
        entity.copy(id = if (entity.id > 0L) entity.id else savedId).toDomain()
    }

    suspend fun updatePurchaseOrderDelivery(
        orderId: Long,
        newStatus: DeliveryStatus,
        expectedDeliveryDateMillis: Long? = null,
    ): PurchaseOrder? = withContext(Dispatchers.IO) {
        val existing = dao.getPurchaseOrderById(orderId) ?: return@withContext null
        val updated = existing.copy(
            deliveryStatus = newStatus.name,
            expectedDeliveryDateMillis = expectedDeliveryDateMillis ?: existing.expectedDeliveryDateMillis,
            updatedAt = System.currentTimeMillis(),
        )
        dao.updatePurchaseOrder(updated)
        updated.toDomain()
    }

    suspend fun deletePurchaseOrder(orderId: Long) = withContext(Dispatchers.IO) {
        dao.deletePurchaseOrderById(orderId)
    }

    // --- Modules 3, 4: Daily & Monthly Order Schedules ---

    suspend fun saveOrderSchedule(
        id: Long = 0L,
        company: Company,
        title: String,
        scheduleType: OrderScheduleType,
        dayOfMonth: Int,
        nextRunDateMillis: Long,
        expectedLeadDays: Int,
        items: List<PurchaseOrderLineItem>,
        notes: String,
        isActive: Boolean = true,
    ): OrderSchedule = withContext(Dispatchers.IO) {
        val existing = if (id > 0L) dao.getOrderScheduleById(id) else null
        val entity = OrderScheduleEntity(
            id = existing?.id ?: 0L,
            companyId = company.id,
            companyName = company.name,
            title = title.trim().ifEmpty { "${company.name} ${scheduleType.name}" },
            scheduleType = scheduleType.name,
            dayOfMonth = dayOfMonth.coerceIn(1, 31),
            nextRunDateMillis = nextRunDateMillis,
            expectedLeadDays = expectedLeadDays.coerceIn(0, 60),
            itemsJson = orderItemsToJson(items.filter { it.quantity > 0 && it.medicineName.isNotBlank() }),
            notes = notes.trim(),
            isActive = isActive,
            lastGeneratedAt = existing?.lastGeneratedAt,
            createdAt = existing?.createdAt ?: System.currentTimeMillis(),
        )
        val savedId = dao.insertOrderSchedule(entity)
        entity.copy(id = if (entity.id > 0L) entity.id else savedId).toDomain()
    }

    suspend fun toggleOrderScheduleActive(scheduleId: Long, isActive: Boolean) = withContext(Dispatchers.IO) {
        val existing = dao.getOrderScheduleById(scheduleId) ?: return@withContext
        dao.updateOrderSchedule(existing.copy(isActive = isActive))
    }

    suspend fun generateOrderFromSchedule(scheduleId: Long): PurchaseOrder? = withContext(Dispatchers.IO) {
        val entity = dao.getOrderScheduleById(scheduleId) ?: return@withContext null
        val schedule = entity.toDomain()
        val now = System.currentTimeMillis()
        val expectedMillis = now + schedule.expectedLeadDays.toLong() * 86_400_000L
        val company = dao.getCompanyById(schedule.companyId)?.toDomain()
            ?: Company(id = schedule.companyId, name = schedule.companyName)

        val createdOrder = savePurchaseOrder(
            company = company,
            orderDateMillis = now,
            expectedDeliveryDateMillis = expectedMillis,
            scheduleType = schedule.scheduleType,
            deliveryStatus = DeliveryStatus.ORDERED,
            items = schedule.items,
            notes = if (schedule.notes.isNotBlank()) schedule.notes else "Generated from schedule: ${schedule.title}",
        )

        val nextRun = OperationsCalculator.calculateNextScheduleRunMillis(
            scheduleType = schedule.scheduleType,
            fromDateMillis = maxOf(now, schedule.nextRunDateMillis),
            dayOfMonth = schedule.dayOfMonth,
        )
        dao.updateOrderSchedule(
            entity.copy(
                nextRunDateMillis = nextRun,
                lastGeneratedAt = now,
            ),
        )
        createdOrder
    }

    suspend fun deleteOrderSchedule(scheduleId: Long) = withContext(Dispatchers.IO) {
        dao.deleteOrderScheduleById(scheduleId)
    }

    // --- Modules 5, 6: Company Invoices & Payments ---

    suspend fun saveCompanyInvoice(
        id: Long = 0L,
        invoiceNumber: String,
        company: Company,
        purchaseOrderId: Long? = null,
        purchaseOrderNumber: String = "",
        invoiceDateMillis: Long,
        dueDateMillis: Long? = null,
        subtotalCents: Long,
        discountCents: Long = 0L,
        notes: String = "",
    ): CompanyInvoice = withContext(Dispatchers.IO) {
        val sanitizedSubtotal = subtotalCents.coerceAtLeast(0L)
        val sanitizedDiscount = discountCents.coerceIn(0L, sanitizedSubtotal)
        val netTotal = (sanitizedSubtotal - sanitizedDiscount).coerceAtLeast(0L)
        val now = System.currentTimeMillis()
        val cleanInvoiceNo = invoiceNumber.trim().ifEmpty {
            "CI-${SimpleDateFormat("yyMMdd-HHmmss", Locale.US).format(Date(now))}"
        }
        val entity = CompanyInvoiceEntity(
            id = id,
            invoiceNumber = cleanInvoiceNo,
            companyId = company.id,
            companyName = company.name,
            purchaseOrderId = purchaseOrderId,
            purchaseOrderNumber = purchaseOrderNumber.trim(),
            invoiceDateMillis = invoiceDateMillis,
            dueDateMillis = dueDateMillis,
            subtotalCents = sanitizedSubtotal,
            discountCents = sanitizedDiscount,
            netTotalCents = netTotal,
            notes = notes.trim(),
            createdAt = now,
        )
        val savedId = dao.insertCompanyInvoice(entity)
        entity.copy(id = if (id > 0L) id else savedId).toDomain()
    }

    suspend fun deleteCompanyInvoice(invoiceId: Long) = withContext(Dispatchers.IO) {
        dao.deleteCompanyInvoiceById(invoiceId)
    }

    suspend fun recordCompanyPayment(
        company: Company,
        invoice: CompanyInvoice? = null,
        amountCents: Long,
        paymentMethod: CompanyPaymentMethod,
        referenceNumber: String = "",
        paidAtMillis: Long = System.currentTimeMillis(),
        recordInCashbook: Boolean = true,
        notes: String = "",
    ): CompanyPayment = withContext(Dispatchers.IO) {
        val cleanAmount = amountCents.coerceAtLeast(0L)
        val paymentEntity = CompanyPaymentEntity(
            companyId = company.id,
            companyName = company.name,
            invoiceId = invoice?.id,
            invoiceNumber = invoice?.invoiceNumber ?: "",
            amountCents = cleanAmount,
            paymentMethod = paymentMethod.name,
            referenceNumber = referenceNumber.trim(),
            paidAtMillis = paidAtMillis,
            notes = notes.trim(),
        )
        val paymentId = dao.insertCompanyPayment(paymentEntity)

        if (recordInCashbook && cleanAmount > 0L) {
            val label = buildString {
                append(company.name)
                if (invoice != null && invoice.invoiceNumber.isNotBlank()) {
                    append(" • ")
                    append(invoice.invoiceNumber)
                }
            }
            dao.insertCashbookEntry(
                CashbookEntryEntity(
                    entryType = CashbookEntryType.CASH_OUT.name,
                    category = CashbookCategory.COMPANY_PAYMENT.name,
                    amountCents = cleanAmount,
                    paymentMethod = paymentMethod.name,
                    referenceLabel = referenceNumber.trim().ifEmpty { invoice?.invoiceNumber ?: "" },
                    note = notes.trim().ifEmpty { "Paid to $label" },
                    entryTimestampMillis = paidAtMillis,
                    linkedEntityType = "COMPANY_PAYMENT",
                    linkedEntityId = paymentId,
                ),
            )
        }
        paymentEntity.copy(id = paymentId).toDomain()
    }

    suspend fun deleteCompanyPayment(paymentId: Long) = withContext(Dispatchers.IO) {
        dao.deleteCompanyPaymentById(paymentId)
    }

    // --- Module 7: Cashbook ---

    suspend fun addCashbookEntry(
        entryType: CashbookEntryType,
        category: CashbookCategory,
        amountCents: Long,
        paymentMethod: String,
        referenceLabel: String = "",
        note: String = "",
        entryTimestampMillis: Long = System.currentTimeMillis(),
        linkedEntityType: String = "",
        linkedEntityId: Long? = null,
    ): CashbookEntry = withContext(Dispatchers.IO) {
        val cleanRef = referenceLabel.trim().ifEmpty { generateVoucherNumber(entryTimestampMillis) }
        val entity = CashbookEntryEntity(
            entryType = entryType.name,
            category = category.name,
            amountCents = amountCents.coerceAtLeast(0L),
            paymentMethod = paymentMethod.trim().ifEmpty { "CASH" },
            referenceLabel = cleanRef,
            note = note.trim(),
            entryTimestampMillis = entryTimestampMillis,
            linkedEntityType = linkedEntityType,
            linkedEntityId = linkedEntityId,
        )
        val newId = dao.insertCashbookEntry(entity)
        entity.copy(id = newId).toDomain()
    }

    suspend fun recordManualCashSale(
        amountCents: Long,
        paymentMethod: String = "CASH",
        note: String = "",
        referenceLabel: String = "",
        timestampMillis: Long = System.currentTimeMillis(),
    ): CashbookEntry = addCashbookEntry(
        entryType = CashbookEntryType.CASH_IN,
        category = CashbookCategory.MANUAL_CASH_SALE,
        amountCents = amountCents,
        paymentMethod = paymentMethod,
        referenceLabel = referenceLabel.ifBlank { generateVoucherNumber(timestampMillis) },
        note = note.trim().ifEmpty { "Manual Counter Cash Sale" },
        entryTimestampMillis = timestampMillis,
        linkedEntityType = "MANUAL_SALE",
    )

    suspend fun recordCategorizedExpense(
        category: CashbookCategory,
        amountCents: Long,
        paymentMethod: String = "CASH",
        note: String = "",
        referenceLabel: String = "",
        timestampMillis: Long = System.currentTimeMillis(),
    ): CashbookEntry = addCashbookEntry(
        entryType = CashbookEntryType.CASH_OUT,
        category = category,
        amountCents = amountCents,
        paymentMethod = paymentMethod,
        referenceLabel = referenceLabel.ifBlank { generateVoucherNumber(timestampMillis) },
        note = note.trim(),
        entryTimestampMillis = timestampMillis,
        linkedEntityType = "EXPENSE",
    )

    suspend fun deleteCashbookEntry(entryId: Long) = withContext(Dispatchers.IO) {
        dao.deleteCashbookEntryById(entryId)
    }

    // --- Module 7B: Staff Payroll Ledger ---

    suspend fun saveStaffMember(member: StaffMember): StaffMember = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val entity = StaffMemberEntity(
            id = member.id,
            name = member.name.trim(),
            role = member.role.trim().ifEmpty { "Counter Staff" },
            phone = member.phone.trim(),
            monthlySalaryCents = member.monthlySalaryCents.coerceAtLeast(0L),
            isActive = member.isActive,
            createdAt = if (member.id > 0L) member.createdAt else now,
        )
        val savedId = if (entity.id > 0L) {
            dao.updateStaffMember(entity)
            entity.id
        } else {
            dao.insertStaffMember(entity)
        }
        entity.copy(id = savedId).toDomain()
    }

    suspend fun toggleStaffMemberActive(staffId: Long, isActive: Boolean) = withContext(Dispatchers.IO) {
        val existing = dao.getStaffMemberById(staffId) ?: return@withContext
        dao.updateStaffMember(existing.copy(isActive = isActive))
    }

    suspend fun deleteStaffMember(staffId: Long) = withContext(Dispatchers.IO) {
        dao.deleteStaffMemberById(staffId)
    }

    suspend fun recordSalaryPayment(
        staff: StaffMember,
        salaryMonth: String,
        paymentType: SalaryPaymentType,
        amountCents: Long,
        paymentMethod: String = "CASH",
        note: String = "",
        paidAtMillis: Long = System.currentTimeMillis(),
    ): SalaryPayment = withContext(Dispatchers.IO) {
        val cleanAmount = amountCents.coerceAtLeast(0L)
        val cleanMonth = salaryMonth.trim().ifEmpty { OperationsCalculator.currentYearMonth(paidAtMillis) }
        val cleanMethod = paymentMethod.trim().ifEmpty { "CASH" }
        val cleanNote = note.trim()
        val entity = SalaryPaymentEntity(
            staffId = staff.id,
            staffName = staff.name,
            salaryMonth = cleanMonth,
            paymentType = paymentType.name,
            amountCents = cleanAmount,
            paymentMethod = cleanMethod,
            paidAtMillis = paidAtMillis,
            note = cleanNote,
            createdAt = paidAtMillis,
        )
        val cashNote = buildString {
            append("${staff.name} (${paymentType.name.replace('_', ' ')}) • $cleanMonth")
            if (cleanNote.isNotEmpty()) {
                append(" • $cleanNote")
            }
        }
        val voucherPrefix = "SAL-${SimpleDateFormat("yyMMdd", Locale.US).format(Date(paidAtMillis))}"
        val savedId = dao.insertSalaryPaymentWithCashbook(
            payment = entity,
            voucherPrefix = voucherPrefix,
            cashNote = cashNote,
        )
        entity.copy(id = savedId).toDomain()
    }

    suspend fun deleteSalaryPayment(paymentId: Long) = withContext(Dispatchers.IO) {
        dao.deleteSalaryPaymentWithCashbook(paymentId)
    }

    // --- Modules 8, 9, 10: Sales Reps, Visit Schedule & Communication History ---

    suspend fun saveSalesRep(rep: SalesRep): SalesRep = withContext(Dispatchers.IO) {
        val entity = SalesRepEntity(
            id = rep.id,
            companyId = rep.companyId,
            companyName = rep.companyName.trim(),
            name = rep.name.trim(),
            phone = rep.phone.trim(),
            whatsappPhone = rep.whatsappPhone.trim(),
            territory = rep.territory.trim(),
            designation = rep.designation.trim().ifEmpty { "Medical Representative" },
            notes = rep.notes.trim(),
            isActive = rep.isActive,
            createdAt = rep.createdAt,
        )
        val savedId = if (entity.id > 0L) {
            dao.updateSalesRep(entity)
            entity.id
        } else {
            dao.insertSalesRep(entity)
        }
        entity.copy(id = savedId).toDomain()
    }

    suspend fun deleteSalesRep(repId: Long) = withContext(Dispatchers.IO) {
        dao.deleteSalesRepById(repId)
    }

    suspend fun saveRepVisit(
        id: Long = 0L,
        rep: SalesRep,
        visitTimestampMillis: Long,
        discussionSummary: String,
        followUpDateMillis: Long?,
        visitStatus: VisitStatus,
    ): RepVisit = withContext(Dispatchers.IO) {
        val existing = if (id > 0L) dao.getRepVisitById(id) else null
        val entity = RepVisitEntity(
            id = existing?.id ?: 0L,
            repId = rep.id,
            repName = rep.name,
            companyId = rep.companyId,
            companyName = rep.companyName,
            visitTimestampMillis = visitTimestampMillis,
            discussionSummary = discussionSummary.trim(),
            followUpDateMillis = followUpDateMillis,
            visitStatus = visitStatus.name,
            createdAt = existing?.createdAt ?: System.currentTimeMillis(),
        )
        val savedId = dao.insertRepVisit(entity)
        if (existing == null && discussionSummary.isNotBlank()) {
            dao.insertCommunicationLog(
                CommunicationLogEntity(
                    companyId = rep.companyId,
                    companyName = rep.companyName,
                    repId = rep.id,
                    repName = rep.name,
                    channel = CommunicationChannel.IN_PERSON.name,
                    direction = CommunicationDirection.INBOUND.name,
                    summary = discussionSummary.trim(),
                    timestampMillis = visitTimestampMillis,
                ),
            )
        }
        entity.copy(id = if (entity.id > 0L) entity.id else savedId).toDomain()
    }

    suspend fun updateRepVisitStatus(visitId: Long, status: VisitStatus) = withContext(Dispatchers.IO) {
        val existing = dao.getRepVisitById(visitId) ?: return@withContext
        dao.updateRepVisit(existing.copy(visitStatus = status.name))
    }

    suspend fun deleteRepVisit(visitId: Long) = withContext(Dispatchers.IO) {
        dao.deleteRepVisitById(visitId)
    }

    suspend fun addCommunicationLog(
        companyId: Long,
        companyName: String,
        repId: Long? = null,
        repName: String = "",
        channel: CommunicationChannel,
        direction: CommunicationDirection = CommunicationDirection.OUTBOUND,
        summary: String,
        timestampMillis: Long = System.currentTimeMillis(),
    ): CommunicationLog = withContext(Dispatchers.IO) {
        val entity = CommunicationLogEntity(
            companyId = companyId,
            companyName = companyName.trim(),
            repId = repId,
            repName = repName.trim(),
            channel = channel.name,
            direction = direction.name,
            summary = summary.trim(),
            timestampMillis = timestampMillis,
        )
        val savedId = dao.insertCommunicationLog(entity)
        entity.copy(id = savedId).toDomain()
    }

    suspend fun deleteCommunicationLog(logId: Long) = withContext(Dispatchers.IO) {
        dao.deleteCommunicationLogById(logId)
    }

    // --- Smart Job Management (Staff Jobs) ---

    suspend fun saveStaffJob(job: StaffJob): StaffJob = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        val entity = StaffJobEntity(
            id = job.id,
            title = job.title.trim(),
            notes = job.notes.trim(),
            category = job.category.name,
            assigneeName = job.assigneeName.trim(),
            dueDateMillis = job.dueDateMillis,
            priority = job.priority.name,
            status = job.status.name,
            reminderEnabled = job.reminderEnabled,
            createdAt = if (job.id > 0L) job.createdAt else now,
            updatedAt = now,
        )
        val savedId = if (entity.id > 0L) {
            dao.updateStaffJob(entity)
            entity.id
        } else {
            dao.insertStaffJob(entity)
        }
        entity.copy(id = savedId).toDomain()
    }

    suspend fun updateStaffJobStatus(jobId: Long, status: JobStatus) = withContext(Dispatchers.IO) {
        val existing = dao.getStaffJobById(jobId) ?: return@withContext
        dao.updateStaffJob(
            existing.copy(
                status = status.name,
                updatedAt = System.currentTimeMillis(),
            ),
        )
    }

    suspend fun deleteStaffJob(jobId: Long) = withContext(Dispatchers.IO) {
        dao.deleteStaffJobById(jobId)
    }

    // --- Serialization & Mapping Helpers ---

    private fun orderItemsToJson(items: List<PurchaseOrderLineItem>): String {
        val arr = JSONArray()
        items.forEach { item ->
            arr.put(
                JSONObject().apply {
                    put("medicineId", item.medicineId)
                    put("medicineName", item.medicineName)
                    put("powerText", item.powerText)
                    put("unitLabel", item.unitLabel)
                    put("unitPurchasePriceCents", item.unitPurchasePriceCents)
                    put("quantity", item.quantity)
                },
            )
        }
        return arr.toString()
    }

    private fun parseOrderItemsJson(json: String): List<PurchaseOrderLineItem> {
        if (json.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(json)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.getJSONObject(i)
                    add(
                        PurchaseOrderLineItem(
                            medicineId = obj.optLong("medicineId", 0L),
                            medicineName = obj.optString("medicineName", ""),
                            powerText = obj.optString("powerText", ""),
                            unitLabel = obj.optString("unitLabel", "Piece"),
                            unitPurchasePriceCents = obj.optLong("unitPurchasePriceCents", 0L),
                            quantity = obj.optInt("quantity", 0),
                        ),
                    )
                }
            }
        } catch (_: Throwable) {
            emptyList()
        }
    }

    private fun generateOrderNumber(timestamp: Long): String {
        val fmt = SimpleDateFormat("yyMMdd-HHmmss", Locale.US)
        return "PO-${fmt.format(Date(timestamp))}"
    }

    private fun generateVoucherNumber(timestamp: Long): String {
        val fmt = SimpleDateFormat("yyMMdd-HHmmss", Locale.US)
        return "DB-${fmt.format(Date(timestamp))}"
    }

    private fun CompanyEntity.toDomain() = Company(
        id = id,
        name = name,
        shortCode = shortCode,
        phone = phone,
        email = email,
        address = address,
        paymentTerms = paymentTerms,
        notes = notes,
        isActive = isActive,
        createdAt = createdAt,
    )

    private fun PurchaseOrderEntity.toDomain() = PurchaseOrder(
        id = id,
        orderNumber = orderNumber,
        companyId = companyId,
        companyName = companyName,
        orderDateMillis = orderDateMillis,
        expectedDeliveryDateMillis = expectedDeliveryDateMillis,
        scheduleType = runCatching { OrderScheduleType.valueOf(scheduleType) }.getOrDefault(OrderScheduleType.ONE_TIME),
        deliveryStatus = runCatching { DeliveryStatus.valueOf(deliveryStatus) }.getOrDefault(DeliveryStatus.ORDERED),
        items = parseOrderItemsJson(itemsJson),
        totalAmountCents = totalAmountCents,
        notes = notes,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

    private fun OrderScheduleEntity.toDomain() = OrderSchedule(
        id = id,
        companyId = companyId,
        companyName = companyName,
        title = title,
        scheduleType = runCatching { OrderScheduleType.valueOf(scheduleType) }.getOrDefault(OrderScheduleType.MONTHLY),
        dayOfMonth = dayOfMonth,
        nextRunDateMillis = nextRunDateMillis,
        expectedLeadDays = expectedLeadDays,
        items = parseOrderItemsJson(itemsJson),
        notes = notes,
        isActive = isActive,
        lastGeneratedAt = lastGeneratedAt,
        createdAt = createdAt,
    )

    private fun CompanyInvoiceEntity.toDomain() = CompanyInvoice(
        id = id,
        invoiceNumber = invoiceNumber,
        companyId = companyId,
        companyName = companyName,
        purchaseOrderId = purchaseOrderId,
        purchaseOrderNumber = purchaseOrderNumber,
        invoiceDateMillis = invoiceDateMillis,
        dueDateMillis = dueDateMillis,
        subtotalCents = subtotalCents,
        discountCents = discountCents,
        netTotalCents = netTotalCents,
        notes = notes,
        createdAt = createdAt,
    )

    private fun CompanyPaymentEntity.toDomain() = CompanyPayment(
        id = id,
        companyId = companyId,
        companyName = companyName,
        invoiceId = invoiceId,
        invoiceNumber = invoiceNumber,
        amountCents = amountCents,
        paymentMethod = runCatching { CompanyPaymentMethod.valueOf(paymentMethod) }.getOrDefault(CompanyPaymentMethod.CASH),
        referenceNumber = referenceNumber,
        paidAtMillis = paidAtMillis,
        notes = notes,
        createdAt = createdAt,
    )

    private fun CashbookEntryEntity.toDomain() = CashbookEntry(
        id = id,
        entryType = runCatching { CashbookEntryType.valueOf(entryType) }.getOrDefault(CashbookEntryType.CASH_IN),
        category = runCatching { CashbookCategory.valueOf(category) }.getOrDefault(CashbookCategory.OTHER),
        amountCents = amountCents,
        paymentMethod = paymentMethod,
        referenceLabel = referenceLabel,
        note = note,
        entryTimestampMillis = entryTimestampMillis,
        linkedEntityType = linkedEntityType,
        linkedEntityId = linkedEntityId,
        createdAt = createdAt,
    )

    private fun SalesRepEntity.toDomain() = SalesRep(
        id = id,
        companyId = companyId,
        companyName = companyName,
        name = name,
        phone = phone,
        whatsappPhone = whatsappPhone,
        territory = territory,
        designation = designation,
        notes = notes,
        isActive = isActive,
        createdAt = createdAt,
    )

    private fun RepVisitEntity.toDomain() = RepVisit(
        id = id,
        repId = repId,
        repName = repName,
        companyId = companyId,
        companyName = companyName,
        visitTimestampMillis = visitTimestampMillis,
        discussionSummary = discussionSummary,
        followUpDateMillis = followUpDateMillis,
        visitStatus = runCatching { VisitStatus.valueOf(visitStatus) }.getOrDefault(VisitStatus.COMPLETED),
        createdAt = createdAt,
    )

    private fun CommunicationLogEntity.toDomain() = CommunicationLog(
        id = id,
        companyId = companyId,
        companyName = companyName,
        repId = repId,
        repName = repName,
        channel = runCatching { CommunicationChannel.valueOf(channel) }.getOrDefault(CommunicationChannel.NOTE),
        direction = runCatching { CommunicationDirection.valueOf(direction) }.getOrDefault(CommunicationDirection.OUTBOUND),
        summary = summary,
        timestampMillis = timestampMillis,
        createdAt = createdAt,
    )

    private fun StaffJobEntity.toDomain() = StaffJob(
        id = id,
        title = title,
        notes = notes,
        category = runCatching { JobCategory.valueOf(category) }.getOrDefault(JobCategory.STAFF_TASKS),
        assigneeName = assigneeName,
        dueDateMillis = dueDateMillis,
        priority = runCatching { JobPriority.valueOf(priority) }.getOrDefault(JobPriority.NORMAL),
        status = runCatching { JobStatus.valueOf(status) }.getOrDefault(JobStatus.PENDING),
        reminderEnabled = reminderEnabled,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

    private fun StaffMemberEntity.toDomain() = StaffMember(
        id = id,
        name = name,
        role = role,
        phone = phone,
        monthlySalaryCents = monthlySalaryCents,
        isActive = isActive,
        createdAt = createdAt,
    )

    private fun SalaryPaymentEntity.toDomain() = SalaryPayment(
        id = id,
        staffId = staffId,
        staffName = staffName,
        salaryMonth = salaryMonth,
        paymentType = runCatching { SalaryPaymentType.valueOf(paymentType) }.getOrDefault(SalaryPaymentType.MONTHLY_SALARY),
        amountCents = amountCents,
        paymentMethod = paymentMethod,
        paidAtMillis = paidAtMillis,
        note = note,
        createdAt = createdAt,
    )

    private fun defaultSeedCompanies(): List<CompanyEntity> = listOf(
        CompanyEntity(
            name = "Beximco Pharmaceuticals",
            shortCode = "BEX",
            phone = "01700001001",
            address = "Tongi, Gazipur / Barishal Depot",
            paymentTerms = "15 Days Credit",
            notes = "Napa, Napa Extra, Azithrocin supplier",
        ),
        CompanyEntity(
            name = "Square Pharmaceuticals",
            shortCode = "SQR",
            phone = "01700001002",
            address = "Kaliakoir / Barishal Depot",
            paymentTerms = "Cash / 7 Days",
            notes = "Seclo, Ace Plus, Tuska supplier",
        ),
        CompanyEntity(
            name = "Incepta Pharmaceuticals",
            shortCode = "INC",
            phone = "01700001003",
            address = "Savar, Dhaka / Barishal Depot",
            paymentTerms = "15 Days Credit",
            notes = "Monas, Panto, Omeprazole supplier",
        ),
        CompanyEntity(
            name = "Renata PLC",
            shortCode = "REN",
            phone = "01700001004",
            address = "Mirpur, Dhaka / Barishal Depot",
            paymentTerms = "Cash / Bank",
            notes = "Maxpro, Sergel supplier",
        ),
    )
}
