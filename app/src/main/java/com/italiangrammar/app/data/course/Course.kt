package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.Chapter
import com.italiangrammar.app.data.RuleBlock
import com.italiangrammar.app.data.RuleBuilder
import com.italiangrammar.app.data.Step
import com.italiangrammar.app.data.StepBuilder

/**
 * Course path (A1 -> C1). A [CourseUnit] wraps an ordinary [Chapter] so progress, unlocking, lessons and
 * results reuse the grammar machinery 1:1 – the persisted keys are the existing `steps_passed_<id>`,
 * `best_stars_<stepId>`, `rules_seen`, `manual_unlocks`, only with NEW ids (`a1u1` …, see KEYS.md).
 *
 * Adding a level later = add `CourseLevel("A2", units = listOf(a2u1, …))` in [CourseCatalog]; nothing else changes.
 */
data class Word(val it: String, val de: String)

data class WordGroup(val title: String, val words: List<Word>)

data class CourseUnit(
    val chapter: Chapter,
    val number: Int,
    /** Spunti's own unit motto, e.g. "È ora di cominciare". */
    val motto: String,
    val groups: List<WordGroup>,
    /** Ids of existing grammar chapters that belong to this unit (shown as links). */
    val grammarLinks: List<String>,
    /** Number of Step entries that are vocabulary steps (the first ones). */
    val vocabSteps: Int,
) {
    val id: String get() = chapter.id
    val words: List<Word> get() = groups.flatMap { it.words }
}

data class CourseLevel(
    val code: String,
    val title: String,
    val description: String,
    val units: List<CourseUnit>,
    /** Short German note about the planned source for levels without units yet. */
    val plan: String? = null,
) {
    val available: Boolean get() = units.isNotEmpty()
    val chapters: List<Chapter> get() = units.map { it.chapter }
}

class CourseBuilder(private val id: String, private val number: Int) {
    private val rule = RuleBuilder("Überblick & Wörter")
    private val groups = mutableListOf<WordGroup>()
    private val steps = mutableListOf<Step>()
    private var vocabSteps = 0
    /** Exercise id -> word key of the vocabulary exercises (for tests / analytics). */
    val exerciseWord = mutableMapOf<String, String>()

    fun intro(text: String) = rule.text(text)
    fun explain(block: RuleBuilder.() -> Unit) = rule.block()

    /** Vocabulary group "it|de" lines. Creates a vocabulary step right away (words first, then quiz). */
    fun group(title: String, vararg lines: String) {
        require(steps.size == groups.size) { "all group() calls must come before step()/reading() in $id" }
        val words = lines.map { l -> l.split("|").let { Word(it[0].trim(), it[1].trim()) } }
        groups += WordGroup(title, words)
        val stepId = "${id}_s${steps.size + 1}"
        val sb = StepBuilder(stepId, "Ergänze die Lücke.")
        val pool = this.groups.flatMap { it.words }.let { if (it.size >= 8) it else it }
        vocabExercises(sb, words, groups.flatMap { it.words }, stepId, exerciseWord)
        steps += sb.build("Wörter: $title")
        vocabSteps++
    }

    fun step(title: String, block: StepBuilder.() -> Unit) {
        val stepId = "${id}_s${steps.size + 1}"
        steps += StepBuilder(stepId, "Ergänze die Lücke.").apply(block).build(title)
    }

    fun reading(title: String, italian: String, german: String, block: ReadingBuilder.() -> Unit) {
        val stepId = "${id}_s${steps.size + 1}"
        val sb = StepBuilder(stepId, "")
        ReadingBuilder(sb, italian, german).block()
        steps += sb.build("Lesen: $title")
    }

    fun build(title: String, subtitle: String, level: String, motto: String, links: List<String>): CourseUnit {
        groups.forEach { g ->
            rule.heading(g.title)
            rule.examples(*g.words.map { it.it to it.de }.toTypedArray())
        }
        val ch = Chapter(id, title, subtitle, level, rule.build(), steps.toList())
        return CourseUnit(ch, number, motto, groups.toList(), links, vocabSteps)
    }
}

class ReadingBuilder(private val sb: StepBuilder, private val italian: String, private val german: String) {
    fun ask(question: String, options: List<String>, correct: Int, explain: String) =
        sb.readingChoice(question, options, correct, explain, italian, german)
}

fun courseUnit(
    id: String, number: Int, level: String, title: String, subtitle: String, motto: String,
    links: List<String>, block: CourseBuilder.() -> Unit,
): CourseUnit {
    val b = CourseBuilder(id, number)
    b.block()
    return b.build(title, subtitle, level, motto, links)
}

/**
 * Generates solo vocabulary exercises for one group, deterministic (stable ids):
 * words alternate IT->DE / DE->IT multiple choice (distractors come from the whole unit pool so far),
 * every third word is additionally a listening question. Wrong answers re-queue via Session.
 */
internal fun vocabExercises(sb: StepBuilder, words: List<Word>, pool: List<Word>, stepId: String, reg: MutableMap<String, String>) {
    fun distractors(w: Word, i: Int, pick: (Word) -> String): List<String> {
        val own = pick(w)
        val out = mutableListOf<String>()
        var k = 0
        val seen = mutableSetOf(own)
        while (out.size < 3 && k < pool.size * 2) {
            val cand = pool[(pool.indexOf(w) + 3 + k * 5 + i) % pool.size]
            val s = pick(cand)
            if (cand !== w && seen.add(s)) out += s
            k++
        }
        return out
    }
    fun options(w: Word, i: Int, pick: (Word) -> String): Pair<List<String>, Int> {
        val d = distractors(w, i, pick)
        val all = (d + pick(w)).toMutableList()
        // deterministic position of the right answer, rotated per word
        val pos = i % all.size
        all.removeAt(all.lastIndex)
        all.add(pos, pick(w))
        return all to pos
    }
    words.forEachIndexed { i, w ->
        if (i % 2 == 0) {
            val (opts, c) = options(w, i) { it.de }
            sb.choice(w.it, opts, c, "**${w.it}** = ${w.de}", prompt = "Was bedeutet das?")
        } else {
            val (opts, c) = options(w, i) { it.it }
            sb.choice(w.de, opts, c, "**${w.it}** = ${w.de}", prompt = "Wie sagt man das auf Italienisch?")
        }
        reg[sb.lastId()] = "$stepId:${w.it}"
        if (i % 3 == 0) {
            val (opts, c) = options(w, i + 1) { it.de }
            sb.listen(w.it, opts, c, "**${w.it}** = ${w.de}")
            reg[sb.lastId()] = "$stepId:${w.it}"
        }
    }
}
