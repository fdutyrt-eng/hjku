package com.example.ui.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.api.ExtractedIndicator
import com.example.data.api.GeminiOcrManager
import com.example.data.db.UserEntity
import com.example.data.db.MeasurementEntity
import com.example.data.db.OcrScanEntity
import com.example.data.repository.HealthRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HealthViewModel(
    private val context: Context,
    private val repository: HealthRepository
) : ViewModel() {

    // --- SharedPreferences for UI settings ---
    private val prefs = context.getSharedPreferences("health_vault_prefs", Context.MODE_PRIVATE)

    // Lang State: "ru" or "en"
    private val _lang = MutableStateFlow(prefs.getString("ui_lang", "en") ?: "en")
    val lang: StateFlow<String> = _lang.asStateFlow()

    // Dark/Light State
    private val _isDark = MutableStateFlow(prefs.getBoolean("ui_dark", false))
    val isDark: StateFlow<Boolean> = _isDark.asStateFlow()

    // Notifications state
    val notificationsEnabled = MutableStateFlow(prefs.getBoolean("ui_notif", true))
    
    // Biometrics state
    val biometricsEnabled = MutableStateFlow(prefs.getBoolean("ui_biom", false))

    // Navigation State
    private val _currentTab = MutableStateFlow(Tab.DASHBOARD)
    val currentTab: StateFlow<Tab> = _currentTab.asStateFlow()

    // Database flow streams using existing DB entities
    val userProfile: StateFlow<UserEntity?> = repository.userFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allMeasurements: StateFlow<List<MeasurementEntity>> = repository.allMeasurementsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ocrHistory: StateFlow<List<OcrScanEntity>> = repository.allScansFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Onboarding slide current index
    val onboardingIndex = MutableStateFlow(0)

    // Current screen flow control
    private val _screenFlow = MutableStateFlow(ScreenFlow.SPLASH)
    val screenFlow: StateFlow<ScreenFlow> = _screenFlow.asStateFlow()

    // Scanner States
    val scanLoading = MutableStateFlow(false)
    val scanSuccess = MutableStateFlow<List<ExtractedIndicator>?>(null)
    val scanError = MutableStateFlow<String?>(null)
    val lastScannedImageUri = MutableStateFlow<String?>(null)

    // Favorite indicator IDs state
    private val _favorites = MutableStateFlow<Set<String>>(
        prefs.getStringSet("favorite_indicators", emptySet()) ?: emptySet()
    )
    val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()

    // View modes per indicator (e.g. "graph" or "diary")
    private val _viewModes = MutableStateFlow<Map<String, String>>(emptyMap())
    val viewModes: StateFlow<Map<String, String>> = _viewModes.asStateFlow()

    init {
        val map = mutableMapOf<String, String>()
        try {
            prefs.all.forEach { (k, v) ->
                if (k.startsWith("indicator_mode_") && v is String) {
                    map[k.removePrefix("indicator_mode_")] = v
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        _viewModes.value = map

        // Decide start flow
        viewModelScope.launch {
            delay(1000) // Splash delay
            val profile = repository.getUserDirect()
            val seenOnboarding = prefs.getBoolean("seen_onboarding", false)
            if (profile.registered) {
                _screenFlow.value = ScreenFlow.MAIN
            } else if (seenOnboarding) {
                _screenFlow.value = ScreenFlow.REGISTRATION
            } else {
                _screenFlow.value = ScreenFlow.ONBOARDING
            }
        }
    }

    fun completeOnboarding() {
        prefs.edit().putBoolean("seen_onboarding", true).apply()
        _screenFlow.value = ScreenFlow.REGISTRATION
    }

    fun registerProfile(first: String, last: String, gender: String, age: Int, blood: String, chronic: String) {
        viewModelScope.launch {
            val user = UserEntity(
                id = 1,
                firstName = first,
                lastName = last,
                gender = gender,
                birthDate = "Age: $age", // Stored simply in profile model
                bloodType = blood,
                chronicDiseases = chronic,
                onboardingCompleted = true,
                registered = true,
                language = _lang.value
            )
            repository.saveUser(user)
            _screenFlow.value = ScreenFlow.MAIN
        }
    }

    fun updateProfile(profile: UserEntity) {
        viewModelScope.launch {
            repository.saveUser(profile)
        }
    }

    fun changeLanguage(newLang: String) {
        _lang.value = newLang
        prefs.edit().putString("ui_lang", newLang).apply()
        // Also update language inside DB profile if user exists
        viewModelScope.launch {
            val user = repository.getUserDirect()
            if (user.registered) {
                repository.saveUser(user.copy(language = newLang))
            }
        }
    }

    fun toggleDarkMode(dark: Boolean) {
        _isDark.value = dark
        prefs.edit().putBoolean("ui_dark", dark).apply()
        viewModelScope.launch {
            val user = repository.getUserDirect()
            if (user.registered) {
                repository.saveUser(user.copy(theme = if (dark) "dark" else "light"))
            }
        }
    }

    fun toggleNotif(enabled: Boolean) {
        notificationsEnabled.value = enabled
        prefs.edit().putBoolean("ui_notif", enabled).apply()
        viewModelScope.launch {
            val user = repository.getUserDirect()
            if (user.registered) {
                repository.saveUser(user.copy(notificationsEnabled = enabled))
            }
        }
    }

    fun toggleBiom(enabled: Boolean) {
        biometricsEnabled.value = enabled
        prefs.edit().putBoolean("ui_biom", enabled).apply()
        viewModelScope.launch {
            val user = repository.getUserDirect()
            if (user.registered) {
                repository.saveUser(user.copy(biometricsEnabled = enabled))
            }
        }
    }

    fun selectTab(tab: Tab) {
        _currentTab.value = tab
    }

    fun addMeasurement(indicatorId: String, value: Double, timestamp: Long, notes: String, onComplete: (Boolean) -> Unit) {
        viewModelScope.launch {
            try {
                repository.insertMeasurement(
                    MeasurementEntity(
                        indicatorId = indicatorId,
                        value = value,
                        date = timestamp,
                        notes = notes
                    )
                )
                onComplete(true)
            } catch (e: Exception) {
                onComplete(false)
            }
        }
    }

    fun deleteMeasurement(measurementId: Int) {
        viewModelScope.launch {
            repository.deleteMeasurement(measurementId)
        }
    }

    fun deleteScanHistory(scanId: Int) {
        viewModelScope.launch {
            repository.deleteScan(scanId)
        }
    }

    fun toggleFavorite(indicatorId: String) {
        val current = _favorites.value.toMutableSet()
        if (current.contains(indicatorId)) {
            current.remove(indicatorId)
        } else {
            current.add(indicatorId)
        }
        _favorites.value = current
        prefs.edit().putStringSet("favorite_indicators", current).apply()
    }

    fun setIndicatorViewMode(indicatorId: String, mode: String) {
        prefs.edit().putString("indicator_mode_$indicatorId", mode).apply()
        val current = _viewModes.value.toMutableMap()
        current[indicatorId] = mode
        _viewModes.value = current
    }

    fun resetAppState() {
        viewModelScope.launch {
            repository.clearAllData()
            
            // Clear preferences specifically
            val editor = prefs.edit()
            editor.clear()
            editor.putBoolean("seen_onboarding", false)
            editor.putString("ui_lang", "en")
            editor.putBoolean("ui_dark", false)
            editor.apply()
            
            _lang.value = "en"
            _isDark.value = false
            _favorites.value = emptySet()
            _viewModes.value = emptyMap()
            onboardingIndex.value = 0
            _screenFlow.value = ScreenFlow.ONBOARDING
            _currentTab.value = Tab.DASHBOARD
        }
    }

    // --- AI scanner analysis using existing GeminiOcrManager ---
    fun runImageAnalysis(bitmap: Bitmap?, imageUri: Uri) {
        viewModelScope.launch {
            scanLoading.value = true
            scanError.value = null
            scanSuccess.value = null
            lastScannedImageUri.value = imageUri.toString()

            withContext(Dispatchers.IO) {
                try {
                    val extracted = GeminiOcrManager.analyzeMedicalSheet(bitmap, _lang.value)
                    
                    withContext(Dispatchers.Main) {
                        if (extracted.isNotEmpty()) {
                            scanSuccess.value = extracted
                            
                            // Serialize results to raw text for history
                            val json = Moshi.Builder().build()
                            val type = Types.newParameterizedType(List::class.java, ExtractedIndicator::class.java)
                            val adapter = json.adapter<List<ExtractedIndicator>>(type)
                            val rawStr = adapter.toJson(extracted)

                            repository.insertScan(
                                OcrScanEntity(
                                    imageUri = imageUri.toString(),
                                    rawText = rawStr,
                                    extractedJson = rawStr,
                                    createdAt = System.currentTimeMillis()
                                )
                            )
                        } else {
                            scanError.value = "No health markers found in image."
                        }
                        scanLoading.value = false
                    }
                } catch (e: Exception) {
                    withContext(Dispatchers.Main) {
                        scanError.value = e.localizedMessage ?: "OCR processing error"
                        scanLoading.value = false
                    }
                }
            }
        }
    }

    fun simulatePresetOcr() {
        viewModelScope.launch {
            scanLoading.value = true
            scanError.value = null
            scanSuccess.value = null
            lastScannedImageUri.value = "preset"
            delay(1500)
            
            val mockList = GeminiOcrManager.getMockIndicators()
            scanSuccess.value = mockList
            
            val json = Moshi.Builder().build()
            val type = Types.newParameterizedType(List::class.java, ExtractedIndicator::class.java)
            val adapter = json.adapter<List<ExtractedIndicator>>(type)
            val rawStr = adapter.toJson(mockList)

            repository.insertScan(
                OcrScanEntity(
                    imageUri = "preset",
                    rawText = rawStr,
                    extractedJson = rawStr,
                    createdAt = System.currentTimeMillis()
                )
            )
            
            scanLoading.value = false
        }
    }

    fun saveMultipleExtracted(itemIds: Set<String>) {
        viewModelScope.launch {
            val list = scanSuccess.value ?: return@launch
            val date = System.currentTimeMillis()
            list.filter { itemIds.contains(it.indicatorId) }.forEach { item ->
                repository.insertMeasurement(
                    MeasurementEntity(
                        indicatorId = item.indicatorId,
                        value = item.value,
                        date = date,
                        notes = "Extracted via AI Scan ✨"
                    )
                )
            }
            scanSuccess.value = null
            _currentTab.value = Tab.DASHBOARD
        }
    }
}

enum class ScreenFlow {
    SPLASH, ONBOARDING, REGISTRATION, MAIN
}

enum class Tab {
    DASHBOARD, INDICATORS, CAMERA, TIMELINE, PROFILE
}

class HealthViewModelFactory(
    private val context: Context,
    private val repository: HealthRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HealthViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HealthViewModel(context, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
