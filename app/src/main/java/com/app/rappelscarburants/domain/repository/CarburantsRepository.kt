package com.app.rappelscarburants.domain.repository

import com.app.rappelscarburants.domain.model.FuelType
import com.app.rappelscarburants.domain.model.Station
import kotlinx.coroutines.flow.Flow

interface CarburantsRepository {
    suspend fun getStationsNearby(lat: Double, lon: Double, radiusKm: Int = 5): Result<List<Station>>
    fun getCachedStations(): Flow<List<Station>>
    suspend fun refreshCache(lat: Double, lon: Double, radiusKm: Int = 5)
    fun getCheapestNearby(fuelType: FuelType, lat: Double, lon: Double): Flow<Station?>
    suspend fun fetchStationName(stationId: String, lat: Double, lon: Double): String?
}
