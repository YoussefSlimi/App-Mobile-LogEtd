package isimm.ing12.logetdmobile.data.repository

import isimm.ing12.logetdmobile.data.dto.LoginRequest
import isimm.ing12.logetdmobile.data.dto.LoginResponse
import isimm.ing12.logetdmobile.data.dto.RegisterRequest
import isimm.ing12.logetdmobile.data.dto.RegisterResponse
import isimm.ing12.logetdmobile.data.remote.ApiClient
import isimm.ing12.logetdmobile.data.remote.ApiConstants
import isimm.ing12.logetdmobile.data.remote.ApiErrorParser
import isimm.ing12.logetdmobile.data.remote.AuthApiService

/**
 * Repository responsible for authentication data operations.
 */
class AuthRepository(
    private val apiService: AuthApiService = ApiClient.createService<AuthApiService>()
) {

    /**
     * Authenticates user with the given identifier (email or phone) and password.
     */
    suspend fun login(identifier: String, password: String): Result<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(identifier = identifier, password = password))
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(
                    Exception(
                        ApiErrorParser.message(
                            response.errorBody()?.string(),
                            "Échec de connexion (${response.code()})."
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Impossible de joindre le serveur (${ApiConstants.BASE_URL}). Vérifiez que le backend est démarré et l'URL configurée.", e))
        }
    }

    /**
     * Registers a new user account.
     *
     * The backend returns the created user (no token), so the caller must log in afterwards.
     */
    suspend fun register(
        phone: String,
        email: String,
        password: String,
        fullName: String,
        role: String = "TENANT"
    ): Result<RegisterResponse> {
        return try {
            val request = RegisterRequest(
                phone = phone.trim(),
                email = email.trim(),
                password = password,
                fullName = fullName.trim(),
                role = role
            )
            val response = apiService.register(request)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(
                    Exception(
                        ApiErrorParser.message(
                            response.errorBody()?.string(),
                            "Échec de l'inscription (${response.code()})."
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(Exception("Impossible de joindre le serveur (${ApiConstants.BASE_URL}). Vérifiez que le backend est démarré et l'URL configurée.", e))
        }
    }
}
