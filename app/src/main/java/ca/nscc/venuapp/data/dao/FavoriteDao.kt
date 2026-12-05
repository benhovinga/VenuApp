package ca.nscc.venuapp.data.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import ca.nscc.venuapp.data.entity.Favorite
import ca.nscc.venuapp.data.entity.Venue
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteDao {

    // Complete venue data for every favourited venue (for the Favourites tab)
    @Query(
        """
        SELECT venue.* FROM venue
        INNER JOIN favorites ON favorites.venueId = venue.uid
        ORDER BY venue.name
        """
    )
    fun observeFavoriteVenues(): Flow<List<Venue>>

    // Just the favourited IDs (for filled or empty hearts on other screens)
    @Query("SELECT venueId FROM favorites")
    fun observeFavoriteIds(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun add(favorite: Favorite)

    @Query("DELETE FROM favorites WHERE venueId = :venueId")
    suspend fun remove(venueId: Int)

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE venueId = :venueId)")
    suspend fun isFavorite(venueId: Int): Boolean
}