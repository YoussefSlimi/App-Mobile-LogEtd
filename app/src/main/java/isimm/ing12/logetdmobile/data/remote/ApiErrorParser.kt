package isimm.ing12.logetdmobile.data.remote

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/**
 * Standard backend error body: `{ code, message, details, timestamp }`.
 */
@Serializable
data class ApiErrorResponse(
    val code: String? = null,
    val message: String? = null,
    val details: List<ApiErrorDetail> = emptyList(),
    val timestamp: String? = null
)

@Serializable
data class ApiErrorDetail(
    val field: String? = null,
    val issue: String? = null
)

/**
 * Extracts a readable message from a Spring Boot error response.
 * Never throws: an unparsable body falls back to the provided default.
 */
object ApiErrorParser {
    private val json = Json { ignoreUnknownKeys = true }

    fun message(errorBody: String?, fallback: String): String {
        if (errorBody.isNullOrBlank()) return fallback
        return try {
            val parsed = json.decodeFromString<ApiErrorResponse>(errorBody)
            val details = parsed.details
                .mapNotNull { it.issue }
                .filter { it.isNotBlank() }
                .joinToString(" ")
            when {
                !parsed.message.isNullOrBlank() && details.isNotBlank() -> "${parsed.message} $details"
                !parsed.message.isNullOrBlank() -> parsed.message
                else -> fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }
}
