package com.argon.launcher.core.theme

import android.app.WallpaperManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import com.argon.launcher.core.model.ArgonTheme
import com.argon.launcher.core.model.FontFamilyType
import com.argon.launcher.core.model.IconShapeType
import com.argon.launcher.core.model.ThemeMode
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

data class ArgonResolvedPalette(
    val isDark: Boolean,
    val accent: Color,
    val glassTint: Color,
    val glassBorder: Color,
    val tileBorder: Color,
    val focusBorder: Color,
    val surfaceBackground: Color,
    val backgroundGradientStart: Color,
    val backgroundGradientEnd: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

object ArgonThemeEngine {

    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    val presets: List<ArgonTheme> = listOf(
        ArgonTheme(
            id = "liquid_glass",
            name = "Liquid Glass",
            mode = ThemeMode.DARK,
            useDynamicColors = true,
            accentColorHex = "#38BDF8",
            glassTintHex = "#1A2236",
            backgroundGradientStartHex = "#0B1020",
            backgroundGradientEndHex = "#162038",
            blurRadiusDp = 22f,
            glassOpacity = 0.60f,
            surfaceCornerRadiusDp = 24f,
            iconCornerRadiusDp = 16f,
            iconShape = IconShapeType.SQUIRCLE
        ),
        ArgonTheme(
            id = "vision_air",
            name = "Vision Air",
            mode = ThemeMode.LIGHT,
            useDynamicColors = false,
            accentColorHex = "#0EA5E9",
            glassTintHex = "#F1F5F9",
            backgroundGradientStartHex = "#E2E8F0",
            backgroundGradientEndHex = "#CBD5E1",
            blurRadiusDp = 26f,
            glassOpacity = 0.68f,
            surfaceCornerRadiusDp = 28f,
            iconCornerRadiusDp = 18f,
            iconShape = IconShapeType.ROUNDED_SQUARE
        ),
        ArgonTheme(
            id = "nothing_mono",
            name = "Nothing Mono",
            mode = ThemeMode.DARK,
            useDynamicColors = false,
            accentColorHex = "#EF4444",
            glassTintHex = "#121212",
            backgroundGradientStartHex = "#050505",
            backgroundGradientEndHex = "#171717",
            blurRadiusDp = 12f,
            glassOpacity = 0.78f,
            surfaceCornerRadiusDp = 20f,
            iconCornerRadiusDp = 28f,
            iconShape = IconShapeType.CIRCLE,
            fontFamily = FontFamilyType.MONOSPACE
        ),
        ArgonTheme(
            id = "obsidian_frost",
            name = "Obsidian Frost",
            mode = ThemeMode.DARK,
            useDynamicColors = false,
            accentColorHex = "#A78BFA",
            glassTintHex = "#181426",
            backgroundGradientStartHex = "#090710",
            backgroundGradientEndHex = "#1E1633",
            blurRadiusDp = 24f,
            glassOpacity = 0.65f,
            surfaceCornerRadiusDp = 22f,
            iconCornerRadiusDp = 14f,
            iconShape = IconShapeType.SQUIRCLE
        ),
        ArgonTheme(
            id = "aurora_dusk",
            name = "Aurora Dusk",
            mode = ThemeMode.SOLAR,
            useDynamicColors = true,
            accentColorHex = "#34D399",
            glassTintHex = "#0F2422",
            backgroundGradientStartHex = "#071413",
            backgroundGradientEndHex = "#122E2B",
            blurRadiusDp = 20f,
            glassOpacity = 0.58f,
            surfaceCornerRadiusDp = 24f,
            iconCornerRadiusDp = 16f,
            iconShape = IconShapeType.TEARDROP
        ),
        // Authentic Omarchy Themes from Omalauncher
        ArgonTheme(
            id = "tokyo_night",
            name = "Tokyo Night",
            mode = ThemeMode.DARK,
            useDynamicColors = false,
            accentColorHex = "#7AA2F7",
            glassTintHex = "#1A1B26",
            tileBorderHex = "#414868",
            focusBorderHex = "#7AA2F7",
            backgroundGradientStartHex = "#13141C",
            backgroundGradientEndHex = "#24283B",
            blurRadiusDp = 16f,
            glassOpacity = 0.72f,
            surfaceCornerRadiusDp = 14f,
            iconCornerRadiusDp = 12f,
            cornerScale = 0.75f,
            iconShape = IconShapeType.ROUNDED_SQUARE,
            fontFamily = FontFamilyType.MONOSPACE
        ),
        ArgonTheme(
            id = "catppuccin",
            name = "Catppuccin",
            mode = ThemeMode.DARK,
            useDynamicColors = false,
            accentColorHex = "#89B4FA",
            glassTintHex = "#1E1E2E",
            tileBorderHex = "#585B70",
            focusBorderHex = "#89B4FA",
            backgroundGradientStartHex = "#161622",
            backgroundGradientEndHex = "#313244",
            blurRadiusDp = 18f,
            glassOpacity = 0.70f,
            surfaceCornerRadiusDp = 16f,
            iconCornerRadiusDp = 14f,
            iconShape = IconShapeType.SQUIRCLE,
            fontFamily = FontFamilyType.MONOSPACE
        ),
        ArgonTheme(
            id = "gruvbox",
            name = "Gruvbox",
            mode = ThemeMode.DARK,
            useDynamicColors = false,
            accentColorHex = "#7DAEA3",
            glassTintHex = "#282828",
            tileBorderHex = "#665C54",
            focusBorderHex = "#D8A657",
            backgroundGradientStartHex = "#1E1E1E",
            backgroundGradientEndHex = "#3C3836",
            blurRadiusDp = 14f,
            glassOpacity = 0.76f,
            surfaceCornerRadiusDp = 12f,
            iconCornerRadiusDp = 10f,
            cornerScale = 0.5f,
            iconShape = IconShapeType.ROUNDED_SQUARE,
            fontFamily = FontFamilyType.MONOSPACE
        ),
        ArgonTheme(
            id = "nord",
            name = "Nord",
            mode = ThemeMode.DARK,
            useDynamicColors = false,
            accentColorHex = "#81A1C1",
            glassTintHex = "#2E3440",
            tileBorderHex = "#4C566A",
            focusBorderHex = "#88C0D0",
            backgroundGradientStartHex = "#222730",
            backgroundGradientEndHex = "#3B4252",
            blurRadiusDp = 18f,
            glassOpacity = 0.70f,
            surfaceCornerRadiusDp = 16f,
            iconCornerRadiusDp = 14f,
            iconShape = IconShapeType.SQUIRCLE,
            fontFamily = FontFamilyType.MONOSPACE
        )
    )

    fun resolvePalette(context: Context, theme: ArgonTheme): ArgonResolvedPalette {
        val isSystemDark = (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

        val isDark = when (theme.mode) {
            ThemeMode.DARK -> true
            ThemeMode.LIGHT -> false
            ThemeMode.SYSTEM -> isSystemDark
            ThemeMode.SOLAR -> SolarTimes.isNightNow()
        }

        val dynamicAccent = if (theme.useDynamicColors) {
            extractWallpaperAccent(context)
        } else null

        val accent = dynamicAccent ?: parseHexColor(theme.accentColorHex, Color(0xFF38BDF8))
        val baseGlassTint = parseHexColor(
            theme.glassTintHex,
            if (isDark) Color(0xFF1A2236) else Color(0xFFF1F5F9)
        )
        val glassTint = if (isDark && !isColorDark(baseGlassTint)) {
            Color(0xFF161D2E)
        } else if (!isDark && isColorDark(baseGlassTint)) {
            Color(0xFFF1F5F9)
        } else {
            baseGlassTint
        }

        val gradStart = parseHexColor(
            theme.backgroundGradientStartHex,
            if (isDark) Color(0xFF0B1020) else Color(0xFFE2E8F0)
        )
        val gradEnd = parseHexColor(
            theme.backgroundGradientEndHex,
            if (isDark) Color(0xFF162038) else Color(0xFFCBD5E1)
        )

        val tileBorder = parseHexColor(theme.tileBorderHex, if (isDark) Color(0xFF414868) else Color(0xFFCBD5E1))
        val focusBorder = parseHexColor(theme.focusBorderHex, accent)

        return ArgonResolvedPalette(
            isDark = isDark,
            accent = accent,
            glassTint = glassTint.copy(alpha = theme.glassOpacity.coerceIn(0.15f, 0.95f)),
            glassBorder = if (isDark) Color.White.copy(alpha = 0.16f) else Color.White.copy(alpha = 0.55f),
            tileBorder = tileBorder,
            focusBorder = focusBorder,
            surfaceBackground = if (isDark) Color(0xFF0E1322) else Color(0xFFF8FAFC),
            backgroundGradientStart = gradStart,
            backgroundGradientEnd = gradEnd,
            textPrimary = if (isDark) Color(0xFFF8FAFC) else Color(0xFF0F172A),
            textSecondary = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
        )
    }

    fun extractWallpaperAccent(context: Context): Color? {
        return try {
            val wm = WallpaperManager.getInstance(context)
            val colors = wm.getWallpaperColors(WallpaperManager.FLAG_SYSTEM) ?: return null
            val primary = colors.primaryColor.toArgb()
            Color(primary)
        } catch (_: Exception) {
            null
        }
    }

    fun parseHexColor(hex: String, fallback: Color): Color {
        return try {
            val cleaned = hex.trim().removePrefix("#")
            val parsed = when (cleaned.length) {
                6 -> ("FF$cleaned").toLong(16)
                8 -> cleaned.toLong(16)
                else -> return fallback
            }
            Color(parsed)
        } catch (_: Exception) {
            fallback
        }
    }

    fun colorToHex(color: Color): String {
        val argb = color.toArgb()
        return String.format("#%06X", 0xFFFFFF and argb)
    }

    private fun isColorDark(color: Color): Boolean {
        val luminance = 0.299f * color.red + 0.587f * color.green + 0.114f * color.blue
        return luminance < 0.5f
    }

    fun exportThemeJson(theme: ArgonTheme): String = json.encodeToString(theme)

    fun importThemeJson(raw: String): Result<ArgonTheme> = runCatching {
        json.decodeFromString<ArgonTheme>(raw)
    }
}
