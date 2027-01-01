package com.example.ui.screens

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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.BatteryFull
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Message
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Notes
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.PowerSettingsNew
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AccentPreset
import com.example.data.BrandingFormFactor
import com.example.data.CommandBlock
import com.example.data.HorizonUiState
import com.example.ui.components.HorizonArtworkImage
import com.example.ui.components.TerminalCommandCard
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentGold
import com.example.ui.theme.SpaceGroteskFontFamily

@Composable
fun BrandingScreen(
    uiState: HorizonUiState,
    onSetMode: (BrandingFormFactor) -> Unit,
    onUpdateBranding: (String, String, AccentPreset) -> Unit,
    onCopyCommand: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedPreview by remember { mutableIntStateOf(0) }
    var draftName by remember(uiState.brandName) { mutableStateOf(uiState.brandName) }
    var draftTagline by remember(uiState.brandTagline) { mutableStateOf(uiState.brandTagline) }
    val accentColor = presetColor(uiState.accentPreset)
    val previewOptions = if (uiState.brandingMode == BrandingFormFactor.DESKTOP) {
        listOf("Boot", "Desktop", "Login")
    } else {
        listOf("Boot", "Lock", "Home")
    }

    val safeName = draftName.ifBlank { "Horizon OS" }
    val safeId = safeName.trim().lowercase().replace(Regex("[^a-z0-9]+"), "-").trim('-').ifEmpty { "horizon-os" }

    val configCommand = if (uiState.brandingMode == BrandingFormFactor.DESKTOP) {
        CommandBlock(
            title = "Update /etc/os-release (Desktop Linux)",
            command = "sudo tee /etc/os-release > /dev/null <<'EOF'\nPRETTY_NAME=\"$safeName 24.04 LTS\"\nNAME=\"$safeName\"\nID=$safeId\nID_LIKE=ubuntu debian\nEOF",
            simpleExplanation = "Writes your custom OS name into the identity file Ubuntu checks for Settings and the terminal. Run the '.bak' backup first!"
        )
    } else {
        CommandBlock(
            title = "Mobile Launcher identity snippet (strings.xml + HOME)",
            command = "<string name=\"app_name\">$safeName</string>\n<!-- Inside MainActivity intent-filter: -->\n<category android:name=\"android.intent.category.HOME\" />\n<category android:name=\"android.intent.category.DEFAULT\" />",
            simpleExplanation = "Gives your Android launcher the '$safeName' name and tells Android it can be chosen as a safe zero-wipe Home Screen."
        )
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Branding Studio",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Preview your Horizon OS identity live on both Desktop and Mobile screens.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Desktop vs Mobile toggle
        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                BrandingFormFactor.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = uiState.brandingMode == mode,
                        onClick = { onSetMode(mode) },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = BrandingFormFactor.entries.size,
                        ),
                        icon = {
                            Icon(
                                imageVector = if (mode == BrandingFormFactor.DESKTOP) Icons.Rounded.Computer else Icons.Rounded.Smartphone,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                            )
                        },
                        modifier = Modifier.testTag("branding_mode_${mode.name.lowercase()}"),
                    ) {
                        Text(mode.label)
                    }
                }
            }
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                previewOptions.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedPreview == index,
                        onClick = { selectedPreview = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = previewOptions.size),
                        modifier = Modifier.testTag("branding_preview_tab_$index"),
                    ) {
                        Text(label)
                    }
                }
            }
        }

        item {
            if (uiState.brandingMode == BrandingFormFactor.DESKTOP) {
                when (selectedPreview) {
                    0 -> BootScreenPreview(brandName = safeName, accent = accentColor)
                    1 -> DesktopWallpaperPreview(brandName = safeName, accent = accentColor)
                    else -> LoginScreenPreview(
                        brandName = safeName,
                        tagline = draftTagline,
                        accent = accentColor,
                    )
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    MobilePhoneFrame(accent = accentColor) {
                        when (selectedPreview) {
                            0 -> MobileBootPreview(brandName = safeName, accent = accentColor)
                            1 -> MobileLockPreview(
                                brandName = safeName,
                                tagline = draftTagline,
                                accent = accentColor,
                            )
                            else -> MobileHomePreview(
                                brandName = safeName,
                                accent = accentColor,
                            )
                        }
                    }
                }
            }
        }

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
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(20.dp),
                        )
                        Text(
                            text = "Shared Desktop + Mobile Identity",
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
                        label = { Text("Operating System Name") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("brand_name_input"),
                    )

                    OutlinedTextField(
                        value = draftTagline,
                        onValueChange = {
                            draftTagline = it
                            onUpdateBranding(draftName, it, uiState.accentPreset)
                        },
                        label = { Text("Lock / Login Screen Tagline") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("brand_tagline_input"),
                    )

                    Text(
                        text = "Accent color",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        AccentPreset.entries.forEach { preset ->
                            val selected = preset == uiState.accentPreset
                            val swatch = presetColor(preset)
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
                                    .clickable {
                                        onUpdateBranding(draftName, draftTagline, preset)
                                    }
                                    .testTag("accent_preset_${preset.name.lowercase()}"),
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

        item {
            TerminalCommandCard(
                block = configCommand,
                onCopy = onCopyCommand,
                copyTag = "copy_os_release_button",
            )
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun MobilePhoneFrame(
    accent: Color,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .width(236.dp)
            .aspectRatio(9f / 17.5f)
            .clip(RoundedCornerShape(34.dp))
            .background(Color(0xFF060A14))
            .border(3.dp, Color(0xFF2E3D62), RoundedCornerShape(34.dp))
            .padding(8.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(26.dp))
                .border(1.dp, accent.copy(alpha = 0.25f), RoundedCornerShape(26.dp)),
        ) {
            content()
            // Top camera pill
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 8.dp)
                    .width(54.dp)
                    .height(10.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.Black.copy(alpha = 0.8f)),
            )
            // Home gesture indicator
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 7.dp)
                    .width(74.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.55f)),
            )
        }
    }
}

