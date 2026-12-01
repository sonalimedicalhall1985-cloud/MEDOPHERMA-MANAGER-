package com.example.ui.billing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.AssignmentReturn
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AppLanguage
import com.example.domain.DashboardSummary
import com.example.domain.DecryptedInvoice
import com.example.ui.billing.LocalizedStrings
import com.example.ui.billing.formatLocalizedCurrency
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.billing.localizeDigits
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdvanceDashboardBottomSheet(
    summary: DashboardSummary,
    catalogCount: Int,
    isDarkTheme: Boolean,
    language: AppLanguage,
    strings: LocalizedStrings,
    onToggleTheme: () -> Unit,
    onCallDue: (DecryptedInvoice) -> Unit,
    onSmsDue: (DecryptedInvoice) -> Unit,
    onWhatsAppDue: (DecryptedInvoice) -> Unit,
    onCollectDue: (DecryptedInvoice) -> Unit,
    onEditInvoice: (DecryptedInvoice) -> Unit,
    onReturnInvoice: (DecryptedInvoice) -> Unit,
    onOpenHistory: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        sheetMaxWidth = 920.dp,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        AdvanceDashboardContent(
            summary = summary,
            catalogCount = catalogCount,
            isDarkTheme = isDarkTheme,
            language = language,
            strings = strings,
            isInsideSheet = true,
            onToggleTheme = onToggleTheme,
            onCallDue = onCallDue,
            onSmsDue = onSmsDue,
            onWhatsAppDue = onWhatsAppDue,
            onCollectDue = onCollectDue,
            onEditInvoice = onEditInvoice,
            onReturnInvoice = onReturnInvoice,
            onOpenHistory = onOpenHistory,
        )
    }
}

