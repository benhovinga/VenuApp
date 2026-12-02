package ca.nscc.venuapp.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import ca.nscc.venuapp.MainViewModel


@Composable
fun DetailScreen(
    viewModel: MainViewModel,
    venueId: String,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(text = "Detail Screen: $venueId") // for now just shows the passthrough
    }
}