package isimm.ing12.logetdmobile.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import isimm.ing12.logetdmobile.data.local.entity.OwnerAccommodationEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for owner accommodation operations.
 */
@Dao
interface OwnerAccommodationDao {

    @Query("SELECT * FROM owner_accommodations ORDER BY id DESC")
    fun getAllOwnerAccommodations(): Flow<List<OwnerAccommodationEntity>>

    @Query("SELECT * FROM owner_accommodations WHERE isActive = 1 ORDER BY id DESC")
    fun getActiveOwnerAccommodations(): Flow<List<OwnerAccommodationEntity>>

    @Query("SELECT * FROM owner_accommodations WHERE ownerId = :ownerId ORDER BY id DESC")
    fun getAccommodationsByOwner(ownerId: String): Flow<List<OwnerAccommodationEntity>>

    @Query("SELECT * FROM owner_accommodations WHERE id = :id")
    fun getAccommodationById(id: Long): OwnerAccommodationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAccommodation(item: OwnerAccommodationEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(items: List<OwnerAccommodationEntity>)

    @Update
    fun updateAccommodation(item: OwnerAccommodationEntity): Int

    @Query("DELETE FROM owner_accommodations WHERE id = :id")
    fun deleteAccommodation(id: Long): Int

    @Query("SELECT COUNT(*) FROM owner_accommodations")
    fun getCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM owner_accommodations WHERE ownerId = :ownerId")
    fun getOwnerCount(ownerId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM owner_accommodations WHERE isActive = 1")
    fun getActiveCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM owner_accommodations WHERE ownerId = :ownerId AND isActive = 1")
    fun getOwnerActiveCount(ownerId: String): Flow<Int>
}
