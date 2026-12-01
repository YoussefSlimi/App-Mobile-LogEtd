package isimm.ing12.logetdmobile.data.remote

import isimm.ing12.logetdmobile.data.dto.PaymentDto
import isimm.ing12.logetdmobile.data.dto.PaymentPageDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path
import retrofit2.http.Query

interface PaymentApiService {
    @Multipart
    @POST("api/v1/payments")
    suspend fun declare(
        @Query("bookingId") bookingId: Long,
        @Query("paymentType") paymentType: String,
        @Query("paymentMethod") paymentMethod: String,
        @Query("amountMillimes") amountMillimes: Long,
        @Part proof: MultipartBody.Part,
        @Header("Idempotency-Key") idempotencyKey: String? = null
    ): Response<PaymentDto>

    @POST("api/v1/payments/{id}/confirm")
    suspend fun confirm(
        @Path("id") id: Long,
        @Header("Idempotency-Key") idempotencyKey: String? = null
    ): Response<PaymentDto>

    @GET("api/v1/payments/booking/{bookingId}")
    suspend fun byBooking(
        @Path("bookingId") bookingId: Long,
        @Query("page") page: Int,
        @Query("size") size: Int
    ): Response<PaymentPageDto>
}
