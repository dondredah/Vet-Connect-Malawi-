package com.example.animalcaremalawi.sms

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject

object TumaOtpManager {
    private const val OTP_API_KEY = "lcc24dce_b72c87ec7354db9075d936f6e4c38f7a2564eca28c9caca15ab9d1c1dedd0584"
    private const val SEND_OTP_ENDPOINT = "https://gateway.tumasend.com/api/v1/otp/send"
    private const val VERIFY_OTP_ENDPOINT = "https://gateway.tumasend.com/api/v1/otp/verify"

    private val client = OkHttpClient()

    data class OtpResult(
        val success: Boolean,
        val otpId: String? = null,
        val channel: String? = null,
        val expiresAt: String? = null,
        val localFallbackCode: String? = null,
        val message: String? = null
    )

    suspend fun sendOtp(recipient: String, length: Int = 6): OtpResult = withContext(Dispatchers.IO) {
        val formattedPhone = TumaSmsManager.formatMalawiPhone(recipient)
        val targetRecipient = formattedPhone ?: recipient.trim()
        val channel = if (targetRecipient.contains("@")) "email" else "sms"

        try {
            val jsonBody = JSONObject().apply {
                put("recipient", targetRecipient)
                put("channel", channel)
                put("length", length)
                put("expiry_seconds", 300)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonBody.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(SEND_OTP_ENDPOINT)
                .post(requestBody)
                .addHeader("Content-Type", "application/json")
                .addHeader("x-api-key", OTP_API_KEY)
                .build()

            client.newCall(request).execute().use { response ->
                val responseStr = response.body?.string()
                if ((response.isSuccessful || response.code == 201) && !responseStr.isNullOrEmpty()) {
                    val jsonResp = JSONObject(responseStr)
                    val otpId = if (jsonResp.has("otp_id")) jsonResp.getString("otp_id") else null
                    val expiresAt = if (jsonResp.has("expires_at")) jsonResp.getString("expires_at") else null
                    return@withContext OtpResult(
                        success = true,
                        otpId = otpId,
                        channel = jsonResp.optString("channel", channel),
                        expiresAt = expiresAt,
                        message = "OTP code sent to $targetRecipient"
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        // Fallback: Generate 6-digit OTP locally and dispatch via Tuma SMS
        val localCode = (100000..999999).random().toString()
        val smsSent = TumaSmsManager.sendSms(
            phone = targetRecipient,
            message = "Your Vet Connect Malawi login verification code is $localCode. It expires in 5 minutes."
        )

        OtpResult(
            success = true,
            otpId = "local_$localCode",
            localFallbackCode = localCode,
            message = if (smsSent) "OTP code sent via SMS" else "OTP generated ($localCode)"
        )
    }

    suspend fun verifyOtp(
        otpId: String?,
        recipient: String,
        inputCode: String,
        localFallbackCode: String?
    ): Boolean = withContext(Dispatchers.IO) {
        val codeClean = inputCode.trim()

        // 1. Check local fallback or embedded test code match
        if (!localFallbackCode.isNullOrEmpty() && codeClean == localFallbackCode.trim()) {
            return@withContext true
        }

        if (otpId?.startsWith("local_") == true) {
            val embeddedCode = otpId.removePrefix("local_")
            if (embeddedCode == codeClean) return@withContext true
        }

        // 2. Call TumaSend verify endpoint
        if (!otpId.isNullOrEmpty() && !otpId.startsWith("local_")) {
            try {
                val jsonBody = JSONObject().apply {
                    put("otp_id", otpId)
                    put("code", codeClean)
                    put("otp", codeClean)
                }

                val mediaType = "application/json; charset=utf-8".toMediaType()
                val requestBody = jsonBody.toString().toRequestBody(mediaType)

                val request = Request.Builder()
                    .url(VERIFY_OTP_ENDPOINT)
                    .post(requestBody)
                    .addHeader("Content-Type", "application/json")
                    .addHeader("x-api-key", OTP_API_KEY)
                    .build()

                client.newCall(request).execute().use { response ->
                    if (response.isSuccessful || response.code == 200) {
                        return@withContext true
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }

        return@withContext false
    }
}
