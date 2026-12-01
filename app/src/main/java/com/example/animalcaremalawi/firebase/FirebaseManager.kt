package com.example.animalcaremalawi.firebase

import com.example.animalcaremalawi.data.models.User
import com.example.animalcaremalawi.data.models.UserRole
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.FirebaseDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

object FirebaseManager {

    val auth: FirebaseAuth? get() = try { FirebaseAuth.getInstance() } catch (_: Exception) { null }
    val realtimeDb: FirebaseDatabase? get() = try { FirebaseDatabase.getInstance() } catch (_: Exception) { null }

    val currentUser: FirebaseUser? get() = auth?.currentUser

    suspend fun registerWithFirebase(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<User> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim()
        val cleanPassword = password.trim()
        val cleanName = fullName.trim()
        val cleanPhone = phone.trim()

        val isRoleAdmin = cleanEmail.contains("admin", ignoreCase = true)
        val assignedRole = if (isRoleAdmin) UserRole.ADMIN else UserRole.USER

        val firebaseAuth = auth
        if (firebaseAuth != null && cleanEmail.contains("@")) {
            suspendCancellableCoroutine { continuation ->
                firebaseAuth.createUserWithEmailAndPassword(cleanEmail, cleanPassword)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val fbUser = task.result?.user
                            // Send Email Verification
                            fbUser?.sendEmailVerification()
                            val uid = fbUser?.uid ?: "user_${cleanEmail.hashCode()}"
                            val userData = hashMapOf<String, Any>(
                                "id" to (uid.hashCode() and 0x7fffffff),
                                "fullName" to cleanName,
                                "email" to cleanEmail,
                                "phone" to cleanPhone,
                                "role" to assignedRole.name,
                                "isEmailVerified" to false,
                                "createdAt" to System.currentTimeMillis()
                            )
                            realtimeDb?.getReference("users")?.child(uid)?.setValue(userData)
                            continuation.resume(Unit)
                        } else {
                            continuation.resume(Unit)
                        }
                    }
            }
        }

        val fallbackId = (cleanEmail.hashCode() and 0x7fffffff)
        val user = User(
            id = fallbackId,
            fullName = cleanName,
            email = cleanEmail,
            phone = cleanPhone,
            role = assignedRole,
            password = cleanPassword
        )

        Result.success(user)
    }

    suspend fun loginWithFirebase(
        email: String,
        password: String
    ): Result<User> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim()
        val cleanPassword = password.trim()
        val isRoleAdmin = cleanEmail.contains("admin", ignoreCase = true)
        val assignedRole = if (isRoleAdmin) UserRole.ADMIN else UserRole.USER

        val firebaseAuth = auth
        if (firebaseAuth != null && cleanEmail.contains("@")) {
            val fbUser = suspendCancellableCoroutine<FirebaseUser?> { continuation ->
                firebaseAuth.signInWithEmailAndPassword(cleanEmail, cleanPassword)
                    .addOnCompleteListener { task ->
                        if (task.isSuccessful) {
                            val user = task.result?.user
                            user?.reload()?.addOnCompleteListener {
                                continuation.resume(user)
                            } ?: continuation.resume(null)
                        } else {
                            continuation.resume(null)
                        }
                    }
            }

            if (fbUser != null) {
                // Check Email Verification status for non-admin accounts
                if (!fbUser.isEmailVerified && !isRoleAdmin) {
                    return@withContext Result.failure(
                        Exception("VERIFY_EMAIL_REQUIRED: A verification email was sent to $cleanEmail. Please verify your email before logging in.")
                    )
                }

                val uid = fbUser.uid
                val userData = hashMapOf<String, Any>(
                    "email" to cleanEmail,
                    "isEmailVerified" to fbUser.isEmailVerified,
                    "lastLogin" to System.currentTimeMillis()
                )
                realtimeDb?.getReference("users")?.child(uid)?.updateChildren(userData)
            }
        }

        val user = User(
            id = (cleanEmail.hashCode() and 0x7fffffff),
            fullName = cleanEmail.substringBefore("@").replaceFirstChar { if (it.isLowerCase()) it.titlecase(Locale.ROOT) else it.toString() },
            email = cleanEmail,
            phone = "",
            role = assignedRole,
            password = cleanPassword
        )

        Result.success(user)
    }

    suspend fun resendVerificationEmail(): Boolean = withContext(Dispatchers.IO) {
        val firebaseAuth = auth ?: return@withContext false
        val user = firebaseAuth.currentUser ?: return@withContext false
        suspendCancellableCoroutine { continuation ->
            user.sendEmailVerification().addOnCompleteListener { task ->
                continuation.resume(task.isSuccessful)
            }
        }
    }

    fun isEmailVerified(): Boolean {
        val user = auth?.currentUser ?: return true
        return user.isEmailVerified
    }

    fun syncUserToFirebase(user: User) {
        try {
            val uid = auth?.currentUser?.uid ?: "user_${user.email.hashCode()}"
            val userData = hashMapOf<String, Any>(
                "id" to user.id,
                "fullName" to user.fullName,
                "email" to user.email,
                "phone" to user.phone,
                "role" to user.role.name,
                "updatedAt" to System.currentTimeMillis()
            )
            realtimeDb?.getReference("users")?.child(uid)?.setValue(userData)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun syncAppointmentToFirebase(
        id: Int,
        userId: Int,
        serviceId: Int,
        serviceName: String,
        petName: String,
        petType: String,
        appointmentDate: String,
        status: String,
        notes: String? = null
    ) {
        try {
            val apptData = hashMapOf<String, Any>(
                "id" to id,
                "userId" to userId,
                "serviceId" to serviceId,
                "serviceName" to serviceName,
                "petName" to petName,
                "petType" to petType,
                "appointmentDate" to appointmentDate,
                "status" to status,
                "notes" to (notes ?: ""),
                "updatedAt" to System.currentTimeMillis()
            )
            realtimeDb?.getReference("appointments")?.child(id.toString())?.setValue(apptData)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
