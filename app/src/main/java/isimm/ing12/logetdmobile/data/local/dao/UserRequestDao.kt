package isimm.ing12.logetdmobile.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import isimm.ing12.logetdmobile.data.local.entity.UserRequestEntity
import kotlinx.coroutines.flow.Flow

/**
 * Data Access Object for user visit and booking requests.
 */
@Dao
interface UserRequestDao {

    @Query("SELECT * FROM user_requests ORDER BY id DESC")
    fun getAllUserRequests(): Flow<List<UserRequestEntity>>

    @Query("SELECT * FROM user_requests WHERE ownerId = :ownerId ORDER BY id DESC")
    fun getRequestsByOwner(ownerId: String): Flow<List<UserRequestEntity>>

    @Query("SELECT * FROM user_requests WHERE tenantId = :tenantId ORDER BY id DESC")
    fun getRequestsByTenant(tenantId: String): Flow<List<UserRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertUserRequest(request: UserRequestEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    fun insertAll(requests: List<UserRequestEntity>)

    @Query("UPDATE user_requests SET status = :newStatus WHERE id = :id")
    fun updateRequestStatus(id: Long, newStatus: String): Int

    @Query("DELETE FROM user_requests WHERE id = :id")
    fun deleteUserRequest(id: Long): Int

    @Query("SELECT COUNT(*) FROM user_requests WHERE status LIKE '%attente%'")
    fun getPendingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_requests WHERE ownerId = :ownerId AND status LIKE '%attente%'")
    fun getOwnerPendingCount(ownerId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_requests WHERE requestType = 'VISIT'")
    fun getVisitCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_requests WHERE ownerId = :ownerId AND requestType = 'VISIT'")
    fun getOwnerVisitCount(ownerId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_requests WHERE requestType = 'BOOKING'")
    fun getBookingCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM user_requests WHERE ownerId = :ownerId AND requestType = 'BOOKING'")
    fun getOwnerBookingCount(ownerId: String): Flow<Int>
}
