package com.example.ui.operations

import com.example.domain.AppLanguage
import com.example.domain.CashbookCategory
import com.example.domain.CashbookEntryType
import com.example.domain.CommunicationChannel
import com.example.domain.CompanyPaymentMethod
import com.example.domain.DayBookLedgerFilter
import com.example.domain.DayBookSubTab
import com.example.domain.DeliveryStatus
import com.example.domain.JobCategory
import com.example.domain.JobPriority
import com.example.domain.JobStatus
import com.example.domain.OperationsSection
import com.example.domain.OrderScheduleType
import com.example.domain.ReportPeriod
import com.example.domain.SalaryPaymentType
import com.example.domain.VisitStatus

data class OperationsStrings(
    val hubTitle: String,
    val hubSubtitle: String,
    val openOperationsHub: String,
    val backLabel: String,
    val tabCompanies: String,
    val tabOrdersCalendar: String,
    val tabSalesReps: String,
    val tabCashbookReports: String,
    val jobsButtonLabel: String,
    val smartJobsTitle: String,
    val smartJobsSubtitle: String,
    val searchJobsHint: String,
    val quickPosShortcutsTitle: String,
    val addStaffJobAction: String,
    val jobTitleLabel: String,
    val jobAssigneeLabel: String,
    val jobNotesLabel: String,
    val jobDueTodayChip: String,
    val jobDueTomorrowChip: String,
    val jobReminderToggle: String,
    val activeStaffJobsTitle: String,
    val completedJobsTitle: String,
    val noStaffJobsMessage: String,
    val markDoneAction: String,
    val reopenAction: String,
    val deleteAction: String,
    val saveAction: String,
    val cancelAction: String,
    // Companies & Invoices
    val addCompanyAction: String,
    val companyNameLabel: String,
    val companyCodeLabel: String,
    val companyPhoneLabel: String,
    val companyAddressLabel: String,
    val companyTermsLabel: String,
    val recordInvoiceAction: String,
    val recordPaymentAction: String,
    val invoiceNoLabel: String,
    val subtotalLabel: String,
    val discountLabel: String,
    val dueDateDaysLabel: String,
    val paymentAmountLabel: String,
    val paymentMethodLabel: String,
    val paymentRefLabel: String,
    val recordInCashbookLabel: String,
    val totalInvoicedLabel: String,
    val totalPaidLabel: String,
    val payableDueLabel: String,
    val companyInvoicesTitle: String,
    val noCompaniesMessage: String,
    val noInvoicesMessage: String,
    val settledBadge: String,
    // PO Workflow, Schedules & Delivery Calendar
    val createPoAction: String,
    val addScheduleAction: String,
    val poHistoryTitle: String,
    val recurringSchedulesTitle: String,
    val deliveryCalendarTitle: String,
    val medicineItemLabel: String,
    val quantityLabel: String,
    val unitPurchasePriceLabel: String,
    val expectedLeadDaysLabel: String,
    val generatePoNowAction: String,
    val advanceStatusAction: String,
    val overdueAlertBadge: String,
    val dueTodayAlertBadge: String,
    val upcomingBadge: String,
    val noOrdersMessage: String,
    val noSchedulesMessage: String,
    val scheduleDayOfMonthLabel: String,
    // Sales Reps, Visits & Communication Logs
    val addRepAction: String,
    val logVisitAction: String,
    val logCommAction: String,
    val repNameLabel: String,
    val repPhoneLabel: String,
    val repTerritoryLabel: String,
    val visitDiscussionLabel: String,
    val followUpDaysLabel: String,
    val commSummaryLabel: String,
    val repsDirectoryTitle: String,
    val repVisitsTitle: String,
    val commHistoryTitle: String,
    val callAction: String,
    val whatsAppAction: String,
    val smsAction: String,
    val noRepsMessage: String,
    val noVisitsMessage: String,
    val noCommLogsMessage: String,
    // Cashbook & Reports
    val cashbookTitle: String,
    val financialReportsTitle: String,
    val addCashEntryAction: String,
    val openingBalanceLabel: String,
    val cashInLabel: String,
    val cashOutLabel: String,
    val closingBalanceLabel: String,
    val entryNoteLabel: String,
    val shareReportAction: String,
    val customerSalesMetric: String,
    val customerCollectedMetric: String,
    val customerDueMetric: String,
    val poTotalMetric: String,
    val companyDueMetric: String,
    val operatingExpenseMetric: String,
    val netCashMetric: String,
    val remindersPrefTitle: String,
    val remindersPrefSubtitle: String,
    val backupSectionTitle: String,
    val backupSectionSubtitle: String,
    val exportBackupAction: String,
    val importBackupAction: String,
    val cloudSyncTitle: String,
    val cloudSyncSubtitle: String,
    val signInGoogleAction: String,
    val syncNowAction: String,
    val signOutAction: String,
    // International-Standard Unified Day-Book & Payroll
    val dayBookTitle: String,
    val dayBookSubtitle: String,
    val posExcludedBadge: String,
    val openDayBookAction: String,
    val quickCashSaleAction: String,
    val quickExpenseAction: String,
    val quickSalaryAction: String,
    val manualCashSalesMetric: String,
    val staffSalaryMetric: String,
    val deliveriesDueLabel: String,
    val expenseBreakdownTitle: String,
    val paymentMethodShortLabel: String,
    val voucherRefLabel: String,
    val addStaffAction: String,
    val staffNameLabel: String,
    val staffRoleLabel: String,
    val staffPhoneLabel: String,
    val monthlySalaryLabel: String,
    val paySalaryAction: String,
    val salaryMonthLabel: String,
    val salaryBudgetLabel: String,
    val salaryPaidLabel: String,
    val salaryRemainingLabel: String,
    val noStaffMembersMessage: String,
    val noSalaryPaymentsMessage: String,
    val noDayBookEntriesMessage: String,
    val deliveryScheduleStripTitle: String,
    val openFullCalendarAction: String,
    val noDeliveriesTodayMessage: String,
    val activeStaffToggleLabel: String,
    val inactiveBadge: String,
) {
    fun sectionLabel(section: OperationsSection): String = when (section) {
        OperationsSection.COMPANIES -> tabCompanies
        OperationsSection.ORDERS_CALENDAR -> tabOrdersCalendar
        OperationsSection.SALES_REPS -> tabSalesReps
        OperationsSection.CASHBOOK_REPORTS -> tabCashbookReports
    }

    fun deliveryStatusLabel(status: DeliveryStatus, lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> when (status) {
            DeliveryStatus.DRAFT -> "ড্রাফট"
            DeliveryStatus.ORDERED -> "অর্ডার করা হয়েছে"
            DeliveryStatus.IN_TRANSIT -> "পথে আছে"
            DeliveryStatus.PARTIALLY_RECEIVED -> "আংশিক প্রাপ্ত"
            DeliveryStatus.DELIVERED -> "ডেলিভারি সম্পন্ন"
            DeliveryStatus.CANCELLED -> "বাতিল"
        }
        AppLanguage.EN -> when (status) {
            DeliveryStatus.DRAFT -> "Draft"
            DeliveryStatus.ORDERED -> "Ordered"
            DeliveryStatus.IN_TRANSIT -> "In Transit"
            DeliveryStatus.PARTIALLY_RECEIVED -> "Partial"
            DeliveryStatus.DELIVERED -> "Delivered"
            DeliveryStatus.CANCELLED -> "Cancelled"
        }
    }

    fun scheduleTypeLabel(type: OrderScheduleType, lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> when (type) {
            OrderScheduleType.ONE_TIME -> "একবার"
            OrderScheduleType.DAILY -> "দৈনিক"
            OrderScheduleType.MONTHLY -> "মাসিক"
        }
        AppLanguage.EN -> when (type) {
            OrderScheduleType.ONE_TIME -> "One-Time"
            OrderScheduleType.DAILY -> "Daily"
            OrderScheduleType.MONTHLY -> "Monthly"
        }
    }

    fun paymentMethodLabel(method: CompanyPaymentMethod): String = when (method) {
        CompanyPaymentMethod.CASH -> "Cash"
        CompanyPaymentMethod.BANK -> "Bank"
        CompanyPaymentMethod.BKASH -> "bKash"
        CompanyPaymentMethod.NAGAD -> "Nagad"
        CompanyPaymentMethod.ROCKET -> "Rocket"
        CompanyPaymentMethod.CHEQUE -> "Cheque"
    }

    fun cashbookCategoryLabel(category: CashbookCategory, lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> when (category) {
            CashbookCategory.CUSTOMER_SALE -> "বিক্রয় জমা"
            CashbookCategory.DUE_COLLECTION -> "বাকি আদায়"
            CashbookCategory.COMPANY_PAYMENT -> "কোম্পানি পেমেন্ট"
            CashbookCategory.OPERATING_EXPENSE -> "দোকান খরচ"
            CashbookCategory.OWNER_DEPOSIT -> "মালিক জমা"
            CashbookCategory.OWNER_WITHDRAWAL -> "মালিক উত্তোলন"
            CashbookCategory.MANUAL_CASH_SALE -> "নগদ সেলস"
            CashbookCategory.STAFF_SALARY -> "স্টাফ বেতন"
            CashbookCategory.RENT_UTILITIES -> "দোকান ভাড়া"
            CashbookCategory.ELECTRICITY_INTERNET -> "বিদ্যুৎ ও নেট"
            CashbookCategory.SHOP_SUPPLIES -> "ব্যাগ ও কাগজ"
            CashbookCategory.TRANSPORT_COURIER -> "গাড়ি ও কুরিয়ার"
            CashbookCategory.TEA_REFRESHMENT -> "নাস্তা ও আপ্যায়ন"
            CashbookCategory.MAINTENANCE_REPAIR -> "মেরামত"
            CashbookCategory.OTHER -> "অন্যান্য"
        }
        AppLanguage.EN -> when (category) {
            CashbookCategory.CUSTOMER_SALE -> "Customer Sale"
            CashbookCategory.DUE_COLLECTION -> "Due Collection"
            CashbookCategory.COMPANY_PAYMENT -> "Company Payment"
            CashbookCategory.OPERATING_EXPENSE -> "Operating Expense"
            CashbookCategory.OWNER_DEPOSIT -> "Owner Deposit"
            CashbookCategory.OWNER_WITHDRAWAL -> "Owner Withdrawal"
            CashbookCategory.MANUAL_CASH_SALE -> "Manual Cash Sale"
            CashbookCategory.STAFF_SALARY -> "Staff Salary"
            CashbookCategory.RENT_UTILITIES -> "Rent & Utilities"
            CashbookCategory.ELECTRICITY_INTERNET -> "Electricity & Net"
            CashbookCategory.SHOP_SUPPLIES -> "Shop Supplies"
            CashbookCategory.TRANSPORT_COURIER -> "Transport & Courier"
            CashbookCategory.TEA_REFRESHMENT -> "Tea & Snacks"
            CashbookCategory.MAINTENANCE_REPAIR -> "Maintenance"
            CashbookCategory.OTHER -> "Other"
        }
    }

    fun salaryPaymentTypeLabel(type: SalaryPaymentType, lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> when (type) {
            SalaryPaymentType.MONTHLY_SALARY -> "মাসিক বেতন"
            SalaryPaymentType.ADVANCE -> "অগ্রিম"
            SalaryPaymentType.BONUS -> "বোনাস"
        }
        AppLanguage.EN -> when (type) {
            SalaryPaymentType.MONTHLY_SALARY -> "Monthly Salary"
            SalaryPaymentType.ADVANCE -> "Advance"
            SalaryPaymentType.BONUS -> "Bonus"
        }
    }

    fun dayBookSubTabLabel(tab: DayBookSubTab, lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> when (tab) {
            DayBookSubTab.LEDGER -> "ডে-বুক লেজার"
            DayBookSubTab.EXPENSES -> "খরচ বিশ্লেষণ"
            DayBookSubTab.SALARY -> "স্টাফ বেতন"
            DayBookSubTab.SCHEDULE -> "ডেলিভারি সিডিউল"
        }
        AppLanguage.EN -> when (tab) {
            DayBookSubTab.LEDGER -> "Day-Book"
            DayBookSubTab.EXPENSES -> "Expenses"
            DayBookSubTab.SALARY -> "Salary"
            DayBookSubTab.SCHEDULE -> "Deliveries"
        }
    }

    fun dayBookFilterLabel(filter: DayBookLedgerFilter, lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> when (filter) {
            DayBookLedgerFilter.ALL -> "সব"
            DayBookLedgerFilter.CASH_SALES -> "ক্যাশ সেলস"
            DayBookLedgerFilter.EXPENSES -> "খরচ"
            DayBookLedgerFilter.SALARY -> "বেতন"
        }
        AppLanguage.EN -> when (filter) {
            DayBookLedgerFilter.ALL -> "All"
            DayBookLedgerFilter.CASH_SALES -> "Cash Sales"
            DayBookLedgerFilter.EXPENSES -> "Expenses"
            DayBookLedgerFilter.SALARY -> "Salary"
        }
    }

    fun entryTypeLabel(type: CashbookEntryType, lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> if (type == CashbookEntryType.CASH_IN) "ক্যাশ ইন" else "ক্যাশ আউট"
        AppLanguage.EN -> if (type == CashbookEntryType.CASH_IN) "Cash In" else "Cash Out"
    }

    fun visitStatusLabel(status: VisitStatus, lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> when (status) {
            VisitStatus.SCHEDULED -> "নির্ধারিত"
            VisitStatus.COMPLETED -> "সম্পন্ন"
            VisitStatus.FOLLOW_UP_DUE -> "ফলো-আপ বাকি"
            VisitStatus.CANCELLED -> "বাতিল"
        }
        AppLanguage.EN -> when (status) {
            VisitStatus.SCHEDULED -> "Scheduled"
            VisitStatus.COMPLETED -> "Completed"
            VisitStatus.FOLLOW_UP_DUE -> "Follow-Up Due"
            VisitStatus.CANCELLED -> "Cancelled"
        }
    }

    fun channelLabel(channel: CommunicationChannel): String = when (channel) {
        CommunicationChannel.CALL -> "Call"
        CommunicationChannel.WHATSAPP -> "WhatsApp"
        CommunicationChannel.SMS -> "SMS"
        CommunicationChannel.IN_PERSON -> "In-Person"
        CommunicationChannel.NOTE -> "Note"
    }

    fun reportPeriodLabel(period: ReportPeriod, lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> when (period) {
            ReportPeriod.TODAY -> "আজ"
            ReportPeriod.THIS_WEEK -> "এই সপ্তাহ"
            ReportPeriod.THIS_MONTH -> "এই মাস"
            ReportPeriod.ALL_TIME -> "সব সময়"
            ReportPeriod.CUSTOM -> "কাস্টম"
        }
        AppLanguage.EN -> when (period) {
            ReportPeriod.TODAY -> "Today"
            ReportPeriod.THIS_WEEK -> "This Week"
            ReportPeriod.THIS_MONTH -> "This Month"
            ReportPeriod.ALL_TIME -> "All Time"
            ReportPeriod.CUSTOM -> "Custom"
        }
    }

    fun jobCategoryLabel(category: JobCategory, lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> when (category) {
            JobCategory.BILLING_PRINT -> "বিল ও প্রিন্ট"
            JobCategory.RETURNS_DUES -> "রিটার্ন ও বাকি"
            JobCategory.SUPPLIER_ORDERS -> "কোম্পানি ও অর্ডার"
            JobCategory.CASH_REPORTS -> "ক্যাশ ও রিপোর্ট"
            JobCategory.STAFF_TASKS -> "স্টাফ কাজ"
        }
        AppLanguage.EN -> when (category) {
            JobCategory.BILLING_PRINT -> "Billing & Print"
            JobCategory.RETURNS_DUES -> "Returns & Dues"
            JobCategory.SUPPLIER_ORDERS -> "Suppliers & Orders"
            JobCategory.CASH_REPORTS -> "Cash & Reports"
            JobCategory.STAFF_TASKS -> "Staff Tasks"
        }
    }

    fun jobPriorityLabel(priority: JobPriority, lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> when (priority) {
            JobPriority.NORMAL -> "সাধারণ"
            JobPriority.HIGH -> "জরুরি"
            JobPriority.URGENT -> "অতি জরুরি"
        }
        AppLanguage.EN -> when (priority) {
            JobPriority.NORMAL -> "Normal"
            JobPriority.HIGH -> "High"
            JobPriority.URGENT -> "Urgent"
        }
    }

    fun jobStatusLabel(status: JobStatus, lang: AppLanguage): String = when (lang) {
        AppLanguage.BN -> when (status) {
            JobStatus.PENDING -> "বাকি"
            JobStatus.IN_PROGRESS -> "চলমান"
            JobStatus.DONE -> "সম্পন্ন"
        }
        AppLanguage.EN -> when (status) {
            JobStatus.PENDING -> "Pending"
            JobStatus.IN_PROGRESS -> "In Progress"
            JobStatus.DONE -> "Done"
        }
    }
}

