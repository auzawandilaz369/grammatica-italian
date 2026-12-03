package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.Chapter

/** The whole course path A1 -> C1. Only A1 has units in v1.1; later levels are filled in with later updates. */
object CourseCatalog {
    const val ATTRIBUTION = "Spunti, Leisawitz & Viale, Muhlenberg College, CC BY-NC-SA"

    val a1 = CourseLevel(
        "A1", "Anfänger",
        "5 Units nach Spunti: Italiano elementare 1 – Begrüßen, Stadt, Studium, Familie, Urlaub.",
        listOf(a1u1, a1u2, a1u3, a1u4, a1u5),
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
}