@Composable
private fun MobileBootPreview(brandName: String, accent: Color) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF070B16)),
        contentAlignment = Alignment.Center,
    ) {
        HorizonArtworkImage(
            drawableRes = R.drawable.img_horizon_boot,
            contentDescription = stringResource(R.string.cd_boot_preview),
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            HorizonArtworkImage(
                drawableRes = R.drawable.horizon_icon_art,
                contentDescription = stringResource(R.string.cd_horizon_logo),
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .border(1.5.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(18.dp)),
            )
            Text(
                text = brandName,
                fontFamily = SpaceGroteskFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = Color.White,
            )
            LinearProgressIndicator(
                modifier = Modifier
                    .width(104.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50)),
                color = accent,
                trackColor = Color.White.copy(alpha = 0.16f),
            )
            Text(
                text = "MOBILE LINUX / LAUNCHER",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.58f),
            )
        }
    }
}

@Composable
private fun MobileLockPreview(brandName: String, tagline: String, accent: Color) {
    Box(modifier = Modifier.fillMaxSize()) {
        HorizonArtworkImage(
            drawableRes = R.drawable.img_horizon_mobile_wallpaper,
            contentDescription = stringResource(R.string.cd_wallpaper_preview),
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0x99080D1A), Color(0x33080D1A), Color(0xCC080D1A))
                    )
                ),
        )
        MobileStatusBar()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp, vertical = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "THU, DEC 31",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f),
                )
                Text(
                    text = "21:45",
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp,
                    color = Color.White,
                )
                Text(
                    text = brandName,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.2f))
                        .border(1.8.dp, accent, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Face,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(26.dp),
                    )
                }
                Surface(
                    color = Color.Black.copy(alpha = 0.52f),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f)),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(12.dp),
                        )
                        Text(
                            text = "PIN / Password backup",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White,
                        )
                    }
                }
                if (tagline.isNotBlank()) {
                    Text(
                        text = tagline,
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.72f),
                    )
                }
            }
        }
    }
}

@Composable
private fun MobileHomePreview(brandName: String, accent: Color) {
    val gridApps = listOf(
        Triple("Browser", Icons.Rounded.Language, Color(0xFF38BDF8)),
        Triple("Files", Icons.Rounded.Folder, accent),
        Triple("Terminal", Icons.Rounded.Terminal, Color(0xFF34D399)),
        Triple("Notes", Icons.Rounded.Notes, Color(0xFFFBBF24)),
        Triple("Music", Icons.Rounded.MusicNote, Color(0xFFF472B6)),
        Triple("Apps", Icons.Rounded.Apps, Color(0xFFA78BFA)),
        Triple("Camera", Icons.Rounded.CameraAlt, Color(0xFF60A5FA)),
        Triple("Settings", Icons.Rounded.Settings, Color(0xFF94A3B8)),
    )

    Box(modifier = Modifier.fillMaxSize()) {
        HorizonArtworkImage(
            drawableRes = R.drawable.img_horizon_mobile_wallpaper,
            contentDescription = stringResource(R.string.cd_wallpaper_preview),
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x88070B16), Color(0x22070B16), Color(0xCC070B16)))),
        )
        MobileStatusBar()
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp)
                .padding(top = 34.dp, bottom = 22.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            // Branded Search Pill
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = brandName,
                    fontFamily = SpaceGroteskFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )
                Surface(
                    color = Color(0xB30D152A),
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = accent,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Search apps & settings",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.72f),
                        )
                    }
                }
            }

            // 2x4 icon grid
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                gridApps.chunked(4).forEach { row ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        row.forEach { (label, icon, tint) ->
                            MobileAppIcon(label = label, icon = icon, tint = tint)
                        }
                    }
                }
            }

            // Bottom floating dock
            Surface(
                color = Color(0xCC0D152A),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf(
                        Icons.Rounded.Call to Color(0xFF34D399),
                        Icons.Rounded.Message to Color(0xFF38BDF8),
                        Icons.Rounded.Language to accent,
                        Icons.Rounded.CameraAlt to Color(0xFFFBBF24),
                    ).forEach { (icon, tint) ->
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(tint.copy(alpha = 0.22f))
                                .border(1.dp, tint.copy(alpha = 0.55f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(16.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MobileStatusBar() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "21:45",
            fontSize = 9.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White.copy(alpha = 0.88f),
        )
        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Rounded.Wifi,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.88f),
                modifier = Modifier.size(11.dp),
            )
            Icon(
                imageVector = Icons.Rounded.BatteryFull,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.88f),
                modifier = Modifier.size(11.dp),
            )
        }
    }
}

