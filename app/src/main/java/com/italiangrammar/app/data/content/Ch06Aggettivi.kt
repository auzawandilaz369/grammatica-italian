package com.italiangrammar.app.data.content

import com.italiangrammar.app.data.chapter
import com.italiangrammar.app.data.row

val chAggettivi = chapter("aggettivi_possessivi", "Adjektive & Possessiv", "rosso/rossa, bello/buono, il mio/mia madre") {
    rule("Adjektive & Possessivbegleiter") {
        heading("Angleichung")
        text("Adjektive richten sich in Genus und Zahl nach dem Nomen.")
        table("Typ", "m. Sg.", "f. Sg.", "m. Pl.", "f. Pl.") {
            listOf(
                row("-o", "rosso", "rossa", "rossi", "rosse"),
                row("-e", "grande", "grande", "grandi", "grandi"),
                row("-co/-ca", "simpatico", "simpatica", "simpatici", "simpatiche"),
            )
        }
        text("**Unveränderlich**: blu, rosa, viola, beige (due borse blu).")
        tip("-ca → -che, -ga → -ghe im Plural: stanca → stanche, lunga → lunghe.")
        heading("Stellung")
        text("Meist **nach** dem Nomen: una macchina rossa. Einige kurze, häufige Adjektive stehen meist **davor**: bello, buono, brutto, grande, piccolo, nuovo, vecchio.")
        heading("bello & buono vor dem Nomen")
        text("**bello** verhält sich wie der bestimmte Artikel, **buono** wie der unbestimmte.")
        table("", "il / un", "lo / uno", "l' / un", "la / una", "i", "gli") {
            listOf(
                row("bello", "bel ragazzo", "bello zaino", "bell'albero", "bella casa", "bei ragazzi", "begli occhi"),
                row("buono", "buon vino", "buono studente", "buon amico", "buona idea", "", ""),
            )
        }
        tip("feminin vor Vokal: bell'amica, buon'amica. Plural feminin: belle case, buone idee.")
        heading("Possessivbegleiter")
        table("", "m. Sg.", "f. Sg.", "m. Pl.", "f. Pl.") {
            listOf(
                row("mein", "il mio", "la mia", "i miei", "le mie"),
                row("dein", "il tuo", "la tua", "i tuoi", "le tue"),
                row("sein/ihr/Ihr", "il suo", "la sua", "i suoi", "le sue"),
                row("unser", "il nostro", "la nostra", "i nostri", "le nostre"),
                row("euer", "il vostro", "la vostra", "i vostri", "le vostre"),
                row("ihr (Pl.)", "il loro", "la loro", "i loro", "le loro"),
            )
        }
        text("Das Possessiv richtet sich nach dem **Besitz**, nicht nach dem Besitzer: Marco e **la sua** casa, Anna e **il suo** libro.")
        heading("Familie: ohne Artikel")
        text("Bei Familienmitgliedern im **Singular** fällt der Artikel weg: **mia** madre, **tuo** fratello. Der Artikel bleibt im Plural (i miei fratelli), bei **loro** (la loro madre), mit Adjektiv oder Verkleinerung (la mia sorellina) und meist bei mamma/papà (la mia mamma).")
        examples(
            "Ho una bella casa con un bel giardino." to "Ich habe ein schönes Haus mit einem schönen Garten.",
            "Mia sorella e i suoi figli abitano a Roma." to "Meine Schwester und ihre Kinder wohnen in Rom.",
            "Buon viaggio!" to "Gute Reise!",
        )
    }
    step("Angleichung & Stellung") {
        choice("una macchina ___", listOf("rosso", "rossa", "rossi", "rosse"), 1, "macchina ist f. Sg. → rossa.")
        choice("due ragazzi ___", listOf("simpatico", "simpatici", "simpatiche", "simpatica"), 1, "m. Pl. → simpatici.")
        gap("le case ___ (grande)", "grandi", explain = "-e-Adjektive: Plural -i, egal welches Genus.")
        gap("una ragazza ___ (inglese)", "inglese", explain = "-e-Adjektive sind im Singular für m. und f. gleich.")
        choice("due borse ___", listOf("blu", "blue", "bli", "blus"), 0, "blu ist unveränderlich.")
        gap("Le mie amiche sono ___ (stanco).", "stanche", explain = "f. Pl. von stanco: stanche (h bleibt hart).")
        error("Ho comprato una giacca nero.", "nero", "Ho comprato una giacca nera.", "giacca ist feminin → nera.")
        order("Das ist ein schönes Haus.", "È una bella casa.")
    }
    step("bello & buono") {
        choice("un ___ ragazzo", listOf("bel", "bello", "bell'", "bei"), 0, "wie il ragazzo → bel ragazzo.")
        choice("uno ___ zaino", listOf("bel", "bello", "bell'", "begli"), 1, "wie lo zaino → bello zaino.")
        choice("dei ___ occhi", listOf("bei", "begli", "belli", "belle"), 1, "wie gli occhi → begli occhi.")
        choice("un ___ amico", listOf("buon", "buono", "buon'", "buona"), 0, "wie un amico → buon amico (ohne Apostroph).")
        gap("una ___ idea (buono)", "buona", explain = "f. vor Konsonant: buona idea.")
        gap("un ___albero (bello)", "bell'", explain = "wie l'albero → bell'albero.")
        gap("___ viaggio! (buono)", "Buon", explain = "wie un viaggio → buon viaggio.")
        error("Che bello panorama!", "bello", "Che bel panorama!", "wie il panorama → bel panorama.")
        choice("dei ___ ragazzi", listOf("bei", "begli", "belli", "bel"), 0, "wie i ragazzi → bei ragazzi.")
    }
    step("Possessivbegleiter") {
        choice("___ madre è medico.", listOf("Mia", "La mia", "Il mio", "Mio"), 0, "Familie im Singular ohne Artikel: mia madre.")
        choice("___ fratelli abitano a Roma.", listOf("I miei", "Miei", "Mie", "Le mie"), 0, "Plural mit Artikel: i miei fratelli.")
        choice("Anna e ___ libro (ihr Buch)", listOf("il suo", "la sua", "il loro", "suo"), 0, "Richtet sich nach libro (m.): il suo.")
        choice("Marco e ___ macchina (sein Auto)", listOf("la sua", "il suo", "sua", "la loro"), 0, "Richtet sich nach macchina (f.): la sua.")
        gap("Dove sono ___ chiavi? (meine)", "le mie", explain = "chiavi ist f. Pl.: le mie.")
        gap("___ genitori sono simpatici. (eure)", "I vostri", explain = "genitori m. Pl., mit Artikel: i vostri.")
        choice("___ madre è italiana. (ihre – von Paolo und Anna)", listOf("La loro", "Loro", "Sua", "La sua"), 0, "loro steht immer mit Artikel: la loro madre.")
        error("La mia sorella si chiama Lucia.", "La", "Mia sorella si chiama Lucia.", "Familie im Singular ohne Artikel: mia sorella.")
        gap("Questa è ___ casa. (unser)", "la nostra", explain = "casa f. Sg.: la nostra.")
        order("Mein Bruder und meine Schwester wohnen in Rom.", "Mio fratello e mia sorella abitano a Roma.")
    }
}
