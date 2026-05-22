package com.example.ui

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.LooksmaxReport
import com.example.data.model.UserProfile
import com.example.viewmodel.LooksmaxViewModel
import com.example.viewmodel.ScanState
import kotlinx.coroutines.delay
import java.io.InputStream

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ScanScreen(
    viewModel: LooksmaxViewModel,
    profile: UserProfile,
    reportsList: List<LooksmaxReport>
) {
    val context = LocalContext.current
    val scanState by viewModel.scanState.collectAsState()
    val apiKeySet by viewModel.apiKeySet.collectAsState()

    // Interactive Quiz / Self-Assessment Form state variables
    var nameState by remember { mutableStateOf(profile.name) }
    var genderState by remember { mutableStateOf(profile.gender) }
    var ageState by remember { mutableStateOf(profile.age.toString()) }
    var faceShapeState by remember { mutableStateOf(profile.faceShape) }
    var hairGoalState by remember { mutableStateOf(profile.hairGoal) }
    var skinTypeState by remember { mutableStateOf(profile.skinType) }
    var bodyFatState by remember { mutableStateOf(profile.bodyFatGoal) }
    var aestheticState by remember { mutableStateOf(profile.styleAesthetic) }

    // Photo picker setup
    var selectedImgUri by remember { mutableStateOf<Uri?>(null) }
    var selectedBitmap by remember { mutableStateOf<Bitmap?>(null) }

    val photoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedImgUri = uri
            try {
                val inputStream: InputStream? = context.contentResolver.openInputStream(uri)
                selectedBitmap = BitmapFactory.decodeStream(inputStream)
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    var selectedReportId by remember { mutableStateOf<Int?>(null) }
    val activeReport = remember(reportsList, scanState, selectedReportId) {
        when {
            selectedReportId != null -> reportsList.find { it.id == selectedReportId }
            scanState is ScanState.Success -> (scanState as ScanState.Success).report
            reportsList.isNotEmpty() -> reportsList.first()
            else -> null
        }
    }

    // Toggle between Actual API call and local sandbox practice pass
    var useSandboxMode by remember { mutableStateOf(!apiKeySet) }

    Box(modifier = Modifier.fillMaxSize().background(ObsidianBg)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Screen Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Portrait,
                        contentDescription = "Analysis",
                        tint = ChampagneGold,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "BIOMETRICS SCANNER",
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        letterSpacing = 1.sp,
                        color = Color.White
                    )
                }

                if (activeReport != null) {
                    TextButton(
                        onClick = {
                            selectedReportId = null
                            selectedBitmap = null
                            selectedImgUri = null
                            viewModel.triggerScan(null, true) // Clear back to screen input or reload
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = ChampagneGold)
                    ) {
                        Icon(imageVector = Icons.Default.Refresh, contentDescription = "New Scan", modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("NEW ANALYSIS", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            if (activeReport == null && scanState !is ScanState.Loading) {
                // RENDER PROFILE QUESTIONNAIRE & PHOTO SELECTION FORM
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        Text(
                            text = "Configure Biometric Profile & Assets",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = ChampagneGold,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Fill in your self-assessed structure parameters or load a selfie below. Our elite model parses alignment coordinates for optimal styling.",
                            fontSize = 12.sp,
                            color = LightGrayText,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    // Photo box
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .border(1.dp, ChampagneGold.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                .clickable { photoLauncher.launch("image/*") },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = BasaltSurfaceCard)
                        ) {
                            Box(
                                modifier = Modifier.fillMaxSize(),
                                contentAlignment = Alignment.Center
                            ) {
                                val bmp = selectedBitmap
                                if (bmp != null) {
                                    Image(
                                        bitmap = bmp.asImageBitmap(),
                                        contentDescription = "Portrait Image",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f))
                                                )
                                            )
                                    )
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(imageVector = Icons.Default.Cached, contentDescription = "Change", tint = ChampagneGold)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Tap to Change Photo", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                    }
                                } else {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier.padding(16.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.AddAPhoto,
                                            contentDescription = "Add Photo",
                                            tint = ChampagneGold,
                                            modifier = Modifier.size(44.dp)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = "UPLOAD SELFIE OR PROFILE PORTRAIT",
                                            fontWeight = FontWeight.Black,
                                            fontSize = 11.sp,
                                            letterSpacing = 1.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "Optional. Enables deep visual scans of cheeks, eyes & hairline alignment.",
                                            fontSize = 11.sp,
                                            color = LightGrayText,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(top = 4.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // User Inputs & Self-Assessment Questionnaire Quiz
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = BasaltSurface),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("STRUCTURE PARAMETERS", fontWeight = FontWeight.Black, fontSize = 12.sp, color = ChampagneGold)
                                
                                // Name Input
                                OutlinedTextField(
                                    value = nameState,
                                    onValueChange = { nameState = it },
                                    label = { Text("Profile Name") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ChampagneGold,
                                        focusedLabelColor = ChampagneGold,
                                        cursorColor = ChampagneGold,
                                        unfocusedLabelColor = LightGrayText,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    )
                                )

                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    // Biological Gender Select
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Biological Gender", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ChampagneGold, modifier = Modifier.padding(bottom = 4.dp))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(BasaltSurfaceCard, RoundedCornerShape(8.dp))
                                                .border(0.5.dp, CharcoalGray, RoundedCornerShape(8.dp))
                                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                                .clickable { genderState = if (genderState == "Male") "Female" else "Male" },
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(genderState, color = Color.White, fontSize = 13.sp)
                                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = ChampagneGold)
                                        }
                                    }
                                    // Age Input
                                    OutlinedTextField(
                                        value = ageState,
                                        onValueChange = { ageState = it },
                                        label = { Text("Age") },
                                        modifier = Modifier.weight(1f),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = ChampagneGold,
                                            focusedLabelColor = ChampagneGold,
                                            cursorColor = ChampagneGold,
                                            unfocusedLabelColor = LightGrayText,
                                            focusedTextColor = Color.White,
                                            unfocusedTextColor = Color.White
                                        )
                                    )
                                }

                                // Face Shape List selection
                                Text("Select Face Shape archetype", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ChampagneGold)
                                val faceShapes = listOf("Oval", "Square", "Round", "Heart", "Oblong", "Diamond")
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    faceShapes.forEach { shape ->
                                        val isSelected = faceShapeState == shape
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(if (isSelected) ChampagneGold else BasaltSurfaceCard)
                                                .border(1.dp, if (isSelected) Color.White else CharcoalGray, RoundedCornerShape(8.dp))
                                                .clickable { faceShapeState = shape }
                                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = shape,
                                                fontSize = 12.sp,
                                                color = if (isSelected) Color.Black else Color.White,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }

                                // Hair Goal / Skin type
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Skin Type", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ChampagneGold, modifier = Modifier.padding(bottom = 4.dp))
                                        val skinTypes = listOf("Oily/Combination", "Dry", "Sensitive", "Normal")
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(BasaltSurfaceCard, RoundedCornerShape(8.dp))
                                                .border(0.5.dp, CharcoalGray, RoundedCornerShape(8.dp))
                                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                                .clickable {
                                                    val nextIdx = (skinTypes.indexOf(skinTypeState) + 1) % skinTypes.size
                                                    skinTypeState = skinTypes[nextIdx]
                                                },
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(skinTypeState, color = Color.White, fontSize = 12.sp)
                                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = ChampagneGold)
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Target Body Fat", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ChampagneGold, modifier = Modifier.padding(bottom = 4.dp))
                                        val fatTiers = listOf("10%", "12%", "15%", "18%")
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(BasaltSurfaceCard, RoundedCornerShape(8.dp))
                                                .border(0.5.dp, CharcoalGray, RoundedCornerShape(8.dp))
                                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                                .clickable {
                                                    val nextIdx = (fatTiers.indexOf(bodyFatState) + 1) % fatTiers.size
                                                    bodyFatState = fatTiers[nextIdx]
                                                },
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(bodyFatState, color = Color.White, fontSize = 12.sp)
                                            Icon(imageVector = Icons.Default.ArrowDropDown, contentDescription = null, tint = ChampagneGold)
                                        }
                                    }
                                }

                                // Hair Cut and Aesthetic Input
                                OutlinedTextField(
                                    value = hairGoalState,
                                    onValueChange = { hairGoalState = it },
                                    label = { Text("Active Hair Cut / Goal (e.g., Flow Cut, Buzzcut)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ChampagneGold,
                                        focusedLabelColor = ChampagneGold,
                                        cursorColor = ChampagneGold,
                                        unfocusedLabelColor = LightGrayText,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    )
                                )

                                OutlinedTextField(
                                    value = aestheticState,
                                    onValueChange = { aestheticState = it },
                                    label = { Text("Style Preference (e.g., Quiet Luxury, Cyberpunk)") },
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = ChampagneGold,
                                        focusedLabelColor = ChampagneGold,
                                        cursorColor = ChampagneGold,
                                        unfocusedLabelColor = LightGrayText,
                                        focusedTextColor = Color.White,
                                        unfocusedTextColor = Color.White
                                    )
                                )
                            }
                        }
                    }

                    // Secret Settings info or Toggle Sandbox mode
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = BasaltSurfaceCard),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Aesthetic Sandbox Practice Pass",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            color = Color.White
                                        )
                                        Text(
                                            text = "If active, creates an elite personalized looksmaxxing audit based on biometric quiz parameters offline.",
                                            fontSize = 11.sp,
                                            color = LightGrayText
                                        )
                                    }
                                    Switch(
                                        checked = useSandboxMode,
                                        onCheckedChange = { useSandboxMode = it },
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.Black,
                                            checkedTrackColor = ChampagneGold,
                                            uncheckedBorderColor = CharcoalGray
                                        )
                                    )
                                }

                                if (!apiKeySet && !useSandboxMode) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .background(Color(0xFF8C1D1D).copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                            .border(0.5.dp, Color(0xFFE53935), RoundedCornerShape(6.dp))
                                            .padding(8.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Warning, contentDescription = "Error", tint = Color(0xFFEF5350), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "No Gemini API key detected. Please secure a key in AI Studio Secrets panel, or toggle Sandbox Mode above for instant full analysis.",
                                            fontSize = 11.sp,
                                            color = Color(0xFFFFCDD2)
                                        )
                                    }
                                } else if (apiKeySet) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .background(Color(0xFF1B5E20).copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                                            .border(0.5.dp, Color(0xFF4CAF50), RoundedCornerShape(6.dp))
                                            .padding(8.dp)
                                    ) {
                                        Icon(imageVector = Icons.Default.Check, contentDescription = "Active", tint = Color(0xFF4CAF50), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "Gemini AI Live Access Connected successfully.",
                                            fontSize = 11.sp,
                                            color = Color(0xFFC8E6C9)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Trigger button
                    item {
                        Button(
                            onClick = {
                                // Save profile variables to database
                                viewModel.saveProfile(
                                    profile.copy(
                                        name = nameState,
                                        gender = genderState,
                                        age = ageState.toIntOrNull() ?: 21,
                                        faceShape = faceShapeState,
                                        hairGoal = hairGoalState,
                                        skinType = skinTypeState,
                                        bodyFatGoal = bodyFatState,
                                        styleAesthetic = aestheticState
                                    )
                                )
                                // Launch analysis
                                viewModel.triggerScan(selectedBitmap, useSandboxMode)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .testTag("run_biometrics_scan"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (useSandboxMode) NeonCyan else ChampagneGold,
                                contentColor = Color.Black
                            ),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(imageVector = Icons.Default.AutoAwesome, contentDescription = "Aura")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (useSandboxMode) "GENERATE SANDBOX REPORT" else "RUN UPGRADED PORTRAIT SCAN",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            } else if (scanState is ScanState.Loading) {
                // RUN SCANNING LOADING MATRIX ANIMATION
                ScanAnimationScreen()
            } else {
                // RENDER TABS AND GRAPHICAL LOOKSMAXXING AUDIT
                LooksmaxReportDetail(
                    report = activeReport!!,
                    onClearSelected = { selectedReportId = null },
                    reportsList = reportsList,
                    onSelectPastReport = { selectedReportId = it }
                )
            }
        }
    }
}

@Composable
fun ScanAnimationScreen() {
    var progress by remember { mutableStateOf(0) }
    var currentSubTask by remember { mutableStateOf("Initializing biometrics matrix...") }

    LaunchedEffect(Unit) {
        val tasks = listOf(
            "Detecting orbital canthus tilt...",
            "Tracing mandibular bone coordinates...",
            "Calculating facial third proportion ratios...",
            "Measuring skin congestion & tone index...",
            "Estimating vascular subcutaneous fat index...",
            "Compiling elite looksmax priorities..."
        )
        for (i in 1..100) {
            delay(35)
            progress = i
            if (i == 15) currentSubTask = tasks[0]
            if (i == 32) currentSubTask = tasks[1]
            if (i == 50) currentSubTask = tasks[2]
            if (i == 68) currentSubTask = tasks[3]
            if (i == 82) currentSubTask = tasks[4]
            if (i == 95) currentSubTask = tasks[5]
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(160.dp)
                .clip(CircleShape)
                .border(2.dp, ChampagneGold, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Fingerprint,
                contentDescription = "Scanning",
                tint = NeonCyan,
                modifier = Modifier.size(80.dp)
            )
            CircularProgressIndicator(
                progress = { progress / 100f },
                modifier = Modifier.fillMaxSize(),
                color = ChampagneGold,
                strokeWidth = 3.dp
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = "SCANNING AESTHETIC SIGNATURE",
            fontWeight = FontWeight.Black,
            fontSize = 16.sp,
            color = Color.White,
            letterSpacing = 2.sp
        )
        Text(
            text = "$progress%",
            fontSize = 44.sp,
            fontWeight = FontWeight.Black,
            color = ChampagneGold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = currentSubTask,
            fontSize = 13.sp,
            color = LightGrayText,
            fontFamily = FontFamily.Monospace,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))
        LinearProgressIndicator(
            progress = { progress / 100f },
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .clip(CircleShape),
            color = NeonCyan,
            trackColor = CharcoalGray
        )
    }
}

@Composable
fun LooksmaxReportDetail(
    report: LooksmaxReport,
    onClearSelected: () -> Unit,
    reportsList: List<LooksmaxReport>,
    onSelectPastReport: (Int) -> Unit
) {
    var activeTabIdx by remember { mutableStateOf(0) }
    val tabTitles = listOf(
        "Rating & Honesty",
        "Face Analysis",
        "10 Priorities",
        "Grooming & Hair",
        "Fitness & Physique",
        "Style & Colors",
        "Social Presence",
        "Advanced Actions"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Double Ratings Gauge
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = BasaltSurface),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(BasaltSurface, BasaltSurfaceCard)
                        )
                    )
                    .padding(16.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(text = "CURRENT SCALE", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = LightGrayText, letterSpacing = 1.sp)
                    Text(
                        text = report.estimatedRating,
                        fontSize = 24.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Black
                    )
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(imageVector = Icons.Default.TrendingFlat, contentDescription = "Potential", tint = ChampagneGold)
                    Text(text = "MAX POTENTIAL", fontSize = 9.sp, color = ChampagneGold, fontWeight = FontWeight.Bold)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(text = "AURA POTENTIAL", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = ChampagneGold, letterSpacing = 1.sp)
                    Text(
                        text = report.potentialRating,
                        fontSize = 24.sp,
                        color = NeonCyan,
                        fontWeight = FontWeight.Black
                    )
                }
            }
        }

        // Horizontal Tab Layout
        ScrollableTabRow(
            selectedTabIndex = activeTabIdx,
            containerColor = ObsidianBg,
            contentColor = ChampagneGold,
            edgePadding = 16.dp,
            indicator = { tabPositions ->
                TabRowDefaults.SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[activeTabIdx]),
                    color = ChampagneGold
                )
            }
        ) {
            tabTitles.forEachIndexed { idx, title ->
                val isSelected = activeTabIdx == idx
                Tab(
                    selected = isSelected,
                    onClick = { activeTabIdx = idx }
                ) {
                    Text(
                        text = title,
                        color = if (isSelected) ChampagneGold else LightGrayText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }
            }
        }

        // Report Body Container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    when (activeTabIdx) {
                        0 -> {
                            // Current Rating & Brutal Honesty Section
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFF3F1919).copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(imageVector = Icons.Default.Gavel, contentDescription = "Brutal", tint = Color(0xFFEF5350))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("BRUTAL HONESTY (OBJECTIVE)", fontWeight = FontWeight.Black, color = Color(0xFFEF5350), letterSpacing = 1.2.sp)
                                        }
                                        Spacer(modifier = Modifier.height(10.dp))
                                        MarkdownText(report.brutalHonesty)
                                    }
                                }

                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = BasaltSurfaceCard),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Text("TRANSFORMATION PROFILE POTENTIAL", fontWeight = FontWeight.Bold, color = ChampagneGold)
                                        Spacer(modifier = Modifier.height(8.dp))
                                        MarkdownText(report.finalPotential)
                                    }
                                }
                            }
                        }
                        1 -> SectionCard(title = "1. FACE ANALYSIS & COORDINATES", content = report.faceAnalysis)
                        2 -> SectionCard(title = "2. ROADMAP FOR RECONSTRUCTION", content = report.improvementPriorities, highlightColor = NeonCyan)
                        3 -> SectionCard(title = "3. SUITABILITIES & FRAGRANCE", content = report.groomingAdvice)
                        4 -> SectionCard(title = "4. PHYSIQUE & BODY COMPOSITION", content = report.fitnessPhysique)
                        5 -> SectionCard(title = "5. DESIGN ARCHETYPE & PALETTES", content = report.fashionStyle)
                        6 -> SectionCard(title = "6. MANNERS & VOCAL CALIBRATION", content = report.socialPresence)
                        7 -> {
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                SubSectionCard(title = "FREE TACTICS", content = report.advancedFree, headerColor = NeonCyan)
                                SubSectionCard(title = "BUDGET/CHEAP ROUTINES", content = report.advancedCheap, headerColor = LightGrayText)
                                SubSectionCard(title = "PREMIUM NON-SURGICAL PATHS", content = report.advancedExpensive, headerColor = ChampagneGold)
                                SubSectionCard(title = "STRUCTURAL SURGICAL ADJUSTS", content = report.advancedSurgical, headerColor = Color(0xFFE57373))
                            }
                        }
                    }
                }

                // If they have past reports, render a small picker at the bottom of the active tab for fast chronological checks
                if (reportsList.size > 1) {
                    item {
                        Divider(modifier = Modifier.padding(vertical = 12.dp), color = CharcoalGray)
                        Text(
                            text = "CHRONOLOGICAL SCAN HISTORY LOG",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 1.2.sp,
                            color = ChampagneGold,
                            modifier = Modifier.padding(bottom = 6.dp)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            reportsList.take(4).forEach { past ->
                                val isActive = past.id == report.id
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (isActive) ChampagneGold else BasaltSurfaceCard)
                                        .border(0.5.dp, CharcoalGray, RoundedCornerShape(8.dp))
                                        .clickable { onSelectPastReport(past.id) }
                                        .padding(horizontal = 10.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "Scan ${reportsList.indexOf(past) + 1}",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isActive) Color.Black else Color.White
                                    )
                                }
                            }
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

