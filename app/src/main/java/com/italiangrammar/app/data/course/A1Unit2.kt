package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.row

/** Kurs A1 · Unit 2 – nach den Themen von Spunti: Italiano elementare 1, Unità 2 («È ora di esplorare»). */
val a1u2 = courseUnit(
    "a1u2", 2, "A1", "In città", "Orte, Fragewörter, Uhrzeit, Beschreibungen", "È ora di esplorare",
    links = listOf("articoli", "preposizioni", "aggettivi_possessivi"), after = listOf(a1u1),
) {
    intro("**Was dich erwartet:** Du beschreibst eine Stadt, fragst nach dem Weg und sagst die Uhrzeit. Dazu: Adjektive, die sich dem Nomen anpassen.")
    explain {
        heading("Adjektive passen sich an")
        table("", "maskulin", "feminin") {
            listOf(row("Singular", "il museo antico", "la chiesa antica"), row("Plural", "i musei antichi", "le chiese antiche"), row("auf -e", "grande / grandi", "grande / grandi"))
        }
        heading("Uhrzeit")
        text("**Che ore sono?** / **Che ora è?** – Ab zwei Uhr: **sono le due**, **sono le tre** … Nur eins: **è l'una**. Dazu: **e un quarto** (Viertel nach), **e mezza** (halb danach), **meno un quarto** (Viertel vor).")
        examples("sono le tre e mezza" to "es ist halb vier (3:30)", "è l'una e un quarto" to "es ist Viertel nach eins", "sono le otto meno un quarto" to "es ist Viertel vor acht")
        heading("bello, buono, bravo, bene")
        text("**buono** = gut (Essen, Dinge), **bravo** = gut/tüchtig (Personen), **bello** = schön, **bene** = gut (Adverb: „sto bene“).")
        tip("Ausrufe: **Che bello!** (wie schön), **Che buono!** (wie lecker), **Che bella città!**")
    }
    group(
        "Orte in der Stadt",
        "la piazza|der Platz",
        "la chiesa|die Kirche",
        "il museo|das Museum",
        "la stazione|der Bahnhof",
        "il negozio|das Geschäft",
        "il mercato|der Markt",
        "il ristorante|das Restaurant",
        "la farmacia|die Apotheke",
        "la banca|die Bank",
        "il parco|der Park",
        "l'ospedale|das Krankenhaus",
        "la scuola|die Schule",
        "il ponte|die Brücke",
        "la strada|die Straße",
        "il castello|die Burg",
        "la fontana|der Brunnen",
    )
    group(
        "Fragen & Beschreiben",
        "dove|wo",
        "che cosa|was",
        "chi|wer",
        "quando|wann",
        "come|wie",
        "perché|warum / weil",
        "quanto|wie viel",
        "quale|welcher",
        "grande|groß",
        "piccolo|klein",
        "antico|alt (historisch)",
        "moderno|modern",
        "bello|schön",
        "brutto|hässlich",
        "tranquillo|ruhig",
        "affollato|überfüllt",
        "vicino|nah",
        "lontano|weit",
    )
    group(
        "Uhrzeit & Tageszeiten",
        "che ore sono?|wie spät ist es?",
        "sono le due|es ist zwei Uhr",
        "è l'una|es ist ein Uhr",
        "mezzogiorno|Mittag",
        "mezzanotte|Mitternacht",
        "e mezza|halb (nach der Stunde)",
        "e un quarto|Viertel nach",
        "meno un quarto|Viertel vor",
        "la mattina|der Morgen",
        "il pomeriggio|der Nachmittag",
        "la sera|der Abend",
        "la notte|die Nacht",
    )
    step("Lücken & Sätze") {
        gap("La stazione ___ vicina.", "è", explain = "essere: la stazione **è** vicina.", prompt = "Ergänze – essere.")
        gap("___ è il museo?", "Dove", explain = "**Dove** = wo.", prompt = "Welches Fragewort?")
        gap("La chiesa è ___. (antico)", "antica", explain = "chiesa ist feminin → **antica**.", prompt = "Passe das Adjektiv an.")
        gap("Le strade sono ___. (piccolo)", "piccole", explain = "Plural feminin → **piccole**.", prompt = "Passe das Adjektiv an.")
        gap("Il castello è molto ___. (bello)", "bello", explain = "castello maskulin → **bello**.", prompt = "Passe das Adjektiv an.")
        gap("Sono le ___ e un quarto. (3:15)", "tre", explain = "3:15 = **sono le tre e un quarto**.", prompt = "Welche Uhrzeit?")
        choice("___ ora è?", listOf("Che", "Dove", "Chi"), 0, "**Che ora è?** = wie spät ist es?", prompt = "Welches Fragewort?")
        choice("La piazza è grande e ___.", listOf("bella", "bello", "belli"), 0, "piazza feminin Singular → **bella**.", prompt = "Passe das Adjektiv an.")
        choice("Adesso ___ l'una.", listOf("è", "sono", "sei"), 0, "Nur bei eins: **è l'una**.", prompt = "Wähle die richtige Form.")
        order("Wo ist der Bahnhof?", "Dov'è la stazione?")
        order("Der Platz ist groß und sehr schön.", "La piazza è grande e molto bella.")
        order("Wie spät ist es? Es ist halb vier.", "Che ore sono? Sono le tre e mezza.")
        order("Das Museum ist nah am Bahnhof.", "Il museo è vicino alla stazione.")
    }
    step("Übersetzen & Hören") {
        translate("Übersetze ins Italienische.", "Die Stadt ist klein und ruhig.", "La città è piccola e tranquilla.", explain = "città ist feminin → piccola, tranquilla.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Wo ist die Apotheke?", "Dov'è la farmacia?", "Dove è la farmacia?", explain = "**Dov'è** = dove è.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Es ist zwei Uhr.", "Sono le due.", explain = "Ab zwei: **sono le …**", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Wie schön!", "Che bello!", "Che bella!", explain = "**Che bello!** (bei femininen Dingen: che bella!)", sourceIsItalian = false)
        translate("Übersetze ins Deutsche.", "Il mercato è affollato.", "Der Markt ist überfüllt.", "Der Markt ist voll.", explain = "**affollato** = überfüllt, voll.", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Il parco è lontano.", "Der Park ist weit weg.", "Der Park ist weit.", "Der Park ist weit entfernt.", explain = "**lontano** = weit.", sourceIsItalian = true)
        dictation("Dov'è la stazione?", "Dov'è la stazione?", "Dove è la stazione?")
        dictation("La chiesa è antica.", "La chiesa è antica.")
        dictation("Sono le tre e mezza.", "Sono le tre e mezza.")
        listen("Il museo è vicino alla piazza.", listOf("Das Museum ist nah am Platz.", "Das Museum ist weit weg.", "Die Kirche ist am Platz.", "Der Markt ist am Platz."), 0, "**Il museo è vicino alla piazza.**")
        listen("È mezzogiorno.", listOf("Es ist Mittag.", "Es ist Mitternacht.", "Es ist ein Uhr.", "Es ist Abend."), 0, "**mezzogiorno** = Mittag.")
    }
    reading(
        "La mia città",
        "Vivo in una piccola città in Italia. Il centro è antico e molto bello. C'è una grande piazza con una fontana e una chiesa. Il museo è vicino alla stazione. La mattina il mercato è affollato, ma la sera la piazza è tranquilla. Mi piace molto la mia città!",
        "Ich lebe in einer kleinen Stadt in Italien. Das Zentrum ist alt und sehr schön. Es gibt einen großen Platz mit einem Brunnen und einer Kirche. Das Museum ist nah am Bahnhof. Morgens ist der Markt voll, aber abends ist der Platz ruhig. Ich mag meine Stadt sehr!",
    ) {
        ask("Wie ist die Stadt?", listOf("Klein", "Groß", "Modern", "Laut"), 0, "**una piccola città**")
        ask("Was gibt es auf dem Platz?", listOf("Brunnen und Kirche", "Bahnhof und Markt", "Museum und Bank", "Park und Schule"), 0, "**una grande piazza con una fontana e una chiesa**")
        ask("Wo ist das Museum?", listOf("Nah am Bahnhof", "Auf dem Platz", "Im Park", "Weit weg"), 0, "**Il museo è vicino alla stazione.**")
        ask("Wann ist der Platz ruhig?", listOf("Abends", "Morgens", "Mittags", "Nie"), 0, "**la sera la piazza è tranquilla**")
    }
}
