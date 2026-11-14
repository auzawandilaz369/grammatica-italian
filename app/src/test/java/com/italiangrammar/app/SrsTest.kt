package com.italiangrammar.app

import com.italiangrammar.app.data.Tense
import com.italiangrammar.app.logic.DateClock
import com.italiangrammar.app.logic.Srs
import com.italiangrammar.app.logic.SrsCard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class SrsTest {
    private var now = LocalDate.of(2026, 11, 14)
    private val clock = DateClock { now }

    @Test fun cardIdFormatIsStable() {
        assertEquals("andare:futuro", SrsCard.idFor("andare", Tense.FUTURO))
        assertEquals("fare:passato_prossimo", SrsCard.idFor("fare", Tense.PASSATO_PROSSIMO))
        val c = SrsCard("andare:futuro", 3, LocalDate.of(2026, 12, 1))
        assertEquals("andare:futuro|3|2026-12-01", c.serialize())
        assertEquals(c, SrsCard.parse(c.serialize()))
        assertEquals("andare", c.verbId)
        assertEquals(Tense.FUTURO, c.tense)
    }

    @Test fun parseRejectsGarbage() {
        assertNull(SrsCard.parse("nonsense"))
        assertNull(SrsCard.parse("a:b|x|2026-01-01"))
        assertNull(SrsCard.parse("a:b|1|not-a-date"))
    }

    @Test fun correctAnswersWalkThroughTheIntervals() {
        var card = Srs.newCard("essere:futuro", clock.today())
        assertEquals(clock.today(), card.due)
        val expectedGaps = listOf(1L, 3, 7, 14, 30, 60, 60)
        expectedGaps.forEach { gap ->
            card = Srs.review(card, true, clock.today())
            assertEquals(clock.today().plusDays(gap), card.due)
            now = card.due
        }
        assertEquals(Srs.MAX_BOX, card.box)
    }

    @Test fun wrongAnswerResetsToBoxOneTomorrow() {
        val card = SrsCard("bere:futuro", 5, clock.today())
        val after = Srs.review(card, false, clock.today())
        assertEquals(1, after.box)
        assertEquals(clock.today().plusDays(1), after.due)
    }

    @Test fun dueFiltersByDate() {
        val today = clock.today()
        val cards = listOf(
            SrsCard("a:presente", 1, today.minusDays(2)),
            SrsCard("b:presente", 2, today),
            SrsCard("c:presente", 1, today.plusDays(1)),
        )
        assertEquals(listOf("a:presente", "b:presente"), Srs.due(cards, today).map { it.id })
        now = now.plusDays(1)
        assertEquals(3, Srs.due(cards, clock.today()).size)
    }

    @Test fun seedingNeverOverwritesExistingCards() {
        val existing = SrsCard("fare:futuro", 4, clock.today().plusDays(20))
        val out = Srs.seed(mapOf(existing.id to existing), listOf("fare:futuro", "avere:futuro"), clock.today())
        assertEquals(existing, out["fare:futuro"])
        assertEquals(1, out.getValue("avere:futuro").box)
        assertTrue(out.size == 2)
    }
}
