package com.app.rappelscarburants.ui.carburants

import android.Manifest
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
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
import java.util.Locale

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
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidBasePath = context.cacheDir
            osmdroidTileCache = java.io.File(context.cacheDir, "osmdroid")
        }
        if (!locationPermission.status.isGranted) locationPermission.launchPermissionRequest()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Carte Carburants", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Retour") }
                },
                actions = {
                    IconButton(onClick = { viewModel.toggleSortByPrice() }) {
                        Icon(
                            if (uiState.sortByPrice) Icons.Default.PriceCheck else Icons.AutoMirrored.Filled.Sort,
                            contentDescription = "Trier"
                        )
                    }
                }
            )
        }
    ) { padding ->
        // On utilise un Column avec des poids fixes pour éviter que la carte déborde
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)   // <-- padding du Scaffold appliqué ICI
        ) {
            // Filtre carburant
            FuelTypeSelector(
                selected = uiState.selectedFuel,
                onSelect = { viewModel.selectFuel(it) }
            )

            if (!locationPermission.status.isGranted) {
                LocationPermissionBanner { locationPermission.launchPermissionRequest() }
            } else {
                // Erreur réseau
                uiState.error?.let { err ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Row(
                            Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.Warning, null, tint = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.width(8.dp))
                            Text(err, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            IconButton(onClick = { viewModel.clearError() }) {
                                Icon(Icons.Default.Close, "Fermer")
                            }
                        }
                    }
                }

                val stations = viewModel.filteredAndSortedStations()

                // Carte OSM — hauteur fixe avec weight pour ne PAS déborder
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.5f)   // 50% de l'espace disponible
                ) {
                    OSMMapView(
                        modifier = Modifier.fillMaxSize(),
                        stations = stations,
                        selectedFuel = uiState.selectedFuel,
                        userLat = uiState.userLat,
                        userLon = uiState.userLon,
                        onStationClick = { viewModel.selectStation(it) }
                    )
                    if (uiState.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    // Badge nombre de stations
                    if (stations.isNotEmpty()) {
                        Surface(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(8.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            tonalElevation = 4.dp
                        ) {
                            Text(
                                "${stations.size} stations",
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Liste des stations — 50% restants
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.5f)
                ) {
                    if (stations.isEmpty() && !uiState.isLoading) {
                        Column(
                            Modifier.fillMaxSize(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text("⛽", fontSize = 40.sp)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "Chargement des stations…",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 12.dp, end = 12.dp,
                                top = 4.dp, bottom = 12.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item {
                                Text(
                                    "${stations.size} stations · " +
                                    if (uiState.sortByPrice) "triées par prix" else "triées par distance",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                )
                            }
                            items(stations, key = { it.id }) { station ->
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
}

@Composable
private fun FuelTypeSelector(selected: FuelType, onSelect: (FuelType) -> Unit) {
    LazyRow(
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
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
    modifier: Modifier = Modifier,
    stations: List<Station>,
    selectedFuel: FuelType,
    userLat: Double?,
    userLon: Double?,
    onStationClick: (Station) -> Unit
) {
    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(13.0)
                val center = if (userLat != null && userLon != null)
                    GeoPoint(userLat, userLon)
                else
                    GeoPoint(46.603354, 1.888334) // Centre France
                controller.setCenter(center)

                // Overlay position utilisateur
                val myLocationOverlay = MyLocationNewOverlay(
                    GpsMyLocationProvider(ctx), this
                )
                myLocationOverlay.enableMyLocation()
                overlays.add(myLocationOverlay)
            }
        },
        update = { mapView ->
            // Centrer sur l'utilisateur si position dispo
            if (userLat != null && userLon != null) {
                mapView.controller.animateTo(GeoPoint(userLat, userLon))
            }

            // Retirer anciens marqueurs de stations (garder MyLocation)
            mapView.overlays.removeAll { it is Marker }

            // Ajouter les marqueurs
            stations.forEach { station ->
                val price = station.prix[selectedFuel] ?: return@forEach
                val marker = Marker(mapView).apply {
                    position = GeoPoint(station.lat, station.lon)
                    title = station.displayName
                    snippet = String.format(Locale.FRANCE, "%.3f €/L", price)
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    setOnMarkerClickListener { _, _ ->
                        onStationClick(station)
                        true
                    }
                }
                mapView.overlays.add(marker)
            }
            mapView.invalidate()
        }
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
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icône autoroute ou route
            Text(if (station.isAutoroute) "🛣️" else "⛽", fontSize = 22.sp)
            Spacer(Modifier.width(10.dp))

            Column(Modifier.weight(1f)) {
                Text(
                    station.displayName,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    "${station.cp} ${station.ville}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }

            Column(horizontalAlignment = Alignment.End) {
                if (price != null) {
                    Text(
                        String.format(Locale.FRANCE, "%.3f €", price),
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                if (distanceKm != null) {
                    Text(
                        if (distanceKm < 1.0)
                            "${(distanceKm * 1000).toInt()} m"
                        else
                            String.format(Locale.FRANCE, "%.1f km", distanceKm),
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
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Column(
            Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("📍", fontSize = 40.sp)
            Spacer(Modifier.height(8.dp))
            Text("Localisation requise", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            Text(
                "Autorisez l'accès à votre position pour trouver les stations proches",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onErrorContainer,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onRequest, shape = RoundedCornerShape(12.dp)) {
                Text("Autoriser")
            }
        }
    }
}
