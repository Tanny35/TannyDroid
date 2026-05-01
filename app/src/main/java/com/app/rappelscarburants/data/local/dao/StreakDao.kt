package com.app.rappelscarburants.data.local.dao

import androidx.room.*
import com.app.rappelscarburants.data.local.entities.StreakEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StreakDao {
    @Query("SELECT * FROM streaks WHERE taskId = :taskId")
    fun observeStreak(taskId: Long): Flow<StreakEntity?>

    @Query("SELECT * FROM streaks WHERE taskId = :taskId")
    suspend fun getStreak(taskId: Long): StreakEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(streak: StreakEntity)

    @Query("SELECT SUM(currentStreak) FROM streaks")
    fun observeTotalStreak(): Flow<Int?>
}
