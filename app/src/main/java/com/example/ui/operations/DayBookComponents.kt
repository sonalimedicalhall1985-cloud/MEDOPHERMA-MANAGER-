package com.example.ui.operations

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AppLanguage
import com.example.domain.CashbookCategory
import com.example.domain.DayBookSummary
import com.example.domain.ExpenseCategoryBreakdown
import com.example.domain.OrderSchedule
import com.example.domain.PurchaseOrder
import com.example.domain.SalaryPaymentType
import com.example.domain.StaffMember
import com.example.ui.billing.formatLocalizedCurrency
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class DayBookQuickEntryMode {
    CASH_SALE,
    EXPENSE,
    SALARY,
}

private val DayBookPaymentMethods = listOf("CASH", "BKASH", "NAGAD", "BANK")

@Composable
fun HomeDayBookSummaryCard(
    summary: DayBookSummary,
    language: AppLanguage,
    onOpenDayBook: () -> Unit,
    onQuickEntry: (DayBookQuickEntryMode) -> Unit,
    onOpenDeliverySchedule: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val strings = operationsStringsFor(language)
    val totalPendingDeliveries = summary.overdueDeliveriesCount + summary.todayDeliveriesCount

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        tonalElevation = 1.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_daybook_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = strings.dayBookTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = extendedColors.inputWellBg,
                        border = BorderStroke(1.dp, extendedColors.cardBorder),
                    ) {
                        Text(
                            text = strings.posExcludedBadge,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = extendedColors.mutedLabel,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        )
                    }
                }
                TextButton(
                    onClick = onOpenDayBook,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("home_daybook_open_btn"),
                ) {
                    Text(
                        text = strings.openDayBookAction,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extendedColors.headerPrimaryBg,
                contentColor = Color.White,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = strings.closingBalanceLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.8f),
                        )
                        Text(
                            text = formatLocalizedCurrency(summary.closingBalanceCents, language),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = Color.White,
                            modifier = Modifier.testTag("home_daybook_closing_balance"),
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = strings.reportPeriodLabel(summary.period, language),
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFFA7F3D0),
                        )
                        Text(
                            text = "+${formatLocalizedCurrency(summary.totalCashInCents, language)} / -${formatLocalizedCurrency(summary.totalCashOutCents, language)}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericMonoFontFamily),
                            color = Color.White.copy(alpha = 0.88f),
                        )
                    }
                }
            }

            // 2x2 Day-Book Core Pillars
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DayBookMiniTile(
                    label = strings.manualCashSalesMetric,
                    value = formatLocalizedCurrency(summary.manualCashSalesCents, language),
                    accentColor = extendedColors.badgePositiveText,
                    modifier = Modifier.weight(1f),
                    testTag = "home_daybook_cash_sales_metric",
                )
                DayBookMiniTile(
                    label = strings.deliveriesDueLabel,
                    value = if (summary.overdueDeliveriesCount > 0) {
                        "${formatLocalizedInt(totalPendingDeliveries, language)} (${formatLocalizedInt(summary.overdueDeliveriesCount, language)}!)"
                    } else {
                        formatLocalizedInt(totalPendingDeliveries, language)
                    },
                    accentColor = if (summary.overdueDeliveriesCount > 0) extendedColors.badgeDueText else MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1f)
                        .clickable(onClick = onOpenDeliverySchedule),
                    testTag = "home_daybook_deliveries_metric",
                )
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DayBookMiniTile(
                    label = strings.staffSalaryMetric,
                    value = formatLocalizedCurrency(summary.staffSalaryPaidCents, language),
                    accentColor = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.weight(1f),
                    testTag = "home_daybook_salary_metric",
                )
                DayBookMiniTile(
                    label = strings.operatingExpenseMetric,
                    value = formatLocalizedCurrency(summary.shopExpensesCents, language),
                    accentColor = extendedColors.badgeDueText,
                    modifier = Modifier.weight(1f),
                    testTag = "home_daybook_expense_metric",
                )
            }

            // Quick 1-tap Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { onQuickEntry(DayBookQuickEntryMode.CASH_SALE) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extendedColors.brightAddBg,
                        contentColor = extendedColors.brightAddText,
                    ),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("home_daybook_add_cash_sale_btn"),
                ) {
                    Text(
                        text = strings.quickCashSaleAction,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = { onQuickEntry(DayBookQuickEntryMode.EXPENSE) },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("home_daybook_add_expense_btn"),
                ) {
                    Text(
                        text = strings.quickExpenseAction,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                OutlinedButton(
                    onClick = { onQuickEntry(DayBookQuickEntryMode.SALARY) },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("home_daybook_pay_salary_btn"),
                ) {
                    Text(
                        text = strings.quickSalaryAction,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun DayBookMiniTile(
    label: String,
    value: String,
    accentColor: Color,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = extendedColors.inputWellBg,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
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
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag(testTag),
            )
        }
    }
}

@Composable
fun ExpenseBreakdownCard(
    breakdowns: List<ExpenseCategoryBreakdown>,
    totalOutCents: Long,
    language: AppLanguage,
    strings: OperationsStrings,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val palette = listOf(
        Color(0xFF0E7490),
        Color(0xFF059669),
        Color(0xFFD97706),
        Color(0xFFDC2626),
        Color(0xFF4F46E5),
        Color(0xFF0F766E),
        Color(0xFF64748B),
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("daybook_expense_breakdown_card"),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.expenseBreakdownTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                )
                Text(
                    text = formatLocalizedCurrency(totalOutCents, language),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = NumericMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                    ),
                    color = extendedColors.badgeDueText,
                )
            }

            if (breakdowns.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50))
                        .background(extendedColors.inputWellBg),
                ) {
                    breakdowns.forEachIndexed { idx, item ->
                        if (item.shareFraction > 0.01f) {
                            Box(
                                modifier = Modifier
                                    .weight(item.shareFraction.coerceAtLeast(0.02f))
                                    .height(10.dp)
                                    .background(palette[idx % palette.size]),
                            )
                        }
                    }
                }

                breakdowns.forEachIndexed { idx, item ->
                    val pct = (item.shareFraction * 100f).toInt().coerceIn(0, 100)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(palette[idx % palette.size]),
                            )
                            Text(
                                text = "${strings.cashbookCategoryLabel(item.category, language)} (${formatLocalizedInt(item.entryCount, language)})",
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Text(
                            text = "${pct}% • ${formatLocalizedCurrency(item.totalCents, language)}",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DayBookDeliveryScheduleStrip(
    overdueDeliveries: List<PurchaseOrder>,
    todayDeliveries: List<PurchaseOrder>,
    dueSchedules: List<OrderSchedule>,
    language: AppLanguage,
    strings: OperationsStrings,
    onAdvanceOrderStatus: (PurchaseOrder) -> Unit,
    onGenerateFromSchedule: (Long) -> Unit,
    onOpenFullCalendar: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val dateFmt = remember { SimpleDateFormat("dd MMM", Locale.US) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("daybook_delivery_schedule_strip"),
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalShipping,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = strings.deliveryScheduleStripTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                TextButton(
                    onClick = onOpenFullCalendar,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("daybook_open_full_calendar_btn"),
                ) {
                    Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.openFullCalendarAction, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            if (overdueDeliveries.isEmpty() && todayDeliveries.isEmpty() && dueSchedules.isEmpty()) {
                Text(
                    text = strings.noDeliveriesTodayMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.mutedLabel,
                )
            } else {
                overdueDeliveries.forEach { po ->
                    DeliveryRowItem(
                        title = "${po.companyName} • ${po.orderNumber}",
                        badgeText = strings.overdueAlertBadge,
                        badgeBg = extendedColors.badgeDueBg,
                        badgeTextColor = extendedColors.badgeDueText,
                        subtitle = po.expectedDeliveryDateMillis?.let { dateFmt.format(Date(it)) }.orEmpty() +
                            " • ${formatLocalizedCurrency(po.totalAmountCents, language)}",
                        actionLabel = strings.advanceStatusAction,
                        onAction = { onAdvanceOrderStatus(po) },
                    )
                }
                todayDeliveries.forEach { po ->
                    DeliveryRowItem(
                        title = "${po.companyName} • ${po.orderNumber}",
                        badgeText = strings.dueTodayAlertBadge,
                        badgeBg = extendedColors.badgePositiveBg,
                        badgeTextColor = extendedColors.badgePositiveText,
                        subtitle = "${strings.deliveryStatusLabel(po.deliveryStatus, language)} • ${formatLocalizedCurrency(po.totalAmountCents, language)}",
                        actionLabel = strings.advanceStatusAction,
                        onAction = { onAdvanceOrderStatus(po) },
                    )
                }
                dueSchedules.forEach { sched ->
                    DeliveryRowItem(
                        title = "${sched.companyName} • ${sched.title}",
                        badgeText = strings.scheduleTypeLabel(sched.scheduleType, language),
                        badgeBg = extendedColors.tabletPalette.containerBg,
                        badgeTextColor = MaterialTheme.colorScheme.primary,
                        subtitle = formatLocalizedCurrency(sched.estimatedTotalCents, language),
                        actionLabel = strings.generatePoNowAction,
                        onAction = { onGenerateFromSchedule(sched.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun DeliveryRowItem(
    title: String,
    badgeText: String,
    badgeBg: Color,
    badgeTextColor: Color,
    subtitle: String,
    actionLabel: String,
    onAction: () -> Unit,
) {
    val extendedColors = LocalSonaliColors.current
    HorizontalDivider(color = extendedColors.cardBorder)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false),
                )
                Surface(shape = RoundedCornerShape(50), color = badgeBg) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = badgeTextColor,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                    )
                }
            }
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericMonoFontFamily),
                color = extendedColors.mutedLabel,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        OutlinedButton(
            onClick = onAction,
            shape = RoundedCornerShape(10.dp),
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
        ) {
            Text(actionLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DayBookQuickEntryBottomSheet(
    initialMode: DayBookQuickEntryMode,
    staffMembers: List<StaffMember>,
    selectedSalaryMonth: String,
    language: AppLanguage,
    onSaveManualCashSale: (amountText: String, method: String, note: String, ref: String) -> Unit,
    onSaveCategorizedExpense: (category: CashbookCategory, amountText: String, method: String, note: String, ref: String) -> Unit,
    onSaveSalaryPayment: (staff: StaffMember, type: SalaryPaymentType, amountText: String, method: String, note: String) -> Unit,
    onQuickAddStaff: (name: String, role: String, phone: String, monthlySalaryText: String) -> Unit,
    onDismiss: () -> Unit,
) {
    val strings = operationsStringsFor(language)
    val extendedColors = LocalSonaliColors.current

    var mode by remember(initialMode) { mutableStateOf(initialMode) }
    var amountText by remember { mutableStateOf("") }
    var noteText by remember { mutableStateOf("") }
    var refText by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("CASH") }
    var selectedExpenseCategory by remember { mutableStateOf(CashbookCategory.RENT_UTILITIES) }
    var selectedStaffId by remember(staffMembers) {
        mutableStateOf(staffMembers.firstOrNull { it.isActive }?.id ?: staffMembers.firstOrNull()?.id)
    }
    var salaryPaymentType by remember { mutableStateOf(SalaryPaymentType.MONTHLY_SALARY) }
    var showInlineStaffAdd by remember { mutableStateOf(false) }
    var newStaffName by remember { mutableStateOf("") }
    var newStaffSalary by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp)
                .testTag("daybook_quick_entry_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = strings.dayBookTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = extendedColors.inputWellBg,
                border = BorderStroke(1.dp, extendedColors.cardBorder),
            ) {
                Text(
                    text = strings.posExcludedBadge,
                    style = MaterialTheme.typography.labelSmall,
                    color = extendedColors.mutedLabel,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                )
            }

            // Mode Tabs
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = mode == DayBookQuickEntryMode.CASH_SALE,
                    onClick = { mode = DayBookQuickEntryMode.CASH_SALE },
                    leadingIcon = { Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(strings.manualCashSalesMetric) },
                    modifier = Modifier.testTag("daybook_sheet_mode_cash_sale"),
                )
                FilterChip(
                    selected = mode == DayBookQuickEntryMode.EXPENSE,
                    onClick = { mode = DayBookQuickEntryMode.EXPENSE },
                    leadingIcon = { Icon(Icons.AutoMirrored.Rounded.ReceiptLong, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(strings.operatingExpenseMetric) },
                    modifier = Modifier.testTag("daybook_sheet_mode_expense"),
                )
                FilterChip(
                    selected = mode == DayBookQuickEntryMode.SALARY,
                    onClick = { mode = DayBookQuickEntryMode.SALARY },
                    leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null, modifier = Modifier.size(16.dp)) },
                    label = { Text(strings.staffSalaryMetric) },
                    modifier = Modifier.testTag("daybook_sheet_mode_salary"),
                )
            }

            // Category / Staff Picker depending on mode
            when (mode) {
                DayBookQuickEntryMode.CASH_SALE -> Unit

                DayBookQuickEntryMode.EXPENSE -> {
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        CashbookCategory.EXPENSE_OPTIONS.forEach { cat ->
                            FilterChip(
                                selected = selectedExpenseCategory == cat,
                                onClick = { selectedExpenseCategory = cat },
                                label = { Text(strings.cashbookCategoryLabel(cat, language)) },
                                modifier = Modifier.testTag("daybook_expense_cat_${cat.name.lowercase()}"),
                            )
                        }
                    }
                }

                DayBookQuickEntryMode.SALARY -> {
                    val activeStaff = staffMembers.filter { it.isActive }
                    if (activeStaff.isEmpty() || showInlineStaffAdd) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = extendedColors.inputWellBg,
                            border = BorderStroke(1.dp, extendedColors.cardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(strings.addStaffAction, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedTextField(
                                        value = newStaffName,
                                        onValueChange = { newStaffName = it },
                                        label = { Text(strings.staffNameLabel) },
                                        singleLine = true,
                                        modifier = Modifier.weight(1.2f).testTag("daybook_quick_staff_name_input"),
                                    )
                                    OutlinedTextField(
                                        value = newStaffSalary,
                                        onValueChange = { newStaffSalary = it },
                                        label = { Text(strings.monthlySalaryLabel) },
                                        singleLine = true,
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                        modifier = Modifier.weight(0.9f).testTag("daybook_quick_staff_salary_input"),
                                    )
                                }
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                    if (activeStaff.isNotEmpty()) {
                                        TextButton(onClick = { showInlineStaffAdd = false }) { Text(strings.cancelAction) }
                                    }
                                    Button(
                                        onClick = {
                                            onQuickAddStaff(newStaffName, "Counter Staff", "", newStaffSalary)
                                            newStaffName = ""
                                            newStaffSalary = ""
                                            showInlineStaffAdd = false
                                        },
                                        enabled = newStaffName.trim().isNotEmpty(),
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp).testTag("daybook_quick_staff_save_btn"),
                                    ) {
                                        Text(strings.saveAction)
                                    }
                                }
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            activeStaff.forEach { st ->
                                FilterChip(
                                    selected = selectedStaffId == st.id,
                                    onClick = { selectedStaffId = st.id },
                                    label = { Text(st.name) },
                                    modifier = Modifier.testTag("daybook_salary_staff_chip_${st.id}"),
                                )
                            }
                            FilterChip(
                                selected = false,
                                onClick = { showInlineStaffAdd = true },
                                leadingIcon = { Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text(strings.addStaffAction) },
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SalaryPaymentType.entries.forEach { t ->
                            FilterChip(
                                selected = salaryPaymentType == t,
                                onClick = { salaryPaymentType = t },
                                label = { Text(strings.salaryPaymentTypeLabel(t, language)) },
                                modifier = Modifier.testTag("daybook_salary_type_${t.name.lowercase()}"),
                            )
                        }
                    }
                }
            }

            // Payment Method Chips
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                DayBookPaymentMethods.forEach { method ->
                    FilterChip(
                        selected = paymentMethod == method,
                        onClick = { paymentMethod = method },
                        label = { Text(method) },
                        modifier = Modifier.testTag("daybook_method_${method.lowercase()}"),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text(strings.paymentAmountLabel) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier
                        .weight(0.9f)
                        .testTag("daybook_sheet_amount_input"),
                )
                OutlinedTextField(
                    value = refText,
                    onValueChange = { refText = it },
                    label = { Text(strings.voucherRefLabel) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1.1f)
                        .testTag("daybook_sheet_ref_input"),
                )
            }

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it },
                label = {
                    Text(
                        if (mode == DayBookQuickEntryMode.EXPENSE) strings.entryNoteLabel else strings.jobNotesLabel,
                    )
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("daybook_sheet_note_input"),
            )

            val selectedStaff = staffMembers.firstOrNull { it.id == selectedStaffId }
            val canSubmit = when (mode) {
                DayBookQuickEntryMode.CASH_SALE -> amountText.trim().isNotEmpty()
                DayBookQuickEntryMode.EXPENSE -> amountText.trim().isNotEmpty() && noteText.trim().isNotEmpty()
                DayBookQuickEntryMode.SALARY -> selectedStaff != null && amountText.trim().isNotEmpty()
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 18.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                ) { Text(strings.cancelAction) }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        when (mode) {
                            DayBookQuickEntryMode.CASH_SALE ->
                                onSaveManualCashSale(amountText, paymentMethod, noteText, refText)
                            DayBookQuickEntryMode.EXPENSE ->
                                onSaveCategorizedExpense(selectedExpenseCategory, amountText, paymentMethod, noteText, refText)
                            DayBookQuickEntryMode.SALARY -> {
                                if (selectedStaff != null) {
                                    onSaveSalaryPayment(selectedStaff, salaryPaymentType, amountText, paymentMethod, noteText)
                                }
                            }
                        }
                        onDismiss()
                    },
                    enabled = canSubmit,
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("daybook_sheet_save_btn"),
                ) { Text(strings.saveAction, fontWeight = FontWeight.Bold) }
            }
        }
    }
}
