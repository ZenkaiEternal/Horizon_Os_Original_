package com.example.data

object HorizonContent {
    val desktopSteps: List<RoadmapStep> = listOf(
        RoadmapStep(
            id = 1,
            track = RoadmapTrack.DESKTOP,
            number = 1,
            title = "Set Up VirtualBox & Ubuntu LTS",
            shortTitle = "VirtualBox & ISO",
            category = "Foundation",
            minutes = "20 min",
            riskLevel = RiskLevel.SAFE,
            warningMessage = null,
            rollbackTip = "Everything runs inside a virtual machine, so your laptop's main files are never touched. On 8 GB RAM, Xubuntu or Lubuntu LTS runs much smoother than full Ubuntu Desktop.",
            whySummary = "Before customizing Horizon OS, we create a safe practice computer inside VirtualBox using Ubuntu 24.04 LTS (or lighter Xubuntu LTS for 8 GB laptops). If anything goes wrong, you can rewind in seconds.",
            commands = listOf(
                CommandBlock(
                    title = "Verify your ISO download (optional on Linux/macOS)",
                    command = "sha256sum ~/Downloads/ubuntu-24.04-desktop-amd64.iso",
                    simpleExplanation = "Creates a digital fingerprint of your Ubuntu download so you can confirm the file isn't broken or tampered with."
                ),
                CommandBlock(
                    title = "Update Ubuntu once it boots inside VirtualBox",
                    command = "sudo apt update && sudo apt upgrade -y",
                    simpleExplanation = "Refreshes Ubuntu's app catalog ('update') and installs the newest security fixes ('upgrade'). 'sudo' means run as administrator, and '-y' answers yes automatically."
                ),
            ),
            expectedResult = "You see the Ubuntu desktop inside VirtualBox and the update finishes with no red error lines."
        ),
        RoadmapStep(
            id = 2,
            track = RoadmapTrack.DESKTOP,
            number = 2,
            title = "Take a Snapshot & Learn Basics",
            shortTitle = "Safe Snapshot",
            category = "Safety Net",
            minutes = "10 min",
            riskLevel = RiskLevel.SAFE,
            warningMessage = null,
            rollbackTip = "In VirtualBox, click Machine → Take Snapshot and name it 'Clean Ubuntu Start'. You can restore it anytime!",
            whySummary = "Snapshots are like video-game save points for your whole operating system. Taking one right now protects you before we touch branding, login, or face unlock.",
            commands = listOf(
                CommandBlock(
                    title = "Check who you are logged in as & your folder",
                    command = "whoami && pwd",
                    simpleExplanation = "Prints your Linux username ('whoami') and shows which folder your terminal is currently inside ('pwd' = print working directory)."
                ),
                CommandBlock(
                    title = "Install helper tools we'll use later",
                    command = "sudo apt install -y curl git nano python3 python3-pip",
                    simpleExplanation = "Installs simple everyday tools: a file downloader (curl), a code fetcher (git), a beginner text editor (nano), and Python for face-unlock checks."
                ),
            ),
            expectedResult = "Your VirtualBox snapshot named 'Clean Ubuntu Start' appears in the Snapshots list, and the tools finish installing."
        ),
        RoadmapStep(
            id = 3,
            track = RoadmapTrack.DESKTOP,
            number = 3,
            title = "Add Horizon OS Branding & Splash",
            shortTitle = "Custom Branding",
            category = "Branding",
            minutes = "25 min",
            riskLevel = RiskLevel.CAUTION,
            warningMessage = "Editing system files incorrectly can hide the OS name or break the boot animation. Take a VirtualBox snapshot first!",
            rollbackTip = "We make a backup copy of /etc/os-release before changing it so you can restore the original with one command.",
            whySummary = "This is where Ubuntu starts feeling like YOUR operating system: setting the name to Horizon OS, installing your custom wallpaper, and preparing your Plymouth boot screen.",
            commands = listOf(
                CommandBlock(
                    title = "Back up the original OS identity file",
                    command = "sudo cp /etc/os-release /etc/os-release.bak",
                    simpleExplanation = "'cp' copies a file. We save a safety backup named os-release.bak before changing the OS name."
                ),
                CommandBlock(
                    title = "Create a folder for Horizon OS wallpapers & logo",
                    command = "sudo mkdir -p /usr/share/backgrounds/horizon",
                    simpleExplanation = "'mkdir -p' creates a clean shared folder where Linux stores Horizon OS wallpapers and artwork for all users."
                ),
                CommandBlock(
                    title = "Preview your Plymouth boot theme list",
                    command = "sudo update-alternatives --config default.plymouth",
                    simpleExplanation = "Shows the boot-screen themes installed on your system so you can pick or test your custom Horizon splash screen safely."
                ),
                CommandBlock(
                    title = "Rebuild the boot animation image",
                    command = "sudo update-initramfs -u",
                    simpleExplanation = "Packages your new boot splash artwork into the small startup image Linux shows right after turning on."
                ),
            ),
            expectedResult = "Restarting your VM shows your Horizon branding, and running 'cat /etc/os-release' displays Horizon OS."
        ),
        RoadmapStep(
            id = 4,
            track = RoadmapTrack.DESKTOP,
            number = 4,
            title = "Login Screen & Secure Password",
            shortTitle = "Login & PAM",
            category = "Security",
            minutes = "15 min",
            riskLevel = RiskLevel.LOCKOUT,
            warningMessage = "Changing password rules or login screen configs carelessly can lock you out of your desktop account.",
            rollbackTip = "Keep a second terminal open while testing, and never remove pam_unix.so — that is Linux's built-in password safety lock.",
            whySummary = "Linux uses a trusted built-in system called PAM (Pluggable Authentication Modules) to check passwords securely. We style the login screen while keeping your real password always active as your master backup.",
            commands = listOf(
                CommandBlock(
                    title = "Verify Linux password security module is active",
                    command = "grep pam_unix /etc/pam.d/common-auth",
                    simpleExplanation = "'grep' searches inside a file. Confirming 'pam_unix.so' appears ensures your encrypted Linux password login always works."
                ),
                CommandBlock(
                    title = "Test setting a strong password for your user",
                    command = "passwd",
                    simpleExplanation = "Lets you safely verify or update your Linux account password. Linux hides characters as you type for privacy — that's normal!"
                ),
            ),
            expectedResult = "Logging out and back in shows your styled login screen and unlocks reliably with your password."
        ),
        RoadmapStep(
            id = 5,
            track = RoadmapTrack.DESKTOP,
            number = 5,
            title = "Face Unlock with OpenCV / Howdy",
            shortTitle = "Face Unlock",
            category = "Biometrics",
            minutes = "30 min",
            riskLevel = RiskLevel.LOCKOUT,
            warningMessage = "Modifying PAM for face unlock can lock out sudo or login if misconfigured. ALWAYS take a VirtualBox snapshot first and keep an admin terminal open while testing!",
            rollbackTip = "If face unlock fails, wait a few seconds or press Esc/Enter — PAM automatically falls back to your normal password. To disable Howdy: sudo howdy disable 1.",
            whySummary = "First we test webcam detection inside VirtualBox using Python and OpenCV. Then we connect Howdy so Horizon OS recognizes your face locally and automatically falls back to your password if it's dark or covered.",
            commands = listOf(
                CommandBlock(
                    title = "Check if VirtualBox sees your webcam",
                    command = "ls -l /dev/video*",
                    simpleExplanation = "Lists connected cameras. If you see /dev/video0, your VM can see the webcam! (In VirtualBox menu: Devices → Webcams → check your camera.)"
                ),
                CommandBlock(
                    title = "Install OpenCV to test camera frames locally",
                    command = "sudo apt install -y python3-opencv v4l-utils",
                    simpleExplanation = "Installs OpenCV and video utilities from Ubuntu's official, safe repository so Python can read frames from your webcam locally."
                ),
                CommandBlock(
                    title = "Quick webcam test using Python & OpenCV",
                    command = "python3 -c \"import cv2; c=cv2.VideoCapture(0); print('Camera OK:', c.read()[0]); c.release()\"",
                    simpleExplanation = "Asks OpenCV to grab one test frame from camera 0 and immediately let go. 'Camera OK: True' means your webcam works!"
                ),
                CommandBlock(
                    title = "Test Howdy face recognition (after installing)",
                    command = "sudo howdy test",
                    simpleExplanation = "Opens a live preview showing what Howdy sees so you can verify good lighting before trusting it on the login screen."
                ),
            ),
            expectedResult = "'Camera OK: True' appears, Howdy recognizes your face in good light, and covering the camera gracefully asks for your password."
        ),
        RoadmapStep(
            id = 6,
            track = RoadmapTrack.DESKTOP,
            number = 6,
            title = "Manage Face Data On-Device Only",
            shortTitle = "Face Data Control",
            category = "Privacy",
            minutes = "10 min",
            riskLevel = RiskLevel.DATA_LOSS,
            warningMessage = "Deleting your saved face models removes them permanently from this device. Your normal Linux password will STILL work to unlock your account.",
            rollbackTip = "Because face models are stored only on your device (never uploaded anywhere), deleting them simply means re-running 'sudo howdy add' if you want face unlock again.",
            whySummary = "You stay 100% in control of your biometric data. All face scans stay offline inside /lib/security/howdy/models/ and can be added, updated, or permanently deleted anytime.",
            commands = listOf(
                CommandBlock(
                    title = "Add a new face scan (stored locally)",
                    command = "sudo howdy add",
                    simpleExplanation = "Captures your face in good lighting and saves a mathematical model strictly on this computer."
                ),
                CommandBlock(
                    title = "List saved face scans",
                    command = "sudo howdy list",
                    simpleExplanation = "Shows each saved face entry along with its ID number, label, and creation date."
                ),
                CommandBlock(
                    title = "Delete one face entry (replace 0 with its ID)",
                    command = "sudo howdy remove 0",
                    simpleExplanation = "Permanently deletes only the single face model with ID 0. Use this when updating an old scan."
                ),
                CommandBlock(
                    title = "Delete ALL saved face data",
                    command = "sudo howdy clear",
                    simpleExplanation = "Wipes every saved face model for your account from the device. Your password login stays safely enabled."
                ),
            ),
            expectedResult = "You can list your saved face entry, delete it when you want, and confirm your password still unlocks Horizon OS."
        ),
        RoadmapStep(
            id = 7,
            track = RoadmapTrack.DESKTOP,
            number = 7,
            title = "Build & Test Your Bootable ISO",
            shortTitle = "Bootable ISO",
            category = "Packaging",
            minutes = "45 min",
            riskLevel = RiskLevel.DATA_LOSS,
            warningMessage = "Building an ISO needs 15–20 GB of free disk space. Later, if you ever flash the ISO to a USB drive, double-check the drive letter — flashing erases everything on the target USB!",
            rollbackTip = "Test the final ISO strictly inside a brand-new VirtualBox VM first before ever considering a real USB stick.",
            whySummary = "Cubic (Custom Ubuntu ISO Creator) takes an official Ubuntu LTS ISO, opens a clean workspace where you apply your Horizon OS branding and packages, and exports a real bootable .iso file!",
            commands = listOf(
                CommandBlock(
                    title = "Check free disk space before packaging",
                    command = "df -h ~",
                    simpleExplanation = "Shows how much free storage is left in your home folder ('-h' = human-readable GB sizes). Aim for at least 20 GB free."
                ),
                CommandBlock(
                    title = "Install Cubic (Custom Ubuntu ISO Creator)",
                    command = "sudo apt-add-repository -y ppa:cubic-wizard/release && sudo apt update && sudo apt install -y cubic",
                    simpleExplanation = "Adds the official Cubic software source and installs the visual wizard that builds custom Ubuntu ISO files."
                ),
                CommandBlock(
                    title = "Launch Cubic wizard",
                    command = "cubic",
                    simpleExplanation = "Opens the step-by-step Cubic app where you pick your Ubuntu LTS ISO, customize Horizon OS, and press Generate."
                ),
            ),
            expectedResult = "Cubic outputs a horizon-os.iso file that boots straight to your branded Horizon OS live desktop in a fresh VirtualBox VM."
        ),
    )

