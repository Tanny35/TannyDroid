package com.app.rappelscarburants.domain.model

data class Station(
    val id: String,
    val adresse: String,
    val ville: String,
    val cp: String,
    val lat: Double,
    val lon: Double,
    val prix: Map<FuelType, Double>,
    val name: String? = null,          // Nom OSM (Carrefour, Total, BP…) — chargé à la demande
    val lastUpdate: String = "",
    val isAutoroute: Boolean = false
) {
    /** Distance en km via formule de Haversine */
    fun distanceTo(lat: Double, lon: Double): Double {
        val r = 6371.0
        val dLat = Math.toRadians(lat - this.lat)
        val dLon = Math.toRadians(lon - this.lon)
        val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                Math.cos(Math.toRadians(this.lat)) * Math.cos(Math.toRadians(lat)) *
                Math.sin(dLon / 2) * Math.sin(dLon / 2)
        return r * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    }

    /** Nom d'affichage : OSM si dispo, sinon adresse */
    val displayName: String get() = name ?: adresse.ifBlank { "Station - $cp $ville" }
}

enum class FuelType(val apiName: String, val label: String, val shortLabel: String) {
    GAZOLE("Gazole", "Gazole (Diesel)", "Diesel"),
    SP95("SP95", "Sans Plomb 95", "SP95"),
    SP98("SP98", "Sans Plomb 98", "SP98"),
    E10("E10", "Sans Plomb E10", "E10"),
    E85("E85", "Éthanol E85", "E85"),
    GPLC("GPLc", "GPL carburant", "GPL")
}
