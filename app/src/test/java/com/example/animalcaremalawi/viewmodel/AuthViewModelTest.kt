package com.example.animalcaremalawi.viewmodel

import com.example.animalcaremalawi.data.models.User
import com.example.animalcaremalawi.data.models.UserRole
import com.example.animalcaremalawi.domain.repository.AuthRepository
import com.example.animalcaremalawi.domain.usecase.LoginUseCase
import com.example.animalcaremalawi.notification.NotificationManager
import com.example.animalcaremalawi.sms.TumaOtpManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class FakeAuthRepository : AuthRepository {
    var shouldReturnError = false
    var loggedInUser: User? = null

    override suspend fun login(email: String, password: String): Result<User> {
        return if (shouldReturnError) {
            Result.failure(Exception("Invalid credentials"))
        } else {
            val user = User(
                id = 1,
                fullName = "Test User",
                email = email,
                phone = "+265 99 123 4567",
                role = UserRole.USER
            )
            loggedInUser = user
            Result.success(user)
        }
    }

    override suspend fun register(fullName: String, email: String, phone: String, password: String): Result<User> {
        val user = User(id = 2, fullName = fullName, email = email, phone = phone, role = UserRole.USER)
        loggedInUser = user
        return Result.success(user)
    }

    override suspend fun sendOtp(recipient: String): Result<TumaOtpManager.OtpResult> {
        return Result.success(TumaOtpManager.OtpResult(success = true, message = "OTP Sent"))
    }

    override suspend fun verifyOtpAndLogin(recipient: String, otpId: String?, code: String, localFallbackCode: String?): Result<User> {
        val user = User(id = 3, fullName = "OTP User", email = recipient, phone = recipient, role = UserRole.USER)
        loggedInUser = user
        return Result.success(user)
    }

    override suspend fun logout() {
        loggedInUser = null
    }

    override suspend fun getCurrentUser(): User? = loggedInUser
    override suspend fun saveAuthToken(token: String) {}
    override suspend fun getAuthToken(): String? = null
    override suspend fun clearAuthToken() {}
    override suspend fun resendVerificationEmail(): Boolean = true
}

class FakeNotificationManager : NotificationManager(null) {
    override fun showRegistrationNotification(title: String, message: String) {
        // No-op for unit test execution
    }
}

@ExperimentalCoroutinesApi
class AuthViewModelTest {

    private lateinit var viewModel: AuthViewModel
    private lateinit var fakeAuthRepository: FakeAuthRepository
    private val testDispatcher = StandardTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        fakeAuthRepository = FakeAuthRepository()
        val loginUseCase = LoginUseCase(fakeAuthRepository)
        val notificationManager = FakeNotificationManager()

        viewModel = AuthViewModel(fakeAuthRepository, loginUseCase, notificationManager)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `login with valid credentials should succeed`() = runTest {
        fakeAuthRepository.shouldReturnError = false
        viewModel.login("test@example.com", "password")
        testScheduler.advanceUntilIdle()

        assertNotNull(viewModel.currentUser.value)
        assertEquals("test@example.com", viewModel.currentUser.value?.email)
        assertEquals(UserRole.USER, viewModel.userRole.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun `login with invalid credentials should fail`() = runTest {
        fakeAuthRepository.shouldReturnError = true
        viewModel.login("test@example.com", "wrongpassword")
        testScheduler.advanceUntilIdle()

        assertNull(viewModel.currentUser.value)
        assertEquals("Invalid credentials", viewModel.errorMessage.value)
        assertFalse(viewModel.isLoading.value)
    }

    @Test
    fun `logout should clear user state`() = runTest {
        viewModel.login("test@example.com", "password")
        testScheduler.advanceUntilIdle()
        assertNotNull(viewModel.currentUser.value)

        viewModel.logout()
        testScheduler.advanceUntilIdle()

        assertNull(viewModel.currentUser.value)
        assertEquals(UserRole.USER, viewModel.userRole.value)
    }
}
