package com.italiangrammar.app.ui

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.italiangrammar.app.data.Chapter
import com.italiangrammar.app.data.course.CourseCatalog
import com.italiangrammar.app.logic.Progress
import com.italiangrammar.app.logic.ProgressState
import com.italiangrammar.app.ui.theme.Palette

/** Course overview: levels A1 → C1, units of the active level as a path (same look as "Dein Weg"). */
@Composable
fun CourseScreen(vm: AppViewModel, s: ProgressState) {
    var askUnlock by remember { mutableStateOf<Chapter?>(null) }
    val a1 = CourseCatalog.a1
    val chapters = a1.chapters
    val next = chapters.firstOrNull { Progress.isUnlocked(s, chapters, it) && !Progress.isCompleted(s, it) }
    val due = vm.courseDue(s)
    val learned = s.courseSrs.keys.count { it in com.italiangrammar.app.data.course.CourseCatalog.itemIds }
    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        BackHeader("Kurs", onBack = vm::back)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text("Von A1 bis C1", style = MaterialTheme.typography.headlineLarge, color = Palette.Text)
                Text(
                    "Wörter, Sätze, Hören und kurze Texte – alles zum Alleinüben. Jede Unit verlinkt die passende Grammatik. Der Kurs wächst mit den Updates Stufe für Stufe.",
                    color = Palette.Muted, style = MaterialTheme.typography.bodyMedium,
                )
            }
            item { CourseReviewCard(due, learned) { vm.startCourseReview() } }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${a1.code} · ${a1.title}", style = MaterialTheme.typography.titleLarge, color = Palette.Green, modifier = Modifier.weight(1f))
                    Text("${CourseCatalog.a1.units.sumOf { it.words.size }} Wörter", color = Palette.Muted, style = MaterialTheme.typography.labelMedium)
                }
                Text(a1.description, color = Palette.Muted, style = MaterialTheme.typography.bodyMedium)
            }
            itemsIndexed(chapters, key = { _, c -> c.id }) { i, ch ->
                val unlocked = Progress.isUnlocked(s, chapters, ch)
                PathNode(
                    index = i, chapter = ch, state = s, unlocked = unlocked,
                    current = ch == next, last = i == chapters.lastIndex,
                    onClick = { if (unlocked) vm.push(Screen.ChapterDetail(ch.id)) else askUnlock = ch },
                )
            }
            items(CourseCatalog.levels.drop(1).size) { k ->
                val l = CourseCatalog.levels[k + 1]
                Card(Modifier.fillMaxWidth(), color = Palette.Bg, border = Palette.Outline) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("${l.code} · ${l.title}", style = MaterialTheme.typography.titleMedium, color = Palette.Muted, modifier = Modifier.weight(1f))
                            Text("in Planung", style = MaterialTheme.typography.labelMedium, color = Palette.Locked)
                        }
                        Text(l.description, color = Palette.Locked, style = MaterialTheme.typography.bodyMedium)
                        l.plan?.let { Text("Themen: $it", color = Palette.Locked, style = MaterialTheme.typography.labelMedium) }
                    }
                }
            }
            item {
                Card(Modifier.fillMaxWidth(), color = Palette.SurfaceHigh, onClick = { vm.push(Screen.Sources) }) {
                    Column {
                        Text("Quellen & Lizenz", style = MaterialTheme.typography.titleMedium, color = Palette.Text)
                        Text("Woher die Inhalte stammen", style = MaterialTheme.typography.labelMedium, color = Palette.Muted)
                    }
                }
            }
        }
    }
    askUnlock?.let { ch ->
        AlertDialog(
            onDismissRequest = { askUnlock = null },
            containerColor = Palette.SurfaceHigh,
            title = { Text("Unit überspringen?") },
            text = { Text("„${ch.title}“ ist noch gesperrt. Wenn du das schon kannst, schalte sie direkt frei – dein Fortschritt bleibt erhalten.") },
            confirmButton = { TextButton(onClick = { vm.unlockChapter(ch.id); askUnlock = null; vm.push(Screen.ChapterDetail(ch.id)) }) { Text("Freischalten", color = Palette.Green) } },
            dismissButton = { TextButton(onClick = { askUnlock = null }) { Text("Abbrechen", color = Palette.Muted) } },
        )
    }
}

