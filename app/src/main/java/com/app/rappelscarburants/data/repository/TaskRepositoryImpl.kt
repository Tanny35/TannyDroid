package com.app.rappelscarburants.data.repository

import com.app.rappelscarburants.data.local.dao.*
import com.app.rappelscarburants.data.local.entities.*
import com.app.rappelscarburants.domain.model.*
import com.app.rappelscarburants.domain.repository.*
import kotlinx.coroutines.flow.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import javax.inject.Inject

class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val streakDao: StreakDao,
    private val completionDao: CompletionDao,
    private val badgeDao: BadgeDao
) : TaskRepository {

    private val dateFormatter = DateTimeFormatter.ISO_LOCAL_DATE

    override fun observeTasks(): Flow<List<Task>> {
        return taskDao.observeActiveTasks().map { taskEntities ->
            taskEntities.map { entity -> enrichTask(entity) }
        }
    }

    private suspend fun enrichTask(entity: TaskEntity): Task {
        val today = LocalDate.now().format(dateFormatter)
        val streak = streakDao.getStreak(entity.id)
        val isCompletedToday = completionDao.getCompletionForDate(entity.id, today) != null
        val badges = badgeDao.observeBadgesForTask(entity.id).first()

        return Task(
            id = entity.id,
            title = entity.title,
            category = TaskCategory.valueOf(entity.category),
            isActive = entity.isActive,
            reminderHour = entity.reminderHour,
            reminderMinute = entity.reminderMinute,
            hasCountdown = entity.hasCountdown,
            linkedToCalendar = entity.linkedToCalendar,
            streak = streak?.currentStreak ?: 0,
            longestStreak = streak?.longestStreak ?: 0,
            totalPoints = streak?.totalPoints ?: 0,
            isCompletedToday = isCompletedToday,
            badges = badges.map { b ->
                val def = BadgeDefinitions.all.find { it.key == b.badgeKey }
                Badge(b.id, b.badgeKey, def?.title ?: b.badgeKey, def?.emoji ?: "🏅", def?.description ?: "", b.unlockedAt)
            }
        )
    }

    override suspend fun getTask(id: Long): Task? {
        val entity = taskDao.getById(id) ?: return null
        return enrichTask(entity)
    }

    override suspend fun createTask(task: Task): Long {
        val entity = TaskEntity(
            title = task.title,
            category = task.category.name,
            reminderHour = task.reminderHour,
            reminderMinute = task.reminderMinute,
            hasCountdown = task.hasCountdown,
            linkedToCalendar = task.linkedToCalendar
        )
        val id = taskDao.insert(entity)
        streakDao.upsert(StreakEntity(taskId = id))
        return id
    }

    override suspend fun updateTask(task: Task) {
        taskDao.update(TaskEntity(
            id = task.id,
            title = task.title,
            category = task.category.name,
            reminderHour = task.reminderHour,
            reminderMinute = task.reminderMinute,
            hasCountdown = task.hasCountdown,
            linkedToCalendar = task.linkedToCalendar
        ))
    }

    override suspend fun deleteTask(id: Long) {
        taskDao.softDelete(id)
    }

    override suspend fun completeTask(taskId: Long): CompleteResult {
        val today = LocalDate.now()
        val todayStr = today.format(dateFormatter)

        if (completionDao.getCompletionForDate(taskId, todayStr) != null) {
            return CompleteResult.AlreadyDoneToday
        }

        completionDao.insert(CompletionEntity(taskId = taskId, completedDate = todayStr))

        val streak = streakDao.getStreak(taskId) ?: StreakEntity(taskId = taskId)
        val yesterday = today.minusDays(1).format(dateFormatter)
        val isConsecutive = streak.lastCompletedDate == yesterday || streak.lastCompletedDate == todayStr

        val newStreak = if (isConsecutive) streak.currentStreak + 1 else 1
        val newLongest = maxOf(streak.longestStreak, newStreak)
        val newPoints = streak.totalPoints + 10 + (newStreak * 2)

        streakDao.upsert(streak.copy(
            currentStreak = newStreak,
            longestStreak = newLongest,
            lastCompletedDate = todayStr,
            totalPoints = newPoints
        ))

        val newBadges = checkAndAwardBadges(taskId, newStreak, newPoints)
        return CompleteResult.Success(newStreak, newBadges)
    }

    private suspend fun checkAndAwardBadges(taskId: Long, streak: Int, totalPoints: Int): List<Badge> {
        val task = taskDao.getById(taskId) ?: return emptyList()
        val awarded = mutableListOf<Badge>()

        val relevantDefs = BadgeDefinitions.all.filter { def ->
            def.category == task.category || def.category == "GLOBAL"
        }

        for (def in relevantDefs) {
            val alreadyHas = badgeDao.getBadgeByKey(def.key) != null
            if (alreadyHas) continue

            val earned = when {
                def.category == "GLOBAL" -> totalPoints / 10 >= def.requiredStreak
                else -> streak >= def.requiredStreak
            }

            if (earned) {
                badgeDao.insert(BadgeEntity(taskId = taskId, badgeKey = def.key))
                awarded.add(Badge(0, def.key, def.title, def.emoji, def.description, System.currentTimeMillis()))
            }
        }
        return awarded
    }

    override suspend fun freezeStreak(taskId: Long): FreezeResult {
        val streak = streakDao.getStreak(taskId) ?: return FreezeResult.NoStreakToSave
        if (streak.currentStreak == 0) return FreezeResult.NoStreakToSave

        val currentMonth = java.time.LocalDate.now().monthValue
        val freezesThisMonth = if (streak.freezeResetMonth != currentMonth) 0 else streak.freezesUsedThisMonth

        if (freezesThisMonth >= 2) return FreezeResult.NoFreezesLeft

        val today = LocalDate.now().format(dateFormatter)
        completionDao.insert(CompletionEntity(taskId = taskId, completedDate = today))
        streakDao.upsert(streak.copy(
            lastCompletedDate = today,
            freezesUsedThisMonth = freezesThisMonth + 1,
            freezeResetMonth = currentMonth
        ))
        return FreezeResult.Success
    }
}
