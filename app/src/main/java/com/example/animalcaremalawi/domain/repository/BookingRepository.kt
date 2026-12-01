package com.example.animalcaremalawi.domain.repository

import com.example.animalcaremalawi.data.models.Appointment

interface BookingRepository {
    suspend fun getAllBookings(): Result<List<Appointment>>
    suspend fun getUserBookings(userId: Int): Result<List<Appointment>>
    suspend fun getBookingById(id: Int): Result<Appointment>
    suspend fun createBooking(bookingData: BookingData): Result<Appointment>
    suspend fun approveBooking(bookingId: Int, adminId: Int): Result<Appointment>
    suspend fun rejectBooking(bookingId: Int, adminId: Int, reason: String): Result<Appointment>
    suspend fun completeBooking(bookingId: Int): Result<Appointment>
    suspend fun cancelBooking(bookingId: Int): Result<Appointment>
    suspend fun getPendingBookings(): Result<List<Appointment>>
    suspend fun getBookingsByStatus(status: String): Result<List<Appointment>>
}

data class BookingData(
    val userId: Int,
    val serviceId: Int,
    val petName: String,
    val petType: String,
    val appointmentDate: String,
    val notes: String? = null
)
