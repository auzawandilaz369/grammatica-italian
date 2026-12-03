package com.italiangrammar.app.data

class RuleBuilder(private val title: String) {
    private val blocks = mutableListOf<RuleBlock>()
    fun text(t: String) { blocks += RuleBlock.Text(t.trimIndent()) }
    fun heading(t: String) { blocks += RuleBlock.Heading(t) }
    fun table(vararg header: String, rows: () -> List<List<String>>) { blocks += RuleBlock.Table(header.toList(), rows()) }
    fun examples(vararg items: Pair<String, String>) { blocks += RuleBlock.Examples(items.toList()) }
    fun tip(t: String) { blocks += RuleBlock.Tip(t.trimIndent()) }
    fun build() = RuleCard(title, blocks.toList())
}

fun row(vararg cells: String) = cells.toList()

class StepBuilder(private val stepId: String, private val gapPrompt: String) {
    private val list = mutableListOf<Exercise>()
    private val srsTags = mutableMapOf<String, String>()
    private fun nextId() = "${stepId}_%02d".format(list.size + 1)

    fun choice(sentence: String, options: List<String>, correct: Int, explain: String, prompt: String = "Wähle die richtige Form.") {
        list += Exercise.Choice(nextId(), prompt, sentence, options, correct, explain)
    }
    fun gap(sentence: String, vararg answers: String, explain: String, prompt: String = gapPrompt) {
        list += Exercise.Gap(nextId(), prompt, sentence, answers.toList(), explain)
    }
    fun table(verbId: String, tense: Tense) {
        list += Exercise.ConjTable(nextId(), verbId, tense)
    }
    fun transform(instruction: String, source: String, vararg answers: String, explain: String) {
        list += Exercise.Transform(nextId(), instruction, source, answers.toList(), explain)
    }
    fun error(sentence: String, wrong: String, corrected: String, explain: String) {
        list += Exercise.FindError(nextId(), sentence, wrong, corrected, explain)
    }
    // ---- course exercise helpers ----
    fun translate(instruction: String, source: String, vararg answers: String, explain: String, sourceIsItalian: Boolean) {
        list += Exercise.Transform(nextId(), instruction, source, answers.toList(), explain, sourceIsItalian)
    }
    fun listen(spoken: String, options: List<String>, correct: Int, explain: String, prompt: String = "Hör zu – was bedeutet das?") {
        list += Exercise.Listen(nextId(), spoken, prompt, options, correct, explain)
    }
    fun dictation(spoken: String, vararg answers: String, explain: String = "") {
        list += Exercise.Dictation(nextId(), spoken, answers.toList(), explain)
    }
    fun readingChoice(question: String, options: List<String>, correct: Int, explain: String, context: String, contextDe: String) {
        list += Exercise.Choice(nextId(), "Lesen & verstehen", question, options, correct, explain, context, contextDe)
    }
    /** Index of the next exercise id (used by the course builder for the exercise -> word registry). */
    fun teach(italian: String, german: String, example: String? = null, exampleDe: String? = null) {
        list += Exercise.Teach(nextId(), italian, german, example, exampleDe)
    }
    fun note(title: String, italian: String? = null, german: String? = null, block: RuleBuilder.() -> Unit = {}) {
        list += Exercise.Note(nextId(), title, RuleBuilder(title).apply(block).build().blocks, italian, german)
    }
    /** Appends a ready-made exercise; [make] receives its (positional) id. */
    fun add(make: (String) -> Exercise) { list += make(nextId()) }
    /** Tags the exercise added last with a spaced-repetition item id. */
    fun tagLast(itemId: String) { srsTags[lastId()] = itemId }
    /** Tags every question except teaching cards and reading questions (they carry a text) as an `e:<id>` review item. */
    fun tagSentences() {
        list.forEach { e ->
            val reading = e is Exercise.Choice && e.context != null
            if (!e.isTeaching && !reading) srsTags[e.id] = "e:${e.id}"
        }
    }
    fun lastId(): String = "${stepId}_%02d".format(list.size)

    fun order(german: String, italian: String, vararg alternatives: String) {
        list += Exercise.Order(nextId(), german, italian, alternatives.toList())
    }
    fun build(title: String) = Step(stepId, title, list.toList(), srsTags.toMap())
}

class ChapterBuilder(private val id: String, private val gapPrompt: String) {
    private var ruleCard: RuleCard? = null
    private val steps = mutableListOf<Step>()
    fun rule(title: String, block: RuleBuilder.() -> Unit) { ruleCard = RuleBuilder(title).apply(block).build() }
    fun step(title: String, gapPrompt: String = this.gapPrompt, block: StepBuilder.() -> Unit) {
        val stepId = "${id}_s${steps.size + 1}"
        steps += StepBuilder(stepId, gapPrompt).apply(block).build(title)
    }
    fun build(title: String, subtitle: String, level: String, unlocksTenses: List<Tense>, unlocksGroups: List<VerbGroup>, srsSeeds: List<Pair<String, Tense>>) =
        Chapter(id, title, subtitle, level, ruleCard ?: error("rule missing in $id"), steps.toList(), unlocksTenses, unlocksGroups, srsSeeds)
}

fun chapter(
    id: String,
    title: String,
    subtitle: String,
    level: String = "A1",
    unlocksTenses: List<Tense> = emptyList(),
    unlocksGroups: List<VerbGroup> = emptyList(),
    srsSeeds: List<Pair<String, Tense>> = emptyList(),
    gapPrompt: String = "Ergänze die Lücke.",
    block: ChapterBuilder.() -> Unit,
): Chapter = ChapterBuilder(id, gapPrompt).apply(block).build(title, subtitle, level, unlocksTenses, unlocksGroups, srsSeeds)
