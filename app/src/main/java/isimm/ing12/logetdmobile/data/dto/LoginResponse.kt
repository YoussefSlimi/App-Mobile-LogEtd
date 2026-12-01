package isimm.ing12.logetdmobile.data.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for authentication login response.
 *
 * Mirrors backend `TokenResponse`:
 * `{ accessToken, refreshToken, tokenType, expiresIn, user }`.
 */
@Serializable
data class LoginResponse(
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val tokenType: String? = null,
    val expiresIn: Long = 0,
    val user: UserDto? = null
)
