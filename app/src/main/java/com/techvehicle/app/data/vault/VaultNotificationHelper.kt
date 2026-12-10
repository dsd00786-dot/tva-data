package com.techvehicle.app.data.vault

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.techvehicle.app.MainActivity
import com.techvehicle.app.R
import com.techvehicle.app.data.model.ExpiryReminderTier
import com.techvehicle.app.data.model.VaultReminderAlert

object VaultNotificationHelper {
    private const val CHANNEL_ID = "tva_document_expiry"
    private const val CHANNEL_NAME = "Document Expiry Reminders"
    private const val DIGEST_NOTIFICATION_ID = 4201

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            CHANNEL_NAME,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Local alerts for upcoming and expired vehicle documents in TVA Smart Document Vault."
        }
        manager.createNotificationChannel(channel)
    }

    fun dispatchLocalExpirySummary(
        context: Context,
        alerts: List<VaultReminderAlert>
    ): Boolean {
        if (alerts.isEmpty() || !hasNotificationPermission(context)) return false
        ensureChannel(context)
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return false

        val expiredCount = alerts.count { it.expiryInfo.tier == ExpiryReminderTier.EXPIRED }
        val urgentCount = alerts.count {
            it.expiryInfo.tier == ExpiryReminderTier.EXPIRES_TODAY ||
                it.expiryInfo.tier == ExpiryReminderTier.EXPIRES_1_7_DAYS
        }
        val topAlert = alerts.first()
        val summaryTitle = when {
            expiredCount > 0 -> "$expiredCount Expired • ${alerts.size} Vault Alert(s)"
            urgentCount > 0 -> "$urgentCount Urgent Document Renewal(s)"
            else -> "${alerts.size} Document(s) Expiring Soon"
        }
        val summaryBody = "${topAlert.document.title} (${topAlert.document.vehicleNumber}): ${topAlert.expiryInfo.badgeText}"

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_3d_doc_locker)
            .setContentTitle(summaryTitle)
            .setContentText(summaryBody)
            .setStyle(NotificationCompat.BigTextStyle().bigText(
                alerts.take(4).joinToString("\n") {
                    "• ${it.document.title} (${it.document.vehicleNumber}) — ${it.expiryInfo.badgeText}"
                }
            ))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()

        return runCatching {
            manager.notify(DIGEST_NOTIFICATION_ID, notification)
            true
        }.getOrDefault(false)
    }
}
