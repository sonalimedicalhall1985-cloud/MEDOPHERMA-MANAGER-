package com.example.ui.billing.components

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.ViewList
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.domain.AppLanguage
import com.example.domain.CustomerInfo
import com.example.domain.PosLayoutTheme
import com.example.ui.billing.LocalizedStrings
import com.example.ui.billing.formatLocalizedCurrency
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.billing.localizeDigits
import com.example.ui.theme.LocalLayoutThemeSpec
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun rememberFormattedSystemTime(
    includeYear: Boolean = true,
    timeOnly: Boolean = false,
    language: AppLanguage = AppLanguage.BN,
): String {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    DisposableEffect(context, lifecycleOwner) {
        val receiver = object : BroadcastReceiver() {
            override fun onReceive(ctx: Context?, intent: Intent?) {
                nowMillis = System.currentTimeMillis()
            }
        }
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_TIME_TICK)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
            addAction(Intent.ACTION_DATE_CHANGED)
        }
        ContextCompat.registerReceiver(
            context,
            receiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED,
        )

        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                nowMillis = System.currentTimeMillis()
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)

        onDispose {
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
            runCatching { context.unregisterReceiver(receiver) }
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            val current = System.currentTimeMillis()
            nowMillis = current
            val millisUntilNextMinute = (60_000L - (current % 60_000L)).coerceIn(1_000L, 60_000L)
            delay(millisUntilNextMinute)
        }
    }

    return remember(nowMillis, includeYear, timeOnly, language) {
        val pattern = when {
            timeOnly -> "hh:mm a"
            includeYear -> "hh:mm a • dd MMM yyyy"
            else -> "hh:mm a • dd MMM"
        }
        val raw = SimpleDateFormat(pattern, Locale.US).format(Date(nowMillis))
        localizeDigits(raw, language)
    }
}

