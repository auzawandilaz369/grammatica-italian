package com.italiangrammar.app.ui

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.unit.dp
import com.italiangrammar.app.data.Catalog
import com.italiangrammar.app.data.course.CourseCatalog
import com.italiangrammar.app.data.course.CourseUnit
import com.italiangrammar.app.logic.Progress
import com.italiangrammar.app.logic.ProgressReset
import com.italiangrammar.app.logic.ProgressState
import com.italiangrammar.app.ui.theme.Palette

/** What the user asked to reset. The confirmation is always two steps, never automatic. */
data class ResetRequest(val kind: ResetKind, val unit: CourseUnit? = null)

enum class ResetKind { Course, Unit, Grammar, All }

@Composable
fun SettingsScreen(vm: AppViewModel, s: ProgressState) {
    var request by remember { mutableStateOf<ResetRequest?>(null) }
    var step by remember { mutableStateOf(1) }
    var pickUnit by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        BackHeader("Einstellungen", onBack = vm::back)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Fortschritt zurücksetzen", style = MaterialTheme.typography.headlineMedium, color = Palette.Text)
                Text(
                    "Nur du löst das aus – nichts wird von allein gelöscht. Die App merkt sich danach weiterhin dieselben Speicherplätze, nur die Werte werden geleert.",
                    color = Palette.Muted, style = MaterialTheme.typography.bodyMedium,
                )
            }
            item {
                ResetOption(
                    title = "Eine Kurs-Unit zurücksetzen",
                    sub = "Wörter, Schritte und Wiederholungen dieser Unit. Der Rest bleibt.",
                    onClick = { pickUnit = true },
                )
            }
            item {
                ResetOption(
                    title = "Ganzen Kurs zurücksetzen",
                    sub = "Alle Units (A1–C1) und der Wort-Wiederholungsplan. Grammatik, XP und Serie bleiben.",
                    onClick = { request = ResetRequest(ResetKind.Course); step = 1 },
                )
            }
            item {
                ResetOption(
                    title = "Grammatik-Fortschritt zurücksetzen",
                    sub = "Die zehn Grammatik-Kapitel, ihre Sterne und die Verb-Wiederholungskarten. Der Kurs bleibt.",
                    onClick = { request = ResetRequest(ResetKind.Grammar); step = 1 },
                )
            }
            item {
                ResetOption(
                    title = "Alles zurücksetzen",
                    sub = "Kurs, Grammatik, Wiederholungen, XP, Serie, Blitzrekord – ein leerer Start.",
                    danger = true,
                    onClick = { request = ResetRequest(ResetKind.All); step = 1 },
                )
            }
            item {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Die Identität der App und die gespeicherten Schlüssel ändern sich nicht. Ein Zurücksetzen lässt sich nicht rückgängig machen.",
                    color = Palette.Locked, style = MaterialTheme.typography.labelMedium,
                )
                Spacer(Modifier.height(24.dp))
            }
        }
    }

    if (pickUnit) {
        AlertDialog(
            onDismissRequest = { pickUnit = false },
            containerColor = Palette.SurfaceHigh,
            title = { Text("Welche Unit?", color = Palette.Text) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Nur Units mit Fortschritt kannst du zurücksetzen.", color = Palette.Muted, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(4.dp))
                    CourseCatalog.units.forEach { u ->
                        val passed = Progress.stepsPassed(s, u.chapter)
                        val has = passed > 0 || u.id in s.manualUnlocks || s.courseSrs.keys.any { ProgressReset.belongsToUnit(it, u.id) }
                        Card(
                            Modifier.fillMaxWidth(),
                            color = if (has) Palette.Surface else Palette.Bg,
                            onClick = if (has) ({ pickUnit = false; request = ResetRequest(ResetKind.Unit, u); step = 1 }) else null,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text("Unit ${u.number}: ${u.chapter.title}", style = MaterialTheme.typography.titleMedium, color = if (has) Palette.Text else Palette.Locked)
                                    Text(
                                        if (has) "$passed von ${u.chapter.steps.size} Schritten" else "noch kein Fortschritt",
                                        style = MaterialTheme.typography.labelMedium, color = Palette.Muted,
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { pickUnit = false }) { Text("Abbrechen", color = Palette.Muted) } },
        )
    }

    request?.let { req ->
        ResetConfirmDialog(
            request = req,
            step = step,
            onCancel = { request = null; step = 1 },
            onAdvance = { step = 2 },
            onConfirm = {
                val units = CourseCatalog.units
                val grammar = Catalog.chapters
                vm.resetProgress { cur ->
                    when (req.kind) {
                        ResetKind.Course -> ProgressReset.resetCourse(cur, units)
                        ResetKind.Unit -> ProgressReset.resetUnit(cur, req.unit!!)
                        ResetKind.Grammar -> ProgressReset.resetGrammar(cur, grammar)
                        ResetKind.All -> ProgressReset.resetAll(cur, units, grammar)
                    }
                }
                request = null
                step = 1
            },
        )
    }
}

@Composable
fun ResetOption(title: String, sub: String, danger: Boolean = false, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth(), color = if (danger) Palette.RedSoft else Palette.Surface, border = if (danger) Palette.Red else null, onClick = onClick) {
        Column {
            Text(title, style = MaterialTheme.typography.titleMedium, color = if (danger) Palette.Red else Palette.Text)
            Text(sub, style = MaterialTheme.typography.bodyMedium, color = Palette.Muted)
        }
    }
}

