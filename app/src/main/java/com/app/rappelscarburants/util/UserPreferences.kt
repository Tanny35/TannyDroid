package com.app.rappelscarburants.util

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_prefs")

@Singleton
class UserPreferences @Inject constructor(@ApplicationContext private val context: Context) {

    companion object {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val FAVORITE_FUEL = stringPreferencesKey("favorite_fuel")
        val SEARCH_RADIUS_KM = intPreferencesKey("search_radius_km")
        val LAST_KNOWN_LAT = floatPreferencesKey("last_lat")
        val LAST_KNOWN_LON = floatPreferencesKey("last_lon")
    }

    val onboardingDone: Flow<Boolean> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[ONBOARDING_DONE] ?: false }

    val favoriteFuel: Flow<String> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[FAVORITE_FUEL] ?: "GAZOLE" }

    val searchRadiusKm: Flow<Int> = context.dataStore.data
        .catch { emit(emptyPreferences()) }
        .map { it[SEARCH_RADIUS_KM] ?: 5 }

    suspend fun setOnboardingDone(done: Boolean) {
        context.dataStore.edit { it[ONBOARDING_DONE] = done }
    }

    suspend fun setFavoriteFuel(fuel: String) {
        context.dataStore.edit { it[FAVORITE_FUEL] = fuel }
    }

    suspend fun setLastLocation(lat: Double, lon: Double) {
        context.dataStore.edit {
            it[LAST_KNOWN_LAT] = lat.toFloat()
            it[LAST_KNOWN_LON] = lon.toFloat()
        }
    }

    suspend fun setSearchRadius(km: Int) {
        context.dataStore.edit { it[SEARCH_RADIUS_KM] = km }
    }
}
