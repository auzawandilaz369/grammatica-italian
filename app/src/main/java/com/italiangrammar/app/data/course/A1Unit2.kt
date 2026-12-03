package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.row

/**
 * Kurs A1 · Unit 2 – Spunti: Italiano elementare 1, Unità 2 («È ora di esplorare»).
 * Inhalt aus dem Buch (v1.4): Fragewörter, Adjektive (Formen, Stellung, bel/buon/quel), buono/bello/bravo/bene, Ausrufe,
 * Wortschatz „Stadt“. Beispielsätze aus dem Buch; Übersetzungen und Übungen sind eigene Arbeit (CC BY-NC-SA).
 */
val a1u2 = courseUnit(
    "a1u2", 2, "A1", "In città", "Fragewörter, Stadt, Adjektive, Ausrufe", "È ora di esplorare",
    links = listOf("articoli", "preposizioni", "aggettivi_possessivi"), after = listOf(a1u1),
) {
    intro("**Was dich erwartet:** Du fragst nach Dingen, beschreibst Städte, Orte und Menschen mit Adjektiven und reagierst mit Ausrufen wie „Che bello!“ – Themen aus Unità 2 von Spunti.")
    explain {
        heading("Fragewörter")
        table("Italienisch", "Deutsch", "Beispiel") {
            listOf(
                row("che / che cosa / cosa", "was", "Che cosa prendi?"),
                row("chi", "wer", "Chi è lui?"),
                row("come", "wie", "Come stai?"),
                row("dove", "wo", "Dov'è Palermo?"),
                row("quando", "wann", "Quando partiamo?"),
                row("quale / quali", "welche(r)", "Quali corsi segui?"),
                row("quanto, quanta / quanti, quante", "wie viel / wie viele", "Quanto costa una focaccia?"),
                row("perché", "warum / weil", "Perché ti piace Roma? – Perché è stupenda!"),
            )
        }
        text("Vor **è** werden sie verkürzt: **dov'è**, **com'è**, **quand'è**, **quant'è**, **che cos'è**. Eine Frage bildest du ohne „do/does“ – nur mit steigender Stimme: *Sei italiano.* → *Sei italiano?*")
        heading("Adjektive: Form")
        text("Im Italienischen steht das Adjektiv meist **nach** dem Nomen und passt sich in **Geschlecht und Zahl** an.")
        table("Typ 1 (-o)", "Singular", "Plural") {
            listOf(row("maskulin", "moderno", "moderni"), row("feminin", "moderna", "moderne"))
        }
        table("Typ 2 (-e)", "Singular", "Plural") {
            listOf(row("maskulin & feminin", "interessante", "interessanti"))
        }
        examples("un negozio moderno · i negozi moderni" to "ein modernes Geschäft · moderne Geschäfte", "una libreria moderna · le librerie moderne" to "eine moderne Buchhandlung · moderne Buchhandlungen", "un museo / una città interessante" to "ein / eine interessante(s) …")
        text("**-co / -go**: Plural feminin immer mit h (antiche, simpatiche), maskulin oft ohne (antichi, simpatici). **-ista**: ottimista (m/f), ottimisti / ottimiste.")
        heading("Adjektive vor dem Nomen")
        text("Einige häufige Adjektive stehen **vor** dem Nomen: **bello/brutto, buono/cattivo, nuovo/vecchio, piccolo/grande**, außerdem **questo/quello**, **molti/alcuni**.")
        examples("una bella città · una brutta città" to "eine schöne / hässliche Stadt", "una buona pizza · una cattiva pizza" to "eine gute / schlechte Pizza", "una piccola piazza · una grande piazza" to "ein kleiner / großer Platz", "questa trattoria · quella trattoria" to "dieses / jenes Gasthaus")
        text("**molto** (1) vor einem Adjektiv = „sehr“ und bleibt gleich: *questa città è molto bella*. **molto** (2) vor einem Nomen = „viel“ und passt sich an: *c'è molto traffico, molta gente, molti palazzi, molte panetterie*.")
        heading("bel, buon, quel")
        text("**buono** vor dem Nomen wie der unbestimmte Artikel (un → buon, uno → buono, una → buona). **bello** und **quello** wie der bestimmte Artikel (il → bel / quel, lo → bello / quello, l' → bell' / quell', la → bella / quella, i → bei / quei, gli → begli / quegli, le → belle / quelle). Nach dem Nomen sind sie regelmäßig.")
        examples("un buon panino · quel panino è buono" to "ein gutes Brötchen · jenes Brötchen ist gut", "due bei negozi · quei negozi sono belli" to "zwei schöne Geschäfte · jene Geschäfte sind schön")
        heading("buono, bello, bravo, bene")
        table("", "Bedeutung", "Beispiel") {
            listOf(
                row("buono", "gut (herzensgut, lecker)", "Questa pizza è molto buona!"),
                row("bello", "schön, hübsch; gut (Film, Buch)", "Questo è un bel film."),
                row("bravo", "gut in etwas, begabt, brav", "Anna è molto brava in matematica."),
                row("bene", "gut (Adverb)", "Sto bene, grazie."),
            )
        }
        text("Gegenteile: bello ↔ **brutto**, buono / bravo ↔ **cattivo**, bene ↔ **male**.")
        heading("Ausrufe")
        text("**Che + Adjektiv:** Che bello! Che buono! Che triste! **Che + Nomen:** Che fame! Che caldo! Che freddo! Che peccato! Che noia! Che sorpresa! Che fortuna! **Che + Adjektiv + Nomen:** Che bella città! – oder **Che + Nomen + Adjektiv:** Che città pittoresca!")
    }
    group(
        "Fragewörter",
        "che cosa?|was?",
        "chi?|wer?",
        "come?|wie?",
        "dove?|wo?",
        "dov'è?|wo ist …?",
        "quando?|wann?",
        "quanto?|wie viel?",
        "quanti?|wie viele?",
        "quale?|welche(r)?",
        "perché?|warum? / weil",
        "com'è?|wie ist …?",
        "che cos'è?|was ist das?",
        "quant'è?|wie viel kostet es?",
        "cosa vuol dire?|was bedeutet das?",
    )
    group(
        "Die Stadt",
        "la città|die Stadt",
        "la piazza|der Platz",
        "il negozio|das Geschäft",
        "la libreria|die Buchhandlung",
        "la panetteria|die Bäckerei",
        "la tabaccheria|der Tabakladen",
        "la gelateria|die Eisdiele",
        "la stazione|der Bahnhof",
        "il museo|das Museum",
        "il duomo|der Dom",
        "la chiesa|die Kirche",
        "la fontana|der Brunnen",
        "la torre|der Turm",
        "il palazzo|das Gebäude / der Palast",
        "la trattoria|das Gasthaus",
        "il traffico|der Verkehr",
        "la gente|die Leute",
    )
    group(
        "Adjektive",
        "moderno|modern",
        "antico|antik / alt (historisch)",
        "interessante|interessant",
        "divertente|lustig / unterhaltsam",
        "simpatico|sympathisch",
        "stanco|müde",
        "bello|schön",
        "brutto|hässlich",
        "buono|gut (lecker / herzensgut)",
        "cattivo|schlecht / böse",
        "bravo|tüchtig / gut in etwas",
        "nuovo|neu",
        "vecchio|alt (nicht neu)",
        "piccolo|klein",
        "grande|groß",
        "molto|sehr / viel",
        "bene|gut (Adverb)",
        "male|schlecht (Adverb)",
        "questo|dieser",
        "quello|jener",
    )
    group(
        "Ausrufe",
        "che bello!|wie schön!",
        "che buono!|wie lecker!",
        "che forte!|wie cool!",
        "che triste!|wie traurig!",
        "che fame!|was für ein Hunger!",
        "che caldo!|ist das heiß!",
        "che freddo!|ist das kalt!",
        "che peccato!|wie schade!",
        "che noia!|wie langweilig!",
        "che sorpresa!|was für eine Überraschung!",
        "che fortuna!|was für ein Glück!",
        "che schifo!|wie eklig!",
    )
    step("Lücken & Sätze") {
        gap("___ vuol dire «negozio»?", "Cosa", "Che cosa", explain = "**Cosa vuol dire …?** = Was bedeutet …?", prompt = "Welches Fragewort?")
        gap("___ è Palermo?", "Dove", explain = "**Dove è** → meist verkürzt: **Dov'è Palermo?**", prompt = "Welches Fragewort?")
        gap("___ costa una focaccia?", "Quanto", explain = "**Quanto** costa …? = Wie viel kostet …?", prompt = "Welches Fragewort?")
        gap("___ piazze ci sono a Roma?", "Quante", explain = "piazze ist feminin Plural → **Quante**.", prompt = "Welches Fragewort?")
        gap("Perché ti piace Roma? – ___ è stupenda!", "Perché", explain = "**Perché** = warum und weil.", prompt = "Ergänze.")
        gap("Un negozio ___ (moderno)", "moderno", explain = "maskulin Singular → **moderno**.", prompt = "Passe das Adjektiv an.")
        gap("Le librerie ___ (moderno)", "moderne", explain = "feminin Plural → **moderne**.", prompt = "Passe das Adjektiv an.")
        gap("I musei ___ (interessante)", "interessanti", explain = "Typ 2, Plural → **interessanti**.", prompt = "Passe das Adjektiv an.")
        gap("Le chiese ___ (antico)", "antiche", explain = "-co → feminin Plural mit h: **antiche**.", prompt = "Passe das Adjektiv an.")
        gap("Questa città è ___ bella.", "molto", explain = "„sehr“ vor Adjektiv: **molto** bleibt gleich.", prompt = "Ergänze.")
        gap("C'è ___ gente in città.", "molta", explain = "„viel“ vor Nomen passt sich an: gente feminin → **molta**.", prompt = "Passe molto an.")
        gap("Ci sono ___ palazzi in città.", "molti", explain = "palazzi maskulin Plural → **molti**.", prompt = "Passe molto an.")
        choice("Una ___ città.", listOf("bella", "bello", "belle"), 0, "città feminin Singular → **bella**.", prompt = "Wähle die richtige Form.")
        choice("Due ___ negozi.", listOf("bei", "belli", "bel"), 0, "Vor dem Nomen wie il → i: **bei** negozi.", prompt = "Wähle die richtige Form.")
        choice("Un ___ panino.", listOf("buon", "buono", "buoni"), 0, "Wie un → **buon** panino.", prompt = "Wähle die richtige Form.")
        choice("Anna è molto ___ in matematica.", listOf("brava", "buona", "bella"), 0, "Gut in etwas = **bravo/a**.", prompt = "Welches Adjektiv?")
        choice("Questa pizza è molto ___!", listOf("buona", "brava", "bene"), 0, "Etwas Leckeres = **buono/a**.", prompt = "Welches Adjektiv?")
        choice("Come stai? – Sto ___, grazie.", listOf("bene", "buono", "bravo"), 0, "Adverb: **bene**.", prompt = "Welches Wort?")
        order("Was bedeutet „negozio“?", "Cosa vuol dire negozio?")
        order("Wie viel kostet eine Focaccia?", "Quanto costa una focaccia?")
        order("Diese Stadt ist sehr schön.", "Questa città è molto bella.")
        order("Was für eine schöne Stadt!", "Che bella città!")
    }
    step("Übersetzen & Hören") {
        translate("Übersetze ins Italienische.", "Wo ist Palermo?", "Dov'è Palermo?", "Dove è Palermo?", explain = "**Dov'è** = dove + è.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Welche Kurse besuchst du?", "Quali corsi segui?", explain = "Plural → **Quali**.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Wie schön!", "Che bello!", "Che bella!", explain = "**Che + Adjektiv**.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Was für ein Glück!", "Che fortuna!", explain = "**Che + Nomen**.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Eine neue Buchhandlung.", "Una nuova libreria.", explain = "nuovo steht oft vor dem Nomen: **una nuova libreria**.", sourceIsItalian = false)
        translate("Übersetze ins Deutsche.", "Perché ti piace Roma?", "Warum gefällt dir Rom?", "Warum magst du Rom?", explain = "**Perché** = warum.", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Chi è lui?", "Wer ist er?", explain = "**Chi** = wer.", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Che noia!", "Wie langweilig!", "Was für eine Langeweile!", explain = "**Che noia!**", sourceIsItalian = true)
        dictation("Dov'è Palermo?", "Dov'è Palermo?", "Dove è Palermo?")
        dictation("Che bella città!", "Che bella città!")
        dictation("Questa pizza è molto buona!", "Questa pizza è molto buona!")
        dictation("Quante piazze ci sono a Roma?", "Quante piazze ci sono a Roma?")
        listen("Quanto costa una focaccia?", listOf("Wie viel kostet eine Focaccia?", "Wo gibt es eine Focaccia?", "Wann kommt die Focaccia?", "Wie schmeckt die Focaccia?"), 0, "**Quanto costa una focaccia?**")
        listen("C'è molta gente in città.", listOf("In der Stadt sind viele Leute.", "Die Stadt ist sehr klein.", "In der Stadt ist viel Verkehr.", "Die Leute sind sehr nett."), 0, "**molta gente** = viele Leute.")
        listen("Che peccato!", listOf("Wie schade!", "Wie schön!", "Was für ein Glück!", "Wie eklig!"), 0, "**Che peccato!** = Wie schade!")
    }
    reading(
        "Una piccola città",
        "Vivo in una piccola città in Italia. La città è molto bella e interessante. In centro c'è una grande piazza con una fontana e una chiesa antica. Ci sono molti negozi moderni, una libreria e una panetteria. La mattina c'è molta gente e molto traffico. Quanto costa una focaccia? Poco! La focaccia della panetteria è molto buona. Che bella città!",
        "Ich lebe in einer kleinen Stadt in Italien. Die Stadt ist sehr schön und interessant. Im Zentrum gibt es einen großen Platz mit einem Brunnen und einer alten Kirche. Es gibt viele moderne Geschäfte, eine Buchhandlung und eine Bäckerei. Morgens sind viele Leute da und viel Verkehr. Wie viel kostet eine Focaccia? Wenig! Die Focaccia aus der Bäckerei ist sehr gut. Was für eine schöne Stadt!",
    ) {
        ask("Wie ist die Stadt?", listOf("Klein, schön und interessant", "Groß und modern", "Alt und hässlich", "Laut und langweilig"), 0, "**piccola … bella e interessante**")
        ask("Was steht auf dem großen Platz?", listOf("Ein Brunnen und eine Kirche", "Ein Museum", "Ein Bahnhof", "Eine Bäckerei"), 0, "**una fontana e una chiesa antica**")
        ask("Was ist morgens in der Stadt?", listOf("Viele Leute und viel Verkehr", "Nichts los", "Nur Touristen", "Alles geschlossen"), 0, "**molta gente e molto traffico**")
        ask("Wie ist die Focaccia?", listOf("Sehr gut", "Sehr teuer", "Schlecht", "Kalt"), 0, "**molto buona**")
    }
}
