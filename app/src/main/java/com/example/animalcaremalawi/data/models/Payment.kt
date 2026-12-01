package com.example.animalcaremalawi.data.models

import com.google.gson.annotations.SerializedName

data class Payment(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("appointment_id")
    val appointmentId: Int,
    
    @SerializedName("amount")
    val amount: Double,
    
    @SerializedName("payment_method")
    val paymentMethod: PaymentMethod,
    
    @SerializedName("transaction_id")
    val transactionId: String? = null,
    
    @SerializedName("status")
    val status: PaymentStatus,
    
    @SerializedName("payment_date")
    val paymentDate: String? = null,
    
    @SerializedName("created_at")
    val createdAt: String? = null
)

enum class PaymentMethod {
    @SerializedName("mobile_money")
    MOBILE_MONEY,
    
    @SerializedName("card")
    CARD,
    
    @SerializedName("cash")
    CASH
}

enum class PaymentStatus {
    @SerializedName("pending")
    PENDING,
    
    @SerializedName("completed")
    COMPLETED,
    
    @SerializedName("failed")
    FAILED,
    
    @SerializedName("refunded")
    REFUNDED
}