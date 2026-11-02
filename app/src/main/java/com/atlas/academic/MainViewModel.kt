package com.atlas.academic

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.atlas.academic.data.*
import com.atlas.academic.notifications.NotificationScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AtlasRepository(AtlasDatabase.get(application).dao(), NotificationScheduler(application))
    val subjects = repository.subjects.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val tasks = repository.tasks.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val quickReminders = repository.quickReminders.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    fun saveSubject(item: SubjectEntity) = viewModelScope.launch { repository.saveSubject(item) }
    fun deleteSubject(item: SubjectEntity) = viewModelScope.launch { repository.deleteSubject(item) }
    fun saveTask(item: TaskForm) = viewModelScope.launch { repository.saveTask(item) }
    init { viewModelScope.launch { repository.purgeCompletedTasks() } }
    fun complete(task: TaskWithSubject) = viewModelScope.launch { repository.completeTask(task) }
    fun deleteTask(task: TaskWithSubject) = viewModelScope.launch { repository.deleteTask(task) }
    fun saveQuick(item: QuickReminderForm) = viewModelScope.launch { repository.saveQuickReminder(item) }
    fun deleteQuick(item: QuickReminderEntity) = viewModelScope.launch { repository.deleteQuickReminder(item) }
}
