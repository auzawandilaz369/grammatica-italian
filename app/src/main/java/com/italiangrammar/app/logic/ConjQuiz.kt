package com.italiangrammar.app.logic

import com.italiangrammar.app.data.PERSONS
import com.italiangrammar.app.data.Tense
import com.italiangrammar.app.data.Verb
import com.italiangrammar.app.data.VerbGroup
import kotlin.random.Random

data class ConjQuestion(val verb: Verb, val tense: Tense, val person: Int, val srsCardId: String? = null) {
    val key: String get() = "${verb.id}:${tense.id}:$person"
    val pronoun: String get() = PERSONS[person]
    val form get() = verb.form(tense, person)
    val accepted: List<String> get() = form.variants
}

object ConjQuiz {
    fun pool(verbs: List<Verb>, groups: Collection<VerbGroup>, tenses: Collection<Tense>): List<Pair<Verb, Tense>> =
        verbs.filter { it.group in groups }.flatMap { v -> tenses.map { v to it } }

    /** count questions, no verb+tense+person twice, spread over verbs. */
    fun questions(pool: List<Pair<Verb, Tense>>, count: Int, random: Random = Random.Default): List<ConjQuestion> {
        if (pool.isEmpty()) return emptyList()
        val out = mutableListOf<ConjQuestion>()
        val seen = mutableSetOf<String>()
        var guard = 0
        while (out.size < count && guard++ < count * 20) {
            val (v, t) = pool[random.nextInt(pool.size)]
            val q = ConjQuestion(v, t, random.nextInt(6))
            if (seen.add(q.key)) out += q
        }
        return out
    }

    /** Multiple-choice options for the Blitzrunde: correct form + 3 distinct distractors. */
    fun options(q: ConjQuestion, random: Random = Random.Default): List<String> {
        val correct = q.form.main
        val wrongVariants = q.accepted.toSet()
        val candidates = LinkedHashSet<String>()
        (0..5).shuffled(random).forEach { p -> candidates += q.verb.form(q.tense, p).main }
        Tense.entries.shuffled(random).forEach { t -> candidates += q.verb.form(t, q.person).main }
        val distractors = candidates.filter { it !in wrongVariants }.take(3)
        return (distractors + correct).shuffled(random)
    }
}
