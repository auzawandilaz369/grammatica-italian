package com.italiangrammar.app

import com.italiangrammar.app.data.Exercise
import com.italiangrammar.app.data.course.CourseCatalog
import com.italiangrammar.app.data.course.CourseLayout
import com.italiangrammar.app.data.course.Word
import com.italiangrammar.app.data.isTeaching
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** v1.2 lesson design: step-by-step teaching, only taught words are asked. */
class CourseLearningTest {
    private val units = CourseCatalog.units

    @Test fun chunksAreFiveToEightWords() {
        units.forEach { u ->
            u.chapter.steps.take(u.vocabSteps).forEach { st ->
                val n = st.exercises.count { it is Exercise.Teach }
                assertTrue("${st.id}: $n new words", n in 5..8)
            }
        }
        // layout rules
        assertEquals(listOf(7, 7), CourseLayout.chunkSizes(14))
        assertEquals(listOf(8, 8), CourseLayout.chunkSizes(16))
        assertEquals(listOf(6, 6, 5), CourseLayout.chunkSizes(17))
        assertEquals(listOf(3, 2), CourseLayout.roundSizes(5))
        assertEquals(listOf(4, 3), CourseLayout.roundSizes(7))
        assertEquals(listOf(4, 4), CourseLayout.roundSizes(8))
    }

    @Test fun vocabularyStepsComeFirstThenSentencesThenReading() {
        units.forEach { u ->
            val steps = u.chapter.steps
            steps.take(u.vocabSteps).forEach { assertTrue(it.title, it.title.startsWith("Wörter:")) }
            assertEquals("Lücken & Sätze", steps[u.vocabSteps].title)
            assertTrue(steps.last().title.startsWith("Lesen"))
            assertEquals(u.vocabSteps + 3, steps.size)
        }
    }

    /** Walks the course in order: a word may only be asked – or appear as an answer option – after its card was shown. */
    @Test fun introduceBeforeAsk() {
        val taughtIt = mutableSetOf<String>()
        val taughtDe = mutableSetOf<String>()
        val taughtItems = mutableSetOf<String>()
        units.forEach { u ->
            val byIt = u.words.associateBy { it.it }
            u.chapter.steps.forEach { st ->
                st.exercises.forEach { ex ->
                    when (ex) {
                        is Exercise.Teach -> {
                            val w = byIt.getValue(ex.italian)
                            taughtIt += w.it; taughtDe += w.de; taughtItems += w.itemId(u.id)
                        }
                        is Exercise.Choice -> if (st.srs[ex.id]?.startsWith("w:") == true) {
                            assertTrue("${ex.id} asks an untaught word", st.srs.getValue(ex.id) in taughtItems)
                            val itToDe = ex.prompt.startsWith("Was bedeutet")
                            ex.options.forEach { o -> assertTrue("${ex.id}: option '$o' not taught yet", o in (if (itToDe) taughtDe else taughtIt)) }
                        }
                        is Exercise.Listen -> if (st.srs[ex.id]?.startsWith("w:") == true) {
                            assertTrue("${ex.id} spoken '${ex.spoken}' not taught", ex.spoken in taughtIt)
                            ex.options.forEach { o -> assertTrue("${ex.id}: option '$o' not taught yet", o in taughtDe) }
                        }
                        is Exercise.Transform -> if (st.srs[ex.id]?.startsWith("w:") == true) {
                            assertTrue("${ex.id}: ${ex.source}", ex.source in taughtDe && ex.answers[0] in taughtIt)
                        }
                        else -> {}
                    }
                    st.srs[ex.id]?.let { id -> if (id.startsWith("w:")) assertTrue("${ex.id} tagged with untaught $id", id in taughtItems) }
                }
            }
            // all words of the unit were taught before its sentence steps start
            u.words.forEach { assertTrue("${u.id} ${it.it}", it.itemId(u.id) in taughtItems) }
        }
    }

    @Test fun eachWordIsPractisedRightAfterItsCard() {
        units.forEach { u ->
            u.chapter.steps.take(u.vocabSteps).forEach { st ->
                val ex = st.exercises
                var i = 0
                while (i < ex.size) {
                    if (ex[i] is Exercise.Teach) {
                        val block = ex.drop(i).takeWhile { it is Exercise.Teach }.map { (it as Exercise.Teach).italian }
                        val after = ex.drop(i + block.size).takeWhile { !it.isTeaching }
                        val practised = after.mapNotNull { st.srs[it.id] }.map { it.substringAfterLast(':') }.toSet()
                        block.forEach { assertTrue("${st.id}: $it practised in its own round", it in practised) }
                        i += block.size
                    } else i++
                }
            }
        }
    }

    @Test fun sentenceAndReadingStepsStartWithExplanationCards() {
        units.forEach { u ->
            val first = u.chapter.steps[u.vocabSteps]
            assertTrue("${first.id} must open with grammar notes", first.exercises.first() is Exercise.Note)
            assertTrue(u.id, first.exercises.count { it is Exercise.Note } >= 2)
            val reading = u.chapter.steps.last()
            val note = reading.exercises.first() as Exercise.Note
            assertTrue(u.id, note.italian != null && note.german != null)
            // sentence exercises come after the notes, never before
            val firstQuestion = first.exercises.indexOfFirst { !it.isTeaching }
            assertTrue(first.exercises.take(firstQuestion).all { it is Exercise.Note })
        }
        // the first step of a unit opens with the unit intro
        units.forEach { u -> assertTrue(u.id, (u.chapter.steps[0].exercises.first() as Exercise.Note).title == "Was dich erwartet") }
    }

    @Test fun srsItemIdsAreUniqueAndResolvable() {
        val all = units.flatMap { u -> u.chapter.steps.flatMap { it.srs.values } }
        assertTrue(CourseCatalog.itemIds.containsAll(all))
        val words = units.flatMap { u -> u.words.map { it.itemId(u.id) } }
        assertEquals(words.size, words.toSet().size)
        assertEquals(224, words.size)
        assertTrue(CourseCatalog.exerciseItems.size >= 100)
        // reading questions are not review items
        units.forEach { u -> u.chapter.steps.last().exercises.forEach { assertFalse(it.id, it.id in u.chapter.steps.last().srs) } }
    }

    @Test fun allA1ContentIsStillThere() {
        assertEquals(224, CourseCatalog.wordCount())
        assertEquals(listOf(46, 46, 46, 45, 41), units.map { it.words.size })
        val ex = units.flatMap { u -> u.chapter.steps.drop(u.vocabSteps).flatMap { it.exercises } }
        assertEquals(34, ex.count { it is Exercise.Gap })
        assertEquals(20, ex.count { it is Exercise.Order })
        assertEquals(30, ex.count { it is Exercise.Transform })
        assertEquals(16, ex.count { it is Exercise.Dictation })
        assertEquals(5, units.count { u -> u.chapter.steps.last().exercises.filterIsInstance<Exercise.Choice>().size in 4..5 })
        assertEquals(5, units.count { it.chapter.steps.last().exercises.count { e -> e is Exercise.Choice && e.context != null } >= 4 })
    }
}
