package isimm.ing12.logetdmobile.data.remote

import isimm.ing12.logetdmobile.data.dto.FavoriteDto
import isimm.ing12.logetdmobile.data.dto.FavoriteIdRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/**
 * Account endpoints under `/api/v1/me/...`.
 */
interface AccountApiService {

    @GET("api/v1/me/favorites")
    suspend fun listFavorites(): Response<List<FavoriteDto>>

    @POST("api/v1/me/favorites")
    suspend fun addFavorite(@Body body: FavoriteIdRequest): Response<FavoriteDto>

    @DELETE("api/v1/me/favorites/{listingId}")
    suspend fun removeFavorite(@Path("listingId") listingId: Long): Response<Unit>
}
