# ARGON

**Your Android. Your Rules.**

ARGON is a next-generation, open-source Android launcher built from the ground up in **Kotlin** and **Jetpack Compose**, featuring a **Liquid Glass** design language, a unified customizable home screen, an intelligent app drawer, full Android `AppWidgetHost` support, and a real-time **Customization Studio**.

---

## Key Features

### Unified Home Screen
- Multi-page workspace (`HorizontalPager`) with **5 page transition effects** (None, Depth, Zoom, Cube, Fade)
- Adjustable grid (`3–8` columns × `4–10` rows), drag-and-drop repositioning, and drop-to-create folders
- Full **Android `AppWidgetHost`** support with interactive **widget resizing**
- Customizable **Glass Dock** (slots, icon size, corner radius, opacity, optional recent apps strip)
- Multi-gesture support (swipe up/down, double-tap lock screen via Accessibility Service)

### Advanced App Drawer
- **3 Layouts:** Vertical Grid, Vertical List, and Paged Grid
- **5 Sort Modes:** Alphabetical (A–Z), Most Used, Recently Used, Install Date, and Icon Color
- **Offline Auto-Categorization** + custom user categories & custom drawer folders
- **A–Z Fast-Scroll Index Strip** & one-handed **Thumb Reachability** ("Move icons down" & "Stack from bottom")
- **Bottom-Anchored Search** with accent-folding multi-tier ranking, inline **Calculator**, and web search
- **Hidden Apps** manager, per-app renaming, and live **Notification Badges**

### ARGON Customization Studio
- **Live Interactive Preview** — see theme, icon shape, typography, blur, and dock changes instantaneously
- **5 Curated Theme Presets** (Liquid Glass, Vision Air, Nothing Mono, Obsidian Frost, Aurora Dusk)
- **Dynamic Wallpaper Colors** + custom accent swatches + Solar auto-dark mode
- **Icon Packs** (ADW / Nova compatible) & **6 Icon Shapes** (System, Circle, Squircle, Rounded Square, Teardrop, Hexagon)
- **JSON Theme & Full Config Import/Export**

---

## Architecture

ARGON is structured as a single-module, clean-layered Jetpack Compose application (`com.argon.launcher`):

```
app/src/main/java/com/argon/launcher/
├── ArgonApp.kt                 # Application entry point
├── AppGraph.kt                 # Lightweight manual dependency graph
├── MainActivity.kt             # Unified HOME/LAUNCHER activity & widget host binding
├── core/
│   ├── model/Models.kt         # @Serializable config, theme, home, dock, drawer, gesture models
│   ├── data/                   # ConfigRepository (DataStore), AppCatalogRepository, IconPackManager, WidgetHostManager
│   ├── search/                 # ArgonSearchEngine (accent-folding scorer + Calculator)
│   └── theme/                  # ArgonThemeEngine (presets, dynamic colors, JSON import/export)
├── service/                    # ArgonAccessibilityService & ArgonNotificationListener
└── ui/
    ├── components/             # LiquidGlassSurface, ArgonAppIcon, ArgonFolderIcon
    ├── home/                   # HomeScreen, HomePageGrid, HomeFolderOverlay, Widget Picker
    ├── drawer/                 # AppDrawerScreen, Category Bar, Index Strip, Context Menus
    └── studio/                 # CustomizationStudioScreen with Live Preview
```

---

## Build Instructions

### Prerequisites
- JDK 17+
- Android SDK (API 35)
- Gradle 8.11.1+

### Build & Test
```bash
# Run unit tests
gradle testDebugUnitTest

# Run Android Lint
gradle lintDebug

# Build Debug APK
gradle assembleDebug
```

The debug APK will be generated at `app/build/outputs/apk/debug/app-debug.apk`.

---

## Target & Compatibility
- **Minimum SDK:** Android 9 (API 28)
- **Target / Compile SDK:** Android 15 (API 35)
- **Tested Target:** Redmi 12 5G (Android 15), with hardware-accelerated `RenderEffect` support on Android 12+ and graceful translucent fallbacks on older versions.

---

## License & Attribution
ARGON is licensed under the **GNU Affero General Public License v3.0 (AGPL-3.0)**.
See [LICENSE](LICENSE) and [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md) for full licensing and attribution details.
