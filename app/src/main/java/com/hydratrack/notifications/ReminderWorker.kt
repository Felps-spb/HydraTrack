package com.hydratrack.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.hydratrack.HydraTrackApp
import com.hydratrack.MainActivity
import com.hydratrack.utils.ApiResult
import com.hydratrack.utils.formatMl
import java.util.Calendar

class ReminderWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as? HydraTrackApp ?: return Result.success()

        val token = app.container.tokenManager.getToken() ?: return Result.success()
        if (token.isBlank()) return Result.success()

        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        if (hour !in 8..21) return Result.success()

        val today = app.container.waterRepository.getToday()
        if (today !is ApiResult.Success) return Result.success()

        val remaining = today.data.goalMl - today.data.totalMl
        if (remaining <= 0) return Result.success()

        val hoursLeft = (22 - hour).coerceAtLeast(1)
        val pacePerHour = (remaining / hoursLeft / 50) * 50

        val message = when {
            remaining <= 300 ->
                "Faltam apenas ${formatMl(remaining)} para bater sua meta! 💪"
            pacePerHour in 50..2000 ->
                "Faltam ${formatMl(remaining)}. Beba ~${formatMl(pacePerHour)} por hora até as 22h para bater a meta! 💧"
            else ->
                "Você ainda precisa beber ${formatMl(remaining)} hoje. 💧"
        }

        showNotification(message)
        return Result.success()
    }

    private fun showNotification(message: String) {
        val manager = NotificationManagerCompat.from(applicationContext)
        if (!manager.areNotificationsEnabled()) return

        createChannel()

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )

        val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Hora de se hidratar! 💧")
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            manager.notify(NOTIFICATION_ID, notification)
        } catch (_: SecurityException) {
        }
    }

    private fun createChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Lembretes de hidratação",
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = "Lembretes para beber água ao longo do dia"
            }
            val manager = applicationContext.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    companion object {
        const val CHANNEL_ID = "hydration_reminders"
        const val NOTIFICATION_ID = 1001
    }
}
