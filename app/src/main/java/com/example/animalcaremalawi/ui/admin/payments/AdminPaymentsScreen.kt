package com.example.animalcaremalawi.ui.admin.payments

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
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Money
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.animalcaremalawi.data.models.PaymentMethod
import com.example.animalcaremalawi.data.models.PaymentStatus
import com.example.animalcaremalawi.viewmodel.AdminPaymentsViewModel

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AdminPaymentsScreen(
    onBackClick: () -> Unit,
    viewModel: AdminPaymentsViewModel = hiltViewModel()
) {
    val payments by viewModel.payments.collectAsState()
    val paymentStats by viewModel.paymentStats.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val successMessage by viewModel.successMessage.collectAsState()

    var selectedMethod by remember { mutableStateOf<PaymentMethod?>(null) }
    var selectedStatus by remember { mutableStateOf<PaymentStatus?>(null) }
    var showRefundDialog by remember { mutableStateOf(false) }
    var selectedPaymentId by remember { mutableStateOf<Int?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Payments Management",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.Default.Payments, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: Export CSV */ }) {
                        Icon(Icons.Default.Download, contentDescription = "Export CSV")
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Payment Stats
            paymentStats?.let { stats ->
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                        ) {
                            Text(
                                text = "Payment Summary",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                StatItem("Total Collected", "MWK ${formatCurrency(stats.totalCollected)}")
                                StatItem("Pending", "MWK ${formatCurrency(stats.pendingAmount)}")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                StatItem("Refunded", "MWK ${formatCurrency(stats.refundedAmount)}")
                                StatItem("Mobile Money", "MWK ${formatCurrency(stats.mobileMoneyAmount)}")
                            }
                        }
                    }
                }
            }

            // Filters
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedMethod == null,
                    onClick = { selectedMethod = null },
                    label = { Text("All Methods") }
                )
                FilterChip(
                    selected = selectedMethod == PaymentMethod.MOBILE_MONEY,
                    onClick = { selectedMethod = PaymentMethod.MOBILE_MONEY },
                    label = { Text("Mobile Money") }
                )
                FilterChip(
                    selected = selectedMethod == PaymentMethod.CARD,
                    onClick = { selectedMethod = PaymentMethod.CARD },
                    label = { Text("Card") }
                )
                FilterChip(
                    selected = selectedMethod == PaymentMethod.CASH,
                    onClick = { selectedMethod = PaymentMethod.CASH },
                    label = { Text("Cash") }
                )
            }

            // Payments list
            when {
                isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
                payments.isEmpty() -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No payments found",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(payments.filter { payment ->
                            (selectedMethod == null || payment.paymentMethod == selectedMethod) &&
                            (selectedStatus == null || payment.status == selectedStatus)
                        }) { payment ->
                            PaymentCard(
                                payment = payment,
                                onRefund = {
                                    selectedPaymentId = payment.id
                                    showRefundDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    // Refund dialog
    if (showRefundDialog) {
        AlertDialog(
            onDismissRequest = {
                showRefundDialog = false
                selectedPaymentId = null
            },
            title = { Text("Refund Payment") },
            text = { Text("Are you sure you want to refund this payment? This action cannot be undone.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedPaymentId?.let { viewModel.refundPayment(it) }
                        showRefundDialog = false
                        selectedPaymentId = null
                    }
                ) {
                    Text("Refund", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showRefundDialog = false
                    selectedPaymentId = null
                }) {
                    Text("Cancel")
                }
            }
        )
    }

    // Success message
    successMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { viewModel.clearMessages() },
            title = { Text("Success") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearMessages() }) {
                    Text("OK")
                }
            }
        )
    }

    // Error message
    errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { viewModel.clearMessages() },
            title = { Text("Error") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearMessages() }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun PaymentCard(
    payment: com.example.animalcaremalawi.data.models.Payment,
    onRefund: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = when (payment.paymentMethod) {
                        PaymentMethod.MOBILE_MONEY -> Icons.Default.Money
                        PaymentMethod.CARD -> Icons.Default.CreditCard
                        PaymentMethod.CASH -> Icons.Default.AccountBalance
                    },
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "MWK ${formatCurrency(payment.amount)}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = payment.transactionId ?: "N/A",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                PaymentStatusBadge(status = payment.status)
                if (payment.status == PaymentStatus.COMPLETED) {
                    Spacer(modifier = Modifier.height(8.dp))
                    TextButton(onClick = onRefund) {
                        Text("Refund")
                    }
                }
            }
        }
    }
}

@Composable
fun PaymentStatusBadge(status: PaymentStatus) {
    val (color, text) = when (status) {
        PaymentStatus.PENDING -> Color(0xFFF59E0B) to "Pending"
        PaymentStatus.COMPLETED -> Color(0xFF10B981) to "Completed"
        PaymentStatus.FAILED -> Color(0xFFEF4444) to "Failed"
        PaymentStatus.REFUNDED -> Color(0xFF6B7280) to "Refunded"
    }

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.1f))
            .padding(horizontal = 8.dp, vertical = 2.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun StatItem(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun formatCurrency(amount: Double): String {
    return String.format("%,.0f", amount)
}

