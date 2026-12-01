package isimm.ing12.logetdmobile.data.model

/**
 * Local mock dataset for student housing listings in Monastir.
 */
object MockData {
    val sampleAccommodations = listOf(
        AccommodationItem(
            id = 1,
            title = "Studio S+1 Lumineux proche ISIMM",
            type = "Studio",
            price = 380,
            location = "Monastir - Cité Ennasr (5 min ISIMM)",
            rating = 4.8,
            bedrooms = 1,
            isFurnished = true,
            wifiAvailable = true,
            description = "Charmant studio entièrement meublé avec climatiseur et connexion Wifi haut débit.",
            isFavorite = true
        ),
        AccommodationItem(
            id = 2,
            title = "Appartement S+2 Standing pour Étudiants",
            type = "Appartement",
            price = 600,
            location = "Monastir - Skanes",
            rating = 4.6,
            bedrooms = 2,
            isFurnished = true,
            wifiAvailable = true,
            description = "Grand S+2 idéal pour colocation de 2 ou 3 étudiants, cuisine équipée, proche commodités.",
            isFavorite = false
        ),
        AccommodationItem(
            id = 3,
            title = "Chambre individuelle dans villa équipée",
            type = "Chambre",
            price = 250,
            location = "Monastir - Centre Ville",
            rating = 4.5,
            bedrooms = 1,
            isFurnished = true,
            wifiAvailable = true,
            description = "Chambre privée meublée avec bureau, accès libre au salon et à la cuisine commune.",
            isFavorite = false
        ),
        AccommodationItem(
            id = 4,
            title = "Studio moderne meublé avec Balcon",
            type = "Studio",
            price = 420,
            location = "Monastir - Cité Agba",
            rating = 4.9,
            bedrooms = 1,
            isFurnished = true,
            wifiAvailable = true,
            description = "Studio moderne, récemment rénové, parfait pour étudiant ou chercheur.",
            isFavorite = true
        ),
        AccommodationItem(
            id = 5,
            title = "Colocation S+3 spacieuse avec terrasse",
            type = "Colocation",
            price = 220,
            location = "Monastir - Skanes Plage",
            rating = 4.7,
            bedrooms = 3,
            isFurnished = true,
            wifiAvailable = true,
            description = "Chambre en colocation dans un bel appartement face à la mer avec vue panoramique.",
            isFavorite = false
        )
    )
}
