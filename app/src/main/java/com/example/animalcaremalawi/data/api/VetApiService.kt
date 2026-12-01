package com.example.animalcaremalawi.data.api

import com.example.animalcaremalawi.data.models.*
import retrofit2.Response
import retrofit2.http.*

interface VetApiService {
    
    @GET("services.php")
    suspend fun getServices(): Response<List<Service>>
    
    @GET("services.php")
    suspend fun getService(@Query("id") id: Int): Response<Service>
    
    @POST("services.php")
    suspend fun createService(@Body service: Service): Response<ApiResponse<Service>>
    
    @GET("appointments.php")
    suspend fun getAppointments(): Response<List<Appointment>>
    
    @GET("appointments.php")
    suspend fun getAppointmentsByUser(@Query("user_id") userId: Int): Response<List<Appointment>>
    
    @GET("appointments.php")
    suspend fun getAppointment(@Query("id") id: Int): Response<Appointment>
    
    @POST("appointments.php")
    suspend fun createAppointment(@Body appointment: Appointment): Response<ApiResponse<Appointment>>
    
    @PUT("appointments.php")
    suspend fun updateAppointment(@Body appointment: Appointment): Response<ApiResponse<Appointment>>
    
    @DELETE("appointments.php")
    suspend fun deleteAppointment(@Query("id") id: Int): Response<ApiResponse<Unit>>
    
    @GET("payments.php")
    suspend fun getPayment(@Query("id") id: Int): Response<Payment>
    
    @GET("payments.php")
    suspend fun getPaymentByAppointment(@Query("appointment_id") appointmentId: Int): Response<Payment>
    
    @POST("payments.php")
    suspend fun processPayment(@Body payment: Payment): Response<PaymentResponse>
    
    @PUT("payments.php")
    suspend fun updatePayment(@Body payment: Payment): Response<ApiResponse<Payment>>
    
    @POST("users.php")
    suspend fun registerUser(@Body user: User): Response<ApiResponse<User>>
    
    @PUT("users.php")
    suspend fun updateUser(@Body user: User): Response<ApiResponse<User>>
    
    @POST("auth.php")
    suspend fun login(@Body loginRequest: LoginRequest): Response<AuthResponse>

    @POST("auth.php")
    suspend fun sendOtpApi(@Body request: OtpSendRequest): Response<OtpSendResponse>

    @POST("auth.php")
    suspend fun verifyOtpApi(@Body request: VetOtpVerifyRequest): Response<AuthResponse>
    
    @GET("reports.php")
    suspend fun getReport(@Query("appointment_id") appointmentId: Int): Response<Report>
    
    @GET("reports.php")
    suspend fun getReportById(@Query("id") id: Int): Response<Report>
    
    @POST("reports.php")
    suspend fun generateReport(@Body report: Report): Response<ApiResponse<Report>>
    
    // Admin endpoints
    @GET("admin/bookings.php")
    suspend fun getAllBookings(): Response<List<Appointment>>
    
    @POST("admin/bookings.php")
    @FormUrlEncoded
    suspend fun approveBooking(
        @Field("action") action: String = "approve",
        @Field("id") id: Int
    ): Response<Appointment>
    
    @POST("admin/bookings.php")
    @FormUrlEncoded
    suspend fun rejectBooking(
        @Field("action") action: String = "reject",
        @Field("id") id: Int,
        @Field("reason") reason: String
    ): Response<Appointment>
    
    @POST("admin/bookings.php")
    @FormUrlEncoded
    suspend fun completeBooking(
        @Field("action") action: String = "complete",
        @Field("id") id: Int
    ): Response<Appointment>
    
    @GET("admin/users.php")
    suspend fun getAllUsers(): Response<List<User>>
    
    @GET("admin/stats.php")
    suspend fun getDashboardStats(): Response<DashboardStats>
}

data class LoginRequest(
    val action: String = "login",
    val email: String,
    val password: String
)

data class RegisterRequest(
    val action: String = "register",
    val full_name: String,
    val email: String,
    val phone: String,
    val password: String
)

data class OtpSendRequest(
    val action: String = "send_otp",
    val recipient: String,
    val length: Int = 6
)

data class VetOtpVerifyRequest(
    val action: String = "verify_otp",
    val recipient: String,
    val otp_id: String,
    val code: String
)
