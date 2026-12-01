package com.example.ui.billing.components

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.speech.RecognizerIntent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ReceiptLong
import androidx.compose.material.icons.automirrored.rounded.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AssignmentTurnedIn
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.LocalShipping
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AppLanguage
import com.example.domain.DashboardSummary
import com.example.domain.DayBookSummary
import com.example.domain.OperationsSection
import com.example.ui.billing.LocalizedStrings
import com.example.ui.billing.formatLocalizedCurrency
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.operations.DayBookQuickEntryMode
import com.example.ui.operations.HomeDayBookSummaryCard
import com.example.ui.operations.operationsStringsFor
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily

@Composable
fun HomeScreen(
    summary: DashboardSummary,
    language: AppLanguage,
    liveOnlineOrderPending: Boolean,
    strings: LocalizedStrings,
    onSearchAndOpenBill: (String) -> Unit,
    onOpenBarcodeScanner: () -> Unit,
    onCheckAndPrintOnlineOrder: () -> Unit,
    onDeliverOnlineOrder: () -> Unit,
    onOpenNewBill: () -> Unit,
    onOpenCompanyOrders: () -> Unit,
    onOpenDuesLedger: () -> Unit,
    onOpenMedicineList: () -> Unit,
    onShowMessage: (String) -> Unit,
    pendingJobsCount: Int = 0,
    alertsCount: Int = 0,
    onOpenJobs: () -> Unit = {},
    onOpenOperationsHub: (OperationsSection) -> Unit = {},
    dayBookSummary: DayBookSummary = DayBookSummary(),
    onQuickDayBookEntry: (DayBookQuickEntryMode) -> Unit = {},
    setupGuideDismissed: Boolean = false,
    onOpenInstallGuide: () -> Unit = {},
    onDismissSetupGuide: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val focusManager = LocalFocusManager.current
    var searchText by remember { mutableStateOf("") }

    val voiceSearchLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotEmpty()) {
                searchText = spoken
                onSearchAndOpenBill(spoken)
            }
        }
    }

    val estProfitCents = (summary.todaySalesCents * 18L) / 100L

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .testTag("home_screen"),
    ) {
        val isNarrow = maxWidth < 360.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = if (isNarrow) 12.dp else 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. Search Bar with Zero-Permission Voice Search + Barcode Scanner
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                tonalElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    OutlinedTextField(
                        value = searchText,
                        onValueChange = { searchText = it },
                        placeholder = {
                            Text(
                                text = strings.voiceSearchHint,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = strings.voiceSearchHint,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = extendedColors.inputWellBg,
                            unfocusedContainerColor = extendedColors.inputWellBg,
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = Color.Transparent,
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                focusManager.clearFocus()
                                onSearchAndOpenBill(searchText.trim())
                            },
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("home_search_input"),
                    )

                    Surface(
                        shape = CircleShape,
                        color = extendedColors.badgePositiveBg,
                        modifier = Modifier.size(48.dp),
                    ) {
                        IconButton(
                            onClick = {
                                val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                                    putExtra(
                                        RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                                        RecognizerIntent.LANGUAGE_MODEL_FREE_FORM,
                                    )
                                    putExtra(
                                        RecognizerIntent.EXTRA_LANGUAGE,
                                        if (language == AppLanguage.BN) "bn-BD" else "en-US",
                                    )
                                    putExtra(RecognizerIntent.EXTRA_PROMPT, strings.voiceSearchPrompt)
                                }
                                try {
                                    voiceSearchLauncher.launch(intent)
                                } catch (_: ActivityNotFoundException) {
                                    onShowMessage(strings.voiceUnavailableMessage)
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_voice_search_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Mic,
                                contentDescription = strings.voiceSearchCd,
                                tint = extendedColors.badgePositiveText,
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                        modifier = Modifier.size(48.dp),
                    ) {
                        IconButton(
                            onClick = onOpenBarcodeScanner,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_barcode_btn"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.QrCodeScanner,
                                contentDescription = strings.scanBarcodeCd,
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }
            }

            // 2. Expressive KPI Trio: Today's Sales, Order Count, Est. Profit
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HomeKpiMetricCard(
                    title = strings.todaySalesLabel,
                    value = formatLocalizedCurrency(summary.todaySalesCents, language),
                    icon = Icons.Rounded.Payments,
                    accentColor = extendedColors.priceHighlight,
                    containerBg = extendedColors.badgePositiveBg.copy(alpha = 0.45f),
                    testTag = "home_kpi_sales",
                    modifier = Modifier.weight(1f),
                )
                HomeKpiMetricCard(
                    title = strings.todayOrdersLabel,
                    value = formatLocalizedInt(summary.todayBillCount, language),
                    icon = Icons.Rounded.ShoppingBag,
                    accentColor = MaterialTheme.colorScheme.primary,
                    containerBg = extendedColors.tabletPalette.containerBg,
                    testTag = "home_kpi_orders",
                    modifier = Modifier.weight(0.75f),
                )
                HomeKpiMetricCard(
                    title = strings.estProfitLabel,
                    value = formatLocalizedCurrency(estProfitCents, language),
                    icon = Icons.AutoMirrored.Rounded.TrendingUp,
                    accentColor = extendedColors.warningAccent,
                    containerBg = extendedColors.capsulePalette.containerBg,
                    testTag = "home_kpi_profit",
                    modifier = Modifier.weight(1f),
                )
            }

            // 3. Live Online-Order Alert Card (Check & Print + Deliver)
            AnimatedVisibility(
                visible = liveOnlineOrderPending,
                enter = fadeIn() + slideInVertically(),
                exit = fadeOut(),
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    tonalElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_live_order_card"),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(
                                        MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                                        extendedColors.badgePositiveBg.copy(alpha = 0.25f),
                                    ),
                                ),
                            )
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(38.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.NotificationsActive,
                                        contentDescription = strings.liveOnlineOrderTitle,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.liveOnlineOrderTitle,
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.ExtraBold),
                                    color = MaterialTheme.colorScheme.primary,
                                )
                                Text(
                                    text = strings.liveOnlineOrderSampleCustomer,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = strings.liveOnlineOrderSampleSummary,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = extendedColors.mutedLabel,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            OutlinedButton(
                                onClick = onCheckAndPrintOnlineOrder,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("home_order_check_print_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Print,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.checkAndPrintAction,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            Button(
                                onClick = onDeliverOnlineOrder,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = extendedColors.brightAddBg,
                                    contentColor = extendedColors.brightAddText,
                                ),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("home_order_deliver_btn"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = strings.deliverAction,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }

            // 4. Quick Action 2x2 Grid
            Text(
                text = strings.quickActionsTitle,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.onBackground,
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionGridCard(
                        title = strings.quickNewBill,
                        icon = Icons.AutoMirrored.Rounded.ReceiptLong,
                        accentColor = extendedColors.brightAddBg,
                        containerColor = extendedColors.badgePositiveBg.copy(alpha = 0.5f),
                        borderColor = extendedColors.syrupPalette.border,
                        onClick = onOpenNewBill,
                        testTag = "home_quick_new_bill",
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionGridCard(
                        title = strings.quickCompanyOrders,
                        icon = Icons.Rounded.LocalShipping,
                        accentColor = MaterialTheme.colorScheme.primary,
                        containerColor = extendedColors.tabletPalette.containerBg,
                        borderColor = extendedColors.tabletPalette.border,
                        onClick = onOpenCompanyOrders,
                        testTag = "home_quick_company_orders",
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionGridCard(
                        title = strings.quickDuesLedger,
                        icon = Icons.Rounded.AccountBalanceWallet,
                        accentColor = extendedColors.badgeDueText,
                        containerColor = extendedColors.badgeDueBg.copy(alpha = 0.45f),
                        borderColor = extendedColors.badgeDueText.copy(alpha = 0.28f),
                        onClick = onOpenDuesLedger,
                        testTag = "home_quick_dues_ledger",
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionGridCard(
                        title = strings.quickMedicineList,
                        icon = Icons.Rounded.Medication,
                        accentColor = extendedColors.warningAccent,
                        containerColor = extendedColors.capsulePalette.containerBg,
                        borderColor = extendedColors.capsulePalette.border,
                        onClick = onOpenMedicineList,
                        testTag = "home_quick_medicine_list",
                        modifier = Modifier.weight(1f),
                    )
                }

                val opsStrings = operationsStringsFor(language)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    QuickActionGridCard(
                        title = if (pendingJobsCount > 0) {
                            "${opsStrings.smartJobsTitle} (${formatLocalizedInt(pendingJobsCount, language)})"
                        } else {
                            opsStrings.smartJobsTitle
                        },
                        icon = Icons.Rounded.AssignmentTurnedIn,
                        accentColor = MaterialTheme.colorScheme.primary,
                        containerColor = extendedColors.tabletPalette.containerBg,
                        borderColor = extendedColors.tabletPalette.border,
                        onClick = onOpenJobs,
                        testTag = "home_quick_smart_jobs",
                        modifier = Modifier.weight(1f),
                    )
                    QuickActionGridCard(
                        title = if (alertsCount > 0) {
                            "${opsStrings.hubTitle} (${formatLocalizedInt(alertsCount, language)})"
                        } else {
                            opsStrings.hubTitle
                        },
                        icon = Icons.Rounded.Hub,
                        accentColor = extendedColors.brightAddBg,
                        containerColor = extendedColors.badgePositiveBg.copy(alpha = 0.55f),
                        borderColor = extendedColors.syrupPalette.border,
                        onClick = { onOpenOperationsHub(OperationsSection.COMPANIES) },
                        testTag = "home_open_operations_hub_btn",
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // 5. International-Standard Daily Day-Book Card (Cash Sales [POS Excluded], Delivery Schedule, Staff Salary, Expenses)
            HomeDayBookSummaryCard(
                summary = dayBookSummary,
                language = language,
                onOpenDayBook = { onOpenOperationsHub(OperationsSection.CASHBOOK_REPORTS) },
                onQuickEntry = onQuickDayBookEntry,
                onOpenDeliverySchedule = { onOpenOperationsHub(OperationsSection.ORDERS_CALENDAR) },
            )

            if (!setupGuideDismissed) {
                HomeSetupReadinessBanner(
                    language = language,
                    onOpenGuide = onOpenInstallGuide,
                    onDismiss = onDismissSetupGuide,
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

@Composable
private fun HomeKpiMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    containerBg: Color,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        tonalElevation = 1.dp,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = containerBg,
                modifier = Modifier.size(30.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(17.dp),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = extendedColors.mutedLabel,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = NumericMonoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                ),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag(testTag),
            )
        }
    }
}

@Composable
private fun QuickActionGridCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    containerColor: Color,
    borderColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp,
        modifier = modifier
            .defaultMinSize(minHeight = 98.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.Start,
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = containerColor,
                modifier = Modifier.size(40.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accentColor,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 14.sp,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
