# ARGON — Source Code Analysis & Integration Blueprint

**Project:** ARGON — *"Your Android. Your Rules."*  
**Target Device:** Redmi 12 5G (Android 15 / API 35)  
**Analyzed Repositories:**
1. **Supernova Launcher** (`Supernova-main`, `com.supernova.launcher`, v0.3.2)
2. **Omalauncher** (`omalauncher-main`, `dev.omalauncher`, v1.17.0)
3. **Drawer** (`Drawer-main`, `dev.ender.drawer`, v1.1.1+4)

---

## 1. Architecture Comparison

| Dimension | Supernova Launcher | Omalauncher | Drawer |
| :--- | :--- | :--- | :--- |
| **Role** | Full Android Home Launcher | Full Android Home Launcher + Linux/Agent Workstation | Standalone App Drawer (not a `HOME` launcher) |
| **Language & UI** | 100% Kotlin, Android Views + XML + ViewBinding | 100% Kotlin, Jetpack Compose (`compose-runtime`/`foundation`/`ui`, no Material3) + C/JNI | Dart/Flutter (`liquid_glass_widgets`) + 7 Kotlin platform bridge files |
| **Build System** | Gradle 9.7.1, AGP 9.4.1, Kotlin 2.4.20 | Gradle 9.9.3, AGP 9.5.3, Kotlin 2.5.0, Compose Multiplatform 1.13.0 | Gradle 9.3.1, AGP 9.1.0, Kotlin 2.4.0, Flutter 3.47.8 |
| **SDK Targets** | `minSdk 28`, `targetSdk 36`, `compileSdk 37` | `minSdk 29`, `targetSdk 37`, `compileSdk 37.1` | `minSdk 26`, `targetSdk`/`compileSdk` via Flutter |
| **DI / State** | Manual `AppGraph` singleton + `LauncherViewModel` (`StateFlow<LauncherUiState>`) | Manual `Runtime` service locator + Compose `mutableStateOf` / `derivedStateOf` | `DrawerStore` (`ChangeNotifier`) + `InheritedWidget` (`GlassLookScope`) |
| **Persistence** | Jetpack DataStore Preferences (`Pref.kt` + `kotlinx.serialization` JSON) + `StoreRecovery` | TOML files (`style.toml`, `layout.toml` via `SyncedFile`) + Versioned JSON (`Versioned.kt`) + `SharedPreferences` | Local JSON files (`drawer.json`, `apps.json`, `colors.json`) + `SharedPreferences` |
| **Scale** | 352 Kotlin files, 138 unit tests, 8 instrumentation tests | Multi-module (`:app`, `:owl`, CMake `cpp/`), ~100+ Kotlin files | ~20 Dart files + 7 Kotlin files |

---

## 2. Feature Comparison

