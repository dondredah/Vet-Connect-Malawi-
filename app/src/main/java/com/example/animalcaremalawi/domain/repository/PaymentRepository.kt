package com.example.animalcaremalawi.domain.repository

import com.example.animalcaremalawi.data.models.Payment

interface PaymentRepository {
    suspend fun getAllPayments(): Result<List<Payment>>
    suspend fun getPaymentById(id: Int): Result<Payment>
    suspend fun getUserPayments(userId: Int): Result<List<Payment>>
    suspend fun processPayment(bookingId: Int, amount: Double, method: String): Result<Payment>
    suspend fun refundPayment(paymentId: Int): Result<Payment>
    suspend fun getPaymentStats(): Result<PaymentStats>
}

data class PaymentStats(
    val totalCollected: Double,
    val pendingAmount: Double,
    val refundedAmount: Double,
    val mobileMoneyAmount: Double,
    val cardAmount: Double,
    val cashAmount: Double
)
