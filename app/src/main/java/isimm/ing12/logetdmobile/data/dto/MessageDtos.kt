package isimm.ing12.logetdmobile.data.dto

import kotlinx.serialization.Serializable

/** `POST /api/v1/messages` body. */
@Serializable
data class SendMessageRequest(
    val bookingId: Long,
    val content: String
)

/** `MessageResponse`. */
@Serializable
data class MessageDto(
    val id: Long = 0,
    val bookingId: Long? = null,
    val senderId: Long? = null,
    val content: String = "",
    val sentAt: String? = null,
    val readAt: String? = null
)

/** Paged envelope of `GET /api/v1/messages/booking/{bookingId}`. */
@Serializable
data class MessagePageDto(
    val content: List<MessageDto> = emptyList(),
    val page: Int = 0,
    val size: Int = 0,
    val totalElements: Long = 0,
    val totalPages: Int = 0
)
