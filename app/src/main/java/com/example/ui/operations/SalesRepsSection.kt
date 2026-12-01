package com.example.ui.operations

import android.widget.Toast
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
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.EventNote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.Button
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.CommunicationChannel
import com.example.domain.Company
import com.example.domain.SalesRep
import com.example.domain.VisitStatus
import com.example.ui.billing.ReceiptActionHelper
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.theme.LocalSonaliColors
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SalesRepsSection(
    state: OperationsUiState,
    strings: OperationsStrings,
    onAddSalesRep: (company: Company, name: String, phone: String, territory: String) -> Unit,
    onLogRepVisit: (rep: SalesRep, discussion: String, followUpDays: String, status: VisitStatus) -> Unit,
    onAddCommunicationLog: (company: Company, rep: SalesRep?, channel: CommunicationChannel, summary: String) -> Unit,
) {
    val context = LocalContext.current
    val extendedColors = LocalSonaliColors.current
    val dateFormat = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }

    var showAddRep by remember { mutableStateOf(false) }
    var selectedCompanyId by remember(state.companies) {
        mutableStateOf(state.companies.firstOrNull()?.id ?: 0L)
    }
    var repName by remember { mutableStateOf("") }
    var repPhone by remember { mutableStateOf("") }
    var repTerritory by remember { mutableStateOf("") }

    var activeVisitRep by remember { mutableStateOf<SalesRep?>(null) }
    var visitDiscussion by remember { mutableStateOf("") }
    var visitFollowDays by remember { mutableStateOf("7") }
    var visitStatus by remember { mutableStateOf(VisitStatus.FOLLOW_UP_DUE) }

    var activeCommRep by remember { mutableStateOf<SalesRep?>(null) }
    var commChannel by remember { mutableStateOf(CommunicationChannel.CALL) }
    var commSummary by remember { mutableStateOf("") }

    val selectedCompany = state.companies.firstOrNull { it.id == selectedCompanyId }
        ?: state.companies.firstOrNull()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ops_sales_reps_section"),
        contentPadding = PaddingValues(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item(key = "reps_header_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${strings.repsDirectoryTitle} (${formatLocalizedInt(state.salesReps.size, state.language)})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                )
                Button(
                    onClick = { showAddRep = !showAddRep },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("ops_add_rep_toggle"),
                ) {
                    Icon(Icons.Rounded.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.addRepAction, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }
        }

        item(key = "add_rep_form") {
            AnimatedVisibility(visible = showAddRep && selectedCompany != null) {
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
                            state.companies.forEach { comp ->
                                FilterChip(
                                    selected = comp.id == selectedCompany?.id,
                                    onClick = { selectedCompanyId = comp.id },
                                    label = { Text(comp.shortCode.ifBlank { comp.name }) },
                                )
                            }
                        }
                        OutlinedTextField(
                            value = repName,
                            onValueChange = { repName = it },
                            label = { Text(strings.repNameLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ops_rep_name_input"),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = repPhone,
                                onValueChange = { repPhone = it },
                                label = { Text(strings.repPhoneLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("ops_rep_phone_input"),
                            )
                            OutlinedTextField(
                                value = repTerritory,
                                onValueChange = { repTerritory = it },
                                label = { Text(strings.repTerritoryLabel) },
                                singleLine = true,
                                modifier = Modifier.weight(1f),
                            )
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            OutlinedButton(
                                onClick = { showAddRep = false },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) { Text(strings.cancelAction) }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    selectedCompany?.let { comp ->
                                        onAddSalesRep(comp, repName, repPhone, repTerritory)
                                    }
                                    repName = ""
                                    repPhone = ""
                                    repTerritory = ""
                                    showAddRep = false
                                },
                                enabled = repName.trim().isNotEmpty() && selectedCompany != null,
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_save_rep_btn"),
                            ) { Text(strings.saveAction, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }

        if (activeVisitRep != null) {
            item(key = "log_visit_form") {
                val targetRep = activeVisitRep!!
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extendedColors.tabletPalette.containerBg,
                    border = BorderStroke(1.dp, extendedColors.tabletPalette.border),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${strings.logVisitAction} • ${targetRep.name} (${targetRep.companyName})",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                        OutlinedTextField(
                            value = visitDiscussion,
                            onValueChange = { visitDiscussion = it },
                            label = { Text(strings.visitDiscussionLabel) },
                            maxLines = 3,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ops_visit_discussion_input"),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = visitFollowDays,
                                onValueChange = { visitFollowDays = it.filter(Char::isDigit) },
                                label = { Text(strings.followUpDaysLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(0.9f),
                            )
                            Row(
                                modifier = Modifier
                                    .weight(1.3f)
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                listOf(VisitStatus.FOLLOW_UP_DUE, VisitStatus.COMPLETED, VisitStatus.SCHEDULED).forEach { st ->
                                    FilterChip(
                                        selected = visitStatus == st,
                                        onClick = { visitStatus = st },
                                        label = { Text(strings.visitStatusLabel(st, state.language)) },
                                    )
                                }
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            OutlinedButton(
                                onClick = { activeVisitRep = null },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) { Text(strings.cancelAction) }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    onLogRepVisit(targetRep, visitDiscussion, visitFollowDays, visitStatus)
                                    visitDiscussion = ""
                                    activeVisitRep = null
                                },
                                enabled = visitDiscussion.trim().isNotEmpty(),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_save_visit_btn"),
                            ) { Text(strings.saveAction, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }

        if (activeCommRep != null) {
            item(key = "log_comm_form") {
                val targetRep = activeCommRep!!
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extendedColors.badgePositiveBg.copy(alpha = 0.35f),
                    border = BorderStroke(1.dp, extendedColors.badgePositiveText.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${strings.logCommAction} • ${targetRep.name}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            CommunicationChannel.entries.forEach { ch ->
                                FilterChip(
                                    selected = commChannel == ch,
                                    onClick = { commChannel = ch },
                                    label = { Text(strings.channelLabel(ch)) },
                                )
                            }
                        }
                        OutlinedTextField(
                            value = commSummary,
                            onValueChange = { commSummary = it },
                            label = { Text(strings.commSummaryLabel) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ops_comm_summary_input"),
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            OutlinedButton(
                                onClick = { activeCommRep = null },
                                modifier = Modifier.defaultMinSize(minHeight = 48.dp),
                            ) { Text(strings.cancelAction) }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = {
                                    val comp = state.companies.firstOrNull { it.id == targetRep.companyId }
                                        ?: Company(id = targetRep.companyId, name = targetRep.companyName)
                                    onAddCommunicationLog(comp, targetRep, commChannel, commSummary)
                                    commSummary = ""
                                    activeCommRep = null
                                },
                                enabled = commSummary.trim().isNotEmpty(),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_save_comm_btn"),
                            ) { Text(strings.saveAction, fontWeight = FontWeight.Bold) }
                        }
                    }
                }
            }
        }

        if (state.salesReps.isEmpty()) {
            item(key = "no_reps") {
                Text(strings.noRepsMessage, color = extendedColors.mutedLabel)
            }
        } else {
            items(state.salesReps, key = { "rep_${it.id}" }) { rep ->
                val repCompany = state.companies.firstOrNull { it.id == rep.companyId }
                    ?: Company(id = rep.companyId, name = rep.companyName)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ops_rep_card_${rep.id}"),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${rep.name} • ${rep.companyName}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                        )
                        Text(
                            text = listOfNotNull(
                                rep.phone.takeIf { it.isNotBlank() },
                                rep.territory.takeIf { it.isNotBlank() },
                            ).joinToString(" • "),
                            style = MaterialTheme.typography.labelSmall,
                            color = extendedColors.mutedLabel,
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            OutlinedButton(
                                onClick = {
                                    onAddCommunicationLog(repCompany, rep, CommunicationChannel.CALL, "Called ${rep.name}")
                                    ReceiptActionHelper.openDialer(
                                        context = context,
                                        mobile = rep.phone,
                                        onMissingMobile = {
                                            Toast.makeText(context, "Phone number missing", Toast.LENGTH_SHORT).show()
                                        },
                                        onNoApp = {},
                                    )
                                },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_rep_call_${rep.id}"),
                            ) {
                                Icon(Icons.Rounded.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.callAction, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    onAddCommunicationLog(repCompany, rep, CommunicationChannel.WHATSAPP, "WhatsApp sent to ${rep.name}")
                                    ReceiptActionHelper.openWhatsApp(
                                        context = context,
                                        mobile = rep.whatsappPhone.ifBlank { rep.phone },
                                        message = "Assalamu Alaikum ${rep.name} (SONALI MEDICAL HALL)",
                                        onNoApp = {},
                                    )
                                },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_rep_whatsapp_${rep.id}"),
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.whatsAppAction, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    onAddCommunicationLog(repCompany, rep, CommunicationChannel.SMS, "SMS to ${rep.name}")
                                    ReceiptActionHelper.openSms(
                                        context = context,
                                        mobile = rep.phone,
                                        message = "SONALI MEDICAL HALL order follow-up",
                                        onMissingMobile = {
                                            Toast.makeText(context, "Phone number missing", Toast.LENGTH_SHORT).show()
                                        },
                                        onNoApp = {},
                                    )
                                },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_rep_sms_${rep.id}"),
                            ) {
                                Icon(Icons.Rounded.Sms, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.smsAction, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    activeVisitRep = rep
                                    activeCommRep = null
                                },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_log_visit_rep_${rep.id}"),
                            ) {
                                Icon(Icons.Rounded.EventNote, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.logVisitAction, fontSize = 12.sp)
                            }
                            OutlinedButton(
                                onClick = {
                                    activeCommRep = rep
                                    activeVisitRep = null
                                },
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("ops_log_comm_rep_${rep.id}"),
                            ) {
                                Icon(Icons.Rounded.Forum, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.logCommAction, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        item(key = "visits_header") {
            Text(
                text = strings.repVisitsTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        if (state.repVisits.isEmpty()) {
            item(key = "no_visits") {
                Text(strings.noVisitsMessage, style = MaterialTheme.typography.bodySmall, color = extendedColors.mutedLabel)
            }
        } else {
            items(state.repVisits, key = { "visit_${it.id}" }) { visit ->
                val isFollowUp = visit.visitStatus == VisitStatus.FOLLOW_UP_DUE
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isFollowUp) extendedColors.badgeDueBg.copy(alpha = 0.4f) else extendedColors.inputWellBg,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = "${visit.repName} • ${visit.companyName}",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = strings.visitStatusLabel(visit.visitStatus, state.language),
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isFollowUp) extendedColors.badgeDueText else extendedColors.badgePositiveText,
                            )
                        }
                        Text(visit.discussionSummary, style = MaterialTheme.typography.bodySmall)
                        Text(
                            text = buildString {
                                append(dateFormat.format(Date(visit.visitTimestampMillis)))
                                visit.followUpDateMillis?.let { fu ->
                                    append(" • Follow-up: ${dateFormat.format(Date(fu))}")
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = extendedColors.mutedLabel,
                        )
                    }
                }
            }
        }

        item(key = "comm_header") {
            Text(
                text = strings.commHistoryTitle,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        if (state.communicationLogs.isEmpty()) {
            item(key = "no_comm_logs") {
                Text(strings.noCommLogsMessage, style = MaterialTheme.typography.bodySmall, color = extendedColors.mutedLabel)
            }
        } else {
            items(state.communicationLogs, key = { "comm_${it.id}" }) { log ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "${strings.channelLabel(log.channel)} • ${log.repName.ifBlank { log.companyName }}",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(log.summary, style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            text = dateFormat.format(Date(log.timestampMillis)),
                            style = MaterialTheme.typography.labelSmall,
                            color = extendedColors.mutedLabel,
                        )
                    }
                }
            }
        }
    }
}