    val mobileLinuxSteps: List<RoadmapStep> = listOf(
        RoadmapStep(
            id = 101,
            track = RoadmapTrack.MOBILE_LINUX,
            number = 1,
            title = "Pick a Safe Mobile Linux Path (8 GB RAM)",
            shortTitle = "Pick Mobile Path",
            category = "Planning",
            minutes = "10 min",
            riskLevel = RiskLevel.SAFE,
            warningMessage = null,
            rollbackTip = "You do NOT need to compile Android/Ubuntu Touch from source — that needs 32–64 GB RAM. We use lightweight QEMU emulation or prebuilt UBports images instead.",
            whySummary = "Real Linux phones run either Ubuntu Touch (Lomiri UI) or postmarketOS (Alpine-based, ultra-light). On an 8 GB RAM laptop, starting with postmarketOS in QEMU lets you explore safely with zero phone risk!",
            commands = listOf(
                CommandBlock(
                    title = "Check if your laptop supports hardware virtualization",
                    command = "lscpu | grep -i virtualization",
                    simpleExplanation = "On Linux, checks if Intel VT-x or AMD-V is turned on so QEMU runs fast even on an 8 GB laptop. (On Windows, check Task Manager → Performance → CPU → Virtualization: Enabled.)"
                ),
                CommandBlock(
                    title = "Verify available RAM & disk space first",
                    command = "free -h && df -h ~",
                    simpleExplanation = "Shows how much memory ('free -h') and storage ('df -h ~') are free right now before creating a small 2 GB test phone image."
                ),
            ),
            expectedResult = "Virtualization is enabled and you know whether you're testing virtually in QEMU (safest) or using a supported spare phone."
        ),
        RoadmapStep(
            id = 102,
            track = RoadmapTrack.MOBILE_LINUX,
            number = 2,
            title = "Test postmarketOS Safely in QEMU",
            shortTitle = "QEMU Phone Sim",
            category = "Virtual Phone",
            minutes = "25 min",
            riskLevel = RiskLevel.SAFE,
            warningMessage = null,
            rollbackTip = "Everything runs inside a small 2 GB virtual disk image — your laptop and real phone are completely untouched!",
            whySummary = "postmarketOS is based on Alpine Linux and can idle on just a few hundred megabytes of RAM, making it ideal for testing a custom mobile Linux interface on an 8 GB laptop. Choose 'sxmo' or 'weston' (lightweight) if your laptop feels slow with 'phosh'.",
            commands = listOf(
                CommandBlock(
                    title = "Install pmbootstrap helper tool",
                    command = "pip3 install --user pmbootstrap",
                    simpleExplanation = "Installs postmarketOS's beginner setup tool into your user folder without touching system files."
                ),
                CommandBlock(
                    title = "Set up a virtual phone (pick vendor: qemu, device: amd64)",
                    command = "pmbootstrap init",
                    simpleExplanation = "Runs a friendly Q&A wizard. Choose vendor 'qemu', device 'amd64', and a light UI like 'sxmo', 'weston', or 'phosh'."
                ),
                CommandBlock(
                    title = "Build a compact 2 GB phone image",
                    command = "pmbootstrap install --image-size=2G",
                    simpleExplanation = "Creates a small 2 GB virtual phone disk image so you don't fill up your laptop's storage."
                ),
                CommandBlock(
                    title = "Boot your virtual mobile Linux phone!",
                    command = "pmbootstrap qemu",
                    simpleExplanation = "Opens a phone-sized window running your custom mobile Linux OS. Close the window anytime to stop it."
                ),
            ),
            expectedResult = "A mobile-proportioned QEMU window boots into postmarketOS using only ~1–2 GB of your laptop's RAM."
        ),
        RoadmapStep(
            id = 103,
            track = RoadmapTrack.MOBILE_LINUX,
            number = 3,
            title = "Back Up & Verify Spare Phone Connection",
            shortTitle = "Phone Backup",
            category = "Safety Check",
            minutes = "15 min",
            riskLevel = RiskLevel.DATA_WIPE,
            warningMessage = "NEVER test custom OS flashing on your main daily phone! Unlocking a phone's bootloader permanently erases ALL photos, contacts, apps, and messages.",
            rollbackTip = "Only proceed if this is a spare phone from the official UBports supported devices list and every important file is backed up off the phone.",
            whySummary = "Before ever running the UBports Installer, confirm your laptop can talk to your spare phone directly over a good USB data cable (not charge-only).",
            commands = listOf(
                CommandBlock(
                    title = "Install Android platform tools (ADB & Fastboot)",
                    command = "sudo apt install -y adb fastboot",
                    simpleExplanation = "Installs the standard tools your laptop uses to talk safely to a phone over USB before flashing."
                ),
                CommandBlock(
                    title = "Verify your spare phone is detected",
                    command = "adb devices",
                    simpleExplanation = "Lists connected phones with USB debugging turned on. You should see a serial number followed by 'device'."
                ),
            ),
            expectedResult = "Your spare phone shows up clearly under 'adb devices' and your full backup is confirmed safe."
        ),
        RoadmapStep(
            id = 104,
            track = RoadmapTrack.MOBILE_LINUX,
            number = 4,
            title = "Flash Ubuntu Touch Natively (No VM!)",
            shortTitle = "UBports Install",
            category = "Flashing",
            minutes = "30 min",
            riskLevel = RiskLevel.BRICK_RISK,
            warningMessage = "DO NOT run UBports Installer inside VirtualBox or QEMU! USB passthrough often disconnects mid-flash and can soft-brick the phone. Always run it natively on Windows, macOS, or Linux.",
            rollbackTip = "Keep the battery above 60%, use a direct motherboard USB port (no loose hubs), and do not unplug the cable while the installer works.",
            whySummary = "The official UBports Installer downloads the exact prebuilt Ubuntu Touch image for your supported spare phone and handles flashing step-by-step with zero source compiling needed on your 8 GB laptop.",
            commands = listOf(
                CommandBlock(
                    title = "Check fastboot mode connection (when prompted by installer)",
                    command = "fastboot devices",
                    simpleExplanation = "Confirms your laptop still sees the spare phone once it reboots into bootloader/fastboot mode."
                ),
                CommandBlock(
                    title = "Launch UBports Installer (native Ubuntu snap option)",
                    command = "sudo snap install ubports-installer && ubports-installer",
                    simpleExplanation = "Installs and opens the official visual Ubuntu Touch installer on your real host OS (on Windows/macOS, download the .exe or .dmg directly from devices.ubuntu-touch.io)."
                ),
            ),
            expectedResult = "The installer finishes cleanly and your spare phone boots into the Ubuntu Touch (Lomiri) welcome screen."
        ),
        RoadmapStep(
            id = 105,
            track = RoadmapTrack.MOBILE_LINUX,
            number = 5,
            title = "Mobile Branding, Wallpaper & Lock Security",
            shortTitle = "Mobile Branding",
            category = "Customize",
            minutes = "15 min",
            riskLevel = RiskLevel.CAUTION,
            warningMessage = "On mobile Linux, always keep a 4–6 digit passcode/password set. Do NOT replace mobile PAM login with experimental webcam face scripts that could lock you out without a keyboard!",
            rollbackTip = "Back up default wallpaper/config files before swapping them, and remember SSH/password login as your safety line.",
            whySummary = "Customize your mobile wallpaper, accent theme, and lockscreen passcode cleanly in Lomiri / Phosh. Note that Howdy is built primarily for desktop webcams — on mobile phones, passcode + native biometrics (when supported by device hardware) is much safer.",
            commands = listOf(
                CommandBlock(
                    title = "Create a Horizon wallpaper folder on your Linux phone",
                    command = "mkdir -p ~/Pictures/Horizon",
                    simpleExplanation = "Makes a neat personal folder where you can copy your portrait Horizon OS wallpaper and choose it right inside System Settings."
                ),
                CommandBlock(
                    title = "Verify your mobile OS identity safely",
                    command = "cat /etc/os-release",
                    simpleExplanation = "Prints the mobile Linux version running on the device without modifying anything."
                ),
            ),
            expectedResult = "Your phone shows the Horizon OS portrait wallpaper and unlocks reliably with your chosen passcode."
        ),
    )

