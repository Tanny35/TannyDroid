package com.app.rappelscarburants.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.app.rappelscarburants.domain.model.FuelType
import com.app.rappelscarburants.domain.repository.PreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context
) : PreferencesRepository {

    private object Keys {
        val FAVORITE_FUEL = stringPreferencesKey("favorite_fuel")
        val ONBOARDING_COMPLETE = booleanPreferencesKey("onboarding_complete")
        val SEARCH_RADIUS = floatPreferencesKey("search_radius")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
    }

    override suspend fun getFavoriteFuel(): FuelType? {
        val key = context.dataStore.data.first()[Keys.FAVORITE_FUEL] ?: return null
        return FuelType.entries.find { it.name == key }
    }

    override suspend fun setFavoriteFuel(fuel: FuelType) {
        context.dataStore.edit { it[Keys.FAVORITE_FUEL] = fuel.name }
    }

    override suspend fun isOnboardingComplete(): Boolean =
        context.dataStore.data.first()[Keys.ONBOARDING_COMPLETE] ?: false

    override suspend fun setOnboardingComplete() {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETE] = true }
    }

    override suspend fun getSearchRadius(): Float =
        context.dataStore.data.first()[Keys.SEARCH_RADIUS] ?: 5f

    override suspend fun setSearchRadius(radius: Float) {
        context.dataStore.edit { it[Keys.SEARCH_RADIUS] = radius }
    }

    override suspend fun areNotificationsEnabled(): Boolean =
        context.dataStore.data.first()[Keys.NOTIFICATIONS_ENABLED] ?: true

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.NOTIFICATIONS_ENABLED] = enabled }
    }
}
