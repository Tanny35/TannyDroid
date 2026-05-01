package com.app.rappelscarburants.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val category: String,          // HEALTH, HOME, CAR, SPORT, OTHER
    val isActive: Boolean = true,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val hasCountdown: Boolean = false,
    val linkedToCalendar: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
