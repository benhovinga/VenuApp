package ca.nscc.venuapp.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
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
import com.mapbox.maps.extension.compose.style.MapStyle
import com.mapbox.maps.plugin.PuckBearing
import com.mapbox.maps.plugin.locationcomponent.createDefault2DPuck
import com.mapbox.maps.plugin.locationcomponent.location
import com.mapbox.maps.plugin.viewport.data.FollowPuckViewportStateOptions
import com.mapbox.maps.Style

@Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
@Composable
fun MapScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    if (viewModel.mapViewportState == null) {
        viewModel.mapViewportState = rememberMapViewportState {
            setCameraOptions {
                center(Point.fromLngLat(-63.5931, 44.6533))  // Halifax, NS (-63.5931, 44.6533)
                zoom(11.0)
                pitch(0.0)
                bearing(0.0)
            }
        }
    }

    val mapViewportState = viewModel.mapViewportState
    val isDark = isSystemInDarkTheme()

    DisposableEffect(Unit) {
        onDispose {
            mapViewportState?.cameraState?.let { camera ->
                viewModel.savedCenter = camera.center
                viewModel.savedZoom = camera.zoom
            }
        }
    }

    if (mapViewportState != null) {
        MapboxMap(
            modifier = Modifier.fillMaxSize(),
            mapViewportState = mapViewportState,

            style = {
                MapStyle(style = if (isDark) Style.DARK else Style.MAPBOX_STREETS)
            },
            scaleBar = { ScaleBar(Modifier.padding(top = 60.dp)) },
            logo = { Logo(Modifier.padding(bottom = 40.dp)) },
            attribution = { Attribution(Modifier.padding(bottom = 40.dp)) },
        ) {
            // Show the location puck if we have permissions.
            if (viewModel.hasLocationPermission) {
                MapEffect(Unit) { mapView ->
                    mapView.location.updateSettings {
                        locationPuck = createDefault2DPuck(withBearing = true)
                        enabled = true
                        puckBearing = PuckBearing.COURSE
                        puckBearingEnabled = true
                    }
                    // Zoom to the puck if no previous location was set
                    if (viewModel.savedCenter == null) {
                        mapViewportState.transitionToFollowPuckState(
                            followPuckViewportStateOptions = FollowPuckViewportStateOptions.Builder()
                                .pitch(null) // Do not pitch (tilt) screen when transitioning to puck
                                .build()
                        )
                    }
                }
            }
        }
    }
}
