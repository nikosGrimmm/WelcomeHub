package com.example.welcomehub.ui.components


import android.graphics.Bitmap
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.focusGroup
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.unit.dp
import com.example.welcomehub.domain.models.ContentRoot
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.MarkerState
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.android.gms.maps.CameraUpdateFactory
import kotlinx.coroutines.launch
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.contentColorFor
import androidx.compose.ui.focus.FocusProperties
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import androidx.core.graphics.set
import com.google.maps.android.compose.MarkerInfoWindow
import com.google.zxing.BarcodeFormat
import com.google.zxing.qrcode.QRCodeWriter


// Generate QR code bitmap for given URL (or text in general)
fun mapsQr(content: String): Bitmap{
    val size = 512
    // Encode URL into a QR code matrix of size (this case 512)
    val matrix = QRCodeWriter().encode(content, BarcodeFormat.QR_CODE, size, size)
    // Create bitmap and fill it based on matrix values (black or white)
    val bitmap = createBitmap(size, size, Bitmap.Config.RGB_565).also {
            bmp ->
        for(x in 0 until size){
            for(y in 0 until size){
                bmp[x, y] = if (matrix[x, y]) {
                    android.graphics.Color.BLACK
                } else {
                    android.graphics.Color.WHITE
                }
            }
        }
    }

    return bitmap

}

// Build Google Maps URL for given coordinates
fun mapsUrl(lat: Double, lon: Double): String{
    return "https://www.google.com/maps/search/?api=1&query=$lat,$lon"
}

