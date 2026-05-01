package com.app.rappelscarburants.domain.repository

import com.app.rappelscarburants.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun observeTasks(): Flow<List<Task>>
    suspend fun getTask(id: Long): Task?
    suspend fun createTask(task: Task): Long
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(id: Long)
    suspend fun completeTask(taskId: Long): CompleteResult
    suspend fun freezeStreak(taskId: Long): FreezeResult
}

sealed class CompleteResult {
    data class Success(val newStreak: Int, val newBadges: List<com.app.rappelscarburants.domain.model.Badge>) : CompleteResult()
    object AlreadyDoneToday : CompleteResult()
}

sealed class FreezeResult {
    object Success : FreezeResult()
    object NoFreezesLeft : FreezeResult()
    object NoStreakToSave : FreezeResult()
}
