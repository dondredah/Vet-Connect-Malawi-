package com.example.animalcaremalawi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animalcaremalawi.data.models.Report
import com.example.animalcaremalawi.domain.repository.BookingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminReportsViewModel @Inject constructor(
    private val bookingRepository: BookingRepository
) : ViewModel() {

    private val _reports = MutableStateFlow<List<Report>>(emptyList())
    val reports: StateFlow<List<Report>> = _reports.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    init {
        loadReports()
    }

    fun loadReports() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                // For now, use mock data
                _reports.value = getMockReports()
            } catch (e: Exception) {
                _errorMessage.value = e.message
                _reports.value = getMockReports()
            }

            _isLoading.value = false
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    private fun getMockReports(): List<Report> {
        return listOf(
            Report(
                id = 1,
                appointmentId = 1,
                reportType = "Veterinary Medical Report",
                content = "Diagnosis: Routine checkup - Healthy condition\nTreatment: Deworming administered\nPrescription: Vitamin supplements",
                generatedAt = "2026-10-24"
            ),
            Report(
                id = 2,
                appointmentId = 2,
                reportType = "Grooming Report",
                content = "Service: Full grooming including wash, cut, and nail trimming\nNotes: Pet was cooperative during entire process",
                generatedAt = "2026-10-23"
            ),
            Report(
                id = 3,
                appointmentId = 3,
                reportType = "Vaccination Report",
                content = "Vaccine: Rabies vaccine administered\nNext dose: 2027-10-22\nReactions: None observed",
                generatedAt = "2026-10-22"
            )
        )
    }
}
