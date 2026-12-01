package isimm.ing12.logetdmobile.data.model

/**
 * Types of user requests for student accommodations.
 */
enum class RequestType {
    VISIT,
    BOOKING
}

/**
 * Data model for temporary in-memory visit and booking requests.
 */
data class UserRequestItem(
    val id: Long,
    val type: RequestType,
    val accommodationId: Long,
    val accommodationTitle: String,
    val accommodationLocation: String,
    val price: Int,
    val date: String,
    val timeSlotOrDuration: String,
    val message: String? = null,
    val status: String = "En attente de confirmation"
)
