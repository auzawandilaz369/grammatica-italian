package com.italiangrammar.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.italiangrammar.app.data.Chapter
import com.italiangrammar.app.data.Exercise
import com.italiangrammar.app.data.PERSONS
import com.italiangrammar.app.data.VerbCatalog
import com.italiangrammar.app.data.fillBlank
import com.italiangrammar.app.data.isTeaching
import com.italiangrammar.app.logic.LessonPlan
import com.italiangrammar.app.logic.AnswerChecker
import com.italiangrammar.app.logic.Session
import com.italiangrammar.app.logic.Verdict
import com.italiangrammar.app.ui.theme.Palette

/** Mutable input for the current exercise. */
class AnswerState(tableSize: Int = 6) {
    var text by mutableStateOf("")
    var selected by mutableStateOf<Int?>(null)
    val table: SnapshotStateList<String> = mutableStateListOf<String>().apply { repeat(tableSize) { add("") } }
    val built: SnapshotStateList<Int> = mutableStateListOf()
    var tableResults by mutableStateOf<List<Verdict>?>(null)
}

private val hintRegex = Regex("\\s*\\([^)]*\\)")
fun stripHints(s: String) = hintRegex.replace(s, "").trim()

fun canCheck(ex: Exercise, a: AnswerState): Boolean = when (ex) {
    is Exercise.Choice, is Exercise.FindError -> a.selected != null
    is Exercise.Gap, is Exercise.Transform -> a.text.isNotBlank()
    is Exercise.ConjTable -> a.table.all { it.isNotBlank() }
    is Exercise.Order -> a.built.isNotEmpty()
    is Exercise.Listen -> a.selected != null
    is Exercise.Dictation -> a.text.isNotBlank()
    is Exercise.Teach, is Exercise.Note -> true
}

fun tokens(sentence: String) = sentence.split(" ").filter { it.isNotBlank() }
fun bareToken(t: String) = t.trim('.', ',', '!', '?', ';', ':', '–').lowercase()

fun evaluate(ex: Exercise, a: AnswerState): Feedback = when (ex) {
    is Exercise.Choice -> {
        val ok = a.selected == ex.correct
        val sol = if (ex.sentence.contains("___")) stripHints(fillBlank(ex.sentence, ex.answer)) else ex.answer
        val speak = if (ex.sentence.contains("→") || ex.prompt.startsWith("Was bedeutet")) (if (ex.prompt.startsWith("Was")) ex.sentence else ex.answer) else sol
        Feedback(ok, solution = sol, explain = ex.explain, speak = speak)
    }
    is Exercise.Gap -> {
        val r = AnswerChecker.check(a.text, ex.answers)
        val sol = stripHints(fillBlank(ex.sentence, r.expected))
        Feedback(r.isCorrect, r.verdict == Verdict.CORRECT_ACCENT, sol, ex.explain, sol)
    }
    is Exercise.Transform -> {
        val r = AnswerChecker.check(a.text, ex.answers)
        Feedback(r.isCorrect, r.verdict == Verdict.CORRECT_ACCENT, r.expected, ex.explain, r.expected)
    }
    is Exercise.ConjTable -> {
        val verb = VerbCatalog.get(ex.verbId)
        val results = (0..5).map { AnswerChecker.check(a.table[it], verb.form(ex.tense, it).variants) }
        a.tableResults = results.map { it.verdict }
        val ok = results.all { it.isCorrect }
        val accent = ok && results.any { it.verdict == Verdict.CORRECT_ACCENT }
        val speak = (0..5).joinToString(", ") { "${PERSONS[it].substringBefore('/')} ${verb.form(ex.tense, it).main}" }
        Feedback(
            ok, accent,
            solution = null,
            explain = when {
                ok && accent -> "Achte auf die Akzente – die Formen stehen in der Tabelle."
                ok -> null
                else -> "Die richtigen Formen stehen unter den roten Feldern."
            },
            speak = speak,
        )
    }
    is Exercise.FindError -> {
        val toks = tokens(ex.sentence)
        val ok = a.selected?.let { bareToken(toks[it]) == bareToken(ex.wrong) } == true
        Feedback(ok, solution = ex.corrected, explain = ex.explain, speak = ex.corrected)
    }
    is Exercise.Listen -> {
        val ok = a.selected == ex.correct
        Feedback(ok, solution = ex.answer, explain = ex.explain, speak = ex.spoken)
    }
    is Exercise.Dictation -> {
        val r = AnswerChecker.check(a.text, ex.answers)
        Feedback(r.isCorrect, r.verdict == Verdict.CORRECT_ACCENT, r.expected, ex.explain.ifBlank { null }, r.expected)
    }
    is Exercise.Teach, is Exercise.Note -> Feedback(true)
    is Exercise.Order -> {
        val tiles = ex.tiles
        val ok = AnswerChecker.checkOrder(a.built.map { tiles[it] }, listOf(ex.italian) + ex.alternatives)
        Feedback(ok, solution = ex.italian, explain = if (ok) null else ex.german, speak = ex.italian)
    }
}

