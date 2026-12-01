package com.example.animalcaremalawi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animalcaremalawi.data.models.Payment
import com.example.animalcaremalawi.data.models.PaymentMethod
import com.example.animalcaremalawi.data.models.PaymentStatus
import com.example.animalcaremalawi.domain.repository.PaymentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminPaymentsViewModel @Inject constructor(
    private val paymentRepository: PaymentRepository
) : ViewModel() {

    private val _payments = MutableStateFlow<List<Payment>>(emptyList())
    val payments: StateFlow<List<Payment>> = _payments.asStateFlow()

    private val _paymentStats = MutableStateFlow<com.example.animalcaremalawi.domain.repository.PaymentStats?>(null)
    val paymentStats: StateFlow<com.example.animalcaremalawi.domain.repository.PaymentStats?> = _paymentStats.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    init {
        loadPayments()
        loadPaymentStats()
    }

    fun loadPayments() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val result = paymentRepository.getAllPayments()
                result.onSuccess { payments ->
                    _payments.value = payments
                }.onFailure { error ->
                    _errorMessage.value = error.message
                    _payments.value = getMockPayments()
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
                _payments.value = getMockPayments()
            }

            _isLoading.value = false
        }
    }

    fun loadPaymentStats() {
        viewModelScope.launch {
            try {
                val result = paymentRepository.getPaymentStats()
                result.onSuccess { stats ->
                    _paymentStats.value = stats
                }.onFailure {
                    _paymentStats.value = getMockStats()
                }
            } catch (e: Exception) {
                _paymentStats.value = getMockStats()
            }
        }
    }

    fun refundPayment(paymentId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = paymentRepository.refundPayment(paymentId)
                result.onSuccess {
                    _successMessage.value = "Payment refunded successfully"
                    loadPayments()
                    loadPaymentStats()
                }.onFailure { error ->
                    _errorMessage.value = error.message
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
            _isLoading.value = false
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    private fun getMockPayments(): List<Payment> {
        return listOf(
            Payment(
                id = 1,
                appointmentId = 1,
                amount = 15000.0,
                paymentMethod = PaymentMethod.MOBILE_MONEY,
                status = PaymentStatus.COMPLETED,
                paymentDate = "2026-10-24 10:30",
                transactionId = "TXN001"
            ),
            Payment(
                id = 2,
                appointmentId = 2,
                amount = 25000.0,
                paymentMethod = PaymentMethod.CARD,
                status = PaymentStatus.COMPLETED,
                paymentDate = "2026-10-23 14:45",
                transactionId = "TXN002"
            ),
            Payment(
                id = 3,
                appointmentId = 3,
                amount = 45000.0,
                paymentMethod = PaymentMethod.CASH,
                status = PaymentStatus.COMPLETED,
                paymentDate = "2026-10-22 09:15",
                transactionId = "TXN003"
            ),
            Payment(
                id = 4,
                appointmentId = 4,
                amount = 20000.0,
                paymentMethod = PaymentMethod.MOBILE_MONEY,
                status = PaymentStatus.PENDING,
                paymentDate = "2026-10-25 11:00",
                transactionId = "TXN004"
            )
        )
    }

    private fun getMockStats(): com.example.animalcaremalawi.domain.repository.PaymentStats {
        return com.example.animalcaremalawi.domain.repository.PaymentStats(
            totalCollected = 2450000.0,
            pendingAmount = 20000.0,
            refundedAmount = 15000.0,
            mobileMoneyAmount = 1475000.0,
            cardAmount = 675000.0,
            cashAmount = 300000.0
        )
    }
}
