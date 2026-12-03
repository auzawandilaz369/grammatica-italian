package com.italiangrammar.app

import android.app.Application
import androidx.test.core.app.ApplicationProvider
import com.italiangrammar.app.data.ProgressRepository
import com.italiangrammar.app.data.course.CourseCatalog
import com.italiangrammar.app.data.course.CourseLayout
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

/** v1.1 -> v1.2: same content stays passed, progress never drops, SRS is seeded, grammar progress is untouched. */
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class CourseMigrationTest {
    private val today = LocalDate.of(2026, 12, 4)
    private val units = CourseCatalog.units
    private val u1 = units[0]

    /** A real v1.1 user: unit 1 complete, unit 2 two of six steps, grammar progress, XP, old SRS cards, etc. */
    private fun v11() = ProgressState(
        xp = 1310, streak = 3, streakBest = 8, lastActiveDay = LocalDate.of(2026, 12, 3),
        stepsPassed = mapOf("articoli" to 3, "presente_regolare" to 2, "a1u1" to 6, "a1u2" to 2),
        bestStars = mapOf(
            "articoli_s1" to 3, "a1u1_s1" to 3, "a1u1_s2" to 2, "a1u1_s3" to 3, "a1u1_s4" to 1, "a1u1_s5" to 2, "a1u1_s6" to 3,
            "a1u2_s1" to 2, "a1u2_s2" to 3,
        ),
        manualUnlocks = setOf("riflessivi", "a1u4"), rulesSeen = setOf("articoli", "a1u1", "a1u2"),
        srs = listOf(SrsCard.parse("andare:presente|2|2026-12-05")!!).associateBy { it.id },
        blitzBest = 22, comboBest = 14,
    )

    @Test fun unitLayoutMatchesTheOldContent() {
        // every unit still has v1.1's three sentence steps behind its (now chunked) vocabulary steps
        units.forEach { u -> assertEquals(CourseLayout.vocabStepCount(u.groups) + 3, u.chapter.steps.size) }
        assertEquals(9, u1.chapter.steps.size)      // 14+16+16 words -> 2+2+2 chunk steps + 3
    }

    @Test fun completedUnitStaysCompletedAndPartialProgressMapsToTheSameContent() {
        val m = CourseMigration.migrate(v11(), units, today)
        assertEquals(CourseMigration.LAYOUT, m.layout)
        assertEquals(u1.chapter.steps.size, m.stepsPassed["a1u1"])
        assertTrue(Progress.isCompleted(m, u1.chapter))
        // v1.1 unit 2: two of its three word groups' first two steps = groups 1+2 -> all their chunks passed
        val u2 = units[1]
        val c = u2.groups.map { CourseLayout.chunkSizes(it.words.size).size }
        assertEquals(c[0] + c[1], m.stepsPassed["a1u2"])
        assertFalse(Progress.isCompleted(m, u2.chapter))
        // untouched units get no entries
        assertFalse("a1u3" in m.stepsPassed); assertFalse("a1u5" in m.stepsPassed)
    }

    @Test fun everyOldProgressStateMapsToAtLeastTheSameShareAndNeverToLess() {
        units.forEach { u ->
            val g = u.groups.size
            var prevNew = -1
            for (old in 0..g + 3) {
                val s = ProgressState(stepsPassed = if (old == 0) emptyMap() else mapOf(u.id to old))
                val m = CourseMigration.migrate(s, units, today)
                val new = m.stepsPassed[u.id] ?: 0
                assertTrue("${u.id} $old -> $new", new >= old)
                assertTrue("monotone", new >= prevNew); prevNew = new
                if (old == g + 3) assertEquals(u.chapter.steps.size, new)
                if (old in 1..g + 2) assertTrue("${u.id}: partial stays partial", new < u.chapter.steps.size)
            }
        }
    }

    @Test fun oldStarsFollowTheirContent() {
        val m = CourseMigration.migrate(v11(), units, today)
        val c = u1.groups.map { CourseLayout.chunkSizes(it.words.size).size }       // 2,2,2
        // group 1 (3 stars) -> new steps 1-2, group 2 (2 stars) -> 3-4, group 3 (3 stars) -> 5-6
        listOf(1, 2).forEach { assertEquals(3, m.bestStars["a1u1_s$it"]) }
        listOf(3, 4).forEach { assertEquals(2, m.bestStars["a1u1_s$it"]) }
        listOf(5, 6).forEach { assertEquals(3, m.bestStars["a1u1_s$it"]) }
        // old step 4 ("Lücken & Sätze", 1 star) is now step 7, old 5 -> 8, old 6 -> 9
        assertEquals(1, m.bestStars["a1u1_s${c.sum() + 1}"]); assertEquals(2, m.bestStars["a1u1_s${c.sum() + 2}"]); assertEquals(3, m.bestStars["a1u1_s${c.sum() + 3}"])
        assertEquals(3, m.bestStars["articoli_s1"])       // grammar star keys unchanged
    }

    @Test fun nothingElseChanges() {
        val before = v11()
        val m = CourseMigration.migrate(before, units, today)
        assertEquals(before.xp, m.xp); assertEquals(before.streak, m.streak); assertEquals(before.streakBest, m.streakBest)
        assertEquals(before.lastActiveDay, m.lastActiveDay); assertEquals(before.blitzBest, m.blitzBest); assertEquals(before.comboBest, m.comboBest)
        assertEquals(before.manualUnlocks, m.manualUnlocks); assertEquals(before.rulesSeen, m.rulesSeen)
        assertEquals(before.srs, m.srs)
        assertEquals(3, m.stepsPassed["articoli"]); assertEquals(2, m.stepsPassed["presente_regolare"])
    }

    @Test fun passedContentIsSeededIntoSpacedRepetitionAndNothingElse() {
        val m = CourseMigration.migrate(v11(), units, today)
        val expectedUnit1 = u1.chapter.steps.flatMap { it.srs.values }.toSet()
        val u2 = units[1]
        val c = u2.groups.map { CourseLayout.chunkSizes(it.words.size).size }
        val expectedUnit2 = u2.chapter.steps.take(c[0] + c[1]).flatMap { it.srs.values }.toSet()
        assertEquals(expectedUnit1 + expectedUnit2, m.courseSrs.keys)
        assertTrue(m.courseSrs.keys.all { it in CourseCatalog.itemIds })
        // all 46 words of unit 1 are in there
        assertEquals(46, m.courseSrs.keys.count { it.startsWith("w:a1u1:") })
        // nothing is due right now, and the first reviews are spread over several days
        assertTrue(m.courseSrs.values.all { it.due.isAfter(today) })
        val perDay = m.courseSrs.values.groupBy { it.due }.mapValues { it.value.size }
        assertEquals(6, perDay.size)
        assertTrue(perDay.values.max() <= m.courseSrs.size / 6 + 1)
        // good stars -> higher box
        assertEquals(3, m.courseSrs.getValue(u1.chapter.steps[0].srs.values.first()).box)    // 3 stars
        assertEquals(3, m.courseSrs.getValue(u1.chapter.steps[2].srs.values.first()).box)    // 2 stars
        assertEquals(2, m.courseSrs.getValue(u1.chapter.steps[6].srs.values.first()).box)    // 1 star ("Lücken & Sätze")
    }

    @Test fun migrationRunsOnceAndFreshInstallsJustGetTheMarker() {
        val m = CourseMigration.migrate(v11(), units, today)
        assertEquals(m, CourseMigration.migrate(m, units, today.plusDays(5)))
        val fresh = CourseMigration.migrate(ProgressState(), units, today)
        assertEquals(ProgressState(layout = CourseMigration.LAYOUT), fresh)
        // existing SRS entries (e.g. written by a newer build) are never overwritten
        val id = u1.words[0].itemId("a1u1")
        val keep = SrsItem(id, 5, today.plusDays(20), 0)
        val s = CourseMigration.migrate(v11().copy(courseSrs = mapOf(id to keep)), units, today)
        assertEquals(keep, s.courseSrs[id])
    }

    @Test fun datastoreRoundTripWithTheMigrationAndNewKeys() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val repo = ProgressRepository(app)
        repo.wipe()
        repo.update { v11() }                                   // what the v1.1 install has on disk
        val onDisk = repo.state.first()
        assertEquals(0, onDisk.layout)                          // not migrated yet
        assertTrue(onDisk.courseSrs.isEmpty())
        assertEquals(6, onDisk.stepsPassed["a1u1"])
        repo.update { CourseMigration.migrate(it, units, today) }
        val after = repo.state.first()
        assertEquals(CourseMigration.LAYOUT, after.layout)
        assertTrue(Progress.isCompleted(after, u1.chapter))
        assertEquals(1310, after.xp); assertEquals(22, after.blitzBest); assertEquals(setOf("riflessivi", "a1u4"), after.manualUnlocks)
        assertEquals(setOf("articoli", "a1u1", "a1u2"), after.rulesSeen)
        assertEquals(onDisk.srs.keys, after.srs.keys)
        assertTrue(after.courseSrs.size > 100)
        // answering later persists schedule changes
        val id = after.courseSrs.keys.first()
        repo.update { it.copy(courseSrs = it.courseSrs + (id to CourseSrs.review(it.courseSrs.getValue(id), false, today))) }
        val again = repo.state.first()
        assertEquals(today, again.courseSrs.getValue(id).due); assertEquals(1, again.courseSrs.getValue(id).lapses)
        // a second migration pass is a no-op on disk
        repo.update { CourseMigration.migrate(it, units, today.plusDays(9)) }
        assertEquals(again.courseSrs, repo.state.first().courseSrs)
        assertEquals(again.stepsPassed, repo.state.first().stepsPassed)
    }
}
