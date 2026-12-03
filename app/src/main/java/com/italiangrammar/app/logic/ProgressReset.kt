package com.italiangrammar.app.logic

import com.italiangrammar.app.data.Chapter
import com.italiangrammar.app.data.course.CourseCatalog
import com.italiangrammar.app.data.course.CourseUnit

/**
 * User-triggered progress reset (v1.3). Never runs by itself.
 *
 * Clears values of the relevant existing keys (zero / empty set); never renames, reuses or
 * removes a key, and never changes an id (see KEYS.md). [ProgressState.layout] is left as-is
 * so the course-layout migration does not run again.
 */
object ProgressReset {

    private val courseChapter = Regex("^(a1|a2|b1|b2|c1)u\\d+$")

    fun isCourseChapter(id: String) = CourseCatalog.isUnit(id) || courseChapter.matches(id)

    fun isCourseStep(stepId: String): Boolean {
        val ch = stepId.substringBefore("_s")
        return ch != stepId && isCourseChapter(ch)
    }

    fun belongsToUnit(itemId: String, unitId: String) =
        itemId.startsWith("w:$unitId:") || itemId.startsWith("e:${unitId}_") ||
            (itemId.startsWith("w:") && itemId.removePrefix("w:").substringBefore(':') == unitId) ||
            (itemId.startsWith("e:") && itemId.removePrefix("e:").substringBefore('_') == unitId)

    /** Zero [stepsPassed] / [bestStars] for the given chapter and every known step id; keep every key. */
    private fun zeroChapter(s: ProgressState, ch: Chapter): ProgressState {
        val starKeys = (s.bestStars.keys.filter { it.startsWith(ch.id + "_s") } + ch.steps.map { it.id }).toSet()
        return s.copy(
            stepsPassed = s.stepsPassed + (ch.id to 0),
            bestStars = s.bestStars + starKeys.associateWith { 0 },
        )
    }

    fun resetUnit(s: ProgressState, unit: CourseUnit): ProgressState {
        val a = zeroChapter(s, unit.chapter)
        return a.copy(
            courseSrs = a.courseSrs.filterKeys { !belongsToUnit(it, unit.id) },
            rulesSeen = a.rulesSeen - unit.id,
            manualUnlocks = a.manualUnlocks - unit.id,
        )
    }

    fun resetCourse(s: ProgressState, units: List<CourseUnit>): ProgressState {
        var a = s
        units.forEach { a = resetUnit(a, it) }
        // leftover course keys from older layouts or later levels not in [units]
        val leftoverSteps = a.stepsPassed.keys.filter(::isCourseChapter)
        val leftoverStars = a.bestStars.keys.filter(::isCourseStep)
        return a.copy(
            stepsPassed = a.stepsPassed + leftoverSteps.associateWith { 0 },
            bestStars = a.bestStars + leftoverStars.associateWith { 0 },
            courseSrs = emptyMap(),
            rulesSeen = a.rulesSeen.filterNot(::isCourseChapter).toSet(),
            manualUnlocks = a.manualUnlocks.filterNot(::isCourseChapter).toSet(),
        )
    }

    fun resetGrammar(s: ProgressState, grammar: List<Chapter>): ProgressState {
        var a = s
        grammar.forEach { a = zeroChapter(a, it) }
        val leftoverSteps = a.stepsPassed.keys.filterNot(::isCourseChapter)
        val leftoverStars = a.bestStars.keys.filterNot(::isCourseStep)
        return a.copy(
            stepsPassed = a.stepsPassed + leftoverSteps.associateWith { 0 },
            bestStars = a.bestStars + leftoverStars.associateWith { 0 },
            srs = emptyMap(),
            rulesSeen = a.rulesSeen.filter(::isCourseChapter).toSet(),
            manualUnlocks = a.manualUnlocks.filter(::isCourseChapter).toSet(),
        )
    }

    fun resetAll(s: ProgressState, units: List<CourseUnit>, grammar: List<Chapter>): ProgressState =
        resetCourse(resetGrammar(s, grammar), units).copy(
            xp = 0, streak = 0, streakBest = 0, lastActiveDay = null,
            blitzBest = 0, comboBest = 0,
        )
}