| Feature | Supernova | Omalauncher | Drawer | ARGON Decision |
| :--- | :--- | :--- | :--- | :--- |
| **Home Screen & Grid** | Multi-page `ViewPager2`, configurable grid, subgrid, lock, auto-add, 16 scroll effects, previews | Multi-page `HorizontalPager`, foldable/tablet dual layout, square-aspect rows, `gaps-in`/`gaps-out` | None | **Unify**: Compose `HorizontalPager` + configurable grid, padding, lock, page manager, scroll effects, foldable awareness |
| **Dock** | Configurable dock (3–N slots, 1–5 pages, folders, custom bg/opacity/radius) | Bottom Prompt Bar + optional Recent Apps strip (`AppUsage`) | None | **Unify**: Customizable Glass Dock (optional, configurable slots/radius/blur/opacity) + optional Recent Apps strip |
| **Android Widgets** | Full `AppWidgetHost` (`SupernovaWidgetHost`), `WidgetResizeFrame`, overlap, corner radius, `CONFIRM_PIN`, host restore | None (uses custom `.owl` declarative widgets instead) | None | **Adopt Supernova pattern**: Full `AppWidgetHost` + Compose `AndroidView` wrapper + drag/resize frame + corner clipping |
| **App Drawer** | Vertical/Paged grid & List, sort modes, tabs/groups, Smart Folders, Work tab, Private Space (`API 35+`) | OWL-based `drawer.owl`, Android + Work + Clone + Linux apps, pinned shortcuts | Smart 25-category auto-classifier, bottom/left/right bar with glass lens, ICU A–Z index strip, "move icons down", "stack from bottom", color sort | **Best of all 3**: Compose App Drawer with Grid/List/Paged layouts, Auto-Categories + Custom Folders, Alphabetical/Usage/Install/Color/Recent sorting, A–Z Index Strip, Work + Android 15 Private Space, Search, Thumb-reachability mode |
| **Search** | `SearchOrchestrator` (apps, shortcuts, contacts, folders, cards, Private Space, Calculator, Web) | `AppSearch.kt` (NFD accent folding, exact/prefix/word-prefix/initials/substring/subsequence + usage boost) | Bottom-anchored search bar above keyboard | **Combine**: `AppSearch` tiered scoring + `SearchOrchestrator` multi-source fan-out (apps, shortcuts, contacts, calculator, web) + bottom-anchored search UI |
| **Folders** | Home, dock, drawer folders; window/immersive; 2x2/grid/fan previews; custom plate/shape; reorder | Home 2x2 preview folders; centered popup grid; inline rename | In-place edge-leaning Liquid Glass 2x2 folders; drag-out to extract | **Unify**: 2x2 / customizable glass folders on Home, Dock, and Drawer with drag-to-create, drag-to-reorder, and inline rename |
| **Gestures** | 13 gestures + per-icon swipes + Home button action + Accessibility/DeviceAdmin lock | Swipe-up/down + double-tap + keyboard/D-pad shortcuts + Accessibility `ScreenLock` | Pull-down to close, page swipe, bar lens drag | **Adopt & Expose**: Configurable home gestures (swipe up/down, double-tap, two-finger, pinch) + Accessibility screen lock |
| **Icon Packs & Shapes** | ADW/Nova/Go/Apex packs, 17 `IconShape`s, `IconNormalizer`, `ThemedIconPainter`, `IconGlass` | ADW/Nova `appfilter.xml`, `IconMask`, `icons.monochrome` | ADW/Nova/Smart `appfilter.xml` + Icon Pack Studio `ContentProvider`, disk icon cache + dominant color | **Combine**: ADW/Nova + Icon Pack Studio support, custom shapes, adaptive icon normalization, monochrome/Material You tinting, disk caching |
| **Theming, Blur & Glass** | `ThemeMode` (System/Light/Dark/Solar/Schedule), `ToneRamp`, `Contrast`, simulated `IconGlass` (no real blur) | 23+ Omarchy themes, TOML/JSON themes, `Frost.kt` + `pixels.c` 1/8 downscaled wallpaper blur | `liquid_glass_widgets` (iOS 27-style refraction/glass), Material You, `WallpaperCapture` + 3-pass box blur + luminance bands | **ARGON Design Language**: Compose Liquid/Frosted Glass system using API 31+ `RenderEffect` + dynamic wallpaper color extraction (`Palette` / Material You) + custom JSON themes + live preview |
| **Hidden Apps** | Full hidden apps set + search toggle | None (only Linux `.desktop` `NoDisplay`) | Hidden apps manager | **Adopt**: Full Hidden Apps manager + toggleable visibility in search |
| **Customization Studio** | `SettingsCatalogue` + live preview views | `StyleScreen` + live `style.toml` | Appearance sheet with live glass/tint sliders | **Build ARGON Customization Studio**: Dedicated multi-tab studio with **live interactive preview** + JSON theme import/export + presets |
| **Backup & Import** | Full JSON export/import + `StoreRecovery` + Nova/Lawnchair/Smart Launcher importer | Android Auto Backup only | JSON export/import + `.slbk` Smart Launcher import | **Adopt**: JSON config & theme import/export + automatic recovery backup |

---

## 3. UI Component & Dependency Comparison

- **Supernova** uses classic Android Views (`RecyclerView`, `ViewPager2`, `ConstraintLayout`, `Material` XML overlays). Its `LauncherActivity.kt` (5,683 lines) and `SettingsActivity.kt` (2,727 lines) are monolithic.
- **Omalauncher** uses pure Jetpack Compose (`foundation`, `ui`, `runtime`) without Material3, giving it crisp custom rendering, fast animations, and zero XML boilerplate. However, it bundles heavy native C/C++ subsystems (PRoot, Wayland, libghostty-vt, sherpa-onnx) that are specific to its Linux workstation niche.
- **Drawer** uses Flutter (`liquid_glass_widgets`), which cannot host Android `AppWidgetHost` natively and introduces a separate Dart/Skia/Impeller runtime (~15–20 MB overhead + SurfaceView lifecycle complexity).

**Conclusion for ARGON:**
- Build ARGON natively in **Kotlin + Jetpack Compose** (Material 3 + custom Compose Canvas/GraphicsLayer/RenderEffect glass surfaces).
- Avoid Flutter (no native `AppWidgetHost`, heavy engine overhead) and avoid Supernova's monolithic XML/ViewBinding UI.
- Avoid Omalauncher's PRoot/Wayland/Ghostty/Sherpa native binaries to keep ARGON fast, lightweight, and universal (all ABIs, small APK, low RAM on mid-range devices like Redmi 12 5G).

---

## 4. Reusable Modules & Potential Conflicts

### Reusable / Adaptable Components
1. **From Omalauncher (MIT):**
   - `AppSearch.kt` — Pure Kotlin accent-folding + 6-tier scoring algorithm (zero Android deps).
   - `IconPack.kt` — Clean `appfilter.xml` parser (`res/xml` + `assets`).
   - `AndroidApps.kt` & `AppUsage.kt` — `LauncherApps` multi-profile enumeration, pinned shortcuts, usage tracking.
   - `ScreenLock.kt` — Minimal AccessibilityService screen-lock implementation.
   - `Versioned.kt` — Fault-tolerant versioned JSON persistence.
