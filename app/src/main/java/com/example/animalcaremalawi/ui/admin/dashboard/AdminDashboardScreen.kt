package com.example.animalcaremalawi.ui.admin.dashboard

import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CurrencyExchange
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HomeRepairService
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.animalcaremalawi.ui.admin.dashboard.components.*
import com.example.animalcaremalawi.ui.theme.EmeraldAccent
import com.example.animalcaremalawi.viewmodel.AdminDashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminDashboardScreen(
    onBookingClick: (Int) -> Unit,
    onNavigateToBookings: () -> Unit,
    onNavigateToUsers: () -> Unit,
    onNavigateToServices: () -> Unit,
    onNavigateToPayments: () -> Unit,
    onNavigateToReports: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onLogout: () -> Unit = {},
    viewModel: AdminDashboardViewModel = hiltViewModel()
) {
    val dashboardStats by viewModel.dashboardStats.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = "Admin Dashboard",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Welcome back, System Admin",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = "Logout",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = EmeraldAccent
                )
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
                errorMessage != null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = errorMessage ?: "Error loading dashboard",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
                dashboardStats != null -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Stat Cards
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AnimatedStatCard(
                                    title = "Total Bookings",
                                    value = dashboardStats!!.totalBookings.toString(),
                                    icon = Icons.Default.CalendarToday,
                                    trend = "+12%",
                                    iconTint = Color(0xFF10B981),
                                    modifier = Modifier.weight(1f)
                                )
                                AnimatedStatCard(
                                    title = "Pending",
                                    value = dashboardStats!!.pendingApprovals.toString(),
                                    icon = Icons.Default.PendingActions,
                                    iconTint = Color(0xFFF59E0B),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AnimatedStatCard(
                                    title = "Confirmed Today",
                                    value = dashboardStats!!.confirmedToday.toString(),
                                    icon = Icons.Default.CheckCircle,
                                    iconTint = Color(0xFF3B82F6),
                                    modifier = Modifier.weight(1f)
                                )
                                AnimatedStatCard(
                                    title = "Revenue (MWK)",
                                    value = formatCurrency(dashboardStats!!.totalRevenue),
                                    icon = Icons.Default.CurrencyExchange,
                                    trend = "+8%",
                                    iconTint = Color(0xFF10B981),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                AnimatedStatCard(
                                    title = "Users",
                                    value = dashboardStats!!.registeredUsers.toString(),
                                    icon = Icons.Default.Group,
                                    iconTint = Color(0xFF8B5CF6),
                                    modifier = Modifier.weight(1f)
                                )
                                AnimatedStatCard(
                                    title = "Services",
                                    value = dashboardStats!!.activeServices.toString(),
                                    icon = Icons.Default.HomeRepairService,
                                    iconTint = Color(0xFFEC4899),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // Revenue Chart Card
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Text(
                                        text = "Revenue Trend (Last 30 Days)",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F172A)
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    dashboardStats?.revenueTrend?.let { trend: List<Double> ->
                                        RevenueChart(data = trend)
                                    }
                                }
                            }
                        }

                        // Pending Approvals Card
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "Pending Approvals",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        )
                                        TextButton(onClick = onNavigateToBookings) {
                                            Text("View All", color = EmeraldAccent, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    if (dashboardStats!!.pendingApprovals > 0) {
                                        Text(
                                            text = "${dashboardStats!!.pendingApprovals} bookings awaiting approval",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF334155),
                                            fontWeight = FontWeight.Medium
                                        )
                                    } else {
                                        Text(
                                            text = "No pending approvals",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = Color(0xFF64748B)
                                        )
                                    }
                                }
                            }
                        }

                        // Activity Feed Card
                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = Color.White
                                ),
                                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(16.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(width = 4.dp, height = 20.dp)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(EmeraldAccent)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Recent Activity",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(16.dp))
                                    ActivityFeed(
                                        activities = getMockActivities()
                                    )
                                }
                            }
                        }

                        item {
                            Spacer(modifier = Modifier.height(40.dp))
                        }
                    }
                }
            }
        }
    }
}

private fun formatCurrency(amount: Double): String {
    return if (amount >= 1000000) {
        "${(amount / 1000000).toInt()}M"
    } else if (amount >= 1000) {
        "${(amount / 1000).toInt()}K"
    } else {
        amount.toInt().toString()
    }
}

private fun getMockActivities(): List<ActivityItem> {
    return listOf(
        ActivityItem(
            id = "1",
            type = ActivityType.BOOKING,
            description = "New booking for Deworming Treatment",
            time = "2m ago",
            userName = "John Doe"
        ),
        ActivityItem(
            id = "2",
            type = ActivityType.PAYMENT,
            description = "Payment received: MWK 15,000",
            time = "15m ago",
            userName = "Jane Smith"
        ),
        ActivityItem(
            id = "3",
            type = ActivityType.APPROVAL,
            description = "Booking approved",
            time = "1h ago",
            userName = "Admin"
        ),
        ActivityItem(
            id = "4",
            type = ActivityType.USER_REGISTRATION,
            description = "New user registered",
            time = "2h ago",
            userName = "Mike Johnson"
        ),
        ActivityItem(
            id = "5",
            type = ActivityType.BOOKING,
            description = "Emergency care booking",
            time = "3h ago",
            userName = "Sarah Williams"
        )
    )
}