@Composable
fun AdvanceDashboardContent(
    summary: DashboardSummary,
    catalogCount: Int,
    isDarkTheme: Boolean,
    language: AppLanguage,
    strings: LocalizedStrings,
    isInsideSheet: Boolean,
    onToggleTheme: () -> Unit,
    onCallDue: (DecryptedInvoice) -> Unit,
    onSmsDue: (DecryptedInvoice) -> Unit,
    onWhatsAppDue: (DecryptedInvoice) -> Unit,
    onCollectDue: (DecryptedInvoice) -> Unit,
    onEditInvoice: (DecryptedInvoice) -> Unit,
    onReturnInvoice: (DecryptedInvoice) -> Unit,
    onOpenHistory: () -> Unit,
    onOpenEcoDesignSystem: (() -> Unit)? = null,
    onOpenOperationsHub: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current

    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val widthBand = widthBandFor(maxWidth)
        val isNarrow = widthBand == ScreenWidthBand.NARROW
        val isExpanded = widthBand == ScreenWidthBand.EXPANDED
        val isCompactChips = maxWidth < 420.dp
        val liveSystemClock = rememberFormattedSystemTime(
            includeYear = !isNarrow,
            timeOnly = false,
            language = language,
        )
        val horizontalPad = if (isNarrow) 12.dp else 16.dp
        val listModifier = if (isInsideSheet) {
            val sheetContentHeightCap = (maxHeight * 0.9f).coerceAtLeast(420.dp)
            Modifier
                .fillMaxWidth()
                .heightIn(max = sheetContentHeightCap)
        } else {
            Modifier.fillMaxSize()
        }

        LazyColumn(
            modifier = listModifier.testTag("advance_dashboard_sheet"),
            contentPadding = PaddingValues(start = horizontalPad, end = horizontalPad, top = 8.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "dashboard_header") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = extendedColors.inputWellBg,
                    border = BorderStroke(1.dp, extendedColors.priceHighlight.copy(alpha = 0.35f)),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        extendedColors.priceHighlight.copy(alpha = 0.14f),
                                        Color.Transparent,
                                    ),
                                ),
                            )
                            .padding(if (isNarrow) 12.dp else 14.dp),
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = extendedColors.badgePositiveBg,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Dashboard,
                                            contentDescription = null,
                                            tint = extendedColors.priceHighlight,
                                            modifier = Modifier
                                                .padding(8.dp)
                                                .size(20.dp),
                                        )
                                    }
                                    Column {
                                        Text(
                                            text = strings.dashboardTitle,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = if (isNarrow) 15.sp else 16.sp,
                                            ),
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = strings.dashboardSubtitle,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = extendedColors.mutedLabel,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    DarkModeToggleButton(
                                        isDarkTheme = isDarkTheme,
                                        contentDescription = strings.toggleThemeCd,
                                        testTagName = "dashboard_theme_toggle_btn",
                                        onToggle = onToggleTheme,
                                    )
                                    if (!isNarrow) {
                                        EncryptionBadgePill(strings.encryptionActiveTitle)
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Schedule,
                                        contentDescription = null,
                                        tint = extendedColors.priceHighlight,
                                        modifier = Modifier.size(14.dp),
                                    )
                                    Text(
                                        text = liveSystemClock,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            fontFamily = NumericMonoFontFamily,
                                            fontWeight = FontWeight.SemiBold,
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    if (isNarrow) {
                                        EncryptionBadgePill(strings.encryptionActiveTitle)
                                    }
                                    Text(
                                        text = strings.todayBillsCountLabel(summary.todayBillCount),
                                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                        color = extendedColors.priceHighlight,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "dashboard_infographic_bento") {
                if (isExpanded) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("dashboard_expanded_bento"),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            KpiPairRow(
                                summary = summary,
                                language = language,
                                strings = strings,
                                stackVertically = false,
                            )
                            OperationalSnapshotCard(
                                summary = summary,
                                catalogCount = catalogCount,
                                language = language,
                                strings = strings,
                                useTwoByTwoChips = true,
                                onOpenHistory = onOpenHistory,
                                onOpenEcoDesignSystem = onOpenEcoDesignSystem,
                                onOpenOperationsHub = onOpenOperationsHub,
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            TotalDueHighlightCard(
                                summary = summary,
                                language = language,
                                strings = strings,
                                isNarrow = false,
                            )
                            MinimalistBreakdownInfographicCard(
                                summary = summary,
                                language = language,
                                strings = strings,
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        KpiPairRow(
                            summary = summary,
                            language = language,
                            strings = strings,
                            stackVertically = isNarrow,
                        )
                        TotalDueHighlightCard(
                            summary = summary,
                            language = language,
                            strings = strings,
                            isNarrow = isNarrow,
                        )
                        MinimalistBreakdownInfographicCard(
                            summary = summary,
                            language = language,
                            strings = strings,
                        )
                        OperationalSnapshotCard(
                            summary = summary,
                            catalogCount = catalogCount,
                            language = language,
                            strings = strings,
                            useTwoByTwoChips = isCompactChips,
                            onOpenHistory = onOpenHistory,
                            onOpenEcoDesignSystem = onOpenEcoDesignSystem,
                            onOpenOperationsHub = onOpenOperationsHub,
                        )
                    }
                }
            }

            item(key = "due_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        text = strings.dueCustomersTitle,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (summary.dueInvoices.isNotEmpty()) {
                            extendedColors.badgeDueBg
                        } else {
                            extendedColors.badgePositiveBg
                        },
                    ) {
                        Text(
                            text = formatLocalizedInt(summary.dueInvoices.size, language),
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = if (summary.dueInvoices.isNotEmpty()) {
                                extendedColors.badgeDueText
                            } else {
                                extendedColors.badgePositiveText
                            },
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                        )
                    }
                }
            }

            if (summary.dueInvoices.isEmpty()) {
                item(key = "due_empty") {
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
            } else if (isExpanded) {
                val pairs = summary.dueInvoices.chunked(2)
                items(pairs, key = { pair -> "due_row_${pair.first().id}" }) { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        pair.forEach { invoice ->
                            Box(modifier = Modifier.weight(1f)) {
                                DueCustomerReminderCard(
                                    invoice = invoice,
                                    isNarrow = false,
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
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(summary.dueInvoices, key = { "due_${it.id}" }) { invoice ->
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
private fun EncryptionBadgePill(contentDesc: String) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(50),
        color = extendedColors.badgePositiveBg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = contentDesc,
                tint = extendedColors.badgePositiveText,
                modifier = Modifier.size(12.dp),
            )
            Text(
                text = "AES",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                ),
                color = extendedColors.badgePositiveText,
            )
        }
    }
}

@Composable
private fun KpiPairRow(
    summary: DashboardSummary,
    language: AppLanguage,
    strings: LocalizedStrings,
    stackVertically: Boolean,
) {
    val extendedColors = LocalSonaliColors.current
    val rateBadge = "${formatLocalizedInt(summary.collectionPercent, language)}%"
    if (stackVertically) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            DashboardKpiCard(
                title = strings.todaySalesLabel,
                value = formatLocalizedCurrency(summary.todaySalesCents, language),
                icon = Icons.Rounded.Payments,
                accentColor = extendedColors.priceHighlight,
                containerColor = extendedColors.inputWellBg,
                borderColor = extendedColors.cardBorder,
                badgeText = strings.todayBillsCountLabel(summary.todayBillCount),
                valueTag = "dashboard_today_sales",
                modifier = Modifier.fillMaxWidth(),
            )
            DashboardKpiCard(
                title = strings.cashCollectedLabel,
                value = formatLocalizedCurrency(summary.todayCollectedCents, language),
                icon = Icons.Rounded.AccountBalanceWallet,
                accentColor = extendedColors.badgePositiveText,
                containerColor = extendedColors.inputWellBg,
                borderColor = extendedColors.cardBorder,
                badgeText = rateBadge,
                valueTag = "dashboard_cash_collected",
                modifier = Modifier.fillMaxWidth(),
            )
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            DashboardKpiCard(
                title = strings.todaySalesLabel,
                value = formatLocalizedCurrency(summary.todaySalesCents, language),
                icon = Icons.Rounded.Payments,
                accentColor = extendedColors.priceHighlight,
                containerColor = extendedColors.inputWellBg,
                borderColor = extendedColors.cardBorder,
                badgeText = strings.todayBillsCountLabel(summary.todayBillCount),
                valueTag = "dashboard_today_sales",
                modifier = Modifier.weight(1f),
            )
            DashboardKpiCard(
                title = strings.cashCollectedLabel,
                value = formatLocalizedCurrency(summary.todayCollectedCents, language),
                icon = Icons.Rounded.AccountBalanceWallet,
                accentColor = extendedColors.badgePositiveText,
                containerColor = extendedColors.inputWellBg,
                borderColor = extendedColors.cardBorder,
                badgeText = rateBadge,
                valueTag = "dashboard_cash_collected",
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun TotalDueHighlightCard(
    summary: DashboardSummary,
    language: AppLanguage,
    strings: LocalizedStrings,
    isNarrow: Boolean,
) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = if (summary.overallTotalDueCents > 0L) {
            extendedColors.badgeDueBg.copy(alpha = 0.55f)
        } else {
            extendedColors.badgePositiveBg.copy(alpha = 0.45f)
        },
        border = BorderStroke(
            1.dp,
            if (summary.overallTotalDueCents > 0L) {
                extendedColors.badgeDueText.copy(alpha = 0.45f)
            } else {
                extendedColors.badgePositiveText.copy(alpha = 0.35f)
            },
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(if (isNarrow) 12.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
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
                        imageVector = if (summary.overallTotalDueCents > 0L) {
                            Icons.Rounded.WarningAmber
                        } else {
                            Icons.Rounded.CheckCircle
                        },
                        contentDescription = null,
                        tint = if (summary.overallTotalDueCents > 0L) {
                            extendedColors.badgeDueText
                        } else {
                            extendedColors.badgePositiveText
                        },
                        modifier = Modifier.size(20.dp),
                    )
                    Column {
                        Text(
                            text = strings.totalDueLabel,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (summary.todayDueCents > 0L) {
                            Text(
                                text = "${strings.todayDueNote}: ${formatLocalizedCurrency(summary.todayDueCents, language)}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = NumericMonoFontFamily,
                                ),
                                color = extendedColors.mutedLabel,
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = formatLocalizedCurrency(summary.overallTotalDueCents, language),
                    style = MaterialTheme.typography.headlineSmall.copy(
                        fontFamily = NumericMonoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = if (isNarrow) 20.sp else 24.sp,
                    ),
                    color = if (summary.overallTotalDueCents > 0L) {
                        extendedColors.badgeDueText
                    } else {
                        extendedColors.badgePositiveText
                    },
                    modifier = Modifier.testTag("dashboard_total_due"),
                )
            }

            CollectionRatioMeter(
                collectionPercent = summary.collectionPercent,
                language = language,
                label = strings.collectionRateLabel,
                positiveColor = extendedColors.priceHighlight,
                dueColor = extendedColors.badgeDueText,
                trackColor = extendedColors.pillBackground,
            )
        }
    }
}

@Composable
private fun MinimalistBreakdownInfographicCard(
    summary: DashboardSummary,
    language: AppLanguage,
    strings: LocalizedStrings,
) {
    val extendedColors = LocalSonaliColors.current
    val totalCashAndDue = (summary.todayCollectedCents + summary.todayDueCents).coerceAtLeast(0L)
    val paidFraction = if (totalCashAndDue > 0L) {
        (summary.todayCollectedCents.toFloat() / totalCashAndDue.toFloat()).coerceIn(0f, 1f)
    } else {
        1f
    }

    val totalMixCount = (summary.todayPaikariCount + summary.todayRegularCount).coerceAtLeast(0)
    val wholesaleFraction = if (totalMixCount > 0) {
        (summary.todayPaikariCount.toFloat() / totalMixCount.toFloat()).coerceIn(0f, 1f)
    } else {
        0.5f
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = extendedColors.inputWellBg,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("dashboard_infographic_breakdown"),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = strings.infographicBreakdownTitle,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InfographicLegendLabel(
                        dotColor = extendedColors.priceHighlight,
                        label = "${strings.paidShareLabel}: ${formatLocalizedCurrency(summary.todayCollectedCents, language)}",
                    )
                    InfographicLegendLabel(
                        dotColor = extendedColors.badgeDueText,
                        label = "${strings.dueShareLabel}: ${formatLocalizedCurrency(summary.todayDueCents, language)}",
                    )
                }

                ProportionalSplitBar(
                    primaryFraction = paidFraction,
                    primaryColor = extendedColors.priceHighlight,
                    secondaryColor = if (totalCashAndDue > 0L) {
                        extendedColors.badgeDueText.copy(alpha = 0.8f)
                    } else {
                        extendedColors.pillBackground
                    },
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = strings.wholesaleMixLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = extendedColors.mutedLabel,
                    )
                    Text(
                        text = "${strings.wholesaleShortLabel(summary.todayPaikariCount)} • ${strings.regularShortLabel(summary.todayRegularCount)}",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.SemiBold,
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                }

                ProportionalSplitBar(
                    primaryFraction = wholesaleFraction,
                    primaryColor = extendedColors.warningAccent,
                    secondaryColor = if (totalMixCount > 0) {
                        extendedColors.badgePositiveText.copy(alpha = 0.75f)
                    } else {
                        extendedColors.pillBackground
                    },
                )
            }
        }
    }
}

