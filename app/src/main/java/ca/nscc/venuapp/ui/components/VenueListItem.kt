package ca.nscc.venuapp.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.ListItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import ca.nscc.venuapp.R
import ca.nscc.venuapp.data.entity.Venue

@Composable
fun VenueListItem(
    venue: Venue,
    modifier: Modifier = Modifier,
    trailingContent:  @Composable (() -> Unit)? = null
) {
    ListItem(
        headlineContent = { Text(venue.name) },
        supportingContent = { Text(venue.musicType) },
        leadingContent = {
            Image(
                // TODO: Replace with venue image
                painter = painterResource(R.drawable.app_icon),
                contentDescription = null,
                modifier = Modifier.size(40.dp)
            )
        },
        trailingContent = trailingContent,
        modifier = modifier.padding(horizontal = 10.dp, vertical = 5.dp)
    )
}
