package com.example.animalcaremalawi.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.example.animalcaremalawi.data.models.UserRole
import com.example.animalcaremalawi.ui.admin.bookings.AdminBookingsScreen
import com.example.animalcaremalawi.ui.admin.dashboard.AdminDashboardScreen
import com.example.animalcaremalawi.ui.admin.payments.AdminPaymentsScreen
import com.example.animalcaremalawi.ui.admin.reports.AdminReportsScreen
import com.example.animalcaremalawi.ui.admin.services.AdminServicesScreen
import com.example.animalcaremalawi.ui.admin.settings.AdminSettingsScreen
import com.example.animalcaremalawi.ui.admin.users.AdminUsersScreen
import com.example.animalcaremalawi.ui.screens.AnimalSoundRecorderScreen
import com.example.animalcaremalawi.ui.screens.AppointmentsScreen
import com.example.animalcaremalawi.ui.screens.BookingScreen
import com.example.animalcaremalawi.ui.screens.ContactScreen
import com.example.animalcaremalawi.ui.screens.LoginScreen
import com.example.animalcaremalawi.ui.screens.MlDiagnosisScreen
import com.example.animalcaremalawi.ui.screens.ModernHomeScreen
import com.example.animalcaremalawi.ui.screens.ModernLoginScreen
import com.example.animalcaremalawi.ui.screens.RegisterScreen
import com.example.animalcaremalawi.ui.screens.ReportScreen
import com.example.animalcaremalawi.ui.screens.SplashScreen
import com.example.animalcaremalawi.viewmodel.AuthViewModel
import com.example.animalcaremalawi.viewmodel.MainViewModel

