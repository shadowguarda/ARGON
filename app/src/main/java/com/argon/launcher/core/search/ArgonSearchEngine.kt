package com.argon.launcher.core.search

import java.text.Normalizer
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.round

data class SearchCandidate(
    val key: String,
    val label: String,
    val packageName: String,
    val usageCount: Int = 0
)

sealed interface SearchResultItem {
    data class AppMatch(val candidate: SearchCandidate, val score: Int) : SearchResultItem
    data class MathResult(val expression: String, val formattedResult: String) : SearchResultItem
}

/**
 * Fast, pure-Kotlin search engine combining multi-tier accent-folding app matching
 * with an inline arithmetic expression evaluator.
 */
class ArgonSearchEngine {

    private val combiningMarks = Regex("\\p{InCombiningDiacriticalMarks}+")

    fun normalize(input: String): String {
        val decomposed = Normalizer.normalize(input, Normalizer.Form.NFD)
        return combiningMarks.replace(decomposed, "").lowercase().trim()
    }

    fun searchApps(
        query: String,
        candidates: List<SearchCandidate>
    ): List<SearchResultItem.AppMatch> {
        val normQuery = normalize(query)
        if (normQuery.isEmpty()) return emptyList()

        return candidates.mapNotNull { candidate ->
            val score = scoreMatch(normQuery, candidate)
            if (score > 0) SearchResultItem.AppMatch(candidate, score) else null
        }.sortedWith(
            compareByDescending<SearchResultItem.AppMatch> { it.score }
                .thenBy { it.candidate.label.lowercase() }
        )
    }

    fun evaluateMath(query: String): SearchResultItem.MathResult? {
        val trimmed = query.trim()
        if (trimmed.length < 3) return null
        if (!trimmed.any { it in "+-*/^%" }) return null
        val value = Calculator.evaluate(trimmed) ?: return null
        val formatted = if (abs(value - round(value)) < 1e-9 && abs(value) < 1e15) {
            round(value).toLong().toString()
        } else {
            String.format("%.6f", value).trimEnd('0').trimEnd('.')
        }
        return SearchResultItem.MathResult(trimmed, formatted)
    }

    private fun scoreMatch(normQuery: String, candidate: SearchCandidate): Int {
        val normLabel = normalize(candidate.label)
        val usageBoost = candidate.usageCount.coerceAtMost(99)

        if (normLabel == normQuery) return 600 + usageBoost
        if (normLabel.startsWith(normQuery)) return 500 + usageBoost

        val words = normLabel.split(' ', '-', '_', '.').filter { it.isNotEmpty() }
        if (words.any { it.startsWith(normQuery) }) return 400 + usageBoost

        if (words.size >= normQuery.length) {
            val initials = words.joinToString("") { it.first().toString() }
            if (initials.startsWith(normQuery)) return 300 + usageBoost
        }

        if (normLabel.contains(normQuery)) return 200 + usageBoost
        if (isSubsequence(normQuery, normLabel)) return 100 + usageBoost

        val normPkg = normalize(candidate.packageName)
        if (normPkg.contains(normQuery)) return 50 + usageBoost

        if (normQuery.length >= 3 && isQwertyTypoMatch(normQuery, normLabel)) return 40 + usageBoost

        return 0
    }

    private fun isQwertyTypoMatch(needle: String, haystack: String): Boolean {
        if (needle.length > haystack.length) return false
        var ni = 0
        var hi = 0
        var typos = 0
        while (ni < needle.length && hi < haystack.length) {
            val nc = needle[ni]
            val hc = haystack[hi]
            if (nc == hc) {
                ni++
            } else if (typos == 0 && (qwertyNeighbors[nc]?.contains(hc) == true)) {
                typos++
                ni++
            }
            hi++
        }
        return ni == needle.length
    }

    private val qwertyNeighbors: Map<Char, String> = mapOf(
        'q' to "wa", 'w' to "qesa", 'e' to "wrds", 'r' to "etdf", 't' to "ryfg",
        'y' to "tugh", 'u' to "yijh", 'i' to "uokj", 'o' to "iplk", 'p' to "ol",
        'a' to "qwsz", 's' to "awedxz", 'd' to "serfcx", 'f' to "drtgvc",
        'g' to "ftyhbv", 'h' to "gyujnb", 'j' to "huikmn", 'k' to "jiolm", 'l' to "kop",
        'z' to "asx", 'x' to "zsdc", 'c' to "xdfv", 'v' to "cfgb",
        'b' to "vghn", 'n' to "bhjm", 'm' to "njk"
    )

    private fun isSubsequence(needle: String, haystack: String): Boolean {
        var ni = 0
        var hi = 0
        while (ni < needle.length && hi < haystack.length) {
            if (needle[ni] == haystack[hi]) ni++
            hi++
        }
        return ni == needle.length
    }
}

/**
 * Recursive-descent arithmetic expression evaluator for instant launcher math.
 */
object Calculator {
    fun evaluate(expression: String): Double? {
        return try {
            val parser = ExprParser(expression.replace("×", "*").replace("÷", "/"))
            val result = parser.parseExpression()
            if (parser.isAtEnd() && result.isFinite()) result else null
        } catch (_: Exception) {
            null
        }
    }

    private class ExprParser(private val input: String) {
        private var pos = 0

        fun isAtEnd(): Boolean {
            skipWhitespace()
            return pos >= input.length
        }

        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                skipWhitespace()
                when {
                    eat('+') -> x += parseTerm()
                    eat('-') -> x -= parseTerm()
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parsePower()
            while (true) {
                skipWhitespace()
                when {
                    eat('*') -> x *= parsePower()
                    eat('/') -> {
                        val d = parsePower()
                        if (d == 0.0) throw ArithmeticException("Division by zero")
                        x /= d
                    }
                    eat('%') -> {
                        val d = parsePower()
                        if (d == 0.0) throw ArithmeticException("Modulo by zero")
                        x %= d
                    }
                    else -> return x
                }
            }
        }

        private fun parsePower(): Double {
            val base = parseFactor()
            skipWhitespace()
            return if (eat('^')) base.pow(parsePower()) else base
        }

        private fun parseFactor(): Double {
            skipWhitespace()
            if (eat('+')) return parseFactor()
            if (eat('-')) return -parseFactor()
            if (eat('(')) {
                val x = parseExpression()
                if (!eat(')')) throw IllegalArgumentException("Missing ')'")
                return x
            }
            val start = pos
            while (pos < input.length && (input[pos].isDigit() || input[pos] == '.')) {
                pos++
            }
            if (start == pos) throw IllegalArgumentException("Unexpected char")
            return input.substring(start, pos).toDouble()
        }

        private fun skipWhitespace() {
            while (pos < input.length && input[pos].isWhitespace()) pos++
        }

        private fun eat(ch: Char): Boolean {
            skipWhitespace()
            if (pos < input.length && input[pos] == ch) {
                pos++
                return true
            }
            return false
        }
    }
}
