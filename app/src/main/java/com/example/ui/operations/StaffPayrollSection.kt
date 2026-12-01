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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import com.example.domain.BillingCalculator
import com.example.domain.SalaryPaymentType
import com.example.domain.StaffMember
import com.example.domain.StaffPayrollSummary
import com.example.ui.billing.formatLocalizedCurrency
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun StaffPayrollPanel(
    state: OperationsUiState,
    strings: OperationsStrings,
    onSelectSalaryMonth: (String) -> Unit,
    onSaveStaffMember: (name: String, role: String, phone: String, monthlySalaryText: String) -> Unit,
    onToggleStaffActive: (StaffMember) -> Unit,
    onRecordSalaryPayment: (staff: StaffMember, type: SalaryPaymentType, amountText: String, method: String, note: String) -> Unit,
    onDeleteSalaryPayment: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val dateFmt = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }
    var showAddStaff by remember { mutableStateOf(false) }
    var staffName by remember { mutableStateOf("") }
    var staffRole by remember { mutableStateOf("") }
    var staffPhone by remember { mutableStateOf("") }
    var staffMonthlySalary by remember { mutableStateOf("") }

    var activePayStaffId by remember { mutableStateOf<Long?>(null) }
    var payType by remember { mutableStateOf(SalaryPaymentType.MONTHLY_SALARY) }
    var payMethod by remember { mutableStateOf("CASH") }
    var payAmount by remember { mutableStateOf("") }
    var payNote by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("ops_staff_payroll_panel"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // Month Switcher + Summary Strip
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extendedColors.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.Badge, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text(
                            text = "${strings.salaryMonthLabel}: ${state.selectedSalaryMonth}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onSelectSalaryMonth(shiftYearMonth(state.selectedSalaryMonth, -1)) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous Month")
                        }
                        IconButton(
                            onClick = { onSelectSalaryMonth(shiftYearMonth(state.selectedSalaryMonth, 1)) },
                            modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp),
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next Month")
                        }
                    }
                }

                val d = state.dayBookSummary
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    PayrollStatCol(
                        label = strings.salaryBudgetLabel,
                        value = formatLocalizedCurrency(d.monthSalaryBudgetCents, state.language),
                        valueColor = MaterialTheme.colorScheme.onSurface,
                    )
                    PayrollStatCol(
                        label = strings.salaryPaidLabel,
                        value = formatLocalizedCurrency(d.monthSalaryPaidCents, state.language),
                        valueColor = extendedColors.badgePositiveText,
                    )
                    PayrollStatCol(
                        label = strings.salaryRemainingLabel,
                        value = formatLocalizedCurrency(d.monthSalaryRemainingCents, state.language),
                        valueColor = if (d.monthSalaryRemainingCents > 0L) extendedColors.badgeDueText else extendedColors.badgePositiveText,
                    )
                }
            }
        }

        // Add Staff Row + Form
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = strings.staffSalaryMetric,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
            )
            Button(
                onClick = { showAddStaff = !showAddStaff },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("ops_add_staff_toggle"),
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(strings.addStaffAction, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }

        AnimatedVisibility(visible = showAddStaff) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = extendedColors.inputWellBg,
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = staffName,
                            onValueChange = { staffName = it },
                            label = { Text(strings.staffNameLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1.2f).testTag("ops_staff_name_input"),
                        )
                        OutlinedTextField(
                            value = staffMonthlySalary,
                            onValueChange = { staffMonthlySalary = it },
                            label = { Text(strings.monthlySalaryLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1f).testTag("ops_staff_salary_input"),
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = staffRole,
                            onValueChange = { staffRole = it },
                            label = { Text(strings.staffRoleLabel) },
                            singleLine = true,
                            modifier = Modifier.weight(1f).testTag("ops_staff_role_input"),
                        )
                        OutlinedTextField(
                            value = staffPhone,
                            onValueChange = { staffPhone = it },
                            label = { Text(strings.staffPhoneLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            modifier = Modifier.weight(1f).testTag("ops_staff_phone_input"),
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OutlinedButton(
                            onClick = { showAddStaff = false },
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        ) { Text(strings.cancelAction) }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onSaveStaffMember(staffName, staffRole, staffPhone, staffMonthlySalary)
                                staffName = ""
                                staffRole = ""
                                staffPhone = ""
                                staffMonthlySalary = ""
                                showAddStaff = false
                            },
                            enabled = staffName.trim().isNotEmpty(),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("ops_save_staff_btn"),
                        ) { Text(strings.saveAction, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }

        if (state.staffPayrolls.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = strings.noStaffMembersMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.mutedLabel,
                    modifier = Modifier.padding(14.dp),
                )
            }
        } else {
            state.staffPayrolls.forEach { payroll ->
                StaffPayrollCard(
                    payroll = payroll,
                    state = state,
                    strings = strings,
                    isPayExpanded = activePayStaffId == payroll.staff.id,
                    payType = payType,
                    payMethod = payMethod,
                    payAmount = payAmount,
                    payNote = payNote,
                    onToggleExpandPay = {
                        if (activePayStaffId == payroll.staff.id) {
                            activePayStaffId = null
                        } else {
                            activePayStaffId = payroll.staff.id
                            payType = SalaryPaymentType.MONTHLY_SALARY
                            payMethod = "CASH"
                            payAmount = if (payroll.remainingMonthlySalaryCents > 0L) {
                                BillingCalculator.formatAmountPlain(payroll.remainingMonthlySalaryCents)
                            } else {
                                ""
                            }
                            payNote = ""
                        }
                    },
                    onPayTypeChange = { payType = it },
                    onPayMethodChange = { payMethod = it },
                    onPayAmountChange = { payAmount = it },
                    onPayNoteChange = { payNote = it },
                    onConfirmPay = {
                        onRecordSalaryPayment(payroll.staff, payType, payAmount, payMethod, payNote)
                        activePayStaffId = null
                        payAmount = ""
                        payNote = ""
                    },
                    onToggleActive = { onToggleStaffActive(payroll.staff) },
                )
            }
        }

        // Salary History For Selected Month
        val monthPayments = state.salaryPayments.filter { it.salaryMonth == state.selectedSalaryMonth }
        Text(
            text = "${strings.staffSalaryMetric} (${state.selectedSalaryMonth})",
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
        )
        if (monthPayments.isEmpty()) {
            Text(
                text = strings.noSalaryPaymentsMessage,
                style = MaterialTheme.typography.bodySmall,
                color = extendedColors.mutedLabel,
            )
        } else {
            monthPayments.forEach { payment ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("salary_payment_card_${payment.id}"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "${payment.staffName} • ${strings.salaryPaymentTypeLabel(payment.paymentType, state.language)}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "${payment.paymentMethod} • ${dateFmt.format(Date(payment.paidAtMillis))}" +
                                    if (payment.note.isNotBlank()) " • ${payment.note}" else "",
                                style = MaterialTheme.typography.labelSmall,
                                color = extendedColors.mutedLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "-${formatLocalizedCurrency(payment.amountCents, state.language)}",
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontFamily = NumericMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = extendedColors.badgeDueText,
                            )
                            IconButton(
                                onClick = { onDeleteSalaryPayment(payment.id) },
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .testTag("delete_salary_payment_${payment.id}"),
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

@Composable
private fun StaffPayrollCard(
    payroll: StaffPayrollSummary,
    state: OperationsUiState,
    strings: OperationsStrings,
    isPayExpanded: Boolean,
    payType: SalaryPaymentType,
    payMethod: String,
    payAmount: String,
    payNote: String,
    onToggleExpandPay: () -> Unit,
    onPayTypeChange: (SalaryPaymentType) -> Unit,
    onPayMethodChange: (String) -> Unit,
    onPayAmountChange: (String) -> Unit,
    onPayNoteChange: (String) -> Unit,
    onConfirmPay: () -> Unit,
    onToggleActive: () -> Unit,
) {
    val extendedColors = LocalSonaliColors.current
    val staff = payroll.staff
    val progress = if (staff.monthlySalaryCents > 0L) {
        ((payroll.paidMonthlyCents + payroll.paidAdvanceCents).toFloat() / staff.monthlySalaryCents.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("staff_payroll_card_${staff.id}"),
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = staff.name,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        )
                        if (!staff.isActive) {
                            Surface(shape = RoundedCornerShape(50), color = extendedColors.inputWellBg) {
                                Text(
                                    text = strings.inactiveBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extendedColors.mutedLabel,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    Text(
                        text = buildString {
                            append(staff.role)
                            if (staff.phone.isNotBlank()) append(" • ${staff.phone}")
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = extendedColors.mutedLabel,
                    )
                }
                Switch(
                    checked = staff.isActive,
                    onCheckedChange = { onToggleActive() },
                    modifier = Modifier.testTag("staff_active_switch_${staff.id}"),
                )
            }

            if (staff.monthlySalaryCents > 0L) {
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                PayrollStatCol(
                    label = strings.monthlySalaryLabel.replace(" *", ""),
                    value = formatLocalizedCurrency(staff.monthlySalaryCents, state.language),
                    valueColor = MaterialTheme.colorScheme.onSurface,
                )
                PayrollStatCol(
                    label = strings.salaryPaidLabel,
                    value = formatLocalizedCurrency(payroll.totalPaidThisMonthCents, state.language),
                    valueColor = extendedColors.badgePositiveText,
                )
                PayrollStatCol(
                    label = strings.salaryRemainingLabel,
                    value = formatLocalizedCurrency(payroll.remainingMonthlySalaryCents, state.language),
                    valueColor = if (payroll.remainingMonthlySalaryCents > 0L) extendedColors.badgeDueText else extendedColors.badgePositiveText,
                )
                Button(
                    onClick = onToggleExpandPay,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("pay_staff_btn_${staff.id}"),
                ) {
                    Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.paySalaryAction, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }

            AnimatedVisibility(visible = isPayExpanded) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    HorizontalDivider(color = extendedColors.cardBorder)
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        SalaryPaymentType.entries.forEach { t ->
                            FilterChip(
                                selected = payType == t,
                                onClick = { onPayTypeChange(t) },
                                label = { Text(strings.salaryPaymentTypeLabel(t, state.language)) },
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf("CASH", "BKASH", "NAGAD", "BANK").forEach { m ->
                            FilterChip(
                                selected = payMethod == m,
                                onClick = { onPayMethodChange(m) },
                                label = { Text(m) },
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = payAmount,
                            onValueChange = onPayAmountChange,
                            label = { Text(strings.paymentAmountLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("staff_pay_amount_input_${staff.id}"),
                        )
                        OutlinedTextField(
                            value = payNote,
                            onValueChange = onPayNoteChange,
                            label = { Text(strings.jobNotesLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("staff_pay_note_input_${staff.id}"),
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        OutlinedButton(
                            onClick = onToggleExpandPay,
                            modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                        ) { Text(strings.cancelAction) }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = onConfirmPay,
                            enabled = payAmount.trim().isNotEmpty(),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("confirm_pay_staff_btn_${staff.id}"),
                        ) { Text(strings.saveAction, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }
    }
}

@Composable
private fun PayrollStatCol(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color,
) {
    val extendedColors = LocalSonaliColors.current
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = extendedColors.mutedLabel,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = NumericMonoFontFamily,
                fontWeight = FontWeight.ExtraBold,
            ),
            color = valueColor,
        )
    }
}

private fun shiftYearMonth(yearMonth: String, deltaMonths: Int): String {
    val parts = yearMonth.split("-")
    val year = parts.getOrNull(0)?.toIntOrNull() ?: 2026
    val month = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
    val cal = Calendar.getInstance().apply {
        set(Calendar.YEAR, year)
        set(Calendar.MONTH, month)
        set(Calendar.DAY_OF_MONTH, 1)
        add(Calendar.MONTH, deltaMonths)
    }
    return String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
}
