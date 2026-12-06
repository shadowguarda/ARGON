# ARGON Recovery Report — Source Audit & Restoration Plan

**Date:** 2026-12-06  
**Recovery Point:** `main` (`v1.0.0`, commit `e16488a`)  
**Recovery Branch:** `recovery/restore-original-vision`

---

## 1. Executive Summary: What Went Wrong

In the initial ARGON implementation (`v1.0.0`), instead of preserving and adapting the distinctive UI implementations, visual identity, and rich feature modules from **Supernova**, **Omalauncher**, and **Drawer**, the codebase was written largely from scratch using **generic Material 3 components** (`ModalBottomSheet`, `AlertDialog`, `Slider`, `Switch`, `OutlinedButton`, `DropdownMenu`).

As a result:
1. **Lost Visual Identity:**
   - **Omalauncher's** signature aesthetic — crisp `ThemePalette` (`background`, `surface`, `foreground`, `muted`, `accent`, `border`, `glass`), **framed app tiles vs. bare icons** (`home.app-tiles`), configurable **tile borders & focus borders** (`borderWidth`, `tileBorder`, `focusBorder`), `cornerScale` (`0.0` square to `2.0` pill), `gaps-in`/`gaps-out` spacing, **1/8-scale 3-pass box-blur `Frost`**, and **23+ Omarchy themes** — was replaced with generic rounded Material 3 cards.
   - **Supernova's** signature icon & surface craft — **17 `IconShape`s** (including `PEBBLE`, `VESSEL`, `FLOWER`, `PLATFORM`, `PENTAGON`, `OCTAGON`, `SQUIRCLE` with `SQUIRCLE_HANDLE = 0.92f`), **`IconGlass`** (`OFF`, `FROSTED`, `CLEAR`, `SMOKED` with tint, haze, sheen, glow, lit rim, and fine grain), **16 `ScrollEffect` page transitions**, and **per-surface `StyleConfig`** — was reduced to 6 basic shapes and 5 basic transitions.
   - **Drawer's** signature **floating Liquid Glass Category Bar** (positionable at Bottom / Left / Right with an interactive sliding lens, optional labels, and side-rail pull-out index strip) and **bottom-anchored search** were replaced with a generic `LazyRow` of Material chips and a plain top header.
2. **Discarded & Simplified Features:**
   - **Home Screen:** Lost Omalauncher's framed app tiles, `gaps-in`/`gaps-out`, tile border customization, and Supernova's 16 page scroll effects (`ACCORDION`, `FLIP`, `CARD_STACK`, `TABLET`, `REVOLVING_DOOR`, `FLIP_VERTICAL`, `IN_AND_OUT`, `GLASS`, `WIPE`, `ZOOM_FADE`, `THROW`).
   - **App Drawer:** Lost Drawer's **bottom/left/right floating category bar with active glass lens**, **25 built-in categories**, and **customizable bar position**.
   - **Search:** Lost Supernova's **pinned/dynamic app shortcuts** search (`LauncherApps.getShortcuts`) and Omalauncher's **Prompt Bar** inline keyboard-ready experience.
   - **Theming & Glass:** Lost **Omalauncher's 23+ Omarchy themes** (e.g., Tokyo Night, Catppuccin, Gruvbox, Nord, Rose Pine, Dracula, Kanagawa, Everforest) and **Supernova's `IconGlass` (`FROSTED`, `CLEAR`, `SMOKED`)** layered icon panes.
   - **Settings / Studio:** Replaced Omalauncher's clean `StyleScreen` / Supernova's `SettingsCatalogue` with generic Material 3 `Slider` + `Switch` cards.
3. **Unnecessary Architectural Changes:**
   - Replaced custom `ThemePalette` + `LauncherStyle` tokens with Material 3 `darkColorScheme`/`lightColorScheme` defaults inside `ModalBottomSheet` and `AlertDialog`.

---

## 2. Feature Matrix

