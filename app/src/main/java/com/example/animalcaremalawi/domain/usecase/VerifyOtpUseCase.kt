package com.example.animalcaremalawi.domain.usecase

import com.example.animalcaremalawi.data.api.OtpVerifyResponse
import com.example.animalcaremalawi.domain.repository.SmsRepository
import javax.inject.Inject

class VerifyOtpUseCase @Inject constructor(
    private val smsRepository: SmsRepository
) {
    suspend operator fun invoke(
        otpId: String,
        code: String
    ): Result<OtpVerifyResponse> {
        return smsRepository.verifyOtp(otpId, code)
    }
}
