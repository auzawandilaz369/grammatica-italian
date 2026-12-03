package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.row

/**
 * Kurs A1 · Unit 3 – Spunti: Italiano elementare 1, Unità 3 («È ora di studiare»).
 * Inhalt aus dem Buch (v1.4): avere + Redewendungen, Jahreszeiten/Monate/Wochentage, Studienfächer, Präsens der
 * Verben auf -are/-ere/-ire, häufige regelmäßige Verben. Beispielsätze aus dem Buch; Übersetzungen/Übungen eigene Arbeit.
 */
val a1u3 = courseUnit(
    "a1u3", 3, "A1", "Studiare", "avere, Jahreszeiten & Monate, Fächer, Verben im Präsens", "È ora di studiare",
    links = listOf("presente_regolare", "presente_irregolare"), after = listOf(a1u1, a1u2),
) {
    intro("**Was dich erwartet:** Du sagst, wie alt du bist und was du brauchst, nennst Monate, Tage und Studienfächer und konjugierst die regelmäßigen Verben – Themen aus Unità 3 von Spunti.")
    explain {
        heading("avere – haben")
        table("", "avere") {
            listOf(row("io", "ho"), row("tu", "hai"), row("lui, lei, Lei", "ha"), row("noi", "abbiamo"), row("voi", "avete"), row("loro", "hanno"))
        }
        text("Im Italienischen steht oft **avere**, wo wir „sein“ sagen: *Ho fame* (wörtlich: ich habe Hunger).")
        table("avere …", "Bedeutung") {
            listOf(
                row("avere … anni", "… Jahre alt sein"), row("avere fame / sete", "Hunger / Durst haben"),
                row("avere caldo / freddo", "es warm / kalt haben"), row("avere sonno / fretta", "müde sein / es eilig haben"),
                row("avere ragione / torto", "recht / unrecht haben"), row("avere paura di", "Angst haben vor"),
                row("avere bisogno di", "brauchen"), row("avere voglia di", "Lust haben auf"), row("avere tempo", "Zeit haben"),
            )
        }
        heading("Jahreszeiten, Monate, Wochentage")
        text("**L'autunno** (settembre, ottobre, novembre) · **l'inverno** (dicembre, gennaio, febbraio) · **la primavera** (marzo, aprile, maggio) · **l'estate** (giugno, luglio, agosto).")
        text("Präpositionen: **in** autunno / d'autunno, in inverno, in primavera, in estate / d'estate; **a** gennaio, a febbraio, **ad** aprile.")
        text("Wochentage: **lunedì, martedì, mercoledì, giovedì, venerdì, sabato, domenica**. „Am Dienstag“ = *martedì*; „dienstags“ (jeden Dienstag) = **il martedì** (bei domenica: **la domenica**).")
        heading("Kurse und Fächer")
        text("Viele Fächer klingen wie im Deutschen: **la storia, la letteratura, la filosofia, la psicologia, la matematica, la biologia, l'informatica, l'economia, la musica, il diritto**. Sprachen: **l'italiano, l'inglese, il francese, lo spagnolo, il tedesco**.")
        heading("Präsens: -are, -ere, -ire")
        text("Das Präsens beschreibt Gewohnheiten (*canto in un coro*), aber auch das, was gerade passiert (*mangio un panino*) und die nahe Zukunft (*domani parto per la Svezia*). Du streichst **-are/-ere/-ire** und hängst die Endung an:")
        table("", "ordinare", "prendere", "aprire", "finire*") {
            listOf(
                row("io", "ordino", "prendo", "apro", "finisco"), row("tu", "ordini", "prendi", "apri", "finisci"),
                row("lui, lei, Lei", "ordina", "prende", "apre", "finisce"), row("noi", "ordiniamo", "prendiamo", "apriamo", "finiamo"),
                row("voi", "ordinate", "prendete", "aprite", "finite"), row("loro", "ordinano", "prendono", "aprono", "finiscono"),
            )
        }
        text("* Einige Verben auf -ire (**finire, capire, preferire, pulire, restituire**) haben bei io, tu, lui/lei/Lei und loro ein **-isc-**.")
        heading("Sonderfälle der Rechtschreibung")
        text("**-iare** (mangiare, studiare): kein doppeltes i → tu **mangi**, noi **mangiamo**. **-care / -gare** (cercare, pagare): bei tu und noi kommt ein **h** → tu **cerchi**, noi **cerchiamo**; tu **paghi**, noi **paghiamo**. **leggere**: io **leggo** (hart wie „Gorilla“), tu **leggi** (weich wie „Jeep“).")
        examples("Canto in un coro." to "Ich singe in einem Chor.", "Mangio un panino." to "Ich esse ein Brötchen.", "Domani parto per la Svezia." to "Morgen reise ich nach Schweden.", "Prendi un panino?" to "Nimmst du ein Brötchen?")
    }
    group(
        "avere & Redewendungen",
        "avere|haben",
        "ho fame|ich habe Hunger",
        "ho sete|ich habe Durst",
        "ho caldo|mir ist warm",
        "ho freddo|mir ist kalt",
        "ho sonno|ich bin müde (schläfrig)",
        "ho fretta|ich habe es eilig",
        "ho ragione|ich habe recht",
        "ho torto|ich habe unrecht",
        "ho paura di|ich habe Angst vor",
        "ho bisogno di|ich brauche",
        "ho voglia di|ich habe Lust auf",
        "ho tempo|ich habe Zeit",
        "quanti anni hai?|wie alt bist du?",
    )
    group(
        "Jahreszeiten & Monate",
        "l'autunno|der Herbst",
        "l'inverno|der Winter",
        "la primavera|der Frühling",
        "l'estate|der Sommer",
        "gennaio|Januar",
        "febbraio|Februar",
        "marzo|März",
        "aprile|April",
        "maggio|Mai",
        "giugno|Juni",
        "luglio|Juli",
        "agosto|August",
        "settembre|September",
        "ottobre|Oktober",
        "novembre|November",
        "dicembre|Dezember",
    )
    group(
        "Tage & Studium",
        "lunedì|Montag",
        "martedì|Dienstag",
        "mercoledì|Mittwoch",
        "giovedì|Donnerstag",
        "venerdì|Freitag",
        "sabato|Samstag",
        "domenica|Sonntag",
        "il corso|der Kurs",
        "la materia|das Fach",
        "la lezione|die Unterrichtsstunde",
        "l'università|die Universität",
        "la storia|die Geschichte",
        "la matematica|die Mathematik",
        "l'informatica|die Informatik",
        "il tedesco|Deutsch (Sprache)",
    )
    group(
        "Verben auf -are",
        "abitare|wohnen",
        "ascoltare|zuhören / hören",
        "cercare|suchen",
        "comprare|kaufen",
        "cucinare|kochen",
        "guardare|ansehen",
        "imparare|lernen",
        "lavorare|arbeiten",
        "mangiare|essen",
        "parlare|sprechen",
        "studiare|studieren / lernen",
        "pagare|bezahlen",
    )
    group(
        "Verben auf -ere",
        "chiedere|fragen / bitten um",
        "chiudere|schließen",
        "conoscere|kennen / kennenlernen",
        "credere|glauben",
        "leggere|lesen",
        "mettere|legen / stellen",
        "rispondere|antworten",
        "scrivere|schreiben",
        "vedere|sehen",
        "vendere|verkaufen",
        "vivere|leben",
        "vincere|gewinnen",
    )
    group(
        "Verben auf -ire",
        "aprire|öffnen",
        "dormire|schlafen",
        "partire|abreisen / losfahren",
        "seguire|folgen / einen Kurs besuchen",
        "sentire|hören / fühlen",
        "capire|verstehen",
        "finire|beenden / enden",
        "preferire|vorziehen / lieber mögen",
        "pulire|putzen",
        "offrire|anbieten / ausgeben",
    )
    step("Lücken & Sätze") {
        gap("Io ___ fame.", "ho", explain = "avere: io **ho**; Ho fame = ich habe Hunger.", prompt = "Ergänze – avere.")
        gap("Tu ___ sete?", "hai", explain = "avere: tu **hai**.", prompt = "Ergänze – avere.")
        gap("Noi ___ un esame domani.", "abbiamo", explain = "avere: noi **abbiamo**.", prompt = "Ergänze – avere.")
        gap("Loro ___ sonno.", "hanno", explain = "avere: loro **hanno**.", prompt = "Ergänze – avere.")
        gap("Io ___ in un coro. (cantare)", "canto", explain = "-are: io → **-o**.", prompt = "Konjugiere.")
        gap("Tu ___ un panino. (mangiare)", "mangi", explain = "mangiare: tu **mangi** (nicht mangii).", prompt = "Konjugiere.")
        gap("Tu ___ la spesa? (pagare)", "paghi", explain = "-gare: tu **paghi** (mit h).", prompt = "Konjugiere.")
        gap("Noi ___ un'amica. (cercare)", "cerchiamo", explain = "-care: noi **cerchiamo** (mit h).", prompt = "Konjugiere.")
        gap("Lui ___ il libro. (leggere)", "legge", explain = "-ere: lui → **-e**.", prompt = "Konjugiere.")
        gap("Voi ___ una lettera. (scrivere)", "scrivete", explain = "-ere: voi → **-ete**.", prompt = "Konjugiere.")
        gap("Io ___ il negozio. (aprire)", "apro", explain = "-ire: io → **-o**.", prompt = "Konjugiere.")
        gap("Io ___ il corso. (finire)", "finisco", explain = "finire mit -isc-: io **finisco**.", prompt = "Konjugiere.")
        gap("Lei ___ il caffè. (preferire)", "preferisce", explain = "preferire mit -isc-: lei **preferisce**.", prompt = "Konjugiere.")
        gap("Loro ___ tutto. (capire)", "capiscono", explain = "capire mit -isc-: loro **capiscono**.", prompt = "Konjugiere.")
        choice("In ___ fa freddo. (Winter)", listOf("inverno", "estate", "primavera"), 0, "**in inverno** = im Winter.", prompt = "Wähle die Jahreszeit.")
        choice("___ gennaio", listOf("A", "In", "Di"), 0, "Monate mit **a**: a gennaio, ad aprile.", prompt = "Welche Präposition?")
        choice("___ martedì seguo tre corsi. (jeden Dienstag)", listOf("Il", "In", "Per"), 0, "Mit Artikel = jeden Dienstag: **il martedì**.", prompt = "Wähle das richtige Wort.")
        order("Ich habe Hunger und Durst.", "Ho fame e ho sete.")
        order("Morgen reise ich nach Schweden.", "Domani parto per la Svezia.")
        order("Nimmst du ein Brötchen?", "Prendi un panino?")
    }
    step("Übersetzen & Hören") {
        translate("Übersetze ins Italienische.", "Ich singe in einem Chor.", "Canto in un coro.", explain = "cantare: io **canto**.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Ich esse ein Brötchen.", "Mangio un panino.", explain = "mangiare: io **mangio**.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Wie alt bist du?", "Quanti anni hai?", explain = "**Quanti anni hai?** (avere).", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Wir haben Zeit.", "Abbiamo tempo.", "Noi abbiamo tempo.", explain = "avere: noi **abbiamo**.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Du hast recht.", "Hai ragione.", "Tu hai ragione.", explain = "**avere ragione** = recht haben.", sourceIsItalian = false)
        translate("Übersetze ins Deutsche.", "Ho freddo.", "Mir ist kalt.", "Ich friere.", explain = "**avere freddo** = frieren.", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Studio matematica all'università.", "Ich studiere Mathematik an der Universität.", "Ich lerne Mathematik an der Universität.", explain = "**studiare** + Fach.", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "In primavera e in estate.", "Im Frühling und im Sommer.", explain = "**in** + Jahreszeit.", sourceIsItalian = true)
        dictation("Ho fame e ho sete.", "Ho fame e ho sete.")
        dictation("Domani parto per la Svezia.", "Domani parto per la Svezia.")
        dictation("Il martedì seguo tre corsi.", "Il martedì seguo tre corsi.")
        dictation("Preferisco la storia.", "Preferisco la storia.")
        listen("Canto in un coro.", listOf("Ich singe in einem Chor.", "Ich höre einen Chor.", "Ich kaufe einen Chor.", "Ich lerne Musik."), 0, "**Canto in un coro.**")
        listen("Mangio un panino.", listOf("Ich esse ein Brötchen.", "Ich kaufe ein Brötchen.", "Ich möchte ein Brötchen.", "Ich koche Pasta."), 0, "**Mangio un panino.**")
        listen("Quanti anni hai?", listOf("Wie alt bist du?", "Wie heißt du?", "Wie geht es dir?", "Woher kommst du?"), 0, "**Quanti anni hai?**")
    }
    reading(
        "Il mio anno all'università",
        "Mi chiamo Marco e ho venti anni. Studio storia all'università. Il lunedì non ho lezione, ma il martedì e il giovedì seguo tre corsi. Mi piace la storia, ma preferisco la letteratura. In autunno e in inverno studio molto: leggo libri, scrivo e imparo parole nuove. A gennaio ho un esame e ho paura! In estate non lavoro: parto per il mare.",
        "Ich heiße Marco und bin zwanzig Jahre alt. Ich studiere Geschichte an der Universität. Montags habe ich keinen Unterricht, aber dienstags und donnerstags besuche ich drei Kurse. Mir gefällt Geschichte, aber ich mag Literatur lieber. Im Herbst und im Winter lerne ich viel: Ich lese Bücher, schreibe und lerne neue Wörter. Im Januar habe ich eine Prüfung und habe Angst! Im Sommer arbeite ich nicht: Ich fahre ans Meer.",
    ) {
        ask("Wie alt ist Marco?", listOf("20", "18", "25", "30"), 0, "**ho venti anni**")
        ask("Wann hat Marco keinen Unterricht?", listOf("Montags", "Dienstags", "Donnerstags", "Freitags"), 0, "**Il lunedì non ho lezione.**")
        ask("Was mag Marco am liebsten?", listOf("Literatur", "Geschichte", "Mathematik", "Musik"), 0, "**preferisco la letteratura**")
        ask("Was macht Marco im Sommer?", listOf("Er fährt ans Meer", "Er arbeitet", "Er studiert viel", "Er hat Prüfungen"), 0, "**In estate non lavoro: parto per il mare.**")
    }
}
