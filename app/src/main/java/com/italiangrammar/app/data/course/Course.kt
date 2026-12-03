package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.Chapter
import com.italiangrammar.app.data.Exercise
import com.italiangrammar.app.data.RuleBlock
import com.italiangrammar.app.data.RuleBuilder
import com.italiangrammar.app.data.RuleCard
import com.italiangrammar.app.data.Step
import com.italiangrammar.app.data.StepBuilder

/**
 * Course path (A1 -> C1). A [CourseUnit] wraps an ordinary [Chapter] so progress, unlocking, lessons and
 * results reuse the grammar machinery 1:1 – the persisted keys are the existing `steps_passed_<id>`,
 * `best_stars_<stepId>`, `rules_seen`, `manual_unlocks`, only with NEW ids (`a1u1` …, see KEYS.md).
 *
 * Adding a level later = add `CourseLevel("A2", units = listOf(a2u1, …))` in [CourseCatalog]; nothing else changes.
 *
 * v1.2 lesson design ("Bok!-style"): the unit's words are cut into chunks of 5-8 words. A chunk step teaches every
 * word on its own card (Italian, German, 🔊), practises the words in small rounds right after they were taught,
 * and only ever asks words that were already taught. Sentence/reading steps start with their explanation cards.
 */
data class Word(val it: String, val de: String) {
    fun itemId(unitId: String) = "w:$unitId:$it"
}

data class WordGroup(val title: String, val words: List<Word>)

