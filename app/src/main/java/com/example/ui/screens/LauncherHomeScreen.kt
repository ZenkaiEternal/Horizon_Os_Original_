package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AppEntry
import com.example.data.BuiltInAppIds
import com.example.data.HorizonUiState
import com.example.data.LauncherLayout
import com.example.ui.components.LauncherAppIconVisual
import com.example.ui.components.presetAccentColor
import com.example.ui.theme.HorizonMint
import com.example.ui.theme.SpaceGroteskFontFamily
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LauncherHomeScreen(
    uiState: HorizonUiState,
    allApps: List<AppEntry>,
    isVaultUnlocked: Boolean,
    isDrawerOpen: Boolean,
    onOpenDrawer: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenVault: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
) {
    // Pressing Back on Home keeps the user calmly on Home (real launcher behavior).
    BackHandler(enabled = !isDrawerOpen) {
        // Intentionally stay on home screen.
    }

    val settings = uiState.launcherSettings
    val accent = presetAccentColor(uiState.accentPreset)
    val appById = remember(allApps) { allApps.associateBy { it.id } }

    val pinnedApps = remember(allApps, settings.pinnedAppIds, settings.vaultAppIds, isVaultUnlocked) {
        settings.pinnedAppIds
            .filter { id -> isVaultUnlocked || id !in settings.vaultAppIds }
            .mapNotNull { appById[it] }
            .sortedWith(compareByDescending<AppEntry> { it.isBuiltIn }.thenBy { it.label.lowercase() })
    }

    val dockApps = remember(allApps, settings.dockAppIds, settings.vaultAppIds, isVaultUnlocked) {
        settings.dockAppIds
            .filter { id -> isVaultUnlocked || id !in settings.vaultAppIds }
            .mapNotNull { appById[it] }
            .take(4)
            .ifEmpty {
                listOfNotNull(
                    appById[BuiltInAppIds.HORIZON_GUIDE],
                    appById[BuiltInAppIds.LAUNCHER_SETTINGS],
                )
            }
    }

    // Real-time ticking clock
    var currentTimeMs by remember { mutableStateOf(System.currentTimeMillis()) }
    LaunchedEffect(Unit) {
        while (true) {
            currentTimeMs = System.currentTimeMillis()
            delay(15_000L)
        }
    }

    val timePattern = if (settings.use24HourClock) "HH:mm" else "h:mm"
    val timeText = remember(currentTimeMs, timePattern) {
        SimpleDateFormat(timePattern, Locale.getDefault()).format(Date(currentTimeMs))
    }
    val dateText = remember(currentTimeMs) {
        SimpleDateFormat("EEE, MMM d", Locale.getDefault()).format(Date(currentTimeMs)).uppercase()
    }

    var dragAccumulated by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = { dragAccumulated = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        dragAccumulated += dragAmount
                        if (dragAccumulated < -90f) {
                            dragAccumulated = 0f
                            onOpenDrawer()
                        }
                    },
                )
            }
            .combinedClickable(
                onClick = {},
                onLongClick = onOpenSettings,
            ),
    ) {
        // Full-bleed Wallpaper Layer
        LauncherWallpaperBackdrop(
            presetDrawable = settings.wallpaperPreset.drawableRes,
            customUri = settings.customWallpaperUri,
        )

        // Subtle vertical readability scrim
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(
                            Color(0xA6070B16),
                            Color(0x4D070B16),
                            Color(0xD9070B16),
                        )
                    )
                ),
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 20.dp),
        ) {
            // Top bar with OS wordmark & quick buttons
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = uiState.brandName,
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .combinedClickable(onClick = onOpenVault)
                            .padding(vertical = 7.dp)
                            .testTag("home_vault_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            color = Color(0x880D152A),
                            shape = CircleShape,
                            border = BorderStroke(
                                1.dp,
                                if (isVaultUnlocked) HorizonMint.copy(alpha = 0.6f) else Color.White.copy(alpha = 0.2f),
                            ),
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                            ) {
                                Icon(
                                    imageVector = if (isVaultUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                    contentDescription = "Private Vault",
                                    tint = if (isVaultUnlocked) HorizonMint else Color.White,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = if (isVaultUnlocked) "Unlocked" else "Vault",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isVaultUnlocked) HorizonMint else Color.White,
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .combinedClickable(onClick = onOpenSettings)
                            .testTag("home_settings_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Surface(
                            color = Color(0x880D152A),
                            shape = CircleShape,
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                            modifier = Modifier.size(36.dp),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Settings,
                                    contentDescription = "Launcher Settings",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Dynamic user-chosen Home Layout
            Crossfade(
                targetState = settings.layout,
                label = "launcher_layout_crossfade",
                modifier = Modifier.weight(1f),
            ) { layout ->
                when (layout) {
                    LauncherLayout.MINIMAL -> MinimalHomeContent(
                        timeText = timeText,
                        dateText = dateText,
                        tagline = uiState.brandTagline,
                        accent = accent,
                        vaultCount = settings.vaultAppIds.size,
                        onOpenDrawer = onOpenDrawer,
                        onOpenGuide = onOpenGuide,
                        onOpenVault = onOpenVault,
                        onOpenSettings = onOpenSettings,
                    )
                    LauncherLayout.CLASSIC_GRID -> ClassicGridHomeContent(
                        timeText = timeText,
                        dateText = dateText,
                        pinnedApps = pinnedApps,
                        columns = settings.gridColumns,
                        accent = accent,
                        isVaultUnlocked = isVaultUnlocked,
                        onLaunchApp = onLaunchApp,
                        onLongPressApp = onLongPressApp,
                        onOpenDrawer = onOpenDrawer,
                    )
                    LauncherLayout.FOCUS_LIST -> FocusListHomeContent(
                        timeText = timeText,
                        dateText = dateText,
                        pinnedApps = pinnedApps,
                        accent = accent,
                        onLaunchApp = onLaunchApp,
                        onLongPressApp = onLongPressApp,
                        onOpenDrawer = onOpenDrawer,
                    )
                }
            }

            // Swipe-up handle to App Drawer
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .combinedClickable(onClick = onOpenDrawer)
                    .padding(vertical = 8.dp)
                    .testTag("home_open_drawer_handle"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.KeyboardArrowUp,
                    contentDescription = "Open app drawer",
                    tint = Color.White.copy(alpha = 0.72f),
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "Swipe up or tap for all apps",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.72f),
                )
            }

            // Floating Frosted Bottom Dock
            Surface(
                color = Color(0xCC0D152A),
                shape = RoundedCornerShape(26.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    dockApps.forEach { app ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .combinedClickable(
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = { onLongPressApp(app) },
                                )
                                .padding(4.dp)
                                .testTag("dock_app_${app.id}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            LauncherAppIconVisual(
                                entry = app,
                                accent = accent,
                                isVaultUnlocked = isVaultUnlocked,
                                size = 48.dp,
                            )
                        }
                    }
                    // Always keep All Apps button in dock for one-tap access
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(15.dp))
                            .background(accent.copy(alpha = 0.2f))
                            .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(15.dp))
                            .combinedClickable(onClick = onOpenDrawer)
                            .testTag("dock_all_apps_button"),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Apps,
                            contentDescription = "All apps",
                            tint = accent,
                            modifier = Modifier.size(24.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MinimalHomeContent(
    timeText: String,
    dateText: String,
    tagline: String,
    accent: Color,
    vaultCount: Int,
    onOpenDrawer: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenVault: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(modifier = Modifier.padding(top = 48.dp)) {
            Text(
                text = dateText,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
            )
            Text(
                text = timeText,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 72.sp,
                lineHeight = 76.sp,
                color = Color.White,
            )
            if (tagline.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = tagline,
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.78f),
                )
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.padding(bottom = 14.dp)) {
            // Search Pill triggers App Drawer
            Surface(
                color = Color(0xB80D152A),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(50))
                    .combinedClickable(onClick = onOpenDrawer)
                    .testTag("minimal_search_pill"),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Search,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = "Search apps or open Horizon drawer...",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.78f),
                    )
                }
            }

            // Quick Horizon Pills
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                QuickHomeChip("OS Guide", accent, Modifier.weight(1f), onOpenGuide, "minimal_guide_chip")
                QuickHomeChip(
                    if (vaultCount > 0) "Vault ($vaultCount)" else "Vault",
                    HorizonMint,
                    Modifier.weight(1f),
                    onOpenVault,
                    "minimal_vault_chip",
                )
                QuickHomeChip("Layout", Color(0xFF38BDF8), Modifier.weight(1f), onOpenSettings, "minimal_layout_chip")
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ClassicGridHomeContent(
    timeText: String,
    dateText: String,
    pinnedApps: List<AppEntry>,
    columns: Int,
    accent: Color,
    isVaultUnlocked: Boolean,
    onLaunchApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
    onOpenDrawer: () -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.padding(top = 24.dp, bottom = 18.dp)) {
            Text(
                text = timeText,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 48.sp,
                color = Color.White,
            )
            Text(
                text = dateText,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
            )
        }

        // Search bar
        Surface(
            color = Color(0xB30D152A),
            shape = RoundedCornerShape(16.dp),
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 18.dp)
                .clip(RoundedCornerShape(16.dp))
                .combinedClickable(onClick = onOpenDrawer),
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(Icons.Rounded.Search, null, tint = accent, modifier = Modifier.size(18.dp))
                Text(
                    text = "Search all apps",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.72f),
                )
            }
        }

        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.weight(1f),
        ) {
            items(pinnedApps.chunked(columns)) { rowApps ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    rowApps.forEach { app ->
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .combinedClickable(
                                    onClick = { onLaunchApp(app) },
                                    onLongClick = { onLongPressApp(app) },
                                )
                                .padding(vertical = 4.dp),
                        ) {
                            LauncherAppIconVisual(
                                entry = app,
                                accent = accent,
                                isVaultUnlocked = isVaultUnlocked,
                                size = 54.dp,
                            )
                            Text(
                                text = app.label,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                    repeat(columns - rowApps.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
            item {
                Text(
                    text = "Tip: Long-press any app in the drawer to pin or hide it.",
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.55f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun FocusListHomeContent(
    timeText: String,
    dateText: String,
    pinnedApps: List<AppEntry>,
    accent: Color,
    onLaunchApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
    onOpenDrawer: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(top = 28.dp),
    ) {
        Text(
            text = timeText,
            fontFamily = SpaceGroteskFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = 56.sp,
            color = Color.White,
        )
        Text(
            text = dateText,
            style = MaterialTheme.typography.labelLarge,
            color = accent,
            modifier = Modifier.padding(bottom = 26.dp),
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items(pinnedApps, key = { it.id }) { app ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .combinedClickable(
                            onClick = { onLaunchApp(app) },
                            onLongClick = { onLongPressApp(app) },
                        )
                        .padding(horizontal = 6.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(if (app.isBuiltIn) accent else Color.White.copy(alpha = 0.5f)),
                    )
                    Text(
                        text = app.label,
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 24.sp,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            item {
                Text(
                    text = "All apps →",
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 18.sp,
                    color = accent,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .combinedClickable(onClick = onOpenDrawer)
                        .padding(horizontal = 6.dp, vertical = 14.dp),
                )
            }
        }
    }
}

@Composable
private fun QuickHomeChip(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        color = Color(0xA60D152A),
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.42f)),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = Color.White,
            textAlign = TextAlign.Center,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
        )
    }
}

@Composable
private fun LauncherWallpaperBackdrop(
    presetDrawable: Int,
    customUri: String?,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(presetDrawable)
    } else {
        null
    }
    AsyncImage(
        model = if (!customUri.isNullOrBlank()) Uri.parse(customUri) else presetDrawable,
        contentDescription = "Horizon OS wallpaper",
        placeholder = previewPainter,
        error = painterResource(presetDrawable),
        contentScale = ContentScale.Crop,
        modifier = Modifier.fillMaxSize(),
    )
}
