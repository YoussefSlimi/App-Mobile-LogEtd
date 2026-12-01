package isimm.ing12.logetdmobile.data.dto

import kotlinx.serialization.Serializable

@Serializable
data class AdminListingDto(
    val id: Long = 0,
    val title: String = "",
    val city: String? = null,
    val district: String? = null,
    val exactAddress: String? = null,
    val ownerId: Long? = null,
    val status: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
)

@Serializable
data class AdminQueueDto(
    val pendingListings: List<AdminListingDto> = emptyList(),
    val openReports: List<ReportDto> = emptyList(),
    val latePayments: List<LatePaymentDto> = emptyList()
)

@Serializable
data class LatePaymentDto(
    val id: Long = 0,
    val bookingId: Long? = null,
    val paymentType: String? = null,
    val amountMillimes: Long = 0,
    val status: String? = null,
    val declaredAt: String? = null
)

@Serializable
data class AdminDecisionRequest(val reason: String)

@Serializable
data class AdminActionRequest(val reason: String)

@Serializable
data class AuditLogDto(
    val id: Long = 0,
    val actorId: Long? = null,
    val action: String? = null,
    val targetType: String? = null,
    val targetId: Long? = null,
    val details: String? = null,
    val createdAt: String? = null
)

@Serializable
data class AuditPageDto(
    val content: List<AuditLogDto> = emptyList(),
    val page: Int = 0,
    val size: Int = 0,
    val totalElements: Long = 0,
    val totalPages: Int = 0
)