data class CourseUnit(
    val chapter: Chapter,
    val number: Int,
    /** Spunti's own unit motto, e.g. "È ora di cominciare". */
    val motto: String,
    val groups: List<WordGroup>,
    /** Ids of existing grammar chapters that belong to this unit (shown as links). */
    val grammarLinks: List<String>,
    /** Number of Step entries that are vocabulary chunk steps (the first ones). */
    val vocabSteps: Int,
    /** Short "Was dich erwartet" text of the unit. */
    val intro: String = "",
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

/** How word groups are cut into steps. Frozen with the step ids – see KEYS.md (v1.2). */
object CourseLayout {
    const val MAX_CHUNK = 8

    /** A word group of n words becomes ceil(n/8) steps of balanced size (14 -> 7+7, 16 -> 8+8, 17 -> 6+6+5). */
    fun chunkSizes(n: Int): List<Int> {
        if (n <= 0) return emptyList()
        val k = (n + MAX_CHUNK - 1) / MAX_CHUNK
        val base = n / k
        val rem = n % k
        return List(k) { if (it < rem) base + 1 else base }
    }

    /** Inside a chunk, words are taught and practised in small rounds (5 -> 3+2, 6 -> 3+3, 7 -> 4+3, 8 -> 4+4). */
    fun roundSizes(n: Int): List<Int> = if (n <= 4) listOf(n) else listOf((n + 1) / 2, n / 2)

    fun vocabStepCount(groups: List<WordGroup>) = groups.sumOf { chunkSizes(it.words.size).size }
}

/** Deterministic vocabulary exercises (shared by the step generator and the spaced-repetition review). */
object VocabQ {
    /** Options for [w]: the right answer plus up to three distractors from [pool] (only words that were taught). */
    fun options(w: Word, i: Int, pool: List<Word>, pick: (Word) -> String): Pair<List<String>, Int> {
        val all = if (w in pool) pool else pool + w
        val own = pick(w)
        val out = mutableListOf<String>()
        val seen = mutableSetOf(own)
        val n = all.size
        val start = all.indexOf(w)
        var k = 0
        while (out.size < 3 && k < n * 3) {
            val cand = all[(start + 3 + k * 5 + i + k / n) % n]
            if (cand != w && seen.add(pick(cand))) out += pick(cand)
            k++
        }
        if (out.size < 3) all.forEach { c -> if (out.size < 3 && c != w && seen.add(pick(c))) out += pick(c) }
        val opts = out.toMutableList()
        val pos = i % (opts.size + 1)
        opts.add(pos, own)
        return opts to pos
    }

    fun itToDe(id: String, w: Word, i: Int, pool: List<Word>): Exercise.Choice {
        val (o, c) = options(w, i, pool) { it.de }
        return Exercise.Choice(id, "Was bedeutet das?", w.it, o, c, "**${w.it}** = ${w.de}")
    }

    fun deToIt(id: String, w: Word, i: Int, pool: List<Word>): Exercise.Choice {
        val (o, c) = options(w, i, pool) { it.it }
        return Exercise.Choice(id, "Wie sagt man das auf Italienisch?", w.de, o, c, "**${w.it}** = ${w.de}")
    }

    fun listen(id: String, w: Word, i: Int, pool: List<Word>): Exercise.Listen {
        val (o, c) = options(w, i + 1, pool) { it.de }
        return Exercise.Listen(id, w.it, "Hör zu – was bedeutet das?", o, c, "**${w.it}** = ${w.de}")
    }

    /** Short, unambiguous words can be typed (German -> Italian). */
    fun typedEligible(w: Word) = !w.de.contains('/') && !w.de.contains('(') && w.it.split(' ').size <= 3

    fun typed(id: String, w: Word): Exercise.Transform =
        Exercise.Transform(id, "Schreibe auf Italienisch.", w.de, listOf(w.it), "**${w.it}** = ${w.de}", sourceIsItalian = false)

    /** Form for a review of [w]: rotates with the item's box and lapses so the same word is asked differently each time. */
    fun review(id: String, w: Word, variant: Int, pool: List<Word>): Exercise {
        val v = if (variant % 4 == 3 && !typedEligible(w)) 2 else variant % 4
        return when (v) {
            0 -> itToDe(id, w, variant, pool)
            1 -> deToIt(id, w, variant, pool)
            2 -> listen(id, w, variant, pool)
            else -> typed(id, w)
        }
    }
}

class ReadingBuilder(private val sb: StepBuilder, private val italian: String, private val german: String) {
    fun ask(question: String, options: List<String>, correct: Int, explain: String) =
        sb.readingChoice(question, options, correct, explain, italian, german)
}

class CourseBuilder(private val id: String, private val number: Int, private val after: List<CourseUnit>) {
    private val introTexts = mutableListOf<String>()
    private val explainBlocks = mutableListOf<RuleBlock>()
    private val groups = mutableListOf<WordGroup>()
    private sealed interface Tail {
        class Sentence(val title: String, val block: StepBuilder.() -> Unit) : Tail
        class Reading(val title: String, val italian: String, val german: String, val block: ReadingBuilder.() -> Unit) : Tail
    }
    private val tail = mutableListOf<Tail>()

    fun intro(text: String) { introTexts += text.trimIndent() }
    /** Grammar notes of the unit; every "heading" starts one explanation card, shown before the first sentence step. */
    fun explain(block: RuleBuilder.() -> Unit) { explainBlocks += RuleBuilder("").apply(block).build().blocks }

    /** Vocabulary group "it|de" lines. Cut into 5-8 word steps by [CourseLayout]. */
    fun group(title: String, vararg lines: String) {
        require(tail.isEmpty()) { "all group() calls must come before step()/reading() in $id" }
        groups += WordGroup(title, lines.map { l -> l.split("|").let { Word(it[0].trim(), it[1].trim()) } })
    }

    fun step(title: String, block: StepBuilder.() -> Unit) { tail += Tail.Sentence(title, block) }

    fun reading(title: String, italian: String, german: String, block: ReadingBuilder.() -> Unit) {
        tail += Tail.Reading(title, italian, german, block)
    }

    private fun sections(): List<Pair<String, List<RuleBlock>>> {
        val out = mutableListOf<Pair<String, MutableList<RuleBlock>>>()
        explainBlocks.forEach { b ->
            if (b is RuleBlock.Heading) out += b.text to mutableListOf() else out.lastOrNull()?.second?.add(b)
        }
        return out
    }

    fun build(title: String, subtitle: String, level: String, motto: String, links: List<String>): CourseUnit {
        val steps = mutableListOf<Step>()
        val known = after.flatMap { it.words }.toMutableList()
        var counter = 0
        groups.forEach { g ->
            var off = 0
            val sizes = CourseLayout.chunkSizes(g.words.size)
            sizes.forEachIndexed { ci, size ->
                val chunk = g.words.subList(off, off + size); off += size
                val stepId = "${id}_s${steps.size + 1}"
                val sb = StepBuilder(stepId, "")
                if (steps.isEmpty() && introTexts.isNotEmpty()) sb.note("Was dich erwartet") { text(introTexts.joinToString("\n\n")) }
                var ro = 0
                CourseLayout.roundSizes(size).forEach { r ->
                    val round = chunk.subList(ro, ro + r); ro += r
                    round.forEach { w -> sb.teach(w.it, w.de) }
                    known += round
                    round.forEach { w ->
                        val i = counter++
                        sb.add { eid -> if (i % 2 == 0) VocabQ.itToDe(eid, w, i, known) else VocabQ.deToIt(eid, w, i, known) }
                        sb.tagLast(w.itemId(id))
                    }
                    sb.add { eid -> VocabQ.listen(eid, round[0], counter, known) }
                    sb.tagLast(round[0].itemId(id))
                }
                val typed = chunk.filter(VocabQ::typedEligible)
                listOfNotNull(typed.firstOrNull(), typed.getOrNull(typed.size / 2)).distinct().forEach { w ->
                    sb.add { eid -> VocabQ.typed(eid, w) }
                    sb.tagLast(w.itemId(id))
                }
                val suffix = if (sizes.size > 1) " (${ci + 1}/${sizes.size})" else ""
                steps += sb.build("Wörter: ${g.title}$suffix")
            }
        }
        val vocabSteps = steps.size
        val secs = sections()
        tail.forEachIndexed { ti, t ->
            val stepId = "${id}_s${steps.size + 1}"
            when (t) {
                is Tail.Sentence -> {
                    val sb = StepBuilder(stepId, "Ergänze die Lücke.")
                    if (ti == 0) secs.forEach { (heading, blocks) -> sb.add { eid -> Exercise.Note(eid, heading, blocks) } }
                    t.block(sb)
                    sb.tagSentences()
                    steps += sb.build(t.title)
                }
                is Tail.Reading -> {
                    val sb = StepBuilder(stepId, "")
                    sb.note("Lies den Text", t.italian, t.german)
                    t.block(ReadingBuilder(sb, t.italian, t.german))
                    steps += sb.build("Lesen: ${t.title}")
                }
            }
        }
        val rule = RuleCard("Überblick: $title", explainBlocks.toList())
        val ch = Chapter(id, title, subtitle, level, rule, steps.toList())
        return CourseUnit(ch, number, motto, groups.toList(), links, vocabSteps, introTexts.joinToString("\n\n"))
    }
}

/** [after] = units that come earlier in the course: their words count as already taught (distractors, review pool). */
fun courseUnit(
    id: String, number: Int, level: String, title: String, subtitle: String, motto: String,
    links: List<String>, after: List<CourseUnit> = emptyList(), block: CourseBuilder.() -> Unit,
): CourseUnit {
    val b = CourseBuilder(id, number, after)
    b.block()
    return b.build(title, subtitle, level, motto, links)
}
