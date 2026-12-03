package com.italiangrammar.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.italiangrammar.app.data.Catalog
import com.italiangrammar.app.data.Chapter
import com.italiangrammar.app.data.RuleBlock
import com.italiangrammar.app.data.isTeaching
import com.italiangrammar.app.logic.Progress
import com.italiangrammar.app.logic.ProgressState
import com.italiangrammar.app.ui.theme.Palette

@Composable
fun BackHeader(title: String, onBack: () -> Unit, trailing: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Zurück", tint = Palette.Text) }
        Text(title, style = MaterialTheme.typography.titleLarge, color = Palette.Text, modifier = Modifier.weight(1f))
        trailing()
    }
}

@Composable
fun ChapterScreen(vm: AppViewModel, ch: Chapter, s: ProgressState) {
    val passed = Progress.stepsPassed(s, ch)
    val done = Progress.isCompleted(s, ch)
    val number = vm.chapters.indexOf(ch) + 1
    val unit = com.italiangrammar.app.data.course.CourseCatalog.unit(ch.id)
    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        BackHeader(if (unit != null) "Kurs ${ch.level} · Unit ${unit.number}" else "Kapitel $number", onBack = vm::back)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Text(ch.title, style = MaterialTheme.typography.headlineLarge, color = Palette.Text)
                if (unit != null) Text("«${unit.motto}»", color = Palette.Green, style = MaterialTheme.typography.titleMedium)
                Text("${ch.level} · ${ch.subtitle}", color = Palette.Muted, style = MaterialTheme.typography.bodyMedium)
                if (done) { Spacer(Modifier.height(6.dp)); Stars(Progress.chapterStars(s, ch), 22) }
                Spacer(Modifier.height(8.dp))
            }
            if (unit != null) {
                item {
                    Card(Modifier.fillMaxWidth(), color = Palette.SurfaceHigh) {
                        Column {
                            if (unit.intro.isNotBlank()) Text(richText(unit.intro), style = MaterialTheme.typography.bodyMedium, color = Palette.Text)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "So lernst du: pro Schritt nur 5–8 neue Wörter, jedes auf einer eigenen Karte – danach sofort üben. Altes kommt automatisch zurück.",
                                style = MaterialTheme.typography.labelMedium, color = Palette.Muted,
                            )
                        }
                    }
                }
            } else item {
                Card(Modifier.fillMaxWidth(), color = Palette.SurfaceHigh, onClick = { vm.push(Screen.Rule(ch.id)) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📖", style = MaterialTheme.typography.headlineMedium)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Regel ansehen", style = MaterialTheme.typography.titleMedium, color = Palette.Text)
                            Text(ch.rule.title, style = MaterialTheme.typography.labelMedium, color = Palette.Muted)
                        }
                    }
                }
            }
            itemsIndexed(ch.steps) { i, step ->
                val stepDone = i < passed
                val unlocked = i <= passed
                Card(
                    Modifier.fillMaxWidth(),
                    border = if (i == passed && !done) Palette.Green else null,
                    onClick = { if (unlocked) vm.startStep(ch, i) },
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(if (stepDone) Palette.Green else Palette.SurfaceHigh),
                            contentAlignment = Alignment.Center,
                        ) {
                            when {
                                stepDone -> Icon(Icons.Filled.Check, null, tint = Palette.Bg)
                                unlocked -> Icon(Icons.Filled.PlayArrow, null, tint = Palette.Green)
                                else -> Icon(Icons.Filled.Lock, null, tint = Palette.Locked, modifier = Modifier.size(18.dp))
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Schritt ${i + 1}: ${step.title}", style = MaterialTheme.typography.titleMedium, color = if (unlocked) Palette.Text else Palette.Locked)
                            val newWords = step.exercises.count { it is com.italiangrammar.app.data.Exercise.Teach }
                            val qs = step.exercises.count { !it.isTeaching }
                            Text(if (newWords > 0) "$newWords neue Wörter · $qs Aufgaben" else "$qs Aufgaben", style = MaterialTheme.typography.labelMedium, color = Palette.Muted)
                        }
                        if (stepDone) Stars(s.bestStars[step.id] ?: 0)
                    }
                }
            }
            if (unit != null) {
                item {
                    Spacer(Modifier.height(4.dp))
                    Text("Passende Grammatik", style = MaterialTheme.typography.titleMedium, color = Palette.Text)
                    Text("Die Regeln zu dieser Unit – direkt nachlesen oder üben.", style = MaterialTheme.typography.bodyMedium, color = Palette.Muted)
                }
                items(unit.grammarLinks.mapNotNull { Catalog.find(it) }) { g ->
                    Card(Modifier.fillMaxWidth(), color = Palette.SurfaceHigh, onClick = { vm.push(Screen.ChapterDetail(g.id)) }) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("🔗", style = MaterialTheme.typography.titleLarge)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(g.title, style = MaterialTheme.typography.titleMedium, color = Palette.Text)
                                Text(g.subtitle, style = MaterialTheme.typography.labelMedium, color = Palette.Muted)
                            }
                            if (Progress.isCompleted(s, g)) Icon(Icons.Filled.Check, null, tint = Palette.Green)
                        }
                    }
                }
            }
        }
        Column(Modifier.padding(16.dp)) {
            val target = if (done) 0 else passed
            PrimaryButton(if (done) (if (unit != null) "Unit nochmal üben" else "Kapitel nochmal üben") else if (passed == 0) "Los geht's" else "Weiter mit Schritt ${passed + 1}", { vm.startStep(ch, target) })
        }
    }
}

