package isimm.ing12.logetdmobile.data.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for authentication register response.
 *
 * Mirrors backend `UserResponse`: `POST /api/v1/auth/register` returns
 * `201 Created` with `{ id, phone, email, fullName, role, status }`.
 * It does not contain a token, so the app logs in after registration.
 */
@Serializable
data class RegisterResponse(
    val id: Long? = null,
    val phone: String? = null,
    val email: String? = null,
    val fullName: String? = null,
    val role: String? = null,
    val status: String? = null
)
