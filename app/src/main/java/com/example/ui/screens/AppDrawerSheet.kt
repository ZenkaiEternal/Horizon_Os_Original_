package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppEntry
import com.example.ui.components.LauncherAppIconVisual
import com.example.ui.theme.HorizonMint

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun AppDrawerSheet(
    allApps: List<AppEntry>,
    vaultAppIds: Set<String>,
    isVaultUnlocked: Boolean,
    isLoading: Boolean,
    columns: Int,
    accent: Color,
    onDismiss: () -> Unit,
    onLaunchApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
    onToggleVaultLock: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }

    val visibleApps by remember(allApps, vaultAppIds, searchQuery) {
        derivedStateOf {
            val base = allApps.filter { it.id !in vaultAppIds }
            if (searchQuery.isBlank()) base
            else {
                val q = searchQuery.trim().lowercase()
                base.filter {
                    it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
                }
            }
        }
    }

    val hiddenVaultApps by remember(allApps, vaultAppIds, isVaultUnlocked, searchQuery) {
        derivedStateOf {
            if (!isVaultUnlocked) emptyList()
            else {
                val base = allApps.filter { it.id in vaultAppIds }
                if (searchQuery.isBlank()) base
                else {
                    val q = searchQuery.trim().lowercase()
                    base.filter { it.label.lowercase().contains(q) }
                }
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = Color(0xF50B1120),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
                .padding(horizontal = 16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = "All Apps",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    color = if (isVaultUnlocked) HorizonMint.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        1.dp,
                        if (isVaultUnlocked) HorizonMint.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .combinedClickable(onClick = onToggleVaultLock)
                        .testTag("drawer_vault_toggle_button"),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Icon(
                            imageVector = if (isVaultUnlocked) Icons.Rounded.LockOpen else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (isVaultUnlocked) HorizonMint else accent,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = if (isVaultUnlocked) "Lock Vault" else "Vault (${vaultAppIds.size})",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isVaultUnlocked) HorizonMint else MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search installed & Horizon apps...") },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Clear, contentDescription = "Clear search")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("drawer_search_input"),
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = accent)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (hiddenVaultApps.isNotEmpty()) {
                        item {
                            Surface(
                                color = HorizonMint.copy(alpha = 0.08f),
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, HorizonMint.copy(alpha = 0.35f)),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.LockOpen,
                                            contentDescription = null,
                                            tint = HorizonMint,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Text(
                                            text = "Private Vault (Unlocked)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = HorizonMint,
                                        )
                                    }
                                    hiddenVaultApps.chunked(columns).forEach { rowApps ->
                                        DrawerIconRow(
                                            rowApps = rowApps,
                                            columns = columns,
                                            accent = HorizonMint,
                                            isVaultUnlocked = true,
                                            onLaunchApp = onLaunchApp,
                                            onLongPressApp = onLongPressApp,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (visibleApps.isEmpty()) {
                        item {
                            Text(
                                text = "No matching apps found.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 32.dp),
                            )
                        }
                    } else {
                        items(visibleApps.chunked(columns)) { rowApps ->
                            DrawerIconRow(
                                rowApps = rowApps,
                                columns = columns,
                                accent = accent,
                                isVaultUnlocked = isVaultUnlocked,
                                onLaunchApp = onLaunchApp,
                                onLongPressApp = onLongPressApp,
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DrawerIconRow(
    rowApps: List<AppEntry>,
    columns: Int,
    accent: Color,
    isVaultUnlocked: Boolean,
    onLaunchApp: (AppEntry) -> Unit,
    onLongPressApp: (AppEntry) -> Unit,
) {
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
                    .padding(vertical = 4.dp, horizontal = 2.dp),
            ) {
                LauncherAppIconVisual(
                    entry = app,
                    accent = accent,
                    isVaultUnlocked = isVaultUnlocked,
                    size = 52.dp,
                )
                Text(
                    text = app.label,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface,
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
