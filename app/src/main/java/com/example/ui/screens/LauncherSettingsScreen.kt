package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AddPhotoAlternate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.AccentPreset
import com.example.data.HorizonUiState
import com.example.data.LauncherLayout
import com.example.data.WallpaperPreset
import com.example.ui.components.HorizonArtworkImage
import com.example.ui.components.presetAccentColor
import com.example.ui.theme.HorizonMint
import com.example.ui.theme.HorizonMintDark

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LauncherSettingsScreen(
    uiState: HorizonUiState,
    isDefaultHome: Boolean,
    isVaultUnlocked: Boolean,
    onBack: () -> Unit,
    onSelectLayout: (LauncherLayout) -> Unit,
    onSelectWallpaperPreset: (WallpaperPreset) -> Unit,
    onSelectCustomWallpaper: (String) -> Unit,
    onSetGridColumns: (Int) -> Unit,
    onSetUse24hClock: (Boolean) -> Unit,
    onUpdateBranding: (String, String, AccentPreset) -> Unit,
    onToggleLockSettings: (Boolean) -> Unit,
    onToggleVault: () -> Unit,
    onSetDefaultHome: () -> Unit,
    onOpenHomeSettings: () -> Unit,
    onOpenGuide: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val context = LocalContext.current
    val settings = uiState.launcherSettings
    val accent = presetAccentColor(uiState.accentPreset)

    var draftName by remember(uiState.brandName) { mutableStateOf(uiState.brandName) }
    var draftTagline by remember(uiState.brandTagline) { mutableStateOf(uiState.brandTagline) }

    // Zero-permission Android Photo Picker for custom gallery wallpaper
    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            }
            onSelectCustomWallpaper(uri.toString())
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Launcher Settings", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("settings_back_button"),
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to Home")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // Default Home App Card
            item {
                Surface(
                    color = if (isDefaultHome) HorizonMintDark.copy(alpha = 0.65f) else MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(
                        1.dp,
                        if (isDefaultHome) HorizonMint.copy(alpha = 0.45f) else accent.copy(alpha = 0.5f),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = if (isDefaultHome) Icons.Rounded.CheckCircle else Icons.Rounded.Home,
                                contentDescription = null,
                                tint = if (isDefaultHome) HorizonMint else accent,
                                modifier = Modifier.size(22.dp),
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isDefaultHome) "Horizon OS is your Home Launcher" else "Set as Default Home Screen",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Zero wipe, zero root — you can switch back to your original launcher in Settings anytime.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(
                                onClick = onSetDefaultHome,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("set_default_home_button"),
                            ) {
                                Text(if (isDefaultHome) "Change Home App" else "Set as Home")
                            }
                            OutlinedButton(
                                onClick = onOpenHomeSettings,
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("switch_back_home_button"),
                            ) {
                                Text("Revert")
                            }
                        }
                    }
                }
            }

            // Layout Switcher
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Home Screen Layout",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    LauncherLayout.entries.forEach { layout ->
                        val selected = settings.layout == layout
                        val icon = when (layout) {
                            LauncherLayout.MINIMAL -> Icons.Rounded.ViewAgenda
                            LauncherLayout.CLASSIC_GRID -> Icons.Rounded.GridView
                            LauncherLayout.FOCUS_LIST -> Icons.Rounded.ViewList
                        }
                        Surface(
                            color = if (selected) MaterialTheme.colorScheme.surfaceContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(
                                if (selected) 1.5.dp else 1.dp,
                                if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .clickable { onSelectLayout(layout) }
                                .testTag("layout_option_${layout.name.lowercase()}"),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = null,
                                    tint = if (selected) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(22.dp),
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = layout.label,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                    )
                                    Text(
                                        text = layout.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                if (selected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = accent,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Grid Columns & Clock Format
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "App Grid Columns",
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            listOf(4, 5).forEachIndexed { idx, cols ->
                                SegmentedButton(
                                    selected = settings.gridColumns == cols,
                                    onClick = { onSetGridColumns(cols) },
                                    shape = SegmentedButtonDefaults.itemShape(idx, 2),
                                    modifier = Modifier.testTag("grid_cols_$cols"),
                                ) {
                                    Text("$cols columns")
                                }
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Schedule,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "24-hour clock",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Show 21:45 instead of 9:45",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = settings.use24HourClock,
                                onCheckedChange = onSetUse24hClock,
                                modifier = Modifier.testTag("clock_24h_switch"),
                            )
                        }
                    }
                }
            }

            // Wallpaper Picker (Bundled + Zero-Permission Photo Picker)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "Wallpaper",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier.testTag("pick_gallery_wallpaper_button"),
                        ) {
                            Icon(Icons.Rounded.AddPhotoAlternate, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("My Photo")
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!settings.customWallpaperUri.isNullOrBlank()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .width(86.dp)
                                        .aspectRatio(9f / 16f)
                                        .clip(RoundedCornerShape(14.dp))
                                        .border(2.5.dp, accent, RoundedCornerShape(14.dp)),
                                ) {
                                    AsyncImage(
                                        model = Uri.parse(settings.customWallpaperUri),
                                        contentDescription = "Custom wallpaper",
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize(),
                                    )
                                    Text(
                                        text = "Custom",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .fillMaxWidth()
                                            .background(Color(0xB3070B16))
                                            .padding(vertical = 4.dp, horizontal = 6.dp),
                                    )
                                }
                            }
                        }
                        items(WallpaperPreset.entries) { preset ->
                            val selected = settings.customWallpaperUri == null && settings.wallpaperPreset == preset
                            Box(
                                modifier = Modifier
                                    .width(86.dp)
                                    .aspectRatio(9f / 16f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        width = if (selected) 2.5.dp else 1.dp,
                                        color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
                                        shape = RoundedCornerShape(14.dp),
                                    )
                                    .clickable { onSelectWallpaperPreset(preset) }
                                    .testTag("wallpaper_preset_${preset.name.lowercase()}"),
                            ) {
                                HorizonArtworkImage(
                                    drawableRes = preset.drawableRes,
                                    contentDescription = preset.label,
                                    modifier = Modifier.fillMaxSize(),
                                )
                                Text(
                                    text = preset.label.substringBefore(" "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier
                                        .align(Alignment.BottomCenter)
                                        .fillMaxWidth()
                                        .background(Color(0xB3070B16))
                                        .padding(vertical = 4.dp, horizontal = 6.dp),
                                )
                            }
                        }
                    }
                }
            }

            // Custom Brand Name, Tagline & Accent (Synced with Horizon Guide!)
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Palette, null, tint = accent, modifier = Modifier.size(20.dp))
                            Text(
                                text = "Horizon Branding (Synced)",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        OutlinedTextField(
                            value = draftName,
                            onValueChange = {
                                draftName = it
                                onUpdateBranding(it, draftTagline, uiState.accentPreset)
                            },
                            label = { Text("Launcher / OS Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = draftTagline,
                            onValueChange = {
                                draftTagline = it
                                onUpdateBranding(draftName, it, uiState.accentPreset)
                            },
                            label = { Text("Home Screen Tagline") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            AccentPreset.entries.forEach { preset ->
                                val selected = preset == uiState.accentPreset
                                val swatch = presetAccentColor(preset)
                                Box(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .background(if (selected) swatch.copy(alpha = 0.2f) else Color.Transparent)
                                        .border(
                                            width = if (selected) 2.dp else 1.dp,
                                            color = if (selected) swatch else MaterialTheme.colorScheme.outlineVariant,
                                            shape = CircleShape,
                                        )
                                        .clickable { onUpdateBranding(draftName, draftTagline, preset) },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .background(swatch),
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Biometric Security & Private Vault Card
            item {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Fingerprint, null, tint = HorizonMint, modifier = Modifier.size(22.dp))
                            Text(
                                text = "Biometric Lock & Private Vault",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Text(
                            text = "Uses Android's built-in hardware-backed Face, Fingerprint, or PIN lock. Your biometric data never leaves your phone's secure chip.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Lock Launcher Settings",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Text(
                                    text = "Require Face, Fingerprint, or PIN to open settings.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            Switch(
                                checked = settings.lockSettingsEnabled,
                                onCheckedChange = onToggleLockSettings,
                                modifier = Modifier.testTag("lock_settings_switch"),
                            )
                        }
                        OutlinedButton(
                            onClick = onToggleVault,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("settings_vault_button"),
                        ) {
                            Icon(
                                imageVector = if (isVaultUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                if (isVaultUnlocked) {
                                    "Lock Private Vault (${settings.vaultAppIds.size} hidden)"
                                } else {
                                    "Unlock Private Vault (${settings.vaultAppIds.size} hidden)"
                                }
                            )
                        }
                    }
                }
            }

            // Shortcut to Built-in Horizon OS Guide
            item {
                OutlinedButton(
                    onClick = onOpenGuide,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("settings_open_guide_button"),
                ) {
                    Text("Open Built-in Horizon OS Build Guide")
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}
