package com.italiangrammar.app.logic

import com.italiangrammar.app.data.Chapter
import com.italiangrammar.app.data.Tense
import com.italiangrammar.app.data.VerbGroup
import java.time.LocalDate

/** Snapshot of everything persisted. Mapped 1:1 to DataStore keys in ProgressRepository (see KEYS.md). */
data class ProgressState(
    val xp: Int = 0,
    val streak: Int = 0,
    val streakBest: Int = 0,
    val lastActiveDay: LocalDate? = null,
    val stepsPassed: Map<String, Int> = emptyMap(),
    val bestStars: Map<String, Int> = emptyMap(),       // stepId -> 0..3
    val manualUnlocks: Set<String> = emptySet(),
    val rulesSeen: Set<String> = emptySet(),
    val srs: Map<String, SrsCard> = emptyMap(),
    val blitzBest: Int = 0,
    val comboBest: Int = 0,
    /** v1.2: course spaced-repetition items (`course_srs`). */
    val courseSrs: Map<String, SrsItem> = emptyMap(),
    /** v1.2: course step layout version (`course_layout`); < CourseMigration.LAYOUT = not migrated yet. */
    val layout: Int = 0,
)

object Progress {
    fun stepsPassed(s: ProgressState, ch: Chapter) = (s.stepsPassed[ch.id] ?: 0).coerceAtMost(ch.steps.size)

    fun isCompleted(s: ProgressState, ch: Chapter) = stepsPassed(s, ch) >= ch.steps.size

    fun isUnlocked(s: ProgressState, chapters: List<Chapter>, ch: Chapter): Boolean {
        val i = chapters.indexOf(ch)
        if (i <= 0) return true
        if (ch.id in s.manualUnlocks || (s.stepsPassed[ch.id] ?: 0) > 0) return true
        return isCompleted(s, chapters[i - 1])
    }

    fun isStepUnlocked(s: ProgressState, chapters: List<Chapter>, ch: Chapter, stepIndex: Int) =
        isUnlocked(s, chapters, ch) && stepIndex <= stepsPassed(s, ch)

    /** Average of best stars across steps, 0..3 (only completed steps count). */
    fun chapterStars(s: ProgressState, ch: Chapter): Int {
        if (!isCompleted(s, ch)) return 0
        return ch.steps.minOf { s.bestStars[it.id] ?: 0 }
    }

    /** Records a finished lesson step. Replays never reduce progress. */
    fun applyStepResult(s: ProgressState, ch: Chapter, stepIndex: Int, passed: Boolean, stars: Int): ProgressState {
        val stepId = ch.steps[stepIndex].id
        val passedNow = stepsPassed(s, ch)
        val newPassed = if (passed && stepIndex == passedNow) passedNow + 1 else passedNow
        val best = maxOf(s.bestStars[stepId] ?: 0, if (passed) stars else 0)
        return s.copy(stepsPassed = s.stepsPassed + (ch.id to newPassed), bestStars = s.bestStars + (stepId to best))
    }

    /** A chapter's trainer content (tenses/groups) opens once its first step is passed. */
    private fun opened(s: ProgressState, ch: Chapter) = stepsPassed(s, ch) >= 1

    fun unlockedTenses(s: ProgressState, chapters: List<Chapter>): List<Tense> =
        Tense.entries.filter { t -> chapters.any { it.unlocksTenses.contains(t) && opened(s, it) } }

    fun unlockedGroups(s: ProgressState, chapters: List<Chapter>): List<VerbGroup> =
        VerbGroup.entries.filter { g -> chapters.any { it.unlocksGroups.contains(g) && opened(s, it) } }

    /** Call once per finished activity. */
    fun registerActivity(s: ProgressState, today: LocalDate): ProgressState {
        val last = s.lastActiveDay
        val streak = when {
            last == today -> maxOf(s.streak, 1)
            last != null && last.plusDays(1) == today -> s.streak + 1
            else -> 1
        }
        return s.copy(streak = streak, streakBest = maxOf(s.streakBest, streak), lastActiveDay = today)
    }

    /** Streak as shown today: broken streaks show 0 until the next activity. */
    fun visibleStreak(s: ProgressState, today: LocalDate): Int {
        val last = s.lastActiveDay ?: return 0
        return if (last == today || last.plusDays(1) == today) s.streak else 0
    }

    fun doneToday(s: ProgressState, today: LocalDate) = s.lastActiveDay == today

    // ---- levels: level n needs 100 * n XP more than level n-1 (100, 200, 300 …) ----
    fun level(xp: Int): Int {
        var lvl = 1; var need = 100; var rest = xp
        while (rest >= need) { rest -= need; lvl++; need += 100 }
        return lvl
    }

    /** XP inside the current level and XP needed for the next one. */
    fun levelProgress(xp: Int): Pair<Int, Int> {
        var need = 100; var rest = xp
        while (rest >= need) { rest -= need; need += 100 }
        return rest to need
    }

    fun levelTitle(level: Int): String = when {
        level < 3 -> "Principiante"
        level < 6 -> "Studente"
        level < 10 -> "Esploratore"
        level < 15 -> "Esperto"
        level < 20 -> "Maestro"
        else -> "Leggenda"
    }
}

/** Scoring rules shared by all modes. */
object Scoring {
    const val PASS_THRESHOLD = 0.7

    fun stars(firstTryRatio: Double): Int = when {
        firstTryRatio < PASS_THRESHOLD -> 0
        firstTryRatio >= 0.95 -> 3
        firstTryRatio >= 0.85 -> 2
        else -> 1
    }

    /** XP for one correct answer, given the combo AFTER this answer. */
    fun answerXp(base: Int, combo: Int): Int = base + when {
        combo >= 10 -> 5
        combo >= 5 -> 3
        combo >= 3 -> 1
        else -> 0
    }

    fun lessonBonus(passed: Boolean, stars: Int) = if (!passed) 0 else 20 + if (stars == 3) 15 else 0
}
