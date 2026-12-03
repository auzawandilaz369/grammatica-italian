package com.italiangrammar.app.logic

import com.italiangrammar.app.data.course.CourseUnit
import java.time.LocalDate

/**
 * One-time progress migration of the course layout (runs once per layout bump; marker = DataStore key `course_layout`).
 *
 * * layout missing/0/1 = v1.1 (6 steps per unit)  -> [LAYOUT]
 * * layout 2          = v1.2/v1.3 (9-10 steps per unit, chunked vocabulary) -> [LAYOUT]
 * * layout 3          = v1.4: unit content follows the Spunti textbook (Unità 1–6), step counts changed again.
 *
 * `steps_passed_<unit>` and `best_stars_<unit>_s<k>` are mapped by SHARE of the unit: a completed unit stays completed,
 * a partly finished unit keeps at least the same share (rounded up, but never to "completed"), stars follow the
 * position, progress is never lowered. Spaced-repetition entries: word items that still exist in the unit stay as they are,
 * word items of removed words and all old sentence items (`e:<exerciseId>` – ids are positional and now point to other
 * exercises) are dropped; everything inside the steps that count as passed is seeded again (staggered over the next days).
 * Nothing else (grammar chapters, XP, streak, unlocks …) is touched; no key is renamed or removed.
 */
object CourseMigration {
    const val LAYOUT = 3

    /** Step counts of the old layouts (frozen). Unit a1u6 is new in layout 3. */
    private val V11_STEPS = 6
    private val V12_STEPS = mapOf("a1u1" to 9, "a1u2" to 10, "a1u3" to 9, "a1u4" to 9, "a1u5" to 9)

    fun oldStepCount(unitId: String, layout: Int): Int? = if (layout >= 2) V12_STEPS[unitId] else if (unitId in V12_STEPS) V11_STEPS else null

    /** Number of new steps that cover at least the share [passed]/[old] of the unit. */
    fun mapPassed(passed: Int, old: Int, new: Int): Int = when {
        passed <= 0 -> 0
        passed >= old -> new
        else -> minOf(new - 1, (passed * new + old - 1) / old)
    }

    fun migrate(s: ProgressState, units: List<CourseUnit>, today: LocalDate): ProgressState {
        if (s.layout >= LAYOUT) return s
        var steps = s.stepsPassed
        var stars = s.bestStars
        val validWords = units.flatMap { u -> u.words.map { it.itemId(u.id) } }.toSet()
        var srs = s.courseSrs.filterKeys { it in validWords }
        var index = 0
        units.forEach { u ->
            val old = oldStepCount(u.id, s.layout) ?: return@forEach
            val oldPassed = s.stepsPassed[u.id] ?: 0
            val oldStars = (1..old).map { s.bestStars["${u.id}_s$it"] ?: 0 }
            if (oldPassed <= 0 && oldStars.none { it > 0 }) return@forEach
            val n = u.chapter.steps.size
            val newPassed = mapPassed(oldPassed, old, n)
            val size = maxOf(n, old)
            val newStars = IntArray(size + 1)
            for (k in 1..n) {
                var j = minOf(old, maxOf(1, (k * old + n - 1) / n))
                if (k <= newPassed && oldPassed > 0) j = minOf(j, oldPassed)     // passed steps take the stars of passed content
                newStars[k] = oldStars[j - 1]
            }
            for (k in 1..size) stars = stars + ("${u.id}_s$k" to newStars[k])
            steps = steps + (u.id to newPassed)
            for (k in 1..newPassed) {
                u.chapter.steps[k - 1].srs.values.distinct().forEach { id ->
                    if (id !in srs) srs = srs + (id to CourseSrs.seedLegacy(id, newStars[k], index++, today))
                }
            }
        }
        return s.copy(stepsPassed = steps, bestStars = stars, courseSrs = srs, layout = LAYOUT)
    }
}
