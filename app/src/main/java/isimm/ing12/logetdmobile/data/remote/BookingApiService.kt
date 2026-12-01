package isimm.ing12.logetdmobile.data.remote

import isimm.ing12.logetdmobile.data.dto.BookingDto
import isimm.ing12.logetdmobile.data.dto.BookingPageDto
import isimm.ing12.logetdmobile.data.dto.CreateBookingRequest
import isimm.ing12.logetdmobile.data.dto.CreateVisitRequest
import isimm.ing12.logetdmobile.data.dto.VisitDto
import isimm.ing12.logetdmobile.data.dto.VisitPageDto
import isimm.ing12.logetdmobile.data.dto.VisitProofRequestDto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit interface for visits and bookings (`/api/v1/visits`, `/api/v1/bookings`).
 *
 * All routes require a Bearer token; [AuthInterceptor] adds it automatically.
 */
interface BookingApiService {

    @GET("api/v1/visits")
    suspend fun listVisits(
        @Query("page") page: Int,
        @Query("size") size: Int
    ): Response<VisitPageDto>

    @POST("api/v1/visits")
    suspend fun requestVisit(@Body body: CreateVisitRequest): Response<VisitDto>

    @POST("api/v1/visits/{id}/confirm")
    suspend fun confirmVisit(@Path("id") id: Long): Response<VisitDto>

    @POST("api/v1/visits/{id}/proof")
    suspend fun submitVisitProof(
        @Path("id") id: Long,
        @Body body: VisitProofRequestDto
    ): Response<VisitDto>

    @GET("api/v1/bookings")
    suspend fun listBookings(
        @Query("page") page: Int,
        @Query("size") size: Int
    ): Response<BookingPageDto>

    @POST("api/v1/bookings")
    suspend fun requestBooking(@Body body: CreateBookingRequest): Response<BookingDto>

    @POST("api/v1/bookings/{id}/accept")
    suspend fun acceptBooking(@Path("id") id: Long): Response<BookingDto>

    @POST("api/v1/bookings/{id}/deposit-pending")
    suspend fun markDepositPending(@Path("id") id: Long): Response<BookingDto>

    @POST("api/v1/bookings/{id}/confirm")
    suspend fun confirmBookingDeposit(@Path("id") id: Long): Response<BookingDto>
}
