package com.example.ui.billing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.CloudSync
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AppLanguage
import com.example.domain.CatalogMedicine
import com.example.domain.DashboardSummary
import com.example.domain.DecryptedInvoice
import com.example.domain.PosLayoutTheme
import com.example.domain.ThermalPaperWidth
import com.example.system.AppBuildMetadata
import com.example.ui.billing.LocalizedStrings
import com.example.ui.billing.formatLocalizedCurrency
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.operations.operationsStringsFor
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily

@Composable
fun DuesLedgerTab(
    summary: DashboardSummary,
    language: AppLanguage,
    strings: LocalizedStrings,
    onCallDue: (DecryptedInvoice) -> Unit,
    onSmsDue: (DecryptedInvoice) -> Unit,
    onWhatsAppDue: (DecryptedInvoice) -> Unit,
    onCollectDue: (DecryptedInvoice) -> Unit,
    onEditInvoice: (DecryptedInvoice) -> Unit,
    onReturnInvoice: (DecryptedInvoice) -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    var searchQuery by remember { mutableStateOf("") }
    val filteredDues = remember(summary.dueInvoices, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) summary.dueInvoices
        else summary.dueInvoices.filter { inv ->
            inv.customer.name.contains(q, ignoreCase = true) ||
                inv.customer.mobile.contains(q, ignoreCase = true) ||
                inv.invoiceNumber.contains(q, ignoreCase = true)
        }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("dues_ledger_tab"),
    ) {
        val isNarrow = maxWidth < 360.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = if (isNarrow) 12.dp else 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item(key = "dues_summary_banner") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = if (summary.overallTotalDueCents > 0L) {
                        extendedColors.badgeDueBg.copy(alpha = 0.55f)
                    } else {
                        extendedColors.badgePositiveBg.copy(alpha = 0.55f)
                    },
                    border = BorderStroke(
                        1.dp,
                        if (summary.overallTotalDueCents > 0L) {
                            extendedColors.badgeDueText.copy(alpha = 0.35f)
                        } else {
                            extendedColors.badgePositiveText.copy(alpha = 0.35f)
                        },
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AccountBalanceWallet,
                                contentDescription = strings.dueCustomersTitle,
                                tint = if (summary.overallTotalDueCents > 0L) {
                                    extendedColors.badgeDueText
                                } else {
                                    extendedColors.badgePositiveText
                                },
                                modifier = Modifier.size(24.dp),
                            )
                            Column {
                                Text(
                                    text = strings.dueCustomersTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = "${strings.totalDueLabel}: ${formatLocalizedInt(summary.dueInvoices.size, language)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = extendedColors.mutedLabel,
                                )
                            }
                        }
                        Text(
                            text = formatLocalizedCurrency(summary.overallTotalDueCents, language),
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                            ),
                            color = if (summary.overallTotalDueCents > 0L) {
                                extendedColors.badgeDueText
                            } else {
                                extendedColors.badgePositiveText
                            },
                            modifier = Modifier.testTag("dues_tab_total_amount"),
                        )
                    }
                }
            }

            item(key = "dues_search_box") {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text(strings.searchDuesHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = strings.searchDuesHint,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surface,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = extendedColors.cardBorder,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("dues_search_input"),
                )
            }

            if (filteredDues.isEmpty()) {
                item(key = "dues_empty_state") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = extendedColors.badgePositiveBg.copy(alpha = 0.4f),
                        border = BorderStroke(1.dp, extendedColors.badgePositiveText.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = extendedColors.badgePositiveText,
                                modifier = Modifier.size(28.dp),
                            )
                            Column {
                                Text(
                                    text = strings.noDueBillsTitle,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = extendedColors.badgePositiveText,
                                )
                                Text(
                                    text = strings.noDueBillsSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extendedColors.mutedLabel,
                                )
                            }
                        }
                    }
                }
            } else {
                items(filteredDues, key = { "dues_tab_${it.id}" }) { invoice ->
                    DueCustomerReminderCard(
                        invoice = invoice,
                        isNarrow = isNarrow,
                        language = language,
                        strings = strings,
                        onCall = { onCallDue(invoice) },
                        onSms = { onSmsDue(invoice) },
                        onWhatsApp = { onWhatsAppDue(invoice) },
                        onCollectDue = { onCollectDue(invoice) },
                        onEditInvoice = { onEditInvoice(invoice) },
                        onReturnInvoice = { onReturnInvoice(invoice) },
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsTabContent(
    isDarkTheme: Boolean,
    language: AppLanguage,
    layoutTheme: PosLayoutTheme,
    thermalPaperWidth: ThermalPaperWidth,
    strings: LocalizedStrings,
    onToggleTheme: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectLayoutTheme: (PosLayoutTheme) -> Unit,
    onSelectThermalPaperWidth: (ThermalPaperWidth) -> Unit,
    onOpenEcoDesignSystem: () -> Unit = {},
    remindersEnabled: Boolean = true,
    onToggleReminders: (Boolean) -> Unit = {},
    onOpenOperationsHub: () -> Unit = {},
    onExportBackup: () -> Unit = {},
    onImportBackup: () -> Unit = {},
    cloudSignedInEmail: String? = null,
    cloudSyncInProgress: Boolean = false,
    cloudSyncStatusText: String? = null,
    onCloudSignIn: () -> Unit = {},
    onCloudSyncNow: () -> Unit = {},
    onCloudSignOut: () -> Unit = {},
    buildMetadata: AppBuildMetadata = AppBuildMetadata("Sonali Medical", "1.0", 1L, "com.aistudio.sonalimedical.kpmxqr"),
    isSharingApk: Boolean = false,
    onShareAppApk: () -> Unit = {},
    onOpenInstallGuide: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val opsStrings = operationsStringsFor(language)
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("settings_tab_screen"),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        SettingsContentColumn(
            isDarkTheme = isDarkTheme,
            language = language,
            layoutTheme = layoutTheme,
            thermalPaperWidth = thermalPaperWidth,
            strings = strings,
            onToggleTheme = onToggleTheme,
            onSelectLanguage = onSelectLanguage,
            onSelectLayoutTheme = onSelectLayoutTheme,
            onSelectThermalPaperWidth = onSelectThermalPaperWidth,
        )

        val extendedColors = LocalSonaliColors.current
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = extendedColors.tabletPalette.containerBg,
            border = BorderStroke(1.dp, extendedColors.tabletPalette.border),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_payment_qr_preview"),
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Icon(
                    imageVector = Icons.Rounded.QrCode2,
                    contentDescription = strings.shopPaymentConfigTitle,
                    tint = extendedColors.tabletPalette.accentInk,
                )
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        text = strings.shopPaymentConfigTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.tabletPalette.accentInk,
                    )
                    Text(
                        text = strings.shopPaymentConfigBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(16.dp),
            color = extendedColors.badgePositiveBg.copy(alpha = 0.35f),
            border = BorderStroke(1.dp, extendedColors.badgePositiveText.copy(alpha = 0.3f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Eco,
                        contentDescription = strings.ecoDesignSystemTitle,
                        tint = extendedColors.badgePositiveText,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = strings.ecoDesignSystemTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = extendedColors.badgePositiveText,
                        )
                        Text(
                            text = strings.ecoDesignSystemSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
                OutlinedButton(
                    onClick = onOpenEcoDesignSystem,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, extendedColors.badgePositiveText.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("open_eco_design_system_btn"),
                ) {
                    Text(
                        text = strings.openEcoDesignSystemAction,
                        fontWeight = FontWeight.Bold,
                        color = extendedColors.badgePositiveText,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = extendedColors.badgePositiveText,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
        }

        // Local Reminders Preference + Operations Hub
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extendedColors.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.NotificationsActive,
                            contentDescription = opsStrings.remindersPrefTitle,
                            tint = MaterialTheme.colorScheme.primary,
                        )
                        Column {
                            Text(
                                text = opsStrings.remindersPrefTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = opsStrings.remindersPrefSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = extendedColors.mutedLabel,
                            )
                        }
                    }
                    Switch(
                        checked = remindersEnabled,
                        onCheckedChange = onToggleReminders,
                        modifier = Modifier.testTag("settings_reminders_switch"),
                    )
                }

                OutlinedButton(
                    onClick = onOpenOperationsHub,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("settings_open_operations_hub_btn"),
                ) {
                    Icon(Icons.Rounded.Hub, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(opsStrings.openOperationsHub, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Encrypted Offline Backup (.smhbak)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, extendedColors.cardBorder),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = opsStrings.backupSectionTitle,
                        tint = extendedColors.priceHighlight,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = opsStrings.backupSectionTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = opsStrings.backupSectionSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = extendedColors.mutedLabel,
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Button(
                        onClick = onExportBackup,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("settings_export_backup_btn"),
                    ) {
                        Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(opsStrings.exportBackupAction, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    OutlinedButton(
                        onClick = onImportBackup,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("settings_import_backup_btn"),
                    ) {
                        Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(opsStrings.importBackupAction, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }

        // Optional Firebase Cloud Sync (Google Sign-In)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = extendedColors.inputWellBg,
            border = BorderStroke(1.dp, extendedColors.cardBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("settings_cloud_sync_card"),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = if (cloudSignedInEmail != null) Icons.Rounded.CloudDone else Icons.Rounded.CloudSync,
                        contentDescription = opsStrings.cloudSyncTitle,
                        tint = if (cloudSignedInEmail != null) extendedColors.badgePositiveText else MaterialTheme.colorScheme.primary,
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = opsStrings.cloudSyncTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        )
                        Text(
                            text = cloudSignedInEmail ?: opsStrings.cloudSyncSubtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (cloudSignedInEmail != null) extendedColors.badgePositiveText else extendedColors.mutedLabel,
                        )
                        if (!cloudSyncStatusText.isNullOrBlank()) {
                            Text(
                                text = cloudSyncStatusText,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.testTag("settings_cloud_sync_status"),
                            )
                        }
                    }
                }
                if (cloudSignedInEmail == null) {
                    Button(
                        onClick = onCloudSignIn,
                        enabled = !cloudSyncInProgress,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("settings_cloud_sign_in_btn"),
                    ) {
                        Text(opsStrings.signInGoogleAction, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onCloudSyncNow,
                            enabled = !cloudSyncInProgress,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("settings_cloud_sync_btn"),
                        ) {
                            Text(opsStrings.syncNowAction, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onCloudSignOut,
                            enabled = !cloudSyncInProgress,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("settings_cloud_sign_out_btn"),
                        ) {
                            Text(opsStrings.signOutAction, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        SettingsDistributionCard(
            buildMetadata = buildMetadata,
            language = language,
            isSharingApk = isSharingApk,
            onShareAppApk = onShareAppApk,
            onOpenInstallGuide = onOpenInstallGuide,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CompanyOrdersPreviewSheet(
    strings: LocalizedStrings,
    language: AppLanguage = AppLanguage.EN,
    onOpenOperationsHub: () -> Unit = {},
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = LocalSonaliColors.current
    val companies = remember {
        listOf(
            "Beximco Pharmaceuticals" to true,
            "Square Pharmaceuticals" to false,
            "Incepta Pharmaceuticals" to false,
            "Renata PLC" to false,
            "Healthcare Pharmaceuticals" to false,
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp)
                .testTag("company_orders_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.companyOrdersTitle,
                        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = strings.companyOrdersSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.mutedLabel,
                    )
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = extendedColors.tabletPalette.containerBg,
                    border = BorderStroke(1.dp, extendedColors.tabletPalette.border),
                ) {
                    Text(
                        text = strings.stepTwoPreviewBadge,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = extendedColors.tabletPalette.accentInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    )
                }
            }

            Text(
                text = strings.beximcoQuickPickNote,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = extendedColors.priceHighlight,
            )

            companies.forEach { (companyName, highlighted) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (highlighted) extendedColors.badgePositiveBg.copy(alpha = 0.5f) else extendedColors.inputWellBg,
                    border = BorderStroke(
                        width = if (highlighted) 1.5.dp else 1.dp,
                        color = if (highlighted) extendedColors.priceHighlight else extendedColors.cardBorder,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalShipping,
                            contentDescription = companyName,
                            tint = if (highlighted) extendedColors.priceHighlight else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = companyName,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onDismiss()
                    onOpenOperationsHub()
                },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("company_orders_open_hub_btn"),
            ) {
                Icon(Icons.Rounded.Hub, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = operationsStringsFor(language).openOperationsHub,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MedicineCatalogSheet(
    catalogMedicines: List<CatalogMedicine>,
    cartQuantityById: Map<Long, Int>,
    language: AppLanguage,
    strings: LocalizedStrings,
    onAddToBill: (CatalogMedicine) -> Unit,
    onEditMedicine: (CatalogMedicine) -> Unit,
    onOpenAddProduct: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = LocalSonaliColors.current
    var query by remember { mutableStateOf("") }
    val filtered = remember(catalogMedicines, query) {
        val q = query.trim()
        if (q.isEmpty()) catalogMedicines
        else catalogMedicines.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.formattedPower.contains(q, ignoreCase = true) ||
                it.barcode.contains(q, ignoreCase = true)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(bottom = 26.dp)
                .testTag("medicine_catalog_sheet"),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${strings.medicineListTitle} (${formatLocalizedInt(catalogMedicines.size, language)})",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onOpenAddProduct(query.trim()) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extendedColors.brightAddBg,
                        contentColor = extendedColors.brightAddText,
                    ),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("catalog_sheet_add_btn"),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.emptyCartAddAction, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchMedicinesHint, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = extendedColors.inputWellBg,
                    unfocusedContainerColor = extendedColors.inputWellBg,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalog_sheet_search_input"),
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 420.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                items(filtered, key = { "cat_sheet_${it.id}" }) { medicine ->
                    CatalogSearchResultRow(
                        medicine = medicine,
                        inCartQuantity = cartQuantityById[medicine.id],
                        language = language,
                        strings = strings,
                        onAdd = { onAddToBill(medicine) },
                        onEdit = { onEditMedicine(medicine) },
                    )
                }
            }
        }
    }
}
