package isimm.ing12.logetdmobile.data.repository

import isimm.ing12.logetdmobile.data.dto.MessageDto
import isimm.ing12.logetdmobile.data.dto.MessagePageDto
import isimm.ing12.logetdmobile.data.dto.SendMessageRequest
import isimm.ing12.logetdmobile.data.remote.ApiClient
import isimm.ing12.logetdmobile.data.remote.ApiConstants
import isimm.ing12.logetdmobile.data.remote.ApiErrorParser
import isimm.ing12.logetdmobile.data.remote.MessagingApiService

class MessagingRepository {
    private val api = ApiClient.createService<MessagingApiService>()

    suspend fun listMessages(bookingId: Long, page: Int = 0, size: Int = 50): Result<MessagePageDto> {
        return try {
            val response = api.byBooking(bookingId, page, size.coerceIn(1, 50))
            val body = response.body()
            if (response.isSuccessful && body != null) Result.success(body)
            else Result.failure(Exception(ApiErrorParser.message(response.errorBody()?.string(), "Impossible de charger les messages (${response.code()}).")))
        } catch (e: Exception) {
            Result.failure(Exception("Impossible de joindre le serveur (${ApiConstants.BASE_URL}).", e))
        }
    }

    suspend fun sendMessage(bookingId: Long, content: String): Result<MessageDto> {
        return try {
            val response = api.send(SendMessageRequest(bookingId = bookingId, content = content))
            val body = response.body()
            if (response.isSuccessful && body != null) Result.success(body)
            else Result.failure(Exception(ApiErrorParser.message(response.errorBody()?.string(), "Impossible d'envoyer le message (${response.code()}).")))
        } catch (e: Exception) {
            Result.failure(Exception("Impossible de joindre le serveur (${ApiConstants.BASE_URL}).", e))
        }
    }
}