@Composable
fun SectionCard(title: String, content: String, highlightColor: Color = ChampagneGold) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = BasaltSurfaceCard),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, fontWeight = FontWeight.Black, color = highlightColor, fontSize = 14.sp, letterSpacing = 1.2.sp)
            Spacer(modifier = Modifier.height(12.dp))
            MarkdownText(content)
        }
    }
}

@Composable
fun SubSectionCard(title: String, content: String, headerColor: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = BasaltSurface),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(text = title, fontWeight = FontWeight.Bold, color = headerColor, fontSize = 12.sp, letterSpacing = 1.sp)
            Spacer(modifier = Modifier.height(8.dp))
            MarkdownText(content)
        }
    }
}

// Simple and highly robust Markdown string parser for clean rendering inside columns
@Composable
fun MarkdownText(markdown: String) {
    val cleanContent = markdown.trim()
    if (cleanContent.isBlank()) {
        Text("No advisory text compiled for this section.", color = LightGrayText, fontSize = 12.sp, fontStyle = FontStyle.Italic)
        return
    }

    val paragraphs = cleanContent.split("\n")
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        paragraphs.forEach { para ->
            val textLine = para.trim()
            if (textLine.startsWith("-") || textLine.startsWith("*")) {
                // Bullet line
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    Text("•", modifier = Modifier.padding(end = 6.dp), color = ChampagneGold, fontWeight = FontWeight.Bold)
                    Text(
                        text = textLine.substring(1).trim().replace("**", ""),
                        color = LightGrayText,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            } else if (textLine.startsWith("#")) {
                // Topic Sub-header
                Text(
                    text = textLine.replace("#", "").trim().replace("**", ""),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(top = 6.dp, bottom = 2.dp)
                )
            } else if (textLine.isNotBlank()) {
                // Normal paragraph with potential bold highlights inline
                Text(
                    text = textLine.replace("**", ""),
                    color = LightGrayText,
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            }
        }
    }
}
