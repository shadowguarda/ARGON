package com.argon.launcher.core.theme

import androidx.compose.ui.graphics.Color
import com.argon.launcher.core.model.ArgonConfig
import com.argon.launcher.core.model.HomeItem
import com.argon.launcher.core.model.HomePage
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ModelsAndThemeTest {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    @Test
    fun configRoundTripPreservesHomeDockAndTheme() {
        val original = ArgonConfig(
            homeSeeded = true,
            hiddenApps = setOf("com.example.hidden#0"),
            homePages = listOf(
                HomePage(
                    id = "page_0",
                    items = listOf(
                        HomeItem.AppShortcut("a1", "com.example.app#0", 0, 0),
                        HomeItem.FolderItem("f1", "Tools", listOf("com.example.t1#0"), 1, 0)
                    )
                )
            )
        )
        val encoded = json.encodeToString(original)
        val decoded = json.decodeFromString<ArgonConfig>(encoded)
        assertEquals(original, decoded)
    }

    @Test
    fun themeJsonExportAndImportRoundTrips() {
        val preset = ArgonThemeEngine.presets.first()
        val raw = ArgonThemeEngine.exportThemeJson(preset)
        val imported = ArgonThemeEngine.importThemeJson(raw)
        assertTrue(imported.isSuccess)
        assertEquals(preset, imported.getOrThrow())
    }

    @Test
    fun parseHexColorHandlesValidAndInvalidInput() {
        val parsed = ArgonThemeEngine.parseHexColor("#38BDF8", Color.Black)
        assertEquals(Color(0xFF38BDF8), parsed)

        val fallback = ArgonThemeEngine.parseHexColor("not_a_hex", Color.Red)
        assertEquals(Color.Red, fallback)
    }
}
