package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.row

/** Kurs A1 · Unit 4 – nach den Themen von Spunti: Italiano elementare 1, Unità 4 («È ora di descrivere»). */
val a1u4 = courseUnit(
    "a1u4", 4, "A1", "Famiglia e casa", "Familie, Haus, Personen beschreiben, Possessiva", "È ora di descrivere",
    links = listOf("aggettivi_possessivi", "preposizioni", "presente_irregolare"), after = listOf(a1u1, a1u2, a1u3),
) {
    intro("**Was dich erwartet:** Du stellst deine Familie vor, beschreibst Wohnung und Menschen. Besonders wichtig: „mein/dein/sein“ (Possessiva) und die Präpositionen mit Artikel.")
    explain {
        heading("Possessiva")
        table("", "m. Sg.", "f. Sg.", "m. Pl.", "f. Pl.") {
            listOf(row("mein", "il mio", "la mia", "i miei", "le mie"), row("dein", "il tuo", "la tua", "i tuoi", "le tue"), row("sein/ihr/Ihr", "il suo", "la sua", "i suoi", "le sue"), row("unser", "il nostro", "la nostra", "i nostri", "le nostre"), row("euer", "il vostro", "la vostra", "i vostri", "le vostre"), row("ihr (Pl.)", "il loro", "la loro", "i loro", "le loro"))
        }
        tip("Bei Verwandten im **Singular** entfällt der Artikel: **mia madre**, **tuo fratello** – aber im Plural mit Artikel: **i miei genitori**. (Ausnahme: **la mia mamma**, **il mio papà**).")
        heading("Präposition + Artikel")
        text("**su + il = sul**, **a + il = al**, **in + la = nella**, **di + il = del**: Il gatto è **sul** divano. Vivo **nella** casa dei nonni.")
        heading("Beschreiben")
        text("Adjektive auf **-o** ändern sich (alto, alta, alti, alte), Adjektive auf **-e** nur im Plural (gentile → gentili).")
    }
    group(
        "Familie",
        "la famiglia|die Familie",
        "la madre|die Mutter",
        "il padre|der Vater",
        "i genitori|die Eltern",
        "il fratello|der Bruder",
        "la sorella|die Schwester",
        "il figlio|der Sohn",
        "la figlia|die Tochter",
        "il nonno|der Großvater",
        "la nonna|die Großmutter",
        "lo zio|der Onkel",
        "la zia|die Tante",
        "il cugino|der Cousin",
        "la cugina|die Cousine",
        "il marito|der Ehemann",
        "la moglie|die Ehefrau",
    )
    group(
        "Haus & Zimmer",
        "la casa|das Haus",
        "l'appartamento|die Wohnung",
        "la camera da letto|das Schlafzimmer",
        "la cucina|die Küche",
        "il bagno|das Badezimmer",
        "il soggiorno|das Wohnzimmer",
        "il giardino|der Garten",
        "il balcone|der Balkon",
        "la finestra|das Fenster",
        "la porta|die Tür",
        "il letto|das Bett",
        "il tavolo|der Tisch",
        "la sedia|der Stuhl",
        "il divano|das Sofa",
        "il piano|das Stockwerk",
    )
    group(
        "Personen beschreiben",
        "alto|groß (Person)",
        "basso|klein (Person)",
        "giovane|jung",
        "anziano|älter, alt",
        "simpatico|sympathisch",
        "antipatico|unsympathisch",
        "gentile|freundlich",
        "divertente|lustig",
        "serio|ernst",
        "biondo|blond",
        "moro|dunkelhaarig",
        "i capelli|die Haare",
        "gli occhi|die Augen",
        "un po'|ein bisschen",
    )
    step("Lücken & Sätze") {
        gap("Questa è ___ madre. (meine)", "mia", explain = "Verwandter im Singular: **mia madre** (ohne Artikel).", prompt = "Welches Possessivum?")
        gap("Questi sono ___ nonni. (meine)", "i miei", explain = "Plural mit Artikel: **i miei nonni**.", prompt = "Welches Possessivum?")
        gap("___ fratello è alto. (dein)", "Tuo", explain = "**tuo fratello** (ohne Artikel).", prompt = "Welches Possessivum?")
        gap("Mia sorella è ___. (alto)", "alta", explain = "sorella feminin → **alta**.", prompt = "Passe das Adjektiv an.")
        gap("I miei cugini sono ___. (simpatico)", "simpatici", explain = "Plural maskulin → **simpatici**.", prompt = "Passe das Adjektiv an.")
        gap("Il gatto è ___ divano. (auf dem)", "sul", explain = "su + il = **sul**.", prompt = "Präposition + Artikel.")
        gap("Noi ___ la cena. (fare)", "facciamo", explain = "fare: noi **facciamo**.", prompt = "Konjugiere im Präsens.")
        gap("Tu ___ da Roma? (venire)", "vieni", explain = "venire: tu **vieni**.", prompt = "Konjugiere im Präsens.")
        choice("___ casa è grande. (Marcos Haus)", listOf("La sua", "Il suo", "La mia"), 0, "casa ist feminin → **la sua**.", prompt = "Welches Possessivum?")
        choice("La cucina è ___ piano terra.", listOf("al", "sul", "nel"), 0, "**al piano terra** = im Erdgeschoss.", prompt = "Welche Präposition?")
        order("Meine Schwester hat blonde Haare.", "Mia sorella ha i capelli biondi.")
        order("Meine Großeltern wohnen in einem Haus mit Garten.", "I miei nonni abitano in una casa con giardino.")
        order("In meinem Zimmer gibt es ein Bett und ein Fenster.", "Nella mia camera c'è un letto e una finestra.")
        order("Mein Bruder ist groß und sehr sympathisch.", "Mio fratello è alto e molto simpatico.")
    }
    step("Übersetzen & Hören") {
        translate("Übersetze ins Italienische.", "Das ist meine Familie.", "Questa è la mia famiglia.", "Ecco la mia famiglia.", explain = "**la mia famiglia** (Kollektiv: mit Artikel).", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Wir haben ein Haus mit Garten.", "Abbiamo una casa con giardino.", "Abbiamo una casa con il giardino.", explain = "**avere**: noi **abbiamo**.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Meine Schwester ist jung und lustig.", "Mia sorella è giovane e divertente.", explain = "Adjektive auf -e: giovane, divertente.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Ich habe zwei Brüder.", "Ho due fratelli.", explain = "**Ho due fratelli.**", sourceIsItalian = false)
        translate("Übersetze ins Deutsche.", "Dov'è la tua camera?", "Wo ist dein Zimmer?", explain = "**la tua camera** = dein Zimmer.", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Mio nonno è anziano.", "Mein Großvater ist alt.", "Mein Opa ist alt.", "Mein Großvater ist älter.", explain = "**anziano** = älter / alt.", sourceIsItalian = true)
        dictation("La mia famiglia è grande.", "La mia famiglia è grande.")
        dictation("Ho due fratelli e una sorella.", "Ho due fratelli e una sorella.")
        dictation("La cucina è piccola.", "La cucina è piccola.")
        listen("Mia zia abita in un appartamento.", listOf("Meine Tante wohnt in einer Wohnung.", "Mein Onkel wohnt in einem Haus.", "Meine Tante hat einen Garten.", "Meine Mutter ist in der Küche."), 0, "**Mia zia abita in un appartamento.**")
        listen("I miei genitori sono simpatici.", listOf("Meine Eltern sind sympathisch.", "Meine Eltern sind jung.", "Meine Großeltern sind lustig.", "Meine Geschwister sind groß."), 0, "**I miei genitori sono simpatici.**")
    }
    reading(
        "La famiglia di Giulia",
        "Mi chiamo Giulia e ho una famiglia grande. Mia madre si chiama Paola e mio padre si chiama Marco. Ho un fratello, Luca, e una sorella, Anna. Mio fratello è alto e un po' serio, mia sorella è giovane e molto divertente. I miei nonni vivono in campagna, in una casa con un grande giardino. La domenica andiamo tutti da loro e mangiamo insieme.",
        "Ich heiße Giulia und habe eine große Familie. Meine Mutter heißt Paola und mein Vater heißt Marco. Ich habe einen Bruder, Luca, und eine Schwester, Anna. Mein Bruder ist groß und ein bisschen ernst, meine Schwester ist jung und sehr lustig. Meine Großeltern leben auf dem Land, in einem Haus mit einem großen Garten. Sonntags gehen wir alle zu ihnen und essen zusammen.",
    ) {
        ask("Wie viele Geschwister hat Giulia?", listOf("Zwei", "Eins", "Drei", "Keine"), 0, "**un fratello … e una sorella**")
        ask("Wie ist Luca?", listOf("Groß und ein bisschen ernst", "Jung und lustig", "Klein und freundlich", "Blond und sympathisch"), 0, "**Mio fratello è alto e un po' serio.**")
        ask("Wo wohnen die Großeltern?", listOf("Auf dem Land", "In der Stadt", "In Rom", "Am Meer"), 0, "**vivono in campagna**")
        ask("Was macht die Familie sonntags?", listOf("Sie isst bei den Großeltern", "Sie geht ins Museum", "Sie lernt zusammen", "Sie fährt ans Meer"), 0, "**andiamo tutti da loro e mangiamo insieme**")
    }
}
