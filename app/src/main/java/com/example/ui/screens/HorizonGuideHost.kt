package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Route
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AccentPreset
import com.example.data.AppTab
import com.example.data.BrandingFormFactor
import com.example.data.HorizonContent
import com.example.data.HorizonUiState
import com.example.data.RoadmapTrack

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HorizonGuideHost(
    uiState: HorizonUiState,
    selectedStepId: Int?,
    snackbarHostState: SnackbarHostState,
    onBackToLauncher: () -> Unit,
    onOpenStep: (Int) -> Unit,
    onCloseStep: () -> Unit,
    onSetStepCompleted: (Int, Boolean) -> Unit,
    onOpenSetup: () -> Unit,
    onSelectTrack: (RoadmapTrack) -> Unit,
    onSetBrandingMode: (BrandingFormFactor) -> Unit,
    onUpdateBranding: (String, String, AccentPreset) -> Unit,
    onToggleSafetyCheck: (String) -> Unit,
    onCopyCommand: (String) -> Unit,
) {
    var currentTab by rememberSaveable { mutableStateOf(AppTab.ROADMAP) }

    val activeStep = remember(selectedStepId) {
        selectedStepId?.let { id -> HorizonContent.allSteps.firstOrNull { it.id == id } }
    }

    if (activeStep != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            StepDetailScreen(
                step = activeStep,
                isCompleted = activeStep.id in uiState.completedStepIds,
                onBack = onCloseStep,
                onToggleComplete = { onSetStepCompleted(activeStep.id, it) },
                onOpenNextStep = onOpenStep,
                onCopyCommand = onCopyCommand,
            )
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(bottom = 16.dp),
            )
        }
        return
    }

    BackHandler(onBack = onBackToLauncher)

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "${uiState.brandName} Guide",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = onBackToLauncher,
                            modifier = Modifier.testTag("guide_back_to_launcher"),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back to Launcher",
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                )
            },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        tonalElevation = 0.dp,
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = guideTabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (useRail) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxHeight(),
                    ) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { currentTab = tab },
                                icon = {
                                    Icon(
                                        imageVector = guideTabIcon(tab, selected),
                                        contentDescription = tab.label,
                                    )
                                },
                                label = { Text(tab.label) },
                            )
                        }
                    }
                }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter,
                ) {
                    Crossfade(
                        targetState = currentTab,
                        label = "horizon_guide_crossfade",
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 720.dp),
                    ) { tab ->
                        when (tab) {
                            AppTab.ROADMAP -> RoadmapScreen(
                                uiState = uiState,
                                onSelectTrack = onSelectTrack,
                                onOpenStep = onOpenStep,
                                onOpenSetup = onOpenSetup,
                            )
                            AppTab.BRANDING -> BrandingScreen(
                                uiState = uiState,
                                onSetMode = onSetBrandingMode,
                                onUpdateBranding = onUpdateBranding,
                                onCopyCommand = onCopyCommand,
                            )
                            AppTab.SECURITY -> SecurityScreen(
                                onCopyCommand = onCopyCommand,
                            )
                            AppTab.GUIDE -> GuideScreen(
                                uiState = uiState,
                                onToggleSafetyCheck = onToggleSafetyCheck,
                                onCopyCommand = onCopyCommand,
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun guideTabIcon(tab: AppTab, selected: Boolean) = when (tab) {
    AppTab.ROADMAP -> if (selected) Icons.Rounded.Route else Icons.Outlined.Route
    AppTab.BRANDING -> if (selected) Icons.Rounded.Palette else Icons.Outlined.Palette
    AppTab.SECURITY -> if (selected) Icons.Rounded.Security else Icons.Outlined.Security
    AppTab.GUIDE -> if (selected) Icons.Rounded.MenuBook else Icons.Outlined.MenuBook
}
