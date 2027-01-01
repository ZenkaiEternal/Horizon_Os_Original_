package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Dock
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AccentPreset
import com.example.data.AppEntry
import com.example.data.BuiltInAppIds
import com.example.ui.theme.AccentCoral
import com.example.ui.theme.AccentCyan
import com.example.ui.theme.AccentEmerald
import com.example.ui.theme.AccentGold
import com.example.ui.theme.CriticalCrimson
import com.example.ui.theme.HorizonMint

fun presetAccentColor(preset: AccentPreset): Color = when (preset) {
    AccentPreset.CORAL -> AccentCoral
    AccentPreset.CYAN -> AccentCyan
    AccentPreset.EMERALD -> AccentEmerald
    AccentPreset.GOLD -> AccentGold
}

@Composable
fun LauncherAppIconVisual(
    entry: AppEntry,
    accent: Color,
    isVaultUnlocked: Boolean = false,
    size: Dp = 52.dp,
    modifier: Modifier = Modifier,
) {
    when (entry.id) {
        BuiltInAppIds.HORIZON_GUIDE -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(15.dp))
                    .border(1.dp, accent.copy(alpha = 0.55f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center,
            ) {
                HorizonArtworkImage(
                    drawableRes = R.drawable.horizon_icon_art,
                    contentDescription = entry.label,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        BuiltInAppIds.PRIVATE_VAULT -> {
            val vaultColor = if (isVaultUnlocked) HorizonMint else accent
            Box(
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xD90E162B))
                    .border(1.2.dp, vaultColor.copy(alpha = 0.65f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isVaultUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                    contentDescription = entry.label,
                    tint = vaultColor,
                    modifier = Modifier.size(size * 0.48f),
                )
            }
        }
        BuiltInAppIds.LAUNCHER_SETTINGS -> {
            Box(
                modifier = modifier
                    .size(size)
                    .clip(RoundedCornerShape(15.dp))
                    .background(Color(0xD9162038))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(15.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Settings,
                    contentDescription = entry.label,
                    tint = Color.White,
                    modifier = Modifier.size(size * 0.48f),
                )
            }
        }
        else -> {
            if (entry.icon != null) {
                AsyncImage(
                    model = entry.icon,
                    contentDescription = entry.label,
                    contentScale = ContentScale.Fit,
                    modifier = modifier
                        .size(size)
                        .clip(RoundedCornerShape(14.dp)),
                )
            } else {
                Box(
                    modifier = modifier
                        .size(size)
                        .clip(RoundedCornerShape(15.dp))
                        .background(accent.copy(alpha = 0.22f))
                        .border(1.dp, accent.copy(alpha = 0.5f), RoundedCornerShape(15.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = entry.label.take(1).uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppQuickActionsSheet(
    entry: AppEntry,
    isPinned: Boolean,
    isInDock: Boolean,
    isInVault: Boolean,
    accent: Color,
    onDismiss: () -> Unit,
    onLaunch: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleDock: () -> Unit,
    onToggleVault: () -> Unit,
    onOpenInfo: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(bottom = 4.dp),
            ) {
                LauncherAppIconVisual(entry = entry, accent = accent, size = 48.dp)
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = entry.label,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = if (entry.isBuiltIn) "Built-in Horizon OS app" else entry.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                    )
                }
            }
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            QuickActionRow(
                icon = Icons.AutoMirrored.Rounded.OpenInNew,
                label = "Open ${entry.label}",
                tint = accent,
                onClick = {
                    onDismiss()
                    onLaunch()
                },
                testTag = "quick_action_open",
            )
            if (!isInVault) {
                QuickActionRow(
                    icon = Icons.Rounded.PushPin,
                    label = if (isPinned) "Remove from Home screen" else "Pin to Home screen",
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = {
                        onTogglePin()
                        onDismiss()
                    },
                    testTag = "quick_action_pin",
                )
                QuickActionRow(
                    icon = Icons.Rounded.Dock,
                    label = if (isInDock) "Remove from Dock" else "Add to Dock (max 4)",
                    tint = MaterialTheme.colorScheme.onSurface,
                    onClick = {
                        onToggleDock()
                        onDismiss()
                    },
                    testTag = "quick_action_dock",
                )
            }
            if (!entry.isBuiltIn) {
                QuickActionRow(
                    icon = if (isInVault) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                    label = if (isInVault) "Remove from Private Vault" else "Hide in Private Vault (Biometric Lock)",
                    tint = if (isInVault) HorizonMint else CriticalCrimson,
                    onClick = {
                        onToggleVault()
                        onDismiss()
                    },
                    testTag = "quick_action_vault",
                )
                QuickActionRow(
                    icon = Icons.Rounded.Info,
                    label = "App info & permissions",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    onClick = {
                        onDismiss()
                        onOpenInfo()
                    },
                    testTag = "quick_action_info",
                )
            }
        }
    }
}

@Composable
private fun QuickActionRow(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(14.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(20.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}
