package com.example.animalcaremalawi.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.animalcaremalawi.ui.theme.BackgroundLight
import com.example.animalcaremalawi.ui.theme.CharcoalBackground
import com.example.animalcaremalawi.ui.theme.EmeraldAccent
import com.example.animalcaremalawi.ui.theme.NavyBackground
import com.example.animalcaremalawi.ui.theme.TealAccent
import com.example.animalcaremalawi.ui.theme.TextDark
import com.example.animalcaremalawi.ui.theme.TextLight

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModernHomeScreen(
    onBookAppointment: () -> Unit,
    onMyBookings: () -> Unit,
    onReports: () -> Unit,
    onProfile: () -> Unit,
    onMlScan: () -> Unit = {},
    onAnimalSound: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    var searchText by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    
    val categories = listOf(
        "All" to "🐾",
        "Cat" to "🐱",
        "Dog" to "🐕",
        "Bird" to "🐦",
        "Farm" to "🐄",
        "More" to "📋"
    )
    
    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                onBookAppointment = onBookAppointment,
                onMyBookings = onMyBookings,
                onReports = onReports,
                onProfile = onProfile
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(Color(0xFFF8FAFC))
                .verticalScroll(rememberScrollState())
        ) {
            // Top Bar with Search
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(EmeraldAccent, TealAccent)
                        )
                    )
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Search Bar
                OutlinedTextField(
                    value = searchText,
                    onValueChange = { searchText = it },
                    placeholder = { Text("Search by service or vet", color = TextLight, fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = TextLight
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp),
                    singleLine = true,
                    shape = RoundedCornerShape(25.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color(0xFF0F172A),
                        unfocusedTextColor = Color(0xFF0F172A),
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        cursorColor = EmeraldAccent
                    )
                )
                
                Spacer(modifier = Modifier.width(12.dp))
                
                // Helpline Button
                IconButton(
                    onClick = { },
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(23.dp))
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.Default.Phone,
                        contentDescription = "Helpline",
                        tint = EmeraldAccent
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Logout Button
                IconButton(
                    onClick = onLogout,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(23.dp))
                        .background(Color.White)
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Logout",
                        tint = Color(0xFFDC2626)
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Consultation Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .wrapContentHeight(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = NavyBackground
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(NavyBackground, CharcoalBackground)
                            )
                        )
                        .padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = "LIVE Vet Consultation",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "Experienced Veterinarians",
                            style = MaterialTheme.typography.bodySmall,
                            color = EmeraldAccent
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "MWK 5,000",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TealAccent
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = onBookAppointment,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = EmeraldAccent
                            ),
                            shape = RoundedCornerShape(20.dp),
                            modifier = Modifier.height(38.dp)
                        ) {
                            Text(
                                text = "Consult Now",
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                fontSize = 12.sp
                            )
                        }
                    }
                    
                    // Illustration
                    Text(
                        text = "👨‍⚕️🐕",
                        fontSize = 64.sp
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(16.dp))

            // AI/ML Pet Health Scanner Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onMlScan),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDF4)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(EmeraldAccent, TealAccent)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🤖", fontSize = 24.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "AI/ML Pet Health Scanner",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NavyBackground
                            )
                            Text(
                                text = "Instant symptom & disease diagnosis",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextLight
                            )
                        }
                    }

                    Button(
                        onClick = onMlScan,
                        colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Scan Now", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // AnimalSense AI Bioacoustic Sound Analyzer Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .clickable(onClick = onAnimalSound),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        colors = listOf(Color(0xFF3B82F6), TealAccent)
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🎙️", fontSize = 24.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "AnimalSense AI Sound Detector",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NavyBackground
                            )
                            Text(
                                text = "Listen to Barks, Meows, Moos & Bleats",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextLight
                            )
                        }
                    }

                    Button(
                        onClick = onAnimalSound,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3B82F6)),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Listen", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Categories
            Text(
                text = "Categories",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = NavyBackground,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                categories.take(3).forEach { (name, icon) ->
                    CategoryItem(
                        name = name,
                        icon = icon,
                        isSelected = selectedCategory == name,
                        onClick = { selectedCategory = name }
                    )
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                categories.drop(3).forEach { (name, icon) ->
                    CategoryItem(
                        name = name,
                        icon = icon,
                        isSelected = selectedCategory == name,
                        onClick = { selectedCategory = name }
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Services Section
            Text(
                text = "Our Services",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = NavyBackground,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            // Service Cards
            ServiceCard(
                icon = "💉",
                title = "Vaccination",
                description = "Keep your pet healthy",
                onClick = onBookAppointment
            )
            
            ServiceCard(
                icon = "🏥",
                title = "General Checkup",
                description = "Regular health monitoring",
                onClick = onBookAppointment
            )
            
            ServiceCard(
                icon = "🔪",
                title = "Surgery",
                description = "Expert surgical care",
                onClick = onBookAppointment
            )
            
            ServiceCard(
                icon = "🦷",
                title = "Dental Care",
                description = "Oral health services",
                onClick = onBookAppointment
            )
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Prescription Ready Banner
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = Color(0xFFECFDF5)
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Description,
                            contentDescription = null,
                            tint = EmeraldAccent,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "Prescription is ready",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = NavyBackground
                            )
                            Text(
                                text = "Download your pet's prescription",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextLight
                            )
                        }
                    }
                    
                    IconButton(onClick = onReports) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Download",
                            tint = EmeraldAccent
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun CategoryItem(
    name: String,
    icon: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(
                    if (isSelected) {
                        EmeraldAccent
                    } else {
                        Color(0xFFF3F4F6)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = icon,
                fontSize = 28.sp
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = name,
            style = MaterialTheme.typography.bodySmall,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) EmeraldAccent else TextLight
        )
    }
}

@Composable
fun ServiceCard(
    icon: String,
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(EmeraldAccent, TealAccent)
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = icon,
                    fontSize = 24.sp
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = NavyBackground
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextLight
                )
            }
            
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextLight
            )
        }
    }
}

