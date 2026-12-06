package ca.nscc.venuapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import ca.nscc.venuapp.MainViewModel
import ca.nscc.venuapp.ui.components.VenueListItem

@Composable
fun FavoritesScreen(
    viewModel: MainViewModel,
    onVenueClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val favorites by viewModel.favorites.collectAsState()
    Column(modifier = modifier) {
        Text(
            text = "Your Favorite Venues",
            fontSize = 6.em,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp)
        )

        if (favorites.isEmpty()) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No favorite venues yet.",
                    textAlign = TextAlign.Center // Optional: ensures internal text alignment if needed
                )
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(favorites, key = { it.uid }) { venue ->
                    var expanded by remember { mutableStateOf(false) }

                    VenueListItem(
                        venue = venue,
                        modifier = Modifier.clickable {
                            onVenueClick(venue.uid)
                        },
                        trailingContent = {
                            Text(
                                text = "⋮",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier
                                    .clickable { expanded = true }
                                    .padding(horizontal = 12.dp)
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
                    )

                }
            }
        }
    }
}