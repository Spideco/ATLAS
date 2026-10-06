package com.atlas.academic.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.atlas.academic.data.QuickReminderEntity
import com.atlas.academic.data.TaskEntity
import com.atlas.academic.data.TaskReminder
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

class NotificationScheduler(private val context: Context) {
    private val alarms = context.getSystemService(AlarmManager::class.java)

    fun scheduleTask(task: TaskEntity) {
        cancelTask(task.id)
        if (task.isCompleted || task.reminder == TaskReminder.NONE) return
        val today = LocalDate.now()
        val dates = when (task.reminder) {
            TaskReminder.ONE_DAY_BEFORE -> listOf(task.dueDate.minusDays(1))
            TaskReminder.TWO_DAYS_BEFORE -> listOf(task.dueDate.minusDays(2))
            TaskReminder.EVERY_DAY -> generateSequence(today) { it.plusDays(1) }.takeWhile { !it.isAfter(task.dueDate) }.toList()
            TaskReminder.NONE -> emptyList()
        }.filter { !it.isBefore(today) }
        dates.forEachIndexed { index, date ->
            val at = date.atTime(task.reminderTime).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
            if (at > System.currentTimeMillis()) setExact(at, taskIntent(task, index), taskRequestCode(task.id, index))
        }
    }

    fun cancelTask(taskId: Long) {
        // A task cannot have more alarms than the number of days to its delivery date. This range also clears old edits.
        repeat(3660) { index -> alarms.cancel(pending(taskIntent(taskId, index), taskRequestCode(taskId, index))) }
    }

    fun scheduleQuickReminder(reminder: QuickReminderEntity) {
        cancelQuickReminder(reminder.id)
        if (reminder.isEnabled && reminder.triggerAt > System.currentTimeMillis()) {
            setExact(reminder.triggerAt, quickIntent(reminder), quickRequestCode(reminder.id))
        }
    }

    fun cancelQuickReminder(id: Long) = alarms.cancel(pending(quickIntent(id), quickRequestCode(id)))

    private fun setExact(at: Long, intent: Intent, requestCode: Int) {
        val pi = pending(intent, requestCode)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarms.canScheduleExactAlarms()) {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        } else {
            alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        }
    }

    private fun taskIntent(task: TaskEntity, occurrence: Int) = Intent(context, AtlasAlarmReceiver::class.java)
        .setAction(ACTION_TASK).putExtra(EXTRA_ID, task.id).putExtra(EXTRA_TITLE, task.title).putExtra(EXTRA_DUE, task.dueDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"))).putExtra(EXTRA_OCCURRENCE, occurrence)
    private fun taskIntent(id: Long, occurrence: Int) = Intent(context, AtlasAlarmReceiver::class.java)
        .setAction(ACTION_TASK).putExtra(EXTRA_ID, id).putExtra(EXTRA_OCCURRENCE, occurrence)
    private fun quickIntent(reminder: QuickReminderEntity) = Intent(context, AtlasAlarmReceiver::class.java)
        .setAction(ACTION_QUICK).putExtra(EXTRA_ID, reminder.id).putExtra(EXTRA_TITLE, reminder.title).putExtra(EXTRA_DATE, java.time.Instant.ofEpochMilli(reminder.triggerAt).atZone(ZoneId.systemDefault()).format(DateTimeFormatter.ofPattern("dd/MM/yyyy")))
    private fun quickIntent(id: Long) = Intent(context, AtlasAlarmReceiver::class.java).setAction(ACTION_QUICK).putExtra(EXTRA_ID, id)
    private fun pending(intent: Intent, code: Int) = PendingIntent.getBroadcast(context, code, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
    private fun taskRequestCode(id: Long, occurrence: Int) = (id % 500_000).toInt() * 10_000 + occurrence
    private fun quickRequestCode(id: Long) = 900_000_000 + (id % 100_000_000).toInt()

    companion object {
        const val ACTION_TASK = "com.atlas.academic.TASK_REMINDER"
        const val ACTION_QUICK = "com.atlas.academic.QUICK_REMINDER"
        const val EXTRA_ID = "id"
        const val EXTRA_TITLE = "title"
        const val EXTRA_DUE = "due"
        const val EXTRA_OCCURRENCE = "occurrence"
        const val EXTRA_DATE = "date"
    }
}
