package com.example.ui.operations

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.OperationsSection
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.theme.LocalSonaliColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OperationsHubScreen(
    state: OperationsUiState,
    viewModel: OperationsViewModel,
    onBack: () -> Unit,
    onOpenJobs: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val strings = operationsStringsFor(state.language)
    val extendedColors = LocalSonaliColors.current
    val sections = OperationsSection.entries
    val selectedIndex = sections.indexOf(state.selectedSection).coerceAtLeast(0)

    Column(
        modifier = modifier
            .fillMaxSize()
            .testTag("operations_hub_screen"),
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extendedColors.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("ops_hub_back_button"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = strings.backLabel,
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.hubTitle,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = strings.hubSubtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = extendedColors.mutedLabel,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (state.alertsSummary.totalAlertCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = extendedColors.badgeDueBg,
                                modifier = Modifier.testTag("ops_alerts_badge"),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = null,
                                        tint = extendedColors.badgeDueText,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = formatLocalizedInt(state.alertsSummary.totalAlertCount, state.language),
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = extendedColors.badgeDueText,
                                    )
                                }
                            }
                        }

                        OutlinedButton(
                            onClick = onOpenJobs,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("ops_hub_jobs_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AssignmentTurnedIn,
                                contentDescription = strings.jobsButtonLabel,
                                modifier = Modifier.size(16.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(strings.jobsButtonLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }

                PrimaryTabRow(
                    selectedTabIndex = selectedIndex,
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    sections.forEachIndexed { index, section ->
                        Tab(
                            selected = index == selectedIndex,
                            onClick = { viewModel.selectSection(section) },
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("ops_tab_${section.name.lowercase()}"),
                            text = {
                                Text(
                                    text = strings.sectionLabel(section),
                                    fontSize = 12.sp,
                                    fontWeight = if (index == selectedIndex) FontWeight.ExtraBold else FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            },
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize(),
            contentAlignment = Alignment.TopCenter,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 840.dp),
            ) {
                when (state.selectedSection) {
                    OperationsSection.COMPANIES -> CompaniesAndInvoicesSection(
                        state = state,
                        strings = strings,
                        onAddCompany = viewModel::saveCompany,
                        onRecordInvoice = viewModel::recordCompanyInvoice,
                        onRecordPayment = viewModel::recordCompanyPayment,
                    )

                    OperationsSection.ORDERS_CALENDAR -> OrdersAndCalendarSection(
                        state = state,
                        strings = strings,
                        onCreateOrder = viewModel::createPurchaseOrder,
                        onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                        onSaveSchedule = viewModel::saveOrderSchedule,
                        onGenerateFromSchedule = viewModel::generateOrderFromSchedule,
                        onToggleScheduleActive = viewModel::toggleOrderScheduleActive,
                    )

                    OperationsSection.SALES_REPS -> SalesRepsSection(
                        state = state,
                        strings = strings,
                        onAddSalesRep = viewModel::saveSalesRep,
                        onLogRepVisit = viewModel::logRepVisit,
                        onAddCommunicationLog = viewModel::addCommunicationLog,
                    )

                    OperationsSection.CASHBOOK_REPORTS -> CashbookAndReportsSection(
                        state = state,
                        strings = strings,
                        onSelectReportPeriod = viewModel::selectReportPeriod,
                        onAddCashbookEntry = viewModel::addCashbookEntry,
                        onBuildShareableReportText = viewModel::buildShareableReportText,
                        onRecordManualCashSale = viewModel::recordManualCashSale,
                        onRecordCategorizedExpense = viewModel::recordCategorizedExpense,
                        onDeleteCashbookEntry = viewModel::deleteCashbookEntry,
                        onSelectSalaryMonth = viewModel::setSelectedSalaryMonth,
                        onSaveStaffMember = viewModel::saveStaffMember,
                        onToggleStaffActive = viewModel::toggleStaffMemberActive,
                        onRecordSalaryPayment = viewModel::recordSalaryPayment,
                        onDeleteSalaryPayment = viewModel::deleteSalaryPayment,
                        onAdvanceOrderStatus = viewModel::advanceOrderStatus,
                        onGenerateFromSchedule = viewModel::generateOrderFromSchedule,
                        onOpenOrdersCalendar = { viewModel.selectSection(OperationsSection.ORDERS_CALENDAR) },
                    )
                }
            }
        }
    }
}
