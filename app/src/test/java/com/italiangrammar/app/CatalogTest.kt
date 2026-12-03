package com.italiangrammar.app

import com.italiangrammar.app.data.Catalog
import com.italiangrammar.app.data.Exercise
import com.italiangrammar.app.data.VerbCatalog
import com.italiangrammar.app.logic.AnswerChecker
import com.italiangrammar.app.logic.Verdict
import com.italiangrammar.app.ui.bareToken
import com.italiangrammar.app.ui.tokens
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CatalogTest {
    private val chapters = Catalog.chapters
    private val all = chapters.flatMap { c -> c.steps.flatMap { it.exercises } }

    /** Persisted ids of v1.0 – these must never change (see KEYS.md). */
    @Test fun chapterIdsAreFrozen() {
        val frozen = listOf(
            "articoli", "preposizioni", "presente_regolare", "presente_irregolare", "riflessivi",
            "aggettivi_possessivi", "passato_avere", "passato_essere", "imperfetto", "futuro",
        )
        assertTrue(chapters.map { it.id }.containsAll(frozen))
    }

    @Test fun idsAreUniqueAndWellFormed() {
        assertEquals(chapters.size, chapters.map { it.id }.toSet().size)
        val stepIds = chapters.flatMap { c -> c.steps.mapIndexed { i, s -> assertEquals("${c.id}_s${i + 1}", s.id); s.id } }
        assertEquals(stepIds.size, stepIds.toSet().size)
        assertEquals(all.size, all.map { it.id }.toSet().size)
        chapters.forEach { c -> c.steps.forEach { s -> s.exercises.forEach { assertTrue(it.id, it.id.startsWith(s.id + "_")) } } }
    }

    @Test fun everyChapterHasRuleAndTwoToFourSteps() {
        chapters.forEach { c ->
            assertTrue(c.id, c.steps.size in 2..4)
            assertTrue(c.id, c.rule.blocks.size >= 3)
            c.steps.forEach { assertTrue(it.id, it.exercises.size >= 6) }
        }
    }

    @Test fun exercisesAreConsistent() {
        all.forEach { ex ->
            when (ex) {
                is Exercise.Choice -> {
                    assertTrue(ex.id, ex.correct in ex.options.indices)
                    assertEquals(ex.id, ex.options.size, ex.options.map { AnswerChecker.normalize(it) }.toSet().size)
                    assertTrue(ex.id, ex.options.size in 2..4)
                }
                is Exercise.Gap -> {
                    assertEquals(ex.id, 1, Regex("___").findAll(ex.sentence).count())
                    assertTrue(ex.id, ex.answers.isNotEmpty())
                    ex.answers.forEach { assertEquals(ex.id, Verdict.CORRECT, AnswerChecker.check(it, ex.answers).verdict) }
                }
                is Exercise.Transform -> {
                    assertTrue(ex.id, ex.answers.isNotEmpty())
                    assertNotEquals(ex.id, AnswerChecker.normalize(ex.source), AnswerChecker.normalize(ex.answers[0]))
                }
                is Exercise.ConjTable -> assertNotNull(ex.id, VerbCatalog.find(ex.verbId))
                is Exercise.FindError -> {
                    val hits = tokens(ex.sentence).count { bareToken(it) == bareToken(ex.wrong) }
                    assertEquals("${ex.id}: wrong word must appear exactly once", 1, hits)
                    assertNotEquals(ex.id, ex.sentence, ex.corrected)
                }
                is Exercise.Order -> {
                    assertTrue(ex.id, ex.tiles.size >= 3)
                    val words = AnswerChecker.wordsOnly(ex.italian).split(" ").sorted()
                    ex.alternatives.forEach {
                        assertEquals("${ex.id}: alternative must use the same tiles", words, AnswerChecker.wordsOnly(it).split(" ").sorted())
                    }
                    assertTrue(ex.id, AnswerChecker.checkOrder(ex.tiles, listOf(ex.italian)))
                }
                is Exercise.Listen, is Exercise.Dictation, is Exercise.Teach, is Exercise.Note -> error("${ex.id}: listening exercises belong to the course only")
            }
        }
    }

    @Test fun srsSeedsPointToExistingVerbs() {
        chapters.flatMap { it.srsSeeds }.forEach { (verbId, _) -> assertNotNull(verbId, VerbCatalog.find(verbId)) }
    }

    @Test fun contentVolume() {
        assertEquals(10, chapters.size)
        assertTrue("got ${all.size}", all.size >= 250)
    }
}
