package ca.nscc.venuapp.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.traversalIndex
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import ca.nscc.venuapp.MainViewModel
import ca.nscc.venuapp.R
import ca.nscc.venuapp.ui.components.FeaturedVenueListItem
import ca.nscc.venuapp.ui.components.VenueListItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: MainViewModel,
    onVenueClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val query by viewModel.searchQuery.collectAsState()
    val results by viewModel.searchResults.collectAsState()
    val featuredVenues by viewModel.featuredVenues.collectAsStateWithLifecycle()

    var expanded by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .semantics { isTraversalGroup = true },
    ) {
        SearchBar(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .semantics { traversalIndex = 0f },
            windowInsets = WindowInsets(top = 0.dp),
            inputField = {
                SearchBarDefaults.InputField(
                    query = query,
                    onQueryChange = { viewModel.onSearchQueryChange(it) },
                    onSearch = { expanded = false },
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    placeholder = { Text("Search Venues") },
                    leadingIcon = {
                        AnimatedContent(
                            targetState = expanded,
                            transitionSpec = {
                                fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                            },
                            label = "LeadingIconTransition"
                        ) { isExpanded ->
                            Icon(
                                painter = painterResource(
                                    if (isExpanded) R.drawable.ic_back
                                    else R.drawable.ic_search
                                ),
                                contentDescription = if (isExpanded) "Back" else "Search",
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable {
                                        if (isExpanded) {
                                            expanded = false
                                            viewModel.onSearchQueryChange("")
                                        }
                                    }
                            )
                        }
                    }
                )
            },
            expanded = expanded,
            onExpandedChange = { expanded = it },
        ) {
            LazyColumn {
                items(results, key = { it.uid }) { venue ->
                    VenueListItem(
                        venue = venue,
                        modifier = Modifier.clickable {
                            onVenueClick(venue.uid)
                            expanded = false
                            // Clear search box
                            viewModel.onSearchQueryChange("")
                        }
                    )
                }
            }
        }

        // Featured venues
        LazyColumn(
            modifier = Modifier.padding(top = 70.dp)
                .semantics { traversalIndex = 1f }
        ) {
            item {
                Text(
                    text = "Featured Venues",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(10.dp)
                )
            }

            items(featuredVenues, key = { it.uid }) { venue ->
                FeaturedVenueListItem(
                    venue = venue,
                    modifier = Modifier.clickable {
                        onVenueClick(venue.uid)
                    }
                )
            }
        }
    }
}