package com.example.animalcaremalawi.data.models

import android.os.Parcelable
import com.google.gson.annotations.SerializedName
import kotlinx.parcelize.Parcelize

@Parcelize
data class User(
    @SerializedName("id")
    val id: Int,
    
    @SerializedName("full_name")
    val fullName: String,
    
    @SerializedName("email")
    val email: String,
    
    @SerializedName("phone")
    val phone: String,
    
    @SerializedName("role")
    val role: UserRole = UserRole.USER,
    
    @SerializedName("status")
    val status: UserStatus = UserStatus.ACTIVE,
    
    @SerializedName("last_login")
    val lastLogin: String? = null,
    
    @SerializedName("created_at")
    val createdAt: String? = null,

    @SerializedName("password")
    val password: String? = null
) : Parcelable

enum class UserRole {
    @SerializedName("user")
    USER,
    
    @SerializedName("admin")
    ADMIN
}

enum class UserStatus {
    @SerializedName("active")
    ACTIVE,
    
    @SerializedName("suspended")
    SUSPENDED
}