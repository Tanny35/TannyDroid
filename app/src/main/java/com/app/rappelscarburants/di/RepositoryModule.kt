package com.app.rappelscarburants.di

import com.app.rappelscarburants.data.repository.CarburantsRepositoryImpl
import com.app.rappelscarburants.data.repository.PreferencesRepositoryImpl
import com.app.rappelscarburants.data.repository.TaskRepositoryImpl
import com.app.rappelscarburants.domain.repository.CarburantsRepository
import com.app.rappelscarburants.domain.repository.PreferencesRepository
import com.app.rappelscarburants.domain.repository.TaskRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindTaskRepo(impl: TaskRepositoryImpl): TaskRepository
    @Binds @Singleton abstract fun bindCarburantsRepo(impl: CarburantsRepositoryImpl): CarburantsRepository
    @Binds @Singleton abstract fun bindPreferencesRepo(impl: PreferencesRepositoryImpl): PreferencesRepository
}
