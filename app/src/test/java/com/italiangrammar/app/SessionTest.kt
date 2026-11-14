package com.italiangrammar.app

import com.italiangrammar.app.logic.Session
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SessionTest {
    @Test fun wrongAnswersComeBackAndScoreCountsFirstTryOnly() {
        val s = Session(listOf("a", "b", "c", "d", "e"), { it })
        val seen = mutableListOf<String>()
        while (!s.isFinished) {
            val cur = s.current!!
            seen += cur
            s.answer(!(cur == "b" && seen.count { it == "b" } == 1))
            s.next()
        }
        assertEquals(2, seen.count { it == "b" })
        assertEquals(4, s.firstTryCorrect)
        assertEquals(0.8, s.ratio, 1e-9)
        assertTrue(s.passed)
        assertEquals(setOf("b"), s.wrongKeys)
        assertEquals(1f, s.progress)
    }

    @Test fun retriedItemIsAskedLaterNotImmediately() {
        val s = Session(listOf("a", "b", "c", "d", "e"), { it })
        s.answer(false); s.next()
        assertEquals("b", s.current)
        assertTrue(s.isRetry("a"))
    }

    @Test fun itemGivesUpAfterThreeTries() {
        val s = Session(listOf("x"), { it })
        var asked = 0
        while (!s.isFinished) { asked++; s.answer(false); s.next() }
        assertEquals(3, asked)
        assertFalse(s.passed)
        assertEquals(0, s.stars)
    }

    @Test fun comboAndXp() {
        val s = Session(listOf("a", "b", "c", "d"), { it }, baseXp = 10)
        repeat(3) { s.answer(true); s.next() }
        assertEquals(3, s.combo)
        assertEquals(31, s.xp)          // 10 + 10 + (10 + 1 combo bonus)
        s.answer(false)
        assertEquals(0, s.combo)
        assertEquals(3, s.bestCombo)
        s.next(); s.answer(true)
        assertEquals(36, s.xp)          // retry correct = half XP
    }
}