@Composable
private fun InfographicLegendLabel(
    dotColor: Color,
    label: String,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(dotColor, CircleShape),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = NumericMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ProportionalSplitBar(
    primaryFraction: Float,
    primaryColor: Color,
    secondaryColor: Color,
) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(8.dp),
    ) {
        val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
        drawRoundRect(
            color = secondaryColor,
            topLeft = Offset.Zero,
            size = Size(size.width, size.height),
            cornerRadius = radius,
        )
        val clamped = primaryFraction.coerceIn(0f, 1f)
        if (clamped > 0f) {
            drawRoundRect(
                color = primaryColor,
                topLeft = Offset.Zero,
                size = Size(size.width * clamped, size.height),
                cornerRadius = radius,
            )
        }
    }
}

@Composable
private fun OperationalSnapshotCard(
    summary: DashboardSummary,
    catalogCount: Int,
    language: AppLanguage,
    strings: LocalizedStrings,
    useTwoByTwoChips: Boolean,
    onOpenHistory: () -> Unit,
    onOpenEcoDesignSystem: (() -> Unit)? = null,
    onOpenOperationsHub: (() -> Unit)? = null,
) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = extendedColors.inputWellBg,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (useTwoByTwoChips) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DashboardStatChip(
                        text = strings.wholesaleShortLabel(summary.todayPaikariCount),
                        modifier = Modifier.weight(1f),
                    )
                    DashboardStatChip(
                        text = strings.regularShortLabel(summary.todayRegularCount),
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DashboardStatChip(
                        text = strings.draftsShortLabel(summary.draftBillsCount),
                        modifier = Modifier.weight(1f),
                    )
                    DashboardStatChip(
                        text = strings.catalogShortLabel(catalogCount),
                        modifier = Modifier.weight(1f),
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DashboardStatChip(
                        text = strings.wholesaleShortLabel(summary.todayPaikariCount),
                        modifier = Modifier.weight(1f),
                    )
                    DashboardStatChip(
                        text = strings.regularShortLabel(summary.todayRegularCount),
                        modifier = Modifier.weight(1f),
                    )
                    DashboardStatChip(
                        text = strings.draftsShortLabel(summary.draftBillsCount),
                        modifier = Modifier.weight(1f),
                    )
                    DashboardStatChip(
                        text = strings.catalogShortLabel(catalogCount),
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenHistory,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("dashboard_open_history_btn"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.History,
                    contentDescription = null,
                    tint = extendedColors.priceHighlight,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${strings.openHistoryAndDrafts} (${formatLocalizedInt(summary.savedBillsCount, language)})",
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (onOpenOperationsHub != null) {
                OutlinedButton(
                    onClick = onOpenOperationsHub,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("dashboard_open_operations_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Hub,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (language == AppLanguage.BN) "অপারেশনস হাব" else "Open Operations Hub",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            if (onOpenEcoDesignSystem != null) {
                OutlinedButton(
                    onClick = onOpenEcoDesignSystem,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, extendedColors.badgePositiveText.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("dashboard_open_eco_design_btn"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Eco,
                        contentDescription = null,
                        tint = extendedColors.badgePositiveText,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = strings.openEcoDesignSystemAction,
                        fontWeight = FontWeight.Bold,
                        color = extendedColors.badgePositiveText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun DashboardKpiCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    borderColor: Color,
    badgeText: String,
    valueTag: String,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp),
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = extendedColors.pillBackground,
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = accentColor,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                color = extendedColors.mutedLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontFamily = NumericMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                ),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag(valueTag),
            )
        }
    }
}

@Composable
private fun CollectionRatioMeter(
    collectionPercent: Int,
    language: AppLanguage,
    label: String,
    positiveColor: Color,
    dueColor: Color,
    trackColor: Color,
) {
    val fraction = (collectionPercent.coerceIn(0, 100)) / 100f
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = LocalSonaliColors.current.mutedLabel,
            )
            Text(
                text = "${formatLocalizedInt(collectionPercent, language)}%",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontFamily = NumericMonoFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = if (collectionPercent >= 80) positiveColor else dueColor,
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp),
        ) {
            val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
            drawRoundRect(
                color = trackColor,
                topLeft = Offset.Zero,
                size = Size(size.width, size.height),
                cornerRadius = radius,
            )
            if (fraction > 0f) {
                drawRoundRect(
                    color = if (collectionPercent >= 80) positiveColor else dueColor,
                    topLeft = Offset.Zero,
                    size = Size(size.width * fraction, size.height),
                    cornerRadius = radius,
                )
            }
        }
    }
}

