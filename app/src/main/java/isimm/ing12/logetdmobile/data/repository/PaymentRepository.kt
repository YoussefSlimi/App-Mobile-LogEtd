package isimm.ing12.logetdmobile.data.repository

import isimm.ing12.logetdmobile.data.dto.PaymentDto
import isimm.ing12.logetdmobile.data.dto.PaymentPageDto
import isimm.ing12.logetdmobile.data.remote.ApiClient
import isimm.ing12.logetdmobile.data.remote.ApiConstants
import isimm.ing12.logetdmobile.data.remote.ApiErrorParser
import isimm.ing12.logetdmobile.data.remote.PaymentApiService
import okhttp3.MultipartBody

class PaymentRepository {
    private val api = ApiClient.createService<PaymentApiService>()

    suspend fun listPayments(bookingId: Long, page: Int = 0, size: Int = 50): Result<PaymentPageDto> {
        return try {
            val response = api.byBooking(bookingId, page, size.coerceIn(1, 50))
            val body = response.body()
            if (response.isSuccessful && body != null) Result.success(body)
            else Result.failure(Exception(ApiErrorParser.message(response.errorBody()?.string(), "Impossible de charger les paiements (${response.code()}).")))
        } catch (e: Exception) {
            Result.failure(Exception("Impossible de joindre le serveur (${ApiConstants.BASE_URL}).", e))
        }
    }

    suspend fun declarePayment(
        bookingId: Long,
        paymentType: String,
        paymentMethod: String,
        amountMillimes: Long,
        proof: MultipartBody.Part
    ): Result<PaymentDto> {
        return try {
            val response = api.declare(bookingId, paymentType, paymentMethod, amountMillimes, proof)
            val body = response.body()
            if (response.isSuccessful && body != null) Result.success(body)
            else Result.failure(Exception(ApiErrorParser.message(response.errorBody()?.string(), "Impossible de déclarer le paiement (${response.code()}).")))
        } catch (e: Exception) {
            Result.failure(Exception("Impossible de joindre le serveur (${ApiConstants.BASE_URL}).", e))
        }
    }

    suspend fun confirmPayment(id: Long): Result<PaymentDto> {
        return try {
            val response = api.confirm(id)
            val body = response.body()
            if (response.isSuccessful && body != null) Result.success(body)
            else Result.failure(Exception(ApiErrorParser.message(response.errorBody()?.string(), "Impossible de confirmer le paiement (${response.code()}).")))
        } catch (e: Exception) {
            Result.failure(Exception("Impossible de joindre le serveur (${ApiConstants.BASE_URL}).", e))
        }
    }
}
