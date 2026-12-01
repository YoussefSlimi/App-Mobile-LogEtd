package isimm.ing12.logetdmobile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity storing user visit and booking requests with links to tenant and accommodation owner.
 */
@Entity(tableName = "user_requests")
data class UserRequestEntity(
    @PrimaryKey val id: Long,
    val requestType: String,
    val accommodationId: Long,
    val accommodationTitle: String,
    val accommodationLocation: String,
    val price: Int,
    val date: String,
    val timeSlotOrDuration: String,
    val message: String? = null,
    val status: String = "En attente de confirmation",
    val tenantId: String = "tenant_default",
    val ownerId: String = "owner_default"
)
