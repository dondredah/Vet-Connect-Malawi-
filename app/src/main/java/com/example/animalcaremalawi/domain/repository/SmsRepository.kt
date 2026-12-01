package com.example.animalcaremalawi.domain.repository

import com.example.animalcaremalawi.data.api.OtpRequest
import com.example.animalcaremalawi.data.api.OtpResponse
import com.example.animalcaremalawi.data.api.OtpVerifyRequest
import com.example.animalcaremalawi.data.api.OtpVerifyResponse
import com.example.animalcaremalawi.data.api.SmsRequest
import com.example.animalcaremalawi.data.api.SmsResponse

interface SmsRepository {
    suspend fun sendSms(
        from: String,
        recipients: List<String>,
        message: String
    ): Result<SmsResponse>

    suspend fun sendOtp(
        recipient: String,
        channel: String = "sms",
        expirySeconds: Int = 300,
        length: Int = 6
    ): Result<OtpResponse>

    suspend fun verifyOtp(
        otpId: String,
        code: String
    ): Result<OtpVerifyResponse>
}
