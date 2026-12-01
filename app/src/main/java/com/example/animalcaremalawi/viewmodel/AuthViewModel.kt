package com.example.animalcaremalawi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animalcaremalawi.data.models.User
import com.example.animalcaremalawi.data.models.UserRole
import com.example.animalcaremalawi.domain.repository.AuthRepository
import com.example.animalcaremalawi.domain.usecase.LoginUseCase
import com.example.animalcaremalawi.notification.NotificationManager
import com.example.animalcaremalawi.sms.TumaOtpManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OtpInfo(
    val recipient: String,
    val otpId: String?,
    val localFallbackCode: String?
)

sealed class OtpUiState {
    object Idle : OtpUiState()
    object Sending : OtpUiState()
    data class Sent(val otpInfo: OtpInfo, val message: String) : OtpUiState()
    object Verifying : OtpUiState()
    data class Verified(val user: User) : OtpUiState()
    data class Error(val message: String) : OtpUiState()
}

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val loginUseCase: LoginUseCase,
    private val notificationManager: NotificationManager
) : ViewModel() {

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    private val _userRole = MutableStateFlow<UserRole>(UserRole.USER)
    val userRole: StateFlow<UserRole> = _userRole.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _resendMessage = MutableStateFlow<String?>(null)
    val resendMessage: StateFlow<String?> = _resendMessage.asStateFlow()

    private val _otpUiState = MutableStateFlow<OtpUiState>(OtpUiState.Idle)
    val otpUiState: StateFlow<OtpUiState> = _otpUiState.asStateFlow()

    init {
        checkAuthStatus()
    }

    private fun checkAuthStatus() {
        viewModelScope.launch {
            val token = authRepository.getAuthToken()
            if (token != null) {
                val user = authRepository.getCurrentUser()
                if (user != null) {
                    _currentUser.value = user
                    _userRole.value = user.role
                }
            }
        }
    }

    fun requestOtp(recipient: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _otpUiState.value = OtpUiState.Sending

            val result = authRepository.sendOtp(recipient)
            result.onSuccess { otpRes ->
                val info = OtpInfo(
                    recipient = recipient,
                    otpId = otpRes.otpId,
                    localFallbackCode = otpRes.localFallbackCode
                )
                val msg = otpRes.message ?: "OTP code sent to $recipient"
                _otpUiState.value = OtpUiState.Sent(info, msg)
                notificationManager.showRegistrationNotification(
                    title = "OTP Sent",
                    message = msg
                )
            }.onFailure { error ->
                val err = error.message ?: "Failed to send OTP code"
                _errorMessage.value = err
                _otpUiState.value = OtpUiState.Error(err)
            }

            _isLoading.value = false
        }
    }

    fun verifyOtp(otpInfo: OtpInfo, code: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            _otpUiState.value = OtpUiState.Verifying

            val result = authRepository.verifyOtpAndLogin(
                recipient = otpInfo.recipient,
                otpId = otpInfo.otpId,
                code = code,
                localFallbackCode = otpInfo.localFallbackCode
            )

            result.onSuccess { user ->
                _currentUser.value = user
                _userRole.value = user.role
                _otpUiState.value = OtpUiState.Verified(user)
                notificationManager.showRegistrationNotification(
                    title = "Login Successful",
                    message = "Welcome back, ${user.fullName}!"
                )
            }.onFailure { error ->
                val err = error.message ?: "Invalid OTP verification code"
                _errorMessage.value = err
                _otpUiState.value = OtpUiState.Error(err)
            }

            _isLoading.value = false
        }
    }

    fun resetOtpState() {
        _otpUiState.value = OtpUiState.Idle
        _errorMessage.value = null
    }

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val result = loginUseCase(email, password)
            result.onSuccess { user ->
                _currentUser.value = user
                _userRole.value = user.role
            }.onFailure { error ->
                _errorMessage.value = error.message
            }

            _isLoading.value = false
        }
    }

    fun register(fullName: String, email: String, phone: String, password: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            val result = authRepository.register(fullName, email, phone, password)
            result.onSuccess { user ->
                _currentUser.value = user
                _userRole.value = user.role

                // Dispatch Email & Device Notifications
                com.example.animalcaremalawi.email.EmailManager.sendRegistrationEmail(
                    context = com.example.animalcaremalawi.AnimalCareApp.instance,
                    email = user.email,
                    fullName = user.fullName
                )

                if (user.phone.isNotBlank()) {
                    com.example.animalcaremalawi.sms.TumaSmsManager.sendSms(
                        phone = user.phone,
                        message = "Hello ${user.fullName}, welcome to Vet Connect Malawi! Please check your email (${user.email}) to verify your account."
                    )
                }
            }.onFailure { error ->
                _errorMessage.value = error.message
            }

            _isLoading.value = false
        }
    }

    fun resendVerificationEmail() {
        viewModelScope.launch {
            _isLoading.value = true
            val targetEmail = _currentUser.value?.email ?: "your email"

            authRepository.resendVerificationEmail()
            com.example.animalcaremalawi.email.EmailManager.sendRegistrationEmail(
                context = com.example.animalcaremalawi.AnimalCareApp.instance,
                email = targetEmail,
                fullName = _currentUser.value?.fullName ?: "User"
            )

            _isLoading.value = false
            _resendMessage.value = "Verification email sent to $targetEmail. Please check your inbox and spam folder."
        }
    }

    fun clearResendMessage() {
        _resendMessage.value = null
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _currentUser.value = null
            _userRole.value = UserRole.USER
            resetOtpState()
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }
}
