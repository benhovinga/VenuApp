package ca.nscc.venuapp.ui.components

import android.Manifest
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemColors
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.lifecycle.viewmodel.compose.viewModel
import ca.nscc.venuapp.MainViewModel
import ca.nscc.venuapp.R
import ca.nscc.venuapp.ui.screens.DetailScreen
import ca.nscc.venuapp.ui.screens.FavoritesScreen
import ca.nscc.venuapp.ui.screens.MapScreen
import ca.nscc.venuapp.ui.screens.SearchScreen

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
fun Navigation() {
    // Navigation
    var currentScreen by rememberSaveable { mutableStateOf(AppDestinations.MAP) }

    // ID of selected venue to view its details, if no venue is selected it is null.
    var selectedVenueId by rememberSaveable { mutableStateOf<Int?>(null) }

    // sets the selected venue to whatever id is passed to it.
    val openVenueDetails: (Int) -> Unit = { id -> selectedVenueId = id }

    // ID of selected venue to view on map, if no venue is selected it is null.
    var viewOnMapVenueId by rememberSaveable { mutableStateOf<Int?>(null) }

    // Closes details, sets the id, switches to map
    val viewOnMapZoom: (Int) -> Unit = { id ->
        selectedVenueId = null
        viewOnMapVenueId = id
        currentScreen = AppDestinations.MAP
    }

    // Initialize view model here and pass into screens
    val viewModel: MainViewModel = viewModel()

    // get venues
    val venues by viewModel.venues.collectAsState()
    val activeVenue = venues.firstOrNull { it.uid == selectedVenueId }
    val favoriteIds by viewModel.favoriteIds.collectAsState()

    // Begin: Ask permission to get device location.
    // Note: If permission is previously granted, the dialog won't appear and refreshLocation() will get called.
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        Log.i("Navigation", results.values.toString())
        if (results.values.any { it }) {
            viewModel.hasLocationPermission = true
            viewModel.refreshLocation() // call a function to get the current location for device
        } else {
            viewModel.hasLocationPermission = false
        }
    }

    LaunchedEffect(Unit) {
        launcher.launch(
            arrayOf(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        )
    }
    // End: Ask permission to get device location.

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontSize = 6.em,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(vertical = 20.dp)
                    )
                },

                //  favourites button on venue details topbar
                actions = {
                    val isFavorite = activeVenue?.uid in favoriteIds

                    if (activeVenue != null) {
                        IconButton(
                            onClick = { viewModel.toggleFavorite(activeVenue) },
                            modifier = Modifier.padding(horizontal = 10.dp).size(50.dp)

                        ) {
                            Icon(
                                painterResource(if (isFavorite) R.drawable.ic_heartfilled else R.drawable.ic_heartplus),
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(30.dp)

                            )
                        }
                    }
                },

                // back button on details page
                navigationIcon = {
                    if (selectedVenueId != null) {
                        IconButton(onClick = { selectedVenueId = null }) {
                            Icon(
                                painterResource(R.drawable.ic_back),
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            )
        },


        bottomBar = {
            NavigationBar(
                windowInsets = NavigationBarDefaults.windowInsets,
                containerColor = MaterialTheme.colorScheme.surface
            )
            {
                AppDestinations.entries.forEach {
                    NavigationBarItem(
                        icon = {
                            Icon(
                                painterResource(it.icon),
                                contentDescription = it.label,
                                modifier = Modifier.size(35.dp)
                            )
                        },
                        label = { Text(it.label) },
                        selected = it == currentScreen,
                        onClick = {
                            currentScreen = it
                            selectedVenueId = null // tapping any nav bar button closes the detail screen
                        },
                        colors = NavigationBarItemColors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            selectedIndicatorColor = MaterialTheme.colorScheme.primary,
                            unselectedIconColor = MaterialTheme.colorScheme.primary,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurface,
                            disabledIconColor = MaterialTheme.colorScheme.onSurface,
                            disabledTextColor = MaterialTheme.colorScheme.onSurface
                        )
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )
    { innerPadding ->
        // enables back gesture on details page (swipe from side of screen)
        BackHandler(enabled = (selectedVenueId != null)) {
            selectedVenueId = null
        }

        // show the detail screen when a venue is selected
        val venueId = selectedVenueId
        if (venueId != null) {
            DetailScreen(
                viewModel = viewModel,
                venueId = venueId,
                onViewOnMap = viewOnMapZoom,
                modifier = Modifier.padding(innerPadding)
            )
        } else {
            when (currentScreen) {
                AppDestinations.MAP -> {
                    MapScreen(
                        viewModel = viewModel,
                        onVenueClick = openVenueDetails,
                        onZoomFinished = { viewOnMapVenueId = null},// reset value after it's done
                        zoomToVenueId = viewOnMapVenueId,
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                AppDestinations.SEARCH -> {
                    SearchScreen(
                        viewModel = viewModel,
                        onVenueClick = openVenueDetails,
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                AppDestinations.FAVORITES -> {
                    FavoritesScreen(
                        viewModel = viewModel,
                        onVenueClick = openVenueDetails,
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}