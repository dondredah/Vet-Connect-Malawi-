package com.example.animalcaremalawi.data.models

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class Appointment(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("user_id")
    val userId: Int,
    
    @SerializedName("service_id")
    val serviceId: Int,
    
    @SerializedName("service_name")
    val serviceName: String? = null,
    
    @SerializedName("pet_name")
    val petName: String,
    
    @SerializedName("pet_type")
    val petType: String,
    
    @SerializedName("appointment_date")
    val appointmentDate: String,
    
    @SerializedName("status")
    val status: AppointmentStatus,
    
    @SerializedName("notes")
    val notes: String? = null,
    
    @SerializedName("rejection_reason")
    val rejectionReason: String? = null,
    
    @SerializedName("approved_by")
    val approvedBy: Int? = null,
    
    @SerializedName("approved_at")
    val approvedAt: String? = null,
    
    @SerializedName("completed_at")
    val completedAt: String? = null,
    
    @SerializedName("created_at")
    val createdAt: String? = null
) : Parcelable

enum class AppointmentStatus {
    @SerializedName("pending")
    PENDING,
    
    @SerializedName("confirmed")
    CONFIRMED,
    
    @SerializedName("completed")
    COMPLETED,
    
    @SerializedName("cancelled")
    CANCELLED,
    
    @SerializedName("rejected")
    REJECTED
}