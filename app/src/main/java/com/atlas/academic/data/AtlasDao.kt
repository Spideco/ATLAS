package com.atlas.academic.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AtlasDao {
    @Query("SELECT * FROM subjects ORDER BY name COLLATE NOCASE") fun observeSubjects(): Flow<List<SubjectEntity>>
    @Insert(onConflict = OnConflictStrategy.ABORT) suspend fun insertSubject(subject: SubjectEntity): Long
    @Update suspend fun updateSubject(subject: SubjectEntity)
    @Delete suspend fun deleteSubject(subject: SubjectEntity)

    @Query("""SELECT t.*, s.name AS subjectName, s.color AS subjectColor FROM tasks t
        LEFT JOIN subjects s ON s.id = t.subjectId ORDER BY t.isCompleted, t.dueDate, t.title""")
    fun observeTasks(): Flow<List<TaskWithSubject>>
    @Query("SELECT * FROM tasks WHERE id = :id") suspend fun taskById(id: Long): TaskEntity?
    @Query("SELECT * FROM tasks") suspend fun allTasks(): List<TaskEntity>
    @Insert suspend fun insertTask(task: TaskEntity): Long
    @Update suspend fun updateTask(task: TaskEntity)
    @Delete suspend fun deleteTask(task: TaskEntity)
    @Query("DELETE FROM tasks WHERE isCompleted = 1") suspend fun deleteCompletedTasks(): Int

    @Query("SELECT * FROM quick_reminders ORDER BY triggerAt") fun observeQuickReminders(): Flow<List<QuickReminderEntity>>
    @Query("SELECT * FROM quick_reminders") suspend fun allQuickReminders(): List<QuickReminderEntity>
    @Insert suspend fun insertQuickReminder(reminder: QuickReminderEntity): Long
    @Update suspend fun updateQuickReminder(reminder: QuickReminderEntity)
    @Delete suspend fun deleteQuickReminder(reminder: QuickReminderEntity)
}
