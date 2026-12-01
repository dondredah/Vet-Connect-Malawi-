package com.example.animalcaremalawi.ui.common

import android.Manifest
import android.os.Build
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.isGranted
import com.google.accompanist.permissions.rememberPermissionState
import kotlinx.coroutines.launch

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun NotificationPermissionRequest(
    onPermissionGranted: () -> Unit
) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val notificationPermissionState = rememberPermissionState(
            permission = Manifest.permission.POST_NOTIFICATIONS
        )

        if (!notificationPermissionState.status.isGranted) {
            AlertDialog(
                onDismissRequest = { },
                title = { Text("Notification Permission") },
                text = { Text("To receive booking updates and appointment reminders, please enable notifications.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            notificationPermissionState.launchPermissionRequest()
                        }
                    ) {
                        Text("Allow")
                    }
                },
                dismissButton = {
                    TextButton(onClick = onPermissionGranted) {
                        Text("Skip")
                    }
                }
            )
        } else {
            onPermissionGranted()
        }
    } else {
        onPermissionGranted()
    }
}
