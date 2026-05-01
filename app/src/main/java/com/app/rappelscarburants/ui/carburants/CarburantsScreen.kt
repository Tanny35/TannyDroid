package com.app.rappelscarburants.ui.carburants

import android.Manifest
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Rect
import android.view.MotionEvent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import com.app.rappelscarburants.domain.model.FuelType
import com.app.rappelscarburants.domain.model.Station
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

@OptIn(ExperimentalPermissionsApi::class, ExperimentalMaterial3Api::class)
@Composable
fun CarburantsScreen(
    onBack: () -> Unit,
    viewModel: CarburantsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val locationPermission = rememberPermissionState(Manifest.permission.ACCESS_FINE_LOCATION)
    val context = LocalContext.current

    LaunchedEffect(locationPermission.status.isGranted) {
        if (locationPermission.status.isGranted) viewModel.onPermissionGranted()
    }

    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
        if (!locationPermission.status.isGranted) locationPermission.launchPermissionRequest()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(androidx.compose.ui.res.stringResource(com.app.rappelscarburants.R.string.module_carburants), fontWeight = FontWeight.Bold) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Retour") } },
                actions = {
                    IconButton(onClick = { viewModel.toggleSortByPrice() }) {
                        Icon(
                            if (uiState.sortByPrice) Icons.Default.PriceCheck else Icons.Default.Sort,
                            "Trier"
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Fuel type filter
            FuelTypeSelector(
                selected = uiState.selectedFuel,
                onSelect = { viewModel.selectFuel(it) }
            )

            if (!locationPermission.status.isGranted) {
                LocationPermissionBanner { locationPermission.launchPermissionRequest() }
            } else {
                // Map occupies top 55% of screen
                Box(Modifier.fillMaxWidth().fillMaxHeight(0.55f)) {
                    OSMMapView(
                        stations = viewModel.filteredAndSortedStations(),
                        selectedFuel = uiState.selectedFuel,
                        userLat = uiState.userLat,
                        userLon = uiState.userLon,
                        onStationClick = { viewModel.selectStation(it) }
                    )
                    if (uiState.isLoading) {
                        CircularProgressIndicator(Modifier.align(Alignment.Center))
                    }
                }

                // Station list below map
                val stations = viewModel.filteredAndSortedStations()
                if (stations.isEmpty() && !uiState.isLoading) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Aucune station trouvée dans ce rayon",
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        item {
                            Text(
                                "${stations.size} stations · trié par ${if (uiState.sortByPrice) "prix" else "distance"}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                            )
                        }
                        items(stations.take(30), key = { it.id }) { station ->
                            StationListItem(
                                station = station,
                                fuel = uiState.selectedFuel,
                                userLat = uiState.userLat,
                                userLon = uiState.userLon,
                                isSelected = uiState.selectedStation?.id == station.id,
                                onClick = { viewModel.selectStation(station) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun FuelTypeSelector(selected: FuelType, onSelect: (FuelType) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(FuelType.entries) { fuel ->
            FilterChip(
                selected = selected == fuel,
                onClick = { onSelect(fuel) },
                label = { Text(fuel.shortLabel) }
            )
        }
    }
}

@Composable
private fun OSMMapView(
    stations: List<Station>,
    selectedFuel: FuelType,
    userLat: Double?,
    userLon: Double?,
    onStationClick: (Station) -> Unit
) {
    val context = LocalContext.current

    AndroidView(
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(14.0)
                val center = if (userLat != null && userLon != null)
                    GeoPoint(userLat, userLon)
                else GeoPoint(46.603354, 1.888334) // France center
                controller.setCenter(center)

                // User location overlay
                val myLocationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(ctx), this)
                myLocationOverlay.enableMyLocation()
                overlays.add(myLocationOverlay)
            }
        },
        update = { mapView ->
            // Clear existing station markers (keep MyLocation overlay)
            mapView.overlays.removeAll { it is Marker }

            stations.forEach { station ->
                val price = station.prix[selectedFuel] ?: return@forEach
                val marker = Marker(mapView).apply {
                    position = GeoPoint(station.lat, station.lon)
                    title = station.adresse
                    snippet = "${String.format("%.3f", price)} €/L"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    setOnMarkerClickListener { _, _ ->
                        onStationClick(station)
                        true
                    }
                }
                mapView.overlays.add(marker)
            }
            mapView.invalidate()
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun StationListItem(
    station: Station,
    fuel: FuelType,
    userLat: Double?,
    userLon: Double?,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val price = station.prix[fuel]
    val distanceKm = if (userLat != null && userLon != null)
        station.distanceTo(userLat, userLon) else null

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(station.adresse, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text("${station.cp} ${station.ville}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (station.isAutoroute) {
                    Text("🛣️ Autoroute", style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                if (price != null) {
                    Text(
                        "${String.format("%.3f", price)} €",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (distanceKm != null) {
                    Text(
                        if (distanceKm < 1) "${(distanceKm * 1000).toInt()} m"
                        else "${String.format("%.1f", distanceKm)} km",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationPermissionBanner(onRequest: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("📍", fontSize = 40.sp)
            Spacer(Modifier.height(8.dp))
            Text("Localisation requise", fontWeight = FontWeight.Bold)
            Text("Autorisez la localisation pour voir les stations proches",
                style = MaterialTheme.typography.bodySmall, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                color = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRequest, shape = RoundedCornerShape(12.dp)) {
                Text("Autoriser")
            }
        }
    }
}
