package com.app.rappelscarburants.data.repository

import android.content.Context
import com.app.rappelscarburants.data.remote.api.CarburantsApiService
import com.app.rappelscarburants.data.remote.dto.StationDto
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
    private val prefs by lazy { context.getSharedPreferences("carburants_cache", Context.MODE_PRIVATE) }

    init {
        loadCacheFromDisk()
    }

    private fun loadCacheFromDisk() {
        val json = prefs.getString("stations_json", null) ?: return
        val type = object : TypeToken<List<Station>>() {}.type
        _cachedStations.value = try { gson.fromJson(json, type) } catch (e: Exception) { emptyList() }
    }

    private fun saveCacheToDisk(stations: List<Station>) {
        prefs.edit().putString("stations_json", gson.toJson(stations))
            .putLong("last_refresh", System.currentTimeMillis()).apply()
    }

    override suspend fun getStationsNearby(lat: Double, lon: Double, radiusKm: Int): Result<List<Station>> {
        return try {
            val where = "within_distance(geom, geom'POINT($lon $lat)', ${radiusKm}km)"
            val response = api.getStationsInArea(where = where)
            val stations = response.results.mapNotNull { it.toDomain() }
            _cachedStations.value = stations
            saveCacheToDisk(stations)
            Result.success(stations)
        } catch (e: Exception) {
            if (_cachedStations.value.isNotEmpty()) Result.success(_cachedStations.value)
            else Result.failure(e)
        }
    }

    override fun getCachedStations(): Flow<List<Station>> = _cachedStations

    override suspend fun refreshCache(lat: Double, lon: Double, radiusKm: Int) {
        getStationsNearby(lat, lon, radiusKm)
    }

    override fun getCheapestNearby(fuelType: FuelType, lat: Double, lon: Double): Flow<Station?> {
        return _cachedStations.map { stations ->
            stations.filter { it.prix.containsKey(fuelType) }
                .minByOrNull { it.prix[fuelType] ?: Double.MAX_VALUE }
        }
    }

    private fun StationDto.toDomain(): Station? {
        val lat = geom?.lat ?: return null
        val lon = geom?.lon ?: return null
        val prixMap = mutableMapOf<FuelType, Double>()
        prix?.forEach { p ->
            val fuelType = FuelType.values().find { it.apiName == p.nom }
            val value = p.valeur.toDoubleOrNull()
            if (fuelType != null && value != null) prixMap[fuelType] = value
        }
        return Station(
            id = id,
            adresse = adresse,
            ville = ville,
            cp = cp,
            lat = lat,
            lon = lon,
            prix = prixMap,
            isAutoroute = pop == "A"
        )
    }
}
