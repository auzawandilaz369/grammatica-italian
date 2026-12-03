package com.italiangrammar.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.italiangrammar.app.data.Catalog
import com.italiangrammar.app.data.Keys
import com.italiangrammar.app.data.ProgressRepository
import com.italiangrammar.app.data.course.CourseCatalog
import com.italiangrammar.app.logic.CourseMigration
import com.italiangrammar.app.logic.Progress
import com.italiangrammar.app.logic.ProgressReset
import com.italiangrammar.app.logic.ProgressState
import com.italiangrammar.app.logic.SrsCard
import com.italiangrammar.app.logic.SrsItem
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
class ProgressResetTest {
    private val today = LocalDate.of(2026, 12, 4)
    private val units = CourseCatalog.units
    private val grammar = Catalog.chapters
    private val u1 = units[0]
    private val u2 = units[1]

    /** A well-used install: course + grammar + XP + streak + both SRS stores. */
    private fun full(): ProgressState {
        var s = ProgressState(
            xp = 1500, streak = 6, streakBest = 11, lastActiveDay = today,
            stepsPassed = mapOf("articoli" to 3, "preposizioni" to 2, "a1u1" to u1.chapter.steps.size, "a1u2" to 3),
            bestStars = mapOf(
                "articoli_s1" to 3, "articoli_s2" to 2, "preposizioni_s1" to 1,
                "a1u1_s1" to 3, "a1u1_s2" to 2, "a1u2_s1" to 1, "a1u2_s2" to 3, "a1u2_s3" to 2,
            ),
            manualUnlocks = setOf("riflessivi", "a1u4"),
            rulesSeen = setOf("articoli", "a1u1", "a1u2"),
            srs = listOf(SrsCard.parse("essere:presente|3|2026-12-05")!!).associateBy { it.id },
            blitzBest = 20, comboBest = 9, layout = CourseMigration.LAYOUT,
        )
        val items = (
            u1.chapter.steps.flatMap { it.srs.values } + u2.chapter.steps.take(3).flatMap { it.srs.values }
        ).toSet()
        s = s.copy(courseSrs = items.mapIndexed { i, id -> id to SrsItem(id, 2, today.plusDays(1 + i % 4L), 0) }.toMap())
        return s
    }

    @Test fun resetOneUnitLeavesTheRestUntouched() {
        val before = full()
        val a = ProgressReset.resetUnit(before, u1)
        assertEquals(0, a.stepsPassed["a1u1"])
        assertTrue(a.bestStars.filterKeys { it.startsWith("a1u1_s") }.values.all { it == 0 })
        assertFalse(a.bestStars.containsKey("a1u1_s1") && a.bestStars.getValue("a1u1_s1") != 0)
        assertEquals(0, a.bestStars["a1u1_s1"])
        assertTrue(a.courseSrs.keys.none { ProgressReset.belongsToUnit(it, "a1u1") })
        assertFalse("a1u1" in a.rulesSeen); assertFalse("a1u1" in a.manualUnlocks)
        // unit 2, grammar, XP, streak, conjugation SRS, layout
        assertEquals(3, a.stepsPassed["a1u2"]); assertEquals(3, a.bestStars["a1u2_s2"])
        assertTrue(a.courseSrs.keys.any { ProgressReset.belongsToUnit(it, "a1u2") })
        assertEquals(3, a.stepsPassed["articoli"]); assertEquals(3, a.bestStars["articoli_s1"])
        assertEquals(before.xp, a.xp); assertEquals(before.streak, a.streak); assertEquals(before.streakBest, a.streakBest)
        assertEquals(before.lastActiveDay, a.lastActiveDay); assertEquals(before.blitzBest, a.blitzBest)
        assertEquals(before.srs, a.srs); assertEquals(before.layout, a.layout)
        assertEquals(setOf("riflessivi", "a1u4"), a.manualUnlocks)
        assertEquals(setOf("articoli", "a1u2"), a.rulesSeen)
        // keys are kept (written as 0), not dropped
        assertTrue("a1u1" in a.stepsPassed); assertTrue("a1u1_s1" in a.bestStars)
    }

    @Test fun resetCourseClearsEveryUnitAndCourseSrsButNotGrammarOrXp() {
        val before = full()
        val a = ProgressReset.resetCourse(before, units)
        units.forEach { u ->
            assertEquals(u.id, 0, a.stepsPassed[u.id] ?: 0)
            assertTrue(a.bestStars.filterKeys { it.startsWith(u.id + "_s") }.values.all { it == 0 })
            assertFalse(u.id in a.rulesSeen); assertFalse(u.id in a.manualUnlocks)
        }
        assertTrue(a.courseSrs.isEmpty())
        assertEquals(3, a.stepsPassed["articoli"]); assertEquals(2, a.stepsPassed["preposizioni"])
        assertEquals(3, a.bestStars["articoli_s1"]); assertEquals(before.srs, a.srs)
        assertEquals(before.xp, a.xp); assertEquals(before.streak, a.streak)
        assertEquals(setOf("riflessivi"), a.manualUnlocks)
        assertEquals(setOf("articoli"), a.rulesSeen)
        assertEquals(before.layout, a.layout)
    }

