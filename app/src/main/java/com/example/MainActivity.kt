package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesomeMotion
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider
import com.example.ui.*
import com.example.viewmodel.LooksmaxViewModel

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    
    val viewModel = ViewModelProvider(this)[LooksmaxViewModel::class.java]

    val auraColorScheme = darkColorScheme(
        primary = ChampagneGold,
        onPrimary = Color.Black,
        secondary = NeonCyan,
        onSecondary = Color.Black,
        background = ObsidianBg,
        onBackground = Color.White,
        surface = BasaltSurface,
        onSurface = Color.White,
        surfaceVariant = BasaltSurfaceCard,
        onSurfaceVariant = LightGrayText,
        outline = CharcoalGray
    )

    setContent {
      MaterialTheme(colorScheme = auraColorScheme) {
        MainAppScreen(viewModel)
      }
    }
  }
}

@Composable
fun MainAppScreen(viewModel: LooksmaxViewModel) {
  var activeScreenTab by remember { mutableStateOf(0) }
  
  val userProfile by viewModel.userProfile.collectAsState()
  val allReports by viewModel.allReports.collectAsState()
  val allHabits by viewModel.allHabits.collectAsState()

  Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = ObsidianBg,
      bottomBar = {
        NavigationBar(
            containerColor = BasaltSurface,
            contentColor = ChampagneGold
        ) {
          NavigationBarItem(
              selected = activeScreenTab == 0,
              onClick = { activeScreenTab = 0 },
              icon = { Icon(imageVector = Icons.Default.Dashboard, contentDescription = "Home") },
              label = { Text("Home", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
              colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = Color.Black,
                  selectedTextColor = ChampagneGold,
                  unselectedIconColor = LightGrayText,
                  unselectedTextColor = LightGrayText,
                  indicatorColor = ChampagneGold
              )
          )
          NavigationBarItem(
              selected = activeScreenTab == 1,
              onClick = { activeScreenTab = 1 },
              icon = { Icon(imageVector = Icons.Default.PhotoCamera, contentDescription = "Scan") },
              label = { Text("AI Scan", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
              colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = Color.Black,
                  selectedTextColor = ChampagneGold,
                  unselectedIconColor = LightGrayText,
                  unselectedTextColor = LightGrayText,
                  indicatorColor = ChampagneGold
              )
          )
          NavigationBarItem(
              selected = activeScreenTab == 2,
              onClick = { activeScreenTab = 2 },
              icon = { Icon(imageVector = Icons.Default.CheckCircle, contentDescription = "Routines") },
              label = { Text("Routines", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
              colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = Color.Black,
                  selectedTextColor = ChampagneGold,
                  unselectedIconColor = LightGrayText,
                  unselectedTextColor = LightGrayText,
                  indicatorColor = ChampagneGold
              )
          )
          NavigationBarItem(
              selected = activeScreenTab == 3,
              onClick = { activeScreenTab = 3 },
              icon = { Icon(imageVector = Icons.Default.AutoAwesomeMotion, contentDescription = "Vault") },
              label = { Text("Vault", fontSize = 11.sp, fontWeight = FontWeight.Bold) },
              colors = NavigationBarItemDefaults.colors(
                  selectedIconColor = Color.Black,
                  selectedTextColor = ChampagneGold,
                  unselectedIconColor = LightGrayText,
                  unselectedTextColor = LightGrayText,
                  indicatorColor = ChampagneGold
              )
          )
        }
      }
  ) { innerPadding ->
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(innerPadding)
    ) {
      userProfile?.let { profile ->
        when (activeScreenTab) {
          0 -> DashboardScreen(
              viewModel = viewModel,
              userProfile = profile,
              allReports = allReports,
              allHabits = allHabits,
              onNavigateToScan = { activeScreenTab = 1 }
          )
          1 -> ScanScreen(
              viewModel = viewModel,
              profile = profile,
              reportsList = allReports
          )
          2 -> HabitTrackerScreen(
              viewModel = viewModel,
              allHabits = allHabits
          )
          3 -> GroomingStyleVault()
        }
      }
    }
  }
}
