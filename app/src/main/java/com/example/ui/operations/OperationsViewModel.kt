package com.example.ui.operations

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.OperationsRepository
import com.example.data.PharmacyRepository
import com.example.data.preferences.AppPreferencesRepository
import com.example.domain.AppLanguage
import com.example.domain.BillingCalculator
import com.example.domain.CashbookCategory
import com.example.domain.CashbookEntry
import com.example.domain.CashbookEntryType
import com.example.domain.CashbookSummary
import com.example.domain.CommunicationChannel
import com.example.domain.CommunicationDirection
import com.example.domain.CommunicationLog
import com.example.domain.Company
import com.example.domain.CompanyInvoice
import com.example.domain.CompanyInvoiceWithDue
import com.example.domain.CompanyLedgerSummary
import com.example.domain.CompanyPayment
import com.example.domain.CompanyPaymentMethod
import com.example.domain.DayBookSummary
import com.example.domain.DeliveryStatus
import com.example.domain.FinancialReportSummary
import com.example.domain.JobCategory
import com.example.domain.JobPriority
import com.example.domain.JobStatus
import com.example.domain.OperationsAlertsSummary
import com.example.domain.OperationsCalculator
import com.example.domain.OperationsSection
import com.example.domain.OrderSchedule
import com.example.domain.OrderScheduleType
import com.example.domain.PurchaseOrder
import com.example.domain.PurchaseOrderLineItem
import com.example.domain.RepVisit
import com.example.domain.ReportPeriod
import com.example.domain.SalaryPayment
import com.example.domain.SalaryPaymentType
import com.example.domain.SalesRep
import com.example.domain.StaffJob
import com.example.domain.StaffMember
import com.example.domain.StaffPayrollSummary
import com.example.domain.VisitStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Immutable
data class OperationsUiState(
    val selectedSection: OperationsSection = OperationsSection.COMPANIES,
    val reportPeriod: ReportPeriod = ReportPeriod.THIS_MONTH,
    val language: AppLanguage = AppLanguage.EN,
    val remindersEnabled: Boolean = true,
    val companies: List<Company> = emptyList(),
    val companyLedgers: List<CompanyLedgerSummary> = emptyList(),
    val purchaseOrders: List<PurchaseOrder> = emptyList(),
    val orderSchedules: List<OrderSchedule> = emptyList(),
    val companyInvoices: List<CompanyInvoice> = emptyList(),
    val companyInvoicesWithDue: List<CompanyInvoiceWithDue> = emptyList(),
    val companyPayments: List<CompanyPayment> = emptyList(),
    val cashbookEntries: List<CashbookEntry> = emptyList(),
    val cashbookSummary: CashbookSummary = CashbookSummary(),
    val salesReps: List<SalesRep> = emptyList(),
    val repVisits: List<RepVisit> = emptyList(),
    val communicationLogs: List<CommunicationLog> = emptyList(),
    val staffJobs: List<StaffJob> = emptyList(),
    val financialReport: FinancialReportSummary = FinancialReportSummary(),
    val alertsSummary: OperationsAlertsSummary = OperationsAlertsSummary(),
    val pendingJobsCount: Int = 0,
    val selectedSalaryMonth: String = OperationsCalculator.currentYearMonth(),
    val staffMembers: List<StaffMember> = emptyList(),
    val salaryPayments: List<SalaryPayment> = emptyList(),
    val staffPayrolls: List<StaffPayrollSummary> = emptyList(),
    val dayBookSummary: DayBookSummary = DayBookSummary(),
    val statusMessage: String? = null,
)

private data class SupplyChainSnapshot(
    val companies: List<Company>,
    val orders: List<PurchaseOrder>,
    val schedules: List<OrderSchedule>,
    val invoices: List<CompanyInvoice>,
    val payments: List<CompanyPayment>,
)

private data class FieldAndCashSnapshot(
    val cashbookEntries: List<CashbookEntry>,
    val salesReps: List<SalesRep>,
    val repVisits: List<RepVisit>,
    val commLogs: List<CommunicationLog>,
    val staffJobs: List<StaffJob>,
    val staffMembers: List<StaffMember>,
    val salaryPayments: List<SalaryPayment>,
)

