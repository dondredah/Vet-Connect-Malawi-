package com.example.animalcaremalawi.data.models

import com.google.gson.annotations.SerializedName

data class ApiResponse<T>(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("data")
    val data: T? = null,
    
    @SerializedName("error")
    val error: String? = null,
    
    @SerializedName("message")
    val message: String? = null
)

data class AuthResponse(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("user")
    val user: User? = null,
    
    @SerializedName("token")
    val token: String? = null,
    
    @SerializedName("error")
    val error: String? = null,
    
    @SerializedName("message")
    val message: String? = null
)

data class PaymentResponse(
    @SerializedName("success")
    val success: Boolean,
    
    @SerializedName("transaction_id")
    val transactionId: String? = null,
    
    @SerializedName("error")
    val error: String? = null,
    
    @SerializedName("message")
    val message: String? = null
)

data class OtpSendResponse(
    @SerializedName("success")
    val success: Boolean,

    @SerializedName("otp_id")
    val otpId: String? = null,

    @SerializedName("channel")
    val channel: String? = null,

    @SerializedName("expires_at")
    val expiresAt: String? = null,

    @SerializedName("local_code")
    val localCode: String? = null,

    @SerializedName("message")
    val message: String? = null,

    @SerializedName("error")
    val error: String? = null
)
