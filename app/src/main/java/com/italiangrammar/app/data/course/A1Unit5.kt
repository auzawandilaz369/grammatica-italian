package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.row

/** Kurs A1 · Unit 5 – nach den Themen von Spunti: Italiano elementare 1, Unità 5 («È ora di partire»). */
val a1u5 = courseUnit(
    "a1u5", 5, "A1", "Vacanze e feste", "Reisen, Feste, Passato prossimo, Zeitangaben", "È ora di partire",
    links = listOf("passato_avere", "passato_essere"), after = listOf(a1u1, a1u2, a1u3, a1u4),
) {
    intro("**Was dich erwartet:** Du erzählst von Urlaub und Festen – in der Vergangenheit. Dafür brauchst du das passato prossimo (avere/essere + Partizip), ausführlich in den Grammatik-Kapiteln unten.")
    explain {
        heading("Passato prossimo")
        text("**avere** (meist) oder **essere** (Bewegung, Zustandsänderung, reflexiv) + Partizip. Mit **essere** richtet sich das Partizip nach dem Subjekt: **sono andato / sono andata**.")
        table("", "mangiare", "andare") {
            listOf(row("io", "ho mangiato", "sono andato/a"), row("tu", "hai mangiato", "sei andato/a"), row("lui/lei", "ha mangiato", "è andato/a"), row("noi", "abbiamo mangiato", "siamo andati/e"), row("voi", "avete mangiato", "siete andati/e"), row("loro", "hanno mangiato", "sono andati/e"))
        }
        tip("Unregelmäßige Partizipien merken: **fatto** (fare), **stato** (essere), **visto** (vedere), **preso** (prendere).")
        heading("Wann war das?")
        text("**ieri**, **l'anno scorso**, **due giorni fa**: stehen meist vorne oder hinten im Satz. **già** = schon, **non … mai** = nie.")
    }
    group(
        "Reisen & Urlaub",
        "la vacanza|der Urlaub",
        "il viaggio|die Reise",
        "il mare|das Meer",
        "la montagna|der Berg, das Gebirge",
        "la spiaggia|der Strand",
        "l'albergo|das Hotel",
        "la valigia|der Koffer",
        "il biglietto|die Fahrkarte",
        "il treno|der Zug",
        "l'aereo|das Flugzeug",
        "la macchina|das Auto",
        "partire|abfahren, abreisen",
        "tornare|zurückkehren",
        "viaggiare|reisen",
        "visitare|besichtigen",
        "comprare|kaufen",
    )
    group(
        "Feste & Traditionen",
        "la festa|das Fest, die Party",
        "il Natale|Weihnachten",
        "la Pasqua|Ostern",
        "il Capodanno|Silvester, Neujahr",
        "Ferragosto|Mariä Himmelfahrt (15. August)",
        "il compleanno|der Geburtstag",
        "il regalo|das Geschenk",
        "buon compleanno!|alles Gute zum Geburtstag!",
        "buon Natale!|frohe Weihnachten!",
        "buon anno!|frohes neues Jahr!",
        "auguri!|alles Gute!",
        "la tradizione|die Tradition",
        "il carnevale|der Karneval",
    )
    group(
        "Zeit in der Vergangenheit",
        "ieri|gestern",
        "ieri sera|gestern Abend",
        "l'anno scorso|letztes Jahr",
        "la settimana scorsa|letzte Woche",
        "due giorni fa|vor zwei Tagen",
        "già|schon",
        "mai|nie, jemals",
        "sempre|immer",
        "spesso|oft",
        "qualche volta|manchmal",
        "di solito|normalerweise",
        "una volta|einmal",
    )
    step("Lücken & Sätze") {
        gap("Ieri ho ___ una pizza. (mangiare)", "mangiato", explain = "ho + **mangiato**.", prompt = "Bilde das Partizip.")
        gap("Siamo ___ al mare. (andare, wir)", "andati", "andate", explain = "essere + **andati** (andate bei lauter Frauen).", prompt = "Bilde das Partizip.")
        gap("Abbiamo ___ il museo. (visitare)", "visitato", explain = "abbiamo + **visitato**.", prompt = "Bilde das Partizip.")
        gap("Maria è ___ a casa. (tornare)", "tornata", explain = "essere + Partizip nach dem Subjekt: Maria → **tornata**.", prompt = "Bilde das Partizip.")
        gap("Ho ___ un regalo per Anna. (comprare)", "comprato", explain = "ho + **comprato**.", prompt = "Bilde das Partizip.")
        gap("Voi avete ___ la valigia? (fare)", "fatto", explain = "fare → **fatto** (unregelmäßig).", prompt = "Bilde das Partizip.")
        gap("Siamo ___ in vacanza. (partire)", "partiti", "partite", explain = "essere + **partiti**.", prompt = "Bilde das Partizip.")
        choice("Ieri sera ___ mangiato fuori.", listOf("abbiamo", "siamo", "avete"), 0, "mangiare nimmt **avere**: abbiamo mangiato.", prompt = "avere oder essere?")
        choice("Marco ___ partito due giorni fa.", listOf("è", "ha", "sono"), 0, "partire nimmt **essere**: è partito.", prompt = "avere oder essere?")
        choice("Buon ___, Anna! (Geburtstag)", listOf("compleanno", "Natale", "anno"), 0, "**Buon compleanno!**", prompt = "Welcher Wunsch passt?")
        order("Gestern bin ich mit meinen Freunden ans Meer gefahren.", "Ieri sono andato al mare con i miei amici.")
        order("Wir haben letztes Jahr Rom besichtigt.", "Abbiamo visitato Roma l'anno scorso.", "L'anno scorso abbiamo visitato Roma.")
        order("Der Zug ist vor zwei Stunden abgefahren.", "Il treno è partito due ore fa.")
        order("Ich habe ein Geschenk für Annas Geburtstag gekauft.", "Ho comprato un regalo per il compleanno di Anna.")
    }
    step("Übersetzen & Hören") {
        translate("Übersetze ins Italienische.", "Gestern bin ich ans Meer gefahren.", "Ieri sono andato al mare.", "Ieri sono andata al mare.", explain = "andare → **sono andato/a**.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Wir haben Rom besichtigt.", "Abbiamo visitato Roma.", explain = "visitare nimmt avere.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Frohe Weihnachten!", "Buon Natale!", explain = "**Buon Natale!**", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Ich habe eine Fahrkarte gekauft.", "Ho comprato un biglietto.", explain = "**Ho comprato un biglietto.**", sourceIsItalian = false)
        translate("Übersetze ins Deutsche.", "Siamo partiti ieri.", "Wir sind gestern abgefahren.", "Wir sind gestern abgereist.", "Wir sind gestern losgefahren.", explain = "**partire** = abfahren / abreisen.", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Non sono mai stato a Roma.", "Ich war noch nie in Rom.", explain = "**non … mai** = noch nie.", sourceIsItalian = true)
        dictation("Ieri sono tornato a casa.", "Ieri sono tornato a casa.", "Ieri sono tornata a casa.")
        dictation("Buon compleanno, Anna!", "Buon compleanno, Anna!")
        dictation("Abbiamo visitato il museo.", "Abbiamo visitato il museo.")
        listen("L'anno scorso siamo andati in montagna.", listOf("Letztes Jahr sind wir in die Berge gefahren.", "Letztes Jahr waren wir am Meer.", "Dieses Jahr fahren wir in die Berge.", "Gestern sind wir in den Bergen gewesen."), 0, "**L'anno scorso siamo andati in montagna.**")
        listen("Ho comprato un regalo per mia madre.", listOf("Ich habe ein Geschenk für meine Mutter gekauft.", "Ich habe meiner Mutter ein Buch gegeben.", "Meine Mutter hat ein Geschenk gekauft.", "Ich kaufe ein Geschenk für Anna."), 0, "**Ho comprato un regalo per mia madre.**")
    }
    reading(
        "Le vacanze di Marco",
        "L'estate scorsa Marco è andato al mare con la famiglia. Sono partiti in macchina il sabato mattina e sono arrivati in albergo la sera. Hanno passato una settimana in spiaggia. A Ferragosto hanno mangiato in un ristorante e hanno comprato un regalo per la nonna. Poi sono tornati a casa. Che bella vacanza!",
        "Letzten Sommer ist Marco mit der Familie ans Meer gefahren. Sie sind samstagmorgens mit dem Auto abgefahren und abends im Hotel angekommen. Sie haben eine Woche am Strand verbracht. An Ferragosto haben sie in einem Restaurant gegessen und ein Geschenk für die Oma gekauft. Dann sind sie nach Hause zurückgekehrt. Was für ein schöner Urlaub!",
    ) {
        ask("Wie sind sie gereist?", listOf("Mit dem Auto", "Mit dem Zug", "Mit dem Flugzeug", "Zu Fuß"), 0, "**in macchina**")
        ask("Wie lange waren sie am Strand?", listOf("Eine Woche", "Zwei Tage", "Einen Monat", "Ein Wochenende"), 0, "**una settimana in spiaggia**")
        ask("Was haben sie an Ferragosto gemacht?", listOf("Im Restaurant gegessen", "Eine Reise gemacht", "Ein Museum besucht", "Zu Hause gefeiert"), 0, "**hanno mangiato in un ristorante**")
        ask("Was haben sie für die Oma gekauft?", listOf("Ein Geschenk", "Eine Fahrkarte", "Einen Koffer", "Ein Eis"), 0, "**un regalo per la nonna**")
    }
}
