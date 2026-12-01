package com.example.animalcaremalawi.domain.usecase

import com.example.animalcaremalawi.domain.repository.BookingRepository
import javax.inject.Inject

class RejectBookingUseCase @Inject constructor(
    private val bookingRepository: BookingRepository
) {
    suspend operator fun invoke(bookingId: Int, adminId: Int, reason: String) = 
        bookingRepository.rejectBooking(bookingId, adminId, reason)
}
