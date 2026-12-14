package ca.nscc.venuapp.ui.screens

import android.content.Intent
import android.net.Uri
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
import android.telephony.PhoneNumberUtils
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import ca.nscc.venuapp.ui.components.Pill
import coil3.compose.AsyncImage

@Composable
fun DetailScreen(
    viewModel: MainViewModel,
    venueId: Int,
    onViewOnMap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val venues by viewModel.venues.collectAsState()
    val activeVenue = venues.firstOrNull { it.uid == venueId }
    val favoriteIds by viewModel.favoriteIds.collectAsState()

    activeVenue?.let {


        Column(
            modifier = modifier
                .padding(6.dp)
                .verticalScroll(rememberScrollState())
        ) {

            Spacer(modifier = Modifier.size(6.dp))

            // Name
            Text(
                text = activeVenue.name,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Left,
                modifier = Modifier.padding(vertical = 8.dp)
            )

            AsyncImage(
                model = activeVenue.image,
                contentDescription = "venue image",
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            )

            // each music type gets a little card. FlowRow allows them to wrap like TextWrap if there's too many to fit in 1 row.
            FlowRow(modifier = Modifier.fillMaxWidth()) {
                activeVenue.musicType.split(",").forEach { type ->
                    Pill(
                        modifier = Modifier
                            .padding(4.dp)
                    ) {
                        Text(
                            text = type.trim(),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.size(12.dp))

            Column {
                // Description
                Text(
                    modifier = Modifier.padding(6.dp),
                    text = activeVenue.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Left
                )

                Spacer(modifier = Modifier.size(12.dp))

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
                        onClick = {
                            onViewOnMap(venueId)
                        },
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

                    val isFavorite = activeVenue.uid in favoriteIds

                    ElevatedButton(
                        modifier = Modifier.weight(1f),
                        onClick = { viewModel.toggleFavorite(activeVenue) },
                        colors = ButtonDefaults.elevatedButtonColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            contentColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Icon(
                            painterResource(if (isFavorite) R.drawable.ic_heartfilled else R.drawable.ic_heartplus),
                            contentDescription = if (isFavorite) "Remove from favorites" else "Add to favorites"
                        )
                        Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                        Text(if (isFavorite) "Favorited" else "Add to Favorites")
                    }
                }


                // Contact info card, Clicks do nothing right now.
                Column {
                    Text(
                        modifier = Modifier.padding(6.dp),
                        text = "Contact",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Left,
                    )

                    Card(
                        modifier = Modifier
                            .padding(4.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(MaterialTheme.colorScheme.tertiary),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {

                        Column(modifier = Modifier.padding(4.dp)) {

                            // First section for Phone number
                            Row(verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    val intent = Intent(
                                        Intent.ACTION_DIAL,
                                        Uri.parse("tel:${activeVenue.phoneNumber}")
                                    )
                                    context.startActivity(intent)
                                }) {
                                Icon(
                                    painterResource(R.drawable.ic_phone),
                                    contentDescription = "phone icon",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(12.dp)
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Phone",
                                        fontWeight = FontWeight.Light
                                    )

                                    val formattedNumber = PhoneNumberUtils.formatNumber(activeVenue.phoneNumber, "CA")
                                    Text(
                                        text = formattedNumber,
                                        fontWeight = FontWeight.Bold,
                                    )

                                }

                                // Open new window Icon on right side
                                Icon(
                                    painterResource(R.drawable.ic_openwindow),
                                    contentDescription = "open new window icon",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            } // end first section


                            // Divide the sections
                            HorizontalDivider(
                                modifier = Modifier.padding(8.dp),
                                thickness = 1.dp,
                                color = MaterialTheme.colorScheme.surface
                            )


                            // Second section for Website
                            Row(verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.clickable {
                                    val website = activeVenue.website.let {
                                        if (it.startsWith("http://") || it.startsWith("https://")) {
                                            it
                                        } else {
                                            "https://$it"
                                        }
                                    }

                                    val intent = Intent(
                                        Intent.ACTION_VIEW,
                                        Uri.parse(website)
                                    )
                                    context.startActivity(intent)
                                }) {
                                Icon(
                                    painterResource(R.drawable.ic_globe),
                                    contentDescription = "website icon",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(12.dp)
                                )

                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Website",
                                        fontWeight = FontWeight.Light
                                    )

                                    // text auto sizes for long URLs
                                    Text(
                                        text = activeVenue.website,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        autoSize = TextAutoSize.StepBased(
                                            minFontSize = 10.sp,
                                            maxFontSize = 16.sp
                                        )
                                    )
                                }

                                // Open new window Icon on right side
                                Icon(
                                    painterResource(R.drawable.ic_openwindow),
                                    contentDescription = "open new window icon",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            } // end second section
                        }
                    }
                }

            }
        }
    }
}

