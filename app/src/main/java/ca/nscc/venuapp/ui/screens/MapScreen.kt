package ca.nscc.venuapp.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.ui.res.painterResource
import ca.nscc.venuapp.MainViewModel
import ca.nscc.venuapp.R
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
import com.mapbox.maps.dsl.cameraOptions
import com.mapbox.maps.extension.compose.annotation.generated.PointAnnotation
import com.mapbox.maps.extension.compose.annotation.rememberIconImage
import com.mapbox.maps.extension.style.layers.properties.generated.IconAnchor
import com.mapbox.maps.plugin.animation.MapAnimationOptions
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.focus.focusModifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.delay
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class)
@Suppress("COMPOSE_APPLIER_CALL_MISMATCH")
@Composable
fun MapScreen(
    viewModel: MainViewModel,
    onVenueClick: (Int) -> Unit, // called when marker is tapped
    onZoomFinished: () -> Unit,
    zoomToVenueId: Int?,
    modifier: Modifier = Modifier
) {
    val venues by viewModel.venues.collectAsState()
    var showBottomSheet by remember {
        mutableStateOf(false)
    }
    var selectedVenueId by remember {
        mutableStateOf<Int?>(null)
    }
    var pendingBottomSheetVenueId by remember {
        mutableStateOf<Int?>(null)
    }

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
    val bottomSheetState = rememberModalBottomSheetState()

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
            modifier = modifier,
            mapViewportState = mapViewportState,
            style = {
                MapStyle(style = if (isDark) Style.DARK else Style.MAPBOX_STREETS)
            },
            scaleBar = { },  // Disables scaleBar
        ) {

            val smallIcon = rememberIconImage(
                key = "marker_small",
                painter = painterResource(R.drawable.marker_small)
            )
            val mediumIcon = rememberIconImage(
                key = "marker_medium",
                painter = painterResource(R.drawable.marker_medium)
            )
            val largeIcon = rememberIconImage(
                key = "marker_large",
                painter = painterResource(R.drawable.marker_large)
            )
            val smallFeaturedIcon = rememberIconImage(
                key = "marker_small_featured",
                painter = painterResource(R.drawable.marker_small_featured)
            )
            val mediumFeaturedIcon = rememberIconImage(
                key = "marker_medium_featured",
                painter = painterResource(R.drawable.marker_medium_featured)
            )
            val largeFeaturedIcon = rememberIconImage(
                key = "marker_large_featured",
                painter = painterResource(R.drawable.marker_large_featured)
            )

            venues
                .filter { it.location.lat != 0.0 && it.location.lng != 0.0 }
                .forEach { venue ->
                    key(venue.uid) {
                        PointAnnotation(
                            point = Point.fromLngLat(venue.location.lng, venue.location.lat)
                        ) {
                            iconImage = when (venue.size.lowercase()) {
                                "small" -> if (venue.featured) smallFeaturedIcon else smallIcon
                                "large" -> if (venue.featured) largeFeaturedIcon else largeIcon
                                else    -> if (venue.featured) mediumFeaturedIcon else mediumIcon
                            }
                            iconSize = 0.3
                            iconAnchor = IconAnchor.BOTTOM
                            interactionsState.onClicked {
                                selectedVenueId = venue.uid
                                showBottomSheet = true //temp. Show bottom bar
                                true
                            }
                        }
                    }
                }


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

            //bottom sheet implementation
            if (showBottomSheet) {

                ModalBottomSheet(
                    onDismissRequest = {
                        showBottomSheet = false
                    },
                    sheetState = bottomSheetState
                ) {
                    Column{
                        val selectedVenue = venues.firstOrNull {venue ->
                            venue.uid == selectedVenueId
                        }
                        selectedVenue?.let{ venue ->
                            Column(modifier = Modifier
                                .padding(16.dp)
                            ){
                                Text(
                                    text = venue.name,
                                    style = MaterialTheme.typography.headlineSmall

                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        painterResource(R.drawable.ic_location),
                                        contentDescription = "location icon"
                                    )
                                    Text(
                                            text = venue.location.address,
                                        modifier = Modifier.padding(
                                            end = 16.dp,
                                            top = 16.dp,
                                            bottom = 16.dp
                                        )
                                    )
                                }

                                Text(
                                    text = venue.description,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis
                                )
                                // "see more details" button

                                Spacer(
                                    modifier = Modifier
                                        .height(16.dp)
                                )

                                ElevatedButton(
                                    onClick = {
                                        onVenueClick(venue.uid)
                                    },
                                    colors = ButtonDefaults.elevatedButtonColors(
                                        contentColor = MaterialTheme.colorScheme.primary,
                                        containerColor = MaterialTheme.colorScheme.surface
                                    )
                                ) {
                                    Text("see More Details")
                                }
                            }
                        }
                    }
                }
            }


            LaunchedEffect(zoomToVenueId) {
                val venue = venues.firstOrNull {it.uid == zoomToVenueId}
                val zoomDuration = 2000L

                venue?.let {
                    pendingBottomSheetVenueId = venue.uid
                    mapViewportState.easeTo(
                        cameraOptions = cameraOptions {
                            center(Point.fromLngLat(venue.location.lng, venue.location.lat))
                            zoom(17.5)
                            pitch(null)
                        },

                        MapAnimationOptions.mapAnimationOptions { duration(zoomDuration) }
                    )

                    delay(zoomDuration.milliseconds - 10.milliseconds)
                    selectedVenueId = pendingBottomSheetVenueId
                    showBottomSheet =true

                    onZoomFinished()
                }
            }
        }
    }
}