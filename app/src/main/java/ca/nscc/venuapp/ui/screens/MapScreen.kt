package ca.nscc.venuapp.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.unit.dp
import ca.nscc.venuapp.MainViewModel
import com.mapbox.geojson.Point
import com.mapbox.maps.extension.compose.MapboxMap
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.maps.extension.compose.MapEffect
import com.mapbox.maps.plugin.locationcomponent.createDefault2DPuck
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.plugin.viewport.data.FollowPuckViewportStateOptions

@Composable
fun MapScreen(
    locationGranted: Boolean,
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            center(viewModel.savedCenter ?: Point.fromLngLat(-98.0, 39.5))
            zoom(viewModel.savedZoom ?: 2.0)
            pitch(0.0)
            bearing(0.0)
        }
    }
    DisposableEffect(Unit) {
        onDispose {
            mapViewportState.cameraState?.let { camera ->
                viewModel.savedCenter = camera.center
                viewModel.savedZoom = camera.zoom
            }
        }
    }

    MapboxMap(
        modifier = modifier.fillMaxSize(),
        mapViewportState = mapViewportState,
        scaleBar = { ScaleBar(Modifier.padding(top = 60.dp)) },
        logo = { Logo(Modifier.padding(bottom = 40.dp)) },
        attribution = { Attribution(Modifier.padding(bottom = 40.dp)) }
    ){
        MapEffect(locationGranted) { mapView ->
            mapView.location.updateSettings {
                enabled = locationGranted
                locationPuck = createDefault2DPuck(withBearing = true)
                puckBearingEnabled = true
            }
            if (locationGranted && !viewModel.hasZoomedToUser) {
                mapViewportState.transitionToFollowPuckState(
                    followPuckViewportStateOptions = FollowPuckViewportStateOptions.Builder()
                        .zoom(15.0)
                        .pitch(0.0)
                        .build()
                )
            }
            viewModel.hasZoomedToUser = true
        }
    }
}
