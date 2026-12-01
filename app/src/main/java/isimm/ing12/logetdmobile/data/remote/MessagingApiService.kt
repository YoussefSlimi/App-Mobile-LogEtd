package isimm.ing12.logetdmobile.data.remote

import isimm.ing12.logetdmobile.data.dto.MessageDto
import isimm.ing12.logetdmobile.data.dto.MessagePageDto
import isimm.ing12.logetdmobile.data.dto.SendMessageRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MessagingApiService {
    @POST("api/v1/messages")
    suspend fun send(@Body body: SendMessageRequest): Response<MessageDto>

    @GET("api/v1/messages/booking/{bookingId}")
    suspend fun byBooking(
        @Path("bookingId") bookingId: Long,
        @Query("page") page: Int,
        @Query("size") size: Int
    ): Response<MessagePageDto>
}
