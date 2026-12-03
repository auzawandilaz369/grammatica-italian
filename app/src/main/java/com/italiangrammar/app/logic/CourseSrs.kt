package com.italiangrammar.app.logic

import java.time.LocalDate

/**
 * Spaced repetition for course material (v1.2) – Leitner with lapse counter ("SM-2-lite").
 *
 * Item ids (stable, see KEYS.md):
 *  - `w:<unitId>:<italian word>`  – one vocabulary word (asked in rotating forms: IT→DE, DE→IT, listening, typing)
 *  - `e:<exerciseId>`             – one sentence exercise of a course step (gap, translate, order, dictation, listening)
 *
 * Persisted in the NEW DataStore key `course_srs` as `"<id>|<box 1-6>|<yyyy-MM-dd due>|<lapses>"`.
 */
data class SrsItem(val id: String, val box: Int, val due: LocalDate, val lapses: Int = 0) {
    val isWord: Boolean get() = id.startsWith("w:")
    val unitId: String get() = if (isWord) id.removePrefix("w:").substringBefore(':') else id.removePrefix("e:").substringBefore('_')
    fun serialize() = "$id|$box|$due|$lapses"

    companion object {
        fun parse(s: String): SrsItem? = runCatching {
            val p = s.split('|')
            require(p.size >= 3 && p[0].isNotBlank())
            SrsItem(p[0], p[1].toInt().coerceIn(1, CourseSrs.MAX_BOX), LocalDate.parse(p[2]), p.getOrNull(3)?.toInt()?.coerceAtLeast(0) ?: 0)
        }.getOrNull()
    }
}

object CourseSrs {
    /** Days until the next review per box (index = box - 1). */
    val INTERVALS = listOf(1, 2, 4, 8, 16, 32)
    val MAX_BOX = INTERVALS.size

    /**
     * First contact (the item was taught/asked in its lesson). Correct on the first try -> box 1, first review tomorrow.
     * Wrong -> box 1, due TODAY so it comes back in the very next lesson mix / "Wiederholen" round.
     */
    fun learn(id: String, correct: Boolean, today: LocalDate): SrsItem =
        SrsItem(id, 1, if (correct) today.plusDays(INTERVALS[0].toLong()) else today, if (correct) 0 else 1)

    /** A due review. Correct: one box up and pushed out by that box's interval. Wrong: two boxes down (min 1), due today. */
    fun review(item: SrsItem, correct: Boolean, today: LocalDate): SrsItem =
        if (correct) {
            val box = minOf(item.box + 1, MAX_BOX)
            item.copy(box = box, due = today.plusDays(INTERVALS[box - 1].toLong()))
        } else item.copy(box = maxOf(1, item.box - 2), due = today, lapses = item.lapses + 1)

    /** Extra practice of an item that is not due yet: a mistake counts like a lapse, a hit changes nothing. */
    fun practiceEarly(item: SrsItem, correct: Boolean, today: LocalDate): SrsItem =
        if (correct) item else review(item, false, today)

    /** Applies the first-try result of one lesson item. [wasDue]/[extra] describe how the item was asked. */
    fun apply(items: Map<String, SrsItem>, id: String, correct: Boolean, today: LocalDate, asReview: Boolean): Map<String, SrsItem> {
        val old = items[id]
        val upd = when {
            old == null -> learn(id, correct, today)
            asReview && !old.due.isAfter(today) -> review(old, correct, today)
            asReview -> practiceEarly(old, correct, today)
            // replay of a lesson step the item was already learned in: only mistakes count
            else -> if (correct) old else review(old, false, today)
        }
        return items + (id to upd)
    }

    fun due(items: Collection<SrsItem>, today: LocalDate): List<SrsItem> =
        items.filter { !it.due.isAfter(today) }.sortedWith(compareBy({ it.due }, { it.box }, { it.id }))

    /** Not-yet-due items, weakest first (low box, then soonest due) – used to top up lesson mixes. */
    fun upcoming(items: Collection<SrsItem>, today: LocalDate): List<SrsItem> =
        items.filter { it.due.isAfter(today) }.sortedWith(compareBy({ it.box }, { it.due }, { it.id }))

    /** Items that are "known" for a seeded v1.1 unit: spread over the next days so they don't all fall due at once. */
    fun seedLegacy(id: String, stars: Int, index: Int, today: LocalDate): SrsItem =
        SrsItem(id, if (stars >= 2) 3 else 2, today.plusDays(1L + index % 6), 0)
}
