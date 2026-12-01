package com.example.animalcaremalawi.data.repository

import com.example.animalcaremalawi.data.api.OtpRequest
import com.example.animalcaremalawi.data.api.OtpResponse
import com.example.animalcaremalawi.data.api.OtpVerifyRequest
import com.example.animalcaremalawi.data.api.OtpVerifyResponse
import com.example.animalcaremalawi.data.api.SmsRequest
import com.example.animalcaremalawi.data.api.SmsResponse
import com.example.animalcaremalawi.data.api.TumaSendApiService
import com.example.animalcaremalawi.domain.repository.SmsRepository

class SmsRepositoryImpl(
    private val tumaSendApiService: TumaSendApiService
) : SmsRepository {

    companion object {
        private const val SMS_API_KEY = "lc949539_86d8aa13d19827bbaec594f07e020cee918cc5162726ffc40b7dbfc412240e35"
        private const val OTP_API_KEY = "lc8bd6bf_bc7f50040f00931f4fca40c2fc3d872b2c002e0ea189156064c0b9357c984c50"
    }

    override suspend fun sendSms(
        from: String,
        recipients: List<String>,
        message: String
    ): Result<SmsResponse> {
        return try {
            val request = SmsRequest(
                from = from,
                recipients = recipients,
                message = message
            )
            val response = tumaSendApiService.sendSms(SMS_API_KEY, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("SMS send failed: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun sendOtp(
        recipient: String,
        channel: String,
        expirySeconds: Int,
        length: Int
    ): Result<OtpResponse> {
        return try {
            val request = OtpRequest(
                recipient = recipient,
                channel = channel,
                expiry_seconds = expirySeconds,
                length = length
            )
            val response = tumaSendApiService.sendOtp(OTP_API_KEY, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("OTP send failed: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun verifyOtp(
        otpId: String,
        code: String
    ): Result<OtpVerifyResponse> {
        return try {
            val request = OtpVerifyRequest(
                otp_id = otpId,
                code = code
            )
            val response = tumaSendApiService.verifyOtp(OTP_API_KEY, request)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("OTP verification failed: ${response.message()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
