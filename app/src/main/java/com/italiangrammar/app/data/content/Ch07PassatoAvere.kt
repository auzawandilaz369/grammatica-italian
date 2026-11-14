package com.italiangrammar.app.data.content

import com.italiangrammar.app.data.Tense.PASSATO_PROSSIMO
import com.italiangrammar.app.data.chapter
import com.italiangrammar.app.data.row

val chPassatoAvere = chapter(
    "passato_avere", "Passato prossimo mit avere", "ho mangiato, ho fatto, ho letto",
    level = "A1–A2",
    unlocksTenses = listOf(PASSATO_PROSSIMO),
    srsSeeds = listOf(
        "fare", "dire", "prendere", "mettere", "leggere", "scrivere", "vedere", "aprire", "chiudere", "chiedere",
        "rispondere", "bere", "perdere", "decidere", "spendere", "offrire", "rompere", "scegliere", "vivere", "correre",
    ).map { it to PASSATO_PROSSIMO },
    gapPrompt = "Ergänze im Passato prossimo.",
) {
    rule("Passato prossimo mit avere") {
        text("Das Passato prossimo beschreibt **abgeschlossene** Handlungen in der Vergangenheit. Bildung: **avere** im Präsens + **Partizip**.")
        table("Infinitiv", "Partizip", "Beispiel") {
            listOf(
                row("-are", "-ato", "parlare → ho parlato"),
                row("-ere", "-uto", "vendere → ho venduto"),
                row("-ire", "-ito", "dormire → ho dormito"),
            )
        }
        table("", "parlare") {
            listOf(
                row("io", "ho parlato"), row("tu", "hai parlato"), row("lui/lei", "ha parlato"),
                row("noi", "abbiamo parlato"), row("voi", "avete parlato"), row("loro", "hanno parlato"),
            )
        }
        text("Mit **avere** bleibt das Partizip **unverändert**: Anna ha mangiato. Abbiamo mangiato.")
        heading("Unregelmäßige Partizipien")
        table("Infinitiv", "Partizip", "Infinitiv", "Partizip") {
            listOf(
                row("fare", "fatto", "dire", "detto"),
                row("prendere", "preso", "mettere", "messo"),
                row("leggere", "letto", "scrivere", "scritto"),
                row("vedere", "visto", "aprire", "aperto"),
                row("chiudere", "chiuso", "chiedere", "chiesto"),
                row("rispondere", "risposto", "bere", "bevuto"),
                row("perdere", "perso", "decidere", "deciso"),
                row("spendere", "speso", "offrire", "offerto"),
                row("rompere", "rotto", "scegliere", "scelto"),
                row("vivere", "vissuto", "correre", "corso"),
            )
        }
        heading("Zeitangaben")
        text("ieri, ieri sera, l'altro ieri, la settimana scorsa, l'anno scorso, due giorni **fa** (vor zwei Tagen).")
        tip("**già** (schon) und **non … ancora** (noch nicht) stehen zwischen Hilfsverb und Partizip: Ho già mangiato. Non ho ancora mangiato.")
        examples(
            "Ieri ho lavorato fino alle otto." to "Gestern habe ich bis acht gearbeitet.",
            "Hai visto il film?" to "Hast du den Film gesehen?",
            "Abbiamo preso il treno delle nove." to "Wir haben den Zug um neun genommen.",
        )
    }
    step("Regelmäßige Partizipien") {
        table("parlare", PASSATO_PROSSIMO)
        choice("Ieri ___ una pizza.", listOf("ho mangiato", "sono mangiato", "ho mangiata", "mangiato"), 0, "mangiare bildet das Passato prossimo mit avere: ho mangiato.", prompt = "Wähle die richtige Form (ich).")
        gap("Noi ___ (lavorare) tutto il giorno.", "abbiamo lavorato", explain = "abbiamo + lavorato.")
        gap("Tu ___ (dormire) bene?", "hai dormito", explain = "hai + dormito.")
        gap("Loro ___ (vendere) la casa.", "hanno venduto", explain = "hanno + venduto.")
        gap("Voi ___ (capire) la domanda?", "avete capito", explain = "avete + capito.")
        error("Anna ha comprata un vestito.", "comprata", "Anna ha comprato un vestito.", "Mit avere bleibt das Partizip unverändert: comprato.")
        order("Wir haben gestern Abend eine Pizza gegessen.", "Ieri sera abbiamo mangiato una pizza.", "Abbiamo mangiato una pizza ieri sera.")
    }
    step("Unregelmäßige Partizipien") {
        choice("fare → ?", listOf("fatto", "fatuto", "faciuto", "fato"), 0, "fare → fatto.", prompt = "Wie lautet das Partizip?")
        choice("prendere → ?", listOf("preso", "prenduto", "prenso", "presto"), 0, "prendere → preso.", prompt = "Wie lautet das Partizip?")
        gap("Ho ___ (leggere) un libro bellissimo.", "letto", explain = "leggere → letto.")
        gap("Hai ___ (scrivere) a Marco?", "scritto", explain = "scrivere → scritto.")
        gap("Abbiamo ___ (vedere) un film.", "visto", explain = "vedere → visto.")
        gap("Chi ha ___ (aprire) la finestra?", "aperto", explain = "aprire → aperto.")
        gap("Ho ___ (mettere) il latte in frigo.", "messo", explain = "mettere → messo.")
        gap("Che cosa hai ___ (dire)?", "detto", explain = "dire → detto.")
        choice("rispondere → ?", listOf("risposto", "risponduto", "rispesto", "risposo"), 0, "rispondere → risposto.", prompt = "Wie lautet das Partizip?")
        error("Ieri ho prenduto il treno.", "prenduto", "Ieri ho preso il treno.", "prendere → preso.")
    }
    step("Sätze umformen") {
        transform("Setze ins Passato prossimo.", "Mangio una mela.", "Ho mangiato una mela.", explain = "mangio → ho mangiato.")
        transform("Setze ins Passato prossimo.", "Leggiamo il giornale.", "Abbiamo letto il giornale.", explain = "leggere → letto.")
        transform("Setze ins Passato prossimo.", "Fai la spesa?", "Hai fatto la spesa?", explain = "fare → fatto.")
        transform("Setze ins Passato prossimo.", "Chiudono la porta.", "Hanno chiuso la porta.", explain = "chiudere → chiuso.")
        transform("Setze ins Passato prossimo.", "Bevo un caffè.", "Ho bevuto un caffè.", explain = "bere → bevuto.")
        transform("Setze ins Passato prossimo.", "Scegliete il vino?", "Avete scelto il vino?", explain = "scegliere → scelto.")
        table("fare", PASSATO_PROSSIMO)
    }
    step("già, ancora, fa", gapPrompt = "Ergänze die Lücke.") {
        choice("Non ho ___ mangiato.", listOf("ancora", "già", "più", "mai"), 0, "non … ancora = noch nicht. (non … più = nicht mehr, non … mai = nie)", prompt = "Ich habe noch nicht gegessen.")
        choice("Ho ___ finito, grazie!", listOf("già", "ancora", "fa", "scorso"), 0, "già = schon.", prompt = "Ich bin schon fertig, danke!")
        gap("Ho visto Paolo tre giorni ___.", "fa", explain = "vor drei Tagen = tre giorni fa.")
        gap("La settimana ___ ho lavorato molto.", "scorsa", explain = "settimana ist feminin: la settimana scorsa.")
        order("Ich habe das Buch noch nicht gelesen.", "Non ho ancora letto il libro.")
        error("Loro ha deciso di partire.", "ha", "Loro hanno deciso di partire.", "loro → hanno.")
        gap("Quanto ___ (spendere: tu)?", "hai speso", explain = "spendere → speso.")
        order("Hast du schon gefrühstückt?", "Hai già fatto colazione?")
    }
}
