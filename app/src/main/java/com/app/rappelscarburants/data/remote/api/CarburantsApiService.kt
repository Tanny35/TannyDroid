package com.app.rappelscarburants.data.remote.api

import android.util.Xml
import com.app.rappelscarburants.data.remote.dto.PrixXml
import com.app.rappelscarburants.data.remote.dto.StationXml
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CarburantsApiService @Inject constructor() {

    companion object {
        private const val API_URL = "https://donnees.roulez-eco.fr/opendata/instantane"
        private const val OVERPASS_URL = "https://overpass-api.de/api/interpreter"
    }

    /**
     * Télécharge et parse le flux XML instantané (~10 min de fraîcheur).
     * Retourne toutes les stations de France, on filtre ensuite par distance.
     */
    suspend fun fetchAllStations(): List<StationXml> = withContext(Dispatchers.IO) {
        val connection = URL(API_URL).openConnection() as HttpURLConnection
        connection.apply {
            connectTimeout = 30_000
            readTimeout = 60_000
            setRequestProperty("User-Agent", "TannyDroid/1.0")
        }

        connection.inputStream.use { input ->
            ZipInputStream(input).use { zip ->
                // Le ZIP contient un seul fichier XML
                zip.nextEntry ?: return@withContext emptyList()
                parseXml(zip)
            }
        }
    }

    /**
     * Parse le XML de la liste des stations.
     * Structure : <pdv_liste><pdv id lat lon cp pop><adresse/><ville/><prix nom valeur maj/></pdv></pdv_liste>
     */
    private fun parseXml(input: InputStream): List<StationXml> {
        val stations = mutableListOf<StationXml>()
        val parser = Xml.newPullParser()
        parser.setInput(input, "ISO-8859-1")   // encodage du fichier officiel

        var currentStation: StationBuilder? = null
        var currentPrix: PrixBuilder? = null
        var inAdresse = false
        var inVille = false

        while (parser.eventType != XmlPullParser.END_DOCUMENT) {
            when (parser.eventType) {
                XmlPullParser.START_TAG -> when (parser.name) {
                    "pdv" -> {
                        val latRaw = parser.getAttributeValue(null, "latitude")?.toDoubleOrNull() ?: 0.0
                        val lonRaw = parser.getAttributeValue(null, "longitude")?.toDoubleOrNull() ?: 0.0
                        currentStation = StationBuilder(
                            id = parser.getAttributeValue(null, "id") ?: "",
                            latitude = latRaw / 100_000.0,
                            longitude = lonRaw / 100_000.0,
                            cp = parser.getAttributeValue(null, "cp") ?: "",
                            pop = parser.getAttributeValue(null, "pop") ?: "R"
                        )
                    }
                    "adresse" -> inAdresse = true
                    "ville" -> inVille = true
                    "prix" -> {
                        val nom = parser.getAttributeValue(null, "nom") ?: ""
                        val valeurStr = parser.getAttributeValue(null, "valeur") ?: ""
                        val maj = parser.getAttributeValue(null, "maj") ?: ""
                        val valeur = valeurStr.toDoubleOrNull()
                        if (nom.isNotEmpty() && valeur != null && valeur > 0) {
                            currentPrix = PrixBuilder(nom, valeur, maj)
                        }
                    }
                }
                XmlPullParser.TEXT -> {
                    val text = parser.text?.trim() ?: ""
                    when {
                        inAdresse && currentStation != null -> currentStation.adresse = text
                        inVille && currentStation != null -> currentStation.ville = text
                    }
                }
                XmlPullParser.END_TAG -> when (parser.name) {
                    "pdv" -> {
                        currentStation?.build()?.let { stations.add(it) }
                        currentStation = null
                    }
                    "adresse" -> inAdresse = false
                    "ville" -> inVille = false
                    "prix" -> {
                        currentPrix?.let { p ->
                            currentStation?.prix?.add(PrixXml(p.nom, p.valeur, p.maj))
                        }
                        currentPrix = null
                    }
                }
            }
            parser.next()
        }
        return stations
    }

    /**
     * Récupère le nom d'une station via OpenStreetMap Overpass API.
     * On cherche un nœud fuel station dans un rayon de 50m autour des coordonnées.
     */
    suspend fun fetchStationName(lat: Double, lon: Double): String? = withContext(Dispatchers.IO) {
        try {
            val query = """
                [out:json][timeout:5];
                node(around:50,$lat,$lon)[amenity=fuel];
                out body;
            """.trimIndent()

            val url = URL("$OVERPASS_URL?data=${java.net.URLEncoder.encode(query, "UTF-8")}")
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 8_000
            conn.readTimeout = 8_000

            val response = conn.inputStream.bufferedReader().readText()
            // Parse JSON minimal pour extraire le nom
            val nameRegex = """"name"\s*:\s*"([^"]+)"""".toRegex()
            val brandRegex = """"brand"\s*:\s*"([^"]+)"""".toRegex()
            val operatorRegex = """"operator"\s*:\s*"([^"]+)"""".toRegex()

            nameRegex.find(response)?.groupValues?.get(1)
                ?: brandRegex.find(response)?.groupValues?.get(1)
                ?: operatorRegex.find(response)?.groupValues?.get(1)
        } catch (e: Exception) {
            null
        }
    }

    // Builders internes
    private class StationBuilder(
        val id: String,
        val latitude: Double,
        val longitude: Double,
        val cp: String,
        val pop: String,
        var adresse: String = "",
        var ville: String = "",
        val prix: MutableList<PrixXml> = mutableListOf()
    ) {
        fun build() = StationXml(
            id = id,
            latitude = latitude,
            longitude = longitude,
            cp = cp,
            pop = pop,
            adresse = adresse,
            ville = ville,
            prix = prix
        )
    }

    private class PrixBuilder(val nom: String, val valeur: Double, val maj: String)
}
