package com.example.animalcaremalawi.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.animalcaremalawi.data.models.Appointment
import com.example.animalcaremalawi.data.models.PaymentMethod
import com.example.animalcaremalawi.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PaymentScreen(
    appointment: Appointment?,
    onBackClick: () -> Unit,
    onPaymentSuccess: (appointmentId: Int, amount: Double, method: PaymentMethod) -> Unit
) {
    var selectedMethod by remember { mutableStateOf(PaymentMethod.MOBILE_MONEY) }
    var mobileProvider by remember { mutableStateOf("Airtel Money") }
    var phoneNumber by remember { mutableStateOf("") }
    var isProcessing by remember { mutableStateOf(false) }

    val amountToPay = 25000.0

    val textFieldColors = OutlinedTextFieldDefaults.colors(
        focusedTextColor = TextDark,
        unfocusedTextColor = TextDark,
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedBorderColor = PrimaryColor,
        unfocusedBorderColor = PrimaryLight.copy(alpha = 0.6f),
        focusedLabelColor = PrimaryColor,
        unfocusedLabelColor = TextLight,
        cursorColor = PrimaryColor
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Complete Payment",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PrimaryColor,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(BackgroundLight)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Summary Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = BackgroundWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Booking Summary",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = PrimaryColor
                    )
                    
                    Divider(color = BackgroundLight)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Service:", color = TextLight)
                        Text(
                            text = appointment?.serviceName ?: "Veterinary Service",
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Pet Name:", color = TextLight)
                        Text(
                            text = appointment?.petName ?: "Pet",
                            fontWeight = FontWeight.Medium,
                            color = TextDark
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = "Date:", color = TextLight)
                        Text(
                            text = appointment?.appointmentDate ?: "Today",
                            fontWeight = FontWeight.Medium,
                            color = TextDark
                        )
                    }

                    Divider(color = BackgroundLight)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Amount:",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = "MK $amountToPay",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = AccentColor
                        )
                    }
                }
            }

            // Payment Options
            Text(
                text = "Select Payment Method",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = PrimaryColor
            )

            // Option 1: Mobile Money (Airtel Money / TNM Mpamba)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedMethod = PaymentMethod.MOBILE_MONEY },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedMethod == PaymentMethod.MOBILE_MONEY) PrimaryColor.copy(alpha = 0.05f) else BackgroundWhite
                ),
                border = if (selectedMethod == PaymentMethod.MOBILE_MONEY) CardDefaults.outlinedCardBorder().copy(brush = SolidColor(PrimaryColor)) else null,
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        RadioButton(
                            selected = selectedMethod == PaymentMethod.MOBILE_MONEY,
                            onClick = { selectedMethod = PaymentMethod.MOBILE_MONEY }
                        )
                        Icon(
                            imageVector = Icons.Default.PhoneAndroid,
                            contentDescription = null,
                            tint = PrimaryColor
                        )
                        Column {
                            Text(
                                text = "Mobile Money (Malawi)",
                                fontWeight = FontWeight.Bold,
                                color = TextDark
                            )
                            Text(
                                text = "Airtel Money or TNM Mpamba",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextLight
                            )
                        }
                    }

                    if (selectedMethod == PaymentMethod.MOBILE_MONEY) {
                        Spacer(modifier = Modifier.height(12.dp))
                        
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = mobileProvider == "Airtel Money",
                                onClick = { mobileProvider = "Airtel Money" },
                                label = { Text("Airtel Money") }
                            )
                            FilterChip(
                                selected = mobileProvider == "TNM Mpamba",
                                onClick = { mobileProvider = "TNM Mpamba" },
                                label = { Text("TNM Mpamba") }
                            )
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        OutlinedTextField(
                            value = phoneNumber,
                            onValueChange = { phoneNumber = it },
                            label = { Text("Mobile Number (+265...)") },
                            placeholder = { Text("e.g. 0998528150") },
                            colors = textFieldColors,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone)
                        )
                    }
                }
            }

            // Option 2: Cash on Service
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedMethod = PaymentMethod.CASH },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedMethod == PaymentMethod.CASH) PrimaryColor.copy(alpha = 0.05f) else BackgroundWhite
                ),
                border = if (selectedMethod == PaymentMethod.CASH) CardDefaults.outlinedCardBorder().copy(brush = SolidColor(PrimaryColor)) else null,
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RadioButton(
                        selected = selectedMethod == PaymentMethod.CASH,
                        onClick = { selectedMethod = PaymentMethod.CASH }
                    )
                    Icon(
                        imageVector = Icons.Default.Payments,
                        contentDescription = null,
                        tint = SecondaryColor
                    )
                    Column {
                        Text(
                            text = "Cash on Service",
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = "Pay at clinic or to vet on mobile arrival",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextLight
                        )
                    }
                }
            }

            // Option 3: Card Payment
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { selectedMethod = PaymentMethod.CARD },
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (selectedMethod == PaymentMethod.CARD) PrimaryColor.copy(alpha = 0.05f) else BackgroundWhite
                ),
                border = if (selectedMethod == PaymentMethod.CARD) CardDefaults.outlinedCardBorder().copy(brush = SolidColor(PrimaryColor)) else null,
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    RadioButton(
                        selected = selectedMethod == PaymentMethod.CARD,
                        onClick = { selectedMethod = PaymentMethod.CARD }
                    )
                    Icon(
                        imageVector = Icons.Default.CreditCard,
                        contentDescription = null,
                        tint = AccentColor
                    )
                    Column {
                        Text(
                            text = "Credit / Debit Card",
                            fontWeight = FontWeight.Bold,
                            color = TextDark
                        )
                        Text(
                            text = "Visa, MasterCard, or Local Debit Card",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextLight
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = {
                    isProcessing = true
                    val appNum = appointment?.id ?: 1
                    onPaymentSuccess(appNum, amountToPay, selectedMethod)
                },
                enabled = !isProcessing,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PrimaryColor),
                shape = RoundedCornerShape(12.dp)
            ) {
                if (isProcessing) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                } else {
                    Text(
                        text = "Confirm & Pay MK $amountToPay",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