@Composable
private fun DashboardStatChip(
    text: String,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = extendedColors.pillBackground,
        modifier = modifier,
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = NumericMonoFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.sp,
            ),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        )
    }
}

@Composable
internal fun DueCustomerReminderCard(
    invoice: DecryptedInvoice,
    isNarrow: Boolean,
    language: AppLanguage,
    strings: LocalizedStrings,
    onCall: () -> Unit,
    onSms: () -> Unit,
    onWhatsApp: () -> Unit,
    onCollectDue: () -> Unit,
    onEditInvoice: () -> Unit,
    onReturnInvoice: () -> Unit,
) {
    val extendedColors = LocalSonaliColors.current
    val customerName = invoice.customer.name.ifBlank { strings.walkInCustomerDefault }
    val dateText = localizeDigits(
        SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(invoice.createdAt)),
        language,
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = extendedColors.inputWellBg,
        border = BorderStroke(1.dp, extendedColors.badgeDueText.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("due_card_${invoice.id}"),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = customerName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = buildString {
                            append("${invoice.invoiceNumber} • $dateText")
                            if (invoice.customer.mobile.isNotBlank()) {
                                append(" • ${localizeDigits(invoice.customer.mobile, language)}")
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.mutedLabel,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = extendedColors.badgeDueBg,
                ) {
                    Text(
                        text = "${strings.dueLabel} ${formatLocalizedCurrency(invoice.dueCents, language)}",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                        ),
                        color = extendedColors.badgeDueText,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    )
                }
            }

            if (isNarrow) {
                DueReminderActionButton(
                    icon = Icons.Rounded.Payments,
                    label = strings.collectDueAction,
                    tint = extendedColors.badgePositiveText,
                    onClick = onCollectDue,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("collect_due_${invoice.id}"),
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DueReminderActionButton(
                        icon = Icons.Rounded.Edit,
                        label = strings.editInvoiceAction,
                        tint = extendedColors.priceHighlight,
                        onClick = onEditInvoice,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("due_edit_${invoice.id}"),
                    )
                    DueReminderActionButton(
                        icon = Icons.AutoMirrored.Rounded.AssignmentReturn,
                        label = strings.returnInvoiceAction,
                        tint = extendedColors.warningAccent,
                        onClick = onReturnInvoice,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("due_return_${invoice.id}"),
                    )
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    DueReminderActionButton(
                        icon = Icons.Rounded.Payments,
                        label = strings.collectDueAction,
                        tint = extendedColors.badgePositiveText,
                        onClick = onCollectDue,
                        modifier = Modifier
                            .weight(1.2f)
                            .testTag("collect_due_${invoice.id}"),
                    )
                    DueReminderActionButton(
                        icon = Icons.Rounded.Edit,
                        label = strings.editInvoiceAction,
                        tint = extendedColors.priceHighlight,
                        onClick = onEditInvoice,
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("due_edit_${invoice.id}"),
                    )
                    DueReminderActionButton(
                        icon = Icons.AutoMirrored.Rounded.AssignmentReturn,
                        label = strings.returnInvoiceAction,
                        tint = extendedColors.warningAccent,
                        onClick = onReturnInvoice,
                        modifier = Modifier
                            .weight(0.9f)
                            .testTag("due_return_${invoice.id}"),
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (isNarrow) 4.dp else 8.dp),
            ) {
                DueReminderActionButton(
                    icon = Icons.Rounded.Call,
                    label = strings.callAction,
                    tint = extendedColors.priceHighlight,
                    onClick = onCall,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("due_call_${invoice.id}"),
                )
                DueReminderActionButton(
                    icon = Icons.AutoMirrored.Rounded.Send,
                    label = strings.smsAction,
                    tint = extendedColors.priceHighlight,
                    onClick = onSms,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("due_sms_${invoice.id}"),
                )
                DueReminderActionButton(
                    icon = Icons.AutoMirrored.Rounded.Chat,
                    label = strings.whatsAppAction,
                    tint = extendedColors.badgePositiveText,
                    onClick = onWhatsApp,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("due_whatsapp_${invoice.id}"),
                )
            }
        }
    }
}

@Composable
private fun DueReminderActionButton(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 6.dp),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = extendedColors.pillBackground.copy(alpha = 0.65f),
            contentColor = tint,
        ),
        modifier = modifier.defaultMinSize(minHeight = 48.dp),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(16.dp),
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
