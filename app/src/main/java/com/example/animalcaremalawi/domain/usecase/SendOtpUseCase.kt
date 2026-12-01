package com.example.animalcaremalawi.domain.usecase

import com.example.animalcaremalawi.data.api.OtpResponse
import com.example.animalcaremalawi.domain.repository.SmsRepository
import javax.inject.Inject

class SendOtpUseCase @Inject constructor(
    private val smsRepository: SmsRepository
) {
    suspend operator fun invoke(
        recipient: String,
        channel: String = "sms",
        expirySeconds: Int = 300,
        length: Int = 6
    ): Result<OtpResponse> {
        return smsRepository.sendOtp(recipient, channel, expirySeconds, length)
    }
}
