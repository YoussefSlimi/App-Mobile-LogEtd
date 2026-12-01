package isimm.ing12.logetdmobile.data.remote

import isimm.ing12.logetdmobile.data.dto.CreateListingRequest
import isimm.ing12.logetdmobile.data.dto.CreatePlaceRequest
import isimm.ing12.logetdmobile.data.dto.ListingDetailDto
import isimm.ing12.logetdmobile.data.dto.ListingSearchResponseDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit interface for the public listing endpoints and owner write endpoints.
 *
 * All parameters are explicit (no Kotlin default arguments) so Retrofit can
 * generate the request correctly. Pass `null` to omit a query parameter.
 */
interface ListingApiService {

    @GET("api/v1/listings")
    suspend fun search(
        @Query("city") city: String?,
        @Query("district") district: String?,
        @Query("budgetMin") budgetMin: Long?,
        @Query("budgetMax") budgetMax: Long?,
        @Query("genderRule") genderRule: String?,
        @Query("furnished") furnished: Boolean?,
        @Query("chargesIncluded") chargesIncluded: Boolean?,
        @Query("internetIncluded") internetIncluded: Boolean?,
        @Query("page") page: Int,
        @Query("size") size: Int
    ): Response<ListingSearchResponseDto>

    @GET("api/v1/listings/{id}")
    suspend fun getById(@Path("id") id: Long): Response<ListingDetailDto>

    @POST("api/v1/listings")
    suspend fun createListing(@Body body: CreateListingRequest): Response<ListingDetailDto>

    @Multipart
    @POST("api/v1/listings/{id}/photos")
    suspend fun uploadPhotos(
        @Path("id") id: Long,
        @Part files: List<MultipartBody.Part>,
        @Part("exterior") exterior: List<RequestBody>?
    ): Response<ListingDetailDto>

    @POST("api/v1/listings/{id}/places")
    suspend fun addPlace(
        @Path("id") id: Long,
        @Body body: CreatePlaceRequest
    ): Response<ListingDetailDto>
}
