package com.example.ui.operations

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AssignmentReturn
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AddTask
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AppLanguage
import com.example.domain.JobCategory
import com.example.domain.JobPriority
import com.example.domain.JobStatus
import com.example.domain.OperationsSection
import com.example.domain.StaffJob
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.billing.localizeDigits
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private data class SmartJobShortcut(
    val id: String,
    val titleEn: String,
    val titleBn: String,
    val category: JobCategory,
    val icon: ImageVector,
    val testTag: String,
    val onTrigger: () -> Unit,
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SmartJobsSheet(
    state: OperationsUiState,
    strings: OperationsStrings,
    onOpenNewBill: () -> Unit,
    onOpenFinishBill: () -> Unit,
    onOpenBarcodeScanner: () -> Unit,
    onOpenDuesLedger: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenOperationsSection: (OperationsSection) -> Unit,
    onAddStaffJob: (
        title: String,
        assignee: String,
        category: JobCategory,
        priority: JobPriority,
        dueDaysOffset: Int?,
        reminderEnabled: Boolean,
    ) -> Unit,
    onToggleStaffJobDone: (StaffJob) -> Unit,
    onDeleteStaffJob: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = LocalSonaliColors.current

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<JobCategory?>(null) }
    var showCreateForm by remember { mutableStateOf(false) }

    var jobTitle by remember { mutableStateOf("") }
    var jobAssignee by remember { mutableStateOf("") }
    var jobCategory by remember { mutableStateOf(JobCategory.STAFF_TASKS) }
    var jobPriority by remember { mutableStateOf(JobPriority.NORMAL) }
    var jobDueOffset by remember { mutableStateOf<Int?>(0) }
    var jobReminder by remember { mutableStateOf(true) }

    val shortcuts = remember(state.language) {
        listOf(
            SmartJobShortcut(
                id = "new_bill",
                titleEn = "New Cash Bill",
                titleBn = "নতুন ক্যাশ বিল",
                category = JobCategory.BILLING_PRINT,
                icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                testTag = "job_shortcut_new_bill",
                onTrigger = { onDismiss(); onOpenNewBill() },
            ),
            SmartJobShortcut(
                id = "finish_bill",
                titleEn = "Checkout & Print",
                titleBn = "চেকআউট ও প্রিন্ট",
                category = JobCategory.BILLING_PRINT,
                icon = Icons.Rounded.Payments,
                testTag = "job_shortcut_finish_bill",
                onTrigger = { onDismiss(); onOpenFinishBill() },
            ),
            SmartJobShortcut(
                id = "barcode",
                titleEn = "Scan Barcode",
                titleBn = "বারকোড স্ক্যান",
                category = JobCategory.BILLING_PRINT,
                icon = Icons.Rounded.QrCodeScanner,
                testTag = "job_shortcut_barcode",
                onTrigger = { onDismiss(); onOpenBarcodeScanner() },
            ),
            SmartJobShortcut(
                id = "dues",
                titleEn = "Collect Customer Due",
                titleBn = "বাকি টাকা আদায়",
                category = JobCategory.RETURNS_DUES,
                icon = Icons.Rounded.AccountBalanceWallet,
                testTag = "job_shortcut_dues",
                onTrigger = { onDismiss(); onOpenDuesLedger() },
            ),
            SmartJobShortcut(
                id = "history",
                titleEn = "History & Returns",
                titleBn = "হিস্ট্রি ও রিটার্ন",
                category = JobCategory.RETURNS_DUES,
                icon = Icons.AutoMirrored.Rounded.AssignmentReturn,
                testTag = "job_shortcut_history",
                onTrigger = { onDismiss(); onOpenHistory() },
            ),
            SmartJobShortcut(
                id = "companies",
                titleEn = "Companies & Invoices",
                titleBn = "কোম্পানি ও ইনভয়েস",
                category = JobCategory.SUPPLIER_ORDERS,
                icon = Icons.Rounded.Business,
                testTag = "job_shortcut_companies",
                onTrigger = { onDismiss(); onOpenOperationsSection(OperationsSection.COMPANIES) },
            ),
            SmartJobShortcut(
                id = "orders",
                titleEn = "PO & Delivery Calendar",
                titleBn = "PO ও ডেলিভারি ক্যালেন্ডার",
                category = JobCategory.SUPPLIER_ORDERS,
                icon = Icons.Rounded.LocalShipping,
                testTag = "job_shortcut_orders",
                onTrigger = { onDismiss(); onOpenOperationsSection(OperationsSection.ORDERS_CALENDAR) },
            ),
            SmartJobShortcut(
                id = "reps",
                titleEn = "Sales Reps & Visits",
                titleBn = "সেলস রিপ ও ভিজিট",
                category = JobCategory.STAFF_TASKS,
                icon = Icons.Rounded.Badge,
                testTag = "job_shortcut_reps",
                onTrigger = { onDismiss(); onOpenOperationsSection(OperationsSection.SALES_REPS) },
            ),
            SmartJobShortcut(
                id = "cashbook",
                titleEn = "Cashbook & Reports",
                titleBn = "ক্যাশবুক ও রিপোর্ট",
                category = JobCategory.CASH_REPORTS,
                icon = Icons.Rounded.AccountBalanceWallet,
                testTag = "job_shortcut_cashbook",
                onTrigger = { onDismiss(); onOpenOperationsSection(OperationsSection.CASHBOOK_REPORTS) },
            ),
        )
    }

    val normalizedQuery = searchQuery.trim().lowercase(Locale.US)
    val filteredShortcuts = remember(shortcuts, selectedCategory, normalizedQuery) {
        shortcuts.filter { shortcut ->
            val matchesCat = selectedCategory == null || shortcut.category == selectedCategory
            val matchesQ = normalizedQuery.isEmpty() ||
                shortcut.titleEn.lowercase(Locale.US).contains(normalizedQuery) ||
                shortcut.titleBn.lowercase(Locale.US).contains(normalizedQuery)
            matchesCat && matchesQ
        }
    }

    val filteredJobs = remember(state.staffJobs, selectedCategory, normalizedQuery) {
        state.staffJobs.filter { job ->
            val matchesCat = selectedCategory == null || job.category == selectedCategory
            val matchesQ = normalizedQuery.isEmpty() ||
                job.title.lowercase(Locale.US).contains(normalizedQuery) ||
                job.assigneeName.lowercase(Locale.US).contains(normalizedQuery) ||
                job.notes.lowercase(Locale.US).contains(normalizedQuery)
            matchesCat && matchesQ
        }
    }
    val activeJobs = remember(filteredJobs) { filteredJobs.filter { it.status != JobStatus.DONE } }
    val doneJobs = remember(filteredJobs) { filteredJobs.filter { it.status == JobStatus.DONE } }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = 920.dp,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 680.dp)
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp)
                .testTag("smart_jobs_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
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
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extendedColors.badgePositiveBg,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WorkOutline,
                            contentDescription = strings.smartJobsTitle,
                            tint = extendedColors.badgePositiveText,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(20.dp),
                        )
                    }
                    Column {
                        Text(
                            text = strings.smartJobsTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.smartJobsSubtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = extendedColors.mutedLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { showCreateForm = !showCreateForm },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extendedColors.brightAddBg,
                        contentColor = extendedColors.brightAddText,
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("add_staff_job_toggle_btn"),
                ) {
                    Icon(Icons.Rounded.AddTask, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.addStaffJobAction, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchJobsHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = strings.searchJobsHint) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extendedColors.inputWellBg,
                    unfocusedContainerColor = extendedColors.inputWellBg,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("smart_jobs_search_input"),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                FilterChip(
                    selected = selectedCategory == null,
                    onClick = { selectedCategory = null },
                    label = { Text(if (state.language == AppLanguage.BN) "সব" else "All") },
                    modifier = Modifier.testTag("job_category_chip_ALL"),
                )
                JobCategory.entries.forEach { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                        label = { Text(strings.jobCategoryLabel(cat, state.language)) },
                        modifier = Modifier.testTag("job_category_chip_${cat.name}"),
                    )
                }
            }

            AnimatedVisibility(visible = showCreateForm) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = extendedColors.inputWellBg,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = jobTitle,
                                onValueChange = { jobTitle = it },
                                label = { Text(strings.jobTitleLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1.3f)
                                    .testTag("staff_job_title_input"),
                            )
                            OutlinedTextField(
                                value = jobAssignee,
                                onValueChange = { jobAssignee = it },
                                label = { Text(strings.jobAssigneeLabel) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("staff_job_assignee_input"),
                            )
                        }

                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            JobPriority.entries.forEach { p ->
                                FilterChip(
                                    selected = jobPriority == p,
                                    onClick = { jobPriority = p },
                                    label = { Text(strings.jobPriorityLabel(p, state.language)) },
                                    modifier = Modifier.testTag("staff_job_priority_${p.name}"),
                                )
                            }
                            FilterChip(
                                selected = jobDueOffset == 0,
                                onClick = { jobDueOffset = if (jobDueOffset == 0) null else 0 },
                                label = { Text(strings.jobDueTodayChip) },
                            )
                            FilterChip(
                                selected = jobDueOffset == 1,
                                onClick = { jobDueOffset = if (jobDueOffset == 1) null else 1 },
                                label = { Text(strings.jobDueTomorrowChip) },
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = strings.jobReminderToggle,
                                    tint = extendedColors.priceHighlight,
                                    modifier = Modifier.size(18.dp),
                                )
                                Text(strings.jobReminderToggle, style = MaterialTheme.typography.labelMedium)
                                Switch(
                                    checked = jobReminder,
                                    onCheckedChange = { jobReminder = it },
                                    modifier = Modifier.testTag("staff_job_reminder_switch"),
                                )
                            }
                            Button(
                                onClick = {
                                    if (jobTitle.trim().isNotEmpty()) {
                                        onAddStaffJob(
                                            jobTitle,
                                            jobAssignee,
                                            jobCategory,
                                            jobPriority,
                                            jobDueOffset,
                                            jobReminder,
                                        )
                                        jobTitle = ""
                                        jobAssignee = ""
                                        showCreateForm = false
                                    }
                                },
                                enabled = jobTitle.trim().isNotEmpty(),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("save_staff_job_btn"),
                            ) {
                                Text(strings.saveAction, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (filteredShortcuts.isNotEmpty()) {
                    item(key = "shortcuts_header") {
                        Text(
                            text = strings.quickPosShortcutsTitle,
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = extendedColors.mutedLabel,
                        )
                    }
                    item(key = "shortcuts_row") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            filteredShortcuts.forEach { shortcut ->
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = extendedColors.inputWellBg,
                                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable(onClick = shortcut.onTrigger)
                                        .testTag(shortcut.testTag),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = shortcut.icon,
                                            contentDescription = null,
                                            tint = extendedColors.priceHighlight,
                                            modifier = Modifier.size(18.dp),
                                        )
                                        Text(
                                            text = if (state.language == AppLanguage.BN) shortcut.titleBn else shortcut.titleEn,
                                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                item(key = "active_jobs_header") {
                    Text(
                        text = "${strings.activeStaffJobsTitle} (${formatLocalizedInt(activeJobs.size, state.language)})",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }

                if (activeJobs.isEmpty() && doneJobs.isEmpty()) {
                    item(key = "no_staff_jobs") {
                        Text(
                            text = strings.noStaffJobsMessage,
                            style = MaterialTheme.typography.bodyMedium,
                            color = extendedColors.mutedLabel,
                            modifier = Modifier.padding(vertical = 12.dp),
                        )
                    }
                } else {
                    items(activeJobs, key = { "active_job_${it.id}" }) { job ->
                        StaffJobRowCard(
                            job = job,
                            language = state.language,
                            strings = strings,
                            onToggleDone = { onToggleStaffJobDone(job) },
                            onDelete = { onDeleteStaffJob(job.id) },
                        )
                    }
                    if (doneJobs.isNotEmpty()) {
                        item(key = "done_jobs_header") {
                            Text(
                                text = "${strings.completedJobsTitle} (${formatLocalizedInt(doneJobs.size, state.language)})",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = extendedColors.mutedLabel,
                                modifier = Modifier.padding(top = 6.dp),
                            )
                        }
                        items(doneJobs, key = { "done_job_${it.id}" }) { job ->
                            StaffJobRowCard(
                                job = job,
                                language = state.language,
                                strings = strings,
                                onToggleDone = { onToggleStaffJobDone(job) },
                                onDelete = { onDeleteStaffJob(job.id) },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StaffJobRowCard(
    job: StaffJob,
    language: AppLanguage,
    strings: OperationsStrings,
    onToggleDone: () -> Unit,
    onDelete: () -> Unit,
) {
    val extendedColors = LocalSonaliColors.current
    val isDone = job.status == JobStatus.DONE
    val priorityColor: Color = when (job.priority) {
        JobPriority.URGENT -> extendedColors.badgeDueText
        JobPriority.HIGH -> extendedColors.warningAccent
        JobPriority.NORMAL -> extendedColors.priceHighlight
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDone) extendedColors.inputWellBg.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (isDone) extendedColors.cardBorder else priorityColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("staff_job_card_${job.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            IconButton(
                onClick = onToggleDone,
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("staff_job_done_btn_${job.id}"),
            ) {
                Icon(
                    imageVector = if (isDone) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (isDone) strings.reopenAction else strings.markDoneAction,
                    tint = if (isDone) extendedColors.badgePositiveText else priorityColor,
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = job.title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        textDecoration = if (isDone) TextDecoration.LineThrough else TextDecoration.None,
                    ),
                    color = if (isDone) extendedColors.mutedLabel else MaterialTheme.colorScheme.onSurface,
                )
                val metaText = buildString {
                    append(strings.jobPriorityLabel(job.priority, language))
                    if (job.assigneeName.isNotBlank()) {
                        append(" • ${job.assigneeName}")
                    }
                    if (job.dueDateMillis != null) {
                        val fmt = SimpleDateFormat("dd MMM", Locale.US).format(Date(job.dueDateMillis))
                        append(" • ${localizeDigits(fmt, language)}")
                    }
                }
                Text(
                    text = metaText,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericMonoFontFamily),
                    color = extendedColors.mutedLabel,
                )
            }
            IconButton(
                onClick = onDelete,
                modifier = Modifier
                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                    .testTag("staff_job_delete_btn_${job.id}"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = strings.deleteAction,
                    tint = extendedColors.mutedLabel,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}
