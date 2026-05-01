package com.app.rappelscarburants.domain.model

data class Task(
    val id: Long = 0,
    val title: String,
    val category: TaskCategory,
    val isActive: Boolean = true,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val hasCountdown: Boolean = false,
    val linkedToCalendar: Boolean = false,
    val streak: Int = 0,
    val longestStreak: Int = 0,
    val totalPoints: Int = 0,
    val isCompletedToday: Boolean = false,
    val badges: List<Badge> = emptyList()
)

enum class TaskCategory(val label: String, val emoji: String) {
    HEALTH("Santé", "🦷"),
    HOME("Maison", "🏠"),
    CAR("Voiture", "🚗"),
    SPORT("Sport", "💪"),
    OTHER("Autre", "⭐")
}
