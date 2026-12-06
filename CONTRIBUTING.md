# Contributing to ARGON

Thank you for your interest in contributing to **ARGON**!

## Development Guidelines
1. **Keep it clean and modular:** UI lives in `ui/`, state & business logic in `core/` and `LauncherViewModel`.
2. **No fake controls:** Every visible setting in ARGON Studio must be backed by a persisted field in `ArgonConfig` and wired to actual behavior.
3. **Performance first:** Avoid unnecessary recompositions, heavy background services, or blocking calls on the main thread.
4. **Test your changes:** Run `gradle testDebugUnitTest lintDebug assembleDebug` before opening a pull request.
5. **Licensing:** All contributions are licensed under **AGPL-3.0**. Do not copy code from non-open-source or incompatible repositories.
