package com.example.animalcaremalawi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animalcaremalawi.data.models.DashboardStats
import com.example.animalcaremalawi.domain.repository.BookingRepository
import com.example.animalcaremalawi.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminDashboardViewModel @Inject constructor(
    private val bookingRepository: BookingRepository,
    private val userRepository: UserRepository
) : ViewModel() {

    private val _dashboardStats = MutableStateFlow<DashboardStats?>(null)
    val dashboardStats: StateFlow<DashboardStats?> = _dashboardStats.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadDashboardStats()
    }

    fun loadDashboardStats() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                // For now, use mock data since backend isn't fully implemented
                _dashboardStats.value = DashboardStats(
                    totalBookings = 150,
                    pendingApprovals = 12,
                    confirmedToday = 8,
                    totalRevenue = 2450000.0,
                    registeredUsers = 45,
                    activeServices = 7,
                    revenueTrend = listOf(
                        1800000.0, 1950000.0, 2100000.0, 2200000.0, 2350000.0, 2450000.0
                    ),
                    bookingsByStatus = mapOf(
                        "pending" to 12,
                        "confirmed" to 95,
                        "completed" to 38,
                        "cancelled" to 5
                    ),
                    popularServices = listOf(
                        com.example.animalcaremalawi.data.models.ServiceStats(
                            serviceName = "Deworming Treatment",
                            bookingCount = 45,
                            revenue = 675000.0
                        ),
                        com.example.animalcaremalawi.data.models.ServiceStats(
                            serviceName = "Vaccinations",
                            bookingCount = 38,
                            revenue = 760000.0
                        ),
                        com.example.animalcaremalawi.data.models.ServiceStats(
                            serviceName = "Pet Grooming",
                            bookingCount = 32,
                            revenue = 800000.0
                        )
                    ),
                    paymentMethods = mapOf(
                        "Mobile Money" to 1475000.0,
                        "Card" to 675000.0,
                        "Cash" to 300000.0
                    )
                )
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }

            _isLoading.value = false
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
