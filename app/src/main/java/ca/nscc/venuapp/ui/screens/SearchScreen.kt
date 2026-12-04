package ca.nscc.venuapp.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import ca.nscc.venuapp.MainViewModel

@OptIn (ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val query by viewModel.searchQuery.collectAsState()
    val results by viewModel.searchResults.collectAsState()

    var expanded by rememberSaveable { mutableStateOf(false) }


    Box(modifier.fillMaxSize().semantics { isTraversalGroup = true }
    ) {
        SearchBar(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .semantics { traversalIndex = 0f },
            inputField = {
                SearchBarDefaults.InputField(
                    query = query,
                    onQueryChange = { viewModel.onSearchQueryChange(it) },
                    onSearch = { expanded = false },
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    placeholder = { Text("Search Venues") }
                )
            },
            expanded = expanded,
            onExpandedChange = { expanded = it },
        ) {
            LazyColumn {
                items(results, key = { it.uid }) { venue ->
                    ListItem(
                        headlineContent = { Text(venue.name) },
                        supportingContent = { Text(venue.musicType) },
                        modifier = Modifier.clickable {
                            viewModel.onSearchQueryChange(venue.name)
                            expanded = false
                        }
                            .fillMaxWidth()
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 96.dp) // This was originally 80, bumped it up to see if it gapped the bar and the venues by a bit, just to look  better
                .semantics { traversalIndex = 1f }
        ) {
            if (results.isEmpty()) {
                Text(
                    text = if (query.isBlank()) "No Venues Loaded" else "No Venues Match \"$query\"",
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                )
            } else {
                LazyColumn {
                    items(results, key = { it.uid }) { venue ->
                        Column(
                            modifier = Modifier
                                .padding(
                                    horizontal = 16.dp,
                                    vertical = 12.dp
                                )
                        ) {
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
}