@Composable
fun TopTotalBar(
    subtotalCents: Long,
    itemCount: Int,
    customer: CustomerInfo,
    editingInvoiceNumber: String?,
    layoutTheme: PosLayoutTheme,
    isDarkTheme: Boolean,
    language: AppLanguage,
    strings: LocalizedStrings,
    onSelectLanguage: (AppLanguage) -> Unit,
    onCycleLayoutTheme: () -> Unit,
    onToggleTheme: () -> Unit,
    onOpenCustomerEdit: () -> Unit,
    onCancelEdit: () -> Unit,
    onOpenFinishSheet: () -> Unit,
    onOpenDashboard: () -> Unit,
    onOpenHistory: () -> Unit,
    pendingJobsCount: Int = 0,
    onOpenJobs: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val layoutSpec = LocalLayoutThemeSpec.current

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("top_total_bar"),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        tonalElevation = 4.dp,
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
            val widthBand = widthBandFor(maxWidth)
            val isNarrow = widthBand == ScreenWidthBand.NARROW
            val systemTimeText = rememberFormattedSystemTime(
                includeYear = maxWidth >= 440.dp,
                timeOnly = isNarrow,
                language = language,
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                // Deep Blue Brand Utility Header Strip: Store Name + BN|EN + Dark Toggle
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    extendedColors.headerPrimaryBg,
                                    extendedColors.headerSubtleSurface,
                                ),
                            ),
                        )
                        .padding(horizontal = if (isNarrow) 10.dp else 14.dp, vertical = 6.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = strings.storeTitle,
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (isNarrow) 12.sp else 14.sp,
                            ),
                            color = extendedColors.headerPrimaryContent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )

                        HeaderLanguageTogglePill(
                            language = language,
                            onSelectLanguage = onSelectLanguage,
                            testTagName = "header_lang_toggle",
                        )

                        HeaderThemeTogglePill(
                            isDarkTheme = isDarkTheme,
                            contentDescription = strings.toggleThemeCd,
                            testTagName = "top_theme_toggle_btn",
                            onToggle = onToggleTheme,
                        )
                    }
                }

                // Secondary Controls Strip: Layout Mode Switcher + Live Clock + Quick History/Dashboard
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = if (isNarrow) 8.dp else 12.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    val (layoutIcon, layoutLabel) = when (layoutTheme) {
                        PosLayoutTheme.COMPACT_LIST -> Icons.AutoMirrored.Rounded.ViewList to strings.layoutCompactShort
                        PosLayoutTheme.TWO_COLUMN_GRID -> Icons.Rounded.GridView to strings.layoutGridShort
                        PosLayoutTheme.QUICK_COUNTER -> Icons.Rounded.Bolt to strings.layoutCounterShort
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .defaultMinSize(minHeight = 48.dp)
                                .clip(RoundedCornerShape(50))
                                .clickable(
                                    onClickLabel = stringResource(R.string.cd_switch_layout),
                                    onClick = onCycleLayoutTheme,
                                )
                                .testTag("layout_switcher_button"),
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = layoutSpec.badgeAccent.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, layoutSpec.badgeAccent.copy(alpha = 0.48f)),
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                ) {
                                    Icon(
                                        imageVector = layoutIcon,
                                        contentDescription = stringResource(R.string.cd_switch_layout),
                                        tint = layoutSpec.badgeAccent,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = layoutLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp,
                                        ),
                                        color = layoutSpec.badgeAccent,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = extendedColors.inputWellBg,
                            border = BorderStroke(1.dp, extendedColors.cardBorder),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = extendedColors.priceHighlight,
                                    modifier = Modifier.size(13.dp),
                                )
                                Text(
                                    text = systemTimeText,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = NumericMonoFontFamily,
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.sp,
                                    ),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    modifier = Modifier.testTag("dashboard_system_time"),
                                )
                            }
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        IconButton(
                            onClick = onOpenJobs,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("top_jobs_button"),
                        ) {
                            BadgedBox(
                                badge = {
                                    if (pendingJobsCount > 0) {
                                        Badge(
                                            containerColor = extendedColors.badgeDueBg,
                                            contentColor = extendedColors.badgeDueText,
                                        ) {
                                            Text(
                                                text = formatLocalizedInt(pendingJobsCount, language),
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                            )
                                        }
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AssignmentTurnedIn,
                                    contentDescription = if (language == AppLanguage.BN) "স্মার্ট জবস" else "Smart Jobs",
                                    tint = extendedColors.priceHighlight,
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenDashboard,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("open_dashboard_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Dashboard,
                                contentDescription = stringResource(R.string.cd_advance_dashboard),
                                tint = extendedColors.priceHighlight,
                            )
                        }

                        IconButton(
                            onClick = onOpenHistory,
                            modifier = Modifier
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .testTag("open_history_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = stringResource(R.string.cd_history_notifications),
                                tint = extendedColors.mutedLabel,
                            )
                        }
                    }
                }

                HorizontalDivider(
                    thickness = 1.dp,
                    color = extendedColors.cardBorder.copy(alpha = 0.6f),
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = itemCount > 0, onClick = onOpenFinishSheet)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                            .testTag("total_payable_text"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = strings.totalLabel,
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                ),
                                color = extendedColors.mutedLabel,
                            )
                            if (!editingInvoiceNumber.isNullOrBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = extendedColors.warningAccent.copy(alpha = 0.2f),
                                    border = BorderStroke(1.dp, extendedColors.warningAccent.copy(alpha = 0.6f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable(onClick = onCancelEdit)
                                        .testTag("editing_invoice_badge"),
                                ) {
                                    Text(
                                        text = "${strings.editingInvoiceBanner(localizeDigits(editingInvoiceNumber, language))} ✕",
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = extendedColors.warningAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            } else if (customer.name.isNotBlank()) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = extendedColors.pillBackground,
                                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable(onClick = onOpenCustomerEdit)
                                        .testTag("top_customer_pill"),
                                ) {
                                    Text(
                                        text = customer.name,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = extendedColors.tabletPalette.containerBg,
                                    border = BorderStroke(1.dp, extendedColors.tabletPalette.border),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable(onClick = onOpenCustomerEdit)
                                        .testTag("top_customer_pill"),
                                ) {
                                    Text(
                                        text = strings.tapToEditCustomerHint,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = extendedColors.tabletPalette.accentInk,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Text(
                            text = formatLocalizedCurrency(subtotalCents, language),
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (isNarrow) 22.sp else 26.sp,
                            ),
                            color = extendedColors.priceHighlight,
                            maxLines = 1,
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Button(
                        onClick = onOpenFinishSheet,
                        enabled = itemCount > 0,
                        shape = RoundedCornerShape(14.dp),
                        contentPadding = PaddingValues(
                            horizontal = if (isNarrow) 12.dp else 16.dp,
                            vertical = 10.dp,
                        ),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = extendedColors.brightAddBg,
                            contentColor = extendedColors.brightAddText,
                            disabledContainerColor = extendedColors.brightAddDisabledBg,
                            disabledContentColor = extendedColors.mutedLabel,
                        ),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 48.dp)
                            .testTag("finish_bill_button"),
                    ) {
                        Text(
                            text = strings.finishBillButton,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = if (isNarrow) 13.sp else 15.sp,
                            ),
                            maxLines = 1,
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StickyCurrentBillBar(
    itemCount: Int,
    subtotalCents: Long,
    language: AppLanguage,
    strings: LocalizedStrings,
    onOpenFinishSheet: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = extendedColors.headerPrimaryBg,
        tonalElevation = 6.dp,
        shadowElevation = 4.dp,
        modifier = modifier
            .fillMaxWidth()
            .testTag("sticky_current_bill_bar"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f),
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    modifier = Modifier.size(36.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = strings.currentBillTitle,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            text = strings.currentBillTitle,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.18f),
                        ) {
                            Text(
                                text = strings.itemsCountLabel(formatLocalizedInt(itemCount, language)),
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                ),
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                            )
                        }
                    }
                    Text(
                        text = formatLocalizedCurrency(subtotalCents, language),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = NumericMonoFontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp,
                        ),
                        color = Color.White,
                        maxLines = 1,
                        modifier = Modifier.testTag("sticky_bill_total"),
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Button(
                onClick = onOpenFinishSheet,
                enabled = itemCount > 0,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extendedColors.brightAddBg,
                    contentColor = extendedColors.brightAddText,
                    disabledContainerColor = Color.White.copy(alpha = 0.16f),
                    disabledContentColor = Color.White.copy(alpha = 0.5f),
                ),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("sticky_checkout_btn"),
            ) {
                Text(
                    text = strings.checkoutPrintAction,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}
