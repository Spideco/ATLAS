package com.atlas.academic.data

import com.atlas.academic.notifications.NotificationScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.ZoneId

class AtlasRepository(private val dao: AtlasDao, private val scheduler: NotificationScheduler) {
    val subjects = dao.observeSubjects()
    val tasks = dao.observeTasks()
    val quickReminders = dao.observeQuickReminders()

    suspend fun saveSubject(subject: SubjectEntity) = if (subject.id == 0L) dao.insertSubject(subject) else { dao.updateSubject(subject); subject.id }
    suspend fun deleteSubject(subject: SubjectEntity) = dao.deleteSubject(subject)
    suspend fun saveTask(form: TaskForm) = withContext(Dispatchers.IO) {
        val entity = TaskEntity(form.id, form.title.trim(), form.subjectId, form.dueDate, form.reminder, form.reminderTime)
        val id = if (entity.id == 0L) dao.insertTask(entity) else { dao.updateTask(entity); entity.id }
        scheduler.scheduleTask(entity.copy(id = id))
    }
    suspend fun setTaskCompleted(task: TaskWithSubject, completed: Boolean) = withContext(Dispatchers.IO) {
        val entity = TaskEntity(task.id, task.title, task.subjectId, task.dueDate, task.reminder, task.reminderTime, completed)
        dao.updateTask(entity); if (completed) scheduler.cancelTask(task.id) else scheduler.scheduleTask(entity)
    }
    suspend fun deleteTask(task: TaskWithSubject) = withContext(Dispatchers.IO) {
        dao.deleteTask(TaskEntity(task.id, task.title, task.subjectId, task.dueDate, task.reminder, task.reminderTime, task.isCompleted))
        scheduler.cancelTask(task.id)
    }
    suspend fun saveQuickReminder(form: QuickReminderForm) {
        val at = form.date.atTime(form.time).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val entity = QuickReminderEntity(form.id, form.title.trim(), at)
        val id = if (entity.id == 0L) dao.insertQuickReminder(entity) else { scheduler.cancelQuickReminder(entity.id); dao.updateQuickReminder(entity); entity.id }
        scheduler.scheduleQuickReminder(entity.copy(id = id))
    }
    suspend fun deleteQuickReminder(reminder: QuickReminderEntity) { scheduler.cancelQuickReminder(reminder.id); dao.deleteQuickReminder(reminder) }
}
