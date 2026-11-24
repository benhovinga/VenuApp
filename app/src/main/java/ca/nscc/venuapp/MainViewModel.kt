package ca.nscc.venuapp

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.mapbox.geojson.Point

class MainViewModel(app: Application) : AndroidViewModel(app) {
    // TODO
    var savedCenter: Point? = null
    var savedZoom: Double? = null
    var hasZoomedToUser = false
    init {}
}
