package ca.nscc.venuapp.data.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.Query
import androidx.room3.Update
import ca.nscc.venuapp.data.entity.Venue
import kotlinx.coroutines.flow.Flow

@Dao
interface VenueDao {
    @Query("SELECT * FROM venue ORDER BY name")
    fun observeAll(): Flow<List<Venue>>

    @Query("SELECT * FROM venue WHERE uid IN (:ids)")
    suspend fun loadAllByIds(ids: IntArray): List<Venue>

    @Query(
        """
        SELECT * FROM venue
        WHERE name LIKE '%' || :name || '%'
        ORDER BY name
        LIMIT 1
        """
    )
    suspend fun findByName(name: String): Venue?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(vararg venues: Venue)

    @Update
    suspend fun update(venue: Venue)

    @Delete
    suspend fun delete(venue: Venue)

    @Query("SELECT COUNT(*) FROM venue")
    suspend fun count(): Int
}
