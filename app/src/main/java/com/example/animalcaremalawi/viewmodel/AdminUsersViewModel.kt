package com.example.animalcaremalawi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.animalcaremalawi.data.models.User
import com.example.animalcaremalawi.data.models.UserStatus
import com.example.animalcaremalawi.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminUsersViewModel @Inject constructor(
    private val userRepository: UserRepository
) : ViewModel() {

    private val _users = MutableStateFlow<List<User>>(emptyList())
    val users: StateFlow<List<User>> = _users.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    init {
        loadUsers()
    }

    fun loadUsers() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val result = userRepository.getAllUsers()
                result.onSuccess { users ->
                    _users.value = users
                }.onFailure { error ->
                    _errorMessage.value = error.message
                    _users.value = getMockUsers()
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
                _users.value = getMockUsers()
            }

            _isLoading.value = false
        }
    }

    fun suspendUser(userId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = userRepository.suspendUser(userId)
                result.onSuccess {
                    _successMessage.value = "User suspended successfully"
                    loadUsers()
                }.onFailure { error ->
                    _errorMessage.value = error.message
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
            _isLoading.value = false
        }
    }

    fun activateUser(userId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = userRepository.activateUser(userId)
                result.onSuccess {
                    _successMessage.value = "User activated successfully"
                    loadUsers()
                }.onFailure { error ->
                    _errorMessage.value = error.message
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
            _isLoading.value = false
        }
    }

    fun promoteToAdmin(userId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = userRepository.promoteToAdmin(userId)
                result.onSuccess {
                    _successMessage.value = "User promoted to admin"
                    loadUsers()
                }.onFailure { error ->
                    _errorMessage.value = error.message
                }
            } catch (e: Exception) {
                _errorMessage.value = e.message
            }
            _isLoading.value = false
        }
    }

    fun deleteUser(userId: Int) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val result = userRepository.deleteUser(userId)
                result.onSuccess {
                    _successMessage.value = "User deleted successfully"
                    loadUsers()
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

    private fun getMockUsers(): List<User> {
        return listOf(
            User(
                id = 1,
                fullName = "John Doe",
                email = "john@example.com",
                phone = "+265 99 123 4567",
                role = com.example.animalcaremalawi.data.models.UserRole.USER,
                status = UserStatus.ACTIVE,
                createdAt = "2026-01-15"
            ),
            User(
                id = 2,
                fullName = "Jane Smith",
                email = "jane@example.com",
                phone = "+265 99 234 5678",
                role = com.example.animalcaremalawi.data.models.UserRole.USER,
                status = UserStatus.ACTIVE,
                createdAt = "2026-02-20"
            ),
            User(
                id = 3,
                fullName = "Mike Johnson",
                email = "mike@example.com",
                phone = "+265 99 345 6789",
                role = com.example.animalcaremalawi.data.models.UserRole.ADMIN,
                status = UserStatus.ACTIVE,
                createdAt = "2026-01-10"
            ),
            User(
                id = 4,
                fullName = "Sarah Williams",
                email = "sarah@example.com",
                phone = "+265 99 456 7890",
                role = com.example.animalcaremalawi.data.models.UserRole.USER,
                status = UserStatus.SUSPENDED,
                createdAt = "2026-03-05"
            )
        )
    }
}
