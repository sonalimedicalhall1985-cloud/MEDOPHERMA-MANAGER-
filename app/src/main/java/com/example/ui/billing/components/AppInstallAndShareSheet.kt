package com.example.ui.billing.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FileDownload
import androidx.compose.material.icons.rounded.FileUpload
import androidx.compose.material.icons.rounded.InstallMobile
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.AppLanguage
import com.example.domain.ThermalPaperWidth
import com.example.system.AppBuildMetadata
import com.example.ui.billing.formatLocalizedInt
import com.example.ui.theme.LocalSonaliColors
import com.example.ui.theme.NumericMonoFontFamily

data class InstallStrings(
    val cardTitle: String,
    val cardSubtitle: String,
    val shareApkBtn: String,
    val sharingApkBtn: String,
    val openGuideBtn: String,
    val guideSheetTitle: String,
    val guideSheetSubtitle: String,
    val readinessTitle: String,
    val cameraTitle: String,
    val cameraDesc: String,
    val notificationsTitle: String,
    val notificationsDesc: String,
    val printerTitle: String,
    val printerDesc: String,
    val backupTitle: String,
    val backupDesc: String,
    val readyBadge: String,
    val grantAction: String,
    val installStepsTitle: String,
    val steps: List<Pair<String, String>>,
    val shortcutsTitle: String,
    val shortcutsBody: String,
    val exportBackupBtn: String,
    val restoreBackupBtn: String,
    val markCompleteBtn: String,
    val homeBannerTitle: String,
    val homeBannerSubtitle: String,
    val homeBannerAction: String,
    val dismissAction: String,
)

