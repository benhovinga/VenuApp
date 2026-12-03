package ca.nscc.venuapp

import android.annotation.SuppressLint
import android.app.Application
import android.location.Location
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import ca.nscc.venuapp.data.AppDatabase
import ca.nscc.venuapp.data.entity.Favorite
import ca.nscc.venuapp.data.entity.Venue
import ca.nscc.venuapp.data.seedVenuesIfEmpty
import com.mapbox.geojson.Point
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.mapbox.maps.extension.compose.animation.viewport.MapViewportState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.collections.emptyList

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val fusedLocationClient = LocationServices.getFusedLocationProviderClient(app)

    var hasLocationPermission by mutableStateOf<Boolean>(false)
    var location by mutableStateOf<Location?>(null)
        private set

    var mapViewportState by mutableStateOf<MapViewportState?>(null)

    var savedCenter: Point? = null
    var savedZoom: Double? = null

    //The below vals are the exposed table from venues.json
    //venues.json lives at app/src/main/assets and is packaged as an APK
    //It lives inside the app on the user's device. See favourites screen for example of display all names
    private val db = AppDatabase.get(app)
    private val venueDao = db.venueDao()

    //This line ".stateIn()" turns Flow into hot StateFlow
    val venues = venueDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val favoriteDao = db.favoriteDao()

    //Search query prototype. Example of StateFlow with db. to be deleted
    // What the user has typed in the search box
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    fun onSearchQueryChange(text: String) {
        _searchQuery.value = text
    }

    // Venues whose name matches the search text
    val searchResults: StateFlow<List<Venue>> =
        combine(venues, searchQuery) { allVenues, query ->
            if (query.isBlank()) {
                allVenues
            } else {
                allVenues.filter { it.name.contains(query, ignoreCase = true) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // --- Favourites ---
    // Full venue data for the Favourites tab
    val favorites: StateFlow<List<Venue>> = favoriteDao.observeFavoriteVenues()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Just the IDs, for showing whether each venue is a favourite
    val favoriteIds: StateFlow<Set<Int>> = favoriteDao.observeFavoriteIds()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun toggleFavorite(venue: Venue) {
        viewModelScope.launch {
            if (venue.uid in favoriteIds.value) {
                favoriteDao.remove(venue.uid)
            } else {
                favoriteDao.add(Favorite(venueId = venue.uid))
            }
        }
    }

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

    init {
        viewModelScope.launch {
            try {
                seedVenuesIfEmpty(app, venueDao)
                Log.i("Venues", "Rows in DB: ${venueDao.count()}")
            } catch (e: Exception) {
                Log.e("Venues", "Seeding failed", e)
            }
        }
    }
}
