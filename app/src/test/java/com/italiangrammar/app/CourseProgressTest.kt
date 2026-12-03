package com.italiangrammar.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.italiangrammar.app.data.Catalog
import com.italiangrammar.app.data.ProgressRepository
import com.italiangrammar.app.data.course.CourseCatalog
import com.italiangrammar.app.logic.Progress
import com.italiangrammar.app.logic.ProgressState
import com.italiangrammar.app.logic.SrsCard
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CourseProgressTest {
    private val a1 = CourseCatalog.a1.chapters
    private val grammar = Catalog.chapters

    /** A v1.0 user: grammar progress, XP, streak, SRS cards, rule cards seen, a manual unlock. */
    private fun v10State() = ProgressState(
        xp = 840, streak = 5, streakBest = 9, lastActiveDay = LocalDate.of(2026, 12, 1),
        stepsPassed = mapOf("articoli" to 3, "preposizioni" to 3, "presente_regolare" to 2),
        bestStars = mapOf("articoli_s1" to 3, "articoli_s2" to 2, "articoli_s3" to 3, "preposizioni_s1" to 1),
        manualUnlocks = setOf("riflessivi"), rulesSeen = setOf("articoli", "preposizioni"),
        srs = listOf(SrsCard.parse("essere:presente|3|2026-12-05")!!).associateBy { it.id },
        blitzBest = 17, comboBest = 12,
    )

    @Test fun courseProgressNeverTouchesGrammarProgress() {
        var s = v10State()
        val before = s
        a1[0].steps.indices.forEach { s = Progress.applyStepResult(s, a1[0], it, passed = true, stars = 3) }
        assertTrue(Progress.isCompleted(s, a1[0]))
        // every grammar entry is untouched
        before.stepsPassed.forEach { (k, v) -> assertEquals(k, v, s.stepsPassed[k]) }
        before.bestStars.forEach { (k, v) -> assertEquals(k, v, s.bestStars[k]) }
        assertEquals(before.xp, s.xp); assertEquals(before.streak, s.streak)
        assertEquals(before.srs, s.srs); assertEquals(before.manualUnlocks, s.manualUnlocks)
        grammar.forEach { assertEquals(it.id, Progress.stepsPassed(before, it), Progress.stepsPassed(s, it)) }
    }

    @Test fun datastoreRoundTripKeepsV10DataAndAddsOnlyNewIds() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = ProgressRepository(app)
        repo.wipe()
        val old = v10State()
        repo.update { old }                       // what a v1.0 install already has on disk
        val loaded = repo.state.first()
        assertEquals(old.xp, loaded.xp); assertEquals(old.blitzBest, loaded.blitzBest); assertEquals(old.comboBest, loaded.comboBest)
        assertEquals(old.stepsPassed, loaded.stepsPassed); assertEquals(old.bestStars, loaded.bestStars)
        assertEquals(old.srs.keys, loaded.srs.keys); assertEquals(old.manualUnlocks, loaded.manualUnlocks)

        // v1.1: finish two course steps through the same repository
        repo.update { s ->
            var a = Progress.applyStepResult(s, a1[0], 0, true, 2)
            a = Progress.applyStepResult(a, a1[0], 1, true, 3)
            a.copy(rulesSeen = a.rulesSeen + "a1u1", xp = a.xp + 60)
        }
        val after = repo.state.first()
        old.stepsPassed.forEach { (k, v) -> assertEquals(k, v, after.stepsPassed[k]) }
        old.bestStars.forEach { (k, v) -> assertEquals(k, v, after.bestStars[k]) }
        assertEquals(setOf("articoli", "preposizioni", "a1u1"), after.rulesSeen)
        assertEquals(old.manualUnlocks, after.manualUnlocks)
        assertEquals(2, after.stepsPassed["a1u1"])
        assertEquals(2, after.bestStars["a1u1_s1"]); assertEquals(3, after.bestStars["a1u1_s2"])
        assertEquals(old.streak, after.streak); assertEquals(old.srs.keys, after.srs.keys)
        // the only new persisted entries are course ids
        val newSteps = after.stepsPassed.keys - old.stepsPassed.keys
        val newStars = after.bestStars.keys - old.bestStars.keys
        assertTrue(newSteps.all { it.startsWith("a1u") }); assertTrue(newStars.all { it.startsWith("a1u") })
    }

    @Test fun unitsUnlockInOrderAndSkippingKeepsProgress() {
        val fresh = ProgressState()
        assertTrue(Progress.isUnlocked(fresh, a1, a1[0]))
        a1.drop(1).forEach { assertFalse(it.id, Progress.isUnlocked(fresh, a1, it)) }
        var s = fresh
        a1[0].steps.indices.forEach { s = Progress.applyStepResult(s, a1[0], it, true, 1) }
        assertTrue(Progress.isUnlocked(s, a1, a1[1]))
        assertFalse(Progress.isUnlocked(s, a1, a1[2]))
        val skipped = s.copy(manualUnlocks = s.manualUnlocks + "a1u4")
        assertTrue(Progress.isUnlocked(skipped, a1, a1[3]))
        assertEquals(s.stepsPassed, skipped.stepsPassed)
    }

    @Test fun replayNeverReducesCourseProgress() {
        var s = ProgressState()
        a1[0].steps.indices.forEach { s = Progress.applyStepResult(s, a1[0], it, true, 3) }
        val replay = Progress.applyStepResult(s, a1[0], 0, passed = false, stars = 0)
        assertEquals(a1[0].steps.size, replay.stepsPassed["a1u1"])
        assertEquals(3, replay.bestStars["a1u1_s1"])
    }
}
