package com.app.rappelscarburants.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "completions")
data class CompletionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val taskId: Long,
    val completedDate: String,            // ISO date
    val completedAt: Long = System.currentTimeMillis()
)
