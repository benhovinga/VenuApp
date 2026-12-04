package ca.nscc.venuapp.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import ca.nscc.venuapp.MainViewModel
import ca.nscc.venuapp.R


@Composable
fun DetailScreen(
    viewModel: MainViewModel,
    venueId: Int,
    modifier: Modifier = Modifier
) {
    val venues by viewModel.venues.collectAsState()
    val activeVenue = venues.firstOrNull { it.uid == venueId }

    activeVenue?.let {


        Column(
            modifier = modifier.padding(4.dp),
        ) {

            // Name
            Text(
                modifier = Modifier.padding(12.dp),
                text = activeVenue.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Left
            )


            // each music type gets a little card. FlowRow allows them to wrap like TextWrap if there's too many to fit in 1 row.
            FlowRow(modifier = Modifier.fillMaxWidth()) {

                activeVenue.musicType.split(",").forEach { type ->
                    Card(
                        modifier = Modifier
                            .padding(4.dp),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.tertiary),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        Text(
                            modifier = Modifier.padding(4.dp),
                            text = type.trim()
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.size(20.dp))

            Column() {
                // Description
                Text(
                    modifier = Modifier.padding(6.dp),
                    text = activeVenue.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Left
                )

                Spacer(modifier = Modifier.size(20.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Icon
                    Icon(
                        painterResource(R.drawable.ic_location),
                        contentDescription = "location icon"

                    )

                    // Address
                    Text(
                        modifier = Modifier.padding(6.dp),
                        text = activeVenue.location.address,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Left,
                    )
                }


                // buttons don't do anything right now
                Row(
                    modifier = Modifier.height(40.dp).fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically) {

                    ElevatedButton(
                        modifier = Modifier.weight(1f),
                        onClick = {},
                        colors = ButtonDefaults.elevatedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.primary,
                            )
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_nearme),
                            contentDescription = "location icon"
                        )
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text("View On Map")
                    }

                    ElevatedButton(
                        modifier = Modifier.weight(1f),
                        onClick = {},
                        colors = ButtonDefaults.elevatedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            painterResource(R.drawable.ic_heartplus),
                            contentDescription = "Add to fav icon"
                        )
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text("Add to Favorites")
                    }
                }
            }
        }
    }
}

