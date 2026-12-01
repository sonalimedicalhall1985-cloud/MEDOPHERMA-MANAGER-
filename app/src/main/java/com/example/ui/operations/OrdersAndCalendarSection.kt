package com.example.ui.operations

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
import androidx.compose.material.icons.rounded.AddShoppingCart
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.Company
import com.example.domain.DeliveryStatus
import com.example.domain.OperationsCalculator
import com.example.domain.OrderSchedule
import com.example.domain.OrderScheduleType
import com.example.domain.PurchaseOrder
import com.example.ui.billing.formatLocalizedCurrency
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.billing.localizeDigits
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun OrdersAndCalendarSection(
    state: OperationsUiState,
    strings: OperationsStrings,
    onCreateOrder: (
        company: Company,
        medicineName: String,
        qty: String,
        rate: String,
        leadDays: String,
        scheduleType: OrderScheduleType,
        notes: String,
    ) -> Unit,
    onAdvanceOrderStatus: (PurchaseOrder) -> Unit,
    onSaveSchedule: (
        company: Company,
        title: String,
        scheduleType: OrderScheduleType,
        dayOfMonth: String,
        leadDays: String,
        medicineName: String,
        qty: String,
        rate: String,
    ) -> Unit,
    onGenerateFromSchedule: (Long) -> Unit,
    onToggleScheduleActive: (OrderSchedule) -> Unit,
) {
    val extendedColors = LocalSonaliColors.current
    var showCreatePo by remember { mutableStateOf(false) }
    var showAddSchedule by remember { mutableStateOf(false) }

    val companies = state.companies
    var selectedCompanyId by remember(companies) {
        mutableStateOf(companies.firstOrNull()?.id ?: 0L)
    }
    val selectedCompany = companies.firstOrNull { it.id == selectedCompanyId } ?: companies.firstOrNull()

    var poItemName by remember { mutableStateOf("") }
    var poQty by remember { mutableStateOf("50") }
    var poRate by remember { mutableStateOf("2.00") }
    var poLeadDays by remember { mutableStateOf("2") }
    var poScheduleType by remember { mutableStateOf(OrderScheduleType.ONE_TIME) }
    var poNotes by remember { mutableStateOf("") }

    var schedTitle by remember { mutableStateOf("") }
    var schedType by remember { mutableStateOf(OrderScheduleType.MONTHLY) }
    var schedDayOfMonth by remember { mutableStateOf("1") }
    var schedLeadDays by remember { mutableStateOf("2") }
    var schedItemName by remember { mutableStateOf("") }
    var schedQty by remember { mutableStateOf("100") }
    var schedRate by remember { mutableStateOf("2.00") }

    val (todayStart, todayEnd) = remember { OperationsCalculator.dayRangeMillis(System.currentTimeMillis()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ops_orders_section"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "orders_actions_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Button(
                    onClick = { showCreatePo = !showCreatePo; showAddSchedule = false },
                    enabled = selectedCompany != null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ops_create_po_toggle"),
                ) {
                    Icon(Icons.Rounded.AddShoppingCart, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.createPoAction, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
                OutlinedButton(
                    onClick = { showAddSchedule = !showAddSchedule; showCreatePo = false },
                    enabled = selectedCompany != null,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ops_add_schedule_toggle"),
                ) {
                    Icon(Icons.Rounded.Repeat, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.addScheduleAction, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        item(key = "create_po_form") {
            AnimatedVisibility(visible = showCreatePo && selectedCompany != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extendedColors.inputWellBg,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            companies.forEach { comp ->
                                FilterChip(
                                    selected = selectedCompany?.id == comp.id,
                                    onClick = { selectedCompanyId = comp.id },
                                    label = { Text(comp.shortCode.ifBlank { comp.name }) },
                                )
                            }
                        }
                        OutlinedTextField(
                            value = poItemName,
                            onValueChange = { poItemName = it },
                            label = { Text(strings.medicineItemLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ops_po_item_input"),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = poQty,
                                onValueChange = { poQty = it.filter(Char::isDigit) },
                                label = { Text(strings.quantityLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ops_po_qty_input"),
                            )
                            OutlinedTextField(
                                value = poRate,
                                onValueChange = { poRate = it },
                                label = { Text(strings.unitPurchasePriceLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ops_po_rate_input"),
                            )
                            OutlinedTextField(
                                value = poLeadDays,
                                onValueChange = { poLeadDays = it.filter(Char::isDigit) },
                                label = { Text(strings.expectedLeadDaysLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(0.9f),
                            )
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            OrderScheduleType.entries.forEach { sType ->
                                FilterChip(
                                    selected = poScheduleType == sType,
                                    onClick = { poScheduleType = sType },
                                    label = { Text(strings.scheduleTypeLabel(sType, state.language)) },
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            OutlinedButton(
                                onClick = { showCreatePo = false },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) { Text(strings.cancelAction) }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    selectedCompany?.let { comp ->
                                        onCreateOrder(comp, poItemName, poQty, poRate, poLeadDays, poScheduleType, poNotes)
                                    }
                                    poItemName = ""
                                    poNotes = ""
                                    showCreatePo = false
                                },
                                enabled = poItemName.trim().isNotEmpty(),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_save_po_btn"),
                            ) { Text(strings.saveAction, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }

        item(key = "add_schedule_form") {
            AnimatedVisibility(visible = showAddSchedule && selectedCompany != null) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extendedColors.tabletPalette.containerBg,
                    border = BorderStroke(1.dp, extendedColors.tabletPalette.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            listOf(OrderScheduleType.DAILY, OrderScheduleType.MONTHLY).forEach { t ->
                                FilterChip(
                                    selected = schedType == t,
                                    onClick = { schedType = t },
                                    label = { Text(strings.scheduleTypeLabel(t, state.language)) },
                                )
                            }
                        }
                        OutlinedTextField(
                            value = schedTitle,
                            onValueChange = { schedTitle = it },
                            label = { Text(strings.jobTitleLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ops_schedule_title_input"),
                        )
                        OutlinedTextField(
                            value = schedItemName,
                            onValueChange = { schedItemName = it },
                            label = { Text(strings.medicineItemLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ops_schedule_item_input"),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = schedQty,
                                onValueChange = { schedQty = it.filter(Char::isDigit) },
                                label = { Text(strings.quantityLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = schedRate,
                                onValueChange = { schedRate = it },
                                label = { Text(strings.unitPurchasePriceLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(1f),
                            )
                            if (schedType == OrderScheduleType.MONTHLY) {
                                OutlinedTextField(
                                    value = schedDayOfMonth,
                                    onValueChange = { schedDayOfMonth = it.filter(Char::isDigit) },
                                    label = { Text(strings.scheduleDayOfMonthLabel) },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            OutlinedButton(
                                onClick = { showAddSchedule = false },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) { Text(strings.cancelAction) }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    selectedCompany?.let { comp ->
                                        onSaveSchedule(
                                            comp,
                                            schedTitle,
                                            schedType,
                                            schedDayOfMonth,
                                            schedLeadDays,
                                            schedItemName,
                                            schedQty,
                                            schedRate,
                                        )
                                    }
                                    schedTitle = ""
                                    schedItemName = ""
                                    showAddSchedule = false
                                },
                                enabled = schedItemName.trim().isNotEmpty(),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_save_schedule_btn"),
                            ) { Text(strings.saveAction, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }

        // Delivery Calendar & Tracking Header
        item(key = "delivery_calendar_header") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.CalendarMonth, contentDescription = null, tint = extendedColors.priceHighlight)
                Text(
                    text = "${strings.deliveryCalendarTitle} (${formatLocalizedInt(state.purchaseOrders.size, state.language)})",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                )
            }
        }

        if (state.purchaseOrders.isEmpty()) {
            item(key = "no_orders") {
                Text(strings.noOrdersMessage, style = MaterialTheme.typography.bodySmall, color = extendedColors.mutedLabel)
            }
        } else {
            items(state.purchaseOrders, key = { "po_${it.id}" }) { po ->
                val expected = po.expectedDeliveryDateMillis
                val isOverdue = expected != null &&
                    expected < todayStart &&
                    po.deliveryStatus != DeliveryStatus.DELIVERED &&
                    po.deliveryStatus != DeliveryStatus.CANCELLED
                val isToday = expected != null &&
                    expected in todayStart..todayEnd &&
                    po.deliveryStatus != DeliveryStatus.DELIVERED &&
                    po.deliveryStatus != DeliveryStatus.CANCELLED

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(
                        1.dp,
                        when {
                            isOverdue -> extendedColors.badgeDueText.copy(alpha = 0.5f)
                            isToday -> extendedColors.warningAccent.copy(alpha = 0.5f)
                            else -> extendedColors.cardBorder
                        },
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ops_po_card_${po.id}"),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${po.orderNumber} • ${po.companyName}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                val expectedFmt = expected?.let {
                                    localizeDigits(SimpleDateFormat("dd MMM yyyy", Locale.US).format(Date(it)), state.language)
                                } ?: "-"
                                Text(
                                    text = "${strings.scheduleTypeLabel(po.scheduleType, state.language)} • ETA: $expectedFmt",
                                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericMonoFontFamily),
                                    color = extendedColors.mutedLabel,
                                )
                            }
                            Text(
                                text = formatLocalizedCurrency(po.totalAmountCents, state.language),
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = NumericMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = extendedColors.priceHighlight,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = extendedColors.pillBackground,
                                ) {
                                    Text(
                                        text = strings.deliveryStatusLabel(po.deliveryStatus, state.language),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    )
                                }
                                if (isOverdue) {
                                    Surface(shape = RoundedCornerShape(50), color = extendedColors.badgeDueBg) {
                                        Text(
                                            text = strings.overdueAlertBadge,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = extendedColors.badgeDueText,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                } else if (isToday) {
                                    Surface(shape = RoundedCornerShape(50), color = extendedColors.capsulePalette.containerBg) {
                                        Text(
                                            text = strings.dueTodayAlertBadge,
                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                            color = extendedColors.warningAccent,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        )
                                    }
                                }
                            }
                            if (po.deliveryStatus != DeliveryStatus.DELIVERED && po.deliveryStatus != DeliveryStatus.CANCELLED) {
                                OutlinedButton(
                                    onClick = { onAdvanceOrderStatus(po) },
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("ops_advance_po_${po.id}"),
                                ) {
                                    Icon(Icons.Rounded.LocalShipping, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.advanceStatusAction, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily & Monthly Schedules
        item(key = "schedules_header") {
            Text(
                text = "${strings.recurringSchedulesTitle} (${formatLocalizedInt(state.orderSchedules.size, state.language)})",
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        if (state.orderSchedules.isEmpty()) {
            item(key = "no_schedules") {
                Text(strings.noSchedulesMessage, style = MaterialTheme.typography.bodySmall, color = extendedColors.mutedLabel)
            }
        } else {
            items(state.orderSchedules, key = { "sched_${it.id}" }) { schedule ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = extendedColors.inputWellBg,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${schedule.title} • ${schedule.companyName}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "${strings.scheduleTypeLabel(schedule.scheduleType, state.language)} • ${formatLocalizedCurrency(schedule.estimatedTotalCents, state.language)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericMonoFontFamily),
                                color = extendedColors.mutedLabel,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Switch(
                                checked = schedule.isActive,
                                onCheckedChange = { onToggleScheduleActive(schedule) },
                            )
                            Button(
                                onClick = { onGenerateFromSchedule(schedule.id) },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_generate_schedule_${schedule.id}"),
                            ) {
                                Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(strings.generatePoNowAction, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}
