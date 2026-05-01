package com.app.rappelscarburants.data.remote.dto

import com.google.gson.annotations.SerializedName

data class StationResponse(
    @SerializedName("results") val results: List<StationDto> = emptyList(),
    @SerializedName("total_count") val totalCount: Int = 0
)

data class StationDto(
    @SerializedName("id") val id: String = "",
    @SerializedName("adresse") val adresse: String = "",
    @SerializedName("ville") val ville: String = "",
    @SerializedName("cp") val cp: String = "",
    @SerializedName("geom") val geom: GeomDto? = null,
    @SerializedName("prix") val prix: List<PrixDto>? = null,
    @SerializedName("services_service") val services: String? = null,
    @SerializedName("pop") val pop: String? = null    // type de station (R = Route, A = Autoroute)
)

data class GeomDto(
    @SerializedName("lon") val lon: Double = 0.0,
    @SerializedName("lat") val lat: Double = 0.0
)

data class PrixDto(
    @SerializedName("@nom") val nom: String = "",      // Gazole, SP95, E10, SP98, E85, GPLc
    @SerializedName("@id") val carburantId: String = "",
    @SerializedName("@maj") val maj: String = "",
    @SerializedName("@valeur") val valeur: String = ""
)
