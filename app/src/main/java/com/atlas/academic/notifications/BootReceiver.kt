package com.atlas.academic.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.atlas.academic.data.AtlasDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            val scheduler = NotificationScheduler(context)
            val dao = AtlasDatabase.get(context).dao()
            dao.allTasks().forEach(scheduler::scheduleTask)
            dao.allQuickReminders().forEach(scheduler::scheduleQuickReminder)
            pending.finish()
        }
    }
}
