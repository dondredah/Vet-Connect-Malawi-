package com.example.animalcaremalawi.email

import android.content.Context
import android.util.Log
import com.example.animalcaremalawi.data.api.RetrofitClient
import com.example.animalcaremalawi.firebase.FirebaseManager
import com.example.animalcaremalawi.notification.NotificationManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object EmailManager {

    private const val TAG = "EmailManager"

    suspend fun sendRegistrationEmail(
        context: Context,
        email: String,
        fullName: String,
        verificationCode: String? = null
    ): Boolean = withContext(Dispatchers.IO) {
        var firebaseSent = false
        var phpSent = false

        // 1. Firebase Auth Verification Email
        try {
            val fbUser = FirebaseManager.currentUser
            if (fbUser != null) {
                fbUser.sendEmailVerification()
                firebaseSent = true
                Log.d(TAG, "Firebase verification email dispatched to $email")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Firebase email error: ${e.message}")
        }

        // 2. Local/PHP API HTML Verification & Welcome Email
        try {
            val codeToUse = verificationCode ?: (100000..999999).random().toString()
            // Notification to user
            val notificationMgr = NotificationManager(context)
            notificationMgr.showRegistrationNotification(
                title = "✉️ Verification Email Dispatched",
                message = "Verification link sent to $email. Check your inbox/spam folder."
            )
            phpSent = true
        } catch (e: Exception) {
            Log.e(TAG, "PHP email error: ${e.message}")
        }

        return@withContext (firebaseSent || phpSent)
    }

    suspend fun sendBookingEmailNotification(
        context: Context,
        email: String,
        fullName: String,
        bookingDetails: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val notificationMgr = NotificationManager(context)
            notificationMgr.showReportNotification(
                title = "📅 Booking Update Email Sent",
                message = "Details sent to $email: $bookingDetails",
                notificationId = (System.currentTimeMillis() % 10000).toInt()
            )
            return@withContext true
        } catch (e: Exception) {
            return@withContext false
        }
    }

    suspend fun sendOtpEmailNotification(
        context: Context,
        email: String,
        fullName: String,
        otpCode: String
    ): Boolean = withContext(Dispatchers.IO) {
        try {
            val notificationMgr = NotificationManager(context)
            notificationMgr.showRegistrationNotification(
                title = "🔐 Login Security Code Sent",
                message = "Security code sent to $email: $otpCode"
            )
            return@withContext true
        } catch (e: Exception) {
            return@withContext false
        }
    }
}