2. **From Supernova (AGPL-3.0):**
   - `WidgetFeatures.kt`, `WidgetSizing.kt`, `WidgetHostRestore.kt` — `AppWidgetHost` lifecycle, sizing, and restore handling.
   - `IconShape.kt`, `IconNormalizer.kt`, `ThemedIconPainter.kt` — 17 icon shapes, legacy normalization, Material You monochrome auto-generation.
   - `SolarTimes.kt`, `ToneRamp.kt`, `Contrast.kt` — Sunrise/sunset auto-dark scheduling and contrast-safe tonal palette generation.
   - `Calculator.kt` — Built-in math expression evaluator for instant search results.
   - `HomeGestureDetector` / `HomeSwipeClassifier` concepts — Multi-finger & double-tap gesture classification.
3. **From Drawer (No LICENSE — Concepts & UX Inspiration Only, Reimplemented Cleanly):**
   - **No code copied verbatim** due to missing `LICENSE` file.
   - Reimplement in original Kotlin/Compose: offline 25-category app classifier, locale-aware ICU `AlphabeticIndex` A–Z scrubber, bottom-anchored search bar, "move icons down" thumb-reachability layout, "stack from bottom" grid ordering, dominant icon color sorting, and Liquid Glass visual hierarchy.

### Potential Conflicts & Resolutions
1. **UI Paradigm Conflict (Views vs Compose vs Flutter):** Resolved by standardizing ARGON on **100% Jetpack Compose** with `AndroidView` exclusively for hosting third-party `AppWidgetHostView`s.
2. **SDK / Toolchain Versions:** Supernova & Omalauncher target bleeding-edge `compileSdk 37` / `AGP 9.x` / `Gradle 9.x`. For reliable compilation on GitHub Actions `ubuntu-latest` and Android 15 (Redmi 12 5G), ARGON will use **stable Gradle 8.11.1, AGP 8.7.3, Kotlin 2.1.0, `compileSdk 35`, `targetSdk 35`, `minSdk 28`**.
3. **Blur Performance on Mid-Range Devices:** Real-time `RenderEffect.createBlurEffect` is hardware-accelerated on Android 12+ (API 31+, including Android 15 on Redmi 12 5G), whereas older devices (API 28–30) need a graceful translucent frosted fallback (`Modifier.background` with subtle alpha + gradient border) without crashing.

---

## 5. Licensing & Attribution Requirements

| Project | License | Requirement for ARGON |
| :--- | :--- | :--- |
| **Supernova Launcher** | **AGPL-3.0** | Strong copyleft. Integrating Supernova algorithms/modules requires ARGON to be licensed under **AGPL-3.0**, retaining copyright notices (`@tanujnotes`) and publishing full source code. |
| **Omalauncher** | **MIT** | Permissive; compatible with AGPL-3.0. Must include MIT copyright notice (`Copyright (c) 2026 Simon Schubert and contributors`) in `LICENSE` / `THIRD_PARTY_NOTICES.md`. |
| **Drawer** | **None (All Rights Reserved)** | **Do NOT copy code.** Only clean-room reimplementation of general UX concepts (categories, A–Z index, bottom search, glass aesthetic) is permitted. |

**ARGON License:** **GNU Affero General Public License v3.0 (AGPL-3.0)**, with a dedicated `THIRD_PARTY_NOTICES.md` crediting Supernova Launcher (AGPL-3.0) and Omalauncher (MIT).

---

## 6. ARGON Unified Architecture Plan

- **Package Name:** `com.argon.launcher`
- **Modules:** Single clean `:app` module with layered packages:
  - `com.argon.launcher.core.model` — `AppEntry`, `HomeItem` (App, Widget, Folder), `DrawerCategory`, `GestureAction`, `ArgonConfig`, `ArgonTheme` (all `@Serializable` with `kotlinx.serialization`)
  - `com.argon.launcher.core.data` — `ConfigRepository` (DataStore + JSON backup/import/export + theme presets), `AppCatalogRepository` (`LauncherApps`, Work/Private Space, usage tracking, auto-categorizer), `IconPackManager`, `WidgetHostManager`
  - `com.argon.launcher.core.search` — `ArgonSearchEngine` (Omalauncher's tiered accent-folding scorer + Calculator + shortcuts)
  - `com.argon.launcher.core.theme` — `ArgonThemeEngine` (Liquid/Frosted Glass tokens, Material You dynamic colors, presets, JSON import/export, live state)
  - `com.argon.launcher.service` — `ArgonAccessibilityService` (screen lock / recents / notifications), `ArgonNotificationListener` (notification badges)
  - `com.argon.launcher.ui.home` — Unified Home Screen (`HorizontalPager`, drag-and-drop grid, resizable `AppWidgetHostView`s, glass dock, folders, gestures, page transitions)
  - `com.argon.launcher.ui.drawer` — Advanced App Drawer (Grid/List, Categories, Custom Folders, A–Z Index Strip, Sort modes, Search, Hidden Apps, Thumb-reachability)
  - `com.argon.launcher.ui.studio` — **ARGON Customization Studio** (12 customization categories + Theme Engine + **Live Interactive Preview**)
  - `com.argon.launcher.ui.components` — `LiquidGlassSurface` (API 31+ `RenderEffect` blur + gradient rim + fallback), `ArgonIcon`, `ContextMenuSheet`
