package com.app.rappelscarburants.data.local.dao

import androidx.room.*
import com.app.rappelscarburants.data.local.entities.CompletionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CompletionDao {
    @Query("SELECT * FROM completions WHERE taskId = :taskId ORDER BY completedAt DESC")
    fun observeCompletions(taskId: Long): Flow<List<CompletionEntity>>

    @Query("SELECT * FROM completions WHERE taskId = :taskId AND completedDate = :date LIMIT 1")
    suspend fun getCompletionForDate(taskId: Long, date: String): CompletionEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(completion: CompletionEntity)

    @Query("SELECT COUNT(*) FROM completions WHERE completedDate = :date")
    suspend fun countCompletionsForDate(date: String): Int
}
