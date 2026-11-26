package ca.nscc.venuapp.data.dao


data class Venue(
    val name: String,
    val description: String,
    val location: Location,
    val hours: Hours,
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

data class Hours(
    val monday: String,
    val tuesday: String,
    val wednesday: String,
    val thursday: String,
    val friday: String,
    val saturday: String,
    val sunday: String,
)