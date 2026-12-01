package com.example.animalcaremalawi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animalcaremalawi.domain.repository.SmsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SmsViewModel @Inject constructor(
    private val smsRepository: SmsRepository
) : ViewModel() {

    private val _smsState = MutableStateFlow<SmsState>(SmsState.Idle)
    val smsState: StateFlow<SmsState> = _smsState.asStateFlow()

    private val _otpState = MutableStateFlow<OtpState>(OtpState.Idle)
    val otpState: StateFlow<OtpState> = _otpState.asStateFlow()

    fun sendSms(from: String, recipients: List<String>, message: String) {
        viewModelScope.launch {
            _smsState.value = SmsState.Loading
            smsRepository.sendSms(from, recipients, message)
                .onSuccess { response ->
                    _smsState.value = SmsState.Success(response)
                }
                .onFailure { error ->
                    _smsState.value = SmsState.Error(error.message ?: "Failed to send SMS")
                }
        }
    }

    fun sendOtp(
        recipient: String,
        channel: String = "sms",
        expirySeconds: Int = 300,
        length: Int = 6
    ) {
        viewModelScope.launch {
            _otpState.value = OtpState.Loading
            smsRepository.sendOtp(recipient, channel, expirySeconds, length)
                .onSuccess { response ->
                    _otpState.value = OtpState.SendSuccess(response)
                }
                .onFailure { error ->
                    _otpState.value = OtpState.Error(error.message ?: "Failed to send OTP")
                }
        }
    }

    fun verifyOtp(otpId: String, code: String) {
        viewModelScope.launch {
            _otpState.value = OtpState.Loading
            smsRepository.verifyOtp(otpId, code)
                .onSuccess { response ->
                    if (response.success) {
                        _otpState.value = OtpState.VerifySuccess
                    } else {
                        _otpState.value = OtpState.Error(response.message)
                    }
                }
                .onFailure { error ->
                    _otpState.value = OtpState.Error(error.message ?: "Failed to verify OTP")
                }
        }
    }

    fun resetStates() {
        _smsState.value = SmsState.Idle
        _otpState.value = OtpState.Idle
    }
}

sealed class SmsState {
    object Idle : SmsState()
    object Loading : SmsState()
    data class Success(val response: com.example.animalcaremalawi.data.api.SmsResponse) : SmsState()
    data class Error(val message: String) : SmsState()
}

sealed class OtpState {
    object Idle : OtpState()
    object Loading : OtpState()
    data class SendSuccess(val response: com.example.animalcaremalawi.data.api.OtpResponse) : OtpState()
    object VerifySuccess : OtpState()
    data class Error(val message: String) : OtpState()
}
