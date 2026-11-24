package ca.nscc.venuapp.components

import android.Manifest
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.LaunchedEffect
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

    // Initialize view model here and pass into screens
    val viewModel: MainViewModel = viewModel()

    // Begin: Ask permission to get device location.
    // Note: If permission is previously granted, the dialog won't appear and refreshLocation() will get called.
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        Log.i("Navigation", results.values.toString())
        if (results.values.any { it }) {
            viewModel.hasLocationPermission = true;
            viewModel.refreshLocation() // call a function to get the current location for device
        } else {
            viewModel.hasLocationPermission = false;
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
                        selected = it == currentScreen,
                        onClick = { currentScreen = it }
                    )
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )
    { innerPadding ->
        when (currentScreen) {
            AppDestinations.MAP -> {
                MapScreen(
                    viewModel = viewModel,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppDestinations.SEARCH -> {
                SearchScreen(
                    viewModel = viewModel,
                    modifier = Modifier.padding(innerPadding)
                )
            }

            AppDestinations.FAVORITES -> {
                FavoritesScreen(
                    viewModel = viewModel,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}