fun operationsStringsFor(language: AppLanguage): OperationsStrings = when (language) {
    AppLanguage.BN -> OperationsStrings(
        hubTitle = "অপারেশনস হাব",
        hubSubtitle = "কোম্পানি, অর্ডার ক্যালেন্ডার, রিপ ভিজিট, ক্যাশবুক ও রিপোর্ট",
        openOperationsHub = "অপারেশনস হাব খুলুন",
        backLabel = "ফিরে যান",
        tabCompanies = "কোম্পানি",
        tabOrdersCalendar = "অর্ডার ও ডেলিভারি",
        tabSalesReps = "সেলস রিপ",
        tabCashbookReports = "ক্যাশবুক ও রিপোর্ট",
        jobsButtonLabel = "কাজ",
        smartJobsTitle = "স্মার্ট জব ম্যানেজমেন্ট",
        smartJobsSubtitle = "১-২ ক্লিকে দ্রুত কাজ ও স্টাফ টাস্ক পরিচালনা",
        searchJobsHint = "কাজ, শর্টকাট বা স্টাফ খুঁজুন...",
        quickPosShortcutsTitle = "দ্রুত POS শর্টকাট",
        addStaffJobAction = "নতুন কাজ যোগ",
        jobTitleLabel = "কাজের বিবরণ *",
        jobAssigneeLabel = "স্টাফ / দায়িত্বপ্রাপ্ত",
        jobNotesLabel = "নোট",
        jobDueTodayChip = "আজকের ডেডলাইন",
        jobDueTomorrowChip = "আগামীকাল",
        jobReminderToggle = "রিমাইন্ডার চালু",
        activeStaffJobsTitle = "চলমান স্টাফ কাজ",
        completedJobsTitle = "সম্পন্ন কাজ",
        noStaffJobsMessage = "কোনো স্টাফ কাজ নেই — দ্রুত নতুন কাজ যোগ করুন।",
        markDoneAction = "সম্পন্ন",
        reopenAction = "পুনরায় চালু",
        deleteAction = "মুছুন",
        saveAction = "সেভ করুন",
        cancelAction = "বাতিল",
        addCompanyAction = "কোম্পানি যোগ",
        companyNameLabel = "কোম্পানির নাম *",
        companyCodeLabel = "শর্ট কোড",
        companyPhoneLabel = "ফোন নম্বর",
        companyAddressLabel = "ঠিকানা / ডিপো",
        companyTermsLabel = "পেমেন্ট শর্ত",
        recordInvoiceAction = "ইনভয়েস লিখুন",
        recordPaymentAction = "পেমেন্ট দিন",
        invoiceNoLabel = "ইনভয়েস নম্বর",
        subtotalLabel = "উপমোট (৳) *",
        discountLabel = "ছাড় (৳)",
        dueDateDaysLabel = "বাকি পরিশোধ (দিন)",
        paymentAmountLabel = "পেমেন্ট পরিমাণ (৳) *",
        paymentMethodLabel = "পেমেন্ট মাধ্যম",
        paymentRefLabel = "রেফারেন্স / ট্রানজেকশন",
        recordInCashbookLabel = "ক্যাশবুকে স্বয়ংক্রিয় এন্ট্রি",
        totalInvoicedLabel = "মোট ইনভয়েস",
        totalPaidLabel = "পরিশোধিত",
        payableDueLabel = "বাকি পাওনা",
        companyInvoicesTitle = "কোম্পানি ইনভয়েস ও বাকি হিসাব",
        noCompaniesMessage = "কোনো কোম্পানি পাওয়া যায়নি।",
        noInvoicesMessage = "এখনো কোনো কোম্পানি ইনভয়েস নেই।",
        settledBadge = "পরিশোধিত",
        createPoAction = "নতুন PO তৈরি",
        addScheduleAction = "সিডিউল যোগ",
        poHistoryTitle = "PO ও অর্ডার হিস্ট্রি",
        recurringSchedulesTitle = "দৈনিক ও মাসিক অর্ডার সিডিউল",
        deliveryCalendarTitle = "ডেলিভারি ক্যালেন্ডার ও ট্র্যাকিং",
        medicineItemLabel = "ওষুধ / পণ্যের নাম *",
        quantityLabel = "পরিমাণ *",
        unitPurchasePriceLabel = "দর (৳) *",
        expectedLeadDaysLabel = "ডেলিভারি (দিন পরে)",
        generatePoNowAction = "এখনই PO তৈরি",
        advanceStatusAction = "স্ট্যাটাস এগিয়ে নিন",
        overdueAlertBadge = "বিলম্বিত",
        dueTodayAlertBadge = "আজ ডেলিভারি",
        upcomingBadge = "আসন্ন",
        noOrdersMessage = "কোনো পারচেজ অর্ডার নেই।",
        noSchedulesMessage = "কোনো দৈনিক/মাসিক সিডিউল নেই।",
        scheduleDayOfMonthLabel = "মাসের তারিখ (১-৩১)",
        addRepAction = "রিপ যোগ করুন",
        logVisitAction = "ভিজিট লগ",
        logCommAction = "যোগাযোগ লগ",
        repNameLabel = "সেলস রিপের নাম *",
        repPhoneLabel = "মোবাইল নম্বর",
        repTerritoryLabel = "এলাকা / টেরিটরি",
        visitDiscussionLabel = "আলোচনার সারসংক্ষেপ *",
        followUpDaysLabel = "ফলো-আপ (দিন পরে)",
        commSummaryLabel = "যোগাযোগের বিবরণ *",
        repsDirectoryTitle = "সেলস রিপ ডিরেক্টরি",
        repVisitsTitle = "রিপ ভিজিট সিডিউল ও আলোচনা",
        commHistoryTitle = "কল, হোয়াটসঅ্যাপ ও SMS হিস্ট্রি",
        callAction = "কল",
        whatsAppAction = "হোয়াটসঅ্যাপ",
        smsAction = "SMS",
        noRepsMessage = "কোনো সেলস রিপ পাওয়া যায়নি।",
        noVisitsMessage = "কোনো ভিজিট রেকর্ড নেই।",
        noCommLogsMessage = "কোনো যোগাযোগ লগ নেই।",
        cashbookTitle = "দোকান ক্যাশবুক লেজার",
        financialReportsTitle = "আর্থিক রিপোর্ট",
        addCashEntryAction = "নগদ এন্ট্রি",
        openingBalanceLabel = "প্রারম্ভিক ব্যালেন্স",
        cashInLabel = "ক্যাশ ইন",
        cashOutLabel = "ক্যাশ আউট",
        closingBalanceLabel = "সমাপনী ব্যালেন্স",
        entryNoteLabel = "বিবরণ / নোট *",
        shareReportAction = "রিপোর্ট শেয়ার",
        customerSalesMetric = "কাস্টমার বিক্রয়",
        customerCollectedMetric = "কাস্টমার আদায়",
        customerDueMetric = "কাস্টমার বাকি",
        poTotalMetric = "মোট অর্ডার (PO)",
        companyDueMetric = "কোম্পানি বাকি",
        operatingExpenseMetric = "দোকান খরচ",
        netCashMetric = "নিট ক্যাশ ব্যালেন্স",
        remindersPrefTitle = "ডেলিভারি, ভিজিট ও জব রিমাইন্ডার",
        remindersPrefSubtitle = "বাকি ডেলিভারি, কোম্পানি ইনভয়েস ও কাজের নোটিফিকেশন",
        backupSectionTitle = "এনক্রিপ্টেড অফলাইন ব্যাকআপ (.smhbak)",
        backupSectionSubtitle = "AES-256-GCM সুরক্ষিত সম্পূর্ণ ডাটা এক্সপোর্ট ও রিস্টোর",
        exportBackupAction = "ব্যাকআপ এক্সপোর্ট",
        importBackupAction = "ব্যাকআপ রিস্টোর",
        cloudSyncTitle = "ফায়ারবেস ক্লাউড সিঙ্ক",
        cloudSyncSubtitle = "Google সাইন-ইন দিয়ে ডাটা নিরাপদে ক্লাউডে সিঙ্ক রাখুন (অফলাইন মোড সম্পূর্ণ সচল)",
        signInGoogleAction = "Google দিয়ে সাইন-ইন",
        syncNowAction = "এখনই সিঙ্ক করুন",
        signOutAction = "সাইন-আউট",
        dayBookTitle = "দৈনিক ডে-বুক ও বেতন",
        dayBookSubtitle = "নগদ সেলস, অর্ডার ডেলিভারি সিডিউল, স্টাফ বেতন ও খরচ",
        posExcludedBadge = "অ্যাপের বিল যোগ হয় না",
        openDayBookAction = "ডে-বুক খুলুন",
        quickCashSaleAction = "+ ক্যাশ সেলস",
        quickExpenseAction = "+ খরচ",
        quickSalaryAction = "+ বেতন",
        manualCashSalesMetric = "নগদ সেলস",
        staffSalaryMetric = "স্টাফ বেতন",
        deliveriesDueLabel = "ডেলিভারি সিডিউল",
        expenseBreakdownTitle = "খরচের ধরন অনুযায়ী হিসাব",
        paymentMethodShortLabel = "মাধ্যম",
        voucherRefLabel = "ভাউচার / রেফারেন্স",
        addStaffAction = "স্টাফ যোগ",
        staffNameLabel = "স্টাফের নাম *",
        staffRoleLabel = "পদবি (যেমন: সেলসম্যান)",
        staffPhoneLabel = "মোবাইল নম্বর",
        monthlySalaryLabel = "মাসিক বেতন (৳) *",
        paySalaryAction = "বেতন দিন",
        salaryMonthLabel = "বেতনের মাস",
        salaryBudgetLabel = "মোট বরাদ্দ",
        salaryPaidLabel = "প্রদত্ত বেতন",
        salaryRemainingLabel = "বাকি বেতন",
        noStaffMembersMessage = "এখনো কোনো স্টাফ যোগ করা হয়নি — স্টাফ যোগ করে মাসিক বেতন হিসাব করুন।",
        noSalaryPaymentsMessage = "এই মাসে কোনো বেতন এন্ট্রি নেই।",
        noDayBookEntriesMessage = "নির্বাচিত সময়ে ডে-বুকে কোনো লেনদেন নেই।",
        deliveryScheduleStripTitle = "আজ ও আসন্ন ডেলিভারি সিডিউল",
        openFullCalendarAction = "সম্পূর্ণ ক্যালেন্ডার",
        noDeliveriesTodayMessage = "আজ কোনো পেন্ডিং ডেলিভারি বা সিডিউল নেই।",
        activeStaffToggleLabel = "সক্রিয়",
        inactiveBadge = "নিষ্ক্রিয়",
    )

    AppLanguage.EN -> OperationsStrings(
        hubTitle = "Operations Hub",
        hubSubtitle = "Companies, PO calendar, rep visits, cashbook & reports",
        openOperationsHub = "Open Operations Hub",
        backLabel = "Back",
        tabCompanies = "Companies",
        tabOrdersCalendar = "Orders & Delivery",
        tabSalesReps = "Sales Reps",
        tabCashbookReports = "Cashbook & Reports",
        jobsButtonLabel = "Jobs",
        smartJobsTitle = "Smart Job Management",
        smartJobsSubtitle = "1–2 click POS shortcuts & assignable staff tasks",
        searchJobsHint = "Search tasks, shortcuts, or staff...",
        quickPosShortcutsTitle = "Quick POS Shortcuts",
        addStaffJobAction = "New Task",
        jobTitleLabel = "Task Title *",
        jobAssigneeLabel = "Assigned Staff",
        jobNotesLabel = "Notes",
        jobDueTodayChip = "Due Today",
        jobDueTomorrowChip = "Tomorrow",
        jobReminderToggle = "Reminder Alert",
        activeStaffJobsTitle = "Active Staff Tasks",
        completedJobsTitle = "Completed Tasks",
        noStaffJobsMessage = "No staff tasks yet — add a quick task above.",
        markDoneAction = "Mark Done",
        reopenAction = "Reopen",
        deleteAction = "Delete",
        saveAction = "Save",
        cancelAction = "Cancel",
        addCompanyAction = "Add Company",
        companyNameLabel = "Company Name *",
        companyCodeLabel = "Short Code",
        companyPhoneLabel = "Phone Number",
        companyAddressLabel = "Address / Depot",
        companyTermsLabel = "Payment Terms",
        recordInvoiceAction = "Add Invoice",
        recordPaymentAction = "Pay Company",
        invoiceNoLabel = "Invoice Number",
        subtotalLabel = "Subtotal (৳) *",
        discountLabel = "Discount (৳)",
        dueDateDaysLabel = "Due In (Days)",
        paymentAmountLabel = "Payment Amount (৳) *",
        paymentMethodLabel = "Method",
        paymentRefLabel = "Reference / Txn ID",
        recordInCashbookLabel = "Auto-record in Cashbook",
        totalInvoicedLabel = "Invoiced",
        totalPaidLabel = "Paid",
        payableDueLabel = "Payable Due",
        companyInvoicesTitle = "Company Invoices & Due Ledger",
        noCompaniesMessage = "No supplier companies yet.",
        noInvoicesMessage = "No company invoices recorded yet.",
        settledBadge = "Settled",
        createPoAction = "Create PO",
        addScheduleAction = "Add Schedule",
        poHistoryTitle = "PO & Order History",
        recurringSchedulesTitle = "Daily & Monthly Order Schedules",
        deliveryCalendarTitle = "Delivery Calendar & Tracking",
        medicineItemLabel = "Medicine / Item Name *",
        quantityLabel = "Qty *",
        unitPurchasePriceLabel = "Unit Rate (৳) *",
        expectedLeadDaysLabel = "Delivery Lead (Days)",
        generatePoNowAction = "Generate PO",
        advanceStatusAction = "Advance Status",
        overdueAlertBadge = "Overdue",
        dueTodayAlertBadge = "Due Today",
        upcomingBadge = "Upcoming",
        noOrdersMessage = "No purchase orders yet.",
        noSchedulesMessage = "No daily/monthly schedules yet.",
        scheduleDayOfMonthLabel = "Day of Month (1-31)",
        addRepAction = "Add Rep",
        logVisitAction = "Log Visit",
        logCommAction = "Log Call/Msg",
        repNameLabel = "Sales Rep Name *",
        repPhoneLabel = "Phone Number",
        repTerritoryLabel = "Territory",
        visitDiscussionLabel = "Visit Discussion Summary *",
        followUpDaysLabel = "Follow-Up (Days)",
        commSummaryLabel = "Communication Note *",
        repsDirectoryTitle = "Sales Reps Directory",
        repVisitsTitle = "Visit Schedule & Discussions",
        commHistoryTitle = "Call, WhatsApp & SMS History",
        callAction = "Call",
        whatsAppAction = "WhatsApp",
        smsAction = "SMS",
        noRepsMessage = "No sales representatives added yet.",
        noVisitsMessage = "No rep visits logged yet.",
        noCommLogsMessage = "No communication logs recorded yet.",
        cashbookTitle = "Shop Cashbook Ledger",
        financialReportsTitle = "Financial Reports",
        addCashEntryAction = "Add Cash Entry",
        openingBalanceLabel = "Opening",
        cashInLabel = "Cash In",
        cashOutLabel = "Cash Out",
        closingBalanceLabel = "Closing Balance",
        entryNoteLabel = "Description / Note *",
        shareReportAction = "Share Report",
        customerSalesMetric = "Customer Sales",
        customerCollectedMetric = "Collected",
        customerDueMetric = "Customer Due",
        poTotalMetric = "Purchase Orders",
        companyDueMetric = "Company Due",
        operatingExpenseMetric = "Operating Exp.",
        netCashMetric = "Net Cash",
        remindersPrefTitle = "Delivery, Visit & Task Reminders",
        remindersPrefSubtitle = "Local alerts for due deliveries, company bills & staff jobs",
        backupSectionTitle = "Encrypted Offline Backup (.smhbak)",
        backupSectionSubtitle = "AES-256-GCM export & restore for all bills and operations",
        exportBackupAction = "Export Backup",
        importBackupAction = "Import Backup",
        cloudSyncTitle = "Firebase Cloud Sync",
        cloudSyncSubtitle = "Optional Google Sign-In cloud backup & sync (full offline mode always works)",
        signInGoogleAction = "Sign in with Google",
        syncNowAction = "Sync Now",
        signOutAction = "Sign Out",
        dayBookTitle = "Daily Day-Book & Payroll",
        dayBookSubtitle = "Cash sales, delivery schedule, staff salaries & shop expenses",
        posExcludedBadge = "POS bills excluded",
        openDayBookAction = "Open Day-Book",
        quickCashSaleAction = "+ Cash Sale",
        quickExpenseAction = "+ Expense",
        quickSalaryAction = "+ Salary",
        manualCashSalesMetric = "Manual Cash Sales",
        staffSalaryMetric = "Staff Salary",
        deliveriesDueLabel = "Deliveries",
        expenseBreakdownTitle = "Expense Breakdown by Category",
        paymentMethodShortLabel = "Method",
        voucherRefLabel = "Voucher / Ref",
        addStaffAction = "Add Staff",
        staffNameLabel = "Staff Name *",
        staffRoleLabel = "Role (e.g. Dispenser)",
        staffPhoneLabel = "Phone",
        monthlySalaryLabel = "Monthly Salary (৳) *",
        paySalaryAction = "Pay Salary",
        salaryMonthLabel = "Salary Month",
        salaryBudgetLabel = "Payroll Budget",
        salaryPaidLabel = "Paid",
        salaryRemainingLabel = "Remaining",
        noStaffMembersMessage = "No staff profiles yet — add employees to track salaries & advances.",
        noSalaryPaymentsMessage = "No salary payments recorded for this month.",
        noDayBookEntriesMessage = "No Day-Book entries in the selected period.",
        deliveryScheduleStripTitle = "Delivery Schedule & Overdue Orders",
        openFullCalendarAction = "Full Calendar",
        noDeliveriesTodayMessage = "No pending supplier deliveries or due schedules today.",
        activeStaffToggleLabel = "Active",
        inactiveBadge = "Inactive",
    )
}
