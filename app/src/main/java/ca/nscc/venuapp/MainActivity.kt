package ca.nscc.venuapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import ca.nscc.venuapp.ui.components.Navigation
import ca.nscc.venuapp.ui.theme.VenuAppTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VenuAppTheme {
                Navigation()
            }
        }
    }
}
