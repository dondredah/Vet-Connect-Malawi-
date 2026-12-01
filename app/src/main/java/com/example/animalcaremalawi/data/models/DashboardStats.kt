package com.example.animalcaremalawi.data.models

import com.google.gson.annotations.SerializedName

data class DashboardStats(
    @SerializedName("total_bookings")
    val totalBookings: Int,
    
    @SerializedName("pending_approvals")
    val pendingApprovals: Int,
    
    @SerializedName("confirmed_today")
    val confirmedToday: Int,
    
    @SerializedName("total_revenue")
    val totalRevenue: Double,
    
    @SerializedName("registered_users")
    val registeredUsers: Int,
    
    @SerializedName("active_services")
    val activeServices: Int,
    
    @SerializedName("revenue_trend")
    val revenueTrend: List<Double>? = null,
    
    @SerializedName("bookings_by_status")
    val bookingsByStatus: Map<String, Int>? = null,
    
    @SerializedName("popular_services")
    val popularServices: List<ServiceStats>? = null,
    
    @SerializedName("payment_methods")
    val paymentMethods: Map<String, Double>? = null
)

data class ServiceStats(
    @SerializedName("service_name")
    val serviceName: String,
    
    @SerializedName("booking_count")
    val bookingCount: Int,
    
    @SerializedName("revenue")
    val revenue: Double
)
