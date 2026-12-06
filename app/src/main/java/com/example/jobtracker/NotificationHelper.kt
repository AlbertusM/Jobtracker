package com.jobtracker.reminders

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
import com.jobtracker.MainActivity
import com.jobtracker.R
import com.jobtracker.domain.AttentionItem
import com.jobtracker.domain.AttentionReason

object NotificationHelper {
    const val CHANNEL_ID = "jobtracker_reminders"
    private const val NOTIFICATION_ID = 3001

    fun createChannel(context: Context) {
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Application Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Follow-up prompts and 14-day no-response application checks"
        }
        manager.createNotificationChannel(channel)
    }

    fun showSummaryNotification(context: Context, items: List<AttentionItem>) {
        if (items.isEmpty()) return

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        createChannel(context)

        val followUpCount = items.count { it.reason == AttentionReason.FOLLOW_UP_DUE }
        val staleCount = items.count { it.reason == AttentionReason.STALE_14_DAYS }

        val title = when {
            followUpCount > 0 && staleCount > 0 ->
                "$followUpCount follow-ups due · $staleCount stale (14d+)"
            followUpCount > 0 ->
                "$followUpCount application ${if (followUpCount == 1) "needs" else "need"} a follow-up"
            else ->
                "$staleCount ${if (staleCount == 1) "application has" else "applications have"} no response after 14 days"
        }

        val preview = items.take(3).joinToString(", ") {
            "${it.application.roleTitle} (${it.application.companyName})"
        }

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
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(preview)
            .setStyle(NotificationCompat.BigTextStyle().bigText(preview))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
    }
}