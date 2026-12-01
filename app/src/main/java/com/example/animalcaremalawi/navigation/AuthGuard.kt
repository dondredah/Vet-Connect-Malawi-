package com.example.animalcaremalawi.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.example.animalcaremalawi.data.models.UserRole
import com.example.animalcaremalawi.viewmodel.AuthViewModel

@Composable
fun AuthGuard(
    requiredRole: UserRole,
    navController: NavController,
    authViewModel: AuthViewModel = hiltViewModel(),
    content: @Composable () -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val userRole by authViewModel.userRole.collectAsState()

    LaunchedEffect(currentUser, userRole) {
        if (currentUser == null) {
            navController.navigate(LoginRoute) {
                popUpTo(0) { inclusive = true }
            }
        } else if (userRole != requiredRole) {
            when (userRole) {
                UserRole.ADMIN -> navController.navigate(AdminDashboardRoute) {
                    popUpTo(0) { inclusive = true }
                }
                UserRole.USER -> navController.navigate(UserHomeRoute) {
                    popUpTo(0) { inclusive = true }
                }
            }
        }
    }

    if (currentUser != null && userRole == requiredRole) {
        content()
    }
}

@Composable
fun RequireAuth(
    navController: NavController,
    authViewModel: AuthViewModel = hiltViewModel(),
    content: @Composable () -> Unit
) {
    val currentUser by authViewModel.currentUser.collectAsState()

    LaunchedEffect(currentUser) {
        if (currentUser == null) {
            navController.navigate(LoginRoute) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    if (currentUser != null) {
        content()
    }
}
