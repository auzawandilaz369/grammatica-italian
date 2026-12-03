package com.italiangrammar.app.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.italiangrammar.app.data.Chapter
import com.italiangrammar.app.logic.Progress
import com.italiangrammar.app.logic.ProgressState
import com.italiangrammar.app.ui.theme.Palette

@Composable
fun HomeScreen(vm: AppViewModel, s: ProgressState) {
    val today = vm.clock.today()
    val due = vm.dueCards(s).size
    var askUnlock by remember { mutableStateOf<Chapter?>(null) }
    val (inLevel, need) = Progress.levelProgress(s.xp)
    val level = Progress.level(s.xp)
    val nextChapter = vm.chapters.firstOrNull { Progress.isUnlocked(s, vm.chapters, it) && !Progress.isCompleted(s, it) }

    LazyColumn(
        Modifier.fillMaxSize().systemBarsPadding(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    buildAnnotatedString {
                        append("Grammatica")
                        withStyle(SpanStyle(color = Palette.Green)) { append("!") }
                    },
                    style = MaterialTheme.typography.headlineLarge, color = Palette.Text, modifier = Modifier.weight(1f),
                )
                val streak = Progress.visibleStreak(s, today)
                val doneToday = Progress.doneToday(s, today)
                Box(
                    Modifier.clip(RoundedCornerShape(14.dp))
                        .background(if (doneToday) Palette.Orange.copy(alpha = 0.18f) else Palette.Surface)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("🔥 $streak", color = if (doneToday) Palette.Orange else Palette.Muted, style = MaterialTheme.typography.titleMedium)
                }
                Spacer(Modifier.width(8.dp))
                Box(
                    Modifier.clip(RoundedCornerShape(14.dp)).background(Palette.Surface)
                        .clickable { vm.push(Screen.Settings) }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text("⚙", color = Palette.Muted, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Livello $level", style = MaterialTheme.typography.titleMedium, color = Palette.Text)
                        Text("  · ${Progress.levelTitle(level)}", color = Palette.Green, style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                        Text("${s.xp} XP", color = Palette.Gold, style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(10.dp))
                    ProgressBar(inLevel / need.toFloat(), height = 10.dp)
                    Spacer(Modifier.height(6.dp))
                    Text("Noch ${need - inLevel} XP bis Livello ${level + 1}", color = Palette.Muted, style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionTile("🔁", "Wiederholen", if (due > 0) "$due fällig" else "alles erledigt", Modifier.weight(1f), highlight = due > 0) {
                    if (due > 0) vm.startReview()
                }
                ActionTile("⚡", "Blitzrunde", if (s.blitzBest > 0) "Rekord ${s.blitzBest}" else "60 Sekunden", Modifier.weight(1f)) {
                    vm.push(Screen.Blitz())
                }
            }
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                ActionTile("🧩", "Konjugation", "frei trainieren", Modifier.weight(1f)) { vm.push(Screen.TrainerSetup) }
                ActionTile("📖", "Regeln", "nachschlagen", Modifier.weight(1f)) { vm.push(Screen.RulesList) }
            }
        }
        item {
            val units = com.italiangrammar.app.data.course.CourseCatalog.units
            val doneUnits = units.count { Progress.isCompleted(s, it.chapter) }
            val nextUnit = units.firstOrNull { !Progress.isCompleted(s, it.chapter) }
            Card(Modifier.fillMaxWidth(), color = Palette.GreenSoft, border = Palette.Green, onClick = { vm.push(Screen.Course) }) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🎓", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Kurs A1 → C1", style = MaterialTheme.typography.titleMedium, color = Palette.Text)
                            Text(
                                if (nextUnit == null) "Alle A1-Units geschafft" else "A1 · Unit ${nextUnit.number}: ${nextUnit.chapter.title}",
                                style = MaterialTheme.typography.labelMedium, color = Palette.Green,
                            )
                        }
                        Text("$doneUnits/${units.size}", color = Palette.Muted, style = MaterialTheme.typography.labelLarge)
                    }
                    Spacer(Modifier.height(10.dp))
                    ProgressBar(if (units.isEmpty()) 0f else doneUnits / units.size.toFloat(), height = 8.dp)
                    val courseDue = vm.courseDue(s)
                    if (courseDue > 0) {
                        Spacer(Modifier.height(10.dp))
                        Row(
                            Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Palette.Bg).clickable { vm.startCourseReview() }.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text("🔁", style = MaterialTheme.typography.titleMedium)
                            Spacer(Modifier.width(10.dp))
                            Text("Wiederholen", style = MaterialTheme.typography.titleMedium, color = Palette.Text, modifier = Modifier.weight(1f))
                            Text("$courseDue fällig", style = MaterialTheme.typography.labelLarge, color = Palette.Green)
                        }
                    }
                }
            }
        }
        item {
            Spacer(Modifier.height(8.dp))
            Text("Dein Weg", style = MaterialTheme.typography.titleLarge, color = Palette.Text)
        }
        itemsIndexed(vm.chapters, key = { _, c -> c.id }) { i, ch ->
            val unlocked = Progress.isUnlocked(s, vm.chapters, ch)
            PathNode(
                index = i, chapter = ch, state = s, unlocked = unlocked,
                current = ch == nextChapter, last = i == vm.chapters.lastIndex,
                onClick = { if (unlocked) vm.push(Screen.ChapterDetail(ch.id)) else askUnlock = ch },
            )
        }
        item {
            Card(Modifier.fillMaxWidth(), color = Palette.Bg, border = Palette.Outline) {
                Column {
                    Text("Demnächst", style = MaterialTheme.typography.titleMedium, color = Palette.Muted)
                    Text("Pronomen · ci & ne · Condizionale · Imperativo · Trapassato · Congiuntivo · Passato remoto · Passiv", color = Palette.Locked, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(6.dp))
                    Text("Quellen & Lizenz", color = Palette.Muted, style = MaterialTheme.typography.labelMedium, modifier = Modifier.clickable { vm.push(Screen.Sources) })
                }
            }
        }
    }

    askUnlock?.let { ch ->
        AlertDialog(
            onDismissRequest = { askUnlock = null },
            containerColor = Palette.SurfaceHigh,
            title = { Text("Kapitel überspringen?") },
            text = { Text("„${ch.title}“ ist noch gesperrt. Wenn du das schon kannst, schalte es direkt frei – dein bisheriger Fortschritt bleibt erhalten.") },
            confirmButton = {
                TextButton(onClick = { vm.unlockChapter(ch.id); askUnlock = null; vm.push(Screen.ChapterDetail(ch.id)) }) {
                    Text("Freischalten", color = Palette.Green)
                }
            },
            dismissButton = { TextButton(onClick = { askUnlock = null }) { Text("Abbrechen", color = Palette.Muted) } },
        )
    }
}

