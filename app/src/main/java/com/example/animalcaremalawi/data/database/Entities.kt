package com.example.animalcaremalawi.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.animalcaremalawi.data.models.AppointmentStatus
import com.example.animalcaremalawi.data.models.PaymentMethod
import com.example.animalcaremalawi.data.models.PaymentStatus

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val fullName: String,
    val email: String,
    val phone: String,
    val password: String = "",
    val isLoggedIn: Boolean = false,
    val isSynced: Boolean = true
)

@Entity(tableName = "services")
data class ServiceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val description: String,
    val price: Double,
    val duration: Int,
    val category: String = "General Care",
    val image: String? = null
)

@Entity(tableName = "appointments")
data class AppointmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val userId: Int,
    val serviceId: Int,
    val serviceName: String? = null,
    val petName: String,
    val petType: String,
    val appointmentDate: String,
    val status: String = "PENDING", // PENDING, CONFIRMED, COMPLETED, CANCELLED
    val notes: String? = null,
    val isSynced: Boolean = false
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val appointmentId: Int,
    val amount: Double,
    val paymentMethod: String, // AIRTEL_MONEY, TNM_MPAMBA, CREDIT_CARD, CASH
    val status: String = "PENDING", // PENDING, COMPLETED, FAILED, REFUNDED
    val paymentDate: String = "",
    val isSynced: Boolean = false
)

@Entity(tableName = "reports")
data class ReportEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val appointmentId: Int,
    val petName: String,
    val diagnosis: String,
    val treatment: String,
    val prescription: String,
    val vetNotes: String,
    val reportDate: String,
    val isSynced: Boolean = true
)
