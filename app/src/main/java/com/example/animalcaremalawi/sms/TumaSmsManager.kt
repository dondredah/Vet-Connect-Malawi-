package com.example.animalcaremalawi.sms

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

object TumaSmsManager {
    private const val API_KEY = "lcd8d106_5b451135e868f6dde63efd7410a249013daead224b136c4fbdacbd1c556f4d81"
    private const val SENDER_ID = "TumaSend"
    private const val ENDPOINT = "https://gateway.tumasend.com/api/v1/send/sms"

    private val client = OkHttpClient()

    fun formatMalawiPhone(phone: String): String? {
        val digits = phone.filter { it.isDigit() }
        if (digits.isEmpty()) return null

        return when {
            digits.startsWith("265") -> "+$digits"
            digits.startsWith("0") -> "+265${digits.substring(1)}"
            else -> "+265$digits"
        }
    }

    suspend fun sendSms(phone: String, message: String): Boolean = withContext(Dispatchers.IO) {
        val formattedPhone = formatMalawiPhone(phone) ?: return@withContext false

        try {
            val jsonBody = JSONObject().apply {
                put("from", SENDER_ID)
                put("recipients", JSONArray().apply { put(formattedPhone) })
                put("message", message)
            }

            val mediaType = "application/json; charset=utf-8".toMediaType()
            val requestBody = jsonBody.toString().toRequestBody(mediaType)

            val request = Request.Builder()
                .url(ENDPOINT)
                .post(requestBody)
                .addHeader("Content-Type", "application/json")
                .addHeader("x-api-key", API_KEY)
                .build()

            client.newCall(request).execute().use { response ->
                response.isSuccessful
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        }
    }
}
