package com.example.animalcaremalawi.domain.usecase

import com.example.animalcaremalawi.data.api.SmsResponse
import com.example.animalcaremalawi.domain.repository.SmsRepository
import javax.inject.Inject

class SendSmsUseCase @Inject constructor(
    private val smsRepository: SmsRepository
) {
    suspend operator fun invoke(
        from: String,
        recipients: List<String>,
        message: String
    ): Result<SmsResponse> {
        return smsRepository.sendSms(from, recipients, message)
    }
}
