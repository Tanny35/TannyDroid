package com.app.rappelscarburants.data.remote.api

import com.app.rappelscarburants.data.remote.dto.StationResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface CarburantsApiService {
    /**
     * API data.economie.gouv.fr — prix-des-carburants-en-france-flux-instantane-v2
     * Endpoint V2.1 exploration
     */
    @GET("api/explore/v2.1/catalog/datasets/prix-des-carburants-en-france-flux-instantane-v2/records")
    suspend fun getStationsInArea(
        @Query("where") where: String,          // e.g. "within_distance(geom, geom'POINT(lon lat)', 5km)"
        @Query("limit") limit: Int = 50,
        @Query("offset") offset: Int = 0,
        @Query("timezone") timezone: String = "Europe/Paris"
    ): StationResponse

    @GET("api/explore/v2.1/catalog/datasets/prix-des-carburants-en-france-flux-instantane-v2/records")
    suspend fun getCheapestStations(
        @Query("where") where: String,
        @Query("order_by") orderBy: String = "prix asc",
        @Query("limit") limit: Int = 20,
        @Query("timezone") timezone: String = "Europe/Paris"
    ): StationResponse
}
