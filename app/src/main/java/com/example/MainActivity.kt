package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.UserEntity
import com.example.data.db.MeasurementEntity
import com.example.data.db.OcrScanEntity
import com.example.data.api.ExtractedIndicator
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.HealthViewModel
import com.example.ui.viewmodel.Tab
import com.example.ui.viewmodel.ScreenFlow

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val context = androidx.compose.ui.platform.LocalContext.current
            // Handle Room DB & simple constructor injection instantiation
            val database = remember { com.example.data.db.AppDatabase.getDatabase(context) }
            val repository = remember {
                com.example.data.repository.HealthRepository(
                    database.userDao(),
                    database.measurementDao(),
                    database.ocrScanDao()
                )
            }
            val viewModel: HealthViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                factory = com.example.ui.viewmodel.HealthViewModelFactory(context, repository)
            )

            // Database & UI Settings State streams
            val userProfileOpt by viewModel.userProfile.collectAsStateWithLifecycle()
            val user = userProfileOpt ?: UserEntity()
            val currentLang by viewModel.lang.collectAsStateWithLifecycle()
            val measurements by viewModel.allMeasurements.collectAsStateWithLifecycle()
            val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
            val screenFlow by viewModel.screenFlow.collectAsStateWithLifecycle()

            var selectedIndicatorId by remember { mutableStateOf<String?>(null) }
            var showAddDialog by remember { mutableStateOf(false) }
            
            val ocrHistory by viewModel.ocrHistory.collectAsStateWithLifecycle()
            val ocrScanning by viewModel.scanLoading.collectAsStateWithLifecycle()
            val revisedIndicators by viewModel.scanSuccess.collectAsStateWithLifecycle()
            val favorites by viewModel.favorites.collectAsStateWithLifecycle()
            val showReviewPanel = revisedIndicators != null

            // Dynamic screen theme mode configuration using Frosted Glass theme engine rules
            val isDarkTheme = when (user.theme) {
                "light" -> false
                "dark" -> true
                else -> isSystemInDarkTheme()
            }

            MyApplicationTheme(darkTheme = isDarkTheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = if (isDarkTheme) BackgroundDark else BackgroundLight
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 600.dp) // iPad & foldable tablet-ready visual boundary rule
                            .alignment(Alignment.CenterHorizontally)
                    ) {
                        when (screenFlow) {
                            // Onboarding Screen Loop with Russian/English
                            ScreenFlow.SPLASH -> {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(color = SoftPinkPrimary)
                                }
                            }
                            ScreenFlow.ONBOARDING -> {
                                OnboardingScreen(
                                    language = currentLang,
                                    onFinish = { viewModel.completeOnboarding() }
                                )
                            }
                            
                            // Profile Registration Wizard Flow
                            ScreenFlow.REGISTRATION -> {
                                RegistrationScreen(
                                    language = currentLang,
                                    onLanguageChanged = { viewModel.changeLanguage(it) },
                                    onSave = { first, last, gender, age, blood, chronic ->
                                        // Extract clean Int age from wizard string
                                        val ageInt = age.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 30
                                        viewModel.registerProfile(first, last, gender, ageInt, blood, chronic)
                                    }
                                )
                            }
                            
                            // Core Multi-Tab Screen Scaffold
                            ScreenFlow.MAIN -> {
                                Scaffold(
                                    modifier = Modifier.fillMaxSize(),
                                    bottomBar = {
                                        AppleBottomBar(
                                            activeTab = currentTab,
                                            onTabSelected = { viewModel.selectTab(it) }
                                        )
                                    }
                                ) { innerPadding ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(innerPadding)
                                    ) {
                                        when (currentTab) {
                                            Tab.DASHBOARD -> {
                                                DashboardScreen(
                                                    user = user,
                                                    measurements = measurements,
                                                    favorites = favorites,
                                                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                                                    onAddEntryClick = { indicatorId ->
                                                        selectedIndicatorId = indicatorId
                                                        showAddDialog = true
                                                    },
                                                    onAiScannerClick = { viewModel.selectTab(Tab.CAMERA) },
                                                    onIndicatorClick = { id ->
                                                        selectedIndicatorId = id
                                                        viewModel.selectTab(Tab.INDICATORS)
                                                    }
                                                )
                                            }
                                            Tab.INDICATORS -> {
                                                IndicatorsScreen(
                                                    user = user,
                                                    measurements = measurements,
                                                    favorites = favorites,
                                                    selectedIndicatorId = selectedIndicatorId,
                                                    onIndicatorSelected = { selectedIndicatorId = it },
                                                    onToggleFavorite = { viewModel.toggleFavorite(it) },
                                                    onAddEntryClick = { indicatorId ->
                                                        selectedIndicatorId = indicatorId
                                                        showAddDialog = true
                                                    }
                                                )
                                            }
                                            Tab.CAMERA -> {
                                                OcrScreen(
                                                    language = currentLang,
                                                    ocrScanning = ocrScanning,
                                                    revisedIndicators = revisedIndicators ?: emptyList(),
                                                    showScanReviewPanel = showReviewPanel,
                                                    onRunScan = { bitmap -> 
                                                        if (bitmap != null) {
                                                            viewModel.runImageAnalysis(bitmap, android.net.Uri.EMPTY)
                                                        }
                                                    },
                                                    onSimulatePreset = { viewModel.simulatePresetOcr() },
                                                    onCancelReview = { viewModel.saveMultipleExtracted(emptySet()) }, // wipes and cleans panel
                                                    onCommitResults = { selectedIds -> viewModel.saveMultipleExtracted(selectedIds) }
                                                )
                                            }
                                            Tab.TIMELINE -> {
                                                TimelineScreen(
                                                    user = user,
                                                    measurements = measurements,
                                                    ocrHistory = ocrHistory,
                                                    onDeleteMeasurement = { mId -> viewModel.deleteMeasurement(mId) },
                                                    onDeleteScan = { scanId -> viewModel.deleteScanHistory(scanId) }
                                                )
                                            }
                                            Tab.PROFILE -> {
                                                ProfileScreen(
                                                    user = user,
                                                    measurements = measurements,
                                                    onUpdateProfile = { first, last, gen, ageStr, blood, chronic ->
                                                        val cleanAge = ageStr.replace(Regex("[^0-9]"), "").toIntOrNull() ?: 30
                                                        viewModel.registerProfile(first, last, gen, cleanAge, blood, chronic)
                                                    },
                                                    onChangeLanguage = { viewModel.changeLanguage(it) },
                                                    onChangeTheme = { viewModel.toggleDarkMode(it == "dark") },
                                                    onToggleNotifications = { viewModel.toggleNotif(it) },
                                                    onToggleBiometrics = { viewModel.toggleBiom(it) },
                                                    onToggleUnits = { /* Keep metric/standard units intact */ },
                                                    onClearAllData = { viewModel.resetAppState() }
                                                )
                                            }
                                        }

                                        // Absolute overlaid manual input dialog
                                        if (showAddDialog) {
                                            AddMeasurementDialog(
                                                language = currentLang,
                                                initialIndicatorId = selectedIndicatorId,
                                                onDismiss = { showAddDialog = false },
                                                onSave = { id, value, time, notes ->
                                                    viewModel.addMeasurement(id, value, time, notes) { success -> }
                                                    showAddDialog = false
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Custom Extension to limit width for tablet layout bounds
private fun Modifier.alignment(alignment: Alignment.Horizontal): Modifier {
    return this.wrapContentWidth(alignment)
}

// Gorgeous Apple/Instagram Minimalist Frosted Bottom Bar Composable
@Composable
fun AppleBottomBar(
    activeTab: Tab,
    onTabSelected: (Tab) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(76.dp)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.95f), Color.White)
                )
            )
            .border(1.dp, Color(0xFFF4E2ED), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Tab 1: Dashboard
            TabBarIcon(
                label = "Home",
                imageVector = Icons.Default.Home,
                selected = activeTab == Tab.DASHBOARD,
                onClick = { onTabSelected(Tab.DASHBOARD) }
            )

            // Tab 2: Indicators catalog
            TabBarIcon(
                label = "Markers",
                imageVector = Icons.Default.LocalHospital,
                selected = activeTab == Tab.INDICATORS,
                onClick = { onTabSelected(Tab.INDICATORS) }
            )

            // Dynamic Central Elevated Capture Trigger
            Box(
                modifier = Modifier
                    .offset(y = (-24).dp)
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(SoftPinkLight, SoftPinkPrimary, SoftPinkDark)
                        )
                    )
                    .border(4.dp, Color.White, CircleShape)
                    .clickable { onTabSelected(Tab.CAMERA) }
                    .testTag("center_camera_scan_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = "Scan",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            // Tab 4: History / Timeline
            TabBarIcon(
                label = "History",
                imageVector = Icons.Default.History,
                selected = activeTab == Tab.TIMELINE,
                onClick = { onTabSelected(Tab.TIMELINE) }
            )

            // Tab 5: Profile & Settings
            TabBarIcon(
                label = "Profile",
                imageVector = Icons.Default.Person,
                selected = activeTab == Tab.PROFILE,
                onClick = { onTabSelected(Tab.PROFILE) }
            )
        }
    }
}

@Composable
fun RowScope.TabBarIcon(
    label: String,
    imageVector: ImageVector,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .weight(1f)
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Little highlight dot indicators above selected icons like Instagram
            AnimatedVisibility(
                visible = selected,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .size(5.dp)
                        .background(SoftPinkPrimary, CircleShape)
                )
            }
            if (!selected) {
                Spacer(modifier = Modifier.height(5.dp))
            }
            
            Spacer(modifier = Modifier.height(4.dp))
            
            Icon(
                imageVector = imageVector,
                contentDescription = label,
                tint = if (selected) SoftPinkPrimary else Color.LightGray,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