private data class InternalOperationsState(
    val selectedSection: OperationsSection = OperationsSection.COMPANIES,
    val reportPeriod: ReportPeriod = ReportPeriod.TODAY,
    val selectedSalaryMonth: String = OperationsCalculator.currentYearMonth(),
    val statusMessage: String? = null,
)

class OperationsViewModel(
    private val operationsRepository: OperationsRepository,
    private val pharmacyRepository: PharmacyRepository,
    private val preferencesRepository: AppPreferencesRepository,
) : ViewModel() {

    private val internalState = MutableStateFlow(InternalOperationsState())

    private val supplyChainFlow = combine(
        operationsRepository.companies,
        operationsRepository.purchaseOrders,
        operationsRepository.orderSchedules,
        operationsRepository.companyInvoices,
        operationsRepository.companyPayments,
    ) { companies, orders, schedules, invoices, payments ->
        SupplyChainSnapshot(
            companies = companies,
            orders = orders,
            schedules = schedules,
            invoices = invoices,
            payments = payments,
        )
    }

    private val payrollFlow = combine(
        operationsRepository.staffMembers,
        operationsRepository.salaryPayments,
    ) { members, payments ->
        members to payments
    }

    private val fieldAndCashFlow = combine(
        combine(
            operationsRepository.cashbookEntries,
            operationsRepository.salesReps,
            operationsRepository.repVisits,
            operationsRepository.communicationLogs,
            operationsRepository.staffJobs,
        ) { cashbookEntries, reps, visits, commLogs, jobs ->
            Triple(cashbookEntries, reps to visits, commLogs to jobs)
        },
        payrollFlow,
    ) { core, payroll ->
        FieldAndCashSnapshot(
            cashbookEntries = core.first,
            salesReps = core.second.first,
            repVisits = core.second.second,
            commLogs = core.third.first,
            staffJobs = core.third.second,
            staffMembers = payroll.first,
            salaryPayments = payroll.second,
        )
    }

    val uiState: StateFlow<OperationsUiState> = combine(
        internalState,
        supplyChainFlow,
        fieldAndCashFlow,
        pharmacyRepository.recentInvoices,
        preferencesRepository.preferencesFlow,
    ) { ui, supply, field, customerInvoices, prefs ->
        val ledgers = OperationsCalculator.computeCompanyLedgers(
            companies = supply.companies,
            orders = supply.orders,
            invoices = supply.invoices,
            payments = supply.payments,
            reps = field.salesReps,
        )
        val invoicesWithDue = OperationsCalculator.computeInvoicesWithDue(
            invoices = supply.invoices,
            payments = supply.payments,
        )
        val (periodStart, periodEnd) = OperationsCalculator.periodRangeMillis(ui.reportPeriod)
        val cashSummary = OperationsCalculator.calculateCashbookSummary(
            allEntries = field.cashbookEntries,
            periodStartMillis = periodStart,
            periodEndMillis = periodEnd,
        )
        val report = OperationsCalculator.buildFinancialReport(
            period = ui.reportPeriod,
            customerInvoices = customerInvoices,
            purchaseOrders = supply.orders,
            companyLedgers = ledgers,
            companyInvoices = supply.invoices,
            companyPayments = supply.payments,
            cashbookEntries = field.cashbookEntries,
        )
        val alerts = OperationsCalculator.buildAlertsSummary(
            orders = supply.orders,
            schedules = supply.schedules,
            invoicesWithDue = invoicesWithDue,
            visits = field.repVisits,
            staffJobs = field.staffJobs,
        )
        val staffPayrolls = OperationsCalculator.computeStaffPayrollSummaries(
            staffMembers = field.staffMembers,
            salaryPayments = field.salaryPayments,
            salaryMonth = ui.selectedSalaryMonth,
        )
        val dayBookSummary = OperationsCalculator.calculateDayBookSummary(
            cashbookEntries = field.cashbookEntries,
            staffMembers = field.staffMembers,
            salaryPayments = field.salaryPayments,
            purchaseOrders = supply.orders,
            orderSchedules = supply.schedules,
            period = ui.reportPeriod,
            salaryMonth = ui.selectedSalaryMonth,
        )
        val activeJobs = field.staffJobs.count { it.status != JobStatus.DONE }

        OperationsUiState(
            selectedSection = ui.selectedSection,
            reportPeriod = ui.reportPeriod,
            language = prefs.language,
            remindersEnabled = prefs.remindersEnabled,
            companies = supply.companies,
            companyLedgers = ledgers,
            purchaseOrders = supply.orders,
            orderSchedules = supply.schedules,
            companyInvoices = supply.invoices,
            companyInvoicesWithDue = invoicesWithDue,
            companyPayments = supply.payments,
            cashbookEntries = field.cashbookEntries,
            cashbookSummary = cashSummary,
            salesReps = field.salesReps,
            repVisits = field.repVisits,
            communicationLogs = field.commLogs,
            staffJobs = field.staffJobs,
            financialReport = report,
            alertsSummary = alerts,
            pendingJobsCount = activeJobs + alerts.overdueDeliveries.size + alerts.dueOrderSchedules.size,
            selectedSalaryMonth = ui.selectedSalaryMonth,
            staffMembers = field.staffMembers,
            salaryPayments = field.salaryPayments,
            staffPayrolls = staffPayrolls,
            dayBookSummary = dayBookSummary,
            statusMessage = ui.statusMessage,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = OperationsUiState(),
    )

    init {
        viewModelScope.launch {
            operationsRepository.ensureSeeded()
        }
    }

    fun selectSection(section: OperationsSection) {
        internalState.update { it.copy(selectedSection = section) }
    }

    fun selectSectionByKey(key: String) {
        val parsed = runCatching { OperationsSection.valueOf(key) }
            .getOrDefault(OperationsSection.COMPANIES)
        selectSection(parsed)
    }

    fun selectReportPeriod(period: ReportPeriod) {
        internalState.update { it.copy(reportPeriod = period) }
    }

    fun setSelectedSalaryMonth(yearMonth: String) {
        val clean = yearMonth.trim()
        if (clean.matches(Regex("^\\d{4}-\\d{2}$"))) {
            internalState.update { it.copy(selectedSalaryMonth = clean) }
        }
    }

    fun setRemindersEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.setRemindersEnabled(enabled)
        }
    }

    fun clearStatusMessage() {
        internalState.update { it.copy(statusMessage = null) }
    }

    fun showStatusMessage(message: String) {
        internalState.update { it.copy(statusMessage = message) }
    }

    // --- Companies & Invoices ---

    fun saveCompany(
        name: String,
        shortCode: String,
        phone: String,
        address: String,
        paymentTerms: String,
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            operationsRepository.saveCompany(
                Company(
                    name = cleanName,
                    shortCode = shortCode.trim().uppercase(),
                    phone = phone.trim(),
                    address = address.trim(),
                    paymentTerms = paymentTerms.trim(),
                ),
            )
        }
    }

    fun recordCompanyInvoice(
        company: Company,
        invoiceNumber: String,
        subtotalText: String,
        discountText: String,
        dueInDaysText: String,
    ) {
        val subtotalCents = BillingCalculator.parseTakaToCents(subtotalText)
        if (subtotalCents <= 0L) return
        val discountCents = BillingCalculator.parseTakaToCents(discountText).coerceIn(0L, subtotalCents)
        val now = System.currentTimeMillis()
        val dueDays = dueInDaysText.trim().toIntOrNull()
        val dueDateMillis = dueDays?.takeIf { it >= 0 }?.let { now + it.toLong() * 86_400_000L }
        viewModelScope.launch {
            operationsRepository.saveCompanyInvoice(
                invoiceNumber = invoiceNumber,
                company = company,
                invoiceDateMillis = now,
                dueDateMillis = dueDateMillis,
                subtotalCents = subtotalCents,
                discountCents = discountCents,
            )
        }
    }

    fun recordCompanyPayment(
        company: Company,
        invoice: CompanyInvoice?,
        amountText: String,
        method: CompanyPaymentMethod,
        reference: String,
        recordInCashbook: Boolean,
    ) {
        val amountCents = BillingCalculator.parseTakaToCents(amountText)
        if (amountCents <= 0L) return
        viewModelScope.launch {
            operationsRepository.recordCompanyPayment(
                company = company,
                invoice = invoice,
                amountCents = amountCents,
                paymentMethod = method,
                referenceNumber = reference,
                recordInCashbook = recordInCashbook,
            )
        }
    }

    // --- PO Workflow, Daily/Monthly Schedules & Delivery Calendar ---

    fun createPurchaseOrder(
        company: Company,
        medicineName: String,
        quantityText: String,
        unitRateText: String,
        leadDaysText: String,
        scheduleType: OrderScheduleType,
        notes: String,
    ) {
        val cleanItem = medicineName.trim()
        val qty = quantityText.trim().toIntOrNull() ?: 0
        val rateCents = BillingCalculator.parseTakaToCents(unitRateText)
        if (cleanItem.isEmpty() || qty <= 0 || rateCents <= 0L) return
        val now = System.currentTimeMillis()
        val leadDays = (leadDaysText.trim().toIntOrNull() ?: 2).coerceIn(0, 90)
        val expectedMillis = now + leadDays.toLong() * 86_400_000L

        viewModelScope.launch {
            operationsRepository.savePurchaseOrder(
                company = company,
                orderDateMillis = now,
                expectedDeliveryDateMillis = expectedMillis,
                scheduleType = scheduleType,
                deliveryStatus = DeliveryStatus.ORDERED,
                items = listOf(
                    PurchaseOrderLineItem(
                        medicineName = cleanItem,
                        unitPurchasePriceCents = rateCents,
                        quantity = qty,
                    ),
                ),
                notes = notes,
            )
        }
    }

    fun advanceOrderStatus(order: PurchaseOrder) {
        val next = order.deliveryStatus.nextRecommended()
        if (next == order.deliveryStatus) return
        viewModelScope.launch {
            operationsRepository.updatePurchaseOrderDelivery(
                orderId = order.id,
                newStatus = next,
            )
        }
    }

    fun saveOrderSchedule(
        company: Company,
        title: String,
        scheduleType: OrderScheduleType,
        dayOfMonthText: String,
        leadDaysText: String,
        medicineName: String,
        quantityText: String,
        unitRateText: String,
    ) {
        val cleanItem = medicineName.trim()
        val qty = quantityText.trim().toIntOrNull() ?: 0
        val rateCents = BillingCalculator.parseTakaToCents(unitRateText)
        if (cleanItem.isEmpty() || qty <= 0 || rateCents <= 0L) return
        val dayOfMonth = (dayOfMonthText.trim().toIntOrNull() ?: 1).coerceIn(1, 31)
        val leadDays = (leadDaysText.trim().toIntOrNull() ?: 2).coerceIn(0, 60)

        viewModelScope.launch {
            operationsRepository.saveOrderSchedule(
                company = company,
                title = title,
                scheduleType = scheduleType,
                dayOfMonth = dayOfMonth,
                nextRunDateMillis = System.currentTimeMillis(),
                expectedLeadDays = leadDays,
                items = listOf(
                    PurchaseOrderLineItem(
                        medicineName = cleanItem,
                        unitPurchasePriceCents = rateCents,
                        quantity = qty,
                    ),
                ),
                notes = "",
            )
        }
    }

    fun generateOrderFromSchedule(scheduleId: Long) {
        viewModelScope.launch {
            operationsRepository.generateOrderFromSchedule(scheduleId)
        }
    }

    fun toggleOrderScheduleActive(schedule: OrderSchedule) {
        viewModelScope.launch {
            operationsRepository.toggleOrderScheduleActive(schedule.id, !schedule.isActive)
        }
    }

    // --- Sales Reps, Visit Schedule & Communication History ---

    fun saveSalesRep(
        company: Company,
        name: String,
        phone: String,
        territory: String,
    ) {
        val cleanName = name.trim()
        if (cleanName.isEmpty()) return
        viewModelScope.launch {
            operationsRepository.saveSalesRep(
                SalesRep(
                    companyId = company.id,
                    companyName = company.name,
                    name = cleanName,
                    phone = phone.trim(),
                    whatsappPhone = phone.trim(),
                    territory = territory.trim(),
                ),
            )
        }
    }

    fun logRepVisit(
        rep: SalesRep,
        discussionSummary: String,
        followUpDaysText: String,
        status: VisitStatus,
    ) {
        val cleanSummary = discussionSummary.trim()
        if (cleanSummary.isEmpty()) return
        val now = System.currentTimeMillis()
        val followDays = followUpDaysText.trim().toIntOrNull()
        val followUpMillis = followDays?.takeIf { it >= 0 }?.let { now + it.toLong() * 86_400_000L }
        viewModelScope.launch {
            operationsRepository.saveRepVisit(
                rep = rep,
                visitTimestampMillis = now,
                discussionSummary = cleanSummary,
                followUpDateMillis = followUpMillis,
                visitStatus = status,
            )
        }
    }

    fun addCommunicationLog(
        company: Company,
        rep: SalesRep?,
        channel: CommunicationChannel,
        summary: String,
    ) {
        val cleanSummary = summary.trim()
        if (cleanSummary.isEmpty()) return
        viewModelScope.launch {
            operationsRepository.addCommunicationLog(
                companyId = company.id,
                companyName = company.name,
                repId = rep?.id,
                repName = rep?.name.orEmpty(),
                channel = channel,
                direction = CommunicationDirection.OUTBOUND,
                summary = cleanSummary,
            )
        }
    }

    // --- Day-Book, Staff Payroll & Financial Reports ---

    fun addCashbookEntry(
        entryType: CashbookEntryType,
        category: CashbookCategory,
        amountText: String,
        note: String,
        paymentMethod: String = "CASH",
        referenceLabel: String = "",
    ) {
        val amountCents = BillingCalculator.parseTakaToCents(amountText)
        val cleanNote = note.trim()
        if (amountCents <= 0L || cleanNote.isEmpty()) return
        viewModelScope.launch {
            operationsRepository.addCashbookEntry(
                entryType = entryType,
                category = category,
                amountCents = amountCents,
                paymentMethod = paymentMethod,
                referenceLabel = referenceLabel,
                note = cleanNote,
            )
        }
    }

    fun recordManualCashSale(
        amountText: String,
        paymentMethod: String = "CASH",
        note: String = "",
        referenceLabel: String = "",
    ) {
        val amountCents = BillingCalculator.parseTakaToCents(amountText)
        if (amountCents <= 0L) return
        viewModelScope.launch {
            operationsRepository.recordManualCashSale(
                amountCents = amountCents,
                paymentMethod = paymentMethod,
                note = note,
                referenceLabel = referenceLabel,
            )
        }
    }

    fun recordCategorizedExpense(
        category: CashbookCategory,
        amountText: String,
        paymentMethod: String = "CASH",
        note: String,
        referenceLabel: String = "",
    ) {
        val amountCents = BillingCalculator.parseTakaToCents(amountText)
        val cleanNote = note.trim()
        if (amountCents <= 0L || cleanNote.isEmpty()) return
        viewModelScope.launch {
            operationsRepository.recordCategorizedExpense(
                category = category,
                amountCents = amountCents,
                paymentMethod = paymentMethod,
                note = cleanNote,
                referenceLabel = referenceLabel,
            )
        }
    }

    fun deleteCashbookEntry(entryId: Long) {
        viewModelScope.launch {
            operationsRepository.deleteCashbookEntry(entryId)
        }
    }

    fun saveStaffMember(
        name: String,
        role: String,
        phone: String,
        monthlySalaryText: String,
    ) {
        val cleanName = name.trim()
        val salaryCents = BillingCalculator.parseTakaToCents(monthlySalaryText)
        if (cleanName.isEmpty() || salaryCents < 0L) return
        viewModelScope.launch {
            operationsRepository.saveStaffMember(
                StaffMember(
                    name = cleanName,
                    role = role.trim().ifEmpty { "Counter Staff" },
                    phone = phone.trim(),
                    monthlySalaryCents = salaryCents,
                    isActive = true,
                ),
            )
        }
    }

    fun toggleStaffMemberActive(staff: StaffMember) {
        viewModelScope.launch {
            operationsRepository.toggleStaffMemberActive(staff.id, !staff.isActive)
        }
    }

    fun recordSalaryPayment(
        staff: StaffMember,
        paymentType: SalaryPaymentType,
        amountText: String,
        paymentMethod: String = "CASH",
        note: String = "",
        salaryMonth: String = internalState.value.selectedSalaryMonth,
    ) {
        val amountCents = BillingCalculator.parseTakaToCents(amountText)
        if (amountCents <= 0L) return
        viewModelScope.launch {
            operationsRepository.recordSalaryPayment(
                staff = staff,
                salaryMonth = salaryMonth,
                paymentType = paymentType,
                amountCents = amountCents,
                paymentMethod = paymentMethod,
                note = note,
            )
        }
    }

    fun deleteSalaryPayment(paymentId: Long) {
        viewModelScope.launch {
            operationsRepository.deleteSalaryPayment(paymentId)
        }
    }

    fun buildShareableReportText(): String {
        val current = uiState.value
        val d = current.dayBookSummary
        val r = current.financialReport
        return buildString {
            appendLine("SONALI MEDICAL HALL - Day-Book Closing Report (${d.period.name})")
            appendLine("--------------------------------------------------")
            appendLine("Opening Cash: ৳${BillingCalculator.formatAmountPlain(d.openingBalanceCents)}")
            appendLine("Manual Cash Sales (POS excluded): +৳${BillingCalculator.formatAmountPlain(d.manualCashSalesCents)}")
            appendLine("Other Cash In: +৳${BillingCalculator.formatAmountPlain(d.otherCashInCents)}")
            appendLine("Staff Salaries Paid: -৳${BillingCalculator.formatAmountPlain(d.staffSalaryPaidCents)}")
            appendLine("Shop Expenses: -৳${BillingCalculator.formatAmountPlain(d.shopExpensesCents)}")
            appendLine("Company Payments: -৳${BillingCalculator.formatAmountPlain(d.companyPaymentsOutCents)}")
            appendLine("Closing Cash-in-Hand: ৳${BillingCalculator.formatAmountPlain(d.closingBalanceCents)}")
            appendLine("--------------------------------------------------")
            appendLine("Deliveries Due Today: ${d.todayDeliveriesCount} | Overdue: ${d.overdueDeliveriesCount}")
            appendLine("Monthly Payroll (${current.selectedSalaryMonth}): Paid ৳${BillingCalculator.formatAmountPlain(d.monthSalaryPaidCents)} / Budget ৳${BillingCalculator.formatAmountPlain(d.monthSalaryBudgetCents)}")
            appendLine("POS App Sales (Separate): ৳${BillingCalculator.formatAmountPlain(r.customerSalesCents)} (${r.customerBillsCount} bills)")
            appendLine("Company Payable Due: ৳${BillingCalculator.formatAmountPlain(r.companyOutstandingDueCents)}")
        }.trim()
    }

    // --- Smart Job Management ---

    fun addStaffJob(
        title: String,
        assignee: String,
        category: JobCategory,
        priority: JobPriority,
        dueDaysOffset: Int?,
        reminderEnabled: Boolean,
        notes: String = "",
    ) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        val dueMillis = dueDaysOffset?.let { offset ->
            val (todayStart, todayEnd) = OperationsCalculator.dayRangeMillis(System.currentTimeMillis())
            if (offset <= 0) todayEnd else todayStart + (offset.toLong() + 1L) * 86_400_000L - 1L
        }
        viewModelScope.launch {
            operationsRepository.saveStaffJob(
                StaffJob(
                    title = cleanTitle,
                    notes = notes.trim(),
                    category = category,
                    assigneeName = assignee.trim(),
                    dueDateMillis = dueMillis,
                    priority = priority,
                    status = JobStatus.PENDING,
                    reminderEnabled = reminderEnabled,
                ),
            )
        }
    }

    fun toggleStaffJobDone(job: StaffJob) {
        val nextStatus = if (job.status == JobStatus.DONE) JobStatus.PENDING else JobStatus.DONE
        viewModelScope.launch {
            operationsRepository.updateStaffJobStatus(job.id, nextStatus)
        }
    }

    fun deleteStaffJob(jobId: Long) {
        viewModelScope.launch {
            operationsRepository.deleteStaffJob(jobId)
        }
    }

    class Factory(
        private val operationsRepository: OperationsRepository,
        private val pharmacyRepository: PharmacyRepository,
        private val preferencesRepository: AppPreferencesRepository,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return OperationsViewModel(
                operationsRepository = operationsRepository,
                pharmacyRepository = pharmacyRepository,
                preferencesRepository = preferencesRepository,
            ) as T
        }
    }
}
