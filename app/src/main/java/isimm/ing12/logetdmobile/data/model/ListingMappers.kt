package isimm.ing12.logetdmobile.data.model

import isimm.ing12.logetdmobile.data.dto.ListingDetailDto
import isimm.ing12.logetdmobile.data.dto.ListingSummaryDto
import isimm.ing12.logetdmobile.data.dto.PlaceSummaryDto

/** 1 TND = 1000 millimes (backend stores integer millimes). */
private fun Long?.millimesToTnd(): Int = ((this ?: 0L) / 1000L).toInt()

private fun buildLocation(city: String?, district: String?): String =
    listOfNotNull(
        city?.trim()?.takeIf { it.isNotBlank() },
        district?.trim()?.takeIf { it.isNotBlank() }
    ).joinToString(" - ")

/**
 * Maps a backend search projection to the UI model.
 * Unknown values are left empty rather than invented.
 */
fun ListingSummaryDto.toAccommodationItem(isFavorite: Boolean = false): AccommodationItem {
    return AccommodationItem(
        id = id,
        title = title,
        type = "",
        price = monthlyCostFromMillimes.millimesToTnd(),
        location = buildLocation(city, district),
        rating = 0.0,
        bedrooms = places.size,
        isFurnished = false,
        wifiAvailable = false,
        description = "",
        isFavorite = isFavorite,
        photoUrl = photoUrl,
        photoUrls = if (photoUrl != null) listOf(photoUrl) else emptyList(),
        latitude = latitude,
        longitude = longitude,
        city = city,
        district = district,
        genderRule = genderRule,
        monthlyCostMillimes = monthlyCostFromMillimes,
        places = places.map { it.toListingPlace() }
    )
}

fun ListingDetailDto.toAccommodationItem(isFavorite: Boolean = false): AccommodationItem {
    val cheapest = places.mapNotNull { it.realMonthlyCostMillimes }.minOrNull()
        ?: places.mapNotNull { it.monthlyRentMillimes }.minOrNull()
    return AccommodationItem(
        id = id,
        title = title,
        type = "",
        price = cheapest.millimesToTnd(),
        location = buildLocation(city, district),
        rating = 0.0,
        bedrooms = places.size,
        isFurnished = furnished,
        wifiAvailable = internetIncluded,
        description = description.orEmpty(),
        isFavorite = isFavorite,
        photoUrl = photos.minByOrNull { it.sortOrder }?.url,
        photoUrls = photos.sortedBy { it.sortOrder }.mapNotNull { it.url },
        latitude = latitude,
        longitude = longitude,
        city = city,
        district = district,
        genderRule = genderRule,
        monthlyCostMillimes = cheapest,
        places = places.map {
            ListingPlace(
                id = it.id,
                label = it.label.orEmpty(),
                monthlyRentTnd = it.monthlyRentMillimes.millimesToTnd(),
                chargesTnd = it.chargesMillimes.millimesToTnd(),
                estimationsTnd = it.estimationsMillimes.millimesToTnd(),
                realMonthlyCostTnd = it.realMonthlyCostMillimes.millimesToTnd(),
                estimations = it.estimations
            )
        }
    )
}

private fun PlaceSummaryDto.toListingPlace(): ListingPlace {
    return ListingPlace(
        id = id,
        label = label.orEmpty(),
        monthlyRentTnd = monthlyRentMillimes.millimesToTnd(),
        chargesTnd = chargesMillimes.millimesToTnd(),
        estimationsTnd = estimationsMillimes.millimesToTnd(),
        realMonthlyCostTnd = realMonthlyCostMillimes.millimesToTnd()
    )
}