@Composable
fun Map(
    content: ContentRoot,
    modifier: Modifier = Modifier,
    mapControlsFocusRequester: FocusRequester, // Focus requester for map controls (TV mode)
    listControlsFocusRequester: FocusRequester, // Focus requester for list controls (TV mode)
    tvMode: Boolean = false // Enable TV behaviour
) {
    val scope = rememberCoroutineScope()
    val language = LocalAppLanguage.current
    // Filter points of interest with valid coordinates
    val pointsOfInterest = remember(content.nearby) {
        content.nearby.filter { it.lat != null && it.lon != null }
    }
    // Starting map position is the first point of interest or if there isn't one then default
    val startingLatLon = pointsOfInterest.firstOrNull()?.let { LatLng(it.lat!!, it.lon!!) }
        ?: LatLng(37.98801063047204, 23.727061773026367)

    // Initial camera position with zoom level depending on number of points of interest
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(startingLatLon,
            if (pointsOfInterest.size > 1){
                11f
            } else{
                14f
            })
    }

    // Map UI settings different between TV and touch devices
    val ui = if (tvMode) {
        // Disable gestures on TV mode , map is controlled via custom focusable buttons
        MapUiSettings(
            zoomControlsEnabled = false,
            scrollGesturesEnabled = false,
            zoomGesturesEnabled = false,
            tiltGesturesEnabled = false,
            rotationGesturesEnabled = false,
            compassEnabled = false
        )
    } else {
        // Enable basic gestures on touch device
        MapUiSettings(zoomControlsEnabled = true, compassEnabled = true)
    }

    // Every point of interest has it's own MarkerState to control position and info window
    val markerStates = remember(pointsOfInterest) {
        pointsOfInterest.map { pointOfInterest -> MarkerState(LatLng(pointOfInterest.lat!!, pointOfInterest.lon!!)) }
    }

    // Index of currently selected marker
    var selectedIndex by remember { mutableIntStateOf(0) }

    // Focus on marker by moving camera and toggling info window
    fun markerFocus(index: Int) {
        if (markerStates.isEmpty()){
            return
        }
        val size = markerStates.size
        // Wrap around if index is out of bounds
        selectedIndex = (index % size + size) % size

        val state = markerStates[selectedIndex]
        scope.launch {
            // Animate camera to selected marker
            cameraPositionState.animate(
                update = CameraUpdateFactory.newLatLngZoom(state.position, 14f),
                durationMs = 800
            )
            // Show info window for selected marker
            markerStates.forEachIndexed { index, state ->
                if (index == selectedIndex){
                    state.showInfoWindow()
                } else {
                    state.hideInfoWindow()
                }
            }
        }
    }

    // When in TV mode automatically focus on the first one
    LaunchedEffect(tvMode, markerStates.size) {
        if (tvMode && markerStates.isNotEmpty()){
            markerFocus(0)
        }
    }

    Box(modifier) {
        // Google Map composable
        GoogleMap(
            modifier = Modifier.matchParentSize(),
            cameraPositionState = cameraPositionState,
            uiSettings = ui
        ) {
            // One marker per point of interest
            pointsOfInterest.forEachIndexed { index, pointOfInterest ->
                if(tvMode){
                    // Custom info window with QR code to open location on phone
                    val container = MaterialTheme.colorScheme.surfaceVariant
                    val contentColor = MaterialTheme.colorScheme.contentColorFor(container)
                    // Compute the Google Maps URL
                    val url = remember(pointOfInterest.lat, pointOfInterest.lon){
                        mapsUrl(pointOfInterest.lat!!,pointOfInterest.lon!! )
                    }

                    // Generate QR code from the URL
                    val qrCode = remember(url){
                        mapsQr(url)
                    }

                    MarkerInfoWindow(
                        state = markerStates[index],
                        title = pointOfInterest.name.localize(language, "PointOfInterest"),
                        onClick = { false }
                    ){

                        Column(
                            modifier = Modifier
                                .background(color = container.copy(alpha = 0.8f), shape = RoundedCornerShape(12.dp))
                                .padding(8.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ){
                            // Show name of point of interest
                            Text(
                                pointOfInterest.name.localize(language, "PointOfInterest"),
                                style = MaterialTheme.typography.titleSmall,
                                color = contentColor
                            )

                            Spacer(Modifier.height(4.dp))

                            Image( // Show QR code
                                bitmap = qrCode.asImageBitmap(),
                                contentDescription = "QR to open in Google Maps",
                                modifier = Modifier.size(85.dp)
                            )

                        }

                    }
                }else{
                    // In touch devices marker with title and description
                    Marker(
                        state = markerStates[index],
                        title = pointOfInterest.name.localize(language, "PointOfInterest"),
                        snippet = pointOfInterest.category.localize(language, "αξιοθέατο"),
                        onClick = { false }
                    )
                }

            }
        }

        if (tvMode) {
            // In TV mode focusable buttons for map navigation and zoom
            val locationFR = remember { FocusRequester() }
            val zoomInFR = remember { FocusRequester() }
            val zoomOutFR = remember { FocusRequester() }

            Row(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .focusGroup(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Button with outline when focused
                @Composable
                fun FocusedButton(
                    text: String,
                    focusRequester: FocusRequester,
                    firstInGroup: Boolean = false,
                    onClick: () -> Unit,
                    order: FocusProperties.() -> Unit
                ) {
                    var focused by remember { mutableStateOf(false) }
                    // Animate border color when focus changes
                    val outline by animateColorAsState (
                        if (focused) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            Color.Transparent
                        }
                    )
                    ElevatedButton(
                        onClick = onClick,
                        modifier = Modifier
                            .focusRequester(focusRequester)
                            // Connect external focus requester to the button if it is the first in group
                            .then(if (firstInGroup){
                                Modifier.focusRequester(mapControlsFocusRequester)
                            } else{
                                Modifier
                            })
                            .focusable(true)
                            .onFocusChanged { state -> focused = state.hasFocus }
                            .border(2.dp, outline, RoundedCornerShape(12.dp))
                            .focusProperties(order)
                    ) { Text(text) }
                }

                // Button to switch location (cycles through points of interest)
                FocusedButton(
                    text = content.tabContent.switchLocation.localize(language, "Switch Location"),
                    firstInGroup = true,
                    focusRequester = locationFR,
                    onClick = { markerFocus(selectedIndex - 1) }
                ) {
                    left = locationFR
                    right = zoomInFR
                }

                // Zoom in button
                FocusedButton(
                    text = "+",
                    focusRequester = zoomInFR,
                    onClick = { scope.launch { cameraPositionState.animate(CameraUpdateFactory.zoomIn(), 300) } }
                ) {
                    left = locationFR
                    right = zoomOutFR
                }

                // Zoom out button and moves focus to points of interest list when going right
                FocusedButton(
                    text = "−",
                    focusRequester = zoomOutFR,
                    onClick = { scope.launch { cameraPositionState.animate(CameraUpdateFactory.zoomOut(), 300) } }
                ) {
                    left = zoomInFR
                    right = listControlsFocusRequester
                }

                // Initial focus on location button
                LaunchedEffect(Unit) { locationFR.requestFocus() }
            }
        }
    }
}
