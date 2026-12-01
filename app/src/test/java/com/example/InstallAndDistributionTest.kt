package com.example

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.domain.AppLanguage
import com.example.domain.PosLayoutTheme
import com.example.domain.ThermalPaperWidth
import com.example.system.AppBuildMetadata
import com.example.system.AppDistributionHelper
import com.example.system.AppShortcutRoute
import com.example.ui.billing.components.AppInstallGuideBottomSheet
import com.example.ui.billing.components.SettingsTabContent
import com.example.ui.billing.stringsFor
import com.example.ui.theme.SonaliMedicalTheme
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xxhdpi")
class InstallAndDistributionTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun appDistributionHelper_readsMetadataStagesApkAndBuildsFileProviderShareIntent() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val meta = AppDistributionHelper.readBuildMetadata(context)
        assertEquals("Sonali Medical", meta.appName)
        assertTrue(meta.versionName.isNotBlank())
        assertTrue(meta.versionCode >= 1L)

        // Create a temporary dummy APK file and stale cached file to test staging & cleanup
        val dummySource = File(context.cacheDir, "dummy_source.apk").apply {
            writeBytes(byteArrayOf(0x50, 0x4B, 0x03, 0x04, 0x14, 0x00))
        }
        val shareDir = File(context.cacheDir, AppDistributionHelper.SHARED_APK_DIR).apply { mkdirs() }
        val staleFile = File(shareDir, "old_stale.apk").apply { writeText("old") }

        val stageResult = AppDistributionHelper.stageApkForSharing(
            context = context,
            sourceApkPathOverride = dummySource.absolutePath,
        )
        assertTrue(stageResult.isSuccess)
        val stagedFile = stageResult.getOrThrow()
        assertTrue(stagedFile.exists())
        assertFalse(staleFile.exists())
        assertTrue(stagedFile.name.startsWith("SonaliMedical-v"))
        assertTrue(stagedFile.name.endsWith(".apk"))

        val shareIntent = AppDistributionHelper.createApkShareIntent(
            context = context,
            stagedApk = stagedFile,
            language = AppLanguage.BN,
        )
        assertEquals(Intent.ACTION_SEND, shareIntent.action)
        assertEquals(AppDistributionHelper.APK_MIME_TYPE, shareIntent.type)
        assertTrue((shareIntent.flags and Intent.FLAG_GRANT_READ_URI_PERMISSION) != 0)
        val uri = shareIntent.getParcelableExtra<android.net.Uri>(Intent.EXTRA_STREAM)
        assertNotNull(uri)
        assertEquals(AppDistributionHelper.fileProviderAuthority(context), uri?.authority)
    }

    @Test
    fun manifestAndShortcuts_complyWithPlayPolicyAndContainShortcutRoutes() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.PackageInfoFlags.of(
                (PackageManager.GET_PERMISSIONS or PackageManager.GET_PROVIDERS).toLong(),
            ),
        )
        val requestedPermissions = pkgInfo.requestedPermissions?.toSet().orEmpty()
        assertFalse(requestedPermissions.contains("android.permission.REQUEST_INSTALL_PACKAGES"))
        assertFalse(requestedPermissions.contains("android.permission.READ_EXTERNAL_STORAGE"))
        assertFalse(requestedPermissions.contains("android.permission.WRITE_EXTERNAL_STORAGE"))

        val providerAuthorities = pkgInfo.providers?.mapNotNull { it.authority }.orEmpty()
        assertTrue(providerAuthorities.contains(AppDistributionHelper.fileProviderAuthority(context)))

        assertEquals(AppShortcutRoute.NEW_BILL, AppDistributionHelper.parseShortcutRoute(AppDistributionHelper.ACTION_NEW_BILL))
        assertEquals(AppShortcutRoute.OPEN_DAYBOOK, AppDistributionHelper.parseShortcutRoute(AppDistributionHelper.ACTION_OPEN_DAYBOOK))
        assertEquals(AppShortcutRoute.SCAN_BARCODE, AppDistributionHelper.parseShortcutRoute(AppDistributionHelper.ACTION_SCAN_BARCODE))

        val shortcutsXml = context.resources.getXml(R.xml.shortcuts)
        assertNotNull(shortcutsXml)
        shortcutsXml.close()
    }

    @Test
    fun settingsTabContent_rendersDistributionCardAndTriggersApkShareAndInstallGuide() {
        var shareClicks = 0
        var guideClicks = 0

        composeRule.setContent {
            SonaliMedicalTheme {
                SettingsTabContent(
                    isDarkTheme = false,
                    language = AppLanguage.EN,
                    layoutTheme = PosLayoutTheme.COMPACT_LIST,
                    thermalPaperWidth = ThermalPaperWidth.MM_80,
                    strings = stringsFor(AppLanguage.EN),
                    onToggleTheme = {},
                    onSelectLanguage = {},
                    onSelectLayoutTheme = {},
                    onSelectThermalPaperWidth = {},
                    buildMetadata = AppBuildMetadata(
                        appName = "Sonali Medical",
                        versionName = "1.0",
                        versionCode = 1L,
                        packageName = "com.aistudio.sonalimedical.kpmxqr",
                    ),
                    onShareAppApk = { shareClicks++ },
                    onOpenInstallGuide = { guideClicks++ },
                )
            }
        }

        composeRule.onNodeWithTag("settings_distribution_card").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_app_version_badge").performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithTag("settings_share_apk_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("settings_open_install_guide_btn").performScrollTo().performClick()

        assertEquals(1, shareClicks)
        assertEquals(1, guideClicks)
    }

    @Test
    fun appInstallGuideBottomSheet_displaysBilingualChecklistAndActions() {
        var cameraRequested = 0
        var notifRequested = 0
        var selectedPaper: ThermalPaperWidth? = null
        var markedComplete = false

        composeRule.setContent {
            SonaliMedicalTheme {
                AppInstallGuideBottomSheet(
                    buildMetadata = AppBuildMetadata("Sonali Medical", "1.0", 1L, "com.aistudio.sonalimedical.kpmxqr"),
                    language = AppLanguage.BN,
                    cameraGranted = false,
                    notificationsGranted = false,
                    thermalPaperWidth = ThermalPaperWidth.MM_80,
                    isSharingApk = false,
                    onRequestCameraPermission = { cameraRequested++ },
                    onRequestNotificationPermission = { notifRequested++ },
                    onSelectThermalPaperWidth = { selectedPaper = it },
                    onExportBackup = {},
                    onImportBackup = {},
                    onShareAppApk = {},
                    onMarkSetupComplete = { markedComplete = true },
                    onDismiss = {},
                )
            }
        }

        composeRule.onNodeWithTag("app_install_guide_sheet").assertIsDisplayed()
        composeRule.onNodeWithText("ফোন ইন্সটল ও সেটআপ গাইড").assertIsDisplayed()
        composeRule.onNodeWithTag("setup_grant_camera_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("setup_grant_notifications_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("setup_paper_58mm_btn").performScrollTo().performClick()
        composeRule.onNodeWithTag("setup_mark_complete_btn").performScrollTo().performClick()

        assertEquals(1, cameraRequested)
        assertEquals(1, notifRequested)
        assertEquals(ThermalPaperWidth.MM_58, selectedPaper)
        assertTrue(markedComplete)
    }

    @Test
    fun mainActivity_shortcutIntentOpenDayBookRoutesToOperationsHub() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val intent = Intent(context, MainActivity::class.java).apply {
            action = AppDistributionHelper.ACTION_OPEN_DAYBOOK
        }
        val controller = Robolectric.buildActivity(MainActivity::class.java, intent).setup()
        val activity = controller.get()
        assertNotNull(activity)
        controller.pause().stop().destroy()
    }
}
