package com.italiangrammar.app

import com.italiangrammar.app.data.Catalog
import com.italiangrammar.app.data.Tense
import com.italiangrammar.app.data.VerbGroup
import com.italiangrammar.app.logic.Progress
import com.italiangrammar.app.logic.ProgressState
import com.italiangrammar.app.logic.Scoring
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ProgressTest {
    private val chapters = Catalog.chapters
    private val first = chapters[0]
    private val second = chapters[1]
    private val fresh = ProgressState()

    private fun completeChapter(s: ProgressState, idx: Int): ProgressState {
        var st = s
        val ch = chapters[idx]
        ch.steps.indices.forEach { st = Progress.applyStepResult(st, ch, it, passed = true, stars = 2) }
        return st
    }

    @Test fun onlyFirstChapterIsOpenAtStart() {
        assertTrue(Progress.isUnlocked(fresh, chapters, first))
        chapters.drop(1).forEach { assertFalse(it.id, Progress.isUnlocked(fresh, chapters, it)) }
        assertTrue(Progress.isStepUnlocked(fresh, chapters, first, 0))
        assertFalse(Progress.isStepUnlocked(fresh, chapters, first, 1))
    }

    @Test fun passingStepsUnlocksNextStepThenNextChapter() {
        var s = Progress.applyStepResult(fresh, first, 0, passed = true, stars = 3)
        assertEquals(1, Progress.stepsPassed(s, first))
        assertTrue(Progress.isStepUnlocked(s, chapters, first, 1))
        assertFalse(Progress.isUnlocked(s, chapters, second))
        s = completeChapter(s, 0)
        assertTrue(Progress.isCompleted(s, first))
        assertTrue(Progress.isUnlocked(s, chapters, second))
        assertFalse(Progress.isUnlocked(s, chapters, chapters[2]))
    }

    @Test fun failedStepDoesNotAdvance() {
        val s = Progress.applyStepResult(fresh, first, 0, passed = false, stars = 0)
        assertEquals(0, Progress.stepsPassed(s, first))
        assertEquals(0, s.bestStars[first.steps[0].id])
    }

    @Test fun replayNeverReducesProgressOrStars() {
        var s = completeChapter(fresh, 0)
        s = Progress.applyStepResult(s, first, 0, passed = true, stars = 3)
        s = Progress.applyStepResult(s, first, 0, passed = false, stars = 0)
        s = Progress.applyStepResult(s, first, 0, passed = true, stars = 1)
        assertEquals(first.steps.size, Progress.stepsPassed(s, first))
        assertEquals(3, s.bestStars[first.steps[0].id])
    }

    @Test fun skippingAStepIsNotPossible() {
        val s = Progress.applyStepResult(fresh, first, 2, passed = true, stars = 3)
        assertEquals(0, Progress.stepsPassed(s, first))
    }

    @Test fun manualUnlockAndStartedChaptersStayOpen() {
        val manual = fresh.copy(manualUnlocks = setOf("futuro"))
        assertTrue(Progress.isUnlocked(manual, chapters, Catalog.get("futuro")))
        val started = fresh.copy(stepsPassed = mapOf("imperfetto" to 1))
        assertTrue(Progress.isUnlocked(started, chapters, Catalog.get("imperfetto")))
    }

    @Test fun progressFromUnknownOrOverflowingKeysIsHarmless() {
        val s = fresh.copy(stepsPassed = mapOf("articoli" to 99, "removed_chapter" to 2))
        assertEquals(first.steps.size, Progress.stepsPassed(s, first))
        assertTrue(Progress.isCompleted(s, first))
    }

    @Test fun trainerUnlocksFollowFirstStep() {
        assertTrue(Progress.unlockedTenses(fresh, chapters).isEmpty())
        assertTrue(Progress.unlockedGroups(fresh, chapters).isEmpty())
        val pr = Catalog.get("presente_regolare")
        val s = Progress.applyStepResult(fresh.copy(manualUnlocks = setOf(pr.id)), pr, 0, true, 2)
        assertEquals(listOf(Tense.PRESENTE), Progress.unlockedTenses(s, chapters))
        assertEquals(listOf(VerbGroup.ARE, VerbGroup.ERE, VerbGroup.IRE, VerbGroup.ISC), Progress.unlockedGroups(s, chapters))
        val s2 = s.copy(stepsPassed = s.stepsPassed + ("futuro" to 1) + ("passato_avere" to 1) + ("imperfetto" to 1))
        assertEquals(Tense.entries.toList(), Progress.unlockedTenses(s2, chapters))
    }

    @Test fun chapterStarsAreTheWeakestStep() {
        var s = completeChapter(fresh, 0)
        assertEquals(2, Progress.chapterStars(s, first))
        first.steps.indices.forEach { s = Progress.applyStepResult(s, first, it, true, 3) }
        assertEquals(3, Progress.chapterStars(s, first))
        assertEquals(0, Progress.chapterStars(fresh, first))
    }

    @Test fun streakCounting() {
        val d = LocalDate.of(2026, 11, 14)
        var s = Progress.registerActivity(fresh, d)
        assertEquals(1, s.streak)
        s = Progress.registerActivity(s, d)
        assertEquals(1, s.streak)
        s = Progress.registerActivity(s, d.plusDays(1))
        assertEquals(2, s.streak)
        s = Progress.registerActivity(s, d.plusDays(2))
        assertEquals(3, s.streak)
        assertEquals(3, Progress.visibleStreak(s, d.plusDays(3)))
        assertEquals(0, Progress.visibleStreak(s, d.plusDays(4)))
        s = Progress.registerActivity(s, d.plusDays(5))
        assertEquals(1, s.streak)
        assertEquals(3, s.streakBest)
    }

    @Test fun levels() {
        assertEquals(1, Progress.level(0))
        assertEquals(1, Progress.level(99))
        assertEquals(2, Progress.level(100))
        assertEquals(2, Progress.level(299))
        assertEquals(3, Progress.level(300))
        assertEquals(50 to 300, Progress.levelProgress(350))
    }

    @Test fun scoringThresholds() {
        assertEquals(0, Scoring.stars(0.69))
        assertEquals(1, Scoring.stars(0.70))
        assertEquals(2, Scoring.stars(0.85))
        assertEquals(3, Scoring.stars(0.95))
        assertEquals(3, Scoring.stars(1.0))
        assertEquals(10, Scoring.answerXp(10, 1))
        assertEquals(11, Scoring.answerXp(10, 3))
        assertEquals(15, Scoring.answerXp(10, 12))
        assertEquals(0, Scoring.lessonBonus(false, 0))
        assertEquals(35, Scoring.lessonBonus(true, 3))
    }
}
