# ARGON — Reference Repository Research

**Target Device:** Xiaomi Redmi 12 5G (Android 15 / API 35)  
**Repositories Inspected (Source-Verified):**
1. **ARK Launcher** (`org.arkikeskus.launcher`, v1.3.2) — `https://github.com/jrs8205/ARK-launcher`
2. **Grace Launcher** (`com.galaxyrio.gracelauncher`, v1.3.1) — `https://github.com/Galaxy-rio/GraceLauncher`
3. **Omalauncher** (`dev.omalauncher`, v1.17.0) — `https://github.com/SimonSchubert/omalauncher`
4. **Launcher314** (`com.bearinmind.launcher314`, v0.0.29-beta) — `https://github.com/bearinmindcat/Launcher314`
5. **Kvaesitso** (`de.mm20.launcher2`, v1.41.0) — `https://github.com/MM2-0/Kvaesitso`

---

## 1. Comparative Overview

| Project | License | Language & UI | Build / SDK | Architecture | Maintenance |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **ARK Launcher** | **Apache-2.0** | 100% Kotlin + Jetpack Compose | Gradle 9.9.0, AGP 9.5.0, Kotlin 2.4.21, `minSdk 30`, `compileSdk 37` | Multi-module (`:app`, `:core:*`, `:feature:*`), Hilt + Room + DataStore | Active (`v1.3.2`, 2026) |
| **Grace Launcher** | **GPL-3.0** | 100% Kotlin + Jetpack Compose (M3 Expressive) | Gradle 9.5.0, AGP 9.3.3, Kotlin 2.4.20, `minSdk 28`, `compileSdk 37` | Single-module MVVM (`LauncherViewModel` + Room DB v37 + SharedPrefs) | Very Active (`v1.3.1`, Dec 2026) |
| **Omalauncher** | **MIT** | 100% Kotlin + Compose Multiplatform (no Material3) + C/JNI | Gradle 9.9.3, AGP 9.5.3, Kotlin 2.5.0, `minSdk 29`, `compileSdk 37.1` | `:app` + `:owl` + native `cpp/` (PRoot, Wayland, libghostty-vt, sherpa-onnx) | Active (`v1.17.0`, 2026) |
| **Launcher314** | **GPL-3.0** | 100% Kotlin + Jetpack Compose (M3) | Gradle 8.13, AGP 8.12.3, Kotlin 1.9.20, `minSdk 24`, `compileSdk 36` | Single-activity `NavHost` + singleton managers + JSON/SharedPrefs | Active (`v0.0.29-beta`, Dec 2026) |
| **Kvaesitso** | **GPL-3.0-or-later** (`plugins/sdk` Apache-2.0) | 98.6% Kotlin + Jetpack Compose (M3 Expressive) | Gradle 9.6.0, AGP 9.4.1, Kotlin 2.4.21, `minSdk 26`, `compileSdk 37.2` | ~49 Gradle modules (`:core:*`, `:data:*`, `:services:*`, `:plugins:sdk`), Koin + Room + DataStore | Very Active (`v1.41.0`, Dec 2026) |

---

## 2. Detailed Findings per Repository

### 2.1 ARK Launcher (`ARK-launcher-main`)
- **Home & Drag-and-Drop:** `HomeDragController.kt` coordinates drag-and-drop across Home, Dock, Drawer, and Folders using root window coordinates. Supports up to 8 **Home Profiles** (`HomeProfile.kt`) with time/weekday auto-switching, `WallpaperScroll.kt` continuous parallax, and `homeGlassPanel`.
- **Widgets:** Full `AppWidgetHost` (`WidgetHost.kt`, `WidgetSizing.kt`) with Launcher3-style cell sizing and built-in Compose widgets (`SmartspaceWidget`, `BatteryWidget`, `NotificationsWidget`, `PeopleWidget`).
- **Theme & Icons:** `BasePalette.kt` generates WCAG AA contrast-verified `fill`, `onFill`, `accentText`, `card`, and `background` tokens (`Mono`, `Classic`, `Hue`). `ThemedSilhouette.kt` + `IconPack.kt` handle ADW/Nova packs and forced monochrome silhouettes.
- **Drawer:** Finger-following slide-up drawer with Android 12+ `DrawerWallpaperBlur.kt`, "Most used" row, Work Profile & Android 15 `ACCESS_HIDDEN_PROFILES` Private Space support.

