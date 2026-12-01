package isimm.ing12.logetdmobile.data.repository

import isimm.ing12.logetdmobile.data.dto.BookingDto
import isimm.ing12.logetdmobile.data.dto.BookingPageDto
import isimm.ing12.logetdmobile.data.dto.CreateBookingRequest
import isimm.ing12.logetdmobile.data.dto.CreateVisitRequest
import isimm.ing12.logetdmobile.data.dto.VisitDto
import isimm.ing12.logetdmobile.data.dto.VisitPageDto
import isimm.ing12.logetdmobile.data.dto.VisitProofRequestDto
import isimm.ing12.logetdmobile.data.remote.ApiClient
import isimm.ing12.logetdmobile.data.remote.ApiConstants
import isimm.ing12.logetdmobile.data.remote.ApiErrorParser
import isimm.ing12.logetdmobile.data.remote.BookingApiService
import retrofit2.Response

/**
 * Repository for visits and bookings.
 *
 * All calls require an authenticated session; the backend scopes results by role
 * (TENANT sees their own requests, OWNER sees requests for their listings).
 */
class BookingRepository(
    private val apiService: BookingApiService = ApiClient.createService<BookingApiService>()
) {

    suspend fun listVisits(page: Int = 0, size: Int = 50): Result<VisitPageDto> =
        call("Impossible de charger vos visites") { apiService.listVisits(page, size.coerceIn(1, 50)) }

    suspend fun requestVisit(listingId: Long, scheduledAt: String): Result<VisitDto> =
        call("Impossible d'envoyer la demande de visite") {
            apiService.requestVisit(CreateVisitRequest(listingId = listingId, scheduledAt = scheduledAt))
        }

    suspend fun confirmVisit(id: Long): Result<VisitDto> =
        call("Impossible de confirmer cette visite") { apiService.confirmVisit(id) }

    suspend fun submitVisitProof(
        id: Long,
        proofCode: String,
        latitude: Double? = null,
        longitude: Double? = null
    ): Result<VisitDto> = call("Code de preuve refusé") {
        apiService.submitVisitProof(
            id,
            VisitProofRequestDto(proofCode = proofCode, latitude = latitude, longitude = longitude)
        )
    }

    suspend fun listBookings(page: Int = 0, size: Int = 50): Result<BookingPageDto> =
        call("Impossible de charger vos réservations") { apiService.listBookings(page, size.coerceIn(1, 50)) }

    suspend fun requestBooking(
        placeId: Long,
        startDate: String,
        endDate: String,
        depositMillimes: Long? = null
    ): Result<BookingDto> = call("Impossible d'envoyer la réservation") {
        apiService.requestBooking(
            CreateBookingRequest(
                placeId = placeId,
                startDate = startDate,
                endDate = endDate,
                depositMillimes = depositMillimes
            )
        )
    }

    suspend fun acceptBooking(id: Long): Result<BookingDto> =
        call("Impossible d'accepter cette réservation") { apiService.acceptBooking(id) }

    suspend fun markDepositPending(id: Long): Result<BookingDto> =
        call("Impossible de passer cette réservation en attente d'acompte") {
            apiService.markDepositPending(id)
        }

    suspend fun confirmBookingDeposit(id: Long): Result<BookingDto> =
        call("Impossible de confirmer cette réservation") { apiService.confirmBookingDeposit(id) }

    /**
     * Runs the call and converts HTTP/network failures into readable messages.
     * The backend error body `{ code, message, details, timestamp }` is parsed when present.
     */
    private suspend fun <T> call(fallback: String, block: suspend () -> Response<T>): Result<T> {
        return try {
            val response = block()
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(
                    Exception(
                        ApiErrorParser.message(
                            response.errorBody()?.string(),
                            "$fallback (${response.code()})."
                        )
                    )
                )
            }
        } catch (e: Exception) {
            Result.failure(
                Exception(
                    "Impossible de joindre le serveur (${ApiConstants.BASE_URL}). Vérifiez que le backend est démarré.",
                    e
                )
            )
        }
    }
}
