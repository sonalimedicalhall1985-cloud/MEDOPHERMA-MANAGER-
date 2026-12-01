package com.example.domain

import java.util.Calendar

object OperationsCalculator {

    fun dayRangeMillis(timestampMillis: Long): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timestampMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val start = cal.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val end = cal.timeInMillis - 1L
        return start to end
    }

    fun periodRangeMillis(
        period: ReportPeriod,
        referenceTimeMillis: Long = System.currentTimeMillis(),
        customStartMillis: Long? = null,
        customEndMillis: Long? = null,
    ): Pair<Long, Long> {
        val (todayStart, todayEnd) = dayRangeMillis(referenceTimeMillis)
        return when (period) {
            ReportPeriod.TODAY -> todayStart to todayEnd
            ReportPeriod.THIS_WEEK -> {
                val cal = Calendar.getInstance().apply {
                    timeInMillis = todayStart
                    firstDayOfWeek = Calendar.SATURDAY
                    set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
                }
                val start = cal.timeInMillis
                cal.add(Calendar.DAY_OF_YEAR, 7)
                start to (cal.timeInMillis - 1L)
            }
            ReportPeriod.THIS_MONTH -> {
                val cal = Calendar.getInstance().apply {
                    timeInMillis = todayStart
                    set(Calendar.DAY_OF_MONTH, 1)
                }
                val start = cal.timeInMillis
                cal.add(Calendar.MONTH, 1)
                start to (cal.timeInMillis - 1L)
            }
            ReportPeriod.ALL_TIME -> 0L to Long.MAX_VALUE
            ReportPeriod.CUSTOM -> {
                val rawStart = customStartMillis ?: todayStart
                val rawEnd = customEndMillis ?: todayEnd
                val s = dayRangeMillis(minOf(rawStart, rawEnd)).first
                val e = dayRangeMillis(maxOf(rawStart, rawEnd)).second
                s to e
            }
        }
    }

    fun isSameLocalDay(aMillis: Long, bMillis: Long): Boolean {
        val (start, end) = dayRangeMillis(aMillis)
        return bMillis in start..end
    }

    fun calculateNextScheduleRunMillis(
        scheduleType: OrderScheduleType,
        fromDateMillis: Long,
        dayOfMonth: Int,
    ): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = dayRangeMillis(fromDateMillis).first
        }
        when (scheduleType) {
            OrderScheduleType.DAILY -> cal.add(Calendar.DAY_OF_YEAR, 1)
            OrderScheduleType.MONTHLY -> {
                cal.add(Calendar.MONTH, 1)
                val maxDay = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
                cal.set(Calendar.DAY_OF_MONTH, dayOfMonth.coerceIn(1, maxDay))
            }
            OrderScheduleType.ONE_TIME -> Unit
        }
        return cal.timeInMillis
    }

    fun computeInvoicesWithDue(
        invoices: List<CompanyInvoice>,
        payments: List<CompanyPayment>,
    ): List<CompanyInvoiceWithDue> {
        val paidByInvoiceId = payments
            .filter { it.invoiceId != null }
            .groupBy { it.invoiceId!! }
            .mapValues { (_, list) -> list.sumOf { it.amountCents.coerceAtLeast(0L) } }

        // Allocate unlinked company payments chronologically across that company's remaining dues
        val unlinkedByCompany = payments
            .filter { it.invoiceId == null }
            .groupBy { it.companyId }
            .mapValues { (_, list) -> list.sumOf { it.amountCents.coerceAtLeast(0L) } }
            .toMutableMap()

        val sortedInvoices = invoices.sortedWith(
            compareBy<CompanyInvoice> { it.invoiceDateMillis }.thenBy { it.id },
        )

        val computedById = HashMap<Long, CompanyInvoiceWithDue>(sortedInvoices.size)
        for (invoice in sortedInvoices) {
            val directPaid = paidByInvoiceId[invoice.id] ?: 0L
            val remainingAfterDirect = (invoice.netTotalCents - directPaid).coerceAtLeast(0L)
            val availableUnlinked = unlinkedByCompany[invoice.companyId] ?: 0L
            val appliedUnlinked = minOf(remainingAfterDirect, availableUnlinked)
            if (appliedUnlinked > 0L) {
                unlinkedByCompany[invoice.companyId] = availableUnlinked - appliedUnlinked
            }
            val totalPaidForInvoice = directPaid + appliedUnlinked
            val due = (invoice.netTotalCents - totalPaidForInvoice).coerceAtLeast(0L)
            computedById[invoice.id] = CompanyInvoiceWithDue(
                invoice = invoice,
                paidCents = totalPaidForInvoice,
                outstandingDueCents = due,
            )
        }

        return invoices.mapNotNull { computedById[it.id] }
    }

    fun computeCompanyLedgers(
        companies: List<Company>,
        orders: List<PurchaseOrder>,
        invoices: List<CompanyInvoice>,
        payments: List<CompanyPayment>,
        reps: List<SalesRep>,
    ): List<CompanyLedgerSummary> {
        return companies.map { company ->
            val compOrders = orders.filter { it.companyId == company.id }
            val compInvoices = invoices.filter { it.companyId == company.id }
            val compPayments = payments.filter { it.companyId == company.id }
            val totalInvoiced = compInvoices.sumOf { it.netTotalCents.coerceAtLeast(0L) }
            val totalPaid = compPayments.sumOf { it.amountCents.coerceAtLeast(0L) }
            val outstandingDue = (totalInvoiced - totalPaid).coerceAtLeast(0L)
            val openOrders = compOrders.count {
                it.deliveryStatus != DeliveryStatus.DELIVERED &&
                    it.deliveryStatus != DeliveryStatus.CANCELLED
            }
            CompanyLedgerSummary(
                company = company,
                ordersCount = compOrders.size,
                openOrdersCount = openOrders,
                totalInvoicedCents = totalInvoiced,
                totalPaidCents = totalPaid,
                outstandingDueCents = outstandingDue,
                repsCount = reps.count { it.companyId == company.id && it.isActive },
            )
        }
    }

    fun calculateCashbookSummary(
        allEntries: List<CashbookEntry>,
        periodStartMillis: Long = 0L,
        periodEndMillis: Long = Long.MAX_VALUE,
    ): CashbookSummary {
        val priorEntries = allEntries.filter { it.entryTimestampMillis < periodStartMillis }
        val openingBalance = priorEntries.sumOf { entry ->
            when (entry.entryType) {
                CashbookEntryType.CASH_IN -> entry.amountCents
                CashbookEntryType.CASH_OUT -> -entry.amountCents
            }
        }
        val periodEntries = allEntries.filter {
            it.entryTimestampMillis in periodStartMillis..periodEndMillis
        }
        val totalIn = periodEntries
            .filter { it.entryType == CashbookEntryType.CASH_IN }
            .sumOf { it.amountCents.coerceAtLeast(0L) }
        val totalOut = periodEntries
            .filter { it.entryType == CashbookEntryType.CASH_OUT }
            .sumOf { it.amountCents.coerceAtLeast(0L) }
        val netChange = totalIn - totalOut
        val closingBalance = openingBalance + netChange
        return CashbookSummary(
            openingBalanceCents = openingBalance,
            totalCashInCents = totalIn,
            totalCashOutCents = totalOut,
            netChangeCents = netChange,
            closingBalanceCents = closingBalance,
        )
    }

    fun buildFinancialReport(
        period: ReportPeriod,
        customerInvoices: List<DecryptedInvoice>,
        purchaseOrders: List<PurchaseOrder>,
        companyLedgers: List<CompanyLedgerSummary>,
        companyInvoices: List<CompanyInvoice>,
        companyPayments: List<CompanyPayment>,
        cashbookEntries: List<CashbookEntry>,
        referenceTimeMillis: Long = System.currentTimeMillis(),
        customStartMillis: Long? = null,
        customEndMillis: Long? = null,
    ): FinancialReportSummary {
        val (start, end) = periodRangeMillis(
            period = period,
            referenceTimeMillis = referenceTimeMillis,
            customStartMillis = customStartMillis,
            customEndMillis = customEndMillis,
        )

        val savedCustomerBills = customerInvoices.filter { !it.isDraft && it.createdAt in start..end }
        val customerSales = savedCustomerBills.sumOf { it.totalNetCents }
        val customerDue = savedCustomerBills.sumOf { it.dueCents }
        val customerCollected = savedCustomerBills.sumOf { (it.totalNetCents - it.dueCents).coerceAtLeast(0L) }

        val periodOrders = purchaseOrders.filter { it.orderDateMillis in start..end }
        val periodCompanyInvoices = companyInvoices.filter { it.invoiceDateMillis in start..end }
        val periodCompanyPayments = companyPayments.filter { it.paidAtMillis in start..end }

        val periodCashEntries = cashbookEntries.filter { it.entryTimestampMillis in start..end }
        val cashIn = periodCashEntries
            .filter { it.entryType == CashbookEntryType.CASH_IN }
            .sumOf { it.amountCents }
        val cashOut = periodCashEntries
            .filter { it.entryType == CashbookEntryType.CASH_OUT }
            .sumOf { it.amountCents }
        val operatingExpenses = periodCashEntries
            .filter {
                it.entryType == CashbookEntryType.CASH_OUT &&
                    it.category.isOperatingExpense()
            }
            .sumOf { it.amountCents }

        val fullCashSummary = calculateCashbookSummary(cashbookEntries, 0L, end)

        return FinancialReportSummary(
            period = period,
            startDateMillis = start,
            endDateMillis = end,
            customerSalesCents = customerSales,
            customerCollectedCents = customerCollected,
            customerDueCents = customerDue,
            customerBillsCount = savedCustomerBills.size,
            purchaseOrdersTotalCents = periodOrders.sumOf { it.totalAmountCents },
            purchaseOrdersCount = periodOrders.size,
            companyInvoicedCents = periodCompanyInvoices.sumOf { it.netTotalCents },
            companyPaidCents = periodCompanyPayments.sumOf { it.amountCents },
            companyOutstandingDueCents = companyLedgers.sumOf { it.outstandingDueCents },
            operatingExpensesCents = operatingExpenses,
            cashbookInCents = cashIn,
            cashbookOutCents = cashOut,
            netCashPositionCents = fullCashSummary.closingBalanceCents,
            topCompanyPayables = companyLedgers
                .filter { it.outstandingDueCents > 0L }
                .sortedByDescending { it.outstandingDueCents },
        )
    }

    fun buildAlertsSummary(
        orders: List<PurchaseOrder>,
        schedules: List<OrderSchedule>,
        invoicesWithDue: List<CompanyInvoiceWithDue>,
        visits: List<RepVisit>,
        staffJobs: List<StaffJob> = emptyList(),
        referenceTimeMillis: Long = System.currentTimeMillis(),
    ): OperationsAlertsSummary {
        val (todayStart, todayEnd) = dayRangeMillis(referenceTimeMillis)

        val activeOrders = orders.filter {
            it.deliveryStatus != DeliveryStatus.DELIVERED &&
                it.deliveryStatus != DeliveryStatus.CANCELLED &&
                it.expectedDeliveryDateMillis != null
        }

        val overdueDeliveries = activeOrders
            .filter { (it.expectedDeliveryDateMillis ?: Long.MAX_VALUE) < todayStart }
            .sortedBy { it.expectedDeliveryDateMillis }

        val todayDeliveries = activeOrders
            .filter { (it.expectedDeliveryDateMillis ?: -1L) in todayStart..todayEnd }
            .sortedBy { it.expectedDeliveryDateMillis }

        val upcomingDeliveries = activeOrders
            .filter { (it.expectedDeliveryDateMillis ?: -1L) > todayEnd }
            .sortedBy { it.expectedDeliveryDateMillis }

        val dueSchedules = schedules
            .filter { it.isActive && it.nextRunDateMillis <= todayEnd }
            .sortedBy { it.nextRunDateMillis }

        val overdueCompanyInvoices = invoicesWithDue
            .filter { item ->
                !item.isSettled && (item.invoice.dueDateMillis?.let { it <= todayEnd } == true)
            }
            .sortedByDescending { it.outstandingDueCents }

        val dueFollowUps = visits
            .filter { visit ->
                visit.visitStatus != VisitStatus.CANCELLED &&
                    visit.followUpDateMillis != null &&
                    visit.followUpDateMillis <= todayEnd
            }
            .sortedBy { it.followUpDateMillis }

        val dueJobs = staffJobs
            .filter { job ->
                job.status != JobStatus.DONE &&
                    job.reminderEnabled &&
                    (job.dueDateMillis == null || job.dueDateMillis <= todayEnd)
            }
            .sortedBy { it.dueDateMillis ?: Long.MAX_VALUE }

        return OperationsAlertsSummary(
            overdueDeliveries = overdueDeliveries,
            todayDeliveries = todayDeliveries,
            upcomingDeliveries = upcomingDeliveries,
            dueOrderSchedules = dueSchedules,
            overdueCompanyInvoices = overdueCompanyInvoices,
            dueFollowUpVisits = dueFollowUps,
            dueStaffJobs = dueJobs,
        )
    }

    fun currentYearMonth(referenceTimeMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = referenceTimeMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        return String.format(java.util.Locale.US, "%04d-%02d", year, month)
    }

    fun computeStaffPayrollSummaries(
        staffMembers: List<StaffMember>,
        salaryPayments: List<SalaryPayment>,
        salaryMonth: String = currentYearMonth(),
    ): List<StaffPayrollSummary> {
        val paymentsByStaff = salaryPayments.groupBy { it.staffId }
        return staffMembers.map { staff ->
            val allForStaff = paymentsByStaff[staff.id].orEmpty()
                .sortedByDescending { it.paidAtMillis }
            val monthPayments = allForStaff.filter { it.salaryMonth == salaryMonth }
            val paidMonthly = monthPayments
                .filter { it.paymentType == SalaryPaymentType.MONTHLY_SALARY }
                .sumOf { it.amountCents.coerceAtLeast(0L) }
            val paidAdvance = monthPayments
                .filter { it.paymentType == SalaryPaymentType.ADVANCE }
                .sumOf { it.amountCents.coerceAtLeast(0L) }
            val paidBonus = monthPayments
                .filter { it.paymentType == SalaryPaymentType.BONUS }
                .sumOf { it.amountCents.coerceAtLeast(0L) }
            val totalPaid = paidMonthly + paidAdvance + paidBonus
            val remaining = (staff.monthlySalaryCents - (paidMonthly + paidAdvance)).coerceAtLeast(0L)
            StaffPayrollSummary(
                staff = staff,
                salaryMonth = salaryMonth,
                paidMonthlyCents = paidMonthly,
                paidAdvanceCents = paidAdvance,
                paidBonusCents = paidBonus,
                totalPaidThisMonthCents = totalPaid,
                remainingMonthlySalaryCents = remaining,
                recentPayments = allForStaff,
            )
        }
    }

    fun calculateDayBookSummary(
        cashbookEntries: List<CashbookEntry>,
        staffMembers: List<StaffMember>,
        salaryPayments: List<SalaryPayment>,
        purchaseOrders: List<PurchaseOrder>,
        orderSchedules: List<OrderSchedule>,
        period: ReportPeriod = ReportPeriod.TODAY,
        salaryMonth: String = currentYearMonth(),
        referenceTimeMillis: Long = System.currentTimeMillis(),
    ): DayBookSummary {
        val (startMillis, endMillis) = periodRangeMillis(period, referenceTimeMillis)
        val cashSummary = calculateCashbookSummary(
            allEntries = cashbookEntries,
            periodStartMillis = startMillis,
            periodEndMillis = endMillis,
        )
        val periodEntries = cashbookEntries.filter { it.entryTimestampMillis in startMillis..endMillis }

        // POS sales (EncryptedInvoiceEntity) are NEVER included here ("App er sale jog hobe na")
        val manualCashSales = periodEntries
            .filter { it.entryType == CashbookEntryType.CASH_IN && it.category == CashbookCategory.MANUAL_CASH_SALE }
            .sumOf { it.amountCents.coerceAtLeast(0L) }
        val otherCashIn = (cashSummary.totalCashInCents - manualCashSales).coerceAtLeast(0L)

        val outEntries = periodEntries.filter { it.entryType == CashbookEntryType.CASH_OUT }
        val staffSalaryOut = outEntries
            .filter { it.category == CashbookCategory.STAFF_SALARY }
            .sumOf { it.amountCents.coerceAtLeast(0L) }
        val companyOut = outEntries
            .filter { it.category == CashbookCategory.COMPANY_PAYMENT }
            .sumOf { it.amountCents.coerceAtLeast(0L) }
        val shopExpensesOut = outEntries
            .filter { it.category != CashbookCategory.STAFF_SALARY && it.category != CashbookCategory.COMPANY_PAYMENT }
            .sumOf { it.amountCents.coerceAtLeast(0L) }

        val totalOut = cashSummary.totalCashOutCents.coerceAtLeast(0L)
        val breakdowns = if (totalOut > 0L) {
            outEntries
                .groupBy { it.category }
                .map { (category, list) ->
                    val sum = list.sumOf { it.amountCents.coerceAtLeast(0L) }
                    ExpenseCategoryBreakdown(
                        category = category,
                        totalCents = sum,
                        entryCount = list.size,
                        shareFraction = (sum.toDouble() / totalOut.toDouble()).toFloat().coerceIn(0f, 1f),
                    )
                }
                .filter { it.totalCents > 0L }
                .sortedByDescending { it.totalCents }
        } else {
            emptyList()
        }

        val alerts = buildAlertsSummary(
            orders = purchaseOrders,
            schedules = orderSchedules,
            invoicesWithDue = emptyList(),
            visits = emptyList(),
            staffJobs = emptyList(),
            referenceTimeMillis = referenceTimeMillis,
        )

        val payrolls = computeStaffPayrollSummaries(
            staffMembers = staffMembers.filter { it.isActive },
            salaryPayments = salaryPayments,
            salaryMonth = salaryMonth,
        )
        val monthBudget = payrolls.sumOf { it.staff.monthlySalaryCents.coerceAtLeast(0L) }
        val monthPaid = payrolls.sumOf { it.totalPaidThisMonthCents }
        val monthRemaining = payrolls.sumOf { it.remainingMonthlySalaryCents }

        return DayBookSummary(
            period = period,
            openingBalanceCents = cashSummary.openingBalanceCents,
            manualCashSalesCents = manualCashSales,
            otherCashInCents = otherCashIn,
            totalCashInCents = cashSummary.totalCashInCents,
            staffSalaryPaidCents = staffSalaryOut,
            shopExpensesCents = shopExpensesOut,
            companyPaymentsOutCents = companyOut,
            totalCashOutCents = cashSummary.totalCashOutCents,
            netCashFlowCents = cashSummary.netChangeCents,
            closingBalanceCents = cashSummary.closingBalanceCents,
            todayDeliveriesCount = alerts.todayDeliveries.size,
            overdueDeliveriesCount = alerts.overdueDeliveries.size,
            dueSchedulesCount = alerts.dueOrderSchedules.size,
            monthSalaryBudgetCents = monthBudget,
            monthSalaryPaidCents = monthPaid,
            monthSalaryRemainingCents = monthRemaining,
            expenseBreakdowns = breakdowns,
        )
    }
}