### 2.2 Grace Launcher (`GraceLauncher`)
- **Animations & Transitions:** `GestureNavContract.kt` + `LauncherAppTransitions.kt` implement AOSP Quickstep `gesture_nav_contract_v1` (API 30+) icon-return animations and launch bounds capture. `PredictiveBackHandler` drives seekable back transitions.
- **Widgets & Clock:** `HomeWidgetHost.kt` supports multi-placement `AppWidgetHostView` mirroring; `WidgetStack.kt` provides swipeable widget stacks; `ClockFace.kt` provides a highly customizable clock (per-part coloring, custom fonts, battery/weather/date).
- **Theme & Contrast:** `WallpaperFontColor.kt` detects wallpaper luminance for automatic font contrast; `FontShadowText.kt` renders crisp legibility shadows over bright wallpapers; `AlphabetRail.kt` provides smooth scrubbing.

### 2.3 Omalauncher (`omalauncher-main`)
- **Design Identity:** Zero-bloat Compose `ThemePalette` + `LauncherStyle` with framed app tiles (`appTiles`), configurable `tileBorder`/`focusBorder`/`tileBorderWidth`, `cornerScale` (`0.0` square to `2.0`), `gapsIn`/`gapsOut`, and 23+ curated **Omarchy themes** (`Tokyo Night`, `Catppuccin`, `Gruvbox`, `Nord`, etc.).
- **Frost Blur:** `Frost.kt` + `pixels.c` perform 1/8-scale 3-pass box blur behind tiles without requiring Material 3.
- **Search:** `AppSearch.kt` implements NFD accent-folding with 6-tier scoring (Exact > Prefix > Word-Prefix > Initials > Substring > Subsequence) + usage boost.
- **Linux / Terminal / Agent Ecosystem:** Uses PRoot, Arch Linux ARM rootfs, Wayland bridge, `libghostty-vt` terminal, and `sherpa-onnx` voice dictation—requiring ~100+ MB of native binaries and `arm64-v8a` rootfs downloads. For ARGON, any terminal/agent integration should be modular and honest (e.g., Termux / local shell / SSH / external agent launcher intents rather than bundling an unverified 100 MB PRoot rootfs).

### 2.4 Launcher314 (`Launcher314`)
- **Widget Stacks:** `PlacedWidget.stackId` + `stackSlideshowEnabled` + `stackSlideshowIntervalSec` + per-widget padding/font-scale/corner-radius overrides + Glance size-options seeding + API 34+ `MODE_BACKGROUND_ACTIVITY_START_ALLOWED`.
- **Search:** `DrawerSearchMatcher.kt` adds QWERTY typo-neighbor fallback to accent-folded initials/subsequence matching.
- **Wallpaper & Fonts:** `WallpaperFilters.kt` (`ColorMatrix` presets) and `FontManager.kt` (custom TTF import).
- **Backup:** `BackupManager.kt` exports/imports JSON + base64 icons atomically.

### 2.5 Kvaesitso (`Kvaesitso`)
- **Animation Controllers:** `ScaffoldAnimationController.kt` (`Push`, `Rubberband`, `ZoomIn`) for 3D-progress gesture/fling transitions + `EnterHomeTransitionManager.kt` (`GestureNavContract`).
- **Clock Designer:** 7 distinct clock styles (`AnalogClock`, `BinaryClock`, `DigitalClock1`, `DigitalClock2`, `OrbitClock`, `SegmentClock`, `CustomClock`).
- **Theme Engine:** Serializable `.kvtheme` `ThemeBundle` with customizable colors, shapes, transparencies, and typography.
- **Search & Tags:** Unified `SearchService` across apps, shortcuts, contacts, calculator (`mXparser`), unit/currency converter, tags, and custom attributes.
