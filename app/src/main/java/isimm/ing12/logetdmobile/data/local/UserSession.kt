package isimm.ing12.logetdmobile.data.local

/**
 * Data class representing local authenticated user session.
 */
data class UserSession(
    val userId: Long? = null,
    val email: String? = null,
    val phone: String? = null,
    val fullName: String? = null,
    val role: String? = null,
    val accessToken: String? = null,
    val refreshToken: String? = null,
    val isLoggedIn: Boolean = false
) {
    /**
     * Helper to retrieve effective owner ID from session (userId -> email -> "owner_default").
     */
    fun getEffectiveOwnerId(): String {
        return userId?.toString() ?: email?.ifBlank { null } ?: "owner_default"
    }
}
