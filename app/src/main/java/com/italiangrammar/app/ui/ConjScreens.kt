package com.italiangrammar.app.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.italiangrammar.app.data.Tense
import com.italiangrammar.app.data.VerbGroup
import com.italiangrammar.app.logic.AnswerChecker
import com.italiangrammar.app.logic.ConjQuestion
import com.italiangrammar.app.logic.ConjQuiz
import com.italiangrammar.app.logic.Session
import com.italiangrammar.app.logic.Verdict
import com.italiangrammar.app.ui.theme.Palette
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrainerSetupScreen(vm: AppViewModel, s: com.italiangrammar.app.logic.ProgressState) {
    val groups = com.italiangrammar.app.logic.Progress.unlockedGroups(s, vm.chapters)
    val tenses = com.italiangrammar.app.logic.Progress.unlockedTenses(s, vm.chapters)
    val selGroups = remember { mutableStateListOf<VerbGroup>().apply { addAll(groups) } }
    val selTenses = remember { mutableStateListOf<Tense>().apply { addAll(tenses) } }
    var count by remember { mutableIntStateOf(15) }

    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        BackHeader("Konjugationstrainer", onBack = vm::back)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
            if (tenses.isEmpty()) {
                Spacer(Modifier.height(24.dp))
                Text("Schließe den ersten Schritt von „Präsens – regelmäßig“ ab, dann geht's hier los.", color = Palette.Muted, style = MaterialTheme.typography.bodyLarge)
                return@Column
            }
            Text("Zeiten", style = MaterialTheme.typography.titleMedium, color = Palette.Text)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Tense.entries.forEach { t ->
                    val open = t in tenses
                    Tile(if (open) t.label else "🔒 ${t.label}", if (!open) OptionState.DIM else if (t in selTenses) OptionState.SELECTED else OptionState.IDLE) {
                        if (open) { if (t in selTenses) selTenses.remove(t) else selTenses.add(t) }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Verben", style = MaterialTheme.typography.titleMedium, color = Palette.Text)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VerbGroup.entries.forEach { g ->
                    val open = g in groups
                    Tile(if (open) g.label else "🔒 ${g.label}", if (!open) OptionState.DIM else if (g in selGroups) OptionState.SELECTED else OptionState.IDLE) {
                        if (open) { if (g in selGroups) selGroups.remove(g) else selGroups.add(g) }
                    }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Anzahl", style = MaterialTheme.typography.titleMedium, color = Palette.Text)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(10, 15, 25).forEach { n -> Tile("$n", if (n == count) OptionState.SELECTED else OptionState.IDLE) { count = n } }
            }
            Spacer(Modifier.height(20.dp))
            Text("Neue Zeiten und Verbgruppen schaltest du auf dem Lernweg frei. Falsche Formen landen automatisch in „Wiederholen“.", color = Palette.Muted, style = MaterialTheme.typography.bodyMedium)
        }
        Column(Modifier.padding(16.dp)) {
            PrimaryButton("Start", { vm.startTrainer(selGroups.toSet(), selTenses.toSet(), count) }, enabled = selGroups.isNotEmpty() && selTenses.isNotEmpty())
        }
    }
}

@Composable
fun ConjPromptCard(q: ConjQuestion) {
    Card(Modifier.fillMaxWidth()) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(q.tense.label.uppercase(), color = Palette.Green, style = MaterialTheme.typography.labelMedium)
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(q.verb.infinitive, style = MaterialTheme.typography.headlineMedium, color = Palette.Text)
                SpeakButton(q.verb.infinitive)
            }
            Text(q.verb.german, color = Palette.Muted, style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(14.dp))
            Text(q.pronoun, style = MaterialTheme.typography.headlineLarge.copy(fontSize = 36.sp), color = Palette.Gold)
        }
    }
}