@Composable
fun BottomNavigationBar(
    onBookAppointment: () -> Unit,
    onMyBookings: () -> Unit,
    onReports: () -> Unit,
    onProfile: () -> Unit
) {
    var selectedItem by remember { mutableStateOf(0) }
    val navItemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = EmeraldAccent,
        selectedTextColor = EmeraldAccent,
        indicatorColor = EmeraldAccent.copy(alpha = 0.15f),
        unselectedIconColor = Color(0xFF64748B),
        unselectedTextColor = Color(0xFF1E293B)
    )

    NavigationBar(
        modifier = Modifier.fillMaxWidth(),
        containerColor = Color.White,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = selectedItem == 0,
            onClick = {
                selectedItem = 0
            },
            colors = navItemColors,
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Home"
                )
            },
            label = { Text("Home", fontWeight = FontWeight.Bold) }
        )

        NavigationBarItem(
            selected = selectedItem == 1,
            onClick = {
                selectedItem = 1
                onBookAppointment()
            },
            colors = navItemColors,
            icon = {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = "Book"
                )
            },
            label = { Text("Book", fontWeight = FontWeight.Bold) }
        )

        NavigationBarItem(
            selected = selectedItem == 2,
            onClick = {
                selectedItem = 2
                onMyBookings()
            },
            colors = navItemColors,
            icon = {
                Icon(
                    imageVector = Icons.Default.EventNote,
                    contentDescription = "Bookings"
                )
            },
            label = { Text("Bookings", fontWeight = FontWeight.Bold) }
        )

        NavigationBarItem(
            selected = selectedItem == 3,
            onClick = {
                selectedItem = 3
                onReports()
            },
            colors = navItemColors,
            icon = {
                Icon(
                    imageVector = Icons.Default.Description,
                    contentDescription = "Reports"
                )
            },
            label = { Text("Reports", fontWeight = FontWeight.Bold) }
        )

        NavigationBarItem(
            selected = selectedItem == 4,
            onClick = {
                selectedItem = 4
                onProfile()
            },
            colors = navItemColors,
            icon = {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = "Profile"
                )
            },
            label = { Text("Profile", fontWeight = FontWeight.Bold) }
        )
    }
}
