package com.example.animalcaremalawi.data.models

import com.google.gson.annotations.SerializedName

data class Report(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("appointment_id")
    val appointmentId: Int,
    
    @SerializedName("report_type")
    val reportType: String,
    
    @SerializedName("content")
    val content: String,
    
    @SerializedName("generated_at")
    val generatedAt: String? = null
)