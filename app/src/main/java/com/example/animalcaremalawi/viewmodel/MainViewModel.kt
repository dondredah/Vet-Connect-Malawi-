package com.example.animalcaremalawi.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.animalcaremalawi.data.models.*
import com.example.animalcaremalawi.data.repository.AppRepository
import com.example.animalcaremalawi.ui.screens.BookingData
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    private val repository = AppRepository(application)

    // Navigation State
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Splash)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()
    
    // User State
    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()
    
    // Services State
    private val _services = MutableStateFlow<List<Service>>(emptyList())
    val services: StateFlow<List<Service>> = _services.asStateFlow()
    
    // Appointments State
    private val _appointments = MutableStateFlow<List<Appointment>>(emptyList())
    val appointments: StateFlow<List<Appointment>> = _appointments.asStateFlow()
    
    // Loading State
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    
    // Error State
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()
    
    // Selected Service for Booking
    private val _selectedService = MutableStateFlow<Service?>(null)
    val selectedService: StateFlow<Service?> = _selectedService.asStateFlow()

    // Selected Appointment for Payment
    private val _selectedAppointmentForPayment = MutableStateFlow<Appointment?>(null)
    val selectedAppointmentForPayment: StateFlow<Appointment?> = _selectedAppointmentForPayment.asStateFlow()

    // Selected Report
    private val _selectedReport = MutableStateFlow<Report?>(null)
    val selectedReport: StateFlow<Report?> = _selectedReport.asStateFlow()

    init {
        observeServices()
        checkLoggedInUser()
    }
    
    // Navigation
    fun navigateTo(screen: Screen) {
        _currentScreen.value = screen
    }
    
    fun navigateBack() {
        _currentScreen.value = when (_currentScreen.value) {
            Screen.Splash -> Screen.Home
            Screen.Home -> Screen.Home
            Screen.Services -> Screen.Home
            Screen.Booking -> Screen.Home
            Screen.Login -> Screen.Home
            Screen.Register -> Screen.Login
            Screen.Appointments -> Screen.Home
            Screen.Contact -> Screen.Home
            Screen.Payment -> Screen.Appointments
            Screen.Report -> Screen.Appointments
        }
    }

    private fun observeServices() {
        viewModelScope.launch {
            repository.getServicesFlow().collect { serviceList ->
                _services.value = serviceList
            }
        }
        viewModelScope.launch {
            repository.refreshServices()
        }
    }
    
    // User Management
    private fun checkLoggedInUser() {
        viewModelScope.launch {
            try {
                val savedUser = repository.getLoggedInUser()
                if (savedUser != null) {
                    _currentUser.value = savedUser
                    observeUserAppointments(savedUser.id)
                }
            } catch (e: Exception) {
                // Ignore session error
            }
        }
    }
    
    fun login(email: String, password: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.login(email, password)
            _isLoading.value = false
            result.onSuccess { user ->
                _currentUser.value = user
                _errorMessage.value = null
                observeUserAppointments(user.id)
                navigateTo(Screen.Home)
            }.onFailure { exception ->
                _errorMessage.value = exception.message ?: "Login failed"
            }
        }
    }
    
    fun register(fullName: String, email: String, phone: String, password: String) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.register(fullName, email, phone, password)
            _isLoading.value = false
            result.onSuccess { user ->
                _currentUser.value = user
                _errorMessage.value = null
                observeUserAppointments(user.id)
                navigateTo(Screen.Home)
            }.onFailure { exception ->
                _errorMessage.value = exception.message ?: "Registration failed"
            }
        }
    }
    
    fun logout() {
        viewModelScope.launch {
            repository.logout()
            _currentUser.value = null
            _appointments.value = emptyList()
            navigateTo(Screen.Home)
        }
    }

    fun selectService(service: Service) {
        _selectedService.value = service
        navigateTo(Screen.Booking)
    }
    
    // Appointments
    private fun observeUserAppointments(userId: Int) {
        viewModelScope.launch {
            repository.getAppointmentsFlow(userId).collect { list ->
                _appointments.value = list
            }
        }
        viewModelScope.launch {
            repository.refreshAppointments(userId)
        }
    }
    
    fun bookAppointment(bookingData: BookingData) {
        val user = _currentUser.value ?: run {
            _errorMessage.value = "Please login to complete your booking"
            navigateTo(Screen.Login)
            return
        }
        
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.bookAppointment(user, bookingData)
            _isLoading.value = false
            result.onSuccess { newAppointment ->
                _errorMessage.value = null
                _selectedAppointmentForPayment.value = newAppointment
                _selectedService.value = null
                navigateTo(Screen.Payment)
            }.onFailure { exception ->
                _errorMessage.value = exception.message ?: "Booking failed"
            }
        }
    }
    
    fun cancelAppointment(appointment: Appointment) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.cancelAppointment(appointment)
            _isLoading.value = false
            result.onSuccess {
                _errorMessage.value = null
            }.onFailure { exception ->
                _errorMessage.value = exception.message ?: "Cancellation failed"
            }
        }
    }
    
    // Payment
    fun processPayment(appointmentId: Int, amount: Double, paymentMethod: PaymentMethod) {
        _isLoading.value = true
        viewModelScope.launch {
            val result = repository.processPayment(appointmentId, amount, paymentMethod)
            _isLoading.value = false
            result.onSuccess {
                _errorMessage.value = null
                navigateTo(Screen.Appointments)
            }.onFailure { exception ->
                _errorMessage.value = exception.message ?: "Payment failed"
            }
        }
    }

    // Reports
    fun loadReport(appointment: Appointment) {
        _isLoading.value = true
        viewModelScope.launch {
            try {
                val report = repository.getReportForAppointment(appointment.id)
                _selectedReport.value = report
                navigateTo(Screen.Report)
            } catch (e: Exception) {
                _errorMessage.value = "Unable to load medical report."
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    // Clear error
    fun clearError() {
        _errorMessage.value = null
    }
}

// Screen enum for navigation
enum class Screen {
    Splash,
    Home,
    Services,
    Booking,
    Login,
    Register,
    Appointments,
    Contact,
    Payment,
    Report
}
