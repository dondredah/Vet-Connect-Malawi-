package com.example.animalcaremalawi.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.example.animalcaremalawi.data.models.UserRole
import com.example.animalcaremalawi.ui.admin.dashboard.AdminDashboardScreen
import com.example.animalcaremalawi.ui.admin.bookings.AdminBookingsScreen
import com.example.animalcaremalawi.ui.admin.users.AdminUsersScreen
import com.example.animalcaremalawi.ui.admin.services.AdminServicesScreen
import com.example.animalcaremalawi.ui.admin.payments.AdminPaymentsScreen
import com.example.animalcaremalawi.ui.admin.reports.AdminReportsScreen
import com.example.animalcaremalawi.ui.admin.settings.AdminSettingsScreen

@Composable
fun AdminNavGraph(
    navController: NavHostController,
    startDestination: Any = AdminDashboardRoute
) {
    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable<AdminDashboardRoute> {
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController) {
                AdminDashboardScreen(
                    onBookingClick = { bookingId ->
                        navController.navigate(AdminBookingDetailRoute(bookingId))
                    },
                    onNavigateToBookings = { navController.navigate(AdminBookingsRoute) },
                    onNavigateToUsers = { navController.navigate(AdminUsersRoute) },
                    onNavigateToServices = { navController.navigate(AdminServicesRoute) },
                    onNavigateToPayments = { navController.navigate(AdminPaymentsRoute) },
                    onNavigateToReports = { navController.navigate(AdminReportsRoute) },
                    onNavigateToSettings = { navController.navigate(AdminSettingsRoute) }
                )
            }
        }

        composable<AdminBookingsRoute> {
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController) {
                AdminBookingsScreen(
                    onBookingClick = { bookingId ->
                        navController.navigate(AdminBookingDetailRoute(bookingId))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<AdminUsersRoute> {
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController) {
                AdminUsersScreen(
                    onUserClick = { userId ->
                        navController.navigate(AdminUserDetailRoute(userId))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<AdminServicesRoute> {
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController) {
                AdminServicesScreen(
                    onServiceClick = { serviceId ->
                        navController.navigate(AdminServiceDetailRoute(serviceId))
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<AdminPaymentsRoute> {
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController) {
                AdminPaymentsScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<AdminReportsRoute> {
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController) {
                AdminReportsScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<AdminSettingsRoute> {
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController) {
                AdminSettingsScreen(
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<AdminBookingDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<AdminBookingDetailRoute>()
            val bookingId = route.bookingId
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController) {
                AdminBookingsScreen(
                    onBookingClick = {},
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<AdminUserDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<AdminUserDetailRoute>()
            val userId = route.userId
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController) {
                AdminUsersScreen(
                    onUserClick = {},
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        composable<AdminServiceDetailRoute> { backStackEntry ->
            val route = backStackEntry.toRoute<AdminServiceDetailRoute>()
            val serviceId = route.serviceId
            AuthGuard(requiredRole = UserRole.ADMIN, navController = navController) {
                AdminServicesScreen(
                    onServiceClick = {},
                    onBackClick = { navController.popBackStack() }
                )
            }
        }
    }
}
