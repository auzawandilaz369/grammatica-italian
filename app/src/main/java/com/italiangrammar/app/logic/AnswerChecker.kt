package com.italiangrammar.app.logic

import java.text.Normalizer

enum class Verdict { CORRECT, CORRECT_ACCENT, WRONG }

data class CheckResult(val verdict: Verdict, val expected: String) {
    val isCorrect: Boolean get() = verdict != Verdict.WRONG
}

/** Tolerant comparison of typed answers. */
object AnswerChecker {
    private val apostrophes = Regex("[’‘`´]")
    private val spaces = Regex("\\s+")

    /** lower case, unified apostrophes, collapsed whitespace, no trailing punctuation, "l' amico" -> "l'amico". */
    fun normalize(input: String): String {
        var s = input.trim().lowercase()
        s = apostrophes.replace(s, "'")
        s = spaces.replace(s, " ")
        s = s.trimEnd('.', '!', '?', ',', ';', ':', ' ').trimStart('¿', '¡', ' ')
        // a typed "e'" / "puo'" style accent at word end means a grave accent
        s = Regex("([aeiou])'(?=\\s|$|[,.!?])").replace(s) { m ->
            when (m.groupValues[1]) { "a" -> "à"; "e" -> "è"; "i" -> "ì"; "o" -> "ò"; else -> "ù" }
        }
        s = s.replace(" '", "'").replace("' ", "'")
        s = s.replace("é", "è") // accept é for è (accent direction is not graded)
        return s
    }

    /** Removes all diacritics. */
    fun stripAccents(s: String): String =
        Normalizer.normalize(s, Normalizer.Form.NFD).replace(Regex("\\p{Mn}+"), "")

    /** Removes all punctuation – used for word ordering where commas don't matter. */
    fun wordsOnly(s: String): String =
        normalize(s).replace(Regex("[.,!?;:]"), "").replace(spaces, " ").trim()

    fun check(input: String, accepted: List<String>): CheckResult {
        val n = normalize(input)
        val canonical = accepted.first()
        if (n.isEmpty()) return CheckResult(Verdict.WRONG, canonical)
        accepted.firstOrNull { normalize(it) == n }?.let { return CheckResult(Verdict.CORRECT, it) }
        val stripped = stripAccents(n)
        accepted.firstOrNull { stripAccents(normalize(it)) == stripped }?.let { return CheckResult(Verdict.CORRECT_ACCENT, it) }
        return CheckResult(Verdict.WRONG, canonical)
    }

    fun checkOrder(built: List<String>, accepted: List<String>): Boolean {
        val b = wordsOnly(built.joinToString(" "))
        return accepted.any { wordsOnly(it) == b }
    }
}
