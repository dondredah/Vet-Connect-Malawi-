package com.example.animalcaremalawi.data.repository

import android.content.Context
import com.example.animalcaremalawi.data.api.RetrofitClient
import com.example.animalcaremalawi.data.database.AppDatabase
import com.example.animalcaremalawi.data.models.Appointment
import com.example.animalcaremalawi.data.models.AppointmentStatus
import com.example.animalcaremalawi.domain.repository.BookingRepository
import com.example.animalcaremalawi.firebase.FirebaseManager
import com.example.animalcaremalawi.sms.TumaSmsManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BookingRepositoryImpl(private val context: Context) : BookingRepository {

    private val db = AppDatabase.getDatabase(context)
    private val appointmentDao = db.appointmentDao()
    private val userDao = db.userDao()
    private val apiService = RetrofitClient.vetApiService

    override suspend fun getAllBookings(): Result<List<Appointment>> = withContext(Dispatchers.IO) {
        val localEntities = appointmentDao.getAllAppointmentsList()
        if (localEntities.isNotEmpty()) {
            val list = localEntities.map { entity ->
                val statusEnum = try { AppointmentStatus.valueOf(entity.status.uppercase()) } catch (_: Exception) { AppointmentStatus.PENDING }
                Appointment(
                    id = entity.id,
                    userId = entity.userId,
                    serviceId = entity.serviceId,
                    serviceName = entity.serviceName ?: "Veterinary Service",
                    petName = entity.petName,
                    petType = entity.petType,
                    appointmentDate = entity.appointmentDate,
                    status = statusEnum,
                    notes = entity.notes
                )
            }
            return@withContext Result.success(list)
        }

        try {
            val response = apiService.getAllBookings()
            if (response.isSuccessful && response.body() != null) {
                return@withContext Result.success(response.body()!!)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        Result.success(emptyList())
    }

    override suspend fun getUserBookings(userId: Int): Result<List<Appointment>> = withContext(Dispatchers.IO) {
        val localEntities = appointmentDao.getAppointmentsListForUser(userId)
        val list = localEntities.map { entity ->
            val statusEnum = try { AppointmentStatus.valueOf(entity.status.uppercase()) } catch (_: Exception) { AppointmentStatus.PENDING }
            Appointment(
                id = entity.id,
                userId = entity.userId,
                serviceId = entity.serviceId,
                serviceName = entity.serviceName ?: "Veterinary Service",
                petName = entity.petName,
                petType = entity.petType,
                appointmentDate = entity.appointmentDate,
                status = statusEnum,
                notes = entity.notes
            )
        }
        Result.success(list)
    }

    override suspend fun getBookingById(id: Int): Result<Appointment> = withContext(Dispatchers.IO) {
        val entity = appointmentDao.getAppointmentById(id)
        if (entity != null) {
            val statusEnum = try { AppointmentStatus.valueOf(entity.status.uppercase()) } catch (_: Exception) { AppointmentStatus.PENDING }
            return@withContext Result.success(
                Appointment(
                    id = entity.id,
                    userId = entity.userId,
                    serviceId = entity.serviceId,
                    serviceName = entity.serviceName ?: "Veterinary Service",
                    petName = entity.petName,
                    petType = entity.petType,
                    appointmentDate = entity.appointmentDate,
                    status = statusEnum,
                    notes = entity.notes
                )
            )
        }
        Result.failure(Exception("Appointment not found"))
    }

    override suspend fun createBooking(bookingData: com.example.animalcaremalawi.domain.repository.BookingData): Result<Appointment> {
        return Result.failure(Exception("Use AppRepository.bookAppointment"))
    }

    override suspend fun approveBooking(bookingId: Int, adminId: Int): Result<Appointment> = withContext(Dispatchers.IO) {
        appointmentDao.updateAppointmentStatus(bookingId, "CONFIRMED")
        val apptEntity = appointmentDao.getAppointmentById(bookingId)

        if (apptEntity != null) {
            val userEntity = userDao.getLoggedInUser()
            val phone = userEntity?.phone ?: ""

            // Sync to Firebase
            FirebaseManager.syncAppointmentToFirebase(
                id = apptEntity.id,
                userId = apptEntity.userId,
                serviceId = apptEntity.serviceId,
                serviceName = apptEntity.serviceName ?: "Veterinary Service",
                petName = apptEntity.petName,
                petType = apptEntity.petType,
                appointmentDate = apptEntity.appointmentDate,
                status = "CONFIRMED",
                notes = apptEntity.notes
            )

            // Send TumaSend SMS to customer
            if (phone.isNotBlank()) {
                TumaSmsManager.sendSms(
                    phone = phone,
                    message = "Hello ${userEntity?.fullName ?: "Customer"}, your booking for ${apptEntity.petName} (${apptEntity.serviceName ?: "service"}) on ${apptEntity.appointmentDate} has been APPROVED! See you soon at Vet Connect Malawi."
                )
            }

            // Remote API call
            try {
                apiService.approveBooking(id = bookingId)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            val approvedAppt = Appointment(
                id = apptEntity.id,
                userId = apptEntity.userId,
                serviceId = apptEntity.serviceId,
                serviceName = apptEntity.serviceName ?: "Veterinary Service",
                petName = apptEntity.petName,
                petType = apptEntity.petType,
                appointmentDate = apptEntity.appointmentDate,
                status = AppointmentStatus.CONFIRMED,
                notes = apptEntity.notes
            )
            return@withContext Result.success(approvedAppt)
        }

        Result.failure(Exception("Booking not found"))
    }

    override suspend fun rejectBooking(bookingId: Int, adminId: Int, reason: String): Result<Appointment> = withContext(Dispatchers.IO) {
        appointmentDao.updateAppointmentStatus(bookingId, "REJECTED")
        val apptEntity = appointmentDao.getAppointmentById(bookingId)

        if (apptEntity != null) {
            val userEntity = userDao.getLoggedInUser()
            val phone = userEntity?.phone ?: ""

            // Sync to Firebase
            FirebaseManager.syncAppointmentToFirebase(
                id = apptEntity.id,
                userId = apptEntity.userId,
                serviceId = apptEntity.serviceId,
                serviceName = apptEntity.serviceName ?: "Veterinary Service",
                petName = apptEntity.petName,
                petType = apptEntity.petType,
                appointmentDate = apptEntity.appointmentDate,
                status = "REJECTED",
                notes = apptEntity.notes
            )

            // Send TumaSend SMS to customer
            if (phone.isNotBlank()) {
                TumaSmsManager.sendSms(
                    phone = phone,
                    message = "Hello ${userEntity?.fullName ?: "Customer"}, your booking for ${apptEntity.petName} (${apptEntity.serviceName ?: "service"}) has been REJECTED. Reason: $reason. Please contact us for assistance."
                )
            }

            // Remote API call
            try {
                apiService.rejectBooking(id = bookingId, reason = reason)
            } catch (e: Exception) {
                e.printStackTrace()
            }

            val rejectedAppt = Appointment(
                id = apptEntity.id,
                userId = apptEntity.userId,
                serviceId = apptEntity.serviceId,
                serviceName = apptEntity.serviceName ?: "Veterinary Service",
                petName = apptEntity.petName,
                petType = apptEntity.petType,
                appointmentDate = apptEntity.appointmentDate,
                status = AppointmentStatus.REJECTED,
                notes = apptEntity.notes,
                rejectionReason = reason
            )
            return@withContext Result.success(rejectedAppt)
        }

        Result.failure(Exception("Booking not found"))
    }

    override suspend fun completeBooking(bookingId: Int): Result<Appointment> = withContext(Dispatchers.IO) {
        appointmentDao.updateAppointmentStatus(bookingId, "COMPLETED")
        Result.success(
            Appointment(
                id = bookingId,
                userId = 1,
                serviceId = 1,
                serviceName = "Service",
                petName = "Pet",
                petType = "Dog",
                appointmentDate = "Today",
                status = AppointmentStatus.COMPLETED
            )
        )
    }

    override suspend fun cancelBooking(bookingId: Int): Result<Appointment> = withContext(Dispatchers.IO) {
        appointmentDao.updateAppointmentStatus(bookingId, "CANCELLED")
        Result.success(
            Appointment(
                id = bookingId,
                userId = 1,
                serviceId = 1,
                serviceName = "Service",
                petName = "Pet",
                petType = "Dog",
                appointmentDate = "Today",
                status = AppointmentStatus.CANCELLED
            )
        )
    }

    override suspend fun getPendingBookings(): Result<List<Appointment>> {
        return getAllBookings().map { list -> list.filter { it.status == AppointmentStatus.PENDING } }
    }

    override suspend fun getBookingsByStatus(status: String): Result<List<Appointment>> {
        val enumStatus = try { AppointmentStatus.valueOf(status.uppercase()) } catch (_: Exception) { AppointmentStatus.PENDING }
        return getAllBookings().map { list -> list.filter { it.status == enumStatus } }
    }
}
