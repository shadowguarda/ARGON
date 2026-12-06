package com.argon.launcher.core.search

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ArgonSearchEngineTest {

    private val engine = ArgonSearchEngine()

    private val sampleApps = listOf(
        SearchCandidate("cam", "Camera", "com.android.camera", usageCount = 10),
        SearchCandidate("calc", "Calculator", "com.android.calculator2", usageCount = 2),
        SearchCandidate("cafe", "Café Finder", "com.example.cafe", usageCount = 0),
        SearchCandidate("msg", "Messages", "com.google.android.apps.messaging", usageCount = 15),
        SearchCandidate("as", "Android Studio", "com.jetbrains.studio", usageCount = 1)
    )

    @Test
    fun exactAndPrefixMatchRankHighest() {
        val results = engine.searchApps("cam", sampleApps)
        assertTrue(results.isNotEmpty())
        assertEquals("cam", results.first().candidate.key)
    }

    @Test
    fun accentFoldingMatchesNormalizedQuery() {
        val results = engine.searchApps("cafe", sampleApps)
        assertTrue(results.any { it.candidate.key == "cafe" })
    }

    @Test
    fun initialsMatchMultiWordApp() {
        val results = engine.searchApps("as", sampleApps)
        assertTrue(results.any { it.candidate.key == "as" })
    }

    @Test
    fun qwertyTypoFallbackFindsCloseMatch() {
        val results = engine.searchApps("csmera", sampleApps)
        assertTrue(results.any { it.candidate.key == "cam" })
    }

    @Test
    fun calculatorEvaluatesValidExpressions() {
        val res = engine.evaluateMath("2 + 3 * 4")
        assertNotNull(res)
        assertEquals("14", res?.formattedResult)

        val power = engine.evaluateMath("(2 + 1) ^ 3")
        assertNotNull(power)
        assertEquals("27", power?.formattedResult)
    }

    @Test
    fun calculatorRejectsPlainWordsAndDivisionByZero() {
        assertNull(engine.evaluateMath("camera"))
        assertNull(engine.evaluateMath("10 / 0"))
    }
}
