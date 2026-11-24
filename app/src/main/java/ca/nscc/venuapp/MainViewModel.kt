package ca.nscc.venuapp

import android.annotation.SuppressLint
import android.app.Application
import android.location.Location
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.mapbox.geojson.Point
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.mapbox.maps.extension.compose.animation.viewport.MapViewportState

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(app)

    var hasLocationPermission by mutableStateOf<Boolean>(false)
    var location by mutableStateOf<Location?>(null)
        private set

    var mapViewportState by mutableStateOf<MapViewportState?>(null)

    var savedCenter: Point? = null
    var savedZoom: Double? = null

    @SuppressLint("MissingPermission") // silence warning
    fun refreshLocation() {
        fusedLocationClient
            .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
            .addOnSuccessListener { result ->
                location = result
                val latlng = "latitude: ${location?.latitude}, longitude: ${location?.longitude}"
                Log.i("MainViewModel", "Phone is location at $latlng.")
            }
    }

    init {}
}
