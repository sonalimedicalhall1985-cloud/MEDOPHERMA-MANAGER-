package com.example.ui.billing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.automirrored.rounded.AssignmentReturn
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AppLanguage
import com.example.domain.BillingCalculator
import com.example.domain.CatalogMedicine
import com.example.domain.DecryptedInvoice
import com.example.domain.MedicineForm
import com.example.domain.PosLayoutTheme
import com.example.domain.ThermalPaperWidth
import com.example.ui.billing.LocalizedStrings
import com.example.ui.billing.formatLocalizedCurrency
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.billing.localizeDigits
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ExitBillConfirmDialog(
    strings: LocalizedStrings,
    onConfirmExit: () -> Unit,
    onDismissStay: () -> Unit,
) {
    val extendedColors = LocalSonaliColors.current
    AlertDialog(
        onDismissRequest = onDismissStay,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = strings.exitConfirmTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("exit_confirm_title"),
            )
        },
        text = {
            Text(
                text = strings.exitConfirmBody,
                style = MaterialTheme.typography.bodyMedium,
                color = extendedColors.mutedLabel,
            )
        },
        confirmButton = {
            Button(
                onClick = onConfirmExit,
                colors = ButtonDefaults.buttonColors(
                    containerColor = extendedColors.badgeDueText,
                    contentColor = extendedColors.stepperButtonContent,
                ),
                modifier = Modifier.testTag("exit_confirm_yes_button"),
            ) {
                Text(strings.exitConfirmYes, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onDismissStay,
                border = BorderStroke(1.dp, extendedColors.priceHighlight),
                modifier = Modifier.testTag("exit_confirm_no_button"),
            ) {
                Text(
                    text = strings.exitConfirmNo,
                    color = extendedColors.priceHighlight,
                    fontWeight = FontWeight.Bold,
                )
            }
        },
    )
}