@Composable
fun ActionTile(icon: String, title: String, sub: String, modifier: Modifier = Modifier, highlight: Boolean = false, onClick: () -> Unit) {
    Card(modifier, color = if (highlight) Palette.GreenSoft else Palette.Surface, border = if (highlight) Palette.Green else null, onClick = onClick) {
        Column {
            Text(icon, style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.height(6.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = Palette.Text)
            Text(sub, style = MaterialTheme.typography.labelMedium, color = if (highlight) Palette.Green else Palette.Muted)
        }
    }
}

@Composable
fun PathNode(index: Int, chapter: Chapter, state: ProgressState, unlocked: Boolean, current: Boolean, last: Boolean, onClick: () -> Unit) {
    val done = Progress.isCompleted(state, chapter)
    val passed = Progress.stepsPassed(state, chapter)
    val pulse = rememberInfiniteTransition(label = "pulse")
    val scale by pulse.animateFloat(1f, 1.08f, infiniteRepeatable(tween(900), RepeatMode.Reverse), label = "s")
    Column {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(56.dp).scale(if (current) scale else 1f).clip(CircleShape)
                .background(
                    when {
                        done -> Palette.Green
                        current -> Palette.GreenSoft
                        unlocked -> Palette.SurfaceHigh
                        else -> Palette.Surface
                    }
                )
                .border(2.dp, if (current) Palette.Green else if (unlocked) Palette.Outline else Palette.Surface, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            when {
                done -> Icon(Icons.Filled.Check, null, tint = Palette.Bg)
                !unlocked -> Icon(Icons.Filled.Lock, null, tint = Palette.Locked, modifier = Modifier.size(20.dp))
                else -> Text("${index + 1}", color = if (current) Palette.Green else Palette.Text, style = MaterialTheme.typography.titleLarge)
            }
        }
        Spacer(Modifier.width(14.dp))
        Card(
            Modifier.weight(1f),
            color = if (current) Palette.SurfaceHigh else Palette.Surface,
            border = if (current) Palette.Green else null,
            onClick = onClick,
        ) {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(chapter.title, style = MaterialTheme.typography.titleMedium, color = if (unlocked) Palette.Text else Palette.Locked, modifier = Modifier.weight(1f))
                    Text(chapter.level, style = MaterialTheme.typography.labelMedium, color = Palette.Muted)
                }
                Text(chapter.subtitle, style = MaterialTheme.typography.bodyMedium, color = Palette.Muted)
                if (unlocked) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressBar(passed / chapter.steps.size.toFloat(), Modifier.weight(1f), height = 6.dp)
                        Spacer(Modifier.width(10.dp))
                        if (done) Stars(Progress.chapterStars(state, chapter), 14)
                        else Text("$passed/${chapter.steps.size}", color = Palette.Muted, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }
    }
    if (!last) Box(Modifier.padding(start = 27.dp, top = 6.dp).width(2.dp).height(10.dp).background(if (done) Palette.Green else Palette.Outline))
    }
}

@Composable
fun Stars(n: Int, sizeSp: Int = 16) {
    Text(
        buildAnnotatedString {
            repeat(3) { i -> withStyle(SpanStyle(color = if (i < n) Palette.Gold else Palette.Locked)) { append("★") } }
        },
        style = MaterialTheme.typography.labelMedium.copy(fontSize = androidx.compose.ui.unit.TextUnit(sizeSp.toFloat(), androidx.compose.ui.unit.TextUnitType.Sp)),
    )
}
