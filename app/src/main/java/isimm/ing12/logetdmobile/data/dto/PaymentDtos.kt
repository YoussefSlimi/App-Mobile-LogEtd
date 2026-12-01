package isimm.ing12.logetdmobile.data.dto

import kotlinx.serialization.Serializable

/** `PaymentResponse`. */
@Serializable
data class PaymentDto(
    val id: Long = 0,
    val bookingId: Long? = null,
    val tenantId: Long? = null,
    val paymentType: String? = null,
    val paymentMethod: String? = null,
    val amountMillimes: Long = 0,
    val status: String? = null,
    val tenantDeclared: Boolean = false,
    val ownerConfirmed: Boolean = false,
    val declaredAt: String? = null,
    val confirmedAt: String? = null,
    val proofPath: String? = null
)

/** Paged envelope of `GET /api/v1/payments/booking/{bookingId}`. */
@Serializable
data class PaymentPageDto(
    val content: List<PaymentDto> = emptyList(),
    val page: Int = 0,
    val size: Int = 0,
    val totalElements: Long = 0,
    val totalPages: Int = 0
)
