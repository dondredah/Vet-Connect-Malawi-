package com.example.animalcaremalawi.data.api

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface TumaSendApiService {
    
    @POST("api/v1/send/sms")
    suspend fun sendSms(
        @Header("x-api-key") apiKey: String,
        @Body request: SmsRequest
    ): Response<SmsResponse>
    
    @POST("api/v1/otp/send")
    suspend fun sendOtp(
        @Header("x-api-key") apiKey: String,
        @Body request: OtpRequest
    ): Response<OtpResponse>
    
    @POST("api/v1/otp/verify")
    suspend fun verifyOtp(
        @Header("x-api-key") apiKey: String,
        @Body request: OtpVerifyRequest
    ): Response<OtpVerifyResponse>
}

data class SmsRequest(
    val from: String,
    val recipients: List<String>,
    val message: String
)

data class SmsResponse(
    val batch_id: String,
    val success: Boolean,
    val total_recipients: Int,
    val queued: Int,
    val invalid_recipients: List<String>,
    val credits_used: Int,
    val credits_remaining: Int,
    val environment: String
)

data class OtpRequest(
    val recipient: String,
    val channel: String = "sms",
    val expiry_seconds: Int = 300,
    val length: Int = 6
)

data class OtpResponse(
    val otp_id: String,
    val channel: String,
    val expires_at: String
)

data class OtpVerifyRequest(
    val otp_id: String,
    val code: String
)

data class OtpVerifyResponse(
    val success: Boolean,
    val message: String
)