@Composable
fun LessonScreen(vm: AppViewModel, chapter: Chapter, stepIndex: Int, nonce: Long) {
    val plan = remember(nonce) { vm.planFor(chapter, stepIndex) }
    SessionRunner(plan, nonce, scoreReviews = false, onClose = { vm.back() }) { session ->
        vm.finishLesson(chapter, stepIndex, session.passed, session.stars, session.ratio, session.xp, session.bestCombo, plan, session.outcomes)
    }
}

/** "Wiederholen": a quick round of due course items only. */
@Composable
fun CourseReviewScreen(vm: AppViewModel, nonce: Long) {
    val plan = remember(nonce) { vm.reviewPlan() }
    SessionRunner(plan, nonce, scoreReviews = true, onClose = { vm.back() }) { session ->
        vm.finishCourseReview(plan, session.outcomes, session.ratio, session.xp, session.bestCombo)
    }
}

/** Runs one lesson: teaching cards (just "Weiter"), questions (wrong ones come back) and mixed-in review questions. */
@Composable
fun SessionRunner(plan: LessonPlan, nonce: Long, scoreReviews: Boolean, onClose: () -> Unit, onFinished: (Session<Exercise>) -> Unit) {
    val session = remember(nonce) {
        Session(plan.exercises, { it.id }, free = { it.isTeaching }, scored = { scoreReviews || it.id !in plan.reviewIds })
    }
    var tick by remember(nonce) { mutableIntStateOf(0) }
    var feedback by remember(nonce) { mutableStateOf<Feedback?>(null) }
    val haptic = LocalHapticFeedback.current
    val current = remember(tick) { session.current }

    if (current == null) {
        LaunchedEffect(nonce) { onFinished(session) }
        return
    }
    val answer = remember(tick) { AnswerState() }

    fun check() {
        val fb = evaluate(current, answer)
        val gained = session.answer(fb.correct)
        haptic.performHapticFeedback(if (fb.correct) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
        feedback = fb.copy(xp = gained)
    }

    Column(Modifier.fillMaxSize().background(Palette.Bg).systemBarsPadding().imePadding()) {
        SessionTopBar(progress = session.progress, combo = session.combo, onClose = onClose)
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)
        ) {
            if (!current.isTeaching && !scoreReviews && current.id in plan.reviewIds) {
                Text("↺ Wiederholung", color = Palette.Gold, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(4.dp))
            }
            if (session.isRetry(current)) {
                Text("↻ Nochmal versuchen", color = Palette.Orange, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(4.dp))
            }
            ExerciseView(current, answer, locked = feedback != null, onSubmit = { if (canCheck(current, answer) && feedback == null) check() })
        }
        if (current.isTeaching) {
            Column(Modifier.fillMaxWidth().padding(16.dp)) {
                PrimaryButton(if (current is Exercise.Note) "Verstanden" else "Weiter", {
                    session.answer(true)
                    session.next()
                    tick++
                })
            }
        } else {
            BottomArea(
                feedback = feedback,
                canCheck = canCheck(current, answer),
                onCheck = ::check,
                onNext = {
                    session.next()
                    feedback = null
                    tick++
                },
            )
        }
    }
}

