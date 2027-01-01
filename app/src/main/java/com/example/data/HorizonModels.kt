package com.example.data

enum class AppTab(val label: String) {
    ROADMAP("Roadmap"),
    BRANDING("Branding"),
    SECURITY("Security"),
    GUIDE("Guide"),
}

enum class RoadmapTrack(val shortLabel: String, val fullLabel: String, val subtitle: String) {
    DESKTOP(
        shortLabel = "Desktop",
        fullLabel = "Ubuntu LTS Desktop",
        subtitle = "Custom ISO tested safely in VirtualBox (3 GB VM RAM on 8 GB laptop).",
    ),
    MOBILE_LINUX(
        shortLabel = "Linux Phone",
        fullLabel = "Ubuntu Touch / postmarketOS",
        subtitle = "Test in lightweight QEMU (1–2 GB RAM) or flash a spare supported phone natively.",
    ),
    ANDROID_LAUNCHER(
        shortLabel = "Android",
        fullLabel = "Horizon Android Launcher",
        subtitle = "Zero-wipe way to run Horizon OS on a phone with built-in security intact.",
    ),
}

enum class BrandingFormFactor(val label: String) {
    DESKTOP("Desktop"),
    MOBILE("Mobile"),
}

enum class HostOs(val label: String, val tip: String) {
    WINDOWS("Windows", "Install VirtualBox + enable Intel VT-x or AMD-V in BIOS. Run UBports Installer directly on Windows (never inside a VM)."),
    MACOS("macOS", "On Apple Silicon (M1–M4), UTM works more smoothly than VirtualBox. Run phone flashing tools natively on macOS."),
    LINUX("Linux", "Install VirtualBox or QEMU/KVM from your package manager for fast low-RAM testing."),
}

enum class RamSize(val label: String, val vmRamMb: Int, val flavorAdvice: String) {
    GB_8("8 GB or less", 3072, "Use Xubuntu/Lubuntu LTS (3 GB VM RAM) for desktop and postmarketOS + QEMU (1–2 GB RAM) for mobile. Skip full AOSP/OS source builds — use prebuilt images instead."),
    GB_16("16 GB", 6144, "Great for Ubuntu 24.04 LTS desktop, Howdy webcam testing, and smooth QEMU mobile emulation."),
    GB_32("32 GB+", 8192, "Plenty of room for fast ISO builds and smooth desktop + mobile VM testing."),
}

enum class DiskSize(val label: String, val vmDiskGb: Int, val warning: String?) {
    UNDER_50("< 50 GB", 25, "Tight on space! Clear 15–20 GB before building an ISO, or use a compact 2 GB postmarketOS QEMU image."),
    GB_50_100("50–100 GB", 40, null),
    OVER_100("100 GB+", 60, null),
}

enum class ExperienceLevel(val label: String, val guidance: String) {
    BEGINNER("Beginner", "Every command has a plain-English breakdown, undo tip, and warning before risky steps."),
    SOME_TERMINAL("Some Terminal", "Quick explanations plus why each system config or launcher file matters."),
    COMFORTABLE("Comfortable", "Use the copyable commands and safety checks to move quickly across tracks."),
}

enum class AccentPreset(val label: String, val hex: String) {
    CORAL("Sunrise Coral", "#FF7A45"),
    CYAN("Aurora Cyan", "#38BDF8"),
    EMERALD("Mint Dusk", "#34D399"),
    GOLD("Solar Gold", "#FBBF24"),
}

enum class RiskLevel(val badgeLabel: String) {
    SAFE("Safe"),
    CAUTION("Caution"),
    LOCKOUT("Lockout Risk"),
    DATA_LOSS("Data Loss Risk"),
    DATA_WIPE("Wipes Phone"),
    BRICK_RISK("Brick Risk"),
}

data class CommandBlock(
    val title: String,
    val command: String,
    val simpleExplanation: String,
)

data class RoadmapStep(
    val id: Int,
    val track: RoadmapTrack,
    val number: Int,
    val title: String,
    val shortTitle: String,
    val category: String,
    val minutes: String,
    val riskLevel: RiskLevel,
    val warningMessage: String?,
    val rollbackTip: String?,
    val whySummary: String,
    val commands: List<CommandBlock>,
    val expectedResult: String,
)

data class GlossaryItem(
    val term: String,
    val shortTag: String,
    val simpleDefinition: String,
    val exampleCommand: String? = null,
)

data class SafetyCheckItem(
    val id: String,
    val title: String,
    val description: String,
    val tag: String,
)

data class HorizonUiState(
    val hasCompletedSetup: Boolean = false,
    val activeTrack: RoadmapTrack = RoadmapTrack.DESKTOP,
    val brandingMode: BrandingFormFactor = BrandingFormFactor.DESKTOP,
    val hostOs: HostOs = HostOs.WINDOWS,
    val ramSize: RamSize = RamSize.GB_8,
    val diskSize: DiskSize = DiskSize.GB_50_100,
    val experienceLevel: ExperienceLevel = ExperienceLevel.BEGINNER,
    val completedStepIds: Set<Int> = emptySet(),
    val safetyChecks: Set<String> = emptySet(),
    val brandName: String = "Horizon OS",
    val brandTagline: String = "Built for calm, secure computing",
    val accentPreset: AccentPreset = AccentPreset.CORAL,
    val launcherSettings: LauncherSettingsState = LauncherSettingsState(),
    val isLoaded: Boolean = false,
) {
    val recommendedCpuCores: Int
        get() = when (ramSize) {
            RamSize.GB_8 -> 2
            RamSize.GB_16 -> 4
            RamSize.GB_32 -> 4
        }

    val activeSteps: List<RoadmapStep>
        get() = HorizonContent.stepsForTrack(activeTrack)

    val activeCompletedCount: Int
        get() = activeSteps.count { it.id in completedStepIds }

    val activeCompletionFraction: Float
        get() = if (activeSteps.isEmpty()) 0f
        else activeCompletedCount.toFloat() / activeSteps.size.toFloat()

    val nextStepId: Int
        get() = activeSteps.firstOrNull { it.id !in completedStepIds }?.id
            ?: activeSteps.last().id

    val totalCompletedCount: Int
        get() = HorizonContent.allSteps.count { it.id in completedStepIds }

    val totalStepCount: Int
        get() = HorizonContent.allSteps.size
}
