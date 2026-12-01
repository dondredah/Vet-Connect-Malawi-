package com.example.animalcaremalawi.data.repository

import android.content.Context
import android.content.SharedPreferences
import com.example.animalcaremalawi.data.api.LoginRequest
import com.example.animalcaremalawi.data.api.RetrofitClient
import com.example.animalcaremalawi.data.models.User
import com.example.animalcaremalawi.domain.repository.AuthRepository
import com.example.animalcaremalawi.firebase.FirebaseManager
import com.example.animalcaremalawi.sms.TumaOtpManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AuthRepositoryImpl(
    private val context: Context,
    private val encryptedPrefs: SharedPreferences
) : AuthRepository {

    private val apiService = RetrofitClient.vetApiService
    private val existingRepo = AppRepository(context)

    companion object {
        private const val KEY_AUTH_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_ROLE = "user_role"
    }

    override suspend fun login(email: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        // Check Firebase Auth & Email Verification status for email logins
        if (email.contains("@") && !email.contains("admin", ignoreCase = true)) {
            val fbResult = FirebaseManager.loginWithFirebase(email, password)
            fbResult.onFailure { error ->
                if (error.message?.startsWith("VERIFY_EMAIL_REQUIRED") == true) {
                    return@withContext Result.failure(error)
                }
            }
        }

        try {
            val response = apiService.login(LoginRequest(email = email, password = password))
            if (response.isSuccessful && response.body()?.success == true) {
                val apiUser = response.body()?.user
                if (apiUser != null) {
                    saveAuthToken(response.body()?.token ?: "token_${apiUser.id}")
                    saveUserRole(apiUser.role.name)
                    existingRepo.login(email, password)
                    FirebaseManager.syncUserToFirebase(apiUser)
                    return@withContext Result.success(apiUser)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        val localResult = existingRepo.login(email, password)
        localResult.onSuccess { user ->
            saveAuthToken("token_${user.id}_${System.currentTimeMillis()}")
            saveUserRole(user.role.name)
            FirebaseManager.syncUserToFirebase(user)
        }
        return@withContext localResult
    }

    override suspend fun sendOtp(recipient: String): Result<TumaOtpManager.OtpResult> = withContext(Dispatchers.IO) {
        try {
            val otpResult = TumaOtpManager.sendOtp(recipient)
            if (otpResult.success) {
                return@withContext Result.success(otpResult)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        try {
            val response = apiService.sendOtpApi(
                com.example.animalcaremalawi.data.api.OtpSendRequest(
                    action = "send_otp",
                    recipient = recipient
                )
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val body = response.body()!!
                return@withContext Result.success(
                    TumaOtpManager.OtpResult(
                        success = true,
                        otpId = body.otpId,
                        channel = body.channel,
                        expiresAt = body.expiresAt,
                        localFallbackCode = body.localCode,
                        message = body.message
                    )
                )
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        Result.failure(Exception("Failed to dispatch OTP code. Please try again."))
    }

    override suspend fun verifyOtpAndLogin(
        recipient: String,
        otpId: String?,
        code: String,
        localFallbackCode: String?
    ): Result<User> = withContext(Dispatchers.IO) {
        val isValid = TumaOtpManager.verifyOtp(otpId, recipient, code, localFallbackCode)
        if (isValid) {
            val loginRes = existingRepo.login(recipient, "otp_verified")
            loginRes.onSuccess { user ->
                saveAuthToken("token_otp_${user.id}_${System.currentTimeMillis()}")
                saveUserRole(user.role.name)
                FirebaseManager.syncUserToFirebase(user)
            }
            return@withContext loginRes
        }

        try {
            val response = apiService.verifyOtpApi(
                com.example.animalcaremalawi.data.api.VetOtpVerifyRequest(
                    action = "verify_otp",
                    recipient = recipient,
                    otp_id = otpId ?: "",
                    code = code
                )
            )
            if (response.isSuccessful && response.body()?.success == true) {
                val apiUser = response.body()?.user
                if (apiUser != null) {
                    saveAuthToken(response.body()?.token ?: "token_otp_${apiUser.id}")
                    saveUserRole(apiUser.role.name)
                    existingRepo.login(recipient, "otp_verified")
                    FirebaseManager.syncUserToFirebase(apiUser)
                    return@withContext Result.success(apiUser)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        Result.failure(Exception("Invalid OTP verification code. Please try again."))
    }

    override suspend fun register(fullName: String, email: String, phone: String, password: String): Result<User> = withContext(Dispatchers.IO) {
        val localResult = existingRepo.register(fullName, email, phone, password)
        localResult.onSuccess { user ->
            saveAuthToken("token_${user.id}_${System.currentTimeMillis()}")
            saveUserRole(user.role.name)
            FirebaseManager.registerWithFirebase(fullName, email, phone, password)
        }
        return@withContext localResult
    }

    override suspend fun resendVerificationEmail(): Boolean {
        return FirebaseManager.resendVerificationEmail()
    }

    override suspend fun logout() {
        existingRepo.logout()
        clearAuthToken()
    }

    override suspend fun getCurrentUser(): User? {
        return existingRepo.getLoggedInUser()
    }

    override suspend fun saveAuthToken(token: String) {
        encryptedPrefs.edit().putString(KEY_AUTH_TOKEN, token).apply()
    }

    override suspend fun getAuthToken(): String? {
        return encryptedPrefs.getString(KEY_AUTH_TOKEN, null)
    }

    override suspend fun clearAuthToken() {
        encryptedPrefs.edit().remove(KEY_AUTH_TOKEN).remove(KEY_USER_ID).remove(KEY_USER_ROLE).apply()
    }

    private fun saveUserRole(role: String) {
        encryptedPrefs.edit().putString(KEY_USER_ROLE, role).apply()
    }

    suspend fun getUserRole(): String? {
        return encryptedPrefs.getString(KEY_USER_ROLE, null)
    }
}