/** One new word on its own card: Italian (big, spoken), German, optional example. */
@Composable
fun TeachView(ex: Exercise.Teach) {
    val speaker = LocalSpeaker.current
    LaunchedEffect(ex.id) { speaker?.speak(ex.italian) }
    Text("Neues Wort", color = Palette.Green, style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(12.dp))
    Card(Modifier.fillMaxWidth(), color = Palette.Surface, border = Palette.Green) {
        Column(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f)) { Text(ex.italian, style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.Bold), color = Palette.Text) }
                SpeakButton(ex.italian, tint = Palette.Green)
            }
            Spacer(Modifier.height(14.dp))
            Text(ex.german, style = MaterialTheme.typography.titleLarge, color = Palette.Muted)
            if (ex.example != null) {
                Spacer(Modifier.height(14.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) {
                        Column {
                            Text(ex.example, style = MaterialTheme.typography.bodyLarge, color = Palette.Text)
                            if (ex.exampleDe != null) Text(ex.exampleDe, style = MaterialTheme.typography.bodyMedium, color = Palette.Muted)
                        }
                    }
                    SpeakButton(ex.example, tint = Palette.Green)
                }
            }
        }
    }
    Spacer(Modifier.height(12.dp))
    Text("Sprich das Wort laut nach – gleich übst du es.", color = Palette.Locked, style = MaterialTheme.typography.labelMedium)
}

/** Explanation card (grammar note) or the reading text that comes before its questions. */
@Composable
fun NoteView(ex: Exercise.Note) {
    if (ex.italian != null) {
        Text(ex.title, color = Palette.Green, style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        ReadingCard(ex.italian, ex.german)
        Text("Lies in Ruhe – danach kommen Fragen dazu. Die Übersetzung kannst du einblenden.", color = Palette.Locked, style = MaterialTheme.typography.labelMedium)
    } else {
        Text(ex.title, style = MaterialTheme.typography.headlineMedium, color = Palette.Text)
        Spacer(Modifier.height(12.dp))
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) { ex.blocks.forEach { RuleBlockView(it) } }
    }
}

@Composable
fun ExerciseView(ex: Exercise, a: AnswerState, locked: Boolean, onSubmit: () -> Unit) {
    when (ex) {
        is Exercise.Choice -> ChoiceView(ex, a, locked)
        is Exercise.Gap -> GapView(ex, a, locked, onSubmit)
        is Exercise.Transform -> TransformView(ex, a, locked, onSubmit)
        is Exercise.ConjTable -> TableView(ex, a, locked, onSubmit)
        is Exercise.FindError -> FindErrorView(ex, a, locked)
        is Exercise.Order -> OrderView(ex, a, locked)
        is Exercise.Listen -> ListenView(ex, a, locked)
        is Exercise.Dictation -> DictationView(ex, a, locked, onSubmit)
        is Exercise.Teach -> TeachView(ex)
        is Exercise.Note -> NoteView(ex)
    }
}

@Composable
fun Prompt(text: String) {
    Text(text, color = Palette.Muted, style = MaterialTheme.typography.titleMedium)
    Spacer(Modifier.height(12.dp))
}

@Composable
fun SentenceCard(content: @Composable () -> Unit) {
    Card(Modifier.fillMaxWidth(), color = Palette.Surface) { content() }
    Spacer(Modifier.height(20.dp))
}

@Composable
fun BigText(text: androidx.compose.ui.text.AnnotatedString) {
    Text(text, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.SemiBold), color = Palette.Text)
}

