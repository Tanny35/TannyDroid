package com.app.rappelscarburants.di

import android.content.Context
import androidx.room.Room
import com.app.rappelscarburants.data.local.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(context, AppDatabase::class.java, "rappels_carburants.db")
            .fallbackToDestructiveMigration()
            .build()
    }

    @Provides fun provideTaskDao(db: AppDatabase) = db.taskDao()
    @Provides fun provideStreakDao(db: AppDatabase) = db.streakDao()
    @Provides fun provideCompletionDao(db: AppDatabase) = db.completionDao()
    @Provides fun provideBadgeDao(db: AppDatabase) = db.badgeDao()
}
