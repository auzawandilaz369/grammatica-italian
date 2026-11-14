package com.italiangrammar.app.data.content

import com.italiangrammar.app.data.Tense.PASSATO_PROSSIMO
import com.italiangrammar.app.data.chapter
import com.italiangrammar.app.data.row

val chPassatoEssere = chapter(
    "passato_essere", "Passato prossimo mit essere", "sono andato/a, mi sono alzato/a",
    level = "A2",
    srsSeeds = listOf("essere", "stare", "andare", "venire", "rimanere", "nascere", "uscire", "alzarsi")
        .map { it to PASSATO_PROSSIMO },
    gapPrompt = "Ergänze im Passato prossimo.",
) {
    rule("Passato prossimo mit essere") {
        text("Einige Verben bilden das Passato prossimo mit **essere**. Dann gleicht sich das Partizip an das **Subjekt** an – wie ein Adjektiv.")
        table("", "andare (m.)", "andare (f.)") {
            listOf(
                row("io", "sono andato", "sono andata"),
                row("tu", "sei andato", "sei andata"),
                row("lui/lei", "è andato", "è andata"),
                row("noi", "siamo andati", "siamo andate"),
                row("voi", "siete andati", "siete andate"),
                row("loro", "sono andati", "sono andate"),
            )
        }
        tip("Gemischte Gruppe = maskulin: Marco e Anna sono andati.")
        heading("Welche Verben nehmen essere?")
        table("Gruppe", "Beispiele") {
            listOf(
                row("Bewegung mit Ziel/Richtung", "andare, venire, arrivare, partire, tornare, uscire, entrare, salire, cadere"),
                row("Bleiben & Sein", "essere, stare, rimanere, restare"),
                row("Werden & Entstehen", "nascere, diventare, morire"),
                row("alle reflexiven Verben", "alzarsi, svegliarsi, divertirsi …"),
            )
        }
        heading("Unregelmäßige Partizipien")
        text("essere / stare → **stato**, venire → **venuto**, rimanere → **rimasto**, nascere → **nato**, morire → **morto**.")
        heading("Reflexive Verben")
        text("Pronomen + essere + Partizip (angeglichen): **mi sono alzato/a**, ti sei alzato/a, si è alzato/a, **ci siamo divertiti/e**, vi siete divertiti/e, si sono divertiti/e.")
        tip("Bewegung ohne Ziel nimmt oft avere: ho camminato, ho viaggiato, ho corso.")
        examples(
            "Anna è arrivata ieri sera." to "Anna ist gestern Abend angekommen.",
            "Siamo stati in Sicilia." to "Wir waren auf Sizilien.",
            "Ci siamo divertiti molto." to "Wir haben uns sehr amüsiert.",
        )
    }
    step("Verben mit essere") {
        table("andare", PASSATO_PROSSIMO)
        choice("Anna ___ a Roma.", listOf("è andata", "è andato", "ha andato", "ha andata"), 0, "andare nimmt essere, Anna ist feminin → è andata.")
        choice("Marco e Luca ___ tardi.", listOf("sono arrivati", "sono arrivato", "hanno arrivato", "sono arrivate"), 0, "arrivare + essere, m. Pl. → sono arrivati.")
        gap("Ieri io ___ (uscire) con Paola.", "sono uscito", "sono uscita", explain = "uscire + essere: sono uscito (m.) / sono uscita (f.).")
        gap("Le ragazze ___ (partire) alle otto.", "sono partite", explain = "f. Pl. → sono partite.")
        gap("Mia nonna ___ (nascere) nel 1950.", "è nata", explain = "nascere → nato, f. → è nata.")
        gap("Voi ___ (tornare) ieri?", "siete tornati", "siete tornate", explain = "voi → siete tornati/e.")
        error("Giulia ha venuta alla festa.", "ha", "Giulia è venuta alla festa.", "venire bildet das Passato prossimo mit essere.")
    }
    step("avere oder essere?") {
        choice("Ieri ___ in centro.", listOf("sono andato", "ho andato", "sono andati", "ho andata"), 0, "andare + essere; ein Mann spricht → sono andato.", prompt = "Wähle die richtige Form (ich, männlich).")
        choice("Noi ___ una pizza.", listOf("abbiamo mangiato", "siamo mangiati", "abbiamo mangiati", "siamo mangiato"), 0, "mangiare nimmt avere, Partizip unverändert.")
        gap("Lucia ___ (rimanere) a casa.", "è rimasta", explain = "rimanere → rimasto, f. → è rimasta.")
        gap("Loro ___ (prendere) un taxi.", "hanno preso", explain = "prendere nimmt avere: hanno preso.")
        gap("Il film ___ (essere) bellissimo.", "è stato", explain = "essere → stato, mit essere: è stato.")
        gap("Io ___ (stare) a Napoli per una settimana.", "sono stato", "sono stata", explain = "stare → stato, mit essere.")
        choice("Marco, quanto tempo ___ in Italia?", listOf("sei stato", "hai stato", "sei stata", "hai stata"), 0, "essere/stare → sei stato (Marco ist männlich).")
        error("Siamo andati al mare e abbiamo stati in spiaggia.", "abbiamo", "Siamo andati al mare e siamo stati in spiaggia.", "stare/essere bilden das Passato prossimo mit essere.")
        transform("Setze ins Passato prossimo.", "Paola va al lavoro.", "Paola è andata al lavoro.", explain = "andare + essere, Paola f. → è andata.")
    }
    step("Reflexive Verben") {
        table("alzarsi", PASSATO_PROSSIMO)
        choice("Anna ___ alle sette.", listOf("si è svegliata", "si ha svegliato", "è svegliata", "si è svegliato"), 0, "Reflexiv → essere, Anna f. → si è svegliata.")
        gap("Noi ___ (divertirsi) molto alla festa.", "ci siamo divertiti", "ci siamo divertite", explain = "ci + siamo + divertiti/e.")
        gap("Marco ___ (vestirsi) in fretta.", "si è vestito", explain = "si + è + vestito.")
        transform("Setze ins Passato prossimo (männlich).", "Mi alzo presto.", "Mi sono alzato presto.", explain = "mi + sono + alzato.")
        transform("Setze ins Passato prossimo.", "Le ragazze si preparano per la festa.", "Le ragazze si sono preparate per la festa.", explain = "f. Pl. → si sono preparate.")
        error("Ieri sera mi ho addormentato tardi.", "ho", "Ieri sera mi sono addormentato tardi.", "Reflexive Verben bilden das Passato prossimo mit essere.")
        order("Wir haben uns im Urlaub kennengelernt.", "Ci siamo conosciuti in vacanza.", "In vacanza ci siamo conosciuti.")
        transform("Setze ins Passato prossimo (Männer).", "Vi sedete qui?", "Vi siete seduti qui?", explain = "sedersi → seduto, m. Pl. → vi siete seduti.")
    }
}
