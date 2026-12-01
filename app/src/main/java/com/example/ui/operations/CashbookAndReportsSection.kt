package com.example.ui.operations

import android.content.Intent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CashbookCategory
import com.example.domain.CashbookEntryType
import com.example.domain.DayBookLedgerFilter
import com.example.domain.DayBookSubTab
import com.example.domain.OperationsCalculator
import com.example.domain.OrderSchedule
import com.example.domain.PurchaseOrder
import com.example.domain.ReportPeriod
import com.example.domain.SalaryPaymentType
import com.example.domain.StaffMember
import com.example.ui.billing.formatLocalizedCurrency
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CashbookAndReportsSection(
    state: OperationsUiState,
    strings: OperationsStrings,
    onSelectReportPeriod: (ReportPeriod) -> Unit,
    onAddCashbookEntry: (type: CashbookEntryType, category: CashbookCategory, amount: String, note: String) -> Unit,
    onBuildShareableReportText: () -> String,
    onRecordManualCashSale: (amount: String, method: String, note: String, ref: String) -> Unit = { a, _, n, _ ->
        onAddCashbookEntry(CashbookEntryType.CASH_IN, CashbookCategory.MANUAL_CASH_SALE, a, n.ifBlank { "Manual Cash Sale" })
    },
    onRecordCategorizedExpense: (category: CashbookCategory, amount: String, method: String, note: String, ref: String) -> Unit = { c, a, _, n, _ ->
        onAddCashbookEntry(CashbookEntryType.CASH_OUT, c, a, n)
    },
    onDeleteCashbookEntry: (Long) -> Unit = {},
    onSelectSalaryMonth: (String) -> Unit = {},
    onSaveStaffMember: (name: String, role: String, phone: String, monthlySalaryText: String) -> Unit = { _, _, _, _ -> },
    onToggleStaffActive: (StaffMember) -> Unit = {},
    onRecordSalaryPayment: (staff: StaffMember, type: SalaryPaymentType, amountText: String, method: String, note: String) -> Unit = { _, _, _, _, _ -> },
    onDeleteSalaryPayment: (Long) -> Unit = {},
    onAdvanceOrderStatus: (PurchaseOrder) -> Unit = {},
    onGenerateFromSchedule: (Long) -> Unit = {},
    onOpenOrdersCalendar: () -> Unit = {},
) {
    val context = LocalContext.current
    val extendedColors = LocalSonaliColors.current
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }

    var selectedSubTab by remember { mutableStateOf(DayBookSubTab.LEDGER) }
    var ledgerFilter by remember { mutableStateOf(DayBookLedgerFilter.ALL) }
    var showAddEntry by remember { mutableStateOf(false) }
    var entryType by remember { mutableStateOf(CashbookEntryType.CASH_IN) }
    var entryCategory by remember { mutableStateOf(CashbookCategory.MANUAL_CASH_SALE) }
    var entryMethod by remember { mutableStateOf("CASH") }
    var entryAmount by remember { mutableStateOf("") }
    var entryRef by remember { mutableStateOf("") }
    var entryNote by remember { mutableStateOf("") }

    val (periodStart, periodEnd) = remember(state.reportPeriod) {
        OperationsCalculator.periodRangeMillis(state.reportPeriod)
    }
    val filteredEntries = remember(state.cashbookEntries, periodStart, periodEnd, ledgerFilter) {
        state.cashbookEntries
            .filter { it.entryTimestampMillis in periodStart..periodEnd }
            .filter { entry ->
                when (ledgerFilter) {
                    DayBookLedgerFilter.ALL -> true
                    DayBookLedgerFilter.CASH_SALES ->
                        entry.entryType == CashbookEntryType.CASH_IN &&
                            (entry.category == CashbookCategory.MANUAL_CASH_SALE || entry.category == CashbookCategory.DUE_COLLECTION || entry.category == CashbookCategory.OWNER_DEPOSIT)
                    DayBookLedgerFilter.EXPENSES ->
                        entry.entryType == CashbookEntryType.CASH_OUT && entry.category != CashbookCategory.STAFF_SALARY
                    DayBookLedgerFilter.SALARY ->
                        entry.category == CashbookCategory.STAFF_SALARY
                }
            }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ops_cashbook_reports_section"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "period_filter_row") {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.dayBookTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        )
                        Text(
                            text = strings.posExcludedBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = extendedColors.mutedLabel,
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val text = onBuildShareableReportText()
                            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(sendIntent, strings.shareReportAction))
                            }
                        },
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("ops_share_report_btn"),
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.shareReportAction, fontSize = 12.sp)
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    listOf(
                        ReportPeriod.TODAY,
                        ReportPeriod.THIS_WEEK,
                        ReportPeriod.THIS_MONTH,
                        ReportPeriod.ALL_TIME,
                    ).forEach { period ->
                        FilterChip(
                            selected = state.reportPeriod == period,
                            onClick = { onSelectReportPeriod(period) },
                            label = { Text(strings.reportPeriodLabel(period, state.language)) },
                            modifier = Modifier.testTag("ops_period_chip_${period.name.lowercase()}"),
                        )
                    }
                }
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DayBookSubTab.entries.forEach { tab ->
                        FilterChip(
                            selected = selectedSubTab == tab,
                            onClick = { selectedSubTab = tab },
                            label = { Text(strings.dayBookSubTabLabel(tab, state.language)) },
                            modifier = Modifier.testTag("daybook_subtab_${tab.name.lowercase()}"),
                        )
                    }
                }
            }
        }

        item(key = "cashbook_summary_card") {
            val d = state.dayBookSummary
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = extendedColors.headerPrimaryBg,
                contentColor = Color.White,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("ops_cashbook_summary_card"),
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.AccountBalanceWallet, contentDescription = null, tint = Color.White)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = strings.closingBalanceLabel,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                color = Color.White,
                            )
                        }
                        Text(
                            text = formatLocalizedCurrency(d.closingBalanceCents, state.language),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = Color.White,
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        CashMetricColumn(
                            label = strings.openingBalanceLabel,
                            value = formatLocalizedCurrency(d.openingBalanceCents, state.language),
                            valueColor = Color.White.copy(alpha = 0.9f),
                        )
                        CashMetricColumn(
                            label = strings.cashInLabel,
                            value = "+${formatLocalizedCurrency(d.totalCashInCents, state.language)}",
                            valueColor = Color(0xFFA7F3D0),
                        )
                        CashMetricColumn(
                            label = strings.cashOutLabel,
                            value = "-${formatLocalizedCurrency(d.totalCashOutCents, state.language)}",
                            valueColor = Color(0xFFFECACA),
                        )
                    }
                }
            }
        }

        item(key = "financial_metrics_grid") {
            val d = state.dayBookSummary
            val r = state.financialReport
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FinancialMetricCard(
                        label = strings.manualCashSalesMetric,
                        value = formatLocalizedCurrency(d.manualCashSalesCents, state.language),
                        modifier = Modifier.weight(1f),
                    )
                    FinancialMetricCard(
                        label = strings.staffSalaryMetric,
                        value = formatLocalizedCurrency(d.staffSalaryPaidCents, state.language),
                        modifier = Modifier.weight(1f),
                    )
                    FinancialMetricCard(
                        label = strings.operatingExpenseMetric,
                        value = formatLocalizedCurrency(d.shopExpensesCents, state.language),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FinancialMetricCard(
                        label = strings.deliveriesDueLabel,
                        value = formatLocalizedInt(d.todayDeliveriesCount + d.overdueDeliveriesCount, state.language),
                        modifier = Modifier.weight(0.8f),
                    )
                    FinancialMetricCard(
                        label = strings.customerSalesMetric,
                        value = formatLocalizedCurrency(r.customerSalesCents, state.language),
                        modifier = Modifier.weight(1.1f),
                    )
                    FinancialMetricCard(
                        label = strings.companyDueMetric,
                        value = formatLocalizedCurrency(r.companyOutstandingDueCents, state.language),
                        modifier = Modifier.weight(1.1f),
                    )
                }
            }
        }

        when (selectedSubTab) {
            DayBookSubTab.SALARY -> {
                item(key = "staff_payroll_panel") {
                    StaffPayrollPanel(
                        state = state,
                        strings = strings,
                        onSelectSalaryMonth = onSelectSalaryMonth,
                        onSaveStaffMember = onSaveStaffMember,
                        onToggleStaffActive = onToggleStaffActive,
                        onRecordSalaryPayment = onRecordSalaryPayment,
                        onDeleteSalaryPayment = onDeleteSalaryPayment,
                    )
                }
            }

            DayBookSubTab.SCHEDULE -> {
                item(key = "delivery_schedule_strip") {
                    DayBookDeliveryScheduleStrip(
                        overdueDeliveries = state.alertsSummary.overdueDeliveries,
                        todayDeliveries = state.alertsSummary.todayDeliveries,
                        dueSchedules = state.alertsSummary.dueOrderSchedules,
                        language = state.language,
                        strings = strings,
                        onAdvanceOrderStatus = onAdvanceOrderStatus,
                        onGenerateFromSchedule = onGenerateFromSchedule,
                        onOpenFullCalendar = onOpenOrdersCalendar,
                    )
                }
            }

            DayBookSubTab.EXPENSES -> {
                item(key = "expense_breakdown_card") {
                    ExpenseBreakdownCard(
                        breakdowns = state.dayBookSummary.expenseBreakdowns,
                        totalOutCents = state.dayBookSummary.totalCashOutCents,
                        language = state.language,
                        strings = strings,
                    )
                }
            }

            DayBookSubTab.LEDGER -> {
                if (state.alertsSummary.overdueDeliveries.isNotEmpty() || state.alertsSummary.todayDeliveries.isNotEmpty()) {
                    item(key = "ledger_delivery_strip") {
                        DayBookDeliveryScheduleStrip(
                            overdueDeliveries = state.alertsSummary.overdueDeliveries,
                            todayDeliveries = state.alertsSummary.todayDeliveries,
                            dueSchedules = state.alertsSummary.dueOrderSchedules,
                            language = state.language,
                            strings = strings,
                            onAdvanceOrderStatus = onAdvanceOrderStatus,
                            onGenerateFromSchedule = onGenerateFromSchedule,
                            onOpenFullCalendar = onOpenOrdersCalendar,
                        )
                    }
                }
            }
        }

        if (selectedSubTab == DayBookSubTab.LEDGER || selectedSubTab == DayBookSubTab.EXPENSES) {
            item(key = "cashbook_add_row") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = strings.cashbookTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        )
                        Button(
                            onClick = { showAddEntry = !showAddEntry },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("ops_add_cash_entry_toggle"),
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.addCashEntryAction, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        DayBookLedgerFilter.entries.forEach { f ->
                            FilterChip(
                                selected = ledgerFilter == f,
                                onClick = { ledgerFilter = f },
                                label = { Text(strings.dayBookFilterLabel(f, state.language)) },
                                modifier = Modifier.testTag("daybook_filter_${f.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            item(key = "add_cash_entry_form") {
                AnimatedVisibility(visible = showAddEntry) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = extendedColors.inputWellBg,
                        border = BorderStroke(1.dp, extendedColors.cardBorder),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                CashbookEntryType.entries.forEach { t ->
                                    FilterChip(
                                        selected = entryType == t,
                                        onClick = {
                                            entryType = t
                                            entryCategory = if (t == CashbookEntryType.CASH_IN) {
                                                CashbookCategory.MANUAL_CASH_SALE
                                            } else {
                                                CashbookCategory.RENT_UTILITIES
                                            }
                                        },
                                        label = { Text(strings.entryTypeLabel(t, state.language)) },
                                        modifier = Modifier.testTag("ops_cash_type_${t.name.lowercase()}"),
                                    )
                                }
                            }
                            val catChoices = if (entryType == CashbookEntryType.CASH_IN) {
                                CashbookCategory.CASH_IN_OPTIONS
                            } else {
                                CashbookCategory.EXPENSE_OPTIONS
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                catChoices.forEach { cat ->
                                    FilterChip(
                                        selected = entryCategory == cat,
                                        onClick = { entryCategory = cat },
                                        label = { Text(strings.cashbookCategoryLabel(cat, state.language)) },
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                listOf("CASH", "BKASH", "NAGAD", "BANK").forEach { m ->
                                    FilterChip(
                                        selected = entryMethod == m,
                                        onClick = { entryMethod = m },
                                        label = { Text(m) },
                                    )
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = entryAmount,
                                    onValueChange = { entryAmount = it },
                                    label = { Text(strings.paymentAmountLabel) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    modifier = Modifier
                                        .weight(0.9f)
                                        .testTag("ops_cash_amount_input"),
                                )
                                OutlinedTextField(
                                    value = entryRef,
                                    onValueChange = { entryRef = it },
                                    label = { Text(strings.voucherRefLabel) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1.0f),
                                )
                            }
                            OutlinedTextField(
                                value = entryNote,
                                onValueChange = { entryNote = it },
                                label = { Text(strings.entryNoteLabel) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("ops_cash_note_input"),
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                OutlinedButton(
                                    onClick = { showAddEntry = false },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                ) { Text(strings.cancelAction) }
                                Spacer(modifier = Modifier.width(8.dp))
                                Button(
                                    onClick = {
                                        if (entryType == CashbookEntryType.CASH_IN && entryCategory == CashbookCategory.MANUAL_CASH_SALE) {
                                            onRecordManualCashSale(entryAmount, entryMethod, entryNote, entryRef)
                                        } else if (entryType == CashbookEntryType.CASH_OUT) {
                                            onRecordCategorizedExpense(entryCategory, entryAmount, entryMethod, entryNote, entryRef)
                                        } else {
                                            onAddCashbookEntry(entryType, entryCategory, entryAmount, entryNote)
                                        }
                                        entryAmount = ""
                                        entryRef = ""
                                        entryNote = ""
                                        showAddEntry = false
                                    },
                                    enabled = entryAmount.trim().isNotEmpty() &&
                                        (entryNote.trim().isNotEmpty() || entryCategory == CashbookCategory.MANUAL_CASH_SALE),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("ops_save_cash_entry_btn"),
                                ) { Text(strings.saveAction, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }

            if (filteredEntries.isEmpty()) {
                item(key = "empty_daybook_msg") {
                    Text(
                        text = strings.noDayBookEntriesMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.mutedLabel,
                    )
                }
            } else {
                items(filteredEntries, key = { "cash_${it.id}" }) { entry ->
                    val isCashIn = entry.entryType == CashbookEntryType.CASH_IN
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, extendedColors.cardBorder),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("daybook_entry_row_${entry.id}"),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = entry.note.ifBlank { strings.cashbookCategoryLabel(entry.category, state.language) },
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = buildString {
                                        append(strings.cashbookCategoryLabel(entry.category, state.language))
                                        append(" • ${entry.paymentMethod}")
                                        if (entry.referenceLabel.isNotBlank()) append(" • ${entry.referenceLabel}")
                                        append(" • ${dateFormat.format(Date(entry.entryTimestampMillis))}")
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extendedColors.mutedLabel,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = (if (isCashIn) "+" else "-") + formatLocalizedCurrency(entry.amountCents, state.language),
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontFamily = NumericMonoFontFamily,
                                        fontWeight = FontWeight.ExtraBold,
                                    ),
                                    color = if (isCashIn) extendedColors.badgePositiveText else extendedColors.badgeDueText,
                                )
                                if (entry.linkedEntityType != "SALARY_PAYMENT" && entry.linkedEntityType != "COMPANY_PAYMENT") {
                                    IconButton(
                                        onClick = { onDeleteCashbookEntry(entry.id) },
                                        modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.DeleteOutline,
                                            contentDescription = strings.deleteAction,
                                            tint = extendedColors.mutedLabel,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CashMetricColumn(
    label: String,
    value: String,
    valueColor: Color,
) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color.White.copy(alpha = 0.78f),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = NumericMonoFontFamily,
                fontWeight = FontWeight.Bold,
            ),
            color = valueColor,
        )
    }
}

@Composable
private fun FinancialMetricCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = extendedColors.mutedLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = NumericMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                ),
            )
        }
    }
}