@Composable
fun RuleScreen(vm: AppViewModel, ch: Chapter, startStep: Int?) {
    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        BackHeader(ch.rule.title, onBack = vm::back)
        LazyColumn(
            Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(ch.rule.blocks) { RuleBlockView(it) }
        }
        Column(Modifier.padding(16.dp)) {
            PrimaryButton(if (startStep != null) "Verstanden – los geht's!" else "Fertig", { vm.ruleDone(ch.id, startStep) })
        }
    }
}

@Composable
fun RuleBlockView(b: RuleBlock) {
    when (b) {
        is RuleBlock.Heading -> Text(b.text, style = MaterialTheme.typography.titleLarge, color = Palette.Green, modifier = Modifier.padding(top = 8.dp))
        is RuleBlock.Text -> Text(richText(b.text), style = MaterialTheme.typography.bodyLarge, color = Palette.Text)
        is RuleBlock.Tip -> Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Palette.GreenSoft).padding(12.dp)
        ) {
            Text("💡", modifier = Modifier.padding(end = 10.dp))
            Text(richText(b.text), style = MaterialTheme.typography.bodyMedium, color = Palette.Text)
        }
        is RuleBlock.Examples -> Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Palette.Surface).padding(vertical = 6.dp)
        ) {
            b.items.forEach { (it_, de) ->
                Row(Modifier.padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(it_, style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold), color = Palette.Text)
                        Text(de, style = MaterialTheme.typography.bodyMedium, color = Palette.Muted)
                    }
                    SpeakButton(it_, tint = Palette.Green)
                }
            }
        }
        is RuleBlock.Table -> TableBlock(b)
    }
}

@Composable
fun TableBlock(t: RuleBlock.Table) {
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val cellStyle = MaterialTheme.typography.bodyMedium
    val headStyle = MaterialTheme.typography.labelMedium
    val cols = t.header.size
    val screenWidth = LocalConfiguration.current.screenWidthDp
    val widths = remember(t) {
        (0 until cols).map { c ->
            val texts = t.rows.map { it.getOrElse(c) { "" } }
            val px = maxOf(
                measurer.measure(t.header[c], headStyle).size.width,
                texts.maxOfOrNull { measurer.measure(it, cellStyle).size.width } ?: 0,
            )
            with(density) { (px.toDp() + 18.dp).coerceIn(40.dp, 260.dp) }
        }.let { natural ->
            // Shrink the widest columns (text wraps) so the table fits the screen; never below 90dp.
            val avail = (screenWidth - 40).dp
            var cap = natural.maxOf { it }
            while (cap > 90.dp && natural.fold(0.dp) { acc, w -> acc + minOf(w, cap) } > avail) cap -= 4.dp
            natural.map { minOf(it, cap) }
        }
    }
    Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Palette.Surface)) {
        Column(Modifier.horizontalScroll(rememberScrollState()).padding(vertical = 6.dp)) {
            Row(Modifier.background(Palette.SurfaceHigh).padding(vertical = 8.dp)) {
                t.header.forEachIndexed { c, h ->
                    Text(h, Modifier.width(widths[c]).padding(horizontal = 8.dp), color = Palette.Green, style = headStyle)
                }
            }
            t.rows.forEachIndexed { r, row ->
                Row(Modifier.background(if (r % 2 == 1) Palette.Bg.copy(alpha = 0.35f) else Palette.Surface).padding(vertical = 7.dp)) {
                    row.forEachIndexed { c, cell ->
                        Text(
                            cell, Modifier.width(widths.getOrElse(c) { 80.dp }).padding(horizontal = 8.dp),
                            color = if (c == 0) Palette.Muted else Palette.Text,
                            style = cellStyle,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun RulesListScreen(vm: AppViewModel, s: ProgressState) {
    Column(Modifier.fillMaxSize().systemBarsPadding()) {
        BackHeader("Regeln", onBack = vm::back)
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            itemsIndexed(vm.chapters) { i, ch ->
                Card(Modifier.fillMaxWidth(), onClick = { vm.push(Screen.Rule(ch.id)) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("${i + 1}".padStart(2, '0'), color = Palette.Green, style = MaterialTheme.typography.titleLarge, modifier = Modifier.width(44.dp))
                        Column(Modifier.weight(1f)) {
                            Text(ch.rule.title, style = MaterialTheme.typography.titleMedium, color = Palette.Text)
                            Text(ch.subtitle, style = MaterialTheme.typography.labelMedium, color = Palette.Muted)
                        }
                        if (Progress.isCompleted(s, ch)) Icon(Icons.Filled.Check, null, tint = Palette.Green)
                    }
                }
            }
        }
    }
}
