package isimm.ing12.logetdmobile.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import isimm.ing12.logetdmobile.data.local.entity.FavoriteEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for favorite accommodations.
 */
@Dao
interface FavoriteDao {

    @Query("SELECT accommodationId FROM favorites")
    fun getAllFavoriteIds(): Flow<List<Long>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertFavorite(favorite: FavoriteEntity): Long

    @Query("DELETE FROM favorites WHERE accommodationId = :accommodationId")
    fun deleteFavorite(accommodationId: Long): Int

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE accommodationId = :accommodationId)")
    fun isFavorite(accommodationId: Long): Flow<Boolean>
}
