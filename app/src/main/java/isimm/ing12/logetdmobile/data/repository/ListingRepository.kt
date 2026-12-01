package isimm.ing12.logetdmobile.data.repository

import isimm.ing12.logetdmobile.data.dto.CreateListingRequest
import isimm.ing12.logetdmobile.data.dto.CreatePlaceRequest
import isimm.ing12.logetdmobile.data.dto.ListingDetailDto
import isimm.ing12.logetdmobile.data.dto.ListingSearchResponseDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import isimm.ing12.logetdmobile.data.remote.ApiClient
import isimm.ing12.logetdmobile.data.remote.ApiConstants
import isimm.ing12.logetdmobile.data.remote.ApiErrorParser
import isimm.ing12.logetdmobile.data.remote.ListingApiService

/**
 * Repository for the public listing endpoints under `/api/v1/listings`.
 *
 * These routes are public: the JWT interceptor only adds a Bearer header when
 * the user has a session, which the backend accepts but does not require.
 */
class ListingRepository(
    private val apiService: ListingApiService = ApiClient.createService<ListingApiService>()
) {

    suspend fun search(
        city: String? = null,
        district: String? = null,
        budgetMinTnd: Int? = null,
        budgetMaxTnd: Int? = null,
        genderRule: String? = null,
        furnished: Boolean? = null,
        chargesIncluded: Boolean? = null,
        internetIncluded: Boolean? = null,
        page: Int = 0,
        size: Int = 20
    ): Result<ListingSearchResponseDto> {
        return try {
            val response = apiService.search(
                city = city?.takeIf { it.isNotBlank() },
                district = district?.takeIf { it.isNotBlank() },
                budgetMin = budgetMinTnd?.toLong()?.times(1000L),
                budgetMax = budgetMaxTnd?.toLong()?.times(1000L),
                genderRule = genderRule,
                furnished = furnished,
                chargesIncluded = chargesIncluded,
                internetIncluded = internetIncluded,
                page = page,
                size = size.coerceIn(1, 50)
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(
                    Exception(
                        ApiErrorParser.message(
                            response.errorBody()?.string(),
                            "Impossible de charger les annonces (${response.code()})."
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    "Impossible de joindre le serveur (${ApiConstants.BASE_URL}). Vérifiez que le backend est démarré et l'URL configurée.",
                    e
                )
            )
        }
    }

    suspend fun createListing(request: CreateListingRequest): Result<ListingDetailDto> {
        return try {
            val response = apiService.createListing(request)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(
                    Exception(
                        ApiErrorParser.message(
                            response.errorBody()?.string(),
                            "Impossible de créer l'annonce (${response.code()})."
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    "Impossible de joindre le serveur (${ApiConstants.BASE_URL}). Vérifiez que le backend est démarré et l'URL configurée.",
                    e
                )
            )
        }
    }

    suspend fun uploadPhotos(
        listingId: Long,
        files: List<MultipartBody.Part>,
        exterior: List<RequestBody>? = null
    ): Result<ListingDetailDto> {
        return try {
            val response = apiService.uploadPhotos(listingId, files, exterior)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(
                    Exception(
                        ApiErrorParser.message(
                            response.errorBody()?.string(),
                            "Impossible d'ajouter les photos (${response.code()})."
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    "Impossible de joindre le serveur (${ApiConstants.BASE_URL}). Vérifiez que le backend est démarré et l'URL configurée.",
                    e
                )
            )
        }
    }

    suspend fun addPlace(listingId: Long, request: CreatePlaceRequest): Result<ListingDetailDto> {
        return try {
            val response = apiService.addPlace(listingId, request)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(
                    Exception(
                        ApiErrorParser.message(
                            response.errorBody()?.string(),
                            "Impossible d'ajouter la place (${response.code()})."
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    "Impossible de joindre le serveur (${ApiConstants.BASE_URL}). Vérifiez que le backend est démarré et l'URL configurée.",
                    e
                )
            )
        }
    }

    suspend fun getById(id: Long): Result<ListingDetailDto> {
        return try {
            val response = apiService.getById(id)
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(
                    Exception(
                        ApiErrorParser.message(
                            response.errorBody()?.string(),
                            "Annonce introuvable (${response.code()})."
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    "Impossible de joindre le serveur (${ApiConstants.BASE_URL}). Vérifiez que le backend est démarré et l'URL configurée.",
                    e
                )
            )
        }
    }
}
