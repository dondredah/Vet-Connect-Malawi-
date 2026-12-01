package com.example.animalcaremalawi.data.repository

import android.content.Context
import com.example.animalcaremalawi.data.models.User
import com.example.animalcaremalawi.domain.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UserRepositoryImpl(private val context: Context) : UserRepository {
    override suspend fun getAllUsers(): Result<List<User>> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun getUserById(id: Int): Result<User> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun suspendUser(userId: Int): Result<User> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun activateUser(userId: Int): Result<User> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun promoteToAdmin(userId: Int): Result<User> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun resetPassword(userId: Int): Result<Unit> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun deleteUser(userId: Int): Result<Unit> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun getUserStats(): Result<com.example.animalcaremalawi.domain.repository.UserStats> {
        return Result.failure(Exception("Not implemented yet"))
    }
}
