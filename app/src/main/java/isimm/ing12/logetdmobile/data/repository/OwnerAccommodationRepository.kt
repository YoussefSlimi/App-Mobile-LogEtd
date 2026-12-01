package isimm.ing12.logetdmobile.data.repository

import isimm.ing12.logetdmobile.data.local.dao.OwnerAccommodationDao
import isimm.ing12.logetdmobile.data.local.entity.OwnerAccommodationEntity
import isimm.ing12.logetdmobile.data.model.AccommodationItem
import isimm.ing12.logetdmobile.data.model.MockOwnerData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Extension function converting Room OwnerAccommodationEntity to Tenant domain AccommodationItem.
 */
fun OwnerAccommodationEntity.toAccommodationItem(isFavorite: Boolean = false): AccommodationItem {
    return AccommodationItem(
        id = this.id,
        title = this.title,
        type = this.accommodationType,
        price = this.price,
        location = this.location,
        rating = 4.8,
        bedrooms = 1,
        isFurnished = this.isFurnished,
        wifiAvailable = this.hasWifi,
        description = this.description,
        isFavorite = isFavorite
    )
}

/**
 * Repository for managing owner accommodation listings in Room database.
 */
class OwnerAccommodationRepository(private val dao: OwnerAccommodationDao) {

    val allAccommodations: Flow<List<OwnerAccommodationEntity>> = dao.getAllOwnerAccommodations()
    val activeOwnerAccommodations: Flow<List<AccommodationItem>> = dao.getActiveOwnerAccommodations().map { entities ->
        entities.map { it.toAccommodationItem() }
    }
    val totalCount: Flow<Int> = dao.getCount()
    val activeCount: Flow<Int> = dao.getActiveCount()

    fun getAccommodationsByOwner(ownerId: String = "owner_default"): Flow<List<OwnerAccommodationEntity>> =
        dao.getAccommodationsByOwner(ownerId)

    fun getOwnerTotalCount(ownerId: String = "owner_default"): Flow<Int> =
        dao.getOwnerCount(ownerId)

    fun getOwnerActiveCount(ownerId: String = "owner_default"): Flow<Int> =
        dao.getOwnerActiveCount(ownerId)

    suspend fun getById(id: Long): OwnerAccommodationEntity? = withContext(Dispatchers.IO) {
        dao.getAccommodationById(id)
    }

    suspend fun saveAccommodation(item: OwnerAccommodationEntity): Long = withContext(Dispatchers.IO) {
        if (item.id == 0L) {
            dao.insertAccommodation(item)
        } else {
            dao.updateAccommodation(item)
            item.id
        }
    }

    suspend fun toggleActiveStatus(id: Long, newStatus: Boolean) = withContext(Dispatchers.IO) {
        val current = dao.getAccommodationById(id)
        if (current != null) {
            dao.updateAccommodation(current.copy(isActive = newStatus))
        }
    }

    suspend fun deleteAccommodation(id: Long) = withContext(Dispatchers.IO) {
        dao.deleteAccommodation(id)
    }

    suspend fun seedInitialDataIfEmpty(ownerId: String = "owner_default") = withContext(Dispatchers.IO) {
        val currentList = dao.getAllOwnerAccommodations().first()
        if (currentList.isEmpty()) {
            val initialEntities = MockOwnerData.sampleOwnerAccommodations.map { mock ->
                OwnerAccommodationEntity(
                    id = mock.id,
                    ownerId = ownerId,
                    title = mock.title,
                    description = "Magnifique ${mock.type.lowercase()} meublé situé à ${mock.location}, idéal pour étudiants.",
                    accommodationType = mock.type,
                    location = mock.location,
                    price = mock.price,
                    isActive = mock.isActive,
                    isFurnished = true,
                    hasWifi = true
                )
            }
            dao.insertAll(initialEntities)
        }
    }
}
