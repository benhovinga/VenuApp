package ca.nscc.venuapp.data

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import ca.nscc.venuapp.data.dao.VenueDao
import ca.nscc.venuapp.data.dao.FavoriteDao
import ca.nscc.venuapp.data.entity.Venue
import ca.nscc.venuapp.data.entity.Favorite

@Database(entities = [Venue::class, Favorite::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun venueDao(): VenueDao
    abstract fun favoriteDao(): FavoriteDao
    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder<AppDatabase>(
                    context.applicationContext, "venues.db"
                ).build().also { instance = it }
        }
    }
}