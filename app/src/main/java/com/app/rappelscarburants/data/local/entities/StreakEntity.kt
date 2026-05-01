package com.app.rappelscarburants.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "streaks")
data class StreakEntity(
    @PrimaryKey val taskId: Long,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val lastCompletedDate: String = "",   // ISO date "2024-11-01"
    val totalPoints: Int = 0,
    val freezesUsedThisMonth: Int = 0,
    val freezeResetMonth: Int = -1        // month number when freeze was reset
)
