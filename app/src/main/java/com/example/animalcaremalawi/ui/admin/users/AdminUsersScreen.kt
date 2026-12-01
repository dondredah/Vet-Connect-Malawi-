package com.example.animalcaremalawi.ui.admin.users

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.animalcaremalawi.data.models.User
import com.example.animalcaremalawi.data.models.UserRole
import com.example.animalcaremalawi.data.models.UserStatus
import com.example.animalcaremalawi.ui.theme.EmeraldAccent
import com.example.animalcaremalawi.ui.theme.NavyBackground
import com.example.animalcaremalawi.viewmodel.AdminUsersViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminUsersScreen(
    onUserClick: (Int) -> Unit,
    onBackClick: () -> Unit,
    viewModel: AdminUsersViewModel = hiltViewModel()
) {
    val users by viewModel.users.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    var showDeleteDialog by remember { mutableStateOf(false) }
    var selectedUser by remember { mutableStateOf<User?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Users Management",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = EmeraldAccent)
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF8FAFC))
        ) {
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = EmeraldAccent)
                    }
                }
                users.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No users found",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFF64748B)
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(users) { user ->
                            UserCard(
                                user = user,
                                onClick = { onUserClick(user.id) },
                                onSuspend = { viewModel.suspendUser(user.id) },
                                onActivate = { viewModel.activateUser(user.id) },
                                onPromote = { viewModel.promoteToAdmin(user.id) },
                                onDelete = {
                                    selectedUser = user
                                    showDeleteDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Delete confirmation dialog
    if (showDeleteDialog && selectedUser != null) {
        AlertDialog(
            onDismissRequest = {
                showDeleteDialog = false
                selectedUser = null
            },
            shape = RoundedCornerShape(20.dp),
            title = { Text("Delete User", fontWeight = FontWeight.Bold, color = Color(0xFF0F172A)) },
            text = { Text("Are you sure you want to delete ${selectedUser?.fullName}? This action cannot be undone.", color = Color(0xFF334155)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedUser?.id?.let { viewModel.deleteUser(it) }
                        showDeleteDialog = false
                        selectedUser = null
                    }
                ) {
                    Text("Delete", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    selectedUser = null
                }) {
                    Text("Cancel", color = Color(0xFF64748B))
                }
            }
        )
    }

    // Success message
    successMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { viewModel.clearMessages() },
            shape = RoundedCornerShape(20.dp),
            title = { Text("Success", fontWeight = FontWeight.Bold, color = EmeraldAccent) },
            text = { Text(message, color = Color(0xFF334155)) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearMessages() }) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    // Error message
    errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { viewModel.clearMessages() },
            shape = RoundedCornerShape(20.dp),
            title = { Text("Error", fontWeight = FontWeight.Bold, color = Color(0xFFEF4444)) },
            text = { Text(message, color = Color(0xFF334155)) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearMessages() }) {
                    Text("OK", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun UserCard(
    user: User,
    onClick: () -> Unit,
    onSuspend: () -> Unit,
    onActivate: () -> Unit,
    onPromote: () -> Unit,
    onDelete: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White,
            contentColor = Color(0xFF0F172A)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(EmeraldAccent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = EmeraldAccent,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // User info
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = user.fullName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    RoleBadge(role = user.role)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = user.email,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF475569)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = user.phone,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                )
            }

            // Status and menu
            Column(
                horizontalAlignment = Alignment.End
            ) {
                StatusBadge(status = user.status)
                Spacer(modifier = Modifier.height(8.dp))
                Box {
                    IconButton(onClick = { showMenu = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color(0xFF64748B))
                    }
                    DropdownMenu(
                        expanded = showMenu,
                        onDismissRequest = { showMenu = false }
                    ) {
                        if (user.status == UserStatus.ACTIVE) {
                            DropdownMenuItem(
                                text = { Text("Suspend", color = Color(0xFF0F172A)) },
                                leadingIcon = { Icon(Icons.Default.Block, contentDescription = null, tint = Color(0xFFF59E0B)) },
                                onClick = {
                                    onSuspend()
                                    showMenu = false
                                }
                            )
                        } else {
                            DropdownMenuItem(
                                text = { Text("Activate", color = Color(0xFF0F172A)) },
                                leadingIcon = { Icon(Icons.Default.CheckCircle, contentDescription = null, tint = EmeraldAccent) },
                                onClick = {
                                    onActivate()
                                    showMenu = false
                                }
                            )
                        }
                        if (user.role == UserRole.USER) {
                            DropdownMenuItem(
                                text = { Text("Promote to Admin", color = Color(0xFF0F172A)) },
                                leadingIcon = { Icon(Icons.Default.AdminPanelSettings, contentDescription = null, tint = Color(0xFF8B5CF6)) },
                                onClick = {
                                    onPromote()
                                    showMenu = false
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Delete", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold) },
                            leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFEF4444)) },
                            onClick = {
                                onDelete()
                                showMenu = false
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RoleBadge(role: UserRole) {
    val (bgColor, textColor, text) = when (role) {
        UserRole.ADMIN -> Triple(Color(0xFFDDD6FE), Color(0xFF7C3AED), "Admin")
        UserRole.USER -> Triple(Color(0xFFD1FAE5), Color(0xFF059669), "User")
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            color = textColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun StatusBadge(status: UserStatus) {
    val (bgColor, textColor, text) = when (status) {
        UserStatus.ACTIVE -> Triple(Color(0xFFD1FAE5), Color(0xFF059669), "Active")
        UserStatus.SUSPENDED -> Triple(Color(0xFFFEF3C7), Color(0xFFD97706), "Suspended")
    }

    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp)
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            color = textColor,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}
