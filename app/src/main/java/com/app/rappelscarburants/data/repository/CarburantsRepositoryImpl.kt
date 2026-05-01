package com.app.rappelscarburants.data.repository

import android.content.Context
import androidx.core.content.edit
import com.app.rappelscarburants.data.remote.api.CarburantsApiService
import com.app.rappelscarburants.data.remote.dto.StationXml
import com.app.rappelscarburants.domain.model.FuelType
import com.app.rappelscarburants.domain.model.Station
import com.app.rappelscarburants.domain.repository.CarburantsRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CarburantsRepositoryImpl @Inject constructor(
    private val api: CarburantsApiService,
    @ApplicationContext private val context: Context,
    private val gson: Gson
) : CarburantsRepository {

    private val _cachedStations = MutableStateFlow<List<Station>>(emptyList())
    private val prefs by lazy {
        context.getSharedPreferences("carburants_cache", Context.MODE_PRIVATE)
    }

    companion object {
        private const val CACHE_TTL_MS = 10 * 60 * 1000L  // 10 minutes
    }

    init {
        loadCacheFromDisk()
    }

    private fun loadCacheFromDisk() {
        val json = prefs.getString("stations_json", null) ?: return
        val type = object : TypeToken<List<Station>>() {}.type
        _cachedStations.value = try {
            gson.fromJson(json, type)
        } catch (_: Exception) {
            emptyList()
        }
    }

    private fun saveCacheToDisk(stations: List<Station>) {
        prefs.edit {
            putString("stations_json", gson.toJson(stations))
            putLong("last_refresh", System.currentTimeMillis())
        }
    }

    private fun isCacheStale(): Boolean {
        val lastRefresh = prefs.getLong("last_refresh", 0L)
        return System.currentTimeMillis() - lastRefresh > CACHE_TTL_MS
    }

    override suspend fun getStationsNearby(
        lat: Double,
        lon: Double,
        radiusKm: Int
    ): Result<List<Station>> {
        return try {
            // Utilise le cache si récent
            val cached = _cachedStations.value
            val allStations = if (cached.isNotEmpty() && !isCacheStale()) {
                cached
            } else {
                // Télécharge le flux complet depuis roulez-eco.fr
                val xmlStations = api.fetchAllStations()
                val mapped = xmlStations.map { it.toDomain() }
                _cachedStations.value = mapped
                saveCacheToDisk(mapped)
                mapped
            }

            // Filtre par distance
            val nearby = allStations
                .filter { it.prix.isNotEmpty() }
                .filter { it.distanceTo(lat, lon) <= radiusKm }
                .sortedBy { it.distanceTo(lat, lon) }

            Result.success(nearby)
        } catch (e: Exception) {
            val fallback = _cachedStations.value
            if (fallback.isNotEmpty()) {
                val nearby = fallback
                    .filter { it.distanceTo(lat, lon) <= radiusKm }
                    .sortedBy { it.distanceTo(lat, lon) }
                Result.success(nearby)
            } else {
                Result.failure(e)
            }
        }
    }

    override fun getCachedStations(): Flow<List<Station>> = _cachedStations

    override suspend fun refreshCache(lat: Double, lon: Double, radiusKm: Int) {
        getStationsNearby(lat, lon, radiusKm)
    }

    override fun getCheapestNearby(fuelType: FuelType, lat: Double, lon: Double): Flow<Station?> {
        return _cachedStations.map { stations ->
            stations
                .filter { it.prix.containsKey(fuelType) }
                .filter { it.distanceTo(lat, lon) <= 10 }
                .minByOrNull { it.prix[fuelType] ?: Double.MAX_VALUE }
        }
    }

    /**
     * Récupère le nom OSM d'une station et met à jour le cache.
     * Appelé de manière lazy depuis l'UI quand l'utilisateur sélectionne une station.
     */
    override suspend fun fetchStationName(stationId: String, lat: Double, lon: Double): String? {
        val name = api.fetchStationName(lat, lon) ?: return null
        // Met à jour la station dans le cache
        val updated = _cachedStations.value.map { s ->
            if (s.id == stationId) s.copy(name = name) else s
        }
        _cachedStations.value = updated
        saveCacheToDisk(updated)
        return name
    }

    private fun StationXml.toDomain(): Station {
        val prixMap = mutableMapOf<FuelType, Double>()
        prix.forEach { p ->
            val fuelType = FuelType.entries.find { it.apiName == p.nom }
            if (fuelType != null && p.valeur > 0) {
                prixMap[fuelType] = p.valeur
            }
        }
        return Station(
            id = id,
            adresse = adresse.ifBlank { "Station sans adresse" },
            ville = ville,
            cp = cp,
            lat = latitude,
            lon = longitude,
            prix = prixMap,
            isAutoroute = pop == "A"
        )
    }
}
