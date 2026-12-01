package com.example.animalcaremalawi.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.animalcaremalawi.data.models.UserRole
import com.example.animalcaremalawi.ui.screens.*

@Composable
fun UserNavGraph(
    navController: NavHostController,
    startDestination: Any = UserHomeRoute
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable<UserHomeRoute> {
            AuthGuard(requiredRole = UserRole.USER, navController = navController) {
                HomeScreen(
                    services = emptyList(),
                    onServiceClick = {},
                    onBookNowClick = { navController.navigate(UserBookRoute) },
                    onContactClick = {},
                    onAppointmentsClick = { navController.navigate(UserBookingsRoute) },
                    onProfileClick = { navController.navigate(UserProfileRoute) }
                )
            }
        }

        composable<UserBookRoute> {
            AuthGuard(requiredRole = UserRole.USER, navController = navController) {
                BookingScreen(
                    service = null,
                    services = emptyList(),
                    onBackClick = { navController.popBackStack() },
                    onBookAppointment = {}
                )
            }
        }

        composable<UserBookingsRoute> {
            AuthGuard(requiredRole = UserRole.USER, navController = navController) {
                AppointmentsScreen(
                    appointments = emptyList(),
                    onBackClick = { navController.popBackStack() },
                    onViewReport = { appointment ->
                        navController.navigate(ReportDetailRoute(appointment.id))
                    },
                    onCancelAppointment = {}
                )
            }
        }

        composable<UserReportsRoute> {
            AuthGuard(requiredRole = UserRole.USER, navController = navController) {
                ReportScreen(
                    report = null,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<UserProfileRoute> {
            AuthGuard(requiredRole = UserRole.USER, navController = navController) {
                ContactScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<BookingDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<BookingDetailRoute>()
            val bookingId = route.bookingId
            AuthGuard(requiredRole = UserRole.USER, navController = navController) {
                ReportScreen(
                    report = null,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<ReportDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<ReportDetailRoute>()
            val reportId = route.reportId
            AuthGuard(requiredRole = UserRole.USER, navController = navController) {
                ReportScreen(
                    report = null,
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