@Composable
fun OptionButton(text: String, state: OptionState, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val (bg, border, fg) = when (state) {
        OptionState.IDLE -> Triple(Palette.Surface, Palette.Outline, Palette.Text)
        OptionState.SELECTED -> Triple(Palette.GreenGlow, Palette.Green, Palette.Text)
        OptionState.RIGHT -> Triple(Palette.GreenSoft, Palette.Green, Palette.Green)
        OptionState.WRONG -> Triple(Palette.RedSoft, Palette.Red, Palette.Red)
        OptionState.DIM -> Triple(Palette.Surface, Palette.Outline, Palette.Locked)
    }
    Box(
        modifier.fillMaxWidth().heightIn(min = 56.dp).clip(RoundedCornerShape(16.dp)).background(bg)
            .border(2.dp, border, RoundedCornerShape(16.dp)).clickable(onClick = onClick).padding(horizontal = 16.dp, vertical = 14.dp),
        contentAlignment = Alignment.CenterStart,
    ) { Text(text, color = fg, style = MaterialTheme.typography.titleMedium) }
}

enum class OptionState { IDLE, SELECTED, RIGHT, WRONG, DIM }

@Composable
fun ChoiceView(ex: Exercise.Choice, a: AnswerState, locked: Boolean) {
    val order = remember(ex.id, a) { ex.options.indices.shuffled() }
    Prompt(ex.prompt)
    if (ex.context != null) ReadingCard(ex.context, ex.contextDe)
    SentenceCard {
        val filled = if (locked) ex.answer else a.selected?.let { ex.options[it] }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { BigText(blankText(ex.sentence, filled, if (locked) true else null)) }
            if (ex.prompt.startsWith("Was bedeutet")) SpeakButton(ex.sentence)
        }
    }
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        order.forEach { i ->
            val st = when {
                locked && i == ex.correct -> OptionState.RIGHT
                locked && i == a.selected -> OptionState.WRONG
                locked -> OptionState.DIM
                i == a.selected -> OptionState.SELECTED
                else -> OptionState.IDLE
            }
            OptionButton(ex.options[i], st, onClick = { if (!locked) a.selected = i })
        }
    }
}

@Composable
fun AnswerField(a: AnswerState, locked: Boolean, onSubmit: () -> Unit, minLines: Int = 1, placeholder: String = "Deine Antwort") {
    val fr = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { fr.requestFocus() } }
    OutlinedTextField(
        value = a.text,
        onValueChange = { if (!locked) a.text = it },
        modifier = Modifier.fillMaxWidth().focusRequester(fr),
        textStyle = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Medium),
        placeholder = { Text(placeholder, color = Palette.Locked) },
        singleLine = minLines == 1,
        minLines = minLines,
        readOnly = locked,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
        colors = fieldColors(),
    )
    Spacer(Modifier.height(8.dp))
    Text("Tipp: Akzente (à, è, ò …) per langem Druck auf den Vokal.", color = Palette.Locked, style = MaterialTheme.typography.labelMedium)
}

@Composable
fun fieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Palette.Green,
    unfocusedBorderColor = Palette.Outline,
    cursorColor = Palette.Green,
    focusedContainerColor = Palette.Surface,
    unfocusedContainerColor = Palette.Surface,
    focusedTextColor = Palette.Text,
    unfocusedTextColor = Palette.Text,
)

@Composable
fun GapView(ex: Exercise.Gap, a: AnswerState, locked: Boolean, onSubmit: () -> Unit) {
    Prompt(ex.prompt)
    SentenceCard { BigText(blankText(ex.sentence, a.text.takeIf { it.isNotBlank() }?.trim(), null)) }
    AnswerField(a, locked, onSubmit)
}

@Composable
fun TransformView(ex: Exercise.Transform, a: AnswerState, locked: Boolean, onSubmit: () -> Unit) {
    Prompt(ex.instruction)
    SentenceCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.weight(1f)) { BigText(richText(ex.source)) }
            if (ex.sourceIsItalian) SpeakButton(ex.source)
        }
    }
    AnswerField(a, locked, onSubmit, minLines = 2, placeholder = if (ex.sourceIsItalian) "Ganzer Satz" else "Ganzer Satz auf Italienisch")
}

