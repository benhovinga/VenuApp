package ca.nscc.venuapp.data

import android.content.Context
import ca.nscc.venuapp.data.dao.VenueDao
import ca.nscc.venuapp.data.entity.VenueFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json

private val json = Json { ignoreUnknownKeys = true }

suspend fun seedVenuesIfEmpty(context: Context, dao: VenueDao) {
    if (dao.count() > 0) return
    val text = withContext(Dispatchers.IO) {
        context.assets.open("venues.json").bufferedReader().use { it.readText() }
    }
    val venues = json.decodeFromString<VenueFile>(text).venues
    dao.insertAll(*venues.toTypedArray())
}