@Composable
fun RootNavGraph(
    navController: NavHostController,
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val userRole by authViewModel.userRole.collectAsState()

    NavHost(
        navController = navController,
        startDestination = SplashRoute
    ) {
        composable<SplashRoute> {
            SplashScreen(
                onNavigateToHome = {
                    navController.navigate(LoginRoute) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }

        composable<LoginRoute> {
            val otpUiState by authViewModel.otpUiState.collectAsState()

            LaunchedEffect(currentUser, userRole) {
                if (currentUser != null) {
                    when (userRole) {
                        UserRole.ADMIN -> {
                            navController.navigate(AdminDashboardRoute) {
                                popUpTo(LoginRoute) { inclusive = true }
                            }
                        }
                        UserRole.USER -> {
                            navController.navigate(UserHomeRoute) {
                                popUpTo(LoginRoute) { inclusive = true }
                            }
                        }
                    }
                }
            }

            ModernLoginScreen(
                otpUiState = otpUiState,
                onSendOtp = { phone ->
                    authViewModel.requestOtp(phone)
                },
                onVerifyOtp = { otpInfo, code ->
                    authViewModel.verifyOtp(otpInfo, code)
                },
                onResetOtp = {
                    authViewModel.resetOtpState()
                },
                onPasswordLogin = {
                    navController.navigate(PasswordLoginRoute)
                },
                onRegister = {
                    navController.navigate(RegisterRoute)
                }
            )
        }

        composable<PasswordLoginRoute> {
            val errorMessage by authViewModel.errorMessage.collectAsState()
            val resendMessage by authViewModel.resendMessage.collectAsState()

            LaunchedEffect(currentUser, userRole) {
                if (currentUser != null) {
                    when (userRole) {
                        UserRole.ADMIN -> {
                            navController.navigate(AdminDashboardRoute) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                        UserRole.USER -> {
                            navController.navigate(UserHomeRoute) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                }
            }

            LoginScreen(
                onBackClick = { navController.popBackStack() },
                onLoginSuccess = { email, password ->
                    authViewModel.login(email, password)
                },
                onNavigateToRegister = {
                    navController.navigate(RegisterRoute)
                },
                onResendVerification = {
                    authViewModel.resendVerificationEmail()
                },
                errorMessage = errorMessage,
                resendMessage = resendMessage,
                onClearError = { authViewModel.clearError() },
                onClearResendMessage = { authViewModel.clearResendMessage() }
            )
        }

        composable<RegisterRoute> {
            LaunchedEffect(currentUser, userRole) {
                if (currentUser != null) {
                    when (userRole) {
                        UserRole.ADMIN -> {
                            navController.navigate(AdminDashboardRoute) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                        UserRole.USER -> {
                            navController.navigate(UserHomeRoute) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                }
            }

            RegisterScreen(
                onBackClick = { navController.popBackStack() },
                onRegisterSuccess = { fullName, email, phone, password ->
                    authViewModel.register(fullName, email, phone, password)
                },
                onNavigateToLogin = {
                    navController.navigate(LoginRoute) {
                        popUpTo(RegisterRoute) { inclusive = true }
                    }
                }
            )
        }

        // User routes
        composable<UserHomeRoute> {
            AuthGuard(requiredRole = UserRole.USER, navController = navController, authViewModel = authViewModel) {
                ModernHomeScreen(
                    onBookAppointment = { navController.navigate(UserBookRoute) },
                    onMyBookings = { navController.navigate(UserBookingsRoute) },
                    onReports = { navController.navigate(UserReportsRoute) },
                    onProfile = { navController.navigate(UserProfileRoute) },
                    onMlScan = { navController.navigate(MlDiagnosisRoute) },
                    onAnimalSound = { navController.navigate(AnimalSoundRecorderRoute) },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(LoginRoute) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable<AnimalSoundRecorderRoute> {
            AuthGuard(requiredRole = UserRole.USER, navController = navController, authViewModel = authViewModel) {
                AnimalSoundRecorderScreen(
                    onBackClick = { navController.popBackStack() },
                    onBookService = { serviceName ->
                        navController.navigate(UserBookRoute)
                    }
                )
            }
        }

        composable<MlDiagnosisRoute> {
            AuthGuard(requiredRole = UserRole.USER, navController = navController, authViewModel = authViewModel) {
                MlDiagnosisScreen(
                    onBackClick = { navController.popBackStack() },
                    onBookRecommendedService = { serviceName ->
                        navController.navigate(UserBookRoute)
                    }
                )
            }
        }

        composable<UserBookRoute> {
            val mainViewModel: MainViewModel = hiltViewModel()
            val services by mainViewModel.services.collectAsState()
            val selectedService by mainViewModel.selectedService.collectAsState()

            AuthGuard(requiredRole = UserRole.USER, navController = navController, authViewModel = authViewModel) {
                BookingScreen(
                    service = selectedService,
                    services = services,
                    onBackClick = { navController.popBackStack() },
                    onBookAppointment = { bookingData ->
                        mainViewModel.bookAppointment(bookingData)
                        navController.navigate(UserBookingsRoute)
                    }
                )
            }
        }

        composable<UserBookingsRoute> {
            val mainViewModel: MainViewModel = hiltViewModel()
            val appointments by mainViewModel.appointments.collectAsState()

            AuthGuard(requiredRole = UserRole.USER, navController = navController, authViewModel = authViewModel) {
                AppointmentsScreen(
                    appointments = appointments,
                    onBackClick = { navController.popBackStack() },
                    onViewReport = { appointment ->
                        mainViewModel.loadReport(appointment)
                        navController.navigate(UserReportsRoute)
                    },
                    onCancelAppointment = { appointment ->
                        mainViewModel.cancelAppointment(appointment)
                    }
                )
            }
        }

        composable<UserReportsRoute> {
            val mainViewModel: MainViewModel = hiltViewModel()
            val selectedReport by mainViewModel.selectedReport.collectAsState()

            AuthGuard(requiredRole = UserRole.USER, navController = navController, authViewModel = authViewModel) {
                ReportScreen(
                    report = selectedReport,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<UserProfileRoute> {
            AuthGuard(requiredRole = UserRole.USER, navController = navController, authViewModel = authViewModel) {
                ContactScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        // Admin routes
        composable<AdminDashboardRoute> {
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController, authViewModel = authViewModel) {
                AdminDashboardScreen(
                    onBookingClick = { navController.navigate(AdminBookingsRoute) },
                    onNavigateToBookings = { navController.navigate(AdminBookingsRoute) },
                    onNavigateToUsers = { navController.navigate(AdminUsersRoute) },
                    onNavigateToServices = { navController.navigate(AdminServicesRoute) },
                    onNavigateToPayments = { navController.navigate(AdminPaymentsRoute) },
                    onNavigateToReports = { navController.navigate(AdminReportsRoute) },
                    onNavigateToSettings = { navController.navigate(AdminSettingsRoute) },
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(LoginRoute) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }

        composable<AdminBookingsRoute> {
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController, authViewModel = authViewModel) {
                AdminBookingsScreen(
                    onBookingClick = {},
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<AdminUsersRoute> {
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController, authViewModel = authViewModel) {
                AdminUsersScreen(
                    onUserClick = {},
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<AdminServicesRoute> {
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController, authViewModel = authViewModel) {
                AdminServicesScreen(
                    onServiceClick = {},
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<AdminPaymentsRoute> {
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController, authViewModel = authViewModel) {
                AdminPaymentsScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<AdminReportsRoute> {
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController, authViewModel = authViewModel) {
                AdminReportsScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<AdminSettingsRoute> {
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController, authViewModel = authViewModel) {
                AdminSettingsScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