fun installStringsFor(language: AppLanguage): InstallStrings = when (language) {
    AppLanguage.BN -> InstallStrings(
        cardTitle = "অ্যাপ ইন্সটল, ভার্সন ও APK শেয়ার",
        cardSubtitle = "অন্য স্টাফ ফোনে সরাসরি অ্যাপের APK পাঠান বা ফোন সেটআপ গাইড দেখুন।",
        shareApkBtn = "অ্যাপ APK শেয়ার করুন",
        sharingApkBtn = "APK প্রস্তুত হচ্ছে...",
        openGuideBtn = "ইন্সটল ও সেটআপ গাইড",
        guideSheetTitle = "ফোন ইন্সটল ও সেটআপ গাইড",
        guideSheetSubtitle = "সোনালী মেডিকেল প্রোডাকশন চেকলিস্ট ও স্টাফ ডিস্ট্রিবিউশন",
        readinessTitle = "ডিভাইস রেডিনেস চেকলিস্ট",
        cameraTitle = "ক্যামেরা (বারকোড স্ক্যানার)",
        cameraDesc = "ওষুধের বারকোড ও দ্রুত বিলিং স্ক্যানের জন্য প্রয়োজন",
        notificationsTitle = "নোটিফিকেশন (স্টক ও ডেলিভারি অ্যালার্ট)",
        notificationsDesc = "কোম্পানি ডেলিভারি ও স্টাফ কাজের রিমাইন্ডার",
        printerTitle = "থার্মাল রিসিট প্রিন্টার",
        printerDesc = "কাউন্টার প্রিন্টারের পেপার প্রস্থ নির্বাচন করুন",
        backupTitle = "এনক্রিপ্টেড ব্যাকআপ (.smhbak)",
        backupDesc = "অন্য ফোনে স্থানান্তর বা সেফ স্টোরেজের জন্য",
        readyBadge = "প্রস্তুত",
        grantAction = "অনুমতি দিন",
        installStepsTitle = "AI Studio থেকে ডাউনলোড ও ইন্সটল ধাপ",
        steps = listOf(
            "AI Studio থেকে APK ডাউনলোড" to "AI Studio উপরের Settings/Export মেনু থেকে Generate APK নির্বাচন করে .apk ফাইল ডাউনলোড করুন।",
            "ফোনে ফাইল ওপেন করুন" to "ডাউনলোড করা Sonali Medical APK ফোনের Files অ্যাপে ট্যাপ করুন (অথবা এই অ্যাপ থেকে Share APK ব্যবহার করুন)।",
            "Unknown Apps অনুমতি" to "ফোনে প্রম্পট এলে একবার 'Allow from this source' চালু করে Install চাপুন।",
            "ডাটা ও সিন্ক চালু" to "ইন্সটল শেষে Settings থেকে Google Sign-In অথবা .smhbak ব্যাকআপ রিস্টোর করুন।",
        ),
        shortcutsTitle = "হোম-স্ক্রিন শর্টকাট টিপস",
        shortcutsBody = "ফোনের হোম স্ক্রিনে সোনালী মেডিকেল আইকনে চেপে ধরে রাখলে সরাসরি New Bill, Day-Book এবং Barcode Scan চালু করা যাবে।",
        exportBackupBtn = "ব্যাকআপ এক্সপোর্ট",
        restoreBackupBtn = "ব্যাকআপ রিস্টোর",
        markCompleteBtn = "সেটআপ সম্পন্ন",
        homeBannerTitle = "ফোন সেটআপ ও APK শেয়ার",
        homeBannerSubtitle = "পারমিশন চেক ও স্টাফ ফোনে APK পাঠান",
        homeBannerAction = "গাইড",
        dismissAction = "বন্ধ",
    )

    AppLanguage.EN -> InstallStrings(
        cardTitle = "App Install, Build & APK Share",
        cardSubtitle = "Send this app's APK directly to staff phones or verify device setup.",
        shareApkBtn = "Share App APK",
        sharingApkBtn = "Preparing APK...",
        openGuideBtn = "Setup & Install Guide",
        guideSheetTitle = "Phone Setup & Install Guide",
        guideSheetSubtitle = "Counter readiness checklist & staff APK distribution",
        readinessTitle = "Device Readiness Checklist",
        cameraTitle = "Camera (Barcode Scanner)",
        cameraDesc = "Required for fast medicine barcode billing",
        notificationsTitle = "Notifications (Order & Stock Alerts)",
        notificationsDesc = "Daily delivery schedule & staff job digests",
        printerTitle = "Thermal Receipt Paper",
        printerDesc = "Choose active counter thermal printer width",
        backupTitle = "Encrypted Backup (.smhbak)",
        backupDesc = "Transfer counter data safely to a new phone",
        readyBadge = "Ready",
        grantAction = "Grant",
        installStepsTitle = "AI Studio APK Download & Install Steps",
        steps = listOf(
            "Download APK from AI Studio" to "Open the AI Studio Settings/Export menu and choose Generate APK to download the Android installer.",
            "Open APK on Android Phone" to "Tap the downloaded APK in your phone's Files app, or send it directly using Share App APK.",
            "Allow Installer Source Once" to "If Android asks, toggle 'Allow from this source' for Chrome/Files, then tap Install.",
            "Restore Data & Go Live" to "After opening, sign in with Google or restore your encrypted .smhbak backup in Settings.",
        ),
        shortcutsTitle = "Home-Screen Quick Shortcuts",
        shortcutsBody = "Long-press the Sonali Medical launcher icon on your Android home screen to jump straight to New Bill, Day-Book, or Barcode Scan.",
        exportBackupBtn = "Export .smhbak",
        restoreBackupBtn = "Restore .smhbak",
        markCompleteBtn = "Mark Setup Done",
        homeBannerTitle = "Phone Setup & APK Share",
        homeBannerSubtitle = "Check permissions or share APK to staff phones",
        homeBannerAction = "Guide",
        dismissAction = "Hide",
    )
}

