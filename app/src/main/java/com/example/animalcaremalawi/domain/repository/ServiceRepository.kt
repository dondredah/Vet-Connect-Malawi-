package com.example.animalcaremalawi.domain.repository

import com.example.animalcaremalawi.data.models.Service

interface ServiceRepository {
    suspend fun getAllServices(): Result<List<Service>>
    suspend fun getServiceById(id: Int): Result<Service>
    suspend fun createService(service: ServiceData): Result<Service>
    suspend fun updateService(id: Int, service: ServiceData): Result<Service>
    suspend fun deleteService(id: Int): Result<Unit>
    suspend fun updateServiceOrder(services: List<Service>): Result<Unit>
}

data class ServiceData(
    val name: String,
    val description: String,
    val price: Double,
    val duration: Int,
    val category: String,
    val imageUrl: String? = null,
    val isActive: Boolean = true
)
