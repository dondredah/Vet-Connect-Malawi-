package com.example.animalcaremalawi.navigation

import kotlinx.serialization.Serializable

// Auth Routes
@Serializable
object SplashRoute

@Serializable
object OnboardingRoute

@Serializable
object LoginRoute

@Serializable
object PasswordLoginRoute

@Serializable
object RegisterRoute

// User Routes
@Serializable
object UserHomeRoute

@Serializable
object UserBookRoute

@Serializable
object UserBookingsRoute

@Serializable
object UserReportsRoute

@Serializable
object UserProfileRoute

@Serializable
object MlDiagnosisRoute

@Serializable
object AnimalSoundRecorderRoute

@Serializable
data class BookingDetailRoute(val bookingId: Int)

@Serializable
data class ReportDetailRoute(val reportId: Int)

// Admin Routes
@Serializable
object AdminDashboardRoute

@Serializable
object AdminBookingsRoute

@Serializable
object AdminUsersRoute

@Serializable
object AdminServicesRoute

@Serializable
object AdminPaymentsRoute

@Serializable
object AdminReportsRoute

@Serializable
object AdminSettingsRoute

@Serializable
data class AdminBookingDetailRoute(val bookingId: Int)

@Serializable
data class AdminUserDetailRoute(val userId: Int)

@Serializable
data class AdminServiceDetailRoute(val serviceId: Int)
