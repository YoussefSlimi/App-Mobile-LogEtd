package isimm.ing12.logetdmobile.data.remote

import isimm.ing12.logetdmobile.data.dto.AdminActionRequest
import isimm.ing12.logetdmobile.data.dto.AdminDecisionRequest
import isimm.ing12.logetdmobile.data.dto.AdminListingDto
import isimm.ing12.logetdmobile.data.dto.AdminQueueDto
import isimm.ing12.logetdmobile.data.dto.LatePaymentDto
import isimm.ing12.logetdmobile.data.dto.AuditPageDto
import isimm.ing12.logetdmobile.data.dto.ReportDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface AdminApiService {
    @GET("api/v1/admin/queue")
    suspend fun queue(): Response<AdminQueueDto>

    @POST("api/v1/admin/listings/{id}/validate")
    suspend fun validateListing(@Path("id") id: Long): Response<AdminListingDto>

    @POST("api/v1/admin/listings/{id}/refuse")
    suspend fun refuseListing(@Path("id") id: Long, @Body body: AdminDecisionRequest): Response<AdminListingDto>

    @POST("api/v1/admin/reports/{id}/resolve")
    suspend fun resolveReport(@Path("id") id: Long, @Body body: AdminActionRequest): Response<ReportDto>

    @POST("api/v1/admin/reports/{id}/dismiss")
    suspend fun dismissReport(@Path("id") id: Long, @Body body: AdminActionRequest): Response<ReportDto>

    @POST("api/v1/admin/payments/{id}/archive")
    suspend fun archivePayment(@Path("id") id: Long, @Body body: AdminActionRequest): Response<LatePaymentDto>

    @POST("api/v1/admin/payments/{id}/close")
    suspend fun closePayment(@Path("id") id: Long, @Body body: AdminActionRequest): Response<LatePaymentDto>

    @GET("api/v1/admin/audit")
    suspend fun audit(@Query("page") page: Int, @Query("size") size: Int): Response<AuditPageDto>
}
