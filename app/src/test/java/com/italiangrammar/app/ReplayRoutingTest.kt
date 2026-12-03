package com.italiangrammar.app

import com.italiangrammar.app.data.Catalog
import com.italiangrammar.app.data.Exercise
import com.italiangrammar.app.data.course.CourseCatalog
import com.italiangrammar.app.data.isTeaching
import com.italiangrammar.app.logic.CourseSrs
import com.italiangrammar.app.logic.LessonPlanner
import com.italiangrammar.app.logic.Progress
import com.italiangrammar.app.logic.ProgressState
import com.italiangrammar.app.logic.SrsItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

/** v1.3: a completed step/chapter replays its own content; "Wiederholen" is the only review entry. */
class ReplayRoutingTest {
    private val today = LocalDate.of(2026, 12, 10)
    private val u1 = CourseCatalog.unit("a1u1")!!
    private val u2 = CourseCatalog.unit("a1u2")!!
    private val grammar = Catalog.chapters[0] // articoli

    private fun learned(unitPassed: Boolean, grammarPassed: Boolean = false): ProgressState {
        val ids = u1.chapter.steps.flatMap { it.srs.values }.toSet()
        val srs = ids.mapIndexed { i, id -> id to SrsItem(id, 2, today.minusDays(1), 0) }.toMap()
        var s = ProgressState(courseSrs = srs, layout = 2)
        if (unitPassed) u1.chapter.steps.indices.forEach { s = Progress.applyStepResult(s, u1.chapter, it, true, 3) }
        else (0..2).forEach { s = Progress.applyStepResult(s, u1.chapter, it, true, 2) }
        if (grammarPassed) grammar.steps.indices.forEach { s = Progress.applyStepResult(s, grammar, it, true, 3) }
        return s
    }

    @Test fun mixOnlyOnFirstAttemptOfACourseStep() {
        assertTrue(LessonPlanner.shouldMix(true, 3, 3))   // next new course step
        assertFalse(LessonPlanner.shouldMix(true, 2, 3))  // replay of a passed course step
        assertFalse(LessonPlanner.shouldMix(true, 0, 9))  // replay of a completed unit, first step
        assertFalse(LessonPlanner.shouldMix(false, 0, 0)) // new grammar step
        assertFalse(LessonPlanner.shouldMix(false, 0, 4)) // replay of a completed grammar chapter
    }

    @Test fun replayingACompletedCourseStepShowsOnlyThatStep() {
        val s = learned(unitPassed = true)
        u1.chapter.steps.forEachIndexed { i, step ->
            val mix = LessonPlanner.shouldMix(true, i, Progress.stepsPassed(s, u1.chapter))
            assertFalse("step $i must not mix on replay", mix)
            val plan = LessonPlanner.forStep(step, s, today, mix = mix)
            assertEquals(step.exercises, plan.exercises)
            assertEquals(0, plan.reviewCount)
            assertTrue(plan.exercises.any { it is Exercise.Teach } || plan.exercises.any { !it.isTeaching })
        }
        // due items still exist – they belong only in the Wiederholen round
        assertTrue(LessonPlanner.dueCount(s, today) > 0)
        val review = LessonPlanner.forReview(s, today)
        assertTrue(review.exercises.isNotEmpty())
        assertTrue(review.exercises.none { it.isTeaching })
        assertTrue(review.reviewIds.containsAll(review.exercises.map { it.id }))
    }

    @Test fun aNewCourseStepStillMixesAboutOneThirdReview() {
        val s = learned(unitPassed = false)
        val next = 3
        assertTrue(LessonPlanner.shouldMix(true, next, Progress.stepsPassed(s, u1.chapter)))
        val step = u1.chapter.steps[next]
        val plan = LessonPlanner.forStep(step, s, today, mix = true)
        assertTrue(plan.reviewCount > 0)
        assertEquals(step.exercises, plan.exercises.filter { it.id !in plan.reviewIds })
        // first-time lesson still contains the step's own word cards
        assertEquals(step.exercises.count { it is Exercise.Teach }, plan.exercises.count { it is Exercise.Teach })
    }

    @Test fun replayingACompletedGrammarChapterShowsOnlyThatStep() {
        val s = learned(unitPassed = true, grammarPassed = true)
        assertTrue(Progress.isCompleted(s, grammar))
        grammar.steps.forEachIndexed { i, step ->
            val mix = LessonPlanner.shouldMix(false, i, Progress.stepsPassed(s, grammar))
            assertFalse(mix)
            val plan = LessonPlanner.forStep(step, s, today, mix = mix)
            assertEquals(step.exercises, plan.exercises)
            assertEquals(0, plan.reviewCount)
        }
    }

    @Test fun replayNeverLowersStarsOrPassedStepsButStillUpdatesSrs() {
        val s = learned(unitPassed = true)
        val beforePassed = s.stepsPassed["a1u1"]
        val beforeStars = s.bestStars.toMap()
        // fail every exercise of step 0 on replay
        val fail = Progress.applyStepResult(s, u1.chapter, 0, passed = false, stars = 0)
        assertEquals(beforePassed, fail.stepsPassed["a1u1"])
        beforeStars.forEach { (k, v) -> assertEquals(k, v, fail.bestStars[k]) }
        // a mistake on a known word still brings it due today
        val word = u1.chapter.steps[0].srs.values.first { it.startsWith("w:") }
        val after = CourseSrs.apply(s.courseSrs, word, correct = false, today, asReview = false)
        assertEquals(today, after.getValue(word).due)
        assertTrue(after.getValue(word).lapses >= 1)
        // a hit on replay leaves a not-yet-due card alone
        val later = s.courseSrs.getValue(word).copy(due = today.plusDays(8), box = 3, lapses = 0)
        val kept = CourseSrs.apply(mapOf(word to later), word, correct = true, today, asReview = false)
        assertEquals(later, kept.getValue(word))
    }

    @Test fun laterUnitReplayDoesNotPullInItsOwnNewWordsAsReviews() {
        var s = learned(unitPassed = true)
        u2.chapter.steps.indices.forEach { s = Progress.applyStepResult(s, u2.chapter, it, true, 2) }
        val step = u2.chapter.steps[0]
        val plan = LessonPlanner.forStep(step, s, today, mix = LessonPlanner.shouldMix(true, 0, Progress.stepsPassed(s, u2.chapter)))
        assertEquals(0, plan.reviewCount)
        assertEquals(step.exercises, plan.exercises)
    }
}
