package com.app.rappelscarburants.ui.carburants

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.app.rappelscarburants.domain.model.FuelType
import com.app.rappelscarburants.domain.model.Station
import com.app.rappelscarburants.domain.repository.CarburantsRepository
import com.app.rappelscarburants.util.UserPreferences
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

data class CarburantsUiState(
    val stations: List<Station> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val userLat: Double? = null,
    val userLon: Double? = null,
    val selectedFuel: FuelType = FuelType.GAZOLE,
    val radiusKm: Int = 5,
    val selectedStation: Station? = null,
    val sortByPrice: Boolean = false,
    val locationPermissionGranted: Boolean = false
)

@HiltViewModel
class CarburantsViewModel @Inject constructor(
    private val carburantsRepo: CarburantsRepository,
    private val prefs: UserPreferences,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val _uiState = MutableStateFlow(CarburantsUiState())
    val uiState: StateFlow<CarburantsUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            prefs.favoriteFuel.collect { fuelStr ->
                val fuel = try { FuelType.valueOf(fuelStr) } catch (e: Exception) { FuelType.GAZOLE }
                _uiState.update { it.copy(selectedFuel = fuel) }
            }
        }
        viewModelScope.launch {
            carburantsRepo.getCachedStations().collect { stations ->
                _uiState.update { it.copy(stations = stations) }
            }
        }
    }

    fun onPermissionGranted() {
        _uiState.update { it.copy(locationPermissionGranted = true) }
        fetchLocation()
    }

    @SuppressLint("MissingPermission")
    private fun fetchLocation() {
        viewModelScope.launch {
            try {
                _uiState.update { it.copy(isLoading = true, error = null) }
                val fusedClient = LocationServices.getFusedLocationProviderClient(context)
                val location: Location? = fusedClient
                    .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
                    .await()

                if (location != null) {
                    _uiState.update {
                        it.copy(userLat = location.latitude, userLon = location.longitude)
                    }
                    prefs.setLastLocation(location.latitude, location.longitude)
                    refreshStations(location.latitude, location.longitude)
                } else {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = "Position introuvable, vérifiez le GPS"
                        )
                    }
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, error = "Erreur localisation : ${e.message}")
                }
            }
        }
    }

    private suspend fun refreshStations(lat: Double, lon: Double) {
        _uiState.update { it.copy(isLoading = true, error = null) }
        carburantsRepo.getStationsNearby(lat, lon, _uiState.value.radiusKm)
            .onFailure { err ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = "Erreur réseau : ${err.message}. Données en cache affichées."
                    )
                }
            }
            .onSuccess {
                _uiState.update { s -> s.copy(isLoading = false) }
            }
    }

    fun selectFuel(fuel: FuelType) {
        viewModelScope.launch {
            _uiState.update { it.copy(selectedFuel = fuel) }
            prefs.setFavoriteFuel(fuel.name)
        }
    }

    fun selectStation(station: Station?) {
        _uiState.update { it.copy(selectedStation = station) }
        // Récupère le nom OSM en arrière-plan si pas encore connu
        if (station != null && station.name == null) {
            viewModelScope.launch {
                carburantsRepo.fetchStationName(station.id, station.lat, station.lon)
            }
        }
    }

    fun toggleSortByPrice() = _uiState.update { it.copy(sortByPrice = !it.sortByPrice) }
    fun clearError() = _uiState.update { it.copy(error = null) }

    fun filteredAndSortedStations(): List<Station> {
        val s = _uiState.value
        val filtered = s.stations.filter { it.prix.containsKey(s.selectedFuel) }
        return when {
            s.sortByPrice -> filtered.sortedBy { it.prix[s.selectedFuel] }
            s.userLat != null && s.userLon != null -> {
                filtered.sortedBy { it.distanceTo(s.userLat, s.userLon) }
            }
            else -> filtered
        }
    }
}
