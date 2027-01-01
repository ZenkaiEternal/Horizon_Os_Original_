package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Terminal
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.CommandBlock
import com.example.data.DiskSize
import com.example.data.ExperienceLevel
import com.example.data.HostOs
import com.example.data.RamSize
import com.example.data.RiskLevel
import com.example.ui.theme.CautionAmber
import com.example.ui.theme.CautionAmberDark
import com.example.ui.theme.CriticalCrimson
import com.example.ui.theme.CriticalCrimsonDark
import com.example.ui.theme.HorizonMint
import com.example.ui.theme.HorizonMintDark
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.TerminalBg
import com.example.ui.theme.TerminalBorder

@Composable
fun HorizonArtworkImage(
    drawableRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(drawableRes)
    } else {
        null
    }
    AsyncImage(
        model = drawableRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = contentScale,
        modifier = modifier,
    )
}

@Composable
fun RiskBadge(
    riskLevel: RiskLevel,
    modifier: Modifier = Modifier,
) {
    val (bg, fg, icon) = when (riskLevel) {
        RiskLevel.SAFE -> Triple(HorizonMintDark, HorizonMint, Icons.Rounded.Shield)
        RiskLevel.CAUTION -> Triple(CautionAmberDark, CautionAmber, Icons.Rounded.Warning)
        RiskLevel.LOCKOUT -> Triple(CriticalCrimsonDark, CriticalCrimson, Icons.Rounded.Lock)
        RiskLevel.DATA_LOSS -> Triple(CriticalCrimsonDark, CriticalCrimson, Icons.Rounded.ReportProblem)
        RiskLevel.DATA_WIPE -> Triple(CriticalCrimsonDark, CriticalCrimson, Icons.Rounded.ReportProblem)
        RiskLevel.BRICK_RISK -> Triple(CriticalCrimsonDark, CriticalCrimson, Icons.Rounded.ReportProblem)
    }

    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(13.dp),
            )
            Text(
                text = riskLevel.badgeLabel,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
            )
        }
    }
}

@Composable
fun SafetyWarningBanner(
    riskLevel: RiskLevel,
    message: String,
    rollbackTip: String?,
    modifier: Modifier = Modifier,
) {
    val isCritical = riskLevel == RiskLevel.LOCKOUT ||
        riskLevel == RiskLevel.DATA_LOSS ||
        riskLevel == RiskLevel.DATA_WIPE ||
        riskLevel == RiskLevel.BRICK_RISK
    val containerColor = if (isCritical) CriticalCrimsonDark else CautionAmberDark
    val accentColor = if (isCritical) CriticalCrimson else CautionAmber

    Surface(
        color = containerColor,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.45f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = if (isCritical) Icons.Rounded.ReportProblem else Icons.Rounded.Warning,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = if (isCritical) "Important Safety Warning" else "Heads Up Before Running",
                    style = MaterialTheme.typography.titleSmall,
                    color = accentColor,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            if (!rollbackTip.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = HorizonMint,
                        modifier = Modifier
                            .padding(top = 2.dp)
                            .size(16.dp),
                    )
                    Text(
                        text = rollbackTip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                    )
                }
            }
        }
    }
}

@Composable
fun TerminalCommandCard(
    block: CommandBlock,
    onCopy: (String) -> Unit,
    modifier: Modifier = Modifier,
    indexLabel: String? = null,
    copyTag: String = "copy_command_button",
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (indexLabel != null) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = RoundedCornerShape(6.dp),
                    ) {
                        Text(
                            text = indexLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = block.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(TerminalBg)
                    .border(1.dp, TerminalBorder, RoundedCornerShape(12.dp))
                    .padding(start = 12.dp, top = 4.dp, bottom = 4.dp, end = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Terminal,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = block.command,
                    fontFamily = JetBrainsMonoFontFamily,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFFE2E8F0),
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 8.dp),
                )
                IconButton(
                    onClick = { onCopy(block.command) },
                    modifier = Modifier.testTag(copyTag),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = stringResource(R.string.cd_copy_command),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .size(15.dp),
                )
                Text(
                    text = "In simple words: ${block.simpleExplanation}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun SetupProfileSheet(
    initialHostOs: HostOs,
    initialRamSize: RamSize,
    initialDiskSize: DiskSize,
    initialExperience: ExperienceLevel,
    onDismiss: () -> Unit,
    onSave: (HostOs, RamSize, DiskSize, ExperienceLevel) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var hostOs by remember { mutableStateOf(initialHostOs) }
    var ramSize by remember { mutableStateOf(initialRamSize) }
    var diskSize by remember { mutableStateOf(initialDiskSize) }
    var experience by remember { mutableStateOf(initialExperience) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
        ) {
            Text(
                text = "Tell me about your computer",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "We'll tailor your VirtualBox settings and safety tips before you run Step 1.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(modifier = Modifier.height(18.dp))

            SectionChoiceTitle("Operating system you use right now")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                HostOs.entries.forEach { option ->
                    FilterChip(
                        selected = hostOs == option,
                        onClick = { hostOs = option },
                        label = { Text(option.label) },
                        colors = horizonFilterChipColors(),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            SectionChoiceTitle("How much RAM (memory) does it have?")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                RamSize.entries.forEach { option ->
                    FilterChip(
                        selected = ramSize == option,
                        onClick = { ramSize = option },
                        label = { Text(option.label) },
                        colors = horizonFilterChipColors(),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            SectionChoiceTitle("Free storage space available")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                DiskSize.entries.forEach { option ->
                    FilterChip(
                        selected = diskSize == option,
                        onClick = { diskSize = option },
                        label = { Text(option.label) },
                        colors = horizonFilterChipColors(),
                    )
                }
            }
            Spacer(modifier = Modifier.height(12.dp))

            SectionChoiceTitle("Your coding / Linux experience")
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                ExperienceLevel.entries.forEach { option ->
                    FilterChip(
                        selected = experience == option,
                        onClick = { experience = option },
                        label = { Text(option.label) },
                        colors = horizonFilterChipColors(),
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "Recommended VM Recipe (Desktop & Mobile)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Desktop: ${ramSize.vmRamMb / 1024} GB RAM • ${if (ramSize == RamSize.GB_8) 2 else 4} cores • ${diskSize.vmDiskGb} GB disk",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Mobile QEMU: ${if (ramSize == RamSize.GB_8) "1–2 GB RAM • 2 GB image" else "2–3 GB RAM • 4 GB image"}",
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = ramSize.flavorAdvice,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    if (diskSize.warning != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = diskSize.warning!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = CautionAmber,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = { onSave(hostOs, ramSize, diskSize, experience) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_setup_button"),
            ) {
                Text("Save My Horizon Plan")
            }
        }
    }
}

@Composable
private fun SectionChoiceTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.padding(bottom = 4.dp),
    )
}

@Composable
private fun horizonFilterChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
)
