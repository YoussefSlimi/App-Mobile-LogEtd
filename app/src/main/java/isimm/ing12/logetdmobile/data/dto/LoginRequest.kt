package isimm.ing12.logetdmobile.data.dto

import kotlinx.serialization.Serializable

/**
 * Data Transfer Object for authentication login request.
 */
@Serializable
data class LoginRequest(
    val identifier: String,
    val password: String
)
