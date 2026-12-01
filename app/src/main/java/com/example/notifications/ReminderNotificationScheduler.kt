package com.example.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.domain.AppLanguage
import com.example.domain.OperationsAlertsSummary

object ReminderNotificationScheduler {
    const val CHANNEL_ID = "sonali_ops_reminders"
    private const val NOTIFICATION_ID = 4102

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val existing = manager.getNotificationChannel(CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    CHANNEL_ID,
                    "SONALI Operations Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Delivery alerts, company due invoices, rep follow-ups, and staff jobs"
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun buildAlertDigest(
        alerts: OperationsAlertsSummary,
        language: AppLanguage,
    ): Pair<String, String>? {
        val reminderJobs = alerts.dueStaffJobs.filter { it.reminderEnabled }
        val total = alerts.overdueDeliveries.size +
            alerts.todayDeliveries.size +
            alerts.overdueCompanyInvoices.size +
            alerts.dueFollowUpVisits.size +
            reminderJobs.size
        if (total <= 0) return null

        return if (language == AppLanguage.BN) {
            val parts = buildList {
                if (alerts.overdueDeliveries.isNotEmpty()) add("বিলম্বিত ডেলিভারি: ${alerts.overdueDeliveries.size}")
                if (alerts.todayDeliveries.isNotEmpty()) add("আজ ডেলিভারি: ${alerts.todayDeliveries.size}")
                if (alerts.overdueCompanyInvoices.isNotEmpty()) add("বাকি ইনভয়েস: ${alerts.overdueCompanyInvoices.size}")
                if (alerts.dueFollowUpVisits.isNotEmpty()) add("রিপ ফলো-আপ: ${alerts.dueFollowUpVisits.size}")
                if (reminderJobs.isNotEmpty()) add("জরুরি কাজ: ${reminderJobs.size}")
            }
            "সোনালী মেডিকেল অপারেশন রিমাইন্ডার" to parts.joinToString(" • ")
        } else {
            val parts = buildList {
                if (alerts.overdueDeliveries.isNotEmpty()) add("${alerts.overdueDeliveries.size} overdue delivery")
                if (alerts.todayDeliveries.isNotEmpty()) add("${alerts.todayDeliveries.size} delivery today")
                if (alerts.overdueCompanyInvoices.isNotEmpty()) add("${alerts.overdueCompanyInvoices.size} due invoice")
                if (alerts.dueFollowUpVisits.isNotEmpty()) add("${alerts.dueFollowUpVisits.size} rep follow-up")
                if (reminderJobs.isNotEmpty()) add("${reminderJobs.size} staff task due")
            }
            "SONALI MEDICAL Operations Alert" to parts.joinToString(" • ")
        }
    }

    fun postDigestIfNeeded(
        context: Context,
        alerts: OperationsAlertsSummary,
        remindersEnabled: Boolean,
        language: AppLanguage,
    ): Boolean {
        if (!remindersEnabled) {
            NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
            return false
        }
        val digest = buildAlertDigest(alerts, language) ?: return false
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(digest.first)
            .setContentText(digest.second)
            .setStyle(NotificationCompat.BigTextStyle().bigText(digest.second))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        return try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}