@Composable
private fun MobileAppIcon(label: String, icon: ImageVector, tint: Color) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(3.dp),
        modifier = Modifier.width(42.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Color(0xB30F172A))
                .border(1.dp, tint.copy(alpha = 0.45f), RoundedCornerShape(11.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(17.dp),
            )
        }
        Text(
            text = label,
            fontSize = 8.5.sp,
            color = Color.White.copy(alpha = 0.88f),
            maxLines = 1,
        )
    }
}

@Composable
private fun BootScreenPreview(brandName: String, accent: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f)
            .clip(MaterialTheme.shapes.large)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large),
        contentAlignment = Alignment.Center,
    ) {
        HorizonArtworkImage(
            drawableRes = R.drawable.img_horizon_boot,
            contentDescription = stringResource(R.string.cd_boot_preview),
            modifier = Modifier.fillMaxSize(),
        )
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            HorizonArtworkImage(
                drawableRes = R.drawable.horizon_icon_art,
                contentDescription = stringResource(R.string.cd_horizon_logo),
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(14.dp)),
            )
            Text(
                text = brandName,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
            )
            LinearProgressIndicator(
                modifier = Modifier
                    .width(120.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(50)),
                color = accent,
                trackColor = Color.White.copy(alpha = 0.16f),
            )
        }
        Surface(
            color = Color.Black.copy(alpha = 0.45f),
            shape = RoundedCornerShape(50),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(10.dp),
        ) {
            Text(
                text = "PLYMOUTH BOOT SPLASH",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            )
        }
    }
}

@Composable
private fun DesktopWallpaperPreview(brandName: String, accent: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f)
            .clip(MaterialTheme.shapes.large)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large),
    ) {
        HorizonArtworkImage(
            drawableRes = R.drawable.img_horizon_wallpaper,
            contentDescription = stringResource(R.string.cd_wallpaper_preview),
            modifier = Modifier.fillMaxSize(),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0x990A0F1E))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = brandName,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = Color.White,
            )
            Text(
                text = "21:45",
                style = MaterialTheme.typography.labelMedium,
                color = Color.White.copy(alpha = 0.85f),
            )
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(accent),
            )
        }
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xB30D152A))
                .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(16.dp))
                .padding(horizontal = 14.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            listOf(accent, Color(0xFF38BDF8), Color(0xFF34D399), Color(0xFFFBBF24)).forEach { dot ->
                Box(
                    modifier = Modifier
                        .size(16.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(dot.copy(alpha = 0.88f)),
                )
            }
        }
    }
}

@Composable
private fun LoginScreenPreview(brandName: String, tagline: String, accent: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 10f)
            .clip(MaterialTheme.shapes.large)
            .border(1.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.large),
        contentAlignment = Alignment.Center,
    ) {
        HorizonArtworkImage(
            drawableRes = R.drawable.img_horizon_hero,
            contentDescription = stringResource(R.string.cd_wallpaper_preview),
            modifier = Modifier.fillMaxSize(),
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0x99080D1A), Color(0xCC080D1A)))),
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.2f))
                    .border(2.dp, accent, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Face,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(26.dp),
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = brandName,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
            )
            if (tagline.isNotBlank()) {
                Text(
                    text = tagline,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.72f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Surface(
                color = Color.Black.copy(alpha = 0.55f),
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(13.dp),
                    )
                    Text(
                        text = "Scanning face • Password backup ready",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                    )
                }
            }
        }
        Icon(
            imageVector = Icons.Rounded.PowerSettingsNew,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.7f),
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(10.dp)
                .size(18.dp),
        )
    }
}

private fun presetColor(preset: AccentPreset): Color = when (preset) {
    AccentPreset.CORAL -> AccentCoral
    AccentPreset.CYAN -> AccentCyan
    AccentPreset.EMERALD -> AccentEmerald
    AccentPreset.GOLD -> AccentGold
}