@Composable
fun DrillScreen(vm: AppViewModel, mode: DrillMode, questions: List<ConjQuestion>, nonce: Long) {
    val session = remember(nonce) { Session(questions, { it.key }, baseXp = 5) }
    var tick by remember(nonce) { mutableIntStateOf(0) }
    var feedback by remember(nonce) { mutableStateOf<Feedback?>(null) }
    val haptic = LocalHapticFeedback.current
    val q = remember(tick) { session.current }
    if (q == null) {
        LaunchedEffect(nonce) {
            vm.finishDrill(mode, session.ratio, session.xp, session.bestCombo, if (mode == DrillMode.TRAINER) Screen.TrainerSetup else null)
        }
        return
    }
    val answer = remember(tick) { AnswerState() }
    fun check() {
        val r = AnswerChecker.check(answer.text, q.accepted)
        val first = !session.isRetry(q)
        val gained = session.answer(r.isCorrect)
        if (first) vm.drillFirstAnswer(mode, q, r.isCorrect)
        haptic.performHapticFeedback(if (r.isCorrect) HapticFeedbackType.Confirm else HapticFeedbackType.Reject)
        feedback = Feedback(
            r.isCorrect, r.verdict == Verdict.CORRECT_ACCENT,
            solution = "${q.pronoun} ${q.form.display}",
            explain = if (r.isCorrect) null else "${q.verb.infinitive} · ${q.tense.label}",
            speak = q.form.main, xp = gained,
        )
    }
    Column(Modifier.fillMaxSize().systemBarsPadding().imePadding()) {
        SessionTopBar(session.progress, session.combo, onClose = vm::back)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp)) {
            Text(if (mode == DrillMode.REVIEW) "Wiederholen" else "Konjugationstrainer", color = Palette.Muted, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(12.dp))
            ConjPromptCard(q)
            Spacer(Modifier.height(20.dp))
            AnswerField(answer, locked = feedback != null, onSubmit = { if (answer.text.isNotBlank() && feedback == null) check() })
        }
        BottomArea(feedback, answer.text.isNotBlank(), ::check, onNext = { session.next(); feedback = null; tick++ })
    }
}

@Composable
fun BlitzScreen(vm: AppViewModel, nonce: Long, best: Int) {
    val pool = remember(nonce) { vm.blitzPool() }
    if (pool.isEmpty()) {
        Column(Modifier.fillMaxSize().systemBarsPadding()) {
            BackHeader("Blitzrunde", onBack = vm::back)
            Text(
                "Die Blitzrunde startet, sobald du den ersten Schritt von „Präsens – regelmäßig“ geschafft hast.",
                color = Palette.Muted, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(20.dp),
            )
        }
        return
    }
    val haptic = LocalHapticFeedback.current
    var countdown by remember(nonce) { mutableIntStateOf(3) }
    var score by remember(nonce) { mutableIntStateOf(0) }
    var combo by remember(nonce) { mutableIntStateOf(0) }
    var bestCombo by remember(nonce) { mutableIntStateOf(0) }
    var question by remember(nonce) { mutableStateOf(ConjQuiz.questions(pool, 1).first()) }
    var options by remember(nonce) { mutableStateOf(ConjQuiz.options(question)) }
    var picked by remember(nonce) { mutableStateOf<String?>(null) }
    val timeLeft = remember(nonce) { Animatable(1f) }
    val shake = remember(nonce) { Animatable(0f) }
    var finished by remember(nonce) { mutableStateOf(false) }

    LaunchedEffect(nonce) {
        while (countdown > 0) { delay(700); countdown-- }
        timeLeft.animateTo(0f, tween(60_000, easing = LinearEasing))
        finished = true
        vm.finishBlitz(score, bestCombo)
    }
    LaunchedEffect(picked) {
        val p = picked ?: return@LaunchedEffect
        if (p == question.form.main) delay(180) else {
            shake.animateTo(0f, androidx.compose.animation.core.keyframes {
                durationMillis = 300; -14f at 50; 14f at 110; -10f at 170; 8f at 230; 0f at 300
            })
            delay(450)
        }
        if (!finished) {
            var next = ConjQuiz.questions(pool, 1).first()
            if (pool.size > 1) while (next.key == question.key) next = ConjQuiz.questions(pool, 1).first()
            question = next
            options = ConjQuiz.options(next)
            picked = null
        }
    }

    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        BackHeader("Blitzrunde", onBack = vm::back) {
            Text("Rekord $best", color = Palette.Muted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(end = 16.dp))
        }
        if (countdown > 0) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("$countdown", style = MaterialTheme.typography.headlineLarge.copy(fontSize = 120.sp), color = Palette.Green)
            }
            return@Column
        }
        Column(Modifier.padding(horizontal = 20.dp)) {
            ProgressBar(timeLeft.value, height = 10.dp, color = if (timeLeft.value < 0.2f) Palette.Red else Palette.Green)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("${(timeLeft.value * 60).roundToInt()} s", color = Palette.Muted, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                ComboBadge(combo)
                Spacer(Modifier.padding(4.dp))
                Text("$score", color = Palette.Gold, style = MaterialTheme.typography.headlineMedium)
            }
        }
        Spacer(Modifier.height(12.dp))
        Box(Modifier.padding(horizontal = 20.dp).offset(x = shake.value.dp)) { ConjPromptCard(question) }
        Spacer(Modifier.weight(1f))
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            options.chunked(2).forEach { rowOpts ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowOpts.forEach { opt ->
                        val st = when {
                            picked == null -> OptionState.IDLE
                            opt == question.form.main -> OptionState.RIGHT
                            opt == picked -> OptionState.WRONG
                            else -> OptionState.DIM
                        }
                        OptionButton(opt, st, modifier = Modifier.weight(1f), onClick = {
                            if (picked == null && !finished) {
                                picked = opt
                                if (opt == question.form.main) {
                                    score++; combo++; bestCombo = maxOf(bestCombo, combo)
                                    haptic.performHapticFeedback(HapticFeedbackType.Confirm)
                                } else {
                                    combo = 0
                                    haptic.performHapticFeedback(HapticFeedbackType.Reject)
                                }
                            }
                        })
                    }
                }
            }
        }
    }
}

