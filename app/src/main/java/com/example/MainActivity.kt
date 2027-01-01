package com.example

import android.content.ClipData
import android.content.ClipboardManager
import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppEntry
import com.example.data.BuiltInAppIds
import com.example.data.RootScreen
import com.example.security.BiometricLockHelper
import com.example.security.BiometricResult
import com.example.ui.HorizonViewModel
import com.example.ui.components.AppQuickActionsSheet
import com.example.ui.components.SetupProfileSheet
import com.example.ui.components.presetAccentColor
import com.example.ui.screens.AppDrawerSheet
import com.example.ui.screens.HorizonGuideHost
import com.example.ui.screens.LauncherHomeScreen
import com.example.ui.screens.LauncherSettingsScreen
import com.example.ui.theme.HorizonOSTheme
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    private val viewModel: HorizonViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            HorizonOSTheme {
                HorizonLauncherRoot(
                    activity = this,
                    viewModel = viewModel,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshDefaultHomeStatus()
        viewModel.refreshInstalledApps()
    }

    override fun onStop() {
        super.onStop()
        // Auto-relock Private Vault whenever launcher leaves foreground.
        viewModel.lockVault()
    }
}

@Composable
private fun HorizonLauncherRoot(
    activity: FragmentActivity,
    viewModel: HorizonViewModel,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val rootScreen by viewModel.rootScreen.collectAsStateWithLifecycle()
    val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
    val isAppsLoading by viewModel.isAppsLoading.collectAsStateWithLifecycle()
    val isDrawerOpen by viewModel.isDrawerOpen.collectAsStateWithLifecycle()
    val isVaultUnlocked by viewModel.isVaultUnlocked.collectAsStateWithLifecycle()
    val selectedStepId by viewModel.selectedStepId.collectAsStateWithLifecycle()
    val showSetupSheet by viewModel.showSetupSheet.collectAsStateWithLifecycle()
    val isDefaultHome by viewModel.isDefaultHome.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    var quickActionApp by remember { mutableStateOf<AppEntry?>(null) }

    val builtInApps = remember { viewModel.appCatalog.builtInApps() }
    val allApps = remember(builtInApps, installedApps) { builtInApps + installedApps }
    val accent = presetAccentColor(uiState.accentPreset)

    val defaultHomeLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult(),
    ) {
        viewModel.refreshDefaultHomeStatus()
    }

    val showMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg)
        }
    }

    val showNotEnrolledPrompt: () -> Unit = {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Set up a screen lock, fingerprint, or face unlock in Android Settings first.",
                actionLabel = "Settings",
                duration = SnackbarDuration.Long,
            )
            if (result == SnackbarResult.ActionPerformed) {
                viewModel.openSecuritySettings()
            }
        }
    }

    val requireBiometric: (String, String, () -> Unit) -> Unit = { title, subtitle, onSuccess ->
        BiometricLockHelper.authenticate(
            activity = activity,
            title = title,
            subtitle = subtitle,
        ) { result ->
            when (result) {
                BiometricResult.Success -> onSuccess()
                BiometricResult.NotEnrolled -> showNotEnrolledPrompt()
                BiometricResult.Cancelled -> Unit
                is BiometricResult.Error -> showMessage(result.message)
            }
        }
    }

    val openVaultAction: () -> Unit = {
        if (isVaultUnlocked) {
            viewModel.lockVault()
            showMessage("Private Vault locked")
        } else {
            requireBiometric(
                "Unlock Private Vault",
                "Use Face, Fingerprint, or PIN to reveal hidden apps",
            ) {
                viewModel.unlockVault()
                viewModel.openDrawer()
                showMessage("Private Vault unlocked")
            }
        }
    }

    val openSettingsAction: () -> Unit = {
        if (uiState.launcherSettings.lockSettingsEnabled) {
            requireBiometric(
                "Launcher Settings Locked",
                "Confirm your identity to edit Horizon OS Launcher settings",
            ) {
                viewModel.setRootScreen(RootScreen.LAUNCHER_SETTINGS)
            }
        } else {
            viewModel.setRootScreen(RootScreen.LAUNCHER_SETTINGS)
        }
    }

    val launchEntry: (AppEntry) -> Unit = { entry ->
        when (entry.id) {
            BuiltInAppIds.HORIZON_GUIDE -> viewModel.setRootScreen(RootScreen.HORIZON_GUIDE)
            BuiltInAppIds.LAUNCHER_SETTINGS -> openSettingsAction()
            BuiltInAppIds.PRIVATE_VAULT -> openVaultAction()
            else -> {
                viewModel.closeDrawer()
                val ok = viewModel.launchApp(entry)
                if (!ok) showMessage("Could not open ${entry.label}")
            }
        }
    }

    val copyCommand: (String) -> Unit = { command ->
        val clipboard = activity.getSystemService(ClipboardManager::class.java)
        clipboard?.setPrimaryClip(ClipData.newPlainText("Horizon OS Command", command))
        showMessage("Command copied to clipboard")
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = rootScreen,
            label = "horizon_root_screen",
        ) { screen ->
            when (screen) {
                RootScreen.LAUNCHER_HOME -> LauncherHomeScreen(
                    uiState = uiState,
                    allApps = allApps,
                    isVaultUnlocked = isVaultUnlocked,
                    isDrawerOpen = isDrawerOpen,
                    onOpenDrawer = { viewModel.openDrawer() },
                    onOpenGuide = { viewModel.setRootScreen(RootScreen.HORIZON_GUIDE) },
                    onOpenSettings = openSettingsAction,
                    onOpenVault = openVaultAction,
                    onLaunchApp = launchEntry,
                    onLongPressApp = { quickActionApp = it },
                )

                RootScreen.LAUNCHER_SETTINGS -> LauncherSettingsScreen(
                    uiState = uiState,
                    isDefaultHome = isDefaultHome,
                    isVaultUnlocked = isVaultUnlocked,
                    onBack = { viewModel.setRootScreen(RootScreen.LAUNCHER_HOME) },
                    onSelectLayout = { viewModel.setLauncherLayout(it) },
                    onSelectWallpaperPreset = { viewModel.setWallpaperPreset(it) },
                    onSelectCustomWallpaper = {
                        viewModel.setCustomWallpaperUri(it)
                        showMessage("Custom wallpaper applied")
                    },
                    onSetGridColumns = { viewModel.setGridColumns(it) },
                    onSetUse24hClock = { viewModel.setUse24HourClock(it) },
                    onUpdateBranding = { name, tagline, preset ->
                        viewModel.updateBranding(name, tagline, preset)
                    },
                    onToggleLockSettings = { wantLocked ->
                        if (wantLocked) {
                            requireBiometric(
                                "Enable Settings Lock",
                                "Confirm Face, Fingerprint, or PIN to protect launcher settings",
                            ) {
                                viewModel.setLockSettingsEnabled(true)
                                showMessage("Settings lock enabled")
                            }
                        } else {
                            viewModel.setLockSettingsEnabled(false)
                            showMessage("Settings lock disabled")
                        }
                    },
                    onToggleVault = openVaultAction,
                    onSetDefaultHome = {
                        runCatching {
                            defaultHomeLauncher.launch(viewModel.createSetDefaultHomeIntent())
                        }.onFailure {
                            viewModel.openHomeSettings()
                        }
                    },
                    onOpenHomeSettings = { viewModel.openHomeSettings() },
                    onOpenGuide = { viewModel.setRootScreen(RootScreen.HORIZON_GUIDE) },
                )

                RootScreen.HORIZON_GUIDE -> HorizonGuideHost(
                    uiState = uiState,
                    selectedStepId = selectedStepId,
                    snackbarHostState = snackbarHostState,
                    onBackToLauncher = { viewModel.setRootScreen(RootScreen.LAUNCHER_HOME) },
                    onOpenStep = { viewModel.openStep(it) },
                    onCloseStep = { viewModel.closeStep() },
                    onSetStepCompleted = { id, done ->
                        viewModel.setStepCompleted(id, done)
                        if (done) showMessage("Step confirmed complete")
                    },
                    onOpenSetup = { viewModel.openSetupSheet() },
                    onSelectTrack = { viewModel.selectTrack(it) },
                    onSetBrandingMode = { viewModel.setBrandingMode(it) },
                    onUpdateBranding = { name, tagline, preset ->
                        viewModel.updateBranding(name, tagline, preset)
                    },
                    onToggleSafetyCheck = { viewModel.toggleSafetyCheck(it) },
                    onCopyCommand = copyCommand,
                )
            }
        }

        if (rootScreen != RootScreen.HORIZON_GUIDE) {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = if (rootScreen == RootScreen.LAUNCHER_HOME) 92.dp else 16.dp),
            )
        }
    }

    if (isDrawerOpen && rootScreen == RootScreen.LAUNCHER_HOME) {
        AppDrawerSheet(
            allApps = allApps,
            vaultAppIds = uiState.launcherSettings.vaultAppIds,
            isVaultUnlocked = isVaultUnlocked,
            isLoading = isAppsLoading,
            columns = uiState.launcherSettings.gridColumns,
            accent = accent,
            onDismiss = { viewModel.closeDrawer() },
            onLaunchApp = launchEntry,
            onLongPressApp = { quickActionApp = it },
            onToggleVaultLock = openVaultAction,
        )
    }

    quickActionApp?.let { target ->
        val settings = uiState.launcherSettings
        val inVault = target.id in settings.vaultAppIds
        AppQuickActionsSheet(
            entry = target,
            isPinned = target.id in settings.pinnedAppIds,
            isInDock = target.id in settings.dockAppIds,
            isInVault = inVault,
            accent = accent,
            onDismiss = { quickActionApp = null },
            onLaunch = { launchEntry(target) },
            onTogglePin = {
                viewModel.togglePinnedApp(target.id)
                showMessage(
                    if (target.id in settings.pinnedAppIds) "Removed from Home" else "Pinned to Home"
                )
            },
            onToggleDock = {
                viewModel.toggleDockApp(target.id)
                showMessage(
                    if (target.id in settings.dockAppIds) "Removed from Dock" else "Added to Dock"
                )
            },
            onToggleVault = {
                if (inVault) {
                    requireBiometric(
                        "Remove from Vault",
                        "Confirm your identity to make ${target.label} visible again",
                    ) {
                        viewModel.setAppInVault(target.id, false)
                        showMessage("${target.label} removed from Private Vault")
                    }
                } else {
                    viewModel.setAppInVault(target.id, true)
                    showMessage("${target.label} hidden in Private Vault")
                }
            },
            onOpenInfo = { viewModel.openAppInfo(target.packageName) },
        )
    }

    if (showSetupSheet) {
        SetupProfileSheet(
            initialHostOs = uiState.hostOs,
            initialRamSize = uiState.ramSize,
            initialDiskSize = uiState.diskSize,
            initialExperience = uiState.experienceLevel,
            onDismiss = { viewModel.closeSetupSheet() },
            onSave = { os, ram, disk, exp ->
                viewModel.saveSetup(os, ram, disk, exp)
                showMessage("Horizon plan updated for your computer")
            },
        )
    }
}
