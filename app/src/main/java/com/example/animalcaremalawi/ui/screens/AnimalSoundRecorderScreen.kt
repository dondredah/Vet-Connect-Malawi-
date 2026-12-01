package com.example.animalcaremalawi.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Warning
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
import com.example.animalcaremalawi.ml.AnimalSoundAnalysisResult
import com.example.animalcaremalawi.ml.AnimalSoundMlClassifier
import com.example.animalcaremalawi.ui.theme.EmeraldAccent
import com.example.animalcaremalawi.ui.theme.NavyBackground
import com.example.animalcaremalawi.ui.theme.TealAccent
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnimalSoundRecorderScreen(
    onBackClick: () -> Unit,
    onBookService: (serviceName: String) -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var selectedSpecies by remember { mutableStateOf("Dog") }
    var isRecording by remember { mutableStateOf(false) }
    var recordingDuration by remember { mutableStateOf(0) }

    var isAnalyzing by remember { mutableStateOf(false) }
    var analysisResult by remember { mutableStateOf<AnimalSoundAnalysisResult?>(null) }

    // Pulsing Mic Animation
    val micPulseTransition = rememberInfiniteTransition(label = "micPulse")
    val micScale by micPulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRecording) 1.25f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = EaseInOutCubic),
            repeatMode = RepeatMode.Reverse
        ),
        label = "micScale"
    )

    // Recording Timer Logic
    LaunchedEffect(isRecording) {
        if (isRecording) {
            recordingDuration = 0
            while (isRecording && recordingDuration < 10) {
                delay(1000)
                recordingDuration++
            }
            if (isRecording) {
                isRecording = false
                isAnalyzing = true
                val result = AnimalSoundMlClassifier.analyzeAnimalSound(
                    context = context,
                    species = selectedSpecies,
                    durationSeconds = recordingDuration
                )
                analysisResult = result
                isAnalyzing = false
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "AnimalSense AI - Bioacoustic Sound AI",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium,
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
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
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
                            .size(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    colors = listOf(EmeraldAccent, TealAccent)
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Psychology,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = "Bioacoustic Sound Intelligence",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NavyBackground
                        )
                        Text(
                            text = "Analyze barks, meows, moos & bleats with AI",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF64748B)
                        )
                    }
                }
            }

            // Step 1: Select Animal Species
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "1. Select Animal Category",
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleSmall,
                        color = NavyBackground
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        AnimalSoundMlClassifier.supportedAnimals.chunked(2).forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                row.forEach { (speciesName, icon) ->
                                    val isSelected = selectedSpecies == speciesName
                                    FilterChip(
                                        selected = isSelected,
                                        onClick = { selectedSpecies = speciesName },
                                        label = { Text("$icon $speciesName", fontSize = 12.sp, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Step 2: Audio Recorder Console
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = NavyBackground),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isRecording) "Recording $selectedSpecies Sound..." else "Tap Mic to Record Animal Sound",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Simulated Waveform Visualizer Bar
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.height(40.dp)
                    ) {
                        repeat(12) { index ->
                            val barHeight = if (isRecording) (10..38).random().dp else 12.dp
                            Box(
                                modifier = Modifier
                                    .width(4.dp)
                                    .height(barHeight)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(if (isRecording) EmeraldAccent else Color.White.copy(alpha = 0.3f))
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Microphone Record Button
                    Box(
                        modifier = Modifier
                            .size((80 * micScale).dp)
                            .clip(CircleShape)
                            .background(if (isRecording) Color(0xFFEF4444) else EmeraldAccent)
                            .clickable {
                                if (isRecording) {
                                    isRecording = false
                                    isAnalyzing = true
                                    coroutineScope.launch {
                                        val result = AnimalSoundMlClassifier.analyzeAnimalSound(
                                            context = context,
                                            species = selectedSpecies,
                                            durationSeconds = recordingDuration.coerceAtLeast(3)
                                        )
                                        analysisResult = result
                                        isAnalyzing = false
                                    }
                                } else {
                                    isRecording = true
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = if (isRecording) "00:0${recordingDuration}s / 00:10s" else "Hold phone microphone near animal",
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 12.sp
                    )
                }
            }

            if (isAnalyzing) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(color = EmeraldAccent)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Analyzing bioacoustic waveform features...", fontSize = 13.sp, color = NavyBackground)
                    }
                }
            }

            // Results View
            val result = analysisResult
            if (result != null && !isAnalyzing) {
                val warningColor = when (result.healthWarningScore) {
                    "LOW" -> Color(0xFF10B981)
                    "MEDIUM" -> Color(0xFFF59E0B)
                    "HIGH_RISK" -> Color(0xFFEF4444)
                    else -> Color(0xFF10B981)
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Bioacoustic Interpretation", fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium, color = NavyBackground)

                            Surface(
                                color = warningColor.copy(alpha = 0.15f),
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Warning, contentDescription = null, tint = warningColor, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(result.healthWarningScore, color = warningColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "${result.species} - ${result.vocalizationType}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = EmeraldAccent
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "AI Model Confidence: ${result.confidence}%",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF64748B)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Surface(
                            color = Color(0xFFF1F5F9),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text("Acoustic Signature:", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = NavyBackground)
                                Text(result.acousticFeatures, fontSize = 11.sp, color = Color(0xFF475569))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = "Emotional State & Meaning:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = NavyBackground
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        Text(
                            text = "${result.emotionalState}. ${result.possibleMeaning}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF334155)
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Button(
                            onClick = { onBookService(result.recommendedVeterinaryAction) },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(containerColor = EmeraldAccent),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Book ${result.recommendedVeterinaryAction}", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
