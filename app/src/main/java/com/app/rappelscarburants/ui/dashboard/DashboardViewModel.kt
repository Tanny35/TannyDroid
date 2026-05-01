package com.app.rappelscarburants.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.rappelscarburants.domain.model.FuelType
import com.app.rappelscarburants.domain.model.Station
import com.app.rappelscarburants.domain.model.Task
import com.app.rappelscarburants.domain.repository.CarburantsRepository
import com.app.rappelscarburants.domain.repository.TaskRepository
import com.app.rappelscarburants.util.UserPreferences
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DashboardUiState(
    val nextTask: Task? = null,
    val totalStreak: Int = 0,
    val tasksDoneToday: Int = 0,
    val totalTasks: Int = 0,
    val cheapestStation: Station? = null,
    val favoriteFuel: FuelType = FuelType.GAZOLE,
    val isLoading: Boolean = true
)

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val taskRepo: TaskRepository,
    private val carburantsRepo: CarburantsRepository,
    private val prefs: UserPreferences
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                taskRepo.observeTasks(),
                prefs.favoriteFuel
            ) { tasks, fuelStr ->
                val fuel = try { FuelType.valueOf(fuelStr) } catch (e: Exception) { FuelType.GAZOLE }
                val nextTask = tasks.firstOrNull { !it.isCompletedToday }
                val totalStreak = tasks.sumOf { it.streak }
                val doneToday = tasks.count { it.isCompletedToday }
                _uiState.update {
                    it.copy(
                        nextTask = nextTask,
                        totalStreak = totalStreak,
                        tasksDoneToday = doneToday,
                        totalTasks = tasks.size,
                        favoriteFuel = fuel,
                        isLoading = false
                    )
                }
            }.collect()
        }
    }
}
