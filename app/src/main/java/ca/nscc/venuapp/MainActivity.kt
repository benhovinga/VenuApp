package ca.nscc.venuapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewScreenSizes
import ca.nscc.venuapp.ui.theme.VenuAppTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VenuAppTheme {
                VenuAppApp()
            }
        }
    }
}

@PreviewScreenSizes
@Composable
fun VenuAppApp() {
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
                    Map(
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                AppDestinations.SEARCH -> {
                    Search(
                        modifier = Modifier.padding(innerPadding)
                    )
                }

                AppDestinations.FAVORITES -> {
                    Favorites(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

enum class AppDestinations(
    val label: String,
    val icon: Int,
) {
    MAP("Map", R.drawable.ic_map),
    SEARCH("Search", R.drawable.ic_search),
    FAVORITES("Favorites", R.drawable.ic_heart),
}

@Composable
fun Map(modifier: Modifier = Modifier) {
    Text(
        text = "Hello World",
        modifier = modifier
    )
}

@Composable
fun Search(modifier: Modifier = Modifier) {
    Text(
        text = "Search Page",
        modifier = modifier
    )
}

@Composable
fun Favorites(modifier: Modifier = Modifier) {
    Text(
        text = "Favorites Page",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun MapPreview() {
    VenuAppTheme {
        Map()
    }
}

@Preview(showBackground = true)
@Composable
fun SearchPreview() {
    VenuAppTheme {
        Search()
    }
}

@Preview(showBackground = true)
@Composable
fun FavouritesPreview() {
    VenuAppTheme {
        Favorites()
    }
}
