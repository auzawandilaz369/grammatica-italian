package com.italiangrammar.app.data

import com.italiangrammar.app.data.content.chAggettivi
import com.italiangrammar.app.data.content.chArticoli
import com.italiangrammar.app.data.content.chFuturo
import com.italiangrammar.app.data.content.chImperfetto
import com.italiangrammar.app.data.content.chPassatoAvere
import com.italiangrammar.app.data.content.chPassatoEssere
import com.italiangrammar.app.data.content.chPreposizioni
import com.italiangrammar.app.data.content.chPresenteIrregolare
import com.italiangrammar.app.data.content.chPresenteRegolare
import com.italiangrammar.app.data.content.chRiflessivi

/**
 * The learning path in display order. Chapters may be inserted anywhere later –
 * progress is keyed by chapter id, not by position.
 */
object Catalog {
    val chapters: List<Chapter> = listOf(
        chArticoli,
        chPreposizioni,
        chPresenteRegolare,
        chPresenteIrregolare,
        chRiflessivi,
        chAggettivi,
        chPassatoAvere,
        chPassatoEssere,
        chImperfetto,
        chFuturo,
    )

    private val byId = chapters.associateBy { it.id }
    fun get(id: String): Chapter = byId[id] ?: error("Unknown chapter $id")
    fun find(id: String): Chapter? = byId[id]

    /** Grammar chapter OR course unit (course units are chapters too, ids `a1u1` …). */
    fun any(id: String): Chapter = byId[id] ?: com.italiangrammar.app.data.course.CourseCatalog.unit(id)?.chapter ?: error("Unknown chapter $id")
}
