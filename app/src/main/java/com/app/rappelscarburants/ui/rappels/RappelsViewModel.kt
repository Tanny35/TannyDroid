package com.app.rappelscarburants.ui.rappels

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.rappelscarburants.domain.model.Badge
import com.app.rappelscarburants.domain.model.Task
import com.app.rappelscarburants.domain.model.TaskCategory
import com.app.rappelscarburants.domain.repository.CompleteResult
import com.app.rappelscarburants.domain.repository.FreezeResult
import com.app.rappelscarburants.domain.repository.TaskRepository
import com.app.rappelscarburants.util.NotificationHelper
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RappelsUiState(
    val tasks: List<Task> = emptyList(),
    val isLoading: Boolean = true,
    val newBadges: List<Badge> = emptyList(),
    val showBadgeDialog: Boolean = false,
    val snackbarMessage: String? = null,
    val filterCategory: TaskCategory? = null
)

@HiltViewModel
class RappelsViewModel @Inject constructor(
    private val taskRepo: TaskRepository,
    private val notificationHelper: NotificationHelper,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(RappelsUiState())
    val uiState: StateFlow<RappelsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            taskRepo.observeTasks().collect { tasks ->
                _uiState.update { it.copy(tasks = tasks, isLoading = false) }
            }
        }
    }

    fun completeTask(taskId: Long) {
        viewModelScope.launch {
            when (val result = taskRepo.completeTask(taskId)) {
                is CompleteResult.Success -> {
                    val msg = if (result.newStreak > 1) "🔥 Série : ${result.newStreak} jours !" else "✅ Tâche accomplie !"
                    _uiState.update {
                        it.copy(
                            snackbarMessage = msg,
                            newBadges = result.newBadges,
                            showBadgeDialog = result.newBadges.isNotEmpty()
                        )
                    }
                }
                is CompleteResult.AlreadyDoneToday -> {
                    _uiState.update { it.copy(snackbarMessage = "Déjà fait aujourd'hui 👍") }
                }
            }
        }
    }

    fun freezeStreak(taskId: Long) {
        viewModelScope.launch {
            when (taskRepo.freezeStreak(taskId)) {
                is FreezeResult.Success -> _uiState.update { it.copy(snackbarMessage = "❄️ Série préservée !") }
                is FreezeResult.NoFreezesLeft -> _uiState.update { it.copy(snackbarMessage = "Plus de gels disponibles ce mois-ci") }
                is FreezeResult.NoStreakToSave -> _uiState.update { it.copy(snackbarMessage = "Aucune série à préserver") }
            }
        }
    }

    fun dismissBadgeDialog() = _uiState.update { it.copy(showBadgeDialog = false, newBadges = emptyList()) }
    fun clearSnackbar() = _uiState.update { it.copy(snackbarMessage = null) }
    fun setFilter(category: TaskCategory?) = _uiState.update { it.copy(filterCategory = category) }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            notificationHelper.cancelTaskNotification(context, taskId)
            taskRepo.deleteTask(taskId)
        }
    }
}
