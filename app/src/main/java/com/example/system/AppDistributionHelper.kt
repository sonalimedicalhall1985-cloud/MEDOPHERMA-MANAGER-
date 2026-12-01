package com.example.system

import android.Manifest
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.BuildConfig
import com.example.R
import com.example.domain.AppLanguage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

data class AppBuildMetadata(
    val appName: String,
    val versionName: String,
    val versionCode: Long,
    val packageName: String,
) {
    val formattedVersion: String
        get() = "v$versionName (Build $versionCode)"
}

enum class AppShortcutRoute {
    NEW_BILL,
    OPEN_DAYBOOK,
    SCAN_BARCODE,
}

object AppDistributionHelper {
    const val ACTION_NEW_BILL = "com.example.action.NEW_BILL"
    const val ACTION_OPEN_DAYBOOK = "com.example.action.OPEN_DAYBOOK"
    const val ACTION_SCAN_BARCODE = "com.example.action.SCAN_BARCODE"
    const val SHARED_APK_DIR = "shared_apk"
    const val APK_MIME_TYPE = "application/vnd.android.package-archive"

    fun parseShortcutRoute(action: String?): AppShortcutRoute? = when (action) {
        ACTION_NEW_BILL -> AppShortcutRoute.NEW_BILL
        ACTION_OPEN_DAYBOOK -> AppShortcutRoute.OPEN_DAYBOOK
        ACTION_SCAN_BARCODE -> AppShortcutRoute.SCAN_BARCODE
        else -> null
    }

    fun readBuildMetadata(context: Context): AppBuildMetadata {
        val resolvedAppName = runCatching { context.getString(R.string.app_name) }
            .getOrDefault("Sonali Medical")
            .ifBlank { "Sonali Medical" }
        val resolvedPackage = context.packageName.ifBlank { BuildConfig.APPLICATION_ID }
        val pmInfo = runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.packageManager.getPackageInfo(
                    resolvedPackage,
                    PackageManager.PackageInfoFlags.of(0L),
                )
            } else {
                @Suppress("DEPRECATION")
                context.packageManager.getPackageInfo(resolvedPackage, 0)
            }
        }.getOrNull()

        val versionName = pmInfo?.versionName?.takeIf { it.isNotBlank() } ?: BuildConfig.VERSION_NAME
        val versionCode = if (pmInfo != null) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pmInfo.longVersionCode
            } else {
                @Suppress("DEPRECATION")
                pmInfo.versionCode.toLong()
            }
        } else {
            BuildConfig.VERSION_CODE.toLong()
        }

        return AppBuildMetadata(
            appName = resolvedAppName,
            versionName = versionName,
            versionCode = versionCode,
            packageName = resolvedPackage,
        )
    }

    suspend fun stageApkForSharing(
        context: Context,
        sourceApkPathOverride: String? = null,
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val sourcePath = sourceApkPathOverride?.takeIf { it.isNotBlank() }
                ?: context.applicationInfo?.sourceDir
                ?: throw IllegalStateException("Installed APK source path is unavailable on this device.")

            val sourceFile = File(sourcePath)
            if (!sourceFile.exists() || !sourceFile.isFile || sourceFile.length() <= 0L) {
                throw IllegalStateException("APK package file could not be read from device storage.")
            }

            val meta = readBuildMetadata(context)
            val safeVersion = meta.versionName.replace(Regex("[^A-Za-z0-9._-]"), "_")
            val shareDir = File(context.cacheDir, SHARED_APK_DIR).apply { mkdirs() }

            // Clean stale staged APKs so device cache stays lean
            shareDir.listFiles()?.forEach { existing ->
                if (existing.isFile) {
                    existing.delete()
                }
            }

            val stagedFile = File(shareDir, "SonaliMedical-v$safeVersion.apk")
            sourceFile.inputStream().use { input ->
                stagedFile.outputStream().use { output ->
                    input.copyTo(output, bufferSize = 64 * 1024)
                }
            }
            stagedFile
        }
    }

    fun fileProviderAuthority(context: Context): String {
        val pkg = context.packageName.ifBlank { BuildConfig.APPLICATION_ID }
        return "$pkg.fileprovider"
    }

    fun createApkShareIntent(
        context: Context,
        stagedApk: File,
        language: AppLanguage,
    ): Intent {
        val authority = fileProviderAuthority(context)
        val apkUri: Uri = FileProvider.getUriForFile(context, authority, stagedApk)
        val meta = readBuildMetadata(context)

        val subject = if (language == AppLanguage.BN) {
            "${meta.appName} (v${meta.versionName}) Android APK"
        } else {
            "${meta.appName} v${meta.versionName} Installer APK"
        }
        val body = if (language == AppLanguage.BN) {
            "${meta.appName} (${meta.formattedVersion}) মোবাইল ইন্সটলার ফাইল। ফোনে ওপেন করে Allow unknown apps চালু করলেই ইন্সটল হয়ে যাবে।"
        } else {
            "${meta.appName} (${meta.formattedVersion}) Android installer package. Open the APK on your phone and allow installation once to install."
        }

        return Intent(Intent.ACTION_SEND).apply {
            type = APK_MIME_TYPE
            putExtra(Intent.EXTRA_STREAM, apkUri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            clipData = ClipData.newUri(context.contentResolver, stagedApk.name, apkUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
    }

    fun createAppDetailsSettingsIntent(context: Context): Intent {
        val pkg = context.packageName.ifBlank { BuildConfig.APPLICATION_ID }
        return Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", pkg, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    fun hasCameraPermission(context: Context): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
            PackageManager.PERMISSION_GRANTED

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
    }
}