@Composable
fun SourcesScreen(vm: AppViewModel) {
    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        BackHeader("Quellen & Lizenz", onBack = vm::back)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Card(Modifier.fillMaxWidth(), color = Palette.SurfaceHigh, border = Palette.Green) {
                    Column {
                        Text("Kurs A1", style = MaterialTheme.typography.titleMedium, color = Palette.Green)
                        Spacer(Modifier.height(4.dp))
                        Text("Spunti: Italiano elementare 1", style = MaterialTheme.typography.titleLarge, color = Palette.Text)
                        Text(CourseCatalog.ATTRIBUTION, style = MaterialTheme.typography.bodyLarge, color = Palette.Text)
                        Spacer(Modifier.height(6.dp))
                        Text("Daniel Leisawitz & Daniela Viale, Muhlenberg College (Allentown, Pennsylvania).", color = Palette.Muted, style = MaterialTheme.typography.bodyMedium)
                        Text("https://open.muhlenberg.pub/italiano-elementare-1/", color = Palette.Green, style = MaterialTheme.typography.bodyMedium)
                        Text("Lizenz: Creative Commons Attribution-NonCommercial-ShareAlike (CC BY-NC-SA).", color = Palette.Muted, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
            item {
                Text("Was ist übernommen, was ist neu?", style = MaterialTheme.typography.titleMedium, color = Palette.Text)
                Text(
                    "Seit v1.4 folgen die sechs Units dem Buch Spunti: Italiano elementare 1 (Unità 1–6, Fassung als PDF) Kapitel für Kapitel: " +
                        "Wortschatz, Konjugationstabellen, Regeln und Beispielsätze stammen aus den Buchkapiteln (L'alfabeto, La pronuncia, I pronomi e il verbo «essere», I numeri, Dare del tu e dare del Lei, Gli articoli, Le espressioni utili per ordinare, I sostantivi plurali, Il verbo «piacere»; Unità 2–6: Le parole interrogative, Gli aggettivi, Buono/bello/bravo/bene, Le esclamazioni, avere, stagioni/mesi/giorni, corsi, Verben auf -are/-ere/-ire, L'ora, fare/andare/uscire, irreguläre Verben, Le case, Gli aggettivi possessivi, Le famiglie, Le preposizioni, Il passato prossimo, Gli avverbi di tempo, In vacanza, Le feste). " +
                        "Die deutschen Erklärungen und Übersetzungen, die Übungen und die Lesetexte „Al bar“, „Una piccola città“, „Il mio anno all'università“, „Un fine settimana al mare“ und „Le feste in Italia“ sind eigene Arbeit. " +
                        "„Davide e la sua settimana“, „Sara e Valeria“ und „Amadou“ sind gekürzte Texte der Buchautoren. " +
                        "Alles steht – wie das Original – unter CC BY-NC-SA 4.0 und ist nur für nichtkommerzielle Nutzung gedacht.",
                    color = Palette.Muted, style = MaterialTheme.typography.bodyMedium,
                )
            }
            item {
                Text("Nicht enthalten", style = MaterialTheme.typography.titleMedium, color = Palette.Text)
                Text(
                    "Partner-Dialoge und Klassenaktivitäten, Bilder, Audio/Video, die interaktiven H5P-Übungen des Online-Buchs (im PDF nicht enthalten), Lieder, Filme und Artikel Dritter (z. B. Umberto Eco, Mondadori, L'Espresso) sind nicht Teil der App. Die Lerneinheiten zu Unità 1–6 ersetzen die Buchübungen durch eigene Solo-Übungen.",
                    color = Palette.Muted, style = MaterialTheme.typography.bodyMedium,
                )
            }
            item {
                Text("Geplant für die höheren Stufen", style = MaterialTheme.typography.titleMedium, color = Palette.Text)
                Text(
                    "A2: Spunti: Italiano elementare 2 · B1: Spunti: Italiano intermedio 1, Torniamo a tavola! (M. Masterson, UMass Amherst) und D'accordo! (Blum & Gemmani, Univ. of Iowa) für die Grammatik · B2: Spunti: Italiano intermedio 2 · B2–C1: Perfetto! (A. Iacovella, Yale). " +
                        "Die jeweilige Quelle und Lizenz wird hier ergänzt, sobald die Stufe erscheint.",
                    color = Palette.Muted, style = MaterialTheme.typography.bodyMedium,
                )
            }
            item {
                Text("Die Grammatik-Kapitel, Konjugationstrainer und Regelkarten der App sind eigene Inhalte.", color = Palette.Locked, style = MaterialTheme.typography.labelMedium)
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

/** "Wiederholen": quick round of the due course items (words and sentences from all units so far). */
@Composable
fun CourseReviewCard(due: Int, learned: Int, onClick: () -> Unit) {
    Card(
        Modifier.fillMaxWidth(), color = if (due > 0) Palette.GreenSoft else Palette.Surface,
        border = if (due > 0) Palette.Green else null, onClick = { if (due > 0) onClick() },
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("🔁", style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Wiederholen", style = MaterialTheme.typography.titleMedium, color = Palette.Text)
                Text(
                    when {
                        due > 0 -> "$due fällig – kurze Runde mit Wörtern & Sätzen aus deinen Lektionen"
                        learned > 0 -> "alles erledigt – $learned Einträge im Gedächtnis-Plan"
                        else -> "Hier erscheint, was du gelernt hast – im richtigen Abstand."
                    },
                    style = MaterialTheme.typography.labelMedium, color = if (due > 0) Palette.Green else Palette.Muted,
                )
            }
            if (due > 0) Text("$due", style = MaterialTheme.typography.headlineMedium, color = Palette.Green)
        }
    }
}
