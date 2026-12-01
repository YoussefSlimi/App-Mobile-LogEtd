package isimm.ing12.logetdmobile.data.model

/**
 * Domain model representing an accommodation owned by an OWNER user.
 */
data class OwnerAccommodationItem(
    val id: Long,
    val title: String,
    val type: String,
    val price: Int,
    val location: String,
    val isActive: Boolean,
    val totalVisits: Int,
    val totalBookings: Int
)

/**
 * Domain model representing an incoming tenant request received by an OWNER.
 */
data class OwnerRequestItem(
    val id: Long,
    val tenantName: String,
    val tenantEmail: String,
    val requestType: RequestType,
    val accommodationTitle: String,
    val requestedDate: String,
    val details: String,
    val status: String = "En attente"
)

/**
 * Mock data for the Owner Dashboard.
 */
object MockOwnerData {
    val sampleOwnerAccommodations = listOf(
        OwnerAccommodationItem(
            id = 1,
            title = "Studio S+1 Lumineux proche ISIMM",
            type = "Studio",
            price = 380,
            location = "Monastir - Cité Ennasr",
            isActive = true,
            totalVisits = 3,
            totalBookings = 1
        ),
        OwnerAccommodationItem(
            id = 2,
            title = "Appartement S+2 Standing pour Étudiants",
            type = "Appartement",
            price = 600,
            location = "Monastir - Skanes",
            isActive = true,
            totalVisits = 1,
            totalBookings = 0
        ),
        OwnerAccommodationItem(
            id = 3,
            title = "Chambre individuelle dans villa équipée",
            type = "Chambre",
            price = 250,
            location = "Monastir - Centre Ville",
            isActive = false,
            totalVisits = 0,
            totalBookings = 0
        )
    )

    val sampleOwnerRequests = listOf(
        OwnerRequestItem(
            id = 101,
            tenantName = "Sami Ben Salah",
            tenantEmail = "sami.bensalah@isimm.tn",
            requestType = RequestType.VISIT,
            accommodationTitle = "Studio S+1 Lumineux proche ISIMM",
            requestedDate = "2026-03-22",
            details = "Créneau : 14:00 - 16:00"
        ),
        OwnerRequestItem(
            id = 102,
            tenantName = "Yasmine Triki",
            tenantEmail = "yasmine.triki@isimm.tn",
            requestType = RequestType.BOOKING,
            accommodationTitle = "Studio S+1 Lumineux proche ISIMM",
            requestedDate = "2026-09-01",
            details = "Durée : 10 mois (Année universitaire)"
        ),
        OwnerRequestItem(
            id = 103,
            tenantName = "Ahmed Mansour",
            tenantEmail = "ahmed.mansour@isimm.tn",
            requestType = RequestType.VISIT,
            accommodationTitle = "Appartement S+2 Standing",
            requestedDate = "2026-03-24",
            details = "Créneau : 10:00 - 12:00"
        )
    )
}