    @Test fun resetGrammarClearsChaptersAndVerbCardsButNotTheCourse() {
        val before = full()
        val a = ProgressReset.resetGrammar(before, grammar)
        grammar.forEach { ch ->
            assertEquals(ch.id, 0, a.stepsPassed[ch.id] ?: 0)
            assertTrue(a.bestStars.filterKeys { it.startsWith(ch.id + "_s") }.values.all { it == 0 })
        }
        assertTrue(a.srs.isEmpty())
        assertFalse("articoli" in a.rulesSeen); assertFalse("riflessivi" in a.manualUnlocks)
        assertEquals(u1.chapter.steps.size, a.stepsPassed["a1u1"])
        assertEquals(3, a.stepsPassed["a1u2"])
        assertEquals(3, a.bestStars["a1u1_s1"])
        assertEquals(before.courseSrs, a.courseSrs)
        assertEquals(setOf("a1u1", "a1u2"), a.rulesSeen)
        assertEquals(setOf("a1u4"), a.manualUnlocks)
        assertEquals(before.xp, a.xp); assertEquals(before.blitzBest, a.blitzBest)
        assertEquals(before.layout, a.layout)
    }

    @Test fun resetAllClearsXpStreakAndEveryScopeButKeepsTheLayoutMarker() {
        val a = ProgressReset.resetAll(full(), units, grammar)
        assertEquals(0, a.xp); assertEquals(0, a.streak); assertEquals(0, a.streakBest)
        assertEquals(null, a.lastActiveDay); assertEquals(0, a.blitzBest); assertEquals(0, a.comboBest)
        assertTrue(a.srs.isEmpty()); assertTrue(a.courseSrs.isEmpty())
        assertTrue(a.rulesSeen.isEmpty()); assertTrue(a.manualUnlocks.isEmpty())
        assertTrue(a.stepsPassed.values.all { it == 0 })
        assertTrue(a.bestStars.values.all { it == 0 })
        assertEquals(CourseMigration.LAYOUT, a.layout)
        // keys stay present
        assertEquals(0, a.stepsPassed["a1u1"]); assertEquals(0, a.stepsPassed["articoli"])
        assertEquals(0, a.bestStars["a1u1_s1"]); assertEquals(0, a.bestStars["articoli_s1"])
    }

    @Test fun datastoreRoundTripWritesZerosAndEmptySetsNotMissingKeys() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = ProgressRepository(app)
        repo.wipe()
        repo.update { full() }
        repo.update { ProgressReset.resetAll(it, units, grammar) }
        val after = repo.state.first()
        assertEquals(0, after.xp); assertEquals(0, after.streak); assertEquals(0, after.streakBest)
        assertEquals(null, after.lastActiveDay)
        assertEquals(0, after.stepsPassed["a1u1"]); assertEquals(0, after.stepsPassed["articoli"])
        assertEquals(0, after.bestStars["a1u1_s1"]); assertEquals(0, after.bestStars["articoli_s1"])
        assertTrue(after.courseSrs.isEmpty()); assertTrue(after.srs.isEmpty())
        assertEquals(CourseMigration.LAYOUT, after.layout)

        // Re-write a v1.2 state and reset one scope, then check other keys survived a second load
        repo.wipe()
        repo.update { full() }
        val mid = repo.state.first()
        repo.update { ProgressReset.resetUnit(it, u1) }
        val one = repo.state.first()
        assertEquals(0, one.stepsPassed["a1u1"]); assertEquals(mid.stepsPassed["a1u2"], one.stepsPassed["a1u2"])
        assertEquals(mid.xp, one.xp); assertEquals(mid.srs.keys, one.srs.keys)
        assertEquals(mid.layout, one.layout)
        repo.update { ProgressReset.resetGrammar(it, grammar) }
        val g = repo.state.first()
        assertEquals(0, g.stepsPassed["articoli"]); assertEquals(0, g.stepsPassed["a1u1"]) // unit reset earlier
        assertEquals(mid.stepsPassed["a1u2"], g.stepsPassed["a1u2"])
        assertEquals(mid.xp, g.xp); assertTrue(g.srs.isEmpty())
        assertTrue(g.courseSrs.keys.any { ProgressReset.belongsToUnit(it, "a1u2") })
        repo.update { ProgressReset.resetCourse(it, units) }
        val c = repo.state.first()
        assertEquals(0, c.stepsPassed["a1u2"]); assertTrue(c.courseSrs.isEmpty())
        assertEquals(0, c.stepsPassed["articoli"]); assertEquals(mid.xp, c.xp)
    }

    @Test fun nothingResetsAutomaticallyOnAFreshOrMigratedState() {
        val fresh = CourseMigration.migrate(ProgressState(), units, today)
        assertEquals(CourseMigration.LAYOUT, fresh.layout)
        assertTrue(fresh.stepsPassed.isEmpty())
        // migration never zeros existing progress
        val kept = CourseMigration.migrate(full().copy(layout = 0, courseSrs = emptyMap()), units, today)
        assertTrue(kept.stepsPassed.getValue("a1u1") > 0)
        assertEquals(1500, kept.xp)
    }

    @Test fun idClassificationDoesNotCrossScopes() {
        assertTrue(ProgressReset.isCourseChapter("a1u1"))
        assertTrue(ProgressReset.isCourseChapter("c1u12"))
        assertFalse(ProgressReset.isCourseChapter("articoli"))
        assertTrue(ProgressReset.isCourseStep("a1u2_s7"))
        assertFalse(ProgressReset.isCourseStep("articoli_s1"))
        assertFalse(ProgressReset.isCourseStep("a1u1"))
        assertTrue(ProgressReset.belongsToUnit("w:a1u1:ciao", "a1u1"))
        assertTrue(ProgressReset.belongsToUnit("e:a1u1_s7_03", "a1u1"))
        assertFalse(ProgressReset.belongsToUnit("w:a1u2:la piazza", "a1u1"))
    }
}
