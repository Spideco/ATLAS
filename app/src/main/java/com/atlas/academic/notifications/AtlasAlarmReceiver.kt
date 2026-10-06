package com.atlas.academic.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.atlas.academic.R
import com.atlas.academic.MainActivity

class AtlasAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(CHANNEL_ID, "Lembretes do Atlas", NotificationManager.IMPORTANCE_HIGH)
        manager.createNotificationChannel(channel)
        val title = intent.getStringExtra(NotificationScheduler.EXTRA_TITLE) ?: "Lembrete Atlas"
        val isTask = intent.action == NotificationScheduler.ACTION_TASK
        val content = if (isTask) "Tarefa com entrega em ${intent.getStringExtra(NotificationScheduler.EXTRA_DUE) ?: "breve"}." else "Está na hora do seu lembrete."
        manager.notify(
            (intent.getLongExtra(NotificationScheduler.EXTRA_ID, 0) % Int.MAX_VALUE).toInt(),
            NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.logo)
                .setContentTitle(title).setContentText(intent.getStringExtra(NotificationScheduler.EXTRA_DATE)?.let { "Lembrete agendado para $it." } ?: content).setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(PendingIntent.getActivity(context, 0, Intent(context, MainActivity::class.java), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE))
                .setAutoCancel(true).build()
        )
    }
    companion object { const val CHANNEL_ID = "atlas_reminders" }
}
