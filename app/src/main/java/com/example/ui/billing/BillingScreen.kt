package com.example.ui.billing

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.cloud.FirebaseAuthHelper
import com.example.cloud.FirebaseSyncManager
import com.example.data.OperationsRepository
import com.example.data.PharmacyRepository
import com.example.data.local.PharmacyDatabase
import com.example.data.preferences.AppPreferencesRepository
import com.example.domain.AppLanguage
import com.example.domain.MainDestination
import com.example.domain.OperationsSection
import com.example.notifications.ReminderNotificationScheduler
import com.example.security.EncryptedBackupManager
import com.example.security.KeystoreCryptoManager
import com.example.system.AppDistributionHelper
import com.example.system.AppShortcutRoute
import com.example.ui.billing.components.AppInstallGuideBottomSheet
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.example.ui.billing.components.AddProductBottomSheet
import com.example.ui.billing.components.AdvanceDashboardBottomSheet
import com.example.ui.billing.components.AdvanceDashboardContent
import com.example.ui.billing.components.BarcodeScannerDialog
import com.example.ui.billing.components.BottomSearchBar
import com.example.ui.billing.components.CollectDueDialog
import com.example.ui.billing.components.CompanyOrdersPreviewSheet
import com.example.ui.billing.components.CustomerDetailsScreen
import com.example.ui.billing.components.DuesLedgerTab
import com.example.ui.billing.components.DynamicBillingWorkspace
import com.example.ui.billing.components.ExitBillConfirmDialog
import com.example.ui.billing.components.FinishBillBottomSheet
import com.example.ui.billing.components.HistoryAnalyticsBottomSheet
import com.example.ui.billing.components.HomeScreen
import com.example.ui.billing.components.MedicineCatalogSheet
import com.example.ui.billing.components.ReturnInvoiceDialog
import com.example.ui.billing.components.ScreenWidthBand
import com.example.ui.billing.components.SettingsPrivacyBottomSheet
import com.example.ui.billing.components.SettingsTabContent
import com.example.ui.billing.components.SonaliBottomNavBar
import com.example.ui.billing.components.SonaliBrandHeader
import com.example.ui.billing.components.SonaliNavRail
import com.example.ui.billing.components.StickyCurrentBillBar
import com.example.ui.billing.components.TopTotalBar
import com.example.ui.billing.components.widthBandFor
import com.example.ui.ecodesign.EcoDesignSystemScreen
import com.example.ui.navigation.DashboardRoute
import com.example.ui.navigation.DuesRoute
import com.example.ui.navigation.EcoDesignSystemRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.NewBillRoute
import com.example.ui.navigation.OperationsRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.navigation.highlightedMainTab
import com.example.ui.navigation.isSubRoute
import com.example.ui.navigation.navigateToTab
import com.example.ui.navigation.toAppRoute
import com.example.ui.navigation.toMainDestination
import com.example.ui.operations.DayBookQuickEntryBottomSheet
import com.example.ui.operations.DayBookQuickEntryMode
import com.example.ui.operations.OperationsHubScreen
import com.example.ui.operations.OperationsViewModel
import com.example.ui.operations.SmartJobsSheet
import com.example.ui.operations.operationsStringsFor
import com.example.ui.theme.LocalSonaliColors
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun BillingScreen(
    viewModel: BillingViewModel,
    operationsViewModel: OperationsViewModel? = null,
    shortcutAction: String? = null,
    onShortcutActionConsumed: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val resolvedOpsViewModel = operationsViewModel ?: viewModel<OperationsViewModel>(
        factory = remember(context) {
            val db = PharmacyDatabase.getInstance(context.applicationContext)
            OperationsViewModel.Factory(
                operationsRepository = OperationsRepository(db.operationsDao()),
                pharmacyRepository = PharmacyRepository(db.pharmacyDao(), KeystoreCryptoManager()),
                preferencesRepository = AppPreferencesRepository(context.applicationContext),
            )
        },
    )
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val opsState by resolvedOpsViewModel.uiState.collectAsStateWithLifecycle()
    val strings = remember(state.language) { stringsFor(state.language) }
    val opsStrings = remember(opsState.language) { operationsStringsFor(opsState.language) }
    val extendedColors = LocalSonaliColors.current
    val listState = rememberLazyListState()
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val buildMetadata = remember(context) { AppDistributionHelper.readBuildMetadata(context) }
    var showSmartJobsSheet by remember { mutableStateOf(false) }
    var showInstallGuideSheet by remember { mutableStateOf(false) }
    var isSharingApk by remember { mutableStateOf(false) }
    var cameraGranted by remember { mutableStateOf(AppDistributionHelper.hasCameraPermission(context)) }
    var notificationsGranted by remember { mutableStateOf(AppDistributionHelper.hasNotificationPermission(context)) }
    var quickDayBookMode by remember { mutableStateOf<DayBookQuickEntryMode?>(null) }
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentNavDest = navBackStackEntry?.destination
    val isSubRoute = currentNavDest.isSubRoute()
    val navDestination = currentNavDest.toMainDestination()
    val activeDestination = currentNavDest.highlightedMainTab() ?: state.currentDestination
    val activeCartCount = remember(state.cartItems) { state.cartItems.count { it.quantity > 0 } }
    val dueInvoicesCount = state.dashboardSummary.dueInvoices.size
    val onSelectNavTab: (MainDestination) -> Unit = { dest ->
        viewModel.navigateTo(dest)
        if (isSubRoute) {
            navController.navigateToTab(dest)
        }
    }

    val openOperationsHub: (OperationsSection) -> Unit = { section ->
        resolvedOpsViewModel.selectSection(section)
        navController.navigate(OperationsRoute(section.name)) {
            launchSingleTop = true
        }
    }

    val backupManager = remember(context) {
        EncryptedBackupManager(PharmacyDatabase.getInstance(context.applicationContext))
    }
    val cloudSyncManager = remember(context) {
        val db = PharmacyDatabase.getInstance(context.applicationContext)
        val repo = PharmacyRepository(db.pharmacyDao(), KeystoreCryptoManager())
        FirebaseSyncManager(context.applicationContext, db, repo)
    }
    val credentialManager = remember(context) { CredentialManager.create(context) }
    var cloudSignedInEmail by remember {
        mutableStateOf(FirebaseAuthHelper.currentUserOrNull(context)?.email ?: FirebaseAuthHelper.currentUserOrNull(context)?.uid)
    }
    var cloudSyncInProgress by remember { mutableStateOf(false) }
    var cloudSyncStatusText by remember { mutableStateOf<String?>(null) }

    DisposableEffect(context) {
        val apps = runCatching { FirebaseApp.getApps(context.applicationContext) }.getOrNull()
        if (apps.isNullOrEmpty()) {
            onDispose { }
        } else {
            val auth = runCatching { Firebase.auth }.getOrNull()
            val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
                val user = firebaseAuth.currentUser
                cloudSignedInEmail = user?.let { it.email ?: it.uid }
            }
            auth?.addAuthStateListener(listener)
            onDispose {
                auth?.removeAuthStateListener(listener)
            }
        }
    }

    LaunchedEffect(context) {
        val apps = runCatching { FirebaseApp.getApps(context.applicationContext) }.getOrNull()
        if (!apps.isNullOrEmpty() && cloudSignedInEmail == null) {
            FirebaseAuthHelper.attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                scope = scope,
                onAuthSuccess = { user ->
                    cloudSignedInEmail = user?.let { it.email ?: it.uid }
                },
                onUnauthenticated = { },
            )
        }
    }
    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/octet-stream"),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = backupManager.exportToUri(context, uri)
                val msg = res.fold(
                    onSuccess = { s ->
                        "Encrypted .smhbak exported (${s.invoicesCount} bills, ${s.companiesCount} companies)"
                    },
                    onFailure = { err -> err.localizedMessage ?: "Backup export failed" },
                )
                viewModel.showStatusMessage(msg)
            }
        }
    }
    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val res = backupManager.importFromUri(context, uri)
                val msg = res.fold(
                    onSuccess = { s ->
                        "Backup restored (${s.invoicesCount} bills, ${s.companiesCount} companies)"
                    },
                    onFailure = { err -> err.localizedMessage ?: "Backup restore failed" },
                )
                viewModel.showStatusMessage(msg)
            }
        }
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        cameraGranted = granted
    }
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
    ) { granted ->
        notificationsGranted = granted
        resolvedOpsViewModel.setRemindersEnabled(granted)
        if (granted) {
            ReminderNotificationScheduler.postDigestIfNeeded(
                context = context,
                alerts = opsState.alertsSummary,
                remindersEnabled = true,
                language = opsState.language,
            )
        }
    }

    val shareAppApk: () -> Unit = {
        if (!isSharingApk) {
            isSharingApk = true
            scope.launch {
                val res = AppDistributionHelper.stageApkForSharing(context)
                isSharingApk = false
                res.fold(
                    onSuccess = { stagedFile ->
                        val shareIntent = AppDistributionHelper.createApkShareIntent(
                            context = context,
                            stagedApk = stagedFile,
                            language = state.language,
                        )
                        val chooserTitle = if (state.language == AppLanguage.BN) {
                            "সোনালী মেডিকেল APK শেয়ার করুন"
                        } else {
                            "Share Sonali Medical APK"
                        }
                        runCatching {
                            context.startActivity(Intent.createChooser(shareIntent, chooserTitle))
                        }.onFailure {
                            viewModel.showStatusMessage(strings.actionUnavailableMessage)
                        }
                    },
                    onFailure = { err ->
                        viewModel.showStatusMessage(err.localizedMessage ?: strings.actionUnavailableMessage)
                    },
                )
            }
        }
    }

    LaunchedEffect(showInstallGuideSheet) {
        if (showInstallGuideSheet) {
            cameraGranted = AppDistributionHelper.hasCameraPermission(context)
            notificationsGranted = AppDistributionHelper.hasNotificationPermission(context)
        }
    }

    LaunchedEffect(state.isLoading, shortcutAction) {
        if (!state.isLoading) {
            when (AppDistributionHelper.parseShortcutRoute(shortcutAction)) {
                AppShortcutRoute.NEW_BILL -> {
                    viewModel.navigateTo(MainDestination.BILL)
                    onShortcutActionConsumed()
                }
                AppShortcutRoute.OPEN_DAYBOOK -> {
                    viewModel.navigateTo(MainDestination.HOME)
                    openOperationsHub(OperationsSection.CASHBOOK_REPORTS)
                    onShortcutActionConsumed()
                }
                AppShortcutRoute.SCAN_BARCODE -> {
                    viewModel.navigateTo(MainDestination.BILL)
                    viewModel.openBarcodeScanner()
                    onShortcutActionConsumed()
                }
                null -> Unit
            }
        }
    }

    LaunchedEffect(state.isLoading, state.currentDestination, navDestination, isSubRoute) {
        if (!state.isLoading && !isSubRoute && navDestination != null && navDestination != state.currentDestination) {
            navController.navigateToTab(state.currentDestination)
        }
    }

    LaunchedEffect(state.scrollToTopTrigger) {
        if (state.scrollToTopTrigger > 0 && state.cartItems.isNotEmpty()) {
            listState.animateScrollToItem(0)
        }
    }

    LaunchedEffect(state.statusMessage) {
        val msg = state.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    LaunchedEffect(opsState.statusMessage) {
        val msg = opsState.statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            resolvedOpsViewModel.clearStatusMessage()
        }
    }

    LaunchedEffect(opsState.alertsSummary, opsState.remindersEnabled, opsState.language) {
        ReminderNotificationScheduler.postDigestIfNeeded(
            context = context,
            alerts = opsState.alertsSummary,
            remindersEnabled = opsState.remindersEnabled,
            language = opsState.language,
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val widthBand = widthBandFor(maxWidth)
        val isExpanded = widthBand == ScreenWidthBand.EXPANDED
        val workspaceMaxWidth = if (isExpanded) 960.dp else 600.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.systemBars,
            bottomBar = {
                if (!isExpanded && !state.isLoading && !state.isCustomerScreenVisible) {
                    SonaliBottomNavBar(
                        currentDestination = activeDestination,
                        language = state.language,
                        activeCartCount = activeCartCount,
                        dueInvoicesCount = dueInvoicesCount,
                        hasPendingOnlineOrder = state.liveOnlineOrderPending,
                        strings = strings,
                        onSelectDestination = onSelectNavTab,
                    )
                }
            },
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = if (!state.isLoading && !state.isCustomerScreenVisible && activeDestination == MainDestination.BILL) {
                        Modifier.padding(bottom = 12.dp)
                    } else {
                        Modifier
                    },
                )
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isExpanded && !state.isLoading && !state.isCustomerScreenVisible) {
                    SonaliNavRail(
                        currentDestination = activeDestination,
                        language = state.language,
                        activeCartCount = activeCartCount,
                        dueInvoicesCount = dueInvoicesCount,
                        hasPendingOnlineOrder = state.liveOnlineOrderPending,
                        strings = strings,
                        onSelectDestination = onSelectNavTab,
                    )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxSize()
                        .imePadding(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    when {
                        state.isLoading -> {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = extendedColors.priceHighlight)
                            }
                        }

                        state.isCustomerScreenVisible -> {
                            CustomerDetailsScreen(
                                initialCustomer = state.customer,
                                initialCustomerType = state.customerType,
                                canCancelToBilling = state.hasSavedCustomer,
                                strings = strings,
                                onSaveCustomer = viewModel::saveCustomerDetails,
                                onCancel = viewModel::cancelCustomerEditor,
                            )
                        }

                        else -> {
                            Column(
                                modifier = Modifier
                                    .widthIn(max = workspaceMaxWidth)
                                    .fillMaxSize(),
                            ) {
                                if (!isSubRoute && activeDestination != MainDestination.BILL) {
                                    SonaliBrandHeader(
                                        language = state.language,
                                        isDarkTheme = state.isDarkTheme,
                                        strings = strings,
                                        onToggleLanguage = viewModel::setLanguage,
                                        onToggleTheme = { viewModel.toggleTheme(!state.isDarkTheme) },
                                    )
                                }

                                val startRoute = remember { state.currentDestination.toAppRoute() }
                                NavHost(
                                    navController = navController,
                                    startDestination = startRoute,
                                    enterTransition = { fadeIn(animationSpec = tween(durationMillis = 180)) },
                                    exitTransition = { fadeOut(animationSpec = tween(durationMillis = 180)) },
                                    popEnterTransition = { fadeIn(animationSpec = tween(durationMillis = 180)) },
                                    popExitTransition = { fadeOut(animationSpec = tween(durationMillis = 180)) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth(),
                                ) {
                                    composable<HomeRoute> {
                                        HomeScreen(
                                            summary = state.dashboardSummary,
                                            language = state.language,
                                            liveOnlineOrderPending = state.liveOnlineOrderPending,
                                            strings = strings,
                                            onSearchAndOpenBill = viewModel::searchFromHomeAndOpenBill,
                                            onOpenBarcodeScanner = viewModel::openBarcodeScanner,
                                            onCheckAndPrintOnlineOrder = {
                                                val payload = viewModel.loadOnlineOrderAndBuildPayload()
                                                ReceiptActionHelper.printReceipt(
                                                    context = context,
                                                    payload = payload,
                                                    language = state.language,
                                                    paperWidth = state.thermalPaperWidth,
                                                    onError = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                                                )
                                            },
                                            onDeliverOnlineOrder = {
                                                viewModel.markOnlineOrderDelivered(strings.onlineOrderDeliveredMsg)
                                            },
                                            onOpenNewBill = { viewModel.navigateTo(MainDestination.BILL) },
                                            onOpenCompanyOrders = { viewModel.openModal(ActiveModal.COMPANY_ORDERS_PREVIEW) },
                                            onOpenDuesLedger = { viewModel.navigateTo(MainDestination.DUES) },
                                            onOpenMedicineList = { viewModel.openModal(ActiveModal.MEDICINE_CATALOG) },
                                            onShowMessage = viewModel::showStatusMessage,
                                            pendingJobsCount = opsState.pendingJobsCount,
                                            alertsCount = opsState.alertsSummary.totalAlertCount,
                                            onOpenJobs = { showSmartJobsSheet = true },
                                            onOpenOperationsHub = openOperationsHub,
                                            dayBookSummary = opsState.dayBookSummary,
                                            onQuickDayBookEntry = { quickDayBookMode = it },
                                            setupGuideDismissed = state.setupGuideDismissed,
                                            onOpenInstallGuide = { showInstallGuideSheet = true },
                                            onDismissSetupGuide = { viewModel.setSetupGuideDismissed(true) },
                                        )
                                    }

                                    composable<NewBillRoute> {
                                        val isSearching = state.bottomSearchQuery.isNotBlank()
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(
                                                    horizontal = if (widthBand == ScreenWidthBand.NARROW) 8.dp else 12.dp,
                                                    vertical = 6.dp,
                                                ),
                                        ) {
                                            TopTotalBar(
                                                subtotalCents = state.subtotalCents,
                                                itemCount = activeCartCount,
                                                customer = state.customer,
                                                editingInvoiceNumber = state.editingInvoiceNumber,
                                                layoutTheme = state.layoutTheme,
                                                isDarkTheme = state.isDarkTheme,
                                                language = state.language,
                                                strings = strings,
                                                onSelectLanguage = viewModel::setLanguage,
                                                onCycleLayoutTheme = viewModel::cycleLayoutTheme,
                                                onToggleTheme = { viewModel.toggleTheme(!state.isDarkTheme) },
                                                onOpenCustomerEdit = viewModel::requestOpenCustomerScreen,
                                                onCancelEdit = viewModel::cancelEditInvoice,
                                                onOpenFinishSheet = viewModel::openFinishBillSheet,
                                                onOpenDashboard = { viewModel.openModal(ActiveModal.DASHBOARD) },
                                                onOpenHistory = { viewModel.openModal(ActiveModal.HISTORY) },
                                                pendingJobsCount = opsState.pendingJobsCount,
                                                onOpenJobs = { showSmartJobsSheet = true },
                                                modifier = Modifier.padding(bottom = 6.dp),
                                            )

                                            DynamicBillingWorkspace(
                                                layoutTheme = state.layoutTheme,
                                                isSearching = isSearching,
                                                searchQuery = state.bottomSearchQuery,
                                                cartItems = state.cartItems,
                                                cartQuantityById = state.cartQuantityById,
                                                catalogMedicines = state.catalogMedicines,
                                                filteredCatalog = state.filteredCatalog,
                                                listState = listState,
                                                language = state.language,
                                                strings = strings,
                                                onAddCatalogMedicine = viewModel::addCatalogMedicineToCart,
                                                onEditCatalogMedicine = viewModel::openEditMedicineModal,
                                                onOpenAddProduct = { name -> viewModel.openAddProductModal(prefillName = name) },
                                                onOpenBarcodeScanner = viewModel::openBarcodeScanner,
                                                onUnitModeChange = viewModel::setItemUnitMode,
                                                onDecrement = viewModel::decrementQuantity,
                                                onIncrement = viewModel::incrementQuantity,
                                                onQuantityTextChange = viewModel::setItemQuantityFromText,
                                                onDiscountPercentChange = viewModel::setItemDiscountPercent,
                                                onRemoveItem = viewModel::removeFromCart,
                                                modifier = Modifier.weight(1f),
                                            )

                                            BottomSearchBar(
                                                searchQuery = state.bottomSearchQuery,
                                                strings = strings,
                                                onSearchQueryChange = viewModel::updateBottomSearchQuery,
                                                onOpenBarcodeScanner = viewModel::openBarcodeScanner,
                                                onOpenAddProduct = { viewModel.openAddProductModal("") },
                                                onOpenCustomerEdit = viewModel::requestOpenCustomerScreen,
                                                modifier = Modifier.padding(top = 6.dp, bottom = 6.dp),
                                            )

                                            StickyCurrentBillBar(
                                                itemCount = activeCartCount,
                                                subtotalCents = state.subtotalCents,
                                                language = state.language,
                                                strings = strings,
                                                onOpenFinishSheet = viewModel::openFinishBillSheet,
                                            )
                                        }
                                    }

                                    composable<DashboardRoute> {
                                        AdvanceDashboardContent(
                                            summary = state.dashboardSummary,
                                            catalogCount = state.catalogMedicines.size,
                                            isDarkTheme = state.isDarkTheme,
                                            language = state.language,
                                            strings = strings,
                                            isInsideSheet = false,
                                            onToggleTheme = { viewModel.toggleTheme(!state.isDarkTheme) },
                                            onCallDue = { invoice ->
                                                ReceiptActionHelper.openDialer(
                                                    context = context,
                                                    mobile = invoice.customer.mobile,
                                                    onMissingMobile = { viewModel.showStatusMessage(strings.missingMobileMessage) },
                                                    onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                                                )
                                            },
                                            onSmsDue = { invoice ->
                                                val reminder = ReceiptActionHelper.buildDueReminderMessage(invoice, state.language)
                                                ReceiptActionHelper.openSms(
                                                    context = context,
                                                    mobile = invoice.customer.mobile,
                                                    message = reminder,
                                                    onMissingMobile = { viewModel.showStatusMessage(strings.missingMobileMessage) },
                                                    onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                                                )
                                            },
                                            onWhatsAppDue = { invoice ->
                                                val reminder = ReceiptActionHelper.buildDueReminderMessage(invoice, state.language)
                                                ReceiptActionHelper.openWhatsApp(
                                                    context = context,
                                                    mobile = invoice.customer.mobile,
                                                    message = reminder,
                                                    onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                                                )
                                            },
                                            onCollectDue = viewModel::openCollectDueDialog,
                                            onEditInvoice = { inv -> viewModel.startEditInvoice(inv, strings.cashBillLockedError) },
                                            onReturnInvoice = viewModel::openReturnInvoiceDialog,
                                            onOpenHistory = { viewModel.openModal(ActiveModal.HISTORY) },
                                            onOpenEcoDesignSystem = {
                                                navController.navigate(EcoDesignSystemRoute) {
                                                    launchSingleTop = true
                                                }
                                            },
                                            onOpenOperationsHub = {
                                                openOperationsHub(OperationsSection.COMPANIES)
                                            },
                                        )
                                    }

                                    composable<DuesRoute> {
                                        DuesLedgerTab(
                                            summary = state.dashboardSummary,
                                            language = state.language,
                                            strings = strings,
                                            onCallDue = { invoice ->
                                                ReceiptActionHelper.openDialer(
                                                    context = context,
                                                    mobile = invoice.customer.mobile,
                                                    onMissingMobile = { viewModel.showStatusMessage(strings.missingMobileMessage) },
                                                    onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                                                )
                                            },
                                            onSmsDue = { invoice ->
                                                val reminder = ReceiptActionHelper.buildDueReminderMessage(invoice, state.language)
                                                ReceiptActionHelper.openSms(
                                                    context = context,
                                                    mobile = invoice.customer.mobile,
                                                    message = reminder,
                                                    onMissingMobile = { viewModel.showStatusMessage(strings.missingMobileMessage) },
                                                    onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                                                )
                                            },
                                            onWhatsAppDue = { invoice ->
                                                val reminder = ReceiptActionHelper.buildDueReminderMessage(invoice, state.language)
                                                ReceiptActionHelper.openWhatsApp(
                                                    context = context,
                                                    mobile = invoice.customer.mobile,
                                                    message = reminder,
                                                    onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                                                )
                                            },
                                            onCollectDue = viewModel::openCollectDueDialog,
                                            onEditInvoice = { inv -> viewModel.startEditInvoice(inv, strings.cashBillLockedError) },
                                            onReturnInvoice = viewModel::openReturnInvoiceDialog,
                                        )
                                    }

                                    composable<SettingsRoute> {
                                        SettingsTabContent(
                                            isDarkTheme = state.isDarkTheme,
                                            language = state.language,
                                            layoutTheme = state.layoutTheme,
                                            thermalPaperWidth = state.thermalPaperWidth,
                                            strings = strings,
                                            onToggleTheme = viewModel::toggleTheme,
                                            onSelectLanguage = viewModel::setLanguage,
                                            onSelectLayoutTheme = viewModel::setLayoutTheme,
                                            onSelectThermalPaperWidth = viewModel::setThermalPaperWidth,
                                            onOpenEcoDesignSystem = {
                                                navController.navigate(EcoDesignSystemRoute) {
                                                    launchSingleTop = true
                                                }
                                            },
                                            remindersEnabled = opsState.remindersEnabled,
                                            onToggleReminders = { enabled ->
                                                if (enabled &&
                                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                                                    !ReminderNotificationScheduler.hasNotificationPermission(context)
                                                ) {
                                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                                } else {
                                                    resolvedOpsViewModel.setRemindersEnabled(enabled)
                                                }
                                            },
                                            onOpenOperationsHub = { openOperationsHub(OperationsSection.COMPANIES) },
                                            onExportBackup = {
                                                val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                                                exportBackupLauncher.launch("sonali_medical_backup_$stamp.smhbak")
                                            },
                                            onImportBackup = {
                                                importBackupLauncher.launch(arrayOf("*/*"))
                                            },
                                            cloudSignedInEmail = cloudSignedInEmail,
                                            cloudSyncInProgress = cloudSyncInProgress,
                                            cloudSyncStatusText = cloudSyncStatusText,
                                            onCloudSignIn = {
                                                cloudSyncInProgress = true
                                                cloudSyncStatusText = null
                                                FirebaseAuthHelper.onGoogleSignInClicked(
                                                    context = context,
                                                    credentialManager = credentialManager,
                                                    scope = scope,
                                                    onAuthSuccess = { user ->
                                                        cloudSyncInProgress = false
                                                        cloudSignedInEmail = user?.let { it.email ?: it.uid }
                                                        cloudSyncStatusText = "Signed in as ${cloudSignedInEmail ?: "Google user"}"
                                                        viewModel.showStatusMessage(cloudSyncStatusText!!)
                                                    },
                                                    onAuthError = { msg ->
                                                        cloudSyncInProgress = false
                                                        cloudSyncStatusText = msg
                                                        viewModel.showStatusMessage(msg)
                                                    },
                                                    onAuthCancelled = {
                                                        cloudSyncInProgress = false
                                                    },
                                                )
                                            },
                                            onCloudSyncNow = {
                                                cloudSyncInProgress = true
                                                cloudSyncStatusText = "Syncing with Firestore..."
                                                scope.launch {
                                                    val res = cloudSyncManager.syncNow()
                                                    cloudSyncInProgress = false
                                                    val msg = res.fold(
                                                        onSuccess = { summary ->
                                                            if (summary.syncedDirection == "RESTORED") {
                                                                "Restored ${summary.invoicesCount} bills, ${summary.companiesCount} companies, ${summary.staffJobsCount} jobs"
                                                            } else {
                                                                "Synced ${summary.invoicesCount} bills, ${summary.companiesCount} companies, ${summary.staffJobsCount} jobs"
                                                            }
                                                        },
                                                        onFailure = { err ->
                                                            err.localizedMessage ?: "Cloud sync failed"
                                                        },
                                                    )
                                                    cloudSyncStatusText = msg
                                                    viewModel.showStatusMessage(msg)
                                                }
                                            },
                                            onCloudSignOut = {
                                                cloudSyncInProgress = true
                                                FirebaseAuthHelper.signOut(
                                                    context = context,
                                                    credentialManager = credentialManager,
                                                    scope = scope,
                                                    onSignOutComplete = {
                                                        cloudSyncInProgress = false
                                                        cloudSignedInEmail = null
                                                        cloudSyncStatusText = "Signed out (offline Room mode active)"
                                                        viewModel.showStatusMessage(cloudSyncStatusText!!)
                                                    },
                                                )
                                            },
                                            buildMetadata = buildMetadata,
                                            isSharingApk = isSharingApk,
                                            onShareAppApk = shareAppApk,
                                            onOpenInstallGuide = { showInstallGuideSheet = true },
                                        )
                                    }

                                    composable<OperationsRoute> { entry ->
                                        val route = entry.toRoute<OperationsRoute>()
                                        LaunchedEffect(route.initialTab) {
                                            resolvedOpsViewModel.selectSectionByKey(route.initialTab)
                                        }
                                        OperationsHubScreen(
                                            state = opsState,
                                            viewModel = resolvedOpsViewModel,
                                            onBack = { navController.popBackStack() },
                                            onOpenJobs = { showSmartJobsSheet = true },
                                        )
                                    }

                                    composable<EcoDesignSystemRoute> {
                                        EcoDesignSystemScreen(
                                            onBack = { navController.popBackStack() },
                                            onShowMessage = viewModel::showStatusMessage,
                                        )
                                    }
                                }

                                // Registered after NavHost so Bill Page exit confirmation intercepts Back before NavHost pops NewBillRoute;
                                // disabled on sub-routes (Operations / Eco Design System) so NavHost pops cleanly back.
                                BackHandler(
                                    enabled = !state.isLoading &&
                                        !state.isCustomerScreenVisible &&
                                        !isSubRoute &&
                                        state.activeModal == ActiveModal.NONE &&
                                        state.pendingExitTarget == PendingExitTarget.NONE &&
                                        state.activeDueInvoice == null &&
                                        state.activeReturnInvoice == null &&
                                        activeDestination != MainDestination.HOME,
                                ) {
                                    if (activeDestination == MainDestination.BILL) {
                                        viewModel.requestExitApp()
                                    } else {
                                        viewModel.navigateTo(MainDestination.HOME)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (state.pendingExitTarget != PendingExitTarget.NONE) {
        ExitBillConfirmDialog(
            strings = strings,
            onConfirmExit = {
                viewModel.confirmExitPermission(
                    onExitApp = { (context as? Activity)?.finish() },
                )
            },
            onDismissStay = viewModel::dismissExitConfirm,
        )
    }

    when (state.activeModal) {
        ActiveModal.ADD_PRODUCT -> {
            AddProductBottomSheet(
                initialName = state.addProductPrefillName,
                initialBarcode = state.addProductPrefillBarcode,
                editingMedicine = state.editingCatalogMedicine,
                strings = strings,
                onSaveProduct = { name, power, form, price, barcode, imagePath ->
                    val isEdit = state.editingCatalogMedicine != null
                    viewModel.createAndAddProduct(name, power, form, price, barcode, imagePath)
                    if (isEdit) {
                        viewModel.showStatusMessage(strings.productUpdatedMessage)
                    }
                },
                onDeleteMedicine = { medId ->
                    viewModel.deleteCatalogMedicine(medId, strings.productDeletedMessage)
                },
                onDismiss = viewModel::closeModal,
            )
        }

        ActiveModal.BARCODE_SCANNER -> {
            BarcodeScannerDialog(
                pendingUnknownBarcode = state.pendingUnknownBarcode,
                continuousScanEnabled = state.continuousScanEnabled,
                lastScannedFeedback = state.lastScannedFeedback,
                strings = strings,
                onContinuousScanChange = viewModel::setContinuousScanEnabled,
                onBarcodeDetected = { rawCode ->
                    viewModel.onBarcodeScanned(
                        rawBarcode = rawCode,
                        addedStatusFormatter = strings.barcodeAddedFeedback,
                    )
                },
                onAddNewFromBarcode = viewModel::startAddProductFromBarcode,
                onRetryScan = viewModel::dismissUnknownBarcodePrompt,
                onDismiss = viewModel::closeModal,
            )
        }

        ActiveModal.FINISH_BILL -> {
            FinishBillBottomSheet(
                customer = state.customer,
                customerType = state.customerType,
                discountMode = state.discountMode,
                discountInputText = state.discountInputText,
                cashTenderedText = state.cashTenderedText,
                billMode = state.billMode,
                previewCashBillNumber = state.previewCashBillNumber,
                settlement = state.settlement,
                thermalPaperWidth = state.thermalPaperWidth,
                language = state.language,
                strings = strings,
                onBillModeChange = viewModel::onBillModeChange,
                onCustomerNameChange = viewModel::updateActiveCustomerName,
                onCustomerMobileChange = viewModel::updateActiveCustomerMobile,
                onCustomerTypeChange = viewModel::onCustomerTypeChange,
                onDiscountModeChange = viewModel::onDiscountModeChange,
                onDiscountInputChange = viewModel::onDiscountInputChange,
                onCashTenderedChange = viewModel::updateCashReceived,
                onAddQuickCash = viewModel::addQuickCashAmount,
                onSetExactCash = viewModel::setExactCash,
                onThermalPaperWidthChange = viewModel::setThermalPaperWidth,
                onCallCustomer = {
                    ReceiptActionHelper.openDialer(
                        context = context,
                        mobile = state.customer.mobile,
                        onMissingMobile = { viewModel.showStatusMessage(strings.missingMobileMessage) },
                        onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                    )
                },
                onWhatsAppBill = {
                    val payload = viewModel.buildCurrentPrintablePayload()
                    val msg = ReceiptActionHelper.buildCustomerReceiptMessage(payload, state.language)
                    ReceiptActionHelper.openWhatsApp(
                        context = context,
                        mobile = state.customer.mobile,
                        message = msg,
                        onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                    )
                },
                onSmsBill = {
                    val payload = viewModel.buildCurrentPrintablePayload()
                    val msg = ReceiptActionHelper.buildCustomerReceiptMessage(payload, state.language)
                    ReceiptActionHelper.openSms(
                        context = context,
                        mobile = state.customer.mobile,
                        message = msg,
                        onMissingMobile = { viewModel.showStatusMessage(strings.missingMobileMessage) },
                        onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                    )
                },
                onPrintBill = {
                    val payload = viewModel.buildCurrentPrintablePayload()
                    ReceiptActionHelper.printReceipt(
                        context = context,
                        payload = payload,
                        language = state.language,
                        paperWidth = state.thermalPaperWidth,
                        onError = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                    )
                },
                onSaveDraft = {
                    viewModel.saveCurrentBill(
                        savedMessage = strings.draftSavedMessage,
                        updatedMessage = strings.draftSavedMessage,
                        isDraft = true,
                    )
                },
                onSaveBill = {
                    viewModel.saveCurrentBill(
                        savedMessage = strings.billSavedMessage,
                        updatedMessage = strings.invoiceUpdatedMessage,
                        isDraft = false,
                        cashFullPaymentError = strings.cashFullPaymentRequired,
                    )
                },
                onDismiss = viewModel::closeModal,
            )
        }

        ActiveModal.DASHBOARD -> {
            AdvanceDashboardBottomSheet(
                summary = state.dashboardSummary,
                catalogCount = state.catalogMedicines.size,
                isDarkTheme = state.isDarkTheme,
                language = state.language,
                strings = strings,
                onToggleTheme = { viewModel.toggleTheme(!state.isDarkTheme) },
                onCollectDue = viewModel::openCollectDueDialog,
                onEditInvoice = { inv -> viewModel.startEditInvoice(inv, strings.cashBillLockedError) },
                onReturnInvoice = viewModel::openReturnInvoiceDialog,
                onCallDue = { invoice ->
                    ReceiptActionHelper.openDialer(
                        context = context,
                        mobile = invoice.customer.mobile,
                        onMissingMobile = { viewModel.showStatusMessage(strings.missingMobileMessage) },
                        onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                    )
                },
                onSmsDue = { invoice ->
                    val reminder = ReceiptActionHelper.buildDueReminderMessage(invoice, state.language)
                    ReceiptActionHelper.openSms(
                        context = context,
                        mobile = invoice.customer.mobile,
                        message = reminder,
                        onMissingMobile = { viewModel.showStatusMessage(strings.missingMobileMessage) },
                        onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                    )
                },
                onWhatsAppDue = { invoice ->
                    val reminder = ReceiptActionHelper.buildDueReminderMessage(invoice, state.language)
                    ReceiptActionHelper.openWhatsApp(
                        context = context,
                        mobile = invoice.customer.mobile,
                        message = reminder,
                        onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                    )
                },
                onOpenHistory = { viewModel.openModal(ActiveModal.HISTORY) },
                onDismiss = viewModel::closeModal,
            )
        }

        ActiveModal.HISTORY -> {
            HistoryAnalyticsBottomSheet(
                invoices = state.recentInvoices,
                isDarkTheme = state.isDarkTheme,
                language = state.language,
                strings = strings,
                onToggleTheme = { viewModel.toggleTheme(!state.isDarkTheme) },
                onOpenSettings = { viewModel.openModal(ActiveModal.SETTINGS) },
                onResumeDraft = { draft ->
                    viewModel.resumeDraft(draft, strings.draftResumedMessage)
                },
                onCollectDue = viewModel::openCollectDueDialog,
                onEditInvoice = { inv -> viewModel.startEditInvoice(inv, strings.cashBillLockedError) },
                onReturnInvoice = viewModel::openReturnInvoiceDialog,
                onCallInvoice = { invoice ->
                    ReceiptActionHelper.openDialer(
                        context = context,
                        mobile = invoice.customer.mobile,
                        onMissingMobile = { viewModel.showStatusMessage(strings.missingMobileMessage) },
                        onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                    )
                },
                onWhatsAppInvoice = { invoice ->
                    val payload = viewModel.buildInvoicePrintablePayload(invoice)
                    val msg = ReceiptActionHelper.buildCustomerReceiptMessage(payload, state.language)
                    ReceiptActionHelper.openWhatsApp(
                        context = context,
                        mobile = invoice.customer.mobile,
                        message = msg,
                        onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                    )
                },
                onSmsInvoice = { invoice ->
                    val payload = viewModel.buildInvoicePrintablePayload(invoice)
                    val msg = ReceiptActionHelper.buildCustomerReceiptMessage(payload, state.language)
                    ReceiptActionHelper.openSms(
                        context = context,
                        mobile = invoice.customer.mobile,
                        message = msg,
                        onMissingMobile = { viewModel.showStatusMessage(strings.missingMobileMessage) },
                        onNoApp = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                    )
                },
                onPrintInvoice = { invoice ->
                    val payload = viewModel.buildInvoicePrintablePayload(invoice)
                    ReceiptActionHelper.printReceipt(
                        context = context,
                        payload = payload,
                        language = state.language,
                        paperWidth = state.thermalPaperWidth,
                        onError = { viewModel.showStatusMessage(strings.actionUnavailableMessage) },
                    )
                },
                onShareInvoice = { invoice ->
                    val shareText = viewModel.formatReceiptText(invoice, state.language)
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_SUBJECT, invoice.invoiceNumber)
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(shareIntent, strings.shareReceipt))
                },
                onDeleteInvoice = viewModel::deleteInvoice,
                onDismiss = viewModel::closeModal,
            )
        }

        ActiveModal.SETTINGS -> {
            SettingsPrivacyBottomSheet(
                isDarkTheme = state.isDarkTheme,
                language = state.language,
                layoutTheme = state.layoutTheme,
                thermalPaperWidth = state.thermalPaperWidth,
                strings = strings,
                onToggleTheme = viewModel::toggleTheme,
                onSelectLanguage = viewModel::setLanguage,
                onSelectLayoutTheme = viewModel::setLayoutTheme,
                onSelectThermalPaperWidth = viewModel::setThermalPaperWidth,
                onDismiss = viewModel::closeModal,
            )
        }

        ActiveModal.COMPANY_ORDERS_PREVIEW -> {
            CompanyOrdersPreviewSheet(
                strings = strings,
                language = state.language,
                onOpenOperationsHub = { openOperationsHub(OperationsSection.ORDERS_CALENDAR) },
                onDismiss = viewModel::closeModal,
            )
        }

        ActiveModal.MEDICINE_CATALOG -> {
            MedicineCatalogSheet(
                catalogMedicines = state.catalogMedicines,
                cartQuantityById = state.cartQuantityById,
                language = state.language,
                strings = strings,
                onAddToBill = { med ->
                    viewModel.addCatalogMedicineToCart(med)
                    viewModel.navigateTo(MainDestination.BILL)
                },
                onEditMedicine = viewModel::openEditMedicineModal,
                onOpenAddProduct = { prefill -> viewModel.openAddProductModal(prefillName = prefill) },
                onDismiss = viewModel::closeModal,
            )
        }

        ActiveModal.NONE -> Unit
    }

    state.activeDueInvoice?.let { dueInvoice ->
        CollectDueDialog(
            invoice = dueInvoice,
            language = state.language,
            strings = strings,
            onConfirmCollect = { amountText ->
                viewModel.collectDuePayment(
                    invoice = dueInvoice,
                    amountText = amountText,
                    successMessage = strings.dueCollectedMessage,
                )
            },
            onDismiss = viewModel::closeCollectDueDialog,
        )
    }

    state.activeReturnInvoice?.let { returnInvoice ->
        ReturnInvoiceDialog(
            invoice = returnInvoice,
            language = state.language,
            strings = strings,
            onConfirmReturn = { returnedByIndex ->
                viewModel.processInvoiceReturn(
                    invoice = returnInvoice,
                    returnedQuantitiesByIndex = returnedByIndex,
                    successMessage = strings.invoiceReturnedMessage,
                )
            },
            onDismiss = viewModel::closeReturnInvoiceDialog,
        )
    }

    if (showSmartJobsSheet) {
        SmartJobsSheet(
            state = opsState,
            strings = opsStrings,
            onOpenNewBill = { viewModel.navigateTo(MainDestination.BILL) },
            onOpenFinishBill = {
                viewModel.navigateTo(MainDestination.BILL)
                viewModel.openFinishBillSheet()
            },
            onOpenBarcodeScanner = {
                viewModel.navigateTo(MainDestination.BILL)
                viewModel.openBarcodeScanner()
            },
            onOpenDuesLedger = { viewModel.navigateTo(MainDestination.DUES) },
            onOpenHistory = { viewModel.openModal(ActiveModal.HISTORY) },
            onOpenOperationsSection = { section -> openOperationsHub(section) },
            onAddStaffJob = resolvedOpsViewModel::addStaffJob,
            onToggleStaffJobDone = resolvedOpsViewModel::toggleStaffJobDone,
            onDeleteStaffJob = resolvedOpsViewModel::deleteStaffJob,
            onDismiss = { showSmartJobsSheet = false },
        )
    }

    quickDayBookMode?.let { activeMode ->
        DayBookQuickEntryBottomSheet(
            initialMode = activeMode,
            staffMembers = opsState.staffMembers,
            selectedSalaryMonth = opsState.selectedSalaryMonth,
            language = opsState.language,
            onSaveManualCashSale = resolvedOpsViewModel::recordManualCashSale,
            onSaveCategorizedExpense = resolvedOpsViewModel::recordCategorizedExpense,
            onSaveSalaryPayment = { staff, type, amount, method, note ->
                resolvedOpsViewModel.recordSalaryPayment(
                    staff = staff,
                    paymentType = type,
                    amountText = amount,
                    paymentMethod = method,
                    note = note,
                )
            },
            onQuickAddStaff = resolvedOpsViewModel::saveStaffMember,
            onDismiss = { quickDayBookMode = null },
        )
    }

    if (showInstallGuideSheet) {
        AppInstallGuideBottomSheet(
            buildMetadata = buildMetadata,
            language = state.language,
            cameraGranted = cameraGranted,
            notificationsGranted = notificationsGranted,
            thermalPaperWidth = state.thermalPaperWidth,
            isSharingApk = isSharingApk,
            onRequestCameraPermission = {
                cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
            },
            onRequestNotificationPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                } else {
                    notificationsGranted = true
                    resolvedOpsViewModel.setRemindersEnabled(true)
                }
            },
            onSelectThermalPaperWidth = viewModel::setThermalPaperWidth,
            onExportBackup = {
                val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
                exportBackupLauncher.launch("sonali_medical_backup_$stamp.smhbak")
            },
            onImportBackup = {
                importBackupLauncher.launch(arrayOf("*/*"))
            },
            onShareAppApk = shareAppApk,
            onMarkSetupComplete = {
                viewModel.setSetupGuideDismissed(true)
                showInstallGuideSheet = false
            },
            onDismiss = { showInstallGuideSheet = false },
        )
    }
}