@Composable
fun SettingsDistributionCard(
    buildMetadata: AppBuildMetadata,
    language: AppLanguage,
    isSharingApk: Boolean,
    onShareAppApk: () -> Unit,
    onOpenInstallGuide: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val uiStrings = remember(language) { installStringsFor(language) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("settings_distribution_card"),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = extendedColors.badgePositiveBg,
                    modifier = Modifier.size(42.dp),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Verified,
                            contentDescription = uiStrings.cardTitle,
                            tint = extendedColors.badgePositiveText,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = uiStrings.cardTitle,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = uiStrings.cardSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = extendedColors.mutedLabel,
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = extendedColors.inputWellBg,
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = buildMetadata.packageName,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = NumericMonoFontFamily,
                            ),
                            color = extendedColors.mutedLabel,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = extendedColors.tabletPalette.containerBg,
                        border = BorderStroke(1.dp, extendedColors.tabletPalette.border),
                    ) {
                        Text(
                            text = buildMetadata.formattedVersion,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = NumericMonoFontFamily,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = extendedColors.tabletPalette.accentInk,
                            modifier = Modifier
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                                .testTag("settings_app_version_badge"),
                        )
                    }
                }
            }

            Button(
                onClick = onShareAppApk,
                enabled = !isSharingApk,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = extendedColors.brightAddBg,
                    contentColor = extendedColors.brightAddText,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("settings_share_apk_btn"),
            ) {
                if (isSharingApk) {
                    CircularProgressIndicator(
                        color = extendedColors.brightAddText,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(uiStrings.sharingApkBtn, fontWeight = FontWeight.Bold)
                } else {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(uiStrings.shareApkBtn, fontWeight = FontWeight.Bold)
                }
            }

            OutlinedButton(
                onClick = onOpenInstallGuide,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("settings_open_install_guide_btn"),
            ) {
                Icon(
                    imageVector = Icons.Rounded.InstallMobile,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(uiStrings.openGuideBtn, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppInstallGuideBottomSheet(
    buildMetadata: AppBuildMetadata,
    language: AppLanguage,
    cameraGranted: Boolean,
    notificationsGranted: Boolean,
    thermalPaperWidth: ThermalPaperWidth,
    isSharingApk: Boolean,
    onRequestCameraPermission: () -> Unit,
    onRequestNotificationPermission: () -> Unit,
    onSelectThermalPaperWidth: (ThermalPaperWidth) -> Unit,
    onExportBackup: () -> Unit,
    onImportBackup: () -> Unit,
    onShareAppApk: () -> Unit,
    onMarkSetupComplete: () -> Unit,
    onDismiss: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val extendedColors = LocalSonaliColors.current
    val uiStrings = remember(language) { installStringsFor(language) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
                .padding(bottom = 28.dp)
                .testTag("app_install_guide_sheet"),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = extendedColors.badgePositiveBg,
                        modifier = Modifier.size(44.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.InstallMobile,
                                contentDescription = uiStrings.guideSheetTitle,
                                tint = extendedColors.badgePositiveText,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                    }
                    Column {
                        Text(
                            text = uiStrings.guideSheetTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold),
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = "${buildMetadata.appName} • ${buildMetadata.formattedVersion}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = NumericMonoFontFamily),
                            color = extendedColors.mutedLabel,
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = uiStrings.dismissAction,
                    )
                }
            }

            Text(
                text = uiStrings.readinessTitle,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.primary,
            )

            ReadinessChecklistItem(
                icon = Icons.Rounded.CameraAlt,
                title = uiStrings.cameraTitle,
                subtitle = uiStrings.cameraDesc,
                isReady = cameraGranted,
                readyLabel = uiStrings.readyBadge,
                actionLabel = uiStrings.grantAction,
                actionTestTag = "setup_grant_camera_btn",
                onAction = onRequestCameraPermission,
            )

            ReadinessChecklistItem(
                icon = Icons.Rounded.NotificationsActive,
                title = uiStrings.notificationsTitle,
                subtitle = uiStrings.notificationsDesc,
                isReady = notificationsGranted,
                readyLabel = uiStrings.readyBadge,
                actionLabel = uiStrings.grantAction,
                actionTestTag = "setup_grant_notifications_btn",
                onAction = onRequestNotificationPermission,
            )

            // Thermal Printer Width Selector Row
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extendedColors.inputWellBg,
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Print,
                            contentDescription = uiStrings.printerTitle,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiStrings.printerTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = uiStrings.printerDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = extendedColors.mutedLabel,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        val is80 = thermalPaperWidth == ThermalPaperWidth.MM_80
                        if (is80) {
                            Button(
                                onClick = { onSelectThermalPaperWidth(ThermalPaperWidth.MM_80) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("setup_paper_80mm_btn"),
                            ) {
                                Text("80mm POS", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onSelectThermalPaperWidth(ThermalPaperWidth.MM_80) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("setup_paper_80mm_btn"),
                            ) {
                                Text("80mm POS", fontWeight = FontWeight.SemiBold)
                            }
                        }
                        if (!is80) {
                            Button(
                                onClick = { onSelectThermalPaperWidth(ThermalPaperWidth.MM_58) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("setup_paper_58mm_btn"),
                            ) {
                                Text("58mm Mini", fontWeight = FontWeight.Bold)
                            }
                        } else {
                            OutlinedButton(
                                onClick = { onSelectThermalPaperWidth(ThermalPaperWidth.MM_58) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                                    .testTag("setup_paper_58mm_btn"),
                            ) {
                                Text("58mm Mini", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // Encrypted Backup Quick Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extendedColors.inputWellBg,
                border = BorderStroke(1.dp, extendedColors.cardBorder),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = uiStrings.backupTitle,
                            tint = extendedColors.priceHighlight,
                            modifier = Modifier.size(20.dp),
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = uiStrings.backupTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            )
                            Text(
                                text = uiStrings.backupDesc,
                                style = MaterialTheme.typography.bodySmall,
                                color = extendedColors.mutedLabel,
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = onExportBackup,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("setup_export_backup_btn"),
                        ) {
                            Icon(Icons.Rounded.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(uiStrings.exportBackupBtn, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                        OutlinedButton(
                            onClick = onImportBackup,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 48.dp)
                                .testTag("setup_import_backup_btn"),
                        ) {
                            Icon(Icons.Rounded.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(uiStrings.restoreBackupBtn, fontSize = 12.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = uiStrings.installStepsTitle,
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.ExtraBold),
                color = MaterialTheme.colorScheme.primary,
            )

            uiStrings.steps.forEachIndexed { index, (stepTitle, stepBody) ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extendedColors.cardBorder),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.12f), CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = formatLocalizedInt(index + 1, language),
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = NumericMonoFontFamily,
                                    fontWeight = FontWeight.ExtraBold,
                                ),
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = stepTitle,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = stepBody,
                                style = MaterialTheme.typography.bodySmall,
                                color = extendedColors.mutedLabel,
                            )
                        }
                    }
                }
            }

            // Launcher Shortcuts Tip Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = extendedColors.tabletPalette.containerBg,
                border = BorderStroke(1.dp, extendedColors.tabletPalette.border),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.TouchApp,
                        contentDescription = uiStrings.shortcutsTitle,
                        tint = extendedColors.tabletPalette.accentInk,
                        modifier = Modifier.size(20.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = uiStrings.shortcutsTitle,
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = extendedColors.tabletPalette.accentInk,
                        )
                        Text(
                            text = uiStrings.shortcutsBody,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(
                    onClick = onShareAppApk,
                    enabled = !isSharingApk,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("setup_share_apk_btn"),
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isSharingApk) uiStrings.sharingApkBtn else uiStrings.shareApkBtn,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Button(
                    onClick = onMarkSetupComplete,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = extendedColors.brightAddBg,
                        contentColor = extendedColors.brightAddText,
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("setup_mark_complete_btn"),
                ) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = uiStrings.markCompleteBtn,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@Composable
private fun ReadinessChecklistItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isReady: Boolean,
    readyLabel: String,
    actionLabel: String,
    actionTestTag: String,
    onAction: () -> Unit,
) {
    val extendedColors = LocalSonaliColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = extendedColors.inputWellBg,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = if (isReady) extendedColors.badgePositiveText else MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp),
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.mutedLabel,
                )
            }
            if (isReady) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = extendedColors.badgePositiveBg,
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CheckCircle,
                            contentDescription = readyLabel,
                            tint = extendedColors.badgePositiveText,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = readyLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = extendedColors.badgePositiveText,
                        )
                    }
                }
            } else {
                Button(
                    onClick = onAction,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag(actionTestTag),
                ) {
                    Text(actionLabel, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun HomeSetupReadinessBanner(
    language: AppLanguage,
    onOpenGuide: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val extendedColors = LocalSonaliColors.current
    val uiStrings = remember(language) { installStringsFor(language) }
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, extendedColors.cardBorder),
        modifier = modifier
            .fillMaxWidth()
            .testTag("home_setup_banner"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = extendedColors.tabletPalette.containerBg,
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.InstallMobile,
                        contentDescription = uiStrings.homeBannerTitle,
                        tint = extendedColors.tabletPalette.accentInk,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                Text(
                    text = uiStrings.homeBannerTitle,
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = uiStrings.homeBannerSubtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = extendedColors.mutedLabel,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            OutlinedButton(
                onClick = onOpenGuide,
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("home_setup_guide_btn"),
            ) {
                Text(uiStrings.homeBannerAction, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
            TextButton(
                onClick = onDismiss,
                contentPadding = PaddingValues(horizontal = 6.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("home_setup_dismiss_btn"),
            ) {
                Text(uiStrings.dismissAction, fontSize = 12.sp)
            }
        }
    }
}
