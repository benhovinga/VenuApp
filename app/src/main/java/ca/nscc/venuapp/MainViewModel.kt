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
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlin.collections.emptyList

class MainViewModel(app: Application) : AndroidViewModel(app) {
    // ----- Mapping and location related -----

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


    // ----- Database related properties -----

    //The below vals are the exposed table from venues.json
    //venues.json lives at app/src/main/assets and is packaged as an APK
    //It lives inside the app on the user's device. See favourites screen for example of display all names
    private val db = AppDatabase.get(app)
    private val venueDao = db.venueDao()
    private val favoriteDao = db.favoriteDao()


    // ----- Venue related -----

    //This line ".stateIn()" turns Flow into hot StateFlow
    val venues = venueDao.observeAll()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
    val featuredVenues = venues
        .map { list -> list.filter { it.featured } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    // ----- Search related -----

    //Search query prototype. Example of StateFlow with db. to be deleted
    // What the user has typed in the search box
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery
    fun onSearchQueryChange(text: String) {
        _searchQuery.value = text
    }
    val searchResults: StateFlow<List<Venue>> =
        // Venues whose name matches the search text
        combine(venues, searchQuery) { allVenues, query ->
            if (query.isBlank()) {
                allVenues
            } else {
                allVenues.filter { it.name.contains(query, ignoreCase = true) }
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())


    // ----- Favourites related -----

    // Full venue data for the Favourites tab
    val favorites: StateFlow<List<Venue>> = favoriteDao.observeFavoriteVenues()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    // Just the IDs, for showing whether each venue is a favourite
    val favoriteIds: StateFlow<Set<Int>> = favoriteDao.observeFavoriteIds()
        .map { it.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    fun toggleFavorite(venue: Venue) {
        viewModelScope.launch {
            if (favoriteDao.isFavorite(venue.uid)) {
                favoriteDao.remove(venue.uid)
            } else {
                favoriteDao.add(Favorite(venueId = venue.uid))
            }
        }
    }

    // ----- ViewModel initialization -----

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
