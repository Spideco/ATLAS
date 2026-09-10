package com.atlas.academic.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime

@Entity(tableName = "subjects", indices = [Index(value = ["name"], unique = true)])
data class SubjectEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val color: Long = 0xFF1E88E5
)

enum class TaskReminder { NONE, ONE_DAY_BEFORE, TWO_DAYS_BEFORE, EVERY_DAY }

@Entity(
    tableName = "tasks",
    foreignKeys = [ForeignKey(
        entity = SubjectEntity::class,
        parentColumns = ["id"], childColumns = ["subjectId"], onDelete = ForeignKey.SET_NULL
    )],
    indices = [Index("subjectId"), Index("dueDate")]
)
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val subjectId: Long? = null,
    val dueDate: LocalDate,
    val reminder: TaskReminder = TaskReminder.NONE,
    val reminderTime: LocalTime = LocalTime.of(9, 0),
    val isCompleted: Boolean = false
)

@Entity(tableName = "quick_reminders", indices = [Index("triggerAt")])
data class QuickReminderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val triggerAt: Long,
    val isEnabled: Boolean = true
)

data class TaskWithSubject(
    val id: Long,
    val title: String,
    val subjectId: Long?,
    val dueDate: LocalDate,
    val reminder: TaskReminder,
    val reminderTime: LocalTime,
    val isCompleted: Boolean,
    val subjectName: String?,
    val subjectColor: Long?
)

data class TaskForm(
    val id: Long = 0,
    val title: String = "",
    val subjectId: Long? = null,
    val dueDate: LocalDate = LocalDate.now(),
    val reminder: TaskReminder = TaskReminder.NONE,
    val reminderTime: LocalTime = LocalTime.of(9, 0)
)

data class QuickReminderForm(
    val id: Long = 0,
    val title: String = "",
    val date: LocalDate = LocalDate.now(),
    val time: LocalTime = LocalTime.now().plusMinutes(5).withSecond(0).withNano(0)
)
