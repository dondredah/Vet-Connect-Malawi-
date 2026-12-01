package com.example.animalcaremalawi.data.models

import com.google.gson.annotations.SerializedName

data class Service(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("name")
    val name: String,
    
    @SerializedName("description")
    val description: String,
    
    @SerializedName("price")
    val price: Double,
    
    @SerializedName("duration")
    val duration: Int,
    
    @SerializedName("image")
    val image: String?,

    @SerializedName("category")
    val category: String? = null,

    @SerializedName("is_active")
    val isActive: Boolean = true,
    
    @SerializedName("created_at")
    val createdAt: String? = null
)