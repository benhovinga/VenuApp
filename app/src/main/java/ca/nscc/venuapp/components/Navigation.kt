package ca.nscc.venuapp.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.nscc.venuapp.MainViewModel
import ca.nscc.venuapp.R
import ca.nscc.venuapp.ui.screens.FavoritesScreen
import ca.nscc.venuapp.ui.screens.MapScreen
import ca.nscc.venuapp.ui.screens.SearchScreen
import com.mapbox.maps.extension.compose.animation.viewport.rememberMapViewportState
import com.mapbox.geojson.Point

enum class AppDestinations(
    val label: String,
    val icon: Int,
) {
    MAP("Map", R.drawable.ic_map),
    SEARCH("Search", R.drawable.ic_search),
    FAVORITES("Favorites", R.drawable.ic_heart),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Navigation(locationGranted: Boolean) {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.MAP) }

    val mapViewportState = rememberMapViewportState {
        setCameraOptions {
            zoom(2.0)
            center(Point.fromLngLat(63.5, 44.6))
            pitch(0.0)
            bearing(0.0)
        }
    }
    var hasZoomedToUser by rememberSaveable { mutableStateOf(false) }

    val viewModel: MainViewModel = viewModel()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Venu")
                }
            )
        },
        bottomBar = {
            NavigationBar(windowInsets = NavigationBarDefaults.windowInsets)
            {
                AppDestinations.entries.forEach {
                    NavigationBarItem(
                        icon = {
                            Icon(
                                painterResource(it.icon),
                                contentDescription = it.label
                            )
                        },
                        label = { Text(it.label) },
                        selected = it == currentDestination,
                        onClick = { currentDestination = it }
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )
    { innerPadding ->
        when (currentDestination) {
            AppDestinations.MAP -> {
                MapScreen(
                    locationGranted = locationGranted,
                    viewModel = viewModel,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppDestinations.SEARCH -> {
                SearchScreen(
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppDestinations.FAVORITES -> {
                FavoritesScreen(
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
