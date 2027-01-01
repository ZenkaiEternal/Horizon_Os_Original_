package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.horizonDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "horizon_os_guide_prefs"
)

class HorizonPreferencesRepository(private val context: Context) {
    private object Keys {
        val HAS_COMPLETED_SETUP = booleanPreferencesKey("has_completed_setup")
        val ACTIVE_TRACK = stringPreferencesKey("active_track")
        val BRANDING_MODE = stringPreferencesKey("branding_mode")
        val HOST_OS = stringPreferencesKey("host_os")
        val RAM_SIZE = stringPreferencesKey("ram_size")
        val DISK_SIZE = stringPreferencesKey("disk_size")
        val EXPERIENCE_LEVEL = stringPreferencesKey("experience_level")
        val COMPLETED_STEPS = stringSetPreferencesKey("completed_steps")
        val SAFETY_CHECKS = stringSetPreferencesKey("safety_checks")
        val BRAND_NAME = stringPreferencesKey("brand_name")
        val BRAND_TAGLINE = stringPreferencesKey("brand_tagline")
        val ACCENT_PRESET = stringPreferencesKey("accent_preset")

        // Launcher keys
        val LAUNCHER_LAYOUT = stringPreferencesKey("launcher_layout")
        val WALLPAPER_PRESET = stringPreferencesKey("wallpaper_preset")
        val CUSTOM_WALLPAPER_URI = stringPreferencesKey("custom_wallpaper_uri")
        val GRID_COLUMNS = intPreferencesKey("grid_columns")
        val USE_24H_CLOCK = booleanPreferencesKey("use_24h_clock")
        val LOCK_SETTINGS_ENABLED = booleanPreferencesKey("lock_settings_enabled")
        val PINNED_APP_IDS = stringSetPreferencesKey("pinned_app_ids")
        val DOCK_APP_IDS = stringPreferencesKey("dock_app_ids_csv")
        val VAULT_APP_IDS = stringSetPreferencesKey("vault_app_ids")
    }

    val stateFlow: Flow<HorizonUiState> = context.horizonDataStore.data.map { prefs ->
        val defaultDock = listOf(BuiltInAppIds.HORIZON_GUIDE, BuiltInAppIds.LAUNCHER_SETTINGS)
        val dockList = prefs[Keys.DOCK_APP_IDS]
            ?.split(",")
            ?.filter { it.isNotBlank() }
            ?: defaultDock

        HorizonUiState(
            hasCompletedSetup = prefs[Keys.HAS_COMPLETED_SETUP] ?: false,
            activeTrack = prefs[Keys.ACTIVE_TRACK]
                ?.let { runCatching { RoadmapTrack.valueOf(it) }.getOrNull() }
                ?: RoadmapTrack.DESKTOP,
            brandingMode = prefs[Keys.BRANDING_MODE]
                ?.let { runCatching { BrandingFormFactor.valueOf(it) }.getOrNull() }
                ?: BrandingFormFactor.DESKTOP,
            hostOs = prefs[Keys.HOST_OS]?.let { runCatching { HostOs.valueOf(it) }.getOrNull() }
                ?: HostOs.WINDOWS,
            ramSize = prefs[Keys.RAM_SIZE]?.let { runCatching { RamSize.valueOf(it) }.getOrNull() }
                ?: RamSize.GB_8,
            diskSize = prefs[Keys.DISK_SIZE]?.let { runCatching { DiskSize.valueOf(it) }.getOrNull() }
                ?: DiskSize.GB_50_100,
            experienceLevel = prefs[Keys.EXPERIENCE_LEVEL]
                ?.let { runCatching { ExperienceLevel.valueOf(it) }.getOrNull() }
                ?: ExperienceLevel.BEGINNER,
            completedStepIds = prefs[Keys.COMPLETED_STEPS]
                ?.mapNotNull { it.toIntOrNull() }
                ?.toSet()
                ?: emptySet(),
            safetyChecks = prefs[Keys.SAFETY_CHECKS] ?: emptySet(),
            brandName = prefs[Keys.BRAND_NAME] ?: "Horizon OS",
            brandTagline = prefs[Keys.BRAND_TAGLINE] ?: "Built for calm, secure computing",
            accentPreset = prefs[Keys.ACCENT_PRESET]
                ?.let { runCatching { AccentPreset.valueOf(it) }.getOrNull() }
                ?: AccentPreset.CORAL,
            launcherSettings = LauncherSettingsState(
                layout = prefs[Keys.LAUNCHER_LAYOUT]
                    ?.let { runCatching { LauncherLayout.valueOf(it) }.getOrNull() }
                    ?: LauncherLayout.MINIMAL,
                wallpaperPreset = prefs[Keys.WALLPAPER_PRESET]
                    ?.let { runCatching { WallpaperPreset.valueOf(it) }.getOrNull() }
                    ?: WallpaperPreset.MOBILE_DAWN,
                customWallpaperUri = prefs[Keys.CUSTOM_WALLPAPER_URI],
                gridColumns = (prefs[Keys.GRID_COLUMNS] ?: 4).coerceIn(4, 5),
                use24HourClock = prefs[Keys.USE_24H_CLOCK] ?: false,
                lockSettingsEnabled = prefs[Keys.LOCK_SETTINGS_ENABLED] ?: false,
                pinnedAppIds = prefs[Keys.PINNED_APP_IDS] ?: setOf(
                    BuiltInAppIds.HORIZON_GUIDE,
                    BuiltInAppIds.PRIVATE_VAULT,
                    BuiltInAppIds.LAUNCHER_SETTINGS,
                ),
                dockAppIds = dockList.ifEmpty { defaultDock },
                vaultAppIds = prefs[Keys.VAULT_APP_IDS] ?: emptySet(),
            ),
            isLoaded = true,
        )
    }

