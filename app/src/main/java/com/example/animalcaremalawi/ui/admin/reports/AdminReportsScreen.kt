package com.example.animalcaremalawi.ui.admin.reports

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FilePresent
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.TableChart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.animalcaremalawi.data.models.Report
import com.example.animalcaremalawi.reports.ReportExporter
import com.example.animalcaremalawi.ui.theme.EmeraldAccent
import com.example.animalcaremalawi.ui.theme.TealAccent
import com.example.animalcaremalawi.viewmodel.AdminReportsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminReportsScreen(
    onBackClick: () -> Unit,
    viewModel: AdminReportsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val reports by viewModel.reports.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()

    var selectedTab by remember { mutableStateOf(0) } // 0: Reports List, 1: Data Analytics

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Reports & Analytics",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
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
            // Navigation Tab Row
            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.White,
                contentColor = EmeraldAccent
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            "Clinical Reports",
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 0) EmeraldAccent else Color(0xFF1E293B)
                        )
                    },
                    icon = {
                        Icon(
                            Icons.Default.FilePresent,
                            contentDescription = null,
                            tint = if (selectedTab == 0) EmeraldAccent else Color(0xFF64748B)
                        )
                    }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            "Visual Analytics",
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == 1) EmeraldAccent else Color(0xFF1E293B)
                        )
                    },
                    icon = {
                        Icon(
                            Icons.Default.Assessment,
                            contentDescription = null,
                            tint = if (selectedTab == 1) EmeraldAccent else Color(0xFF64748B)
                        )
                    }
                )
            }

            if (selectedTab == 0) {
                // Export Bar Card
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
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
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = null,
                                tint = EmeraldAccent
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "Export & Download Reports",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Download reports in PDF, Excel (.xls), or CSV formats",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // PDF Button
                            Button(
                                onClick = {
                                    val pdfFile = ReportExporter.exportToPdf(context, "Clinical_Summary", reports)
                                    pdfFile?.let { ReportExporter.shareFile(context, it, "application/pdf") }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            // Excel Button
                            Button(
                                onClick = {
                                    val excelFile = ReportExporter.exportToExcel(context, "Clinical_Summary", reports)
                                    excelFile?.let { ReportExporter.shareFile(context, it, "application/vnd.ms-excel") }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Excel", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }

                            // CSV Button
                            OutlinedButton(
                                onClick = {
                                    val csvFile = ReportExporter.exportToCsv(context, "Clinical_Summary", reports)
                                    csvFile?.let { ReportExporter.shareFile(context, it, "text/csv") }
                                },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("CSV", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Reports list
                when {
                    isLoading -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator()
                        }
                    }
                    reports.isEmpty() -> {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No clinical reports available",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )
                        }
                    }
                    else -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(reports) { report ->
                                AdminReportCard(report = report, context = context)
                            }
                        }
                    }
                }
            } else {
                // Visual Data Analytics View
                ReportsAnalyticsView(reports = reports)
            }
        }
    }

    // Error message
    errorMessage?.let { message ->
        AlertDialog(
            onDismissRequest = { viewModel.clearError() },
            title = { Text("Error") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearError() }) {
                    Text("OK")
                }
            }
        )
    }
}

@Composable
fun AdminReportCard(
    report: Report,
    context: android.content.Context
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(EmeraldAccent, TealAccent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("📋", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = report.reportType,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Appointment #${report.appointmentId} • ${report.generatedAt ?: "Today"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                color = Color(0xFFF8FAFC),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = report.content,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF334155),
                    modifier = Modifier.padding(12.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                // PDF Download
                IconButton(onClick = {
                    val pdf = ReportExporter.exportToPdf(context, "Report_${report.id}", listOf(report))
                    pdf?.let { ReportExporter.shareFile(context, it, "application/pdf") }
                }) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = "PDF", tint = Color(0xFFDC2626))
                }

                // Excel Download
                IconButton(onClick = {
                    val excel = ReportExporter.exportToExcel(context, "Report_${report.id}", listOf(report))
                    excel?.let { ReportExporter.shareFile(context, it, "application/vnd.ms-excel") }
                }) {
                    Icon(Icons.Default.TableChart, contentDescription = "Excel", tint = Color(0xFF16A34A))
                }

                // Share Button
                IconButton(onClick = {
                    val csv = ReportExporter.exportToCsv(context, "Report_${report.id}", listOf(report))
                    csv?.let { ReportExporter.shareFile(context, it, "text/csv") }
                }) {
                    Icon(Icons.Default.Share, contentDescription = "Share", tint = EmeraldAccent)
                }
            }
        }
    }
}

@Composable
fun ReportsAnalyticsView(reports: List<Report>) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Performance & Service Distribution",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Visualized breakdown of veterinary appointments & medical services",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
        }

        // Service Distribution Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📊 Top Requested Veterinary Services",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val serviceData = listOf(
                        "Deworming Treatment" to 0.85f,
                        "Vaccination & Rabies" to 0.70f,
                        "Pet Grooming" to 0.55f,
                        "Spay & Neuter Surgery" to 0.40f,
                        "Farm Livestock Visit" to 0.30f
                    )

                    serviceData.forEach { (serviceName, ratio) ->
                        Column(modifier = Modifier.padding(vertical = 6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(serviceName, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                                Text("${(ratio * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = EmeraldAccent)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            LinearProgressIndicator(
                                progress = { ratio },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = EmeraldAccent,
                                trackColor = Color(0xFFE2E8F0)
                            )
                        }
                    }
                }
            }
        }

        // Appointment Status Breakdown
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "📈 Appointment Status Breakdown",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    val statusData = listOf(
                        Triple("Confirmed / Approved", 0.65f, Color(0xFF10B981)),
                        Triple("Pending Review", 0.20f, Color(0xFFF59E0B)),
                        Triple("Completed", 0.10f, Color(0xFF3B82F6)),
                        Triple("Cancelled / Rejected", 0.05f, Color(0xFFEF4444))
                    )

                    statusData.forEach { (statusLabel, ratio, color) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(color)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(statusLabel, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                            }
                            Text("${(ratio * 100).toInt()}%", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
                        }
                        LinearProgressIndicator(
                            progress = { ratio },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(4.dp)),
                            color = color,
                            trackColor = Color(0xFFF1F5F9)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}
