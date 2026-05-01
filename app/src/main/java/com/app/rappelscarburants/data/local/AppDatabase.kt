package com.app.rappelscarburants.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.app.rappelscarburants.data.local.dao.*
import com.app.rappelscarburants.data.local.entities.*

@Database(
    entities = [
        TaskEntity::class,
        StreakEntity::class,
        CompletionEntity::class,
        BadgeEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun taskDao(): TaskDao
    abstract fun streakDao(): StreakDao
    abstract fun completionDao(): CompletionDao
    abstract fun badgeDao(): BadgeDao
}
