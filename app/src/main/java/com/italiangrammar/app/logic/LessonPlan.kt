package com.italiangrammar.app.logic

import com.italiangrammar.app.data.Exercise
import com.italiangrammar.app.data.Step
import com.italiangrammar.app.data.course.CourseCatalog
import com.italiangrammar.app.data.course.VocabQ
import com.italiangrammar.app.data.course.Word
import com.italiangrammar.app.data.isTeaching
import java.time.LocalDate

/**
 * What one lesson actually shows (v1.2): the step's own exercises with about one third review items mixed in
 * (due items of earlier lessons and units first, then the weakest not-yet-due ones), or a review-only round.
 */
data class LessonPlan(
    val exercises: List<Exercise>,
    /** exercise id -> spaced-repetition item id (the step's own items and the review items). */
    val itemOf: Map<String, String>,
    /** ids of the mixed-in review exercises (not scored for the step's stars). */
    val reviewIds: Set<String>,
) {
    val reviewCount: Int get() = reviewIds.size
}

object LessonPlanner {
    const val MAX_MIX = 8
    const val REVIEW_ROUND = 15

    /** Review questions for a step with [questions] own questions: ceil(q/2) -> exactly one third of the whole lesson, max [MAX_MIX]. */
    fun mixCount(questions: Int) = minOf(MAX_MIX, (questions + 1) / 2)

    /**
     * Due items are mixed only into a course step that is being done for the first time.
     * Replaying a completed step (course unit or grammar chapter) shows that step's own content only;
     * the "Wiederholen" button is the only entry to review mode (v1.3).
     */
    fun shouldMix(isCourseUnit: Boolean, stepIndex: Int, stepsPassed: Int) =
        isCourseUnit && stepIndex >= stepsPassed

    fun forStep(step: Step, state: ProgressState, today: LocalDate, mix: Boolean = true): LessonPlan {
        val own = step.exercises
        if (!mix || step.srs.isEmpty()) return LessonPlan(own, step.srs, emptySet())
        val q = own.count { !it.isTeaching }
        val ownItems = step.srs.values.toSet()
        val candidates = (CourseSrs.due(state.courseSrs.values, today) + CourseSrs.upcoming(state.courseSrs.values, today))
            .filter { it.id !in ownItems && it.id in CourseCatalog.itemIds }
        val reviews = candidates.take(mixCount(q)).mapNotNull { item -> exerciseFor(item, state)?.let { item to it } }
        val placed = place(own, reviews.map { it.second })
        return LessonPlan(
            placed,
            step.srs + reviews.associate { (item, ex) -> ex.id to item.id },
            reviews.map { it.second.id }.toSet(),
        )
    }

    /** "Wiederholen": due items only (oldest first), at most [max]. */
    fun forReview(state: ProgressState, today: LocalDate, max: Int = REVIEW_ROUND): LessonPlan {
        val items = CourseSrs.due(state.courseSrs.values, today).filter { it.id in CourseCatalog.itemIds }
        val ex = items.mapNotNull { item -> exerciseFor(item, state)?.let { item to it } }.take(max)
        return LessonPlan(ex.map { it.second }, ex.associate { (item, e) -> e.id to item.id }, ex.map { it.second.id }.toSet())
    }

    fun dueCount(state: ProgressState, today: LocalDate) =
        state.courseSrs.values.count { !it.due.isAfter(today) && it.id in CourseCatalog.itemIds }

    /** The exercise that reviews [item]; words rotate through four forms, sentences replay their original exercise. */
    fun exerciseFor(item: SrsItem, state: ProgressState): Exercise? {
        if (!item.isWord) return CourseCatalog.exerciseItems[item.id]
        val ref = CourseCatalog.wordItems[item.id] ?: return null
        val taught: List<Word> = state.courseSrs.keys.mapNotNull { CourseCatalog.wordItems[it]?.word }.distinct().sortedBy { it.it }
        val pool = if (taught.size >= 4) taught else ref.unit.words
        val variant = item.box + item.lapses
        return VocabQ.review("r:${item.id}:$variant", ref.word, variant, pool)
    }

    /** Spreads [reviews] over the lesson: before teaching blocks / at the end, or evenly between questions. */
    fun place(base: List<Exercise>, reviews: List<Exercise>): List<Exercise> {
        if (reviews.isEmpty()) return base
        val slots = base.indices.filter { i -> base[i].isTeaching && (i == 0 || !base[i - 1].isTeaching) }
        val out = mutableListOf<Exercise>()
        if (slots.size >= 2) {
            // slot k (block starts + end) gets its share of the reviews
            val all = slots + base.size
            val share = reviews.indices.groupBy { it * all.size / reviews.size }
            var r = 0
            base.forEachIndexed { i, ex ->
                val k = all.indexOf(i)
                if (k >= 0) share[k]?.forEach { _ -> out += reviews[r++] }
                out += ex
            }
            share[all.lastIndex]?.forEach { _ -> out += reviews[r++] }
            while (r < reviews.size) out += reviews[r++]
        } else {
            val q = base.count { !it.isTeaching }
            var asked = 0
            var r = 0
            base.forEach { ex ->
                if (!ex.isTeaching) {
                    while (r < reviews.size && asked >= (r + 1) * q / (reviews.size + 1)) out += reviews[r++]
                    asked++
                }
                out += ex
            }
            while (r < reviews.size) out += reviews[r++]
        }
        return out
    }

    /** Folds the first-try results of a finished lesson ([outcomes]: exercise id -> correct) into the schedule. */
    fun applyOutcomes(srs: Map<String, SrsItem>, plan: LessonPlan, outcomes: Map<String, Boolean>, today: LocalDate): Map<String, SrsItem> {
        val byItem = linkedMapOf<String, MutableList<Pair<String, Boolean>>>()
        outcomes.forEach { (exId, ok) -> plan.itemOf[exId]?.let { byItem.getOrPut(it) { mutableListOf() } += exId to ok } }
        var out = srs
        byItem.forEach { (item, list) ->
            val ok = list.all { it.second }
            val asReview = list.any { it.first in plan.reviewIds }
            out = CourseSrs.apply(out, item, ok, today, asReview)
        }
        return out
    }
}