    val androidLauncherSteps: List<RoadmapStep> = listOf(
        RoadmapStep(
            id = 201,
            track = RoadmapTrack.ANDROID_LAUNCHER,
            number = 1,
            title = "Zero-Wipe Horizon OS on Any Android Phone",
            shortTitle = "Zero-Risk Intro",
            category = "Concept",
            minutes = "5 min",
            riskLevel = RiskLevel.SAFE,
            warningMessage = null,
            rollbackTip = "A custom Android Launcher installs like any normal app — no bootloader unlock, no root, zero data wipe, and instant uninstall anytime!",
            whySummary = "Want the Horizon OS look and feel on your real phone TODAY without risking your data? Building a custom Android Home Launcher replaces the home screen layout, wallpaper, icons, and dock while keeping Google Play, calls, camera, and security 100% intact.",
            commands = listOf(
                CommandBlock(
                    title = "Confirm your Android phone is connected (optional USB test)",
                    command = "adb devices",
                    simpleExplanation = "Optional check to see if your phone is ready for installing your custom launcher from Android Studio."
                ),
            ),
            expectedResult = "You understand how an Android Launcher gives you Horizon OS mobile UX with zero wipe or brick risk."
        ),
        RoadmapStep(
            id = 202,
            track = RoadmapTrack.ANDROID_LAUNCHER,
            number = 2,
            title = "Register Horizon as a Home Screen App",
            shortTitle = "HOME Intent",
            category = "Manifest",
            minutes = "10 min",
            riskLevel = RiskLevel.SAFE,
            warningMessage = null,
            rollbackTip = "Adding CATEGORY_HOME never forces Android to switch immediately — Android always asks you before changing your default home app.",
            whySummary = "Two simple lines inside AndroidManifest.xml tell Android that your Horizon OS app can act as the phone's Home Screen when you press the Home button or swipe up.",
            commands = listOf(
                CommandBlock(
                    title = "Add to MainActivity's <intent-filter> in AndroidManifest.xml",
                    command = "<category android:name=\"android.intent.category.HOME\" />\n<category android:name=\"android.intent.category.DEFAULT\" />",
                    simpleExplanation = "Declares that pressing the Home gesture can open Horizon OS as your mobile home screen."
                ),
            ),
            expectedResult = "After installing the app, Android lists 'Horizon OS' under Settings → Apps → Default apps → Home app."
        ),
        RoadmapStep(
            id = 203,
            track = RoadmapTrack.ANDROID_LAUNCHER,
            number = 3,
            title = "Apply Horizon Portrait Wallpaper & Dock",
            shortTitle = "Mobile Look",
            category = "Branding",
            minutes = "15 min",
            riskLevel = RiskLevel.SAFE,
            warningMessage = null,
            rollbackTip = "Try your color palette and wallpaper inside the Branding tab → Mobile preview first before updating your launcher code!",
            whySummary = "Give your launcher the signature Horizon OS sunrise obsidian look: portrait wallpaper, clean app icon grid, sunrise accent search pill, and floating bottom dock.",
            commands = listOf(
                CommandBlock(
                    title = "Set the launcher display name in res/values/strings.xml",
                    command = "<string name=\"app_name\">Horizon OS</string>",
                    simpleExplanation = "Sets the name Android shows under your launcher icon and inside the Default Home app picker."
                ),
            ),
            expectedResult = "Your launcher matches the Mobile Home preview inside the Branding tab."
        ),
        RoadmapStep(
            id = 204,
            track = RoadmapTrack.ANDROID_LAUNCHER,
            number = 4,
            title = "Keep Android Biometrics & PIN Active",
            shortTitle = "Lock & Biometrics",
            category = "Security",
            minutes = "10 min",
            riskLevel = RiskLevel.SAFE,
            warningMessage = null,
            rollbackTip = "Android automatically protects your device with hardware-backed PIN/password fallback even if face or fingerprint fails.",
            whySummary = "Unlike DIY webcam scripts on desktop Linux, Android already includes hardware-protected face/fingerprint unlock (BiometricPrompt) that stores biometric data securely offline inside the phone's chip and falls back to your PIN automatically.",
            commands = listOf(
                CommandBlock(
                    title = "Recommended Gradle dependency for in-app biometric lock",
                    command = "implementation(\"androidx.biometric:biometric:1.2.0-alpha05\")",
                    simpleExplanation = "Lets Horizon OS lock private folders or settings behind Android's built-in Face/Fingerprint/PIN prompt without storing face photos yourself."
                ),
            ),
            expectedResult = "Your real phone lockscreen stays protected by Android's secure biometrics + PIN fallback."
        ),
        RoadmapStep(
            id = 205,
            track = RoadmapTrack.ANDROID_LAUNCHER,
            number = 5,
            title = "Switch Home App & Know How to Revert",
            shortTitle = "Set & Revert",
            category = "Testing",
            minutes = "5 min",
            riskLevel = RiskLevel.CAUTION,
            warningMessage = "If a test launcher crashes repeatedly, open Settings via the notification shade and switch Default Home app back to your original launcher.",
            rollbackTip = "Fastest undo: Settings → Apps → Default apps → Home app → select your original phone launcher (e.g., Pixel Launcher or One UI Home).",
            whySummary = "Test your Horizon OS mobile launcher right on your phone, check the swipe animations and touch targets, and keep the one-minute revert path handy.",
            commands = listOf(
                CommandBlock(
                    title = "Emergency revert via USB if you ever need it",
                    command = "adb shell cmd package set-home-activity com.google.android.apps.nexuslauncher",
                    simpleExplanation = "Advanced safety escape hatch that resets the default home launcher over USB (replace the package name with your phone's original launcher)."
                ),
            ),
            expectedResult = "Pressing Home opens your custom Horizon OS mobile screen smoothly, and you know exactly how to switch back anytime."
        ),
    )

