package isimm.ing12.logetdmobile.data.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for authentication register request.
 *
 * Mirrors the backend contract: `POST /api/v1/auth/register`
 * expects `{ phone, email, password, fullName, role }`.
 */
@Serializable
data class RegisterRequest(
    val phone: String,
    val email: String,
    val password: String,
    val fullName: String,
    val role: String = "TENANT"
)
