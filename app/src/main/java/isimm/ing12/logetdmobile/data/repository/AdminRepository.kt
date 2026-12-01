package isimm.ing12.logetdmobile.data.repository

import isimm.ing12.logetdmobile.data.dto.AdminActionRequest
import isimm.ing12.logetdmobile.data.dto.AdminDecisionRequest
import isimm.ing12.logetdmobile.data.dto.AdminListingDto
import isimm.ing12.logetdmobile.data.dto.AdminQueueDto
import isimm.ing12.logetdmobile.data.dto.LatePaymentDto
import isimm.ing12.logetdmobile.data.dto.AuditPageDto
import isimm.ing12.logetdmobile.data.dto.ReportDto
import isimm.ing12.logetdmobile.data.remote.AdminApiService
import isimm.ing12.logetdmobile.data.remote.ApiClient
import isimm.ing12.logetdmobile.data.remote.ApiConstants
import isimm.ing12.logetdmobile.data.remote.ApiErrorParser

class AdminRepository {
    private val api = ApiClient.createService<AdminApiService>()

    suspend fun queue(): Result<AdminQueueDto> = call("Impossible de charger la file") { api.queue() }

    suspend fun validateListing(id: Long): Result<AdminListingDto> = call("Impossible de valider") { api.validateListing(id) }

    suspend fun refuseListing(id: Long, reason: String): Result<AdminListingDto> =
        call("Impossible de refuser") { api.refuseListing(id, AdminDecisionRequest(reason)) }

    suspend fun resolveReport(id: Long, reason: String): Result<ReportDto> =
        call("Impossible de résoudre") { api.resolveReport(id, AdminActionRequest(reason)) }

    suspend fun dismissReport(id: Long, reason: String): Result<ReportDto> =
        call("Impossible de rejeter") { api.dismissReport(id, AdminActionRequest(reason)) }

    suspend fun archivePayment(id: Long, reason: String): Result<isimm.ing12.logetdmobile.data.dto.LatePaymentDto> =
        call("Impossible d'archiver") { api.archivePayment(id, AdminActionRequest(reason)) }

    suspend fun closePayment(id: Long, reason: String): Result<isimm.ing12.logetdmobile.data.dto.LatePaymentDto> =
        call("Impossible de clôturer") { api.closePayment(id, AdminActionRequest(reason)) }

    suspend fun audit(page: Int = 0, size: Int = 20): Result<AuditPageDto> =
        call("Impossible de charger l'audit") { api.audit(page, size) }

    private suspend fun <T> call(fallback: String, block: suspend () -> retrofit2.Response<T>): Result<T> {
        return try {
            val response = block()
            val body = response.body()
            if (response.isSuccessful && body != null) Result.success(body)
            else Result.failure(Exception(ApiErrorParser.message(response.errorBody()?.string(), "$fallback (${response.code()}).")))
        } catch (e: Exception) {
            Result.failure(Exception("Impossible de joindre le serveur (${ApiConstants.BASE_URL}).", e))
        }
    }
}
