package com.example.ui

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Habit
import com.example.data.model.LooksmaxReport
import com.example.data.model.UserProfile
import com.example.viewmodel.LooksmaxViewModel

// Gold and Charcoal obsidian luxury color theme
val ObsidianBg = Color(0xFF07070B)
val BasaltSurface = Color(0xFF11111E)
val BasaltSurfaceCard = Color(0xFF18182B)
val ChampagneGold = Color(0xFFE5C158)
val DarkGold = Color(0xFF9E812F)
val NeonCyan = Color(0xFF00E5FF)
val CharcoalGray = Color(0xFF2E2E3E)
val LightGrayText = Color(0xFFD4D4E0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: LooksmaxViewModel,
    userProfile: UserProfile,
    allReports: List<LooksmaxReport>,
    allHabits: List<Habit>,
    onNavigateToScan: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.Bolt,
                            contentDescription = "Aura",
                            tint = ChampagneGold,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AURAMAX",
                            fontWeight = FontWeight.Black,
                            letterSpacing = 2.sp,
                            color = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ObsidianBg,
                    titleContentColor = Color.White
                )
            )
        },
        containerColor = ObsidianBg
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Level & Points Tracker
            item {
                AuraLevelCard(userProfile)
            }

            // 2. Action Buttons (AI Scan, Rules)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onNavigateToScan,
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .testTag("ai_scan_action_btn"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ChampagneGold,
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = "Scan")
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("NEW AI ANALYSIS", fontWeight = FontWeight.Bold)
                    }
                }
            }

            // 3. Daily Habits Quick list
            item {
                SectionHeader(title = "DAILY LOOKSMAX ROUTINE", icon = Icons.Default.CheckCircle)
            }

            if (allHabits.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = BasaltSurface),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = "Initializing default high-impact habits and looksmaxxing exercises...",
                            modifier = Modifier.padding(16.dp),
                            color = LightGrayText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                val incompleteFirst = allHabits.sortedBy { it.isCompleted }
                items(incompleteFirst.take(5)) { habit ->
                    HabitQuickRow(habit = habit, onToggle = { viewModel.updateHabit(habit) })
                }
            }

            // 4. Current Top 10 Priorities summary (loaded from last report, else placeholder details)
            item {
                SectionHeader(title = "ACTIVE RESTRUCTURING GOALS", icon = Icons.Default.TrendingUp)
            }

            item {
                ActivePrioritiesCard(
                    report = allReports.firstOrNull(),
                    profile = userProfile,
                    onNavigateToScan = onNavigateToScan
                )
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
fun AuraLevelCard(profile: UserProfile) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = BasaltSurface)
    ) {
        Column(
            modifier = Modifier
                .background(
                    Brush.verticalGradient(
                        colors = listOf(BasaltSurface, BasaltSurfaceCard)
                    )
                )
                .padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "AURA LEVEL",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = ChampagneGold,
                        letterSpacing = 1.5.sp
                    )
                    Text(
                        text = "LVL ${profile.auraLevel}",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                }

                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(ChampagneGold.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Bolt,
                        contentDescription = "Aura Level",
                        tint = ChampagneGold,
                        modifier = Modifier.size(36.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Progress bar
            val progress = (profile.auraPoints / 100f).coerceIn(0f, 1f)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${profile.auraPoints} / 100 PTS TO NEXT LEVEL",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = LightGrayText
                )
                Text(
                    text = "${(progress * 100).toInt()}%",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = ChampagneGold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape),
                color = ChampagneGold,
                trackColor = CharcoalGray
            )

            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.Security,
                    contentDescription = "Tier",
                    tint = NeonCyan,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Rank Tier: ${if (profile.auraLevel < 3) "Bronze Ascendant" else if (profile.auraLevel < 6) "Silver Giga-Aura" else "Elite Chadmaster"}",
                    fontSize = 11.sp,
                    color = NeonCyan,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@Composable
fun HabitQuickRow(habit: Habit, onToggle: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("habit_quick_row_${habit.id}")
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (habit.isCompleted) BasaltSurfaceCard.copy(alpha = 0.6f) else BasaltSurfaceCard
        )
    ) {
        Row(
            modifier = Modifier
                .padding(14.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                IconButton(
                    onClick = onToggle,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (habit.isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                        contentDescription = "Toggle Complete",
                        tint = if (habit.isCompleted) ChampagneGold else CharcoalGray
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = habit.name,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = if (habit.isCompleted) LightGrayText.copy(alpha = 0.5f) else Color.White
                    )
                    Text(
                        text = "Streak: ${habit.streak} days • Category: ${habit.category}",
                        fontSize = 11.sp,
                        color = if (habit.isCompleted) ChampagneGold.copy(alpha = 0.5f) else ChampagneGold
                    )
                }
            }
            
            Text(
                text = "+${habit.auraPointsReward} XP",
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                color = if (habit.isCompleted) CharcoalGray else NeonCyan
            )
        }
    }
}

@Composable
fun SectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = ChampagneGold,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            letterSpacing = 1.2.sp,
            color = Color.White
        )
    }
}

@Composable
fun ActivePrioritiesCard(report: LooksmaxReport?, profile: UserProfile, onNavigateToScan: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = BasaltSurfaceCard)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            if (report != null) {
                Text(
                    text = "Aesthetic Targets for ${profile.faceShape} Face",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Current Structural Score: ${report.estimatedRating} • Max Potential: ${report.potentialRating}",
                    fontSize = 12.sp,
                    color = ChampagneGold,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(12.dp))
                
                // Parse and display top lines from improvement priorities
                val rawPriorities = report.improvementPriorities
                val cleanLines = rawPriorities.lines()
                    .filter { it.contains(":") || it.contains(".") || it.trim().startsWith("-") || it.trim().startsWith("1") }
                    .take(4)

                if (cleanLines.isNotEmpty()) {
                    cleanLines.forEach { line ->
                        Row(
                            modifier = Modifier.padding(vertical = 3.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardDoubleArrowRight,
                                contentDescription = null,
                                tint = NeonCyan,
                                modifier = Modifier
                                    .size(16.dp)
                                    .padding(top = 2.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = line.replace("^\\s*[-*0-9.]+\\s*".toRegex(), ""),
                                fontSize = 13.sp,
                                color = LightGrayText
                            )
                        }
                    }
                } else {
                    Text(
                        text = "Interactive roadmap initialized. Complete more daily habits or run an upgraded scanning pass to revise your structure goals.",
                        fontSize = 13.sp,
                        color = LightGrayText
                    )
                }
            } else {
                Text(
                    text = "No Active Analysis Found",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "Generate your first looksmaxxing report to extract your custom Top 10 Improvement Priorities, haircut suitability, body fat benchmarks, and custom skin care schedules.",
                    fontSize = 13.sp,
                    color = LightGrayText
                )
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = onNavigateToScan,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CharcoalGray,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text("RUN FIRST AI PORTRAIT SCAN", fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                }
            }
        }
    }
}
