package com.example.animalcaremalawi.domain.repository

import com.example.animalcaremalawi.data.models.User
import com.example.animalcaremalawi.sms.TumaOtpManager

interface AuthRepository {
    suspend fun login(email: String, password: String): Result<User>
    suspend fun register(fullName: String, email: String, phone: String, password: String): Result<User>
    suspend fun sendOtp(recipient: String): Result<TumaOtpManager.OtpResult>
    suspend fun verifyOtpAndLogin(recipient: String, otpId: String?, code: String, localFallbackCode: String?): Result<User>
    suspend fun logout()
    suspend fun getCurrentUser(): User?
    suspend fun saveAuthToken(token: String)
    suspend fun getAuthToken(): String?
    suspend fun clearAuthToken()
    suspend fun resendVerificationEmail(): Boolean
}
