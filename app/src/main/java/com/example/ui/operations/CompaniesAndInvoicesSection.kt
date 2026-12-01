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
import androidx.compose.material.icons.rounded.AddBusiness
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Receipt
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.Company
import com.example.domain.CompanyInvoice
import com.example.domain.CompanyPaymentMethod
import com.example.ui.billing.formatLocalizedCurrency
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily

@Composable
fun CompaniesAndInvoicesSection(
    state: OperationsUiState,
    strings: OperationsStrings,
    onAddCompany: (name: String, code: String, phone: String, address: String, terms: String) -> Unit,
    onRecordInvoice: (company: Company, invoiceNo: String, subtotal: String, discount: String, dueDays: String) -> Unit,
    onRecordPayment: (company: Company, invoice: CompanyInvoice?, amount: String, method: CompanyPaymentMethod, ref: String, recordCashbook: Boolean) -> Unit,
) {
    val extendedColors = LocalSonaliColors.current
    var showAddCompany by remember { mutableStateOf(false) }
    var activeInvoiceCompany by remember { mutableStateOf<Company?>(null) }
    var activePaymentTarget by remember { mutableStateOf<Pair<Company, CompanyInvoice?>?>(null) }

    var compName by remember { mutableStateOf("") }
    var compCode by remember { mutableStateOf("") }
    var compPhone by remember { mutableStateOf("") }
    var compAddress by remember { mutableStateOf("") }
    var compTerms by remember { mutableStateOf("15 Days Credit") }

    var invNumber by remember { mutableStateOf("") }
    var invSubtotal by remember { mutableStateOf("") }
    var invDiscount by remember { mutableStateOf("0") }
    var invDueDays by remember { mutableStateOf("15") }

    var payAmount by remember { mutableStateOf("") }
    var payMethod by remember { mutableStateOf(CompanyPaymentMethod.CASH) }
    var payRef by remember { mutableStateOf("") }
    var payRecordCashbook by remember { mutableStateOf(true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ops_companies_section"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "companies_actions_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${strings.tabCompanies} (${formatLocalizedInt(state.companies.size, state.language)})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                )
                Button(
                    onClick = { showAddCompany = !showAddCompany },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ops_add_company_toggle"),
                ) {
                    Icon(Icons.Rounded.AddBusiness, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.addCompanyAction, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        item(key = "add_company_form") {
            AnimatedVisibility(visible = showAddCompany) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extendedColors.inputWellBg,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = compName,
                                onValueChange = { compName = it },
                                label = { Text(strings.companyNameLabel) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1.4f)
                                    .testTag("ops_company_name_input"),
                            )
                            OutlinedTextField(
                                value = compCode,
                                onValueChange = { compCode = it },
                                label = { Text(strings.companyCodeLabel) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(0.8f)
                                    .testTag("ops_company_code_input"),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = compPhone,
                                onValueChange = { compPhone = it },
                                label = { Text(strings.companyPhoneLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier.weight(1f),
                            )
                            OutlinedTextField(
                                value = compTerms,
                                onValueChange = { compTerms = it },
                                label = { Text(strings.companyTermsLabel) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        OutlinedTextField(
                            value = compAddress,
                            onValueChange = { compAddress = it },
                            label = { Text(strings.companyAddressLabel) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            OutlinedButton(
                                onClick = { showAddCompany = false },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) {
                                Text(strings.cancelAction)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    onAddCompany(compName, compCode, compPhone, compAddress, compTerms)
                                    compName = ""
                                    compCode = ""
                                    compPhone = ""
                                    compAddress = ""
                                    showAddCompany = false
                                },
                                enabled = compName.trim().isNotEmpty(),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_save_company_btn"),
                            ) {
                                Text(strings.saveAction, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        if (activeInvoiceCompany != null) {
            item(key = "add_invoice_form") {
                val targetCompany = activeInvoiceCompany!!
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extendedColors.tabletPalette.containerBg,
                    border = BorderStroke(1.dp, extendedColors.tabletPalette.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${strings.recordInvoiceAction} • ${targetCompany.name}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = invNumber,
                                onValueChange = { invNumber = it },
                                label = { Text(strings.invoiceNoLabel) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ops_invoice_no_input"),
                            )
                            OutlinedTextField(
                                value = invDueDays,
                                onValueChange = { invDueDays = it.filter(Char::isDigit) },
                                label = { Text(strings.dueDateDaysLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(0.8f),
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = invSubtotal,
                                onValueChange = { invSubtotal = it },
                                label = { Text(strings.subtotalLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ops_invoice_subtotal_input"),
                            )
                            OutlinedTextField(
                                value = invDiscount,
                                onValueChange = { invDiscount = it },
                                label = { Text(strings.discountLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier.weight(0.8f),
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            OutlinedButton(
                                onClick = { activeInvoiceCompany = null },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) { Text(strings.cancelAction) }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    onRecordInvoice(targetCompany, invNumber, invSubtotal, invDiscount, invDueDays)
                                    invNumber = ""
                                    invSubtotal = ""
                                    invDiscount = "0"
                                    activeInvoiceCompany = null
                                },
                                enabled = invSubtotal.trim().isNotEmpty(),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_save_invoice_btn"),
                            ) { Text(strings.saveAction, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }

        if (activePaymentTarget != null) {
            item(key = "add_payment_form") {
                val (targetCompany, targetInvoice) = activePaymentTarget!!
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extendedColors.badgePositiveBg.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, extendedColors.badgePositiveText.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = buildString {
                                append("${strings.recordPaymentAction} • ${targetCompany.name}")
                                if (targetInvoice != null) append(" (${targetInvoice.invoiceNumber})")
                            },
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = payAmount,
                                onValueChange = { payAmount = it },
                                label = { Text(strings.paymentAmountLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ops_payment_amount_input"),
                            )
                            OutlinedTextField(
                                value = payRef,
                                onValueChange = { payRef = it },
                                label = { Text(strings.paymentRefLabel) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            CompanyPaymentMethod.entries.forEach { method ->
                                FilterChip(
                                    selected = payMethod == method,
                                    onClick = { payMethod = method },
                                    label = { Text(strings.paymentMethodLabel(method)) },
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = payRecordCashbook,
                                    onCheckedChange = { payRecordCashbook = it },
                                )
                                Text(strings.recordInCashbookLabel, style = MaterialTheme.typography.labelMedium)
                            }
                            Row {
                                OutlinedButton(
                                    onClick = { activePaymentTarget = null },
                                    modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                                ) { Text(strings.cancelAction) }
                                Spacer(modifier = Modifier.width(6.dp))
                                Button(
                                    onClick = {
                                        onRecordPayment(
                                            targetCompany,
                                            targetInvoice,
                                            payAmount,
                                            payMethod,
                                            payRef,
                                            payRecordCashbook,
                                        )
                                        payAmount = ""
                                        payRef = ""
                                        activePaymentTarget = null
                                    },
                                    enabled = payAmount.trim().isNotEmpty(),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("ops_save_payment_btn"),
                                ) { Text(strings.saveAction, fontWeight = FontWeight.Bold) }
                            }
                        }
                    }
                }
            }
        }

        if (state.companyLedgers.isEmpty()) {
            item(key = "no_companies") {
                Text(strings.noCompaniesMessage, color = extendedColors.mutedLabel)
            }
        } else {
            items(state.companyLedgers, key = { "ledger_${it.company.id}" }) { ledger ->
                val comp = ledger.company
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ops_company_card_${comp.id}"),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (comp.shortCode.isNotBlank()) "${comp.name} (${comp.shortCode})" else comp.name,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = listOfNotNull(
                                        comp.phone.takeIf { it.isNotBlank() },
                                        comp.paymentTerms.takeIf { it.isNotBlank() },
                                    ).joinToString(" • "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extendedColors.mutedLabel,
                                )
                            }
                            Text(
                                text = formatLocalizedCurrency(ledger.outstandingDueCents, state.language),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = NumericMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = if (ledger.outstandingDueCents > 0L) extendedColors.badgeDueText else extendedColors.badgePositiveText,
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = "${strings.totalInvoicedLabel}: ${formatLocalizedCurrency(ledger.totalInvoicedCents, state.language)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericMonoFontFamily),
                                color = extendedColors.mutedLabel,
                            )
                            Text(
                                text = "${strings.totalPaidLabel}: ${formatLocalizedCurrency(ledger.totalPaidCents, state.language)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericMonoFontFamily),
                                color = extendedColors.badgePositiveText,
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(
                                onClick = {
                                    activeInvoiceCompany = comp
                                    activePaymentTarget = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_company_add_invoice_${comp.id}"),
                            ) {
                                Icon(Icons.Rounded.Receipt, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.recordInvoiceAction, fontSize = 12.sp, maxLines = 1)
                            }
                            Button(
                                onClick = {
                                    activePaymentTarget = comp to null
                                    activeInvoiceCompany = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_company_pay_${comp.id}"),
                            ) {
                                Icon(Icons.Rounded.Payments, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.recordPaymentAction, fontSize = 12.sp, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        item(key = "invoices_section_header") {
            Text(
                text = strings.companyInvoicesTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.padding(top = 6.dp),
            )
        }

        if (state.companyInvoicesWithDue.isEmpty()) {
            item(key = "no_company_invoices") {
                Text(strings.noInvoicesMessage, style = MaterialTheme.typography.bodySmall, color = extendedColors.mutedLabel)
            }
        } else {
            items(state.companyInvoicesWithDue, key = { "comp_inv_${it.invoice.id}" }) { item ->
                val inv = item.invoice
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
                                text = "${inv.invoiceNumber} • ${inv.companyName}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = "${strings.totalInvoicedLabel}: ${formatLocalizedCurrency(inv.netTotalCents, state.language)} • ${strings.payableDueLabel}: ${formatLocalizedCurrency(item.outstandingDueCents, state.language)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericMonoFontFamily),
                                color = if (item.isSettled) extendedColors.badgePositiveText else extendedColors.badgeDueText,
                            )
                        }
                        if (!item.isSettled) {
                            OutlinedButton(
                                onClick = {
                                    val comp = state.companies.firstOrNull { it.id == inv.companyId }
                                        ?: Company(id = inv.companyId, name = inv.companyName)
                                    activePaymentTarget = comp to inv
                                    payAmount = (item.outstandingDueCents / 100.0).toString()
                                },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_pay_invoice_${inv.id}"),
                            ) {
                                Text(strings.recordPaymentAction, fontSize = 12.sp)
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = extendedColors.badgePositiveBg,
                            ) {
                                Text(
                                    text = strings.settledBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = extendedColors.badgePositiveText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
