package com.example.animalcaremalawi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.rememberNavController
import com.example.animalcaremalawi.navigation.RootNavGraph
import com.example.animalcaremalawi.ui.common.NotificationPermissionRequest
import com.example.animalcaremalawi.ui.theme.AnimalCareMalawiTheme
import com.example.animalcaremalawi.viewmodel.AuthViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AnimalCareMalawiTheme {
                Surface(
                    modifier = Modifier,
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    val authViewModel: AuthViewModel = hiltViewModel()
                    val currentUser by authViewModel.currentUser.collectAsState()
                    val isLoading by authViewModel.isLoading.collectAsState()
                    val errorMessage by authViewModel.errorMessage.collectAsState()

                    NotificationPermissionRequest(
                        onPermissionGranted = { }
                    )

                    RootNavGraph(
                        navController = navController,
                        authViewModel = authViewModel
                    )
                }
            }
        }
    }
}