@Composable
fun ResultScreen(vm: AppViewModel, d: ResultData) {
    val starAnims = remember(d) { List(3) { Animatable(0f) } }
    val xpAnim = remember(d) { Animatable(0f) }
    LaunchedEffect(d) {
        delay(250)
        repeat(d.stars) { i ->
            starAnims[i].animateTo(1f, androidx.compose.animation.core.spring(dampingRatio = 0.45f, stiffness = 300f))
        }
        xpAnim.animateTo(d.xp.toFloat(), tween(700))
    }
    Box(Modifier.fillMaxSize()) {
        if (d.stars == 3 || d.record) Confetti(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize().systemBarsPadding().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.weight(0.6f))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
                (0..2).forEach { i ->
                    val v = starAnims[i].value
                    val sizeSp = if (i == 1) 76 else 60
                    Box(contentAlignment = Alignment.Center) {
                        Text("★", fontSize = sizeSp.sp, color = Palette.Locked)
                        Text("★", fontSize = (sizeSp * v).sp, color = Palette.Gold)
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(d.title, style = MaterialTheme.typography.headlineLarge, color = if (d.stars > 0 || d.record) Palette.Green else Palette.Text, textAlign = TextAlign.Center)
            Spacer(Modifier.height(8.dp))
            Text(d.subtitle, style = MaterialTheme.typography.bodyLarge, color = Palette.Muted, textAlign = TextAlign.Center)
            Spacer(Modifier.height(28.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (d.score != null) StatChip("⚡", "${d.score}", "Punkte", Modifier.weight(1f), Palette.Gold)
                if (d.ratio != null) StatChip("🎯", "${(d.ratio * 100).roundToInt()} %", "1. Versuch", Modifier.weight(1f))
                StatChip("✨", "+${xpAnim.value.roundToInt()}", "XP", Modifier.weight(1f), Palette.Gold)
                StatChip("🔥", "${d.bestCombo}", "Beste Combo", Modifier.weight(1f), Palette.Orange)
            }
            Spacer(Modifier.weight(1f))
            PrimaryButton(d.continueLabel, { vm.continueTo(d.continueTo) })
            if (d.retry != null) {
                Spacer(Modifier.height(10.dp))
                SecondaryButton("Nochmal", { vm.replaceTop(vm.fresh(d.retry)) })
            }
        }
    }
}
