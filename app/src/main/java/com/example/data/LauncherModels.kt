package com.example.data

import android.graphics.drawable.Drawable
import com.example.R

enum class RootScreen {
    LAUNCHER_HOME,
    LAUNCHER_SETTINGS,
    HORIZON_GUIDE,
}

enum class LauncherLayout(val label: String, val subtitle: String) {
    MINIMAL("Minimal", "Hero clock, search pill, quick access & dock"),
    CLASSIC_GRID("Classic Grid", "Compact clock, pinned icon grid & floating dock"),
    FOCUS_LIST("Focus List", "Calm text-only app list with zero clutter"),
}

enum class WallpaperPreset(val label: String, val drawableRes: Int) {
    MOBILE_DAWN("Mobile Dawn", R.drawable.img_horizon_mobile_wallpaper),
    COSMIC_WAVES("Cosmic Waves", R.drawable.img_horizon_wallpaper),
    HERO_HORIZON("Sunrise Peak", R.drawable.img_horizon_hero),
    OBSIDIAN_GLOW("Night Splash", R.drawable.img_horizon_boot),
}

object BuiltInAppIds {
    const val HORIZON_GUIDE = "builtin:horizon_guide"
    const val LAUNCHER_SETTINGS = "builtin:launcher_settings"
    const val PRIVATE_VAULT = "builtin:private_vault"
}

data class AppEntry(
    val id: String,
    val label: String,
    val packageName: String,
    val activityName: String = "",
    val icon: Drawable? = null,
    val isBuiltIn: Boolean = false,
)

data class LauncherSettingsState(
    val layout: LauncherLayout = LauncherLayout.MINIMAL,
    val wallpaperPreset: WallpaperPreset = WallpaperPreset.MOBILE_DAWN,
    val customWallpaperUri: String? = null,
    val gridColumns: Int = 4,
    val use24HourClock: Boolean = false,
    val lockSettingsEnabled: Boolean = false,
    val pinnedAppIds: Set<String> = emptySet(),
    val dockAppIds: List<String> = listOf(BuiltInAppIds.HORIZON_GUIDE, BuiltInAppIds.LAUNCHER_SETTINGS),
    val vaultAppIds: Set<String> = emptySet(),
)
