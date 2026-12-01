package isimm.ing12.logetdmobile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity representing a landlord's accommodation listing.
 */
@Entity(tableName = "owner_accommodations")
data class OwnerAccommodationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: String = "owner_default",
    val title: String,
    val description: String,
    val accommodationType: String,
    val location: String,
    val price: Int,
    val isActive: Boolean = true,
    val isFurnished: Boolean = true,
    val hasWifi: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
