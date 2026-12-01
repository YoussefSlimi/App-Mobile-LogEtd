package isimm.ing12.logetdmobile.data.model

/**
 * Domain model representing a student accommodation listing.
 *
 * Fields added for backend listings are optional so existing local/mock data
 * keeps working unchanged.
 */
data class AccommodationItem(
    val id: Long,
    val title: String,
    val type: String,
    val price: Int,
    val location: String,
    val rating: Double,
    val bedrooms: Int,
    val isFurnished: Boolean,
    val wifiAvailable: Boolean,
    val description: String,
    val isFavorite: Boolean = false,
    val photoUrl: String? = null,
    val photoUrls: List<String> = emptyList(),
    val latitude: Double? = null,
    val longitude: Double? = null,
    val city: String? = null,
    val district: String? = null,
    val genderRule: String? = null,
    val monthlyCostMillimes: Long? = null,
    val places: List<ListingPlace> = emptyList()
)

/** A bookable place of a backend listing, amounts converted to TND for display. */
data class ListingPlace(
    val id: Long,
    val label: String,
    val monthlyRentTnd: Int,
    val chargesTnd: Int,
    val estimationsTnd: Int,
    val realMonthlyCostTnd: Int,
    val estimations: String? = null
)
