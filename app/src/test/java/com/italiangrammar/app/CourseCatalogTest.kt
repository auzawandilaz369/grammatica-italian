package com.italiangrammar.app

import com.italiangrammar.app.data.Catalog
import com.italiangrammar.app.data.Exercise
import com.italiangrammar.app.data.RuleBlock
import com.italiangrammar.app.data.course.CourseCatalog
import com.italiangrammar.app.logic.AnswerChecker
import com.italiangrammar.app.logic.Verdict
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CourseCatalogTest {
    private val units = CourseCatalog.units
    private val all = units.flatMap { u -> u.chapter.steps.flatMap { it.exercises } }

    /** Persisted ids of v1.1 – never change (see KEYS.md). */
    @Test fun unitIdsAreFrozen() {
        assertEquals(listOf("a1u1", "a1u2", "a1u3", "a1u4", "a1u5"), units.map { it.id })
    }

    @Test fun courseIdsNeverCollideWithGrammarIds() {
        val grammar = Catalog.chapters.map { it.id }.toSet()
        units.forEach { assertFalse(it.id, it.id in grammar) }
    }

    @Test fun idsAreUniqueAndWellFormed() {
        units.forEach { u ->
            u.chapter.steps.forEachIndexed { i, s ->
                assertEquals("${u.id}_s${i + 1}", s.id)
                s.exercises.forEach { assertTrue(it.id, it.id.startsWith(s.id + "_")) }
            }
        }
        assertEquals(all.size, all.map { it.id }.toSet().size)
    }

    @Test fun levelsAreOrderedA1ToC1AndOnlyA1HasUnits() {
        assertEquals(listOf("A1", "A2", "B1", "B2", "C1"), CourseCatalog.levels.map { it.code })
        assertEquals(5, CourseCatalog.a1.units.size)
        CourseCatalog.levels.drop(1).forEach { assertFalse(it.code, it.available) }
    }

    @Test fun everyUnitHasWordsStepsAndReading() {
        units.forEach { u ->
            assertTrue(u.id, u.groups.size in 2..3)
            assertTrue("${u.id} words ${u.words.size}", u.words.size >= 40)
            assertEquals(u.groups.size + 3, u.chapter.steps.size)
            assertEquals(u.groups.size, u.vocabSteps)
            val reading = u.chapter.steps.last()
            assertTrue(reading.title.startsWith("Lesen"))
            val qs = reading.exercises.filterIsInstance<Exercise.Choice>()
            assertTrue(u.id, qs.size >= 4 && qs.all { it.context != null && it.contextDe != null })
            u.chapter.steps.forEach { assertTrue(it.id, it.exercises.size >= 4) }
        }
    }

    @Test fun everyUnitUsesAllSoloExerciseTypes() {
        units.forEach { u ->
            val ex = u.chapter.steps.flatMap { it.exercises }
            assertTrue(u.id, ex.any { it is Exercise.Choice })
            assertTrue(u.id, ex.any { it is Exercise.Gap })
            assertTrue(u.id, ex.any { it is Exercise.Transform })
            assertTrue(u.id, ex.any { it is Exercise.Order })
            assertTrue(u.id, ex.any { it is Exercise.Listen })
            assertTrue(u.id, ex.any { it is Exercise.Dictation })
        }
    }

    @Test fun vocabularyIsIntroducedBeforeItIsAsked() {
        units.forEach { u ->
            val intro = u.chapter.rule.blocks.filterIsInstance<RuleBlock.Examples>().flatMap { it.items }.map { it.first }.toSet()
            u.chapter.steps.take(u.vocabSteps).forEach { s ->
                s.exercises.forEach { ex ->
                    when (ex) {
                        is Exercise.Choice -> if (ex.prompt.startsWith("Was bedeutet")) assertTrue("${ex.id} ${ex.sentence}", ex.sentence in intro)
                        is Exercise.Listen -> assertTrue("${ex.id} ${ex.spoken}", ex.spoken in intro)
                        else -> {}
                    }
                }
            }
            // every word appears in the intro card
            u.words.forEach { assertTrue(it.it, it.it in intro) }
        }
    }

    @Test fun everyWordIsAskedAtLeastOnce() {
        units.forEach { u ->
            val asked = u.chapter.steps.take(u.vocabSteps).flatMap { it.exercises }.mapNotNull {
                when (it) {
                    is Exercise.Choice -> if (it.prompt.startsWith("Was bedeutet")) it.sentence else it.answer
                    else -> null
                }
            }.toSet()
            u.words.forEach { assertTrue("${u.id}: ${it.it}", it.it in asked) }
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
                is Exercise.Listen -> {
                    assertTrue(ex.id, ex.correct in ex.options.indices)
                    assertEquals(ex.id, ex.options.size, ex.options.map { AnswerChecker.normalize(it) }.toSet().size)
                    assertTrue(ex.id, ex.spoken.isNotBlank())
                }
                is Exercise.Dictation -> {
                    assertTrue(ex.id, ex.answers.isNotEmpty())
                    ex.answers.forEach { assertEquals(ex.id, Verdict.CORRECT, AnswerChecker.check(it, ex.answers).verdict) }
                    assertEquals(ex.id, ex.spoken, ex.answers[0])
                }
                is Exercise.Gap -> {
                    assertEquals(ex.id, 1, Regex("___").findAll(ex.sentence).count())
                    ex.answers.forEach { assertEquals(ex.id, Verdict.CORRECT, AnswerChecker.check(it, ex.answers).verdict) }
                }
                is Exercise.Transform -> {
                    assertTrue(ex.id, ex.answers.isNotEmpty())
                    assertNotEquals(ex.id, AnswerChecker.normalize(ex.source), AnswerChecker.normalize(ex.answers[0]))
                }
                is Exercise.Order -> {
                    assertTrue(ex.id, ex.tiles.size >= 3)
                    val words = AnswerChecker.wordsOnly(ex.italian).split(" ").sorted()
                    ex.alternatives.forEach { assertEquals("${ex.id}: same tiles", words, AnswerChecker.wordsOnly(it).split(" ").sorted()) }
                    assertTrue(ex.id, AnswerChecker.checkOrder(ex.tiles, listOf(ex.italian)))
                }
                else -> {}
            }
        }
    }

    @Test fun grammarLinksPointToExistingChapters() {
        units.forEach { u -> assertTrue(u.id, u.grammarLinks.isNotEmpty()); u.grammarLinks.forEach { assertTrue("${u.id}->$it", Catalog.find(it) != null) } }
    }

    @Test fun noPartnerOrThirdPartyMedia() {
        val banned = Regex("partner|dialog|video|film|lied|song", RegexOption.IGNORE_CASE)
        units.forEach { u ->
            u.chapter.steps.forEach { assertFalse("${it.id} ${it.title}", banned.containsMatchIn(it.title)) }
        }
    }

    @Test fun attributionIsPresent() {
        assertEquals("Spunti, Leisawitz & Viale, Muhlenberg College, CC BY-NC-SA", CourseCatalog.ATTRIBUTION)
    }

    @Test fun contentVolume() {
        assertTrue("words ${CourseCatalog.wordCount()}", CourseCatalog.wordCount() >= 220)
        assertTrue("exercises ${all.size}", all.size >= 400)
    }

    @Test fun anyResolvesGrammarAndCourse() {
        assertEquals("articoli", Catalog.any("articoli").id)
        assertEquals("a1u3", Catalog.any("a1u3").id)
    }
}
