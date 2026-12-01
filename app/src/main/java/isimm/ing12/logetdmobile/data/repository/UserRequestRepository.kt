package isimm.ing12.logetdmobile.data.repository

import isimm.ing12.logetdmobile.data.local.dao.UserRequestDao
import isimm.ing12.logetdmobile.data.local.entity.UserRequestEntity
import isimm.ing12.logetdmobile.data.model.MockOwnerData
import isimm.ing12.logetdmobile.data.model.RequestType
import isimm.ing12.logetdmobile.data.model.UserRequestItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Repository for managing persisted user visit and booking requests in Room Database.
 */
class UserRequestRepository(private val userRequestDao: UserRequestDao) {

    val userRequests: Flow<List<UserRequestItem>> = userRequestDao.getAllUserRequests().map { entities ->
        entities.map { entity ->
            UserRequestItem(
                id = entity.id,
                type = if (entity.requestType == "VISIT") RequestType.VISIT else RequestType.BOOKING,
                accommodationId = entity.accommodationId,
                accommodationTitle = entity.accommodationTitle,
                accommodationLocation = entity.accommodationLocation,
                price = entity.price,
                date = entity.date,
                timeSlotOrDuration = entity.timeSlotOrDuration,
                message = entity.message,
                status = entity.status
            )
        }
    }

    val pendingCount: Flow<Int> = userRequestDao.getPendingCount()
    val visitCount: Flow<Int> = userRequestDao.getVisitCount()
    val bookingCount: Flow<Int> = userRequestDao.getBookingCount()

    fun getRequestsForOwner(ownerId: String = "owner_default"): Flow<List<UserRequestItem>> =
        userRequestDao.getRequestsByOwner(ownerId).map { entities ->
            entities.map { entity ->
                UserRequestItem(
                    id = entity.id,
                    type = if (entity.requestType == "VISIT") RequestType.VISIT else RequestType.BOOKING,
                    accommodationId = entity.accommodationId,
                    accommodationTitle = entity.accommodationTitle,
                    accommodationLocation = entity.accommodationLocation,
                    price = entity.price,
                    date = entity.date,
                    timeSlotOrDuration = entity.timeSlotOrDuration,
                    message = entity.message,
                    status = entity.status
                )
            }
        }

    fun getRequestsForTenant(tenantId: String = "tenant_default"): Flow<List<UserRequestItem>> =
        userRequestDao.getRequestsByTenant(tenantId).map { entities ->
            entities.map { entity ->
                UserRequestItem(
                    id = entity.id,
                    type = if (entity.requestType == "VISIT") RequestType.VISIT else RequestType.BOOKING,
                    accommodationId = entity.accommodationId,
                    accommodationTitle = entity.accommodationTitle,
                    accommodationLocation = entity.accommodationLocation,
                    price = entity.price,
                    date = entity.date,
                    timeSlotOrDuration = entity.timeSlotOrDuration,
                    message = entity.message,
                    status = entity.status
                )
            }
        }

    fun getOwnerPendingCount(ownerId: String = "owner_default"): Flow<Int> = userRequestDao.getOwnerPendingCount(ownerId)
    fun getOwnerVisitCount(ownerId: String = "owner_default"): Flow<Int> = userRequestDao.getOwnerVisitCount(ownerId)
    fun getOwnerBookingCount(ownerId: String = "owner_default"): Flow<Int> = userRequestDao.getOwnerBookingCount(ownerId)

    suspend fun insertRequest(
        request: UserRequestItem,
        tenantId: String = "tenant_default",
        ownerId: String = "owner_default"
    ) = withContext(Dispatchers.IO) {
        userRequestDao.insertUserRequest(
            UserRequestEntity(
                id = request.id,
                requestType = request.type.name,
                accommodationId = request.accommodationId,
                accommodationTitle = request.accommodationTitle,
                accommodationLocation = request.accommodationLocation,
                price = request.price,
                date = request.date,
                timeSlotOrDuration = request.timeSlotOrDuration,
                message = request.message,
                status = request.status,
                tenantId = tenantId,
                ownerId = ownerId
            )
        )
    }

    suspend fun updateStatus(id: Long, newStatus: String) = withContext(Dispatchers.IO) {
        userRequestDao.updateRequestStatus(id, newStatus)
    }

    suspend fun seedInitialRequestsIfEmpty(ownerId: String = "owner_default") = withContext(Dispatchers.IO) {
        val current = userRequestDao.getAllUserRequests().first()
        if (current.isEmpty()) {
            val sampleEntities = MockOwnerData.sampleOwnerRequests.map { mock ->
                UserRequestEntity(
                    id = mock.id,
                    requestType = mock.requestType.name,
                    accommodationId = 1L,
                    accommodationTitle = mock.accommodationTitle,
                    accommodationLocation = "Monastir - Skanes",
                    price = 380,
                    date = mock.requestedDate,
                    timeSlotOrDuration = mock.details,
                    message = "Étudiant : ${mock.tenantName} (${mock.tenantEmail})",
                    status = "En attente de confirmation",
                    tenantId = "tenant_default",
                    ownerId = ownerId
                )
            }
            userRequestDao.insertAll(sampleEntities)
        }
    }
}
