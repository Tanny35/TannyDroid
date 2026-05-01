package com.app.rappelscarburants.ui.rappels

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.rappelscarburants.domain.model.Task
import com.app.rappelscarburants.domain.model.TaskCategory
import com.app.rappelscarburants.domain.repository.TaskRepository
import com.app.rappelscarburants.util.NotificationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddTaskUiState(
    val taskId: Long? = null,
    val title: String = "",
    val category: TaskCategory = TaskCategory.OTHER,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val hasCountdown: Boolean = false,
    val linkedToCalendar: Boolean = false,
    val isSaving: Boolean = false,
    val saved: Boolean = false
)

@HiltViewModel
class AddTaskViewModel @Inject constructor(
    private val taskRepo: TaskRepository,
    private val notificationHelper: NotificationHelper,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(AddTaskUiState())
    val state: StateFlow<AddTaskUiState> = _state.asStateFlow()

    init {
        val taskId = savedStateHandle.get<Long>("taskId")
        if (taskId != null && taskId > 0) {
            viewModelScope.launch {
                taskRepo.getTask(taskId)?.let { task ->
                    _state.update {
                        it.copy(
                            taskId = task.id, title = task.title, category = task.category,
                            reminderHour = task.reminderHour, reminderMinute = task.reminderMinute,
                            hasCountdown = task.hasCountdown, linkedToCalendar = task.linkedToCalendar
                        )
                    }
                }
            }
        }
    }

    fun setTitle(t: String) = _state.update { it.copy(title = t) }
    fun setCategory(c: TaskCategory) = _state.update { it.copy(category = c) }
    fun setReminderTime(h: Int, m: Int) = _state.update { it.copy(reminderHour = h, reminderMinute = m) }
    fun setHasCountdown(v: Boolean) = _state.update { it.copy(hasCountdown = v) }
    fun setLinkedToCalendar(v: Boolean) = _state.update { it.copy(linkedToCalendar = v) }

    fun save() {
        val s = _state.value
        if (s.title.isBlank()) return
        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            val task = Task(
                id = s.taskId ?: 0L,
                title = s.title.trim(),
                category = s.category,
                reminderHour = s.reminderHour,
                reminderMinute = s.reminderMinute,
                hasCountdown = s.hasCountdown,
                linkedToCalendar = s.linkedToCalendar
            )
            val id = if (s.taskId == null) {
                taskRepo.createTask(task)
            } else {
                taskRepo.updateTask(task)
                s.taskId
            }
            notificationHelper.scheduleTaskNotification(context, id, task.title, task.reminderHour, task.reminderMinute)
            _state.update { it.copy(isSaving = false, saved = true) }
        }
    }
}
