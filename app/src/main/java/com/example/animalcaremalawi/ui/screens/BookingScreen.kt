package com.example.animalcaremalawi.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.animalcaremalawi.data.models.Service
import com.example.animalcaremalawi.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

data class BookingData(
    val serviceId: Int,
    val petName: String,
    val petType: String,
    val appointmentDate: String,
    val notes: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BookingScreen(
    service: Service?,
    services: List<Service>,
    onBackClick: () -> Unit,
    onBookAppointment: (bookingData: BookingData) -> Unit
) {
    var selectedService by remember { mutableStateOf(service) }
    var petName by remember { mutableStateOf("") }
    var petType by remember { mutableStateOf("") }
    var appointmentDate by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    
    var petNameError by remember { mutableStateOf(false) }
    var petTypeError by remember { mutableStateOf(false) }
    var appointmentDateError by remember { mutableStateOf(false) }
    
    val isFormValid = petName.isNotBlank() && 
                      petType.isNotBlank() && 
                      appointmentDate.isNotBlank() &&
                      selectedService != null
    
    val formAnimation by rememberInfiniteTransition(label = "form").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "form"
    )
    
    val buttonScale by animateFloatAsState(
        targetValue = if (isFormValid) 1f else 0.95f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "buttonScale"
    )
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Book Appointment",
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back",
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
        CompositionLocalProvider(LocalContentColor provides Color(0xFF0F172A)) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .background(Color(0xFFF8FAFC))
                    .verticalScroll(rememberScrollState())
            ) {
                // Selected Service Card
                if (selectedService != null) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White,
                            contentColor = Color(0xFF0F172A)
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.spacedBy(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(70.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                EmeraldAccent,
                                                TealAccent
                                            )
                                        )
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "🐾",
                                    fontSize = 36.sp
                                )
                            }
                            
                            Column(
                                modifier = Modifier.weight(1f)
                            ) {
                                Text(
                                    text = selectedService!!.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF059669)
                                )
                                
                                Spacer(modifier = Modifier.height(4.dp))
                                
                                Text(
                                    text = "MK ${selectedService!!.price}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFFD97706)
                                )
                                
                                Spacer(modifier = Modifier.height(4.dp))
                                
                                Text(
                                    text = "${selectedService!!.duration} minutes",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }
                    }
                }
                
                // Booking Form Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF0F172A)
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Text(
                            text = "Appointment Details",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        
                        Spacer(modifier = Modifier.height(20.dp))
                        
                        val textFieldColors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color(0xFF0F172A),
                            unfocusedTextColor = Color(0xFF0F172A),
                            focusedContainerColor = Color(0xFFF8FAFC),
                            unfocusedContainerColor = Color(0xFFF8FAFC),
                            focusedBorderColor = EmeraldAccent,
                            unfocusedBorderColor = Color(0xFFE2E8F0),
                            focusedLabelColor = EmeraldAccent,
                            unfocusedLabelColor = Color(0xFF64748B),
                            cursorColor = EmeraldAccent,
                            focusedTrailingIconColor = EmeraldAccent,
                            unfocusedTrailingIconColor = Color(0xFF64748B)
                        )

                        // Service Selection
                        if (selectedService == null) {
                            Text(
                                text = "Select Service",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            
                            Spacer(modifier = Modifier.height(8.dp))
                            
                            var expanded by remember { mutableStateOf(false) }
                            
                            ExposedDropdownMenuBox(
                                expanded = expanded,
                                onExpandedChange = { expanded = it }
                            ) {
                                OutlinedTextField(
                                    value = selectedService?.name ?: "",
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Service") },
                                    colors = textFieldColors,
                                    trailingIcon = {
                                        ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded)
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .menuAnchor()
                                )
                                
                                ExposedDropdownMenu(
                                    expanded = expanded,
                                    onDismissRequest = { expanded = false }
                                ) {
                                    services.forEach { service ->
                                        DropdownMenuItem(
                                            text = { Text(service.name, color = Color(0xFF0F172A), fontWeight = FontWeight.Medium) },
                                            onClick = {
                                                selectedService = service
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                            
                            Spacer(modifier = Modifier.height(16.dp))
                        }
                        
                        // Pet Name
                        Text(
                            text = "Pet Name",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        OutlinedTextField(
                            value = petName,
                            onValueChange = { 
                                petName = it
                                petNameError = it.isBlank()
                            },
                            placeholder = { Text("Enter your pet's name", color = Color(0xFF94A3B8)) },
                            colors = textFieldColors,
                            isError = petNameError,
                            supportingText = if (petNameError) {
                                { Text("Pet name is required") }
                            } else null,
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Pet Type
                        Text(
                            text = "Pet Type",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        var petTypeExpanded by remember { mutableStateOf(false) }
                        val petTypes = listOf("Dog", "Cat", "Bird", "Rabbit", "Farm Animal", "Other")
                        
                        ExposedDropdownMenuBox(
                            expanded = petTypeExpanded,
                            onExpandedChange = { petTypeExpanded = it }
                        ) {
                            OutlinedTextField(
                                value = petType,
                                onValueChange = { 
                                    petType = it
                                    petTypeError = it.isBlank()
                                },
                                readOnly = true,
                                label = { Text("Select pet type") },
                                colors = textFieldColors,
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = petTypeExpanded)
                                },
                                isError = petTypeError,
                                supportingText = if (petTypeError) {
                                    { Text("Pet type is required") }
                                } else null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor()
                            )
                            
                            ExposedDropdownMenu(
                                expanded = petTypeExpanded,
                                onDismissRequest = { petTypeExpanded = false }
                            ) {
                                petTypes.forEach { type ->
                                    DropdownMenuItem(
                                        text = { Text(type, color = Color(0xFF0F172A), fontWeight = FontWeight.Medium) },
                                        onClick = {
                                            petType = type
                                            petTypeError = false
                                            petTypeExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Appointment Date
                        Text(
                            text = "Preferred Date & Time",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        OutlinedTextField(
                            value = appointmentDate,
                            onValueChange = { 
                                appointmentDate = it
                                appointmentDateError = it.isBlank()
                            },
                            placeholder = { Text("e.g. 2026-03-05 at 10:00 AM", color = Color(0xFF94A3B8)) },
                            colors = textFieldColors,
                            isError = appointmentDateError,
                            supportingText = if (appointmentDateError) {
                                { Text("Date and time is required") }
                            } else null,
                            trailingIcon = {
                                IconButton(onClick = {
                                    val formatter = SimpleDateFormat("yyyy-MM-dd 'at' HH:mm", Locale.getDefault())
                                    appointmentDate = formatter.format(Date())
                                    appointmentDateError = false
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.CalendarToday,
                                        contentDescription = "Select date",
                                        tint = EmeraldAccent
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text)
                        )
                        
                        Spacer(modifier = Modifier.height(16.dp))
                        
                        // Notes
                        Text(
                            text = "Additional Notes",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A)
                        )
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        
                        OutlinedTextField(
                            value = notes,
                            onValueChange = { notes = it },
                            placeholder = { Text("Any special requirements or concerns...", color = Color(0xFF94A3B8)) },
                            colors = textFieldColors,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(110.dp),
                            maxLines = 5
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        // Submit Button
                        Button(
                            onClick = {
                                petNameError = petName.isBlank()
                                petTypeError = petType.isBlank()
                                appointmentDateError = appointmentDate.isBlank()
                                
                                if (isFormValid && selectedService != null) {
                                    onBookAppointment(
                                        BookingData(
                                            serviceId = selectedService!!.id,
                                            petName = petName,
                                            petType = petType,
                                            appointmentDate = appointmentDate,
                                            notes = notes
                                        )
                                    )
                                }
                            },
                            enabled = isFormValid,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldAccent,
                                contentColor = Color.White,
                                disabledContainerColor = EmeraldAccent.copy(alpha = 0.5f),
                                disabledContentColor = Color.White.copy(alpha = 0.8f)
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                modifier = Modifier.size(22.dp),
                                tint = Color.White
                            )
                            
                            Spacer(modifier = Modifier.width(8.dp))
                            
                            Text(
                                text = "Book Appointment",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }
                
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
