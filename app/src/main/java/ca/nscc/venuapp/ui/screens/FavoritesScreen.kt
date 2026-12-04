package ca.nscc.venuapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.foundation.layout.Row
import androidx.compose.ui.Alignment
import androidx.compose.runtime.setValue
@Composable
fun FavoritesScreen(
    viewModel: MainViewModel,
    onVenueClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val venues by viewModel.venues.collectAsState()

    if (venues.isEmpty()) {
        Text(
            text = "No favorite venues yet",
            modifier = modifier.padding(16.dp)
        )
    } else {//Proof of concept: Display all Venues in the favourites screen
        LazyColumn(modifier = modifier.fillMaxSize()) {
            items(venues, key = { it.uid }) { venue ->

                var expanded by remember { mutableStateOf(false) }

                Row(
                    modifier = Modifier
                        .fillMaxWidth() // makes the entire thing clickable not just the text
                        .clickable {
                            onVenueClick(venue.uid)  // directs to the details page
                        }
                        .padding(horizontal = 16.dp, vertical =  12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = venue.name,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Box{
                        Text(
                            text = "⋮", // copy vertical Ellipsis of the internet
                            modifier = Modifier.clickable() {
                                expanded = true
                            }
                        )

                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Delete") },
                                onClick = {
                                    expanded = false
                                    // Delete functionality can be added later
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