package com.italiangrammar.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.italiangrammar.app.data.ProgressRepository
import com.italiangrammar.app.data.course.CourseCatalog
import com.italiangrammar.app.logic.CourseMigration
import com.italiangrammar.app.logic.CourseSrs
import com.italiangrammar.app.logic.Progress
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

/**
 * v1.4 (layout 3): the unit content now follows the Spunti book. Progress of v1.1 (layout 0) and v1.2/v1.3 (layout 2)
 * installs is mapped by share of the unit and never lowered; old sentence/removed-word SRS items are dropped.
 */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CourseMigrationTest {
    private val today = LocalDate.of(2026, 12, 4)
    private val units = CourseCatalog.units
    private val u1 = units[0]
    private val u2 = units[1]

    /** A v1.3 user (layout 2): unit 1 complete (9 steps), unit 2 five of ten steps, grammar progress, XP, old SRS. */
    private fun v13() = ProgressState(
        xp = 2210, streak = 4, streakBest = 9, lastActiveDay = LocalDate.of(2026, 12, 3),
        stepsPassed = mapOf("articoli" to 3, "presente_regolare" to 2, "a1u1" to 9, "a1u2" to 5),
        bestStars = (1..9).associate { "a1u1_s$it" to if (it % 2 == 0) 2 else 3 } +
            (1..5).associate { "a1u2_s$it" to 2 } + mapOf("articoli_s1" to 3),
        manualUnlocks = setOf("riflessivi", "a1u4"), rulesSeen = setOf("articoli", "a1u1", "a1u2"),
        srs = listOf(SrsCard.parse("andare:presente|2|2026-12-05")!!).associateBy { it.id },
        courseSrs = listOf(
            SrsItem("w:a1u1:buongiorno", 4, today.plusDays(8), 0),      // word still in the course
            SrsItem("w:a1u1:il vino", 3, today.plusDays(4), 1),          // removed word
            SrsItem("e:a1u1_s7_01", 3, today.plusDays(4), 0),            // old sentence exercise id
            SrsItem("w:a1u2:piccolo", 2, today, 0),                      // word still in the course, due now
            SrsItem("w:a1u2:il ponte", 2, today, 0),                     // removed word
        ).associateBy { it.id },
        layout = 2, blitzBest = 22, comboBest = 14,
    )

    /** A v1.1 user (layout missing): unit 1 complete (6 steps), unit 2 two of six. */
    private fun v11() = v13().copy(
        stepsPassed = mapOf("articoli" to 3, "presente_regolare" to 2, "a1u1" to 6, "a1u2" to 2),
        bestStars = mapOf("articoli_s1" to 3, "a1u1_s1" to 3, "a1u1_s2" to 2, "a1u1_s3" to 3, "a1u1_s4" to 1, "a1u1_s5" to 2, "a1u1_s6" to 3, "a1u2_s1" to 2, "a1u2_s2" to 3),
        courseSrs = emptyMap(), layout = 0,
    )

    @Test fun sixUnitsAndNewStepCounts() {
        assertEquals(6, units.size)
        units.forEach { assertTrue("${it.id} ${it.chapter.steps.size}", it.chapter.steps.size >= 12) }
    }

    @Test fun completedUnitStaysCompleted() {
        listOf(v13(), v11()).forEach { s ->
            val m = CourseMigration.migrate(s, units, today)
            assertEquals(CourseMigration.LAYOUT, m.layout)
            assertEquals(u1.chapter.steps.size, m.stepsPassed["a1u1"])
            assertTrue(Progress.isCompleted(m, u1.chapter))
        }
    }

    @Test fun partialProgressKeepsAtLeastItsShareAndStaysPartial() {
        val m = CourseMigration.migrate(v13(), units, today)
        val n = u2.chapter.steps.size
        val got = m.stepsPassed.getValue("a1u2")
        assertTrue("$got of $n", got * 10 >= 5 * n)            // at least 5/10 of the unit
        assertTrue(got < n)
        assertFalse(Progress.isCompleted(m, u2.chapter))
        // units without progress get no entries (also the new unit 6)
        assertFalse("a1u3" in m.stepsPassed); assertFalse("a1u6" in m.stepsPassed)
        // v1.1: 2 of 6 steps -> at least a third
        val m11 = CourseMigration.migrate(v11(), units, today)
        assertTrue(m11.stepsPassed.getValue("a1u2") * 6 >= 2 * u2.chapter.steps.size)
    }

    @Test fun mappingNeverLowersTheShareForAnyOldState() {
        val v12 = mapOf("a1u1" to 9, "a1u2" to 10, "a1u3" to 9, "a1u4" to 9, "a1u5" to 9)
        units.filter { it.id in v12 }.forEach { u ->
            val old = v12.getValue(u.id); val n = u.chapter.steps.size
            var prev = -1
            for (p in 0..old) {
                val new = CourseMigration.mapPassed(p, old, n)
                assertTrue("${u.id} $p -> $new", new * old >= p * n)       // new share >= old share
                assertTrue(new >= prev); prev = new
                if (p == old) assertEquals(n, new)
                if (p in 1 until old) assertTrue(new in 1 until n)
                if (p == 0) assertEquals(0, new)
            }
        }
        // old v1.1 layout: 6 steps per unit
        units.take(5).forEach { u -> for (p in 0..6) assertTrue(CourseMigration.mapPassed(p, 6, u.chapter.steps.size) * 6 >= p * u.chapter.steps.size) }
    }

    @Test fun starsFollowTheirPositionAndNothingIsLowered() {
        val m = CourseMigration.migrate(v13(), units, today)
        val n = u1.chapter.steps.size
        (1..n).forEach { k -> assertTrue("step $k", (m.bestStars["a1u1_s$k"] ?: 0) >= 2) }
        assertEquals(3, m.bestStars["a1u1_s1"])
        assertEquals(3, m.bestStars["articoli_s1"])                    // grammar star keys unchanged
        // stars of a step that is not passed after the mapping stay 0 (nothing invented)
        val passed = m.stepsPassed.getValue("a1u2")
        assertEquals(0, m.bestStars["a1u2_s${passed + 1}"] ?: 0)
        (1..passed).forEach { assertEquals(2, m.bestStars["a1u2_s$it"]) }
    }

    @Test fun nothingElseChanges() {
        listOf(v13(), v11()).forEach { before ->
            val m = CourseMigration.migrate(before, units, today)
            assertEquals(before.xp, m.xp); assertEquals(before.streak, m.streak); assertEquals(before.streakBest, m.streakBest)
            assertEquals(before.lastActiveDay, m.lastActiveDay); assertEquals(before.blitzBest, m.blitzBest); assertEquals(before.comboBest, m.comboBest)
            assertEquals(before.manualUnlocks, m.manualUnlocks); assertEquals(before.rulesSeen, m.rulesSeen)
            assertEquals(before.srs, m.srs)
            assertEquals(3, m.stepsPassed["articoli"]); assertEquals(2, m.stepsPassed["presente_regolare"])
        }
    }

    @Test fun oldSrsKeepsExistingWordsAndDropsRemovedWordsAndOldSentenceItems() {
        val m = CourseMigration.migrate(v13(), units, today)
        // untouched: the word still exists (same box/due/lapses)
        assertEquals(SrsItem("w:a1u1:buongiorno", 4, today.plusDays(8), 0), m.courseSrs["w:a1u1:buongiorno"])
        assertEquals(SrsItem("w:a1u2:piccolo", 2, today, 0), m.courseSrs["w:a1u2:piccolo"])
        // gone: removed words, old positional sentence ids
        assertFalse("w:a1u1:il vino" in m.courseSrs); assertFalse("w:a1u2:il ponte" in m.courseSrs); assertFalse("e:a1u1_s7_01" in m.courseSrs)
        assertTrue(m.courseSrs.keys.all { it in CourseCatalog.itemIds })
        // everything inside the passed steps is seeded (all words of unit 1)
        assertEquals(u1.words.size, m.courseSrs.keys.count { it.startsWith("w:a1u1:") })
        val passed2 = m.stepsPassed.getValue("a1u2")
        val expected2 = u2.chapter.steps.take(passed2).flatMap { it.srs.values }.toSet()
        assertTrue(m.courseSrs.keys.containsAll(expected2))
        // no unit 3-6 items without progress
        assertTrue(m.courseSrs.keys.none { it.startsWith("w:a1u3:") || it.startsWith("w:a1u6:") })
    }

    @Test fun seededItemsAreSpreadOverSeveralDays() {
        val m = CourseMigration.migrate(v11(), units, today)
        assertTrue(m.courseSrs.size > 100)
        assertTrue(m.courseSrs.values.all { it.due.isAfter(today) })
        assertEquals(6, m.courseSrs.values.groupBy { it.due }.size)
    }

    @Test fun migrationRunsOnceAndFreshInstallsJustGetTheMarker() {
        val m = CourseMigration.migrate(v13(), units, today)
        assertEquals(m, CourseMigration.migrate(m, units, today.plusDays(5)))
        val fresh = CourseMigration.migrate(ProgressState(), units, today)
        assertEquals(ProgressState(layout = CourseMigration.LAYOUT), fresh)
    }

    @Test fun datastoreRoundTripWithTheMigrationAndExistingKeys() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = ProgressRepository(app)
        repo.wipe()
        repo.update { v13() }                                    // what the v1.3 install has on disk
        val onDisk = repo.state.first()
        assertEquals(2, onDisk.layout)
        assertEquals(9, onDisk.stepsPassed["a1u1"])
        repo.update { CourseMigration.migrate(it, units, today) }
        val after = repo.state.first()
        assertEquals(CourseMigration.LAYOUT, after.layout)
        assertTrue(Progress.isCompleted(after, u1.chapter))
        assertEquals(2210, after.xp); assertEquals(22, after.blitzBest); assertEquals(setOf("riflessivi", "a1u4"), after.manualUnlocks)
        assertEquals(setOf("articoli", "a1u1", "a1u2"), after.rulesSeen)
        assertEquals(onDisk.srs.keys, after.srs.keys)
        // a second pass is a no-op on disk
        repo.update { CourseMigration.migrate(it, units, today.plusDays(9)) }
        assertEquals(after.courseSrs, repo.state.first().courseSrs)
        assertEquals(after.stepsPassed, repo.state.first().stepsPassed)
        // answering later persists schedule changes
        val id = after.courseSrs.keys.first()
        repo.update { it.copy(courseSrs = it.courseSrs + (id to CourseSrs.review(it.courseSrs.getValue(id), false, today))) }
        assertEquals(today, repo.state.first().courseSrs.getValue(id).due)
    }
}
