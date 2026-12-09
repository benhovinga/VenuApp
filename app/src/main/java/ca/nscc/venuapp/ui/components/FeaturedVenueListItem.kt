package ca.nscc.venuapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import ca.nscc.venuapp.data.entity.Venue
import coil3.compose.AsyncImage

@Composable
fun FeaturedVenueListItem(
    venue: Venue,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(color = MaterialTheme.colorScheme.surface)
    ) {
        // Hero image container
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2.5f)
        ){
            // Hero image
            AsyncImage(
                model = venue.image,
                contentDescription = "venue image",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier
                    .fillMaxSize()
            )
            // Gradient over the image
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.4f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.9f)
                        )
                    )
            )
            // Text over image
            Row(
                modifier = Modifier.align(Alignment.BottomStart).padding(8.dp)
            ) {
                venue.musicType.split(",").forEach { type ->
                    Pill(
                        modifier = Modifier
                            .padding(2.dp)
                    ){
                        Text(
                            text = type.trim(),
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 10.dp),
                        )
                    }
                }
            }
        }
        // Below image
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = venue.name,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
            )

            Text(
                text = venue.location.address,
                fontStyle = FontStyle.Italic,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}
