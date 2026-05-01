package com.app.rappelscarburants.data.local.dao

import androidx.room.*
import com.app.rappelscarburants.data.local.entities.BadgeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BadgeDao {
    @Query("SELECT * FROM badges ORDER BY unlockedAt DESC")
    fun observeAllBadges(): Flow<List<BadgeEntity>>

    @Query("SELECT * FROM badges WHERE taskId = :taskId")
    fun observeBadgesForTask(taskId: Long): Flow<List<BadgeEntity>>

    @Query("SELECT * FROM badges WHERE badgeKey = :key LIMIT 1")
    suspend fun getBadgeByKey(key: String): BadgeEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(badge: BadgeEntity)
}
