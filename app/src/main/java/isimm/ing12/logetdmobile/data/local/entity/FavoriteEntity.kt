package isimm.ing12.logetdmobile.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room Entity storing favorite accommodation IDs.
 */
@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val accommodationId: Long
)
