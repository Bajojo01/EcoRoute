package com.example.ecoroute

import android.content.Context
import android.location.Geocoder
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ecoroute.ui.theme.AuthGreen
import com.example.ecoroute.ui.theme.PageBackground
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay
import java.io.File
import java.util.Locale

// Full-screen map popup. The pin stays in the middle of the screen,
// the user moves the map to put the pin on the exact spot.
@Composable
fun MapPickerDialog(
    hasLocationPermission: Boolean,
    onConfirm: (latitude: Double, longitude: Double, address: String) -> Unit,
    onCancel: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isLoading by remember { mutableStateOf(false) }   // true while the address is being looked up

    // osmdroid settings: it needs a user agent, and the map tiles are cached in
    // the app's own cache folder so no storage permission is needed
    remember {
        Configuration.getInstance().apply {
            // OSM blocks generic user agents, so use a real app name plus your email
            userAgentValue = "EcoRouteApp/1.0 (youremail@gmail.com)"
            osmdroidBasePath = context.cacheDir
            osmdroidTileCache = File(context.cacheDir, "osmdroidTiles")
        }
    }

    // the map itself (created only once)
    val mapView = remember {
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)   // openstreetmap tiles
            setMultiTouchControls(true)               // pinch to zoom
            controller.setZoom(17.0)
            // starting point (Metro Manila), moves to the user once gps is found
            controller.setCenter(GeoPoint(14.5995, 120.9842))
        }
    }

    // shows the user's current location on the map
    val locationOverlay = remember {
        MyLocationNewOverlay(GpsMyLocationProvider(context), mapView)
    }

    // start the map when the popup opens, and clean up when it closes
    DisposableEffect(Unit) {
        mapView.onResume()
        if (hasLocationPermission) {
            mapView.overlays.add(locationOverlay)
            locationOverlay.enableMyLocation()
            // when the first gps fix arrives, move the map to the user
            locationOverlay.runOnFirstFix {
                mapView.post {
                    locationOverlay.myLocation?.let { mapView.controller.animateTo(it) }
                }
            }
        }
        onDispose {
            locationOverlay.disableMyLocation()
            mapView.onPause()
            mapView.onDetach()
        }
    }

    Dialog(
        onDismissRequest = onCancel,
        properties = DialogProperties(usePlatformDefaultWidth = false)   // full width
    ) {
        Column(modifier = Modifier.fillMaxSize().background(PageBackground)) {
            AppHeader(title = "Choose location", onBack = onCancel)

            Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                // the osmdroid map inside compose
                AndroidView(factory = { mapView }, modifier = Modifier.fillMaxSize())

                // pin fixed in the center, moved up so its tip is on the exact center
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = "Selected location",
                    tint = AuthGreen,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(40.dp)
                        .offset(y = (-20).dp)
                )
            }

            Column(
                modifier = Modifier
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                GreenButton(text = if (isLoading) "Getting address..." else "Use this location") {
                    if (!isLoading) {
                        // the map's center is where the pin points
                        val center = mapView.mapCenter
                        isLoading = true
                        scope.launch {
                            val address = getAddress(context, center.latitude, center.longitude)
                            isLoading = false
                            onConfirm(center.latitude, center.longitude, address)
                        }
                    }
                }
            }
        }
    }
}

// Turns coordinates into a readable address (e.g. "Street, Barangay, City").
// If it fails (no internet or no geocoder), it returns the coordinates as text.
@Suppress("DEPRECATION")
suspend fun getAddress(context: Context, latitude: Double, longitude: Double): String =
    withContext(Dispatchers.IO) {   // network lookup, so not on the main thread
        try {
            val results = Geocoder(context, Locale.getDefault())
                .getFromLocation(latitude, longitude, 1)
            results?.firstOrNull()?.getAddressLine(0)
                ?: String.format(Locale.US, "%.5f, %.5f", latitude, longitude)
        } catch (e: Exception) {
            String.format(Locale.US, "%.5f, %.5f", latitude, longitude)
        }
    }