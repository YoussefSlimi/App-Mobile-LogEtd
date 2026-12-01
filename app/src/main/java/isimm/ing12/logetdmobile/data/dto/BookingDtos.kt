package isimm.ing12.logetdmobile.data.dto

import kotlinx.serialization.Serializable

/**
 * `POST /api/v1/bookings` body. Dates are `YYYY-MM-DD`, amounts in millimes.
 */
@Serializable
data class CreateBookingRequest(
    val placeId: Long,
    val startDate: String,
    val endDate: String,
    val depositMillimes: Long? = null
)

/** `BookingResponse` returned by all booking endpoints. */
@Serializable
data class BookingDto(
    val id: Long = 0,
    val placeId: Long? = null,
    val listingId: Long? = null,
    val tenantId: Long? = null,
    val status: String? = null,
    val startDate: String? = null,
    val endDate: String? = null,
    val depositMillimes: Long? = null
)

/** Paged envelope of `GET /api/v1/bookings`. */
@Serializable
data class BookingPageDto(
    val content: List<BookingDto> = emptyList(),
    val page: Int = 0,
    val size: Int = 0,
    val totalElements: Long = 0,
    val totalPages: Int = 0
)