    suspend fun saveSetup(
        hostOs: HostOs,
        ramSize: RamSize,
        diskSize: DiskSize,
        experienceLevel: ExperienceLevel,
    ) {
        context.horizonDataStore.edit { prefs ->
            prefs[Keys.HAS_COMPLETED_SETUP] = true
            prefs[Keys.HOST_OS] = hostOs.name
            prefs[Keys.RAM_SIZE] = ramSize.name
            prefs[Keys.DISK_SIZE] = diskSize.name
            prefs[Keys.EXPERIENCE_LEVEL] = experienceLevel.name
        }
    }

    suspend fun setActiveTrack(track: RoadmapTrack) {
        context.horizonDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_TRACK] = track.name
        }
    }

    suspend fun setBrandingMode(mode: BrandingFormFactor) {
        context.horizonDataStore.edit { prefs ->
            prefs[Keys.BRANDING_MODE] = mode.name
        }
    }

    suspend fun toggleStepCompleted(stepId: Int, completed: Boolean) {
        context.horizonDataStore.edit { prefs ->
            val current = prefs[Keys.COMPLETED_STEPS]?.toMutableSet() ?: mutableSetOf()
            if (completed) current.add(stepId.toString()) else current.remove(stepId.toString())
            prefs[Keys.COMPLETED_STEPS] = current
        }
    }

    suspend fun toggleSafetyCheck(checkId: String) {
        context.horizonDataStore.edit { prefs ->
            val current = prefs[Keys.SAFETY_CHECKS]?.toMutableSet() ?: mutableSetOf()
            if (checkId in current) current.remove(checkId) else current.add(checkId)
            prefs[Keys.SAFETY_CHECKS] = current
        }
    }

    suspend fun saveBranding(name: String, tagline: String, accent: AccentPreset) {
        context.horizonDataStore.edit { prefs ->
            prefs[Keys.BRAND_NAME] = name.ifBlank { "Horizon OS" }
            prefs[Keys.BRAND_TAGLINE] = tagline
            prefs[Keys.ACCENT_PRESET] = accent.name
        }
    }

    suspend fun setLauncherLayout(layout: LauncherLayout) {
        context.horizonDataStore.edit { it[Keys.LAUNCHER_LAYOUT] = layout.name }
    }

    suspend fun setWallpaperPreset(preset: WallpaperPreset) {
        context.horizonDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER_PRESET] = preset.name
            prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
        }
    }

    suspend fun setCustomWallpaperUri(uri: String?) {
        context.horizonDataStore.edit { prefs ->
            if (uri.isNullOrBlank()) prefs.remove(Keys.CUSTOM_WALLPAPER_URI)
            else prefs[Keys.CUSTOM_WALLPAPER_URI] = uri
        }
    }

    suspend fun setGridColumns(columns: Int) {
        context.horizonDataStore.edit { it[Keys.GRID_COLUMNS] = columns.coerceIn(4, 5) }
    }

    suspend fun setUse24HourClock(use24h: Boolean) {
        context.horizonDataStore.edit { it[Keys.USE_24H_CLOCK] = use24h }
    }

    suspend fun setLockSettingsEnabled(enabled: Boolean) {
        context.horizonDataStore.edit { it[Keys.LOCK_SETTINGS_ENABLED] = enabled }
    }

    suspend fun togglePinnedApp(appId: String) {
        context.horizonDataStore.edit { prefs ->
            val current = prefs[Keys.PINNED_APP_IDS]?.toMutableSet() ?: mutableSetOf(
                BuiltInAppIds.HORIZON_GUIDE,
                BuiltInAppIds.PRIVATE_VAULT,
                BuiltInAppIds.LAUNCHER_SETTINGS,
            )
            if (appId in current) current.remove(appId) else current.add(appId)
            prefs[Keys.PINNED_APP_IDS] = current
        }
    }

    suspend fun toggleDockApp(appId: String) {
        context.horizonDataStore.edit { prefs ->
            val current = prefs[Keys.DOCK_APP_IDS]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.toMutableList()
                ?: mutableListOf(BuiltInAppIds.HORIZON_GUIDE, BuiltInAppIds.LAUNCHER_SETTINGS)
            if (appId in current) {
                current.remove(appId)
            } else {
                if (current.size >= 4) current.removeAt(0)
                current.add(appId)
            }
            prefs[Keys.DOCK_APP_IDS] = current.joinToString(",")
        }
    }

    suspend fun setAppInVault(appId: String, inVault: Boolean) {
        context.horizonDataStore.edit { prefs ->
            val currentVault = prefs[Keys.VAULT_APP_IDS]?.toMutableSet() ?: mutableSetOf()
            if (inVault) {
                currentVault.add(appId)
                // Remove hidden app from public pinned & dock lists
                val pinned = prefs[Keys.PINNED_APP_IDS]?.toMutableSet() ?: mutableSetOf()
                pinned.remove(appId)
                prefs[Keys.PINNED_APP_IDS] = pinned
                val dock = prefs[Keys.DOCK_APP_IDS]
                    ?.split(",")
                    ?.filter { it.isNotBlank() && it != appId }
                if (dock != null) prefs[Keys.DOCK_APP_IDS] = dock.joinToString(",")
            } else {
                currentVault.remove(appId)
            }
            prefs[Keys.VAULT_APP_IDS] = currentVault
        }
    }
}