| Original Feature | Source Project | Current ARGON Implementation | Status | Required Restoration |
| :--- | :--- | :--- | :--- | :--- |
| **17 `IconShape`s (`SQUIRCLE`, `PEBBLE`, `VESSEL`, `FLOWER`, `PLATFORM`, etc.)** | Supernova (`IconShape.kt`) | Reduced to 6 basic shapes (`SYSTEM`, `CIRCLE`, `SQUIRCLE`, `ROUNDED_SQUARE`, `TEARDROP`, `HEXAGON`) | **Simplified** | Port Supernova's full `IconShape` geometry (`Path` -> Compose `GenericShape`) |
| **`IconGlass` (`OFF`, `FROSTED`, `CLEAR`, `SMOKED`)** | Supernova (`IconGlass.kt`) | Not implemented | **Removed** | Implement Supernova's `IconGlass` (tint, haze, top sheen, bottom glow, lit rim, fine grain) on app icons |
| **16 Page `ScrollEffect`s** | Supernova (`PageTransformers.kt`) | Only 5 (`NONE`, `DEPTH`, `ZOOM`, `CUBE`, `FADE`) | **Simplified** | Restore all 16 transitions (`SIMPLE`, `ACCORDION`, `FLIP`, `CARD_STACK`, `TABLET`, `REVOLVING_DOOR`, `FLIP_VERTICAL`, `IN_AND_OUT`, `GLASS`, `WIPE`, `ZOOM_FADE`, `THROW`, etc.) in `HomePageGrid` |
| **Framed App Tiles vs. Bare Icons + Tile Borders + `gaps-in`/`gaps-out` + `cornerScale`** | Omalauncher (`Theme.kt`, `HomeGrid.kt`, `ShortcutTile.kt`) | Bare icons only; no tile borders or `gaps-in`/`gaps-out` | **Removed** | Restore Omalauncher's `appTiles` toggle, `tileBorder`, `focusBorder`, `tileBorderWidth`, `cornerScale`, and `gapsIn`/`gapsOut` |
| **23+ Omarchy Themes (`Tokyo Night`, `Catppuccin`, `Gruvbox`, `Nord`, etc.)** | Omalauncher (`assets/themes/*.toml`) | 5 generic presets | **Replaced** | Bundle and parse Omalauncher's curated `ThemePalette` themes into `ArgonThemeEngine` |
| **Software 3-Pass Box Blur (`Frost`)** | Omalauncher (`Frost.kt`) | `RenderEffect` stub (didn't blur wallpaper behind tiles) | **Broken / Stub** | Implement real 3-pass box blur / frost backdrop rendering for tiles & surfaces |
| **Floating Category Bar (Bottom / Left / Right) + Sliding Glass Lens** | Drawer (`side_bar.dart`, `drawer_page.dart`) | Generic `LazyRow` of Material chips at top | **Replaced** | Build ARGON's floating Liquid Glass Category Bar with configurable `BarPosition` (`BOTTOM`, `LEFT`, `RIGHT`) and animated active lens |
| **25 Built-in App Categories** | Drawer (`categories.dart`) | 11 categories | **Simplified** | Restore full category taxonomy + offline classifier |
| **Android `AppWidgetHost` + Resize** | Supernova (`SupernovaWidgetHost`) | Implemented in `WidgetHostManager.kt` + `HomeScreen.kt` | **Working** | Keep intact; enhance visual frame with Omalauncher/ARGON tile border & corner scale |
| **Multi-tier Accent-Folding Search + `Calculator`** | Omalauncher (`AppSearch.kt`) + Supernova (`Calculator.kt`) | Implemented in `ArgonSearchEngine.kt` | **Working** | Keep intact; add app shortcut search (`LauncherApps.getShortcuts`) |
| **2×2 Preview Folders + Glass Popup** | Omalauncher (`Folders.kt`) + Drawer (`folder_view.dart`) | Implemented in `ArgonIcon.kt` + `HomeScreen.kt` | **Working** | Enhance styling with `LauncherStyle` / `IconGlass` / `cornerScale` |
| **Accessibility Screen Lock & Notification Badges** | Omalauncher (`ScreenLock.kt`) + Supernova (`SupernovaNotificationListener`) | Implemented in `service/` | **Working** | Keep intact |
| **Customization Studio & Live Preview** | Supernova (`SettingsCatalogue`) + Omalauncher (`StyleScreen`) | Generic Material 3 `Slider`/`Switch` sheets | **Replaced** | Restyle Studio with custom `ThemePalette` glass surfaces (removing generic Material 3 look) and wire all restored controls |

---

## 3. Controlled Integration Strategy

1. **Create recovery branch** `recovery/restore-original-vision` from `main` (`v1.0.0`).
2. **Incremental, Reversible Commits** (testing & verifying on GitHub Actions CI after each stage):
   - **Step 1:** Restore **Supernova's 17 `IconShape`s** + **`IconGlass` (`OFF`, `FROSTED`, `CLEAR`, `SMOKED`)** + **16 `ScrollEffect`s**.
   - **Step 2:** Restore **Omalauncher's `ThemePalette` + 15+ Omarchy Themes**, **Framed App Tiles vs. Bare Icons**, **Tile Borders**, **`cornerScale`**, **`gapsIn`/`gapsOut`**, and **3-pass Box Blur (`FrostBlur`)**.
   - **Step 3:** Restore **Drawer's Floating Category Bar (`BOTTOM` / `LEFT` / `RIGHT`) with animated Glass Lens** and **25-category offline classifier**.
   - **Step 4:** Restyle **ARGON Customization Studio** & **Context Menus** to match ARGON's unified **Omarchy + Liquid Glass + Supernova** visual identity (replacing generic Material 3 widgets with custom-styled glass/border components) and wire every restored feature.
   - **Step 5:** Run full CI (`testDebugUnitTest`, `lintDebug`, `assembleDebug`), merge/update `main`, and verify zero regressions.
