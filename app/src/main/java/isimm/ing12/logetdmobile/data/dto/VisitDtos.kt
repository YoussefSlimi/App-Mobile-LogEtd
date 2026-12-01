package isimm.ing12.logetdmobile.data.dto

import kotlinx.serialization.Serializable

/**
 * `POST /api/v1/visits` body. `scheduledAt` is an ISO-8601 instant.
 */
@Serializable
data class CreateVisitRequest(
    val listingId: Long,
    val scheduledAt: String
)

/** `VisitResponse` returned by all visit endpoints. */
@Serializable
data class VisitDto(
    val id: Long = 0,
    val listingId: Long? = null,
    val tenantId: Long? = null,
    val ownerId: Long? = null,
    val scheduledAt: String? = null,
    val status: String? = null,
    val provenAt: String? = null,
    val proofCode: String? = null
)

/** Paged envelope of `GET /api/v1/visits`. */
@Serializable
data class VisitPageDto(
    val content: List<VisitDto> = emptyList(),
    val page: Int = 0,
    val size: Int = 0,
    val totalElements: Long = 0,
    val totalPages: Int = 0
)

/** `POST /api/v1/visits/{id}/proof` body. */
@Serializable
data class VisitProofRequestDto(
    val proofCode: String,
    val latitude: Double? = null,
    val longitude: Double? = null
)
