package com.example.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AccentPreset
import com.example.data.AppCatalogRepository
import com.example.data.AppEntry
import com.example.data.BrandingFormFactor
import com.example.data.DiskSize
import com.example.data.ExperienceLevel
import com.example.data.HorizonPreferencesRepository
import com.example.data.HorizonUiState
import com.example.data.HostOs
import com.example.data.LauncherLayout
import com.example.data.RamSize
import com.example.data.RoadmapTrack
import com.example.data.RootScreen
import com.example.data.WallpaperPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HorizonViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = HorizonPreferencesRepository(application.applicationContext)
    val appCatalog = AppCatalogRepository(application.applicationContext)

    val uiState: StateFlow<HorizonUiState> = repository.stateFlow.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HorizonUiState(),
    )

    private val _rootScreen = MutableStateFlow(RootScreen.LAUNCHER_HOME)
    val rootScreen: StateFlow<RootScreen> = _rootScreen.asStateFlow()

    private val _installedApps = MutableStateFlow<List<AppEntry>>(emptyList())
    val installedApps: StateFlow<List<AppEntry>> = _installedApps.asStateFlow()

    private val _isAppsLoading = MutableStateFlow(true)
    val isAppsLoading: StateFlow<Boolean> = _isAppsLoading.asStateFlow()

    private val _isDrawerOpen = MutableStateFlow(false)
    val isDrawerOpen: StateFlow<Boolean> = _isDrawerOpen.asStateFlow()

    private val _isVaultUnlocked = MutableStateFlow(false)
    val isVaultUnlocked: StateFlow<Boolean> = _isVaultUnlocked.asStateFlow()

    private val _selectedStepId = MutableStateFlow<Int?>(null)
    val selectedStepId: StateFlow<Int?> = _selectedStepId.asStateFlow()

    private val _showSetupSheet = MutableStateFlow(false)
    val showSetupSheet: StateFlow<Boolean> = _showSetupSheet.asStateFlow()

    private val _isDefaultHome = MutableStateFlow(false)
    val isDefaultHome: StateFlow<Boolean> = _isDefaultHome.asStateFlow()

    init {
        refreshInstalledApps()
        refreshDefaultHomeStatus()
    }

    fun refreshInstalledApps() {
        viewModelScope.launch {
            _isAppsLoading.value = true
            _installedApps.value = appCatalog.loadLaunchableApps()
            _isAppsLoading.value = false
        }
    }

    fun refreshDefaultHomeStatus() {
        _isDefaultHome.value = appCatalog.isDefaultHome()
    }

    fun setRootScreen(screen: RootScreen) {
        _rootScreen.value = screen
        if (screen != RootScreen.LAUNCHER_HOME) {
            _isDrawerOpen.value = false
        }
        if (screen == RootScreen.LAUNCHER_HOME) {
            _selectedStepId.value = null
        }
    }

    fun openDrawer() {
        _isDrawerOpen.value = true
    }

    fun closeDrawer() {
        _isDrawerOpen.value = false
    }

    fun unlockVault() {
        _isVaultUnlocked.value = true
    }

    fun lockVault() {
        _isVaultUnlocked.value = false
    }

    fun openStep(stepId: Int) {
        _selectedStepId.value = stepId
    }

    fun closeStep() {
        _selectedStepId.value = null
    }

    fun openSetupSheet() {
        _showSetupSheet.value = true
    }

    fun closeSetupSheet() {
        _showSetupSheet.value = false
    }

    fun selectTrack(track: RoadmapTrack) {
        viewModelScope.launch { repository.setActiveTrack(track) }
    }

    fun setBrandingMode(mode: BrandingFormFactor) {
        viewModelScope.launch { repository.setBrandingMode(mode) }
    }

    fun saveSetup(
        hostOs: HostOs,
        ramSize: RamSize,
        diskSize: DiskSize,
        experienceLevel: ExperienceLevel,
    ) {
        viewModelScope.launch {
            repository.saveSetup(hostOs, ramSize, diskSize, experienceLevel)
            _showSetupSheet.value = false
        }
    }

    fun setStepCompleted(stepId: Int, completed: Boolean) {
        viewModelScope.launch { repository.toggleStepCompleted(stepId, completed) }
    }

    fun toggleSafetyCheck(checkId: String) {
        viewModelScope.launch { repository.toggleSafetyCheck(checkId) }
    }

    fun updateBranding(name: String, tagline: String, accent: AccentPreset) {
        viewModelScope.launch { repository.saveBranding(name, tagline, accent) }
    }

    // Launcher mutations
    fun setLauncherLayout(layout: LauncherLayout) {
        viewModelScope.launch { repository.setLauncherLayout(layout) }
    }

    fun setWallpaperPreset(preset: WallpaperPreset) {
        viewModelScope.launch { repository.setWallpaperPreset(preset) }
    }

    fun setCustomWallpaperUri(uri: String?) {
        viewModelScope.launch { repository.setCustomWallpaperUri(uri) }
    }

    fun setGridColumns(columns: Int) {
        viewModelScope.launch { repository.setGridColumns(columns) }
    }

    fun setUse24HourClock(use24h: Boolean) {
        viewModelScope.launch { repository.setUse24HourClock(use24h) }
    }

    fun setLockSettingsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setLockSettingsEnabled(enabled) }
    }

    fun togglePinnedApp(appId: String) {
        viewModelScope.launch { repository.togglePinnedApp(appId) }
    }

    fun toggleDockApp(appId: String) {
        viewModelScope.launch { repository.toggleDockApp(appId) }
    }

    fun setAppInVault(appId: String, inVault: Boolean) {
        viewModelScope.launch { repository.setAppInVault(appId, inVault) }
    }

    fun launchApp(entry: AppEntry): Boolean = appCatalog.launchApp(entry)

    fun openAppInfo(packageName: String) = appCatalog.openAppInfo(packageName)

    fun createSetDefaultHomeIntent(): Intent = appCatalog.createSetDefaultHomeIntent()

    fun openHomeSettings() = appCatalog.openHomeSettings()

    fun openSecuritySettings() = appCatalog.openSecuritySettings()
}
