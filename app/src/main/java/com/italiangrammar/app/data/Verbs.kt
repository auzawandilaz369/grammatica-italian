package com.italiangrammar.app.data

/** Stable tense ids (persisted in SRS card ids). */
enum class Tense(val id: String, val label: String) {
    PRESENTE("presente", "Presente"),
    PASSATO_PROSSIMO("passato_prossimo", "Passato prossimo"),
    IMPERFETTO("imperfetto", "Imperfetto"),
    FUTURO("futuro", "Futuro semplice");

    companion object {
        fun byId(id: String): Tense? = entries.firstOrNull { it.id == id }
    }
}

/** Stable group ids. */
enum class VerbGroup(val id: String, val label: String) {
    ARE("are", "regelmäßig -are"),
    ERE("ere", "regelmäßig -ere"),
    IRE("ire", "regelmäßig -ire"),
    ISC("isc", "-ire mit -isc-"),
    IRREGULAR("irregolari", "unregelmäßig"),
    REFLEXIVE("riflessivi", "reflexiv");
}

enum class Aux { AVERE, ESSERE }

val PERSONS = listOf("io", "tu", "lui/lei", "noi", "voi", "loro")

/**
 * One conjugated form. variants[0] is the canonical (masculine) form; for essere-verbs
 * the feminine is accepted too, e.g. ["sono andato", "sono andata"].
 */
data class Form(val variants: List<String>) {
    val main: String get() = variants.first()
    val display: String
        get() = if (variants.size == 1) main else {
            val a = variants[0]; val b = variants[1]
            if (a.length == b.length && a.dropLast(1) == b.dropLast(1)) "$a/${b.last()}" else variants.joinToString(" / ")
        }
}

data class Verb(
    /** Stable id = infinitive without accents, e.g. "andare", "alzarsi". */
    val id: String,
    val infinitive: String,
    val german: String,
    val group: VerbGroup,
    val aux: Aux,
    val forms: Map<Tense, List<Form>>,
) {
    fun form(tense: Tense, person: Int): Form = forms.getValue(tense)[person]
}

/**
 * Builds conjugations. Regular verbs are generated with Italian spelling rules,
 * irregular parts are given explicitly via overrides.
 */
object Conjugator {
    private val reflPron = listOf("mi", "ti", "si", "ci", "vi", "si")
    private val avere = listOf("ho", "hai", "ha", "abbiamo", "avete", "hanno")
    private val essere = listOf("sono", "sei", "è", "siamo", "siete", "sono")

    fun build(
        infinitive: String,
        german: String,
        group: VerbGroup,
        aux: Aux = Aux.AVERE,
        participle: String? = null,
        presente: List<String>? = null,
        imperfetto: List<String>? = null,
        futuroStem: String? = null,
        id: String = infinitive,
    ): Verb {
        val reflexive = infinitive.endsWith("rsi")
        val base = if (reflexive) infinitive.dropLast(2) + "e" else infinitive // alzarsi -> alzare
        val ending = base.takeLast(3)
        val stem = base.dropLast(3)
        val effAux = if (reflexive) Aux.ESSERE else aux

        val pres = presente ?: regularPresent(stem, ending, group == VerbGroup.ISC)
        val impf = imperfetto ?: regularImperfetto(base)
        val futStem = futuroStem ?: regularFutureStem(stem, ending)
        val fut = listOf("ò", "ai", "à", "emo", "ete", "anno").map { futStem + it }
        val part = participle ?: when (ending) {
            "are" -> stem + "ato"
            "ere" -> stem + "uto"
            else -> stem + "ito"
        }
        val pp: List<Form> = (0..5).map { p ->
            if (effAux == Aux.AVERE) Form(listOf("${avere[p]} $part"))
            else {
                val partStem = part.dropLast(1)
                val (m, f) = if (p < 3) "${partStem}o" to "${partStem}a" else "${partStem}i" to "${partStem}e"
                val pre = if (reflexive) "${reflPron[p]} " else ""
                Form(listOf("$pre${essere[p]} $m", "$pre${essere[p]} $f"))
            }
        }
        fun simple(list: List<String>) = list.mapIndexed { p, f ->
            Form(listOf(if (reflexive) "${reflPron[p]} $f" else f))
        }
        return Verb(
            id = id,
            infinitive = infinitive,
            german = german,
            group = group,
            aux = effAux,
            forms = mapOf(
                Tense.PRESENTE to simple(pres),
                Tense.PASSATO_PROSSIMO to pp,
                Tense.IMPERFETTO to simple(impf),
                Tense.FUTURO to simple(fut),
            ),
        )
    }

    fun regularPresent(stem: String, ending: String, isc: Boolean): List<String> = when (ending) {
        "are" -> {
            val hard = stem.endsWith("c") || stem.endsWith("g")          // cercare -> cerchi
            val iStem = stem.endsWith("i")                                 // mangiare, studiare -> mangi
            val tu = when { hard -> stem + "hi"; iStem -> stem; else -> stem + "i" }
            val noi = when { hard -> stem + "hiamo"; iStem -> stem + "amo"; else -> stem + "iamo" }
            listOf(stem + "o", tu, stem + "a", noi, stem + "ate", stem + "ano")
        }
        "ere" -> listOf(stem + "o", stem + "i", stem + "e", stem + "iamo", stem + "ete", stem + "ono")
        else -> if (isc) listOf(stem + "isco", stem + "isci", stem + "isce", stem + "iamo", stem + "ite", stem + "iscono")
        else listOf(stem + "o", stem + "i", stem + "e", stem + "iamo", stem + "ite", stem + "ono")
    }

    fun regularImperfetto(base: String): List<String> {
        val s = base.dropLast(2) // parlare -> parla
        return listOf("vo", "vi", "va", "vamo", "vate", "vano").map { s + it }
    }

    fun regularFutureStem(stem: String, ending: String): String = when (ending) {
        "are" -> when {
            stem.endsWith("c") || stem.endsWith("g") -> stem + "her"            // cercherò, pagherò
            stem.endsWith("ci") || stem.endsWith("gi") -> stem.dropLast(1) + "er" // mangerò, comincerò
            else -> stem + "er"                                                  // parlerò, studierò
        }
        "ere" -> stem + "er"
        else -> stem + "ir"
    }
}
