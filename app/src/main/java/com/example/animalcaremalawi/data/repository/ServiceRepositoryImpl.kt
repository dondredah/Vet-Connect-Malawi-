package com.example.animalcaremalawi.data.repository

import android.content.Context
import com.example.animalcaremalawi.data.models.Service
import com.example.animalcaremalawi.domain.repository.ServiceRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ServiceRepositoryImpl(private val context: Context) : ServiceRepository {
    private val existingRepo = AppRepository(context)

    override suspend fun getAllServices(): Result<List<Service>> = withContext(Dispatchers.IO) {
        try {
            val services = existingRepo.getServicesFlow()
            Result.success(emptyList()) // TODO: Convert Flow to List
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getServiceById(id: Int): Result<Service> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun createService(service: com.example.animalcaremalawi.domain.repository.ServiceData): Result<Service> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun updateService(id: Int, service: com.example.animalcaremalawi.domain.repository.ServiceData): Result<Service> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun deleteService(id: Int): Result<Unit> {
        return Result.failure(Exception("Not implemented yet"))
    }

    override suspend fun updateServiceOrder(services: List<Service>): Result<Unit> {
        return Result.failure(Exception("Not implemented yet"))
    }
}