@Composable
fun TableView(ex: Exercise.ConjTable, a: AnswerState, locked: Boolean, onSubmit: () -> Unit) {
    val verb = VerbCatalog.get(ex.verbId)
    val requesters = remember { List(6) { FocusRequester() } }
    LaunchedEffect(Unit) { runCatching { requesters[0].requestFocus() } }
    Prompt("Konjugiere – alle sechs Personen.")
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(verb.infinitive, style = MaterialTheme.typography.headlineMedium, color = Palette.Text)
            Text("${ex.tense.label} · ${verb.german}", color = Palette.Green, style = MaterialTheme.typography.labelMedium)
        }
        SpeakButton(verb.infinitive)
    }
    Spacer(Modifier.height(12.dp))
    val results = a.tableResults
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        (0..5).forEach { p ->
            val verdict = results?.get(p)
            val ok = verdict?.let { it != Verdict.WRONG }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(PERSONS[p], modifier = Modifier.width(72.dp), color = Palette.Muted, style = MaterialTheme.typography.titleMedium)
                Column(Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = a.table[p],
                        onValueChange = { if (!locked) a.table[p] = it },
                        modifier = Modifier.fillMaxWidth().focusRequester(requesters[p]),
                        singleLine = true,
                        readOnly = locked,
                        textStyle = MaterialTheme.typography.titleMedium,
                        shape = RoundedCornerShape(12.dp),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.None, autoCorrectEnabled = false,
                            imeAction = if (p < 5) ImeAction.Next else ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions(
                            onNext = { runCatching { requesters[p + 1].requestFocus() } },
                            onDone = { onSubmit() },
                        ),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (ok == null) Palette.Green else if (ok) Palette.Green else Palette.Red,
                            unfocusedBorderColor = when (ok) { null -> Palette.Outline; true -> Palette.Green; false -> Palette.Red },
                            cursorColor = Palette.Green,
                            focusedContainerColor = Palette.Surface, unfocusedContainerColor = Palette.Surface,
                            focusedTextColor = Palette.Text, unfocusedTextColor = Palette.Text,
                        ),
                    )
                    if (verdict != null && verdict != Verdict.CORRECT) Text("→ " + verb.form(ex.tense, p).display, color = Palette.Green, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(start = 4.dp, top = 2.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FindErrorView(ex: Exercise.FindError, a: AnswerState, locked: Boolean) {
    val toks = tokens(ex.sentence)
    Prompt("Tippe auf das falsche Wort.")
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        toks.forEachIndexed { i, t ->
            val isWrong = bareToken(t) == bareToken(ex.wrong)
            val st = when {
                locked && isWrong -> OptionState.RIGHT
                locked && i == a.selected -> OptionState.WRONG
                i == a.selected -> OptionState.SELECTED
                else -> OptionState.IDLE
            }
            Tile(t, st) { if (!locked) a.selected = i }
        }
    }
}

@Composable
fun Tile(text: String, state: OptionState, onClick: () -> Unit) {
    val (bg, border, fg) = when (state) {
        OptionState.IDLE -> Triple(Palette.Surface, Palette.Outline, Palette.Text)
        OptionState.SELECTED -> Triple(Palette.GreenGlow, Palette.Green, Palette.Text)
        OptionState.RIGHT -> Triple(Palette.GreenSoft, Palette.Green, Palette.Green)
        OptionState.WRONG -> Triple(Palette.RedSoft, Palette.Red, Palette.Red)
        OptionState.DIM -> Triple(Color.Transparent, Palette.Outline, Palette.Outline)
    }
    Box(
        Modifier.clip(RoundedCornerShape(12.dp)).background(bg).border(1.5.dp, border, RoundedCornerShape(12.dp))
            .clickable(onClick = onClick).padding(horizontal = 14.dp, vertical = 10.dp)
    ) { Text(text, color = fg, style = MaterialTheme.typography.titleMedium) }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OrderView(ex: Exercise.Order, a: AnswerState, locked: Boolean) {
    val tiles = ex.tiles
    val shuffled = remember(ex.id, a) {
        var s = tiles.indices.shuffled()
        if (tiles.size > 1) while (s == tiles.indices.toList()) s = tiles.indices.shuffled()
        s
    }
    Prompt("Bilde den Satz auf Italienisch.")
    SentenceCard { BigText(richText(ex.german)) }
    FlowRow(
        Modifier.fillMaxWidth().heightIn(min = 112.dp).clip(RoundedCornerShape(16.dp)).border(1.5.dp, Palette.Outline, RoundedCornerShape(16.dp)).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        a.built.forEach { i -> Tile(tiles[i], OptionState.SELECTED) { if (!locked) a.built.remove(i) } }
    }
    Spacer(Modifier.height(20.dp))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        shuffled.forEach { i ->
            val used = i in a.built
            Tile(tiles[i], if (used) OptionState.DIM else OptionState.IDLE) { if (!locked && !used) a.built.add(i) }
        }
    }
}

@Composable
fun CenterMessage(text: String) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text, color = Palette.Muted, textAlign = TextAlign.Center)
    }
}


