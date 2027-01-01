package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Face
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.OfflinePin
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.CommandBlock
import com.example.data.RiskLevel
import com.example.ui.components.SafetyWarningBanner
import com.example.ui.components.TerminalCommandCard
import com.example.ui.theme.CriticalCrimson
import com.example.ui.theme.HorizonMint
import com.example.ui.theme.HorizonMintDark
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun SecurityScreen(
    onCopyCommand: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var selectedAction by remember { mutableIntStateOf(0) }
    var deleteConfirmed by remember { mutableStateOf(false) }
    var recoveryExpanded by remember { mutableStateOf(false) }
    val actions = listOf("Add Face", "Update", "Delete")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Column {
                Text(
                    text = "Face Unlock & Security",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Your face data stays strictly on your computer, with Linux password login always ready as backup.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        // Two-layer auth overview
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        text = "How Horizon OS Unlocks",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    AuthLayerRow(
                        icon = Icons.Rounded.Computer,
                        title = "Desktop Ubuntu: PAM + Howdy",
                        subtitle = "Offline OpenCV/Howdy face unlock with permanent pam_unix.so password backup.",
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                    AuthLayerRow(
                        icon = Icons.Rounded.Smartphone,
                        title = "Linux Phone: Passcode + SSH",
                        subtitle = "Keep a 4–6 digit passcode active — desktop Howdy isn't safe as a phone-only lock.",
                        tint = MaterialTheme.colorScheme.primary,
                    )
                    AuthLayerRow(
                        icon = Icons.Rounded.PhoneAndroid,
                        title = "Android Launcher: BiometricPrompt",
                        subtitle = "Hardware-backed face/fingerprint + PIN stays built into Android offline.",
                        tint = HorizonMint,
                    )
                }
            }
        }

        // On-device privacy banner
        item {
            Surface(
                color = HorizonMintDark.copy(alpha = 0.7f),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, HorizonMint.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.OfflinePin,
                        contentDescription = null,
                        tint = HorizonMint,
                        modifier = Modifier.size(22.dp),
                    )
                    Column {
                        Text(
                            text = "Stored strictly on-device",
                            style = MaterialTheme.typography.titleSmall,
                            color = HorizonMint,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Face models are never uploaded to any cloud server. Howdy keeps them locally in:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "/lib/security/howdy/models/<username>.dat",
                            fontFamily = JetBrainsMonoFontFamily,
                            style = MaterialTheme.typography.bodySmall,
                            color = HorizonMint,
                        )
                    }
                }
            }
        }

        // Manage face data section
        item {
            Text(
                text = "Manage Your Face Data",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        item {
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                actions.forEachIndexed { index, label ->
                    SegmentedButton(
                        selected = selectedAction == index,
                        onClick = { selectedAction = index },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = actions.size),
                        icon = {
                            val icon = when (index) {
                                0 -> Icons.Rounded.AddAPhoto
                                1 -> Icons.Rounded.Refresh
                                else -> Icons.Rounded.DeleteForever
                            }
                            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(16.dp))
                        },
                        modifier = Modifier.testTag("face_action_tab_$index"),
                    ) {
                        Text(label)
                    }
                }
            }
        }

        when (selectedAction) {
            0 -> {
                item {
                    TerminalCommandCard(
                        block = CommandBlock(
                            title = "Add your face scan",
                            command = "sudo howdy add",
                            simpleExplanation = "Opens your webcam, asks for a short label (like 'Desk'), and saves a local face model on your device."
                        ),
                        onCopy = onCopyCommand,
                        copyTag = "copy_face_add",
                    )
                }
                item {
                    TerminalCommandCard(
                        block = CommandBlock(
                            title = "Preview what your webcam sees",
                            command = "sudo howdy test",
                            simpleExplanation = "Confirms lighting and framing are clear before relying on face unlock at login."
                        ),
                        onCopy = onCopyCommand,
                        copyTag = "copy_face_test",
                    )
                }
            }
            1 -> {
                item {
                    SafetyWarningBanner(
                        riskLevel = RiskLevel.CAUTION,
                        message = "Removing an old face scan deletes that entry right away. Add a new one right after — or keep your password handy.",
                        rollbackTip = "Tip: add your new scan first, test it with 'sudo howdy test', then delete the older ID.",
                    )
                }
                item {
                    TerminalCommandCard(
                        block = CommandBlock(
                            title = "1. List saved faces and note the ID number",
                            command = "sudo howdy list",
                            simpleExplanation = "Shows each saved face scan with its ID (0, 1, 2...) so you pick the exact one to replace."
                        ),
                        onCopy = onCopyCommand,
                        copyTag = "copy_face_list",
                    )
                }
                item {
                    TerminalCommandCard(
                        block = CommandBlock(
                            title = "2. Remove old scan, then add fresh scan",
                            command = "sudo howdy remove 0 && sudo howdy add",
                            simpleExplanation = "Deletes scan ID 0 and immediately records a fresh scan in better lighting."
                        ),
                        onCopy = onCopyCommand,
                        copyTag = "copy_face_update",
                    )
                }
            }
            else -> {
                item {
                    SafetyWarningBanner(
                        riskLevel = RiskLevel.DATA_LOSS,
                        message = "This permanently deletes ALL saved face data for your user from this device. It cannot be undone.",
                        rollbackTip = "Good news: your regular Linux password login stays active and untouched.",
                    )
                }
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, CriticalCrimson.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { deleteConfirmed = !deleteConfirmed },
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(
                                checked = deleteConfirmed,
                                onCheckedChange = { deleteConfirmed = it },
                                modifier = Modifier.testTag("confirm_delete_checkbox"),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "I understand this permanently deletes my saved face data (password still works).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
                if (deleteConfirmed) {
                    item {
                        TerminalCommandCard(
                            block = CommandBlock(
                                title = "Permanently wipe all saved face models",
                                command = "sudo howdy clear",
                                simpleExplanation = "Erases every stored face model for your account from /lib/security/howdy/models/."
                            ),
                            onCopy = onCopyCommand,
                            copyTag = "copy_face_clear",
                        )
                    }
                }
            }
        }

        // Collapsible recovery card
        item {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .clickable { recoveryExpanded = !recoveryExpanded }
                    .testTag("recovery_toggle_card"),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Locked out? Emergency Recovery",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f),
                        )
                        Icon(
                            imageVector = if (recoveryExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    AnimatedVisibility(visible = recoveryExpanded) {
                        Column(
                            modifier = Modifier.padding(top = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "Desktop: Cover webcam or press Esc to use your password. If login hangs, press Ctrl + Alt + F3 and run: sudo howdy disable 1",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Linux Phone: Never flash via VirtualBox USB passthrough. Keep your passcode written down safely and test on a spare phone only.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = "Android Launcher: Open Settings → Apps → Default apps → Home app to switch back to your original launcher anytime.",
                                style = MaterialTheme.typography.bodySmall,
                                color = HorizonMint,
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun AuthLayerRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: androidx.compose.ui.graphics.Color,
) {
    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            color = tint.copy(alpha = 0.16f),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.size(36.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier
                    .padding(8.dp)
                    .size(20.dp),
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
