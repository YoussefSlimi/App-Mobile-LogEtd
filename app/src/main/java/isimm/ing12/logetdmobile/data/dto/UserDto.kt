package isimm.ing12.logetdmobile.data.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object representing user information in authentication responses.
 *
 * Mirrors backend `UserResponse`: `{ id, phone, email, fullName, role, status }`.
 */
@Serializable
data class UserDto(
    val id: Long? = null,
    val phone: String? = null,
    val email: String? = null,
    val fullName: String? = null,
    val role: String? = null,
    val status: String? = null
)
