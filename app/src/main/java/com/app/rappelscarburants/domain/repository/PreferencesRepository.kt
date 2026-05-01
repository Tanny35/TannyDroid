package com.app.rappelscarburants.domain.repository

import com.app.rappelscarburants.domain.model.FuelType

interface PreferencesRepository {
    suspend fun getFavoriteFuel(): FuelType?
    suspend fun setFavoriteFuel(fuel: FuelType)
    suspend fun isOnboardingComplete(): Boolean
    suspend fun setOnboardingComplete()
    suspend fun getSearchRadius(): Float
    suspend fun setSearchRadius(radius: Float)
    suspend fun areNotificationsEnabled(): Boolean
    suspend fun setNotificationsEnabled(enabled: Boolean)
}
