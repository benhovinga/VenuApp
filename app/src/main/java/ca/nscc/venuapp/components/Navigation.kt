package ca.nscc.venuapp.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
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

@Composable
fun Navigation() {
    var currentDestination by rememberSaveable { mutableStateOf(AppDestinations.MAP) }

    NavigationSuiteScaffold(
        navigationSuiteItems = {
            AppDestinations.entries.forEach {
                item(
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
    ) {
        Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
            when (currentDestination) {
                AppDestinations.MAP -> {
                    MapScreen(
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
}
