package com.italiangrammar.app.logic

import com.italiangrammar.app.data.course.CourseLayout
import com.italiangrammar.app.data.course.CourseUnit
import java.time.LocalDate

/**
 * v1.1 -> v1.2 progress migration (runs once; marker = DataStore key `course_layout` = [LAYOUT]).
 *
 * v1.1 had one step per word group (+ "Lücken & Sätze", "Übersetzen & Hören", "Lesen"). v1.2 cuts every group into
 * 5-8 word steps, so `steps_passed_<unit>` and `best_stars_<unit>_s<k>` are mapped onto the same CONTENT:
 * a passed v1.1 step stays passed (all its chunks count as passed), a completed unit stays completed, progress is never
 * lowered. Everything already passed is seeded into the spaced-repetition schedule (staggered over the next days).
 */
object CourseMigration {
    const val LAYOUT = 2

    fun migrate(s: ProgressState, units: List<CourseUnit>, today: LocalDate): ProgressState {
        if (s.layout >= LAYOUT) return s
        var steps = s.stepsPassed
        var stars = s.bestStars
        var srs = s.courseSrs
        var index = 0
        units.forEach { u ->
            val g = u.groups.size
            val oldCount = g + 3
            val oldPassed = s.stepsPassed[u.id] ?: 0
            val oldStars = (1..oldCount).map { s.bestStars["${u.id}_s$it"] ?: 0 }
            if (oldPassed <= 0 && oldStars.none { it > 0 }) return@forEach
            val chunkCounts = u.groups.map { CourseLayout.chunkSizes(it.words.size).size }
            val vocabNew = chunkCounts.sum()
            val newCount = u.chapter.steps.size
            /** New step numbers (1-based) that hold the content of v1.1 step [j]. */
            fun range(j: Int): IntRange =
                if (j <= g) (chunkCounts.take(j - 1).sum() + 1)..chunkCounts.take(j).sum()
                else (vocabNew + (j - g))..(vocabNew + (j - g))
            val newPassed = when {
                oldPassed >= oldCount -> newCount
                oldPassed <= 0 -> 0
                else -> range(oldPassed).last
            }
            val size = maxOf(newCount, oldCount)
            val newStars = IntArray(size + 1)
            for (j in 1..oldCount) for (k in range(j)) newStars[k] = oldStars[j - 1]
            for (k in 1..size) stars = stars + ("${u.id}_s$k" to newStars[k])
            steps = steps + (u.id to maxOf(newPassed, 0))
            for (k in 1..minOf(newPassed, newCount)) {
                u.chapter.steps[k - 1].srs.values.distinct().forEach { id ->
                    if (id !in srs) srs = srs + (id to CourseSrs.seedLegacy(id, newStars[k], index++, today))
                }
            }
        }
        return s.copy(stepsPassed = steps, bestStars = stars, courseSrs = srs, layout = LAYOUT)
    }
}
