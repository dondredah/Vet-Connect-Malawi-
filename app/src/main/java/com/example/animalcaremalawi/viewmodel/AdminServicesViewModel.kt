package com.example.animalcaremalawi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animalcaremalawi.data.models.Service
import com.example.animalcaremalawi.domain.repository.ServiceRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminServicesViewModel @Inject constructor(
    private val serviceRepository: ServiceRepository
) : ViewModel() {

    private val _services = MutableStateFlow<List<Service>>(emptyList())
    val services: StateFlow<List<Service>> = _services.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    init {
        loadServices()
    }

    fun loadServices() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val result = serviceRepository.getAllServices()
                result.onSuccess { services ->
                    _services.value = services
                }.onFailure { error ->
                    _errorMessage.value = error.message
                    _services.value = getMockServices()
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
                _services.value = getMockServices()
            }

            _isLoading.value = false
        }
    }

    fun createService(serviceData: com.example.animalcaremalawi.domain.repository.ServiceData) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = serviceRepository.createService(serviceData)
                result.onSuccess {
                    _successMessage.value = "Service created successfully"
                    loadServices()
                }.onFailure { error ->
                    _errorMessage.value = error.message
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
            _isLoading.value = false
        }
    }

    fun updateService(id: Int, serviceData: com.example.animalcaremalawi.domain.repository.ServiceData) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = serviceRepository.updateService(id, serviceData)
                result.onSuccess {
                    _successMessage.value = "Service updated successfully"
                    loadServices()
                }.onFailure { error ->
                    _errorMessage.value = error.message
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
            _isLoading.value = false
        }
    }

    fun deleteService(id: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = serviceRepository.deleteService(id)
                result.onSuccess {
                    _successMessage.value = "Service deleted successfully"
                    loadServices()
                }.onFailure { error ->
                    _errorMessage.value = error.message
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
            _isLoading.value = false
        }
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    private fun getMockServices(): List<Service> {
        return listOf(
            Service(
                id = 1,
                name = "Deworming Treatment",
                description = "Comprehensive deworming treatment for dogs, cats, and domestic animals",
                price = 15000.0,
                duration = 30,
                category = "General Care",
                image = null
            ),
            Service(
                id = 2,
                name = "Pet Grooming",
                description = "Complete washing, hair styling, nail trimming, and ear cleaning",
                price = 25000.0,
                duration = 60,
                category = "Grooming",
                image = null
            ),
            Service(
                id = 3,
                name = "Spay & Neuter Surgery",
                description = "Safe and professional surgical spaying or neutering",
                price = 45000.0,
                duration = 90,
                category = "Surgery",
                image = null
            ),
            Service(
                id = 4,
                name = "Vaccinations",
                description = "Annual core vaccinations protecting against rabies and parvovirus",
                price = 20000.0,
                duration = 30,
                category = "Vaccination",
                image = null
            ),
            Service(
                id = 5,
                name = "Emergency Care",
                description = "Rapid response treatment for trauma, poisoning, or sudden illness",
                price = 50000.0,
                duration = 60,
                category = "Emergency",
                image = null
            )
        )
    }
}
