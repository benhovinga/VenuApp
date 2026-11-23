package ca.nscc.venuapp.data.dao

import android.content.Context
import org.json.JSONObject


data class Venu(
    val name: String,
    val description: String,
    val location: List<Location>,
    val hours: String,
    val size: String,
    val phoneNumber: String,
    val website: String,
    val image: String,
    val musicType: String
)

data class Location(
    val address: String,
    val lat: Double,
    val long: Double
)