package isimm.ing12.logetdmobile.data.dto

import kotlinx.serialization.Serializable

/** `POST /api/v1/me/favorites` body. */
@Serializable
data class FavoriteIdRequest(val listingId: Long)

/** `FavoriteResponse` returned by `/api/v1/me/favorites`. */
@Serializable
data class FavoriteDto(
    val id: Long = 0,
    val listingId: Long = 0,
    val createdAt: String? = null,
    val listing: ListingSummaryDto? = null
)
