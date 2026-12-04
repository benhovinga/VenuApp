package ca.nscc.venuapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ca.nscc.venuapp.MainViewModel

@Composable
fun FavoritesScreen(
    viewModel: MainViewModel,
    onVenueClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val venues by viewModel.venues.collectAsState()

    if (venues.isEmpty()) {
        Text(
            text = "No venues yet",
            modifier = modifier.padding(16.dp)
        )
    } else {//Proof of concept: Display all Venues in the favourites screen
        LazyColumn(modifier = modifier.fillMaxSize()) {
            items(venues, key = { it.uid }) { venue ->
                Text(
                    text = venue.name,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .clickable { onVenueClick(venue.uid)} // directs to the details page
                        .fillMaxWidth() // makes the entire thing clickable not just the text
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                )
                HorizontalDivider()
            }
        }
    }
}