/** Reading text with speaker and an on-demand German translation. */
@Composable
fun ReadingCard(text: String, de: String?) {
    var showDe by remember(text) { mutableStateOf(false) }
    Card(Modifier.fillMaxWidth(), color = Palette.Surface) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Testo", color = Palette.Green, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                SpeakButton(text, tint = Palette.Green)
            }
            Text(text, color = Palette.Text, style = MaterialTheme.typography.bodyLarge)
            if (de != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    if (showDe) "Übersetzung ausblenden" else "Übersetzung anzeigen",
                    color = Palette.Muted, style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.clickable { showDe = !showDe },
                )
                if (showDe) {
                    Spacer(Modifier.height(4.dp))
                    Text(de, color = Palette.Muted, style = MaterialTheme.typography.bodyMedium)
                }
            }
        }
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
fun BigSpeaker(text: String, autoPlay: Boolean) {
    val speaker = LocalSpeaker.current
    LaunchedEffect(text) { if (autoPlay) speaker?.speak(text) }
    Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
        Box(
            Modifier.size(96.dp).clip(RoundedCornerShape(48.dp)).background(Palette.GreenSoft)
                .border(2.dp, Palette.Green, RoundedCornerShape(48.dp)).clickable { speaker?.speak(text) },
            contentAlignment = Alignment.Center,
        ) { androidx.compose.material3.Icon(SpeakerIcon, "Anhören", tint = Palette.Green, modifier = Modifier.size(44.dp)) }
    }
    Text("Tippe zum erneuten Anhören", color = Palette.Muted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
    Spacer(Modifier.height(20.dp))
}

@Composable
fun ListenView(ex: Exercise.Listen, a: AnswerState, locked: Boolean) {
    val order = remember(ex.id, a) { ex.options.indices.shuffled() }
    Prompt(ex.prompt)
    BigSpeaker(ex.spoken, autoPlay = true)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        order.forEach { i ->
            val st = when {
                locked && i == ex.correct -> OptionState.RIGHT
                locked && i == a.selected -> OptionState.WRONG
                locked -> OptionState.DIM
                i == a.selected -> OptionState.SELECTED
                else -> OptionState.IDLE
            }
            OptionButton(ex.options[i], st, onClick = { if (!locked) a.selected = i })
        }
    }
}

@Composable
fun DictationView(ex: Exercise.Dictation, a: AnswerState, locked: Boolean, onSubmit: () -> Unit) {
    Prompt("Hör zu und schreibe, was du hörst.")
    BigSpeaker(ex.spoken, autoPlay = true)
    AnswerField(a, locked, onSubmit, minLines = 2, placeholder = "Was hörst du?")
}