    val allSteps: List<RoadmapStep> = desktopSteps + mobileLinuxSteps + androidLauncherSteps

    fun stepsForTrack(track: RoadmapTrack): List<RoadmapStep> = when (track) {
        RoadmapTrack.DESKTOP -> desktopSteps
        RoadmapTrack.MOBILE_LINUX -> mobileLinuxSteps
        RoadmapTrack.ANDROID_LAUNCHER -> androidLauncherSteps
    }

    val glossary: List<GlossaryItem> = listOf(
        GlossaryItem(
            term = "sudo",
            shortTag = "Desktop",
            simpleDefinition = "Short for 'SuperUser DO'. Temporarily runs a command as administrator so you can change system files or install apps.",
            exampleCommand = "sudo apt update"
        ),
        GlossaryItem(
            term = "apt",
            shortTag = "Desktop",
            simpleDefinition = "Ubuntu's safe built-in package manager — like an app store inside the terminal for installing and updating software.",
            exampleCommand = "sudo apt install -y nano"
        ),
        GlossaryItem(
            term = "PAM",
            shortTag = "Security",
            simpleDefinition = "Pluggable Authentication Modules — Linux's built-in lock system that decides how login checks your password or face.",
            exampleCommand = "grep pam_unix /etc/pam.d/common-auth"
        ),
        GlossaryItem(
            term = "VirtualBox Snapshot",
            shortTag = "Safety Net",
            simpleDefinition = "An instant save point of your entire virtual computer. If a tweak breaks something, you jump right back in seconds."
        ),
        GlossaryItem(
            term = "Plymouth",
            shortTag = "Branding",
            simpleDefinition = "The program that draws the smooth animated logo and loading screen while Linux boots up.",
            exampleCommand = "sudo update-initramfs -u"
        ),
        GlossaryItem(
            term = "Howdy",
            shortTag = "Face Unlock",
            simpleDefinition = "An open-source Linux tool (similar to Windows Hello) that uses a desktop webcam and PAM to unlock your screen locally.",
            exampleCommand = "sudo howdy list"
        ),
        GlossaryItem(
            term = "OpenCV",
            shortTag = "Vision",
            simpleDefinition = "Open Computer Vision — a popular Python library that lets apps read camera frames and detect faces offline."
        ),
        GlossaryItem(
            term = "ISO File",
            shortTag = "Desktop",
            simpleDefinition = "A single disk-image file containing an entire bootable operating system ready to test in VirtualBox or write to a USB stick."
        ),
        GlossaryItem(
            term = "Cubic",
            shortTag = "Builder",
            simpleDefinition = "Custom Ubuntu ISO Creator — a friendly visual wizard that lets you customize Ubuntu LTS and export your own bootable ISO."
        ),
        GlossaryItem(
            term = "UBports Installer",
            shortTag = "Mobile",
            simpleDefinition = "The official visual desktop tool that installs Ubuntu Touch onto supported spare phones. Always run it natively, never inside a VM."
        ),
        GlossaryItem(
            term = "pmbootstrap",
            shortTag = "Mobile",
            simpleDefinition = "postmarketOS's lightweight setup tool for building and testing tiny mobile Linux images safely in QEMU on low-RAM laptops.",
            exampleCommand = "pmbootstrap init"
        ),
        GlossaryItem(
            term = "QEMU",
            shortTag = "Mobile",
            simpleDefinition = "A lightweight emulator that can boot virtual ARM/x86 phone operating systems right in a window on your laptop.",
            exampleCommand = "pmbootstrap qemu"
        ),
        GlossaryItem(
            term = "Lomiri",
            shortTag = "Mobile",
            simpleDefinition = "The touch-friendly mobile desktop interface used by Ubuntu Touch (swipe edges to switch apps and open the launcher)."
        ),
        GlossaryItem(
            term = "Bootloader",
            shortTag = "Mobile Risk",
            simpleDefinition = "The low-level startup lock on a phone. Unlocking it permanently wipes ALL data on the phone — spare devices only!"
        ),
        GlossaryItem(
            term = "ADB & Fastboot",
            shortTag = "Mobile",
            simpleDefinition = "Official USB command tools for communicating with Android phones. ADB runs while Android is booted; Fastboot runs in bootloader mode.",
            exampleCommand = "adb devices && fastboot devices"
        ),
        GlossaryItem(
            term = "Android Launcher",
            shortTag = "Zero-Wipe",
            simpleDefinition = "A regular app registered with CATEGORY_HOME that replaces your phone's home screen, wallpaper, and dock safely with zero data loss."
        ),
        GlossaryItem(
            term = "TTY (Ctrl+Alt+F3)",
            shortTag = "Recovery",
            simpleDefinition = "A backup text-only login screen built into Linux desktop. Useful if a visual login screen change ever hides your desktop."
        ),
    )

