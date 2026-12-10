package ca.nscc.venuapp.data.entity

import androidx.room3.ColumnInfo
import androidx.room3.Embedded
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "venue")
data class Venue(
    @PrimaryKey(autoGenerate = true) val uid: Int = 0,
    val name: String,
    val description: String = "",
    @Embedded val location: Location,
    @Embedded val hours: Hours,
    val size: String = "",
    val phoneNumber: String = "",
    val website: String = "",
    val image: String? = null,
    val musicType: String = "",
    val featured: Boolean = false,
)

@Serializable
data class Location(
    val address: String,
    val lat: Double,
    @SerialName("long") @ColumnInfo(name = "lng") val lng: Double,
)

@Serializable
data class Hours(
    val monday: String = "",
    val tuesday: String = "",
    val wednesday: String = "",
    val thursday: String = "",
    val friday: String = "",
    val saturday: String = "",
    val sunday: String = "",
)

@Serializable
data class VenueFile(val venues: List<Venue>)
