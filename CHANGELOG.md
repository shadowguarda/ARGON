# Changelog

## [1.1.0] - 2026-12-06
### Added
- **Clock Designer (`ArgonClockWidget`):** 5 clock styles (`DIGITAL`, `MINIMAL`, `BINARY`, `ORBIT`, `ANALOG`) with live date and `BatteryManager` status.
- **Home Profiles:** Switchable named home & dock profiles (`saveCurrentAsProfile`, `switchProfile`, `deleteProfile`) in ARGON Studio.
- **QWERTY Typo-Tolerant Search:** Added QWERTY keyboard-neighbor fuzzy fallback to `ArgonSearchEngine` with unit test coverage.
- **Terminal Bridge (`TerminalBridge`):** Honest detection and direct launch of installed Android terminal apps (Termux, ConnectBot, JuiceSSH).
- **Release Assets:** Included `ci.yml` and `release.yml` workflow files on GitHub Release pages alongside Debug & Release APKs.

## [1.1.0-recovery] - 2026-12-06
### Restored
- **Supernova:** Full 16 `IconShapeType` geometries (Squircle, Pebble, Vessel, Flower, Platform, Polygons), `IconGlassMode` (`OFF`, `FROSTED`, `CLEAR`, `SMOKED`), and all 16 `PageTransitionType` scroll effects.
- **Omalauncher:** Authentic Omarchy themes (`Tokyo Night`, `Catppuccin`, `Gruvbox`, `Nord`), framed app tiles (`appTiles`), configurable tile borders (`tileBorderWidthDp`, `tileBorderHex`, `focusBorderHex`), `cornerScale`, and `gapsIn`/`gapsOut` grid spacing.
- **Drawer:** Floating Liquid Glass Category Bar with configurable `CategoryBarPosition` (`BOTTOM`, `LEFT`, `RIGHT`) and toggleable category labels.
- Added [ARGON_RECOVERY_REPORT.md](ARGON_RECOVERY_REPORT.md) with full source audit and feature matrix.

## [1.0.0] - 2026-12-06
### Added
- Initial unified release of **ARGON** (*"Your Android. Your Rules."*).
- Unified Jetpack Compose home screen with configurable grid, drag-and-drop, folders, page transitions, and Glass Dock.
- Full Android `AppWidgetHost` integration with widget picker and interactive resize controls.
- Advanced App Drawer with Grid/List/Paged layouts, 5 sort modes (including Icon Color), offline auto-categorization, custom categories/folders, A–Z index strip, thumb-reachability options, and hidden apps manager.
- `ArgonSearchEngine` with accent-folding multi-tier ranking and inline `Calculator`.
- **ARGON Customization Studio** with live interactive preview, 5 theme presets, dynamic wallpaper colors, icon pack support, 6 icon shapes, and JSON theme/config import & export.
- `ArgonAccessibilityService` for gesture-based screen lock/notifications/quick settings/recents and `ArgonNotificationListener` for live app/folder badges.
- GitHub Actions CI & Release workflows.
