package com.italiangrammar.app

import com.italiangrammar.app.logic.AnswerChecker
import com.italiangrammar.app.logic.Verdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AnswerCheckerTest {
    private fun v(input: String, vararg accepted: String) = AnswerChecker.check(input, accepted.toList()).verdict

    @Test fun ignoresCaseWhitespaceAndPunctuation() {
        assertEquals(Verdict.CORRECT, v("  Ho   Mangiato una mela. ", "Ho mangiato una mela."))
        assertEquals(Verdict.CORRECT, v("ho mangiato una mela", "Ho mangiato una mela."))
        assertEquals(Verdict.CORRECT, v("Capisci l'italiano?", "Capisci l'italiano?"))
    }

    @Test fun unifiesApostrophes() {
        assertEquals(Verdict.CORRECT, v("l’", "l'"))
        assertEquals(Verdict.CORRECT, v("dall´", "dall'"))
        assertEquals(Verdict.CORRECT, v("l' amico", "l'amico"))
        assertEquals(Verdict.CORRECT, v("un' amica", "un'amica"))
    }

    @Test fun missingAccentIsAcceptedWithNote() {
        assertEquals(Verdict.CORRECT_ACCENT, v("puo", "può"))
        assertEquals(Verdict.CORRECT_ACCENT, v("partiro", "partirò"))
        assertEquals(Verdict.CORRECT_ACCENT, v("e andata", "è andata"))
    }

    @Test fun apostropheAccentNotationCounts() {
        assertEquals(Verdict.CORRECT, v("puo'", "può"))
        assertEquals(Verdict.CORRECT, v("e' andata", "è andata"))
        assertEquals(Verdict.CORRECT, v("perché", "perchè"))
    }

    @Test fun wrongAnswers() {
        assertEquals(Verdict.WRONG, v("", "sono"))
        assertEquals(Verdict.WRONG, v("   ", "sono"))
        assertEquals(Verdict.WRONG, v("ho andato", "sono andato"))
        assertEquals(Verdict.WRONG, v("parlano", "parlate"))
    }

    @Test fun anyAcceptedVariantMatchesAndExpectedIsReported() {
        val r = AnswerChecker.check("sono uscita", listOf("sono uscito", "sono uscita"))
        assertTrue(r.isCorrect)
        assertEquals("sono uscita", r.expected)
        assertEquals("sono uscito", AnswerChecker.check("x", listOf("sono uscito", "sono uscita")).expected)
    }

    @Test fun orderComparisonIgnoresPunctuation() {
        val accepted = listOf("Pioveva quando sono uscito di casa.", "Quando sono uscito di casa pioveva.")
        assertTrue(AnswerChecker.checkOrder("Quando sono uscito di casa. pioveva".split(" "), accepted))
        assertTrue(AnswerChecker.checkOrder("Pioveva quando sono uscito di casa.".split(" "), accepted))
        assertFalse(AnswerChecker.checkOrder("Pioveva sono quando uscito di casa.".split(" "), accepted))
    }
}
