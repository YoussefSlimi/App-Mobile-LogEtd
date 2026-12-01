package isimm.ing12.logetdmobile.data.dto

import kotlinx.serialization.Serializable

/** Item of `GET /api/v1/listings` (`ListingSummaryDTO`). */
@Serializable
data class ListingSummaryDto(
    val id: Long = 0,
    val title: String = "",
    val city: String? = null,
    val district: String? = null,
    val genderRule: String? = null,
    val status: String? = null,
    val photoUrl: String? = null,
    val monthlyCostFromMillimes: Long? = null,
    val places: List<PlaceSummaryDto> = emptyList(),
    val latitude: Double? = null,
    val longitude: Double? = null
)

/** Paged envelope of `GET /api/v1/listings`. */
@Serializable
data class ListingSearchResponseDto(
    val content: List<ListingSummaryDto> = emptyList(),
    val page: Int = 0,
    val size: Int = 0,
    val totalElements: Long = 0,
    val totalPages: Int = 0
)

@Serializable
data class PlaceSummaryDto(
    val id: Long = 0,
    val label: String? = null,
    val monthlyRentMillimes: Long? = null,
    val chargesMillimes: Long? = null,
    val estimationsMillimes: Long? = null,
    val realMonthlyCostMillimes: Long? = null
)

/** Full `ListingResponse` of `GET /api/v1/listings/{id}`. */
@Serializable
data class ListingDetailDto(
    val id: Long = 0,
    val title: String = "",
    val description: String? = null,
    val city: String? = null,
    val exactAddress: String? = null,
    val genderRule: String? = null,
    val status: String? = null,
    val ownerId: Long? = null,
    val photos: List<PhotoDto> = emptyList(),
    val places: List<PlaceResponseDto> = emptyList(),
    val district: String? = null,
    val furnished: Boolean = false,
    val chargesIncluded: Boolean = false,
    val internetIncluded: Boolean = false,
    val latitude: Double? = null,
    val longitude: Double? = null
)

@Serializable
data class PhotoDto(
    val id: Long = 0,
    val url: String? = null,
    val exterior: Boolean = false,
    val sortOrder: Int = 0
)

@Serializable
data class CreateListingRequest(
    val title: String,
    val description: String? = null,
    val city: String? = null,
    val exactAddress: String? = null,
    val genderRule: String? = null,
    val district: String? = null,
    val furnished: Boolean? = null,
    val chargesIncluded: Boolean? = null,
    val internetIncluded: Boolean? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

@Serializable
data class CreatePlaceRequest(
    val label: String,
    val monthlyRentMillimes: Long,
    val chargesMillimes: Long = 0,
    val estimations: String? = null,
    val estimationsMillimes: Long = 0
)

@Serializable
data class PlaceResponseDto(
    val id: Long = 0,
    val label: String? = null,
    val monthlyRentMillimes: Long? = null,
    val chargesMillimes: Long? = null,
    val estimations: String? = null,
    val estimationsMillimes: Long? = null,
    val realMonthlyCostMillimes: Long? = null
)