    val safetyChecklist: List<SafetyCheckItem> = listOf(
        SafetyCheckItem(
            id = "snapshot",
            title = "VirtualBox snapshot saved",
            description = "Clean desktop save point before touching branding or login.",
            tag = "Desktop"
        ),
        SafetyCheckItem(
            id = "password",
            title = "Linux password remembered",
            description = "Normal password stays active as permanent unlock backup.",
            tag = "Desktop"
        ),
        SafetyCheckItem(
            id = "disk",
            title = "At least 20 GB free disk space",
            description = "Needed for Ubuntu LTS + ISO build (or 2 GB for QEMU mobile).",
            tag = "Both"
        ),
        SafetyCheckItem(
            id = "webcam",
            title = "Webcam tested inside VM",
            description = "Checked VirtualBox Devices → Webcams before face unlock.",
            tag = "Desktop"
        ),
        SafetyCheckItem(
            id = "local_privacy",
            title = "Face data kept offline",
            description = "All face scans stay inside /lib/security/howdy/models/ only.",
            tag = "Desktop"
        ),
        SafetyCheckItem(
            id = "spare_phone",
            title = "Spare phone only for flashing",
            description = "Never unlock the bootloader or flash Ubuntu Touch on your daily phone.",
            tag = "Mobile"
        ),
        SafetyCheckItem(
            id = "phone_backup",
            title = "Full phone backup completed",
            description = "Photos, contacts, and chats saved safely off the spare device.",
            tag = "Mobile"
        ),
        SafetyCheckItem(
            id = "usb_cable_native",
            title = "Native USB flash (no VM passthrough)",
            description = "Run UBports Installer directly on your host OS with a data cable.",
            tag = "Mobile"
        ),
    )
}
