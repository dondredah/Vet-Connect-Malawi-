package com.example.animalcaremalawi.data.repository

import android.content.Context
import com.example.animalcaremalawi.data.models.Payment
import com.example.animalcaremalawi.domain.repository.PaymentRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class PaymentRepositoryImpl(private val context: Context) : PaymentRepository {
    override suspend fun getAllPayments(): Result<List<Payment>> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun getPaymentById(id: Int): Result<Payment> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun getUserPayments(userId: Int): Result<List<Payment>> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun processPayment(bookingId: Int, amount: Double, method: String): Result<Payment> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun refundPayment(paymentId: Int): Result<Payment> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun getPaymentStats(): Result<com.example.animalcaremalawi.domain.repository.PaymentStats> {
        return Result.failure(Exception("Not implemented yet"))
    }
}
