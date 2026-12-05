package ca.nscc.venuapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ca.nscc.venuapp.MainViewModel
@Composable
fun FavoritesScreen(
    viewModel: MainViewModel,
    onVenueClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val favorites by viewModel.favorites.collectAsState()

    if (favorites.isEmpty()) {
        Text(
            text = "No favorite venues yet",
            modifier = modifier.padding(16.dp)
        )
    } else {
        LazyColumn(modifier = modifier.fillMaxSize()) {
            items(favorites, key = { it.uid }) { venue ->

                var expanded by remember { mutableStateOf(false) }

                Row(
                    modifier = Modifier
                        .fillMaxWidth() // makes the whole row clickable, not just the text
                        .clickable { onVenueClick(venue.uid) } // opens the details page
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = venue.name,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Box {
                        Text(
                            text = "⋮",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier
                                .clickable { expanded = true }
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        )

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Remove from favorites") },
                                onClick = {
                                    expanded = false
                                    viewModel.toggleFavorite(venue)
                                }
                            )
                        }
                    }
                }
                HorizontalDivider()
            }
        }
    }
}