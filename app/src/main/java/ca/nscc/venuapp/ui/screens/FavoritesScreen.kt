package ca.nscc.venuapp.ui.screens

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ca.nscc.venuapp.MainViewModel


@Composable
fun FavoritesScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    Text(
        text = "Favorites Page"
    )
}
