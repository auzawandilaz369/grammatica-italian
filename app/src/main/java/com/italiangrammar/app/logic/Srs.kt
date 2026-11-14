package com.italiangrammar.app.logic

import com.italiangrammar.app.data.Tense
import java.time.LocalDate

fun interface DateClock { fun today(): LocalDate }
object SystemClock : DateClock { override fun today(): LocalDate = LocalDate.now() }

/** Leitner card. id = "<verbId>:<tenseId>", persisted as "id|box|yyyy-MM-dd". */
data class SrsCard(val id: String, val box: Int, val due: LocalDate) {
    val verbId: String get() = id.substringBefore(':')
    val tense: Tense? get() = Tense.byId(id.substringAfter(':'))
    fun serialize() = "$id|$box|$due"

    companion object {
        fun idFor(verbId: String, tense: Tense) = "$verbId:${tense.id}"
        fun parse(s: String): SrsCard? = runCatching {
            val (id, box, due) = s.split('|')
            SrsCard(id, box.toInt().coerceIn(1, Srs.MAX_BOX), LocalDate.parse(due))
        }.getOrNull()
    }
}

object Srs {
    /** Days until next review after a correct answer from box n (index n-1). */
    val INTERVALS = listOf(1, 3, 7, 14, 30, 60)
    val MAX_BOX = INTERVALS.size

    fun newCard(id: String, today: LocalDate) = SrsCard(id, 1, today)

    fun review(card: SrsCard, correct: Boolean, today: LocalDate): SrsCard =
        if (correct) card.copy(box = minOf(card.box + 1, MAX_BOX), due = today.plusDays(INTERVALS[card.box - 1].toLong()))
        else card.copy(box = 1, due = today.plusDays(1))

    fun due(cards: Collection<SrsCard>, today: LocalDate): List<SrsCard> =
        cards.filter { !it.due.isAfter(today) }.sortedWith(compareBy({ it.due }, { it.box }, { it.id }))

    /** Adds missing cards; existing cards keep their box and date. */
    fun seed(cards: Map<String, SrsCard>, ids: Collection<String>, today: LocalDate): Map<String, SrsCard> {
        val out = cards.toMutableMap()
        ids.forEach { if (it !in out) out[it] = newCard(it, today) }
        return out
    }
}
