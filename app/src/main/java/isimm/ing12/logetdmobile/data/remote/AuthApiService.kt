package isimm.ing12.logetdmobile.data.remote

import isimm.ing12.logetdmobile.data.dto.LoginRequest
import isimm.ing12.logetdmobile.data.dto.LoginResponse
import isimm.ing12.logetdmobile.data.dto.RegisterRequest
import isimm.ing12.logetdmobile.data.dto.RegisterResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/**
 * Retrofit interface for authentication API endpoints.
 */
interface AuthApiService {

    @POST("api/v1/auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("api/v1/auth/register")
    suspend fun register(@Body request: RegisterRequest): Response<RegisterResponse>
}