/** Type-free two-step confirmation, danger style. Step 1 = what happens, step 2 = irreversible. */
@Composable
fun ResetConfirmDialog(request: ResetRequest, step: Int, onCancel: () -> Unit, onAdvance: () -> Unit, onConfirm: () -> Unit) {
    val (title, body) = resetCopy(request, step)
    AlertDialog(
        onDismissRequest = onCancel,
        containerColor = Palette.SurfaceHigh,
        title = { Text(title, color = if (step == 2) Palette.Red else Palette.Text) },
        text = { Text(body, color = Palette.Muted, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            TextButton(onClick = if (step == 1) onAdvance else onConfirm) {
                Text(if (step == 1) "Weiter" else "Jetzt zurücksetzen", color = Palette.Red)
            }
        },
        dismissButton = { TextButton(onClick = onCancel) { Text("Abbrechen", color = Palette.Muted) } },
    )
}

fun resetCopy(request: ResetRequest, step: Int): Pair<String, String> {
    val what = when (request.kind) {
        ResetKind.Course -> "den ganzen Kurs (alle Units und den Wort-Wiederholungsplan)"
        ResetKind.Unit -> "Unit ${request.unit?.number}: „${request.unit?.chapter?.title}“ (Schritte, Sterne und ihre Wiederholungen)"
        ResetKind.Grammar -> "den Grammatik-Fortschritt (Kapitel, Sterne und Verb-Karten)"
        ResetKind.All -> "wirklich alles (Kurs, Grammatik, XP, Serie, Rekorde)"
    }
    return if (step == 1) {
        "Zurücksetzen?" to "Damit löschst du $what. Alles andere bleibt unberührt. Als Nächstes musst du das noch einmal bestätigen."
    } else {
        "Wirklich unwiderruflich löschen?" to "Das lässt sich nicht rückgängig machen. Tippe nur „Jetzt zurücksetzen“, wenn du $what wirklich leeren willst."
    }
}


/** Shown as a card so screenshots can capture the two-step confirmation (AlertDialog is a separate window). */
@Composable
fun ResetConfirmPreview(request: ResetRequest, step: Int) {
    val (title, body) = resetCopy(request, step)
    Box(Modifier.fillMaxSize().background(Palette.Bg)) {
        Column(Modifier.padding(20.dp)) {
            Text("Einstellungen", style = MaterialTheme.typography.titleLarge, color = Palette.Muted)
        }
        Box(Modifier.fillMaxSize().background(Palette.Bg.copy(alpha = 0.72f)), contentAlignment = androidx.compose.ui.Alignment.Center) {
            Card(Modifier.padding(horizontal = 24.dp).fillMaxWidth(), color = Palette.SurfaceHigh, border = if (step == 2) Palette.Red else Palette.Outline) {
                Column {
                    Text(title, style = MaterialTheme.typography.titleLarge, color = if (step == 2) Palette.Red else Palette.Text)
                    Spacer(Modifier.height(10.dp))
                    Text(body, style = MaterialTheme.typography.bodyMedium, color = Palette.Muted)
                    Spacer(Modifier.height(20.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                        Text("Abbrechen", color = Palette.Muted, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.width(20.dp))
                        Text(if (step == 1) "Weiter" else "Jetzt zurücksetzen", color = Palette.Red, style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}