@Composable
fun CatalogSearchResultRow(
    medicine: CatalogMedicine,
    inCartQuantity: Int?,
    language: AppLanguage,
    strings: LocalizedStrings,
    onAdd: () -> Unit,
    onEdit: (() -> Unit)? = null,
    tagPrefix: String = "catalog_row",
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val formLabel = when (medicine.formType) {
        MedicineForm.TABLET -> strings.formTablet
        MedicineForm.CAPSULE -> strings.formCapsule
        MedicineForm.SYRUP -> strings.formSyrup
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onAdd)
            .testTag("${tagPrefix}_${medicine.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f),
            ) {
                ProductThumbnail(
                    imagePath = medicine.imagePath,
                    formType = medicine.formType,
                    contentDescription = formLabel,
                    size = 40.dp,
                    cornerRadius = 10.dp,
                    testTagName = "${tagPrefix}_thumb_${medicine.id}",
                )
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = medicine.name,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        if (medicine.formattedPower.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = extendedColors.pillBackground,
                            ) {
                                Text(
                                    text = localizeDigits(medicine.formattedPower, language),
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = NumericMonoFontFamily,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                    color = extendedColors.badgePositiveText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                )
                            }
                        }
                    }
                    if (medicine.barcode.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = medicine.barcode,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = NumericMonoFontFamily,
                            ),
                            color = extendedColors.mutedLabel,
                            maxLines = 1,
                        )
                    }
                    if (inCartQuantity != null && inCartQuantity > 0) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${strings.unitPiece}: ${formatLocalizedInt(inCartQuantity, language)} (${localizeDigits("+10", language)})",
                            style = MaterialTheme.typography.labelSmall,
                            color = extendedColors.priceHighlight,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = formatLocalizedCurrency(medicine.sellingPriceCents, language),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = NumericMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = extendedColors.priceHighlight,
                )
                if (onEdit != null) {
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                            .testTag("edit_catalog_btn_${medicine.id}"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = strings.editMedicineCd,
                            tint = extendedColors.mutedLabel,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                } else {
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extendedColors.brightAddBg,
                    modifier = Modifier.size(44.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = strings.addProductCd,
                            tint = extendedColors.brightAddText,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistoryAnalyticsBottomSheet(
    invoices: List<DecryptedInvoice>,
    isDarkTheme: Boolean,
    language: AppLanguage,
    strings: LocalizedStrings,
    onToggleTheme: () -> Unit,
    onOpenSettings: () -> Unit,
    onResumeDraft: (DecryptedInvoice) -> Unit,
    onCollectDue: (DecryptedInvoice) -> Unit,
    onEditInvoice: (DecryptedInvoice) -> Unit,
    onReturnInvoice: (DecryptedInvoice) -> Unit,
    onCallInvoice: (DecryptedInvoice) -> Unit,
    onWhatsAppInvoice: (DecryptedInvoice) -> Unit,
    onSmsInvoice: (DecryptedInvoice) -> Unit,
    onPrintInvoice: (DecryptedInvoice) -> Unit,
    onShareInvoice: (DecryptedInvoice) -> Unit,
    onDeleteInvoice: (Long) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = LocalSonaliColors.current
    var showDraftsTab by remember { mutableStateOf(false) }

    val savedBills = remember(invoices) { invoices.filterNot { it.isDraft } }
    val draftBills = remember(invoices) { invoices.filter { it.isDraft } }
    val totalVolumeCents = savedBills.sumOf { it.totalNetCents }
    val displayedList = if (showDraftsTab) draftBills else savedBills

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = 920.dp,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val widthBand = widthBandFor(maxWidth)
            val isNarrow = widthBand == ScreenWidthBand.NARROW
            val isExpanded = widthBand == ScreenWidthBand.EXPANDED
            val listMaxHeight = (maxHeight * 0.52f).coerceIn(220.dp, 460.dp)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = if (isNarrow) 12.dp else 16.dp)
                    .padding(bottom = 24.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = strings.encryptionActiveTitle,
                            tint = extendedColors.priceHighlight,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = strings.historyTitle,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = if (isNarrow) 18.sp else 20.sp,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        DarkModeToggleButton(
                            isDarkTheme = isDarkTheme,
                            contentDescription = strings.toggleThemeCd,
                            testTagName = "history_theme_toggle_btn",
                            onToggle = onToggleTheme,
                        )
                        IconButton(
                            onClick = onOpenSettings,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("open_settings_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = strings.settingsTitle,
                                tint = extendedColors.mutedLabel,
                            )
                        }
                    }
                }

            Spacer(modifier = Modifier.height(8.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !showDraftsTab,
                    onClick = { showDraftsTab = false },
                    shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                    modifier = Modifier.testTag("history_tab_bills"),
                ) {
                    Text("${strings.tabSavedBills} (${formatLocalizedInt(savedBills.size, language)})")
                }
                SegmentedButton(
                    selected = showDraftsTab,
                    onClick = { showDraftsTab = true },
                    shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                    modifier = Modifier.testTag("history_tab_drafts"),
                ) {
                    Text("${strings.tabDrafts} (${formatLocalizedInt(draftBills.size, language)})")
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (!showDraftsTab) {
                if (isExpanded) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            HistoryKpiCardsRow(
                                totalVolumeCents = totalVolumeCents,
                                savedBillsCount = savedBills.size,
                                language = language,
                                strings = strings,
                                stackVertically = false,
                            )
                        }
                        if (savedBills.isNotEmpty()) {
                            Column(
                                modifier = Modifier.weight(1.3f),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = strings.recentSalesChartTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = extendedColors.mutedLabel,
                                )
                                RecentBillsBarChart(
                                    invoices = savedBills.take(7).reversed(),
                                    language = language,
                                    barColor = extendedColors.priceHighlight,
                                    trackColor = extendedColors.pillBackground,
                                )
                            }
                        }
                    }
                } else {
                    HistoryKpiCardsRow(
                        totalVolumeCents = totalVolumeCents,
                        savedBillsCount = savedBills.size,
                        language = language,
                        strings = strings,
                        stackVertically = isNarrow,
                    )

                    if (savedBills.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = strings.recentSalesChartTitle,
                            style = MaterialTheme.typography.labelLarge,
                            color = extendedColors.mutedLabel,
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        RecentBillsBarChart(
                            invoices = savedBills.take(7).reversed(),
                            language = language,
                            barColor = extendedColors.priceHighlight,
                            trackColor = extendedColors.pillBackground,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            if (displayedList.isEmpty()) {
                Text(
                    text = if (showDraftsTab) strings.noDraftsMessage else strings.noHistoryMessage,
                    style = MaterialTheme.typography.bodyMedium,
                    color = extendedColors.mutedLabel,
                    modifier = Modifier.padding(vertical = 24.dp),
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = listMaxHeight),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(displayedList, key = { it.id }) { invoice ->
                        val dateText = localizeDigits(
                            SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(invoice.createdAt)),
                            language,
                        )
                        val customerDisplay = invoice.customer.name.ifBlank { strings.walkInCustomerDefault }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = extendedColors.inputWellBg,
                            border = BorderStroke(1.dp, extendedColors.cardBorder),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = "$customerDisplay • ${invoice.invoiceNumber}",
                                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                            if (invoice.isCashLocked) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = extendedColors.badgePositiveBg,
                                                    modifier = Modifier.testTag("cash_locked_badge_${invoice.id}"),
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.Lock,
                                                            contentDescription = strings.cashLockedBadge,
                                                            tint = extendedColors.badgePositiveText,
                                                            modifier = Modifier.size(11.dp),
                                                        )
                                                        Text(
                                                            text = strings.cashLockedBadge,
                                                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                            color = extendedColors.badgePositiveText,
                                                        )
                                                    }
                                                }
                                            }
                                            if (invoice.isReturned) {
                                                Surface(
                                                    shape = RoundedCornerShape(50),
                                                    color = extendedColors.warningAccent.copy(alpha = 0.2f),
                                                ) {
                                                    Text(
                                                        text = strings.returnedBadge,
                                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                        color = extendedColors.warningAccent,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = buildString {
                                                append("$dateText • ${strings.itemsCountLabel(formatLocalizedInt(invoice.items.size, language))}")
                                                if (invoice.customer.mobile.isNotBlank()) {
                                                    append(" • ${localizeDigits(invoice.customer.mobile, language)}")
                                                }
                                                if (!invoice.isDraft && invoice.dueCents > 0L) {
                                                    append(" • ${strings.dueLabel}: ${formatLocalizedCurrency(invoice.dueCents, language)}")
                                                }
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (!invoice.isDraft && invoice.dueCents > 0L) extendedColors.badgeDueText else extendedColors.mutedLabel,
                                        )
                                    }
                                    Text(
                                        text = formatLocalizedCurrency(invoice.totalNetCents, language),
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = NumericMonoFontFamily,
                                            fontWeight = FontWeight.Bold,
                                        ),
                                        color = extendedColors.priceHighlight,
                                    )
                                }

                                // Invoice Edit / Due Collect / Return row for Saved Bills (or Resume for Drafts)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (invoice.isDraft) {
                                        TextButton(
                                            onClick = { onResumeDraft(invoice) },
                                            modifier = Modifier.testTag("resume_draft_${invoice.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.PlayArrow,
                                                contentDescription = strings.resumeDraft,
                                                tint = extendedColors.priceHighlight,
                                                modifier = Modifier.size(18.dp),
                                            )
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                text = strings.resumeDraft,
                                                color = extendedColors.priceHighlight,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    } else {
                                        if (invoice.dueCents > 0L) {
                                            TextButton(
                                                onClick = { onCollectDue(invoice) },
                                                modifier = Modifier.testTag("history_collect_due_${invoice.id}"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Payments,
                                                    contentDescription = strings.collectDueAction,
                                                    tint = extendedColors.badgePositiveText,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = strings.collectDueAction,
                                                    color = extendedColors.badgePositiveText,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                )
                                            }
                                        }
                                        if (!invoice.isCashLocked) {
                                            TextButton(
                                                onClick = { onEditInvoice(invoice) },
                                                modifier = Modifier.testTag("edit_invoice_${invoice.id}"),
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Edit,
                                                    contentDescription = strings.editInvoiceAction,
                                                    tint = extendedColors.priceHighlight,
                                                    modifier = Modifier.size(16.dp),
                                                )
                                                Spacer(modifier = Modifier.width(3.dp))
                                                Text(
                                                    text = strings.editInvoiceAction,
                                                    color = extendedColors.priceHighlight,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                )
                                            }
                                        }
                                        TextButton(
                                            onClick = { onReturnInvoice(invoice) },
                                            modifier = Modifier.testTag("return_invoice_${invoice.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.AssignmentReturn,
                                                contentDescription = strings.returnInvoiceAction,
                                                tint = extendedColors.warningAccent,
                                                modifier = Modifier.size(16.dp),
                                            )
                                            Spacer(modifier = Modifier.width(3.dp))
                                            Text(
                                                text = strings.returnInvoiceAction,
                                                color = extendedColors.warningAccent,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                            )
                                        }
                                    }
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onCallInvoice(invoice) },
                                            modifier = Modifier.testTag("history_call_${invoice.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Call,
                                                contentDescription = strings.callAction,
                                                tint = extendedColors.priceHighlight,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        IconButton(
                                            onClick = { onWhatsAppInvoice(invoice) },
                                            modifier = Modifier.testTag("history_whatsapp_${invoice.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.Chat,
                                                contentDescription = strings.whatsAppAction,
                                                tint = extendedColors.priceHighlight,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        IconButton(
                                            onClick = { onSmsInvoice(invoice) },
                                            modifier = Modifier.testTag("history_sms_${invoice.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                                contentDescription = strings.smsAction,
                                                tint = extendedColors.priceHighlight,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        IconButton(
                                            onClick = { onPrintInvoice(invoice) },
                                            modifier = Modifier.testTag("history_print_${invoice.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Print,
                                                contentDescription = strings.printAction,
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }

                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        IconButton(
                                            onClick = { onShareInvoice(invoice) },
                                            modifier = Modifier.testTag("share_invoice_${invoice.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Share,
                                                contentDescription = strings.shareReceipt,
                                                tint = MaterialTheme.colorScheme.onSurface,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                        IconButton(
                                            onClick = { onDeleteInvoice(invoice.id) },
                                            modifier = Modifier.testTag("delete_invoice_${invoice.id}"),
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = strings.delete,
                                                tint = extendedColors.mutedLabel,
                                                modifier = Modifier.size(18.dp),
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
    }
}

@Composable
private fun HistoryKpiCardsRow(
    totalVolumeCents: Long,
    savedBillsCount: Int,
    language: AppLanguage,
    strings: LocalizedStrings,
    stackVertically: Boolean,
) {
    val extendedColors = LocalSonaliColors.current
    if (stackVertically) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Surface(
                shape = RoundedCornerShape(16.dp),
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
                    Text(
                        text = strings.totalSalesToday,
                        style = MaterialTheme.typography.labelMedium,
                        color = extendedColors.mutedLabel,
                    )
                    Text(
                        text = formatLocalizedCurrency(totalVolumeCents, language),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = extendedColors.priceHighlight,
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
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
                    Text(
                        text = strings.totalBillsCount,
                        style = MaterialTheme.typography.labelMedium,
                        color = extendedColors.mutedLabel,
                    )
                    Text(
                        text = formatLocalizedInt(savedBillsCount, language),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("history_total_bills_count"),
                    )
                }
            }
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = extendedColors.inputWellBg,
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                modifier = Modifier.weight(1f),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = strings.totalSalesToday,
                        style = MaterialTheme.typography.labelMedium,
                        color = extendedColors.mutedLabel,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatLocalizedCurrency(totalVolumeCents, language),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = extendedColors.priceHighlight,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = extendedColors.inputWellBg,
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                modifier = Modifier.weight(1f),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        text = strings.totalBillsCount,
                        style = MaterialTheme.typography.labelMedium,
                        color = extendedColors.mutedLabel,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = formatLocalizedInt(savedBillsCount, language),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.testTag("history_total_bills_count"),
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentBillsBarChart(
    invoices: List<DecryptedInvoice>,
    language: AppLanguage,
    barColor: Color,
    trackColor: Color,
) {
    val extendedColors = LocalSonaliColors.current
    val maxCents = (invoices.maxOfOrNull { it.totalNetCents } ?: 1L).coerceAtLeast(1L)
    val maxVal = maxCents.toFloat()
    val latestCents = invoices.lastOrNull()?.totalNetCents ?: 0L

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = extendedColors.inputWellBg,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Max ${formatLocalizedCurrency(maxCents, language)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = NumericMonoFontFamily,
                        fontWeight = FontWeight.SemiBold,
                    ),
                    color = extendedColors.mutedLabel,
                )
                Text(
                    text = formatLocalizedCurrency(latestCents, language),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = NumericMonoFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = barColor,
                )
            }

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp),
            ) {
                val count = invoices.size.coerceAtLeast(1)
                val gap = (size.width / (count * 3.5f)).coerceIn(6.dp.toPx(), 14.dp.toPx())
                val barWidth = ((size.width - gap * (count - 1)) / count).coerceIn(10.dp.toPx(), 42.dp.toPx())
                val startX = (size.width - (barWidth * count + gap * (count - 1))) / 2f

                invoices.forEachIndexed { idx, invoice ->
                    val x = startX + idx * (barWidth + gap)
                    drawRoundRect(
                        color = trackColor,
                        topLeft = Offset(x, 0f),
                        size = Size(barWidth, size.height),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    )
                    val fraction = (invoice.totalNetCents / maxVal).coerceIn(0.08f, 1f)
                    val barHeight = size.height * fraction
                    drawRoundRect(
                        color = barColor,
                        topLeft = Offset(x, size.height - barHeight),
                        size = Size(barWidth, barHeight),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsPrivacyBottomSheet(
    isDarkTheme: Boolean,
    language: AppLanguage,
    layoutTheme: PosLayoutTheme,
    thermalPaperWidth: ThermalPaperWidth,
    strings: LocalizedStrings,
    onToggleTheme: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectLayoutTheme: (PosLayoutTheme) -> Unit,
    onSelectThermalPaperWidth: (ThermalPaperWidth) -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp)
                .padding(bottom = 28.dp),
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
        }
    }
}

@Composable
fun SettingsContentColumn(
    isDarkTheme: Boolean,
    language: AppLanguage,
    layoutTheme: PosLayoutTheme,
    thermalPaperWidth: ThermalPaperWidth,
    strings: LocalizedStrings,
    onToggleTheme: (Boolean) -> Unit,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectLayoutTheme: (PosLayoutTheme) -> Unit,
    onSelectThermalPaperWidth: (ThermalPaperWidth) -> Unit,
) {
    val extendedColors = LocalSonaliColors.current

    Text(
        text = strings.settingsTitle,
        style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
    )

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = strings.darkModeLabel,
            style = MaterialTheme.typography.bodyLarge,
        )
        Switch(
            checked = isDarkTheme,
            onCheckedChange = onToggleTheme,
            modifier = Modifier.testTag("theme_mode_switch"),
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = strings.layoutThemeLabel,
            style = MaterialTheme.typography.bodyLarge,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = layoutTheme == PosLayoutTheme.COMPACT_LIST,
                onClick = { onSelectLayoutTheme(PosLayoutTheme.COMPACT_LIST) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 3),
                icon = {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ViewList,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                modifier = Modifier.testTag("layout_theme_compact_list"),
            ) {
                Text(strings.layoutCompactShort, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = layoutTheme == PosLayoutTheme.TWO_COLUMN_GRID,
                onClick = { onSelectLayoutTheme(PosLayoutTheme.TWO_COLUMN_GRID) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 3),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.GridView,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                modifier = Modifier.testTag("layout_theme_two_column_grid"),
            ) {
                Text(strings.layoutGridShort, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = layoutTheme == PosLayoutTheme.QUICK_COUNTER,
                onClick = { onSelectLayoutTheme(PosLayoutTheme.QUICK_COUNTER) },
                shape = SegmentedButtonDefaults.itemShape(index = 2, count = 3),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                modifier = Modifier.testTag("layout_theme_quick_counter"),
            ) {
                Text(strings.layoutCounterShort, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = strings.languageLabel,
            style = MaterialTheme.typography.bodyLarge,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = language == AppLanguage.BN,
                onClick = { onSelectLanguage(AppLanguage.BN) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                modifier = Modifier.testTag("lang_bn_button"),
            ) {
                Text("বাংলা")
            }
            SegmentedButton(
                selected = language == AppLanguage.EN,
                onClick = { onSelectLanguage(AppLanguage.EN) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                modifier = Modifier.testTag("lang_en_button"),
            ) {
                Text("English")
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = strings.thermalPaperWidthLabel,
            style = MaterialTheme.typography.bodyLarge,
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
            SegmentedButton(
                selected = thermalPaperWidth == ThermalPaperWidth.MM_80,
                onClick = { onSelectThermalPaperWidth(ThermalPaperWidth.MM_80) },
                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Print,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                modifier = Modifier.testTag("settings_paper_80mm"),
            ) {
                Text(strings.paperWidth80mm, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            SegmentedButton(
                selected = thermalPaperWidth == ThermalPaperWidth.MM_58,
                onClick = { onSelectThermalPaperWidth(ThermalPaperWidth.MM_58) },
                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                icon = {
                    Icon(
                        imageVector = Icons.Rounded.Print,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                modifier = Modifier.testTag("settings_paper_58mm"),
            ) {
                Text(strings.paperWidth58mm, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }

    HorizontalDivider(color = extendedColors.cardBorder)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = extendedColors.badgePositiveBg.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, extendedColors.badgePositiveText.copy(alpha = 0.25f)),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = strings.encryptionActiveTitle,
                tint = extendedColors.badgePositiveText,
            )
            Column {
                Text(
                    text = strings.encryptionActiveTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = extendedColors.badgePositiveText,
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.encryptionActiveBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = extendedColors.inputWellBg,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.PrivacyTip,
                contentDescription = strings.privacyPolicyTitle,
                tint = extendedColors.mutedLabel,
            )
            Column {
                Text(
                    text = strings.privacyPolicyTitle,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = strings.privacyPolicyBody,
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.mutedLabel,
                )
            }
        }
    }
}
