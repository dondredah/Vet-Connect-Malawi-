package com.example.animalcaremalawi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animalcaremalawi.data.models.Appointment
import com.example.animalcaremalawi.data.models.AppointmentStatus
import com.example.animalcaremalawi.domain.repository.BookingRepository
import com.example.animalcaremalawi.domain.usecase.ApproveBookingUseCase
import com.example.animalcaremalawi.domain.usecase.RejectBookingUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminBookingsViewModel @Inject constructor(
    private val bookingRepository: BookingRepository,
    private val approveBookingUseCase: ApproveBookingUseCase,
    private val rejectBookingUseCase: RejectBookingUseCase
) : ViewModel() {

    private val _bookings = MutableStateFlow<List<Appointment>>(emptyList())
    val bookings: StateFlow<List<Appointment>> = _bookings.asStateFlow()

    private val _filteredBookings = MutableStateFlow<List<Appointment>>(emptyList())
    val filteredBookings: StateFlow<List<Appointment>> = _filteredBookings.asStateFlow()

    private val _selectedStatus = MutableStateFlow<AppointmentStatus?>(null)
    val selectedStatus: StateFlow<AppointmentStatus?> = _selectedStatus.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    init {
        loadBookings()
    }

    fun loadBookings() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val result = bookingRepository.getAllBookings()
                result.onSuccess { bookings ->
                    _bookings.value = bookings
                    applyFilters()
                }.onFailure { error ->
                    _errorMessage.value = error.message
                    // Use mock data for now
                    _bookings.value = getMockBookings()
                    applyFilters()
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
                _bookings.value = getMockBookings()
                applyFilters()
            }

            _isLoading.value = false
        }
    }

    fun approveBooking(bookingId: Int, adminId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val result = approveBookingUseCase(bookingId, adminId)
                result.onSuccess {
                    _successMessage.value = "Booking approved successfully"
                    loadBookings()
                }.onFailure { error ->
                    _errorMessage.value = error.message
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }

            _isLoading.value = false
        }
    }

    fun rejectBooking(bookingId: Int, adminId: Int, reason: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val result = rejectBookingUseCase(bookingId, adminId, reason)
                result.onSuccess {
                    _successMessage.value = "Booking rejected"
                    loadBookings()
                }.onFailure { error ->
                    _errorMessage.value = error.message
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }

            _isLoading.value = false
        }
    }

    fun setStatusFilter(status: AppointmentStatus?) {
        _selectedStatus.value = status
        applyFilters()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
        applyFilters()
    }

    private fun applyFilters() {
        var filtered = _bookings.value

        // Filter by status
        _selectedStatus.value?.let { status ->
            filtered = filtered.filter { it.status == status }
        }

        // Filter by search query
        if (_searchQuery.value.isNotEmpty()) {
            val query = _searchQuery.value.lowercase()
            filtered = filtered.filter { booking ->
                booking.petName.lowercase().contains(query) ||
                booking.serviceName?.lowercase()?.contains(query) == true ||
                booking.appointmentDate.contains(query)
            }
        }

        _filteredBookings.value = filtered
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    private fun getMockBookings(): List<Appointment> {
        return listOf(
            Appointment(
                id = 1,
                userId = 1,
                serviceId = 1,
                serviceName = "Deworming Treatment",
                petName = "Buddy",
                petType = "Dog",
                appointmentDate = "2026-10-24 10:00",
                status = AppointmentStatus.PENDING,
                notes = "First visit"
            ),
            Appointment(
                id = 2,
                userId = 2,
                serviceId = 2,
                serviceName = "Pet Grooming",
                petName = "Whiskers",
                petType = "Cat",
                appointmentDate = "2026-10-23 14:00",
                status = AppointmentStatus.CONFIRMED,
                notes = "Regular grooming"
            ),
            Appointment(
                id = 3,
                userId = 3,
                serviceId = 3,
                serviceName = "Vaccination",
                petName = "Max",
                petType = "Dog",
                appointmentDate = "2026-10-22 09:00",
                status = AppointmentStatus.COMPLETED,
                notes = "Annual vaccination"
            ),
            Appointment(
                id = 4,
                userId = 4,
                serviceId = 1,
                serviceName = "Deworming Treatment",
                petName = "Luna",
                petType = "Cat",
                appointmentDate = "2026-10-25 11:00",
                status = AppointmentStatus.PENDING,
                notes = null
            ),
            Appointment(
                id = 5,
                userId = 5,
                serviceId = 4,
                serviceName = "Emergency Care",
                petName = "Rocky",
                petType = "Dog",
                appointmentDate = "2026-10-21 16:00",
                status = AppointmentStatus.REJECTED,
                notes = "Owner cancelled",
                rejectionReason = "Emergency rescheduled"
            )
        )
    }
}
