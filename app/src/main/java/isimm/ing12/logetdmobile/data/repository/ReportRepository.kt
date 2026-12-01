package isimm.ing12.logetdmobile.data.repository

import isimm.ing12.logetdmobile.data.dto.CreateReportRequest
import isimm.ing12.logetdmobile.data.dto.ReportDto
import isimm.ing12.logetdmobile.data.remote.ApiClient
import isimm.ing12.logetdmobile.data.remote.ApiConstants
import isimm.ing12.logetdmobile.data.remote.ApiErrorParser
import isimm.ing12.logetdmobile.data.remote.ReportApiService

class ReportRepository {
    private val api = ApiClient.createService<ReportApiService>()

    suspend fun createReport(listingId: Long, reason: String, details: String?): Result<ReportDto> {
        return try {
            val response = api.createReport(
                CreateReportRequest(listingId = listingId, reason = reason, details = details)
            )
            val body = response.body()
            if (response.isSuccessful && body != null) {
                Result.success(body)
            } else {
                Result.failure(
                    Exception(
                        ApiErrorParser.message(
                            response.errorBody()?.string(),
                            "Impossible d'envoyer le signalement (${response.code()})."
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
