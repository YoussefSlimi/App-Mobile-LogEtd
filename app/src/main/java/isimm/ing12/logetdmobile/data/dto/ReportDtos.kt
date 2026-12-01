package isimm.ing12.logetdmobile.data.dto

import kotlinx.serialization.Serializable

/** `POST /api/v1/reports` body. */
@Serializable
data class CreateReportRequest(
    val listingId: Long,
    val reason: String,
    val details: String? = null
)

/** `ReportResponse` returned by `/api/v1/reports`. */
@Serializable
data class ReportDto(
    val id: Long = 0,
    val listingId: Long? = null,
    val reporterId: Long? = null,
    val reason: String? = null,
    val details: String? = null,
    val status: String? = null,
    val createdAt: String? = null
)
