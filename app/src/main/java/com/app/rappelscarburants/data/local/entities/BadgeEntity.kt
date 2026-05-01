package com.app.rappelscarburants.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "badges")
data class BadgeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val badgeKey: String,                 // e.g. "HEALTH_10", "CAR_30"
    val unlockedAt: Long = System.currentTimeMillis()
)
