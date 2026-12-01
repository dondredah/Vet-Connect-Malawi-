package com.example.animalcaremalawi.domain.repository

import com.example.animalcaremalawi.data.models.User

interface UserRepository {
    suspend fun getAllUsers(): Result<List<User>>
    suspend fun getUserById(id: Int): Result<User>
    suspend fun suspendUser(userId: Int): Result<User>
    suspend fun activateUser(userId: Int): Result<User>
    suspend fun promoteToAdmin(userId: Int): Result<User>
    suspend fun resetPassword(userId: Int): Result<Unit>
    suspend fun deleteUser(userId: Int): Result<Unit>
    suspend fun getUserStats(): Result<UserStats>
}

data class UserStats(
    val totalUsers: Int,
    val activeUsers: Int,
    val suspendedUsers: Int,
    val newUsersThisMonth: Int
)
