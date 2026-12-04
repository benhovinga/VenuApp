package ca.nscc.venuapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ca.nscc.venuapp.MainViewModel

@Composable
fun SearchScreen(
    viewModel: MainViewModel,
    onVenueClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val query by viewModel.searchQuery.collectAsState()
    val results by viewModel.searchResults.collectAsState()

    Column(modifier = modifier) {
        OutlinedTextField(
            value = query,
            onValueChange = { viewModel.onSearchQueryChange(it) },
            label = { Text("Search venues") },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        )

        if (results.isEmpty()) {
            Text(
                text = if (query.isBlank()) "No venues loaded" else "No venues match \"$query\"",
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        } else {
            LazyColumn {
                items(results, key = { it.uid }) { venue ->
                    Column(modifier = Modifier
                        .clickable { onVenueClick(venue.uid)} // directs to the details page
                        .fillMaxWidth() // makes the entire thing clickable not just the text
                        .padding(horizontal = 16.dp, vertical = 12.dp)) {
                        Text(
                            text = venue.name,
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            text = venue.musicType,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}
