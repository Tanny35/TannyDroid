package com.app.rappelscarburants.data.remote.dto

/**
 * Modèles de parsing XML — API officielle donnees.roulez-eco.fr
 * Format : XML dans un ZIP
 * Coordonnées à diviser par 100000 pour avoir le WGS84
 */
data class StationXml(
    val id: String,
    val latitude: Double,    // déjà divisé par 100000
    val longitude: Double,   // déjà divisé par 100000
    val cp: String,
    val pop: String,         // "A" = autoroute, "R" = route
    val adresse: String,
    val ville: String,
    val prix: List<PrixXml>,
    val osmName: String? = null  // récupéré via Overpass API
)

data class PrixXml(
    val nom: String,         // Gazole, SP95, SP98, GPLc, E10, E85
    val valeur: Double,
    val maj: String
)
