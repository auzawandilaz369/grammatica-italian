package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.Chapter
import com.italiangrammar.app.data.Exercise

/** The whole course path A1 -> C1. Only A1 has units in v1.1; later levels are filled in with later updates. */
object CourseCatalog {
    const val ATTRIBUTION = "Spunti, Leisawitz & Viale, Muhlenberg College, CC BY-NC-SA"

    val a1 = CourseLevel(
        "A1", "Anfänger",
        "6 Units nach Spunti: Italiano elementare 1 (Unità 1–6) – Begrüßen & Bestellen, Stadt, Studium, Alltag, Wohnen & Familie, Urlaub.",
        listOf(a1u1, a1u2, a1u3, a1u4, a1u5, a1u6),
    )

    val levels: List<CourseLevel> = listOf(
        a1,
        CourseLevel("A2", "Grundstufe", "Geplant nach Spunti: Italiano elementare 2.", emptyList(), "Pronomen, ci/ne, Imperfetto, Condizionale, Vergleiche"),
        CourseLevel("B1", "Mittelstufe", "Geplant nach Spunti: Italiano intermedio 1, plus Torniamo a tavola! / D'accordo! für die Grammatik.", emptyList(), "Passato remoto, Pronomen, Relativsätze, Congiuntivo"),
        CourseLevel("B2", "Gehobene Mittelstufe", "Geplant nach Spunti: Italiano intermedio 2 und Perfetto!.", emptyList(), "Congiuntivo, Periodo ipotetico, Passiv, Gerundio"),
        CourseLevel("C1", "Fortgeschritten", "Geplant: Perfetto! (Yale) mit literarischen Texten.", emptyList(), "Literatur, Geschichte, Diskurs"),
    )

    val units: List<CourseUnit> = levels.flatMap { it.units }
    val chapters: List<Chapter> = units.map { it.chapter }
    private val byId = units.associateBy { it.id }

    fun unit(id: String): CourseUnit? = byId[id]
    fun isUnit(id: String) = id in byId
    fun level(unit: CourseUnit) = levels.first { l -> unit in l.units }
    /** Course units of one level as chapters – unlocking runs inside a level. */
    fun chaptersOf(level: CourseLevel) = level.chapters
    fun wordCount() = units.sumOf { it.words.size }

    // ---- spaced-repetition item index (v1.2) ----
    class WordRef(val unit: CourseUnit, val word: Word)

    /** `w:<unit>:<word>` -> unit + word. */
    val wordItems: Map<String, WordRef> = units.flatMap { u -> u.words.map { it.itemId(u.id) to WordRef(u, it) } }.toMap()

    /** `e:<exerciseId>` -> the course exercise itself (gap / translate / order / dictation / listening). */
    val exerciseItems: Map<String, Exercise> =
        units.flatMap { u -> u.chapter.steps.flatMap { st -> st.exercises.filter { it.id in st.srs }.map { st.srs.getValue(it.id) to it } } }
            .filter { it.first.startsWith("e:") }.toMap()

    /** Every item id that exists in the course. */
    val itemIds: Set<String> = wordItems.keys + exerciseItems.keys
}
