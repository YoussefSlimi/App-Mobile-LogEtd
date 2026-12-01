package isimm.ing12.logetdmobile.data.remote

import isimm.ing12.logetdmobile.data.dto.CreateReportRequest
import isimm.ing12.logetdmobile.data.dto.ReportDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

interface ReportApiService {
    @POST("api/v1/reports")
    suspend fun createReport(@Body body: CreateReportRequest): Response<ReportDto>
}
