package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.row

/**
 * Kurs A1 · Unit 6 – Spunti: Italiano elementare 1, Unità 6 («È ora di partire»). NEU in v1.4 (das Buch hat 6 Units).
 * Inhalt aus dem Buch: passato prossimo (avere/essere, Partizipien), Zeitangaben der Vergangenheit, Feiertage,
 * Urlaubswortschatz, Zeitadverbien. Beispielsätze aus dem Buch; Lesetexte, Übersetzungen und Übungen sind eigene Arbeit
 * auf Basis der Kapitel (CC BY-NC-SA).
 */
val a1u6 = courseUnit(
    "a1u6", 6, "A1", "In vacanza", "passato prossimo, Urlaub, Feiertage, Zeitadverbien", "È ora di partire",
    links = listOf("passato_avere", "passato_essere"), after = listOf(a1u1, a1u2, a1u3, a1u4, a1u5),
) {
    intro("**Was dich erwartet:** Du erzählst, was du gestern oder letztes Jahr gemacht hast (passato prossimo), sprichst über Urlaub und Feiertage und sagst, wie oft du etwas tust – Themen aus Unità 6 von Spunti.")
    explain {
        heading("Das passato prossimo")
        text("Für alles, was passiert ist – gestern oder vor zwei Jahren. *Ho ordinato un caffè* = ich habe einen Kaffee bestellt **und** ich bestellte einen Kaffee. Es besteht aus **zwei Wörtern**: Präsens von **avere oder essere** + **Partizip**.")
        table("Infinitiv", "Partizip", "Beispiel") {
            listOf(row("-are → -ato", "comprare → comprato", "Ho comprato una casa."), row("-ere → -uto", "ricevere → ricevuto", "Ho ricevuto un regalo."), row("-ire → -ito", "preferire → preferito", "Ho preferito il mare."))
        }
        text("**avere** nimmst du, wenn ein **direktes Objekt** folgt (*Ho ordinato un caffè, Ho conosciuto Federico*) – auch ohne Objekt (*Abbiamo mangiato, Non ho dormito*). **essere** nimmst du bei Verben der **Bewegung** (andare, partire, venire …) und bei Zuständen (nascere, diventare, morire, restare, stare, essere).")
        table("", "comprare", "partire") {
            listOf(
                row("io", "ho comprato", "sono partito/a"), row("tu", "hai comprato", "sei partito/a"),
                row("lui / lei / Lei", "ha comprato", "è partito / partita"), row("noi", "abbiamo comprato", "siamo partiti/e"),
                row("voi", "avete comprato", "siete partiti/e"), row("loro", "hanno comprato", "sono partiti/e"),
            )
        }
        text("Mit **avere** bleibt das Partizip gleich (comprato). Mit **essere** passt es sich dem Subjekt an wie ein Adjektiv: *sono partita* (eine Frau), *siamo partiti* (zwei Männer).")
        heading("Unregelmäßige Partizipien")
        table("Infinitiv", "Partizip", "Infinitiv", "Partizip") {
            listOf(
                row("aprire", "aperto", "mettere", "messo"), row("bere", "bevuto", "nascere", "nato (sono nato/a)"), row("chiedere", "chiesto", "perdere", "perso"),
                row("chiudere", "chiuso", "prendere", "preso"), row("dire", "detto", "scrivere", "scritto"), row("fare", "fatto", "vedere", "visto"),
                row("leggere", "letto", "venire", "venuto (sono venuto/a)"), row("essere / stare", "stato", "vivere", "vissuto"),
            )
        }
        heading("Zeitangaben der Vergangenheit")
        table("", "Bedeutung", "Beispiel") {
            listOf(
                row("ieri", "gestern", "Ieri ho fatto una passeggiata."), row("l'altro ieri", "vorgestern", "Lui è partito l'altro ieri."),
                row("fa", "vor (zeitlich)", "Due anni fa ho visitato la Germania."), row("poi", "dann", "Abbiamo preso un gelato, poi siamo partiti."),
                row("scorso", "letzte(r) (zuletzt vergangen)", "la settimana scorsa · sabato scorso"), row("ultimo", "letzter (in einer Reihe)", "l'ultima lezione del semestre"),
            )
        }
        heading("Zeitadverbien")
        table("", "Bedeutung", "Beispiel") {
            listOf(
                row("mai", "je(mals)", "Sei mai andato in Puglia?"), row("non … mai", "nie", "Non sono mai andato in Puglia."),
                row("appena", "gerade eben", "Sono appena andato in Puglia."), row("già", "schon", "Sono già andato in Puglia."),
                row("ancora / non … ancora", "noch / noch nicht", "Non sono ancora andato in Puglia."), row("non … più", "nicht mehr", "Non ho più fame."),
            )
        }
        text("Wie oft? **(quasi) sempre** (fast immer), **spesso, raramente, qualche volta / a volte, una volta all'anno, due volte alla settimana, non … (quasi) mai**.")
        heading("Feiertage")
        text("**Capodanno** (1. Jan), **Epifania** (6. Jan), **Pasqua** und **Pasquetta** (Ostern, Ostermontag), **Festa della Liberazione** (25. Apr), **Festa dei Lavoratori** (1. Mai), **Festa della Repubblica** (2. Jun), **Ferragosto** (15. Aug), **Ognissanti** (1. Nov), **Immacolata Concezione** (8. Dez), **Natale** (25. Dez), **Santo Stefano** (26. Dez). Dazu kommen lokale Feste, z. B. der Stadtpatron. Ein **ponte** („Brücke“) ist der freie Tag zwischen Feiertag und Wochenende.")
        heading("In vacanza")
        text("**andare in vacanza** / **fare una vacanza**, **fare una gita** (Ausflug). **In montagna:** il bosco, il sentiero, il rifugio, la tenda, gli scarponi, sciare, fare trekking, andare in campeggio. **Al mare / al lago:** la spiaggia, la sabbia, l'ombrellone, il costume da bagno, nuotare, prendere il sole, andare in barca, fare una passeggiata sul lungomare.")
    }
    group(
        "Zeit & Häufigkeit",
        "ieri|gestern",
        "l'altro ieri|vorgestern",
        "fa|vor (zeitlich)",
        "poi|dann / danach",
        "scorso|letzte(r) (zuletzt vergangen)",
        "ultimo|letzter (in einer Reihe)",
        "già|schon",
        "appena|gerade eben",
        "mai|je(mals)",
        "non … mai|nie",
        "non … ancora|noch nicht",
        "non … più|nicht mehr",
        "sempre|immer",
        "spesso|oft",
        "raramente|selten",
        "qualche volta|manchmal",
    )
    group(
        "Partizipien",
        "comprato|gekauft",
        "mangiato|gegessen",
        "preferito|bevorzugt",
        "andato|gegangen / gefahren",
        "partito|abgereist",
        "stato|gewesen",
        "fatto|gemacht",
        "detto|gesagt",
        "letto|gelesen",
        "scritto|geschrieben",
        "visto|gesehen",
        "preso|genommen",
        "bevuto|getrunken",
        "aperto|geöffnet",
        "chiuso|geschlossen",
        "venuto|gekommen",
        "nato|geboren",
        "vissuto|gelebt",
    )
    group(
        "Urlaub",
        "la vacanza|der Urlaub",
        "andare in vacanza|in Urlaub fahren",
        "la montagna|der Berg / das Gebirge",
        "il bosco|der Wald",
        "il sentiero|der Pfad",
        "la tenda|das Zelt",
        "la spiaggia|der Strand",
        "la sabbia|der Sand",
        "l'ombrellone|der Sonnenschirm",
        "il costume da bagno|der Badeanzug / die Badehose",
        "il lago|der See",
        "nuotare|schwimmen",
        "prendere il sole|sonnenbaden",
        "sciare|Ski fahren",
        "fare trekking|wandern (trekken)",
        "andare in campeggio|zelten gehen",
        "fare una gita|einen Ausflug machen",
    )
    group(
        "Feiertage",
        "Capodanno|Neujahr",
        "l'Epifania|Dreikönigstag (6. Januar)",
        "Pasqua|Ostern",
        "Pasquetta|Ostermontag",
        "Ferragosto|Mariä Himmelfahrt (15. August)",
        "Ognissanti|Allerheiligen",
        "Natale|Weihnachten",
        "Santo Stefano|zweiter Weihnachtstag",
        "il ponte|der Brückentag",
        "la festa|der Feiertag / das Fest",
    )
    step("Lücken & Sätze") {
        gap("Ieri io ___ una passeggiata. (fare)", "ho fatto", explain = "avere + Partizip: **ho fatto**.", prompt = "Bilde das passato prossimo.")
        gap("Noi ___ un gelato. (prendere)", "abbiamo preso", explain = "prendere → **preso**: abbiamo preso.", prompt = "Bilde das passato prossimo.")
        gap("Tu ___ un caffè? (ordinare)", "hai ordinato", explain = "-are → -ato: **hai ordinato**.", prompt = "Bilde das passato prossimo.")
        gap("Lei ___ una casa. (comprare)", "ha comprato", explain = "**ha comprato**.", prompt = "Bilde das passato prossimo.")
        gap("Io ___ a casa. (andare, ein Mann)", "sono andato", explain = "Bewegung → essere: **sono andato**.", prompt = "Bilde das passato prossimo.")
        gap("Io ___ alle nove. (partire, eine Frau)", "sono partita", explain = "essere + angepasstes Partizip: **sono partita**.", prompt = "Bilde das passato prossimo.")
        gap("Noi ___ alle nove. (partire, zwei Männer)", "siamo partiti", explain = "Plural maskulin: **siamo partiti**.", prompt = "Bilde das passato prossimo.")
        gap("Ho ___ un libro. (leggere)", "letto", explain = "leggere → **letto**.", prompt = "Ergänze das Partizip.")
        gap("Ho ___ una lettera. (scrivere)", "scritto", explain = "scrivere → **scritto**.", prompt = "Ergänze das Partizip.")
        gap("Hai ___ il film? (vedere)", "visto", explain = "vedere → **visto**.", prompt = "Ergänze das Partizip.")
        gap("Ho ___ la porta. (aprire)", "aperto", explain = "aprire → **aperto**.", prompt = "Ergänze das Partizip.")
        gap("Due anni ___ ho visitato la Germania.", "fa", explain = "**due anni fa** = vor zwei Jahren.", prompt = "Ergänze.")
        gap("Non sono ___ andato in Puglia. (nie)", "mai", explain = "**non … mai** = nie.", prompt = "Ergänze.")
        gap("Non sono ___ andato in Puglia. (noch nicht)", "ancora", explain = "**non … ancora** = noch nicht.", prompt = "Ergänze.")
        choice("Ieri ___ andata al mare.", listOf("sono", "ho", "ha"), 0, "andare → essere: **sono** andata.", prompt = "essere oder avere?")
        choice("Abbiamo ___ al ristorante. (mangiare)", listOf("mangiato", "mangiati", "mangiata"), 0, "Mit avere bleibt das Partizip gleich: **mangiato**.", prompt = "Wähle das Partizip.")
        choice("Hai già cenato? – No, non ho ___ cenato.", listOf("ancora", "già", "mai"), 0, "Gegenteil von già: **non … ancora**.", prompt = "Wähle das Adverb.")
        choice("Hai ancora fame? – No, non ho ___ fame.", listOf("più", "mai", "già"), 0, "Gegenteil von ancora: **non … più**.", prompt = "Wähle das Adverb.")
        order("Gestern habe ich einen Spaziergang gemacht.", "Ieri ho fatto una passeggiata.")
        order("Wir haben ein Eis genommen, dann sind wir abgefahren.", "Abbiamo preso un gelato, poi siamo partiti.")
        order("Ich habe einen Kaffee bestellt.", "Ho ordinato un caffè.")
    }
    step("Übersetzen & Hören") {
        translate("Übersetze ins Italienische.", "Ich habe ein Haus gekauft.", "Ho comprato una casa.", explain = "avere + comprato.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Ich bin nach Hause gegangen.", "Sono andato a casa.", "Sono andata a casa.", explain = "andare → essere, Partizip passt sich an.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Wir haben nicht geschlafen.", "Non abbiamo dormito.", explain = "**non** vor das Hilfsverb.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Vor zwei Jahren habe ich Deutschland besucht.", "Due anni fa ho visitato la Germania.", "Ho visitato la Germania due anni fa.", explain = "**due anni fa**.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Letzte Woche haben wir das Haus gewechselt.", "La settimana scorsa abbiamo cambiato casa.", "La scorsa settimana abbiamo cambiato casa.", explain = "**scorso** vor oder nach dem Nomen.", sourceIsItalian = false)
        translate("Übersetze ins Deutsche.", "Sei mai andato in Puglia?", "Bist du schon mal in Apulien gewesen?", "Bist du je nach Apulien gefahren?", "Bist du jemals in Apulien gewesen?", explain = "**mai** = je(mals).", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Ho già cenato.", "Ich habe schon zu Abend gegessen.", explain = "**già** = schon.", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Viaggio una volta all'anno con la mia famiglia.", "Ich reise einmal im Jahr mit meiner Familie.", "Ich verreise einmal im Jahr mit meiner Familie.", explain = "**una volta all'anno**.", sourceIsItalian = true)
        dictation("Ho comprato una casa.", "Ho comprato una casa.")
        dictation("Sono andato a casa.", "Sono andato a casa.")
        dictation("Non sono mai andato in Puglia.", "Non sono mai andato in Puglia.")
        dictation("Viaggio spesso con la mia famiglia.", "Viaggio spesso con la mia famiglia.")
        listen("Ieri ho fatto una passeggiata.", listOf("Gestern habe ich einen Spaziergang gemacht.", "Heute mache ich einen Ausflug.", "Morgen gehe ich spazieren.", "Gestern bin ich gereist."), 0, "**Ieri ho fatto una passeggiata.**")
        listen("Abbiamo preso un gelato, poi siamo partiti.", listOf("Wir haben ein Eis genommen, dann sind wir abgefahren.", "Wir nehmen ein Eis und fahren ab.", "Wir sind abgefahren und haben nichts gegessen.", "Wir haben Pizza gegessen."), 0, "**poi** = dann.")
        listen("Non ho più fame.", listOf("Ich habe keinen Hunger mehr.", "Ich habe noch Hunger.", "Ich habe nie Hunger.", "Ich habe großen Hunger."), 0, "**non … più** = nicht mehr.")
    }
    reading(
        "Un fine settimana al mare",
        "Ieri sono andata al mare con la mia famiglia. Abbiamo preso il sole sulla spiaggia e ho nuotato. Mio fratello ha letto un libro e i miei genitori hanno dormito sotto l'ombrellone. Poi abbiamo mangiato un panino e abbiamo bevuto un'aranciata. La settimana scorsa ho fatto una gita in montagna: ho fatto trekking e sono arrivata al rifugio. Non sono ancora andata in Puglia, ma voglio andare l'estate prossima!",
        "Gestern bin ich mit meiner Familie ans Meer gefahren. Wir haben am Strand in der Sonne gelegen und ich bin geschwommen. Mein Bruder hat ein Buch gelesen und meine Eltern haben unter dem Sonnenschirm geschlafen. Dann haben wir ein Brötchen gegessen und eine Orangenlimonade getrunken. Letzte Woche habe ich einen Ausflug in die Berge gemacht: Ich bin gewandert und zur Hütte gekommen. Ich bin noch nicht in Apulien gewesen, aber ich will nächsten Sommer hinfahren!",
    ) {
        ask("Wohin ist die Erzählerin gestern gefahren?", listOf("Ans Meer", "In die Berge", "In die Stadt", "Nach Apulien"), 0, "**Ieri sono andata al mare**")
        ask("Was hat ihr Bruder gemacht?", listOf("Er hat ein Buch gelesen", "Er ist geschwommen", "Er hat geschlafen", "Er hat gekocht"), 0, "**Mio fratello ha letto un libro**")
        ask("Was hat sie letzte Woche gemacht?", listOf("Einen Ausflug in die Berge", "Eine Reise nach Rom", "Nichts", "Einen Kurs besucht"), 0, "**la settimana scorsa ho fatto una gita in montagna**")
        ask("Wo ist sie noch nicht gewesen?", listOf("In Apulien", "In den Bergen", "Am Meer", "In Mailand"), 0, "**Non sono ancora andata in Puglia**")
    }
    reading(
        "Le feste in Italia",
        "Il primo gennaio è Capodanno e il sei gennaio è l'Epifania. A primavera ci sono Pasqua e Pasquetta. Il venticinque aprile è la Festa della Liberazione e il primo maggio è la Festa dei Lavoratori. Il due giugno è la Festa della Repubblica. Il quindici agosto è Ferragosto: molti italiani vanno in vacanza. Il primo novembre è Ognissanti. A dicembre ci sono l'Immacolata, Natale e Santo Stefano. Se una festa è di giovedì, molti fanno il ponte e non lavorano anche il venerdì!",
        "Am ersten Januar ist Neujahr und am sechsten Januar ist Dreikönigstag. Im Frühling gibt es Ostern und Ostermontag. Am 25. April ist der Tag der Befreiung und am 1. Mai der Tag der Arbeit. Am 2. Juni ist der Tag der Republik. Am 15. August ist Ferragosto: Viele Italiener fahren in Urlaub. Am 1. November ist Allerheiligen. Im Dezember gibt es Mariä Empfängnis, Weihnachten und den zweiten Weihnachtstag. Wenn ein Feiertag auf einen Donnerstag fällt, machen viele eine „Brücke“ und arbeiten auch am Freitag nicht!",
    ) {
        ask("Wann ist Ferragosto?", listOf("Am 15. August", "Am 1. Mai", "Am 2. Juni", "Am 25. Dezember"), 0, "**Il quindici agosto è Ferragosto**")
        ask("Welcher Feiertag ist am 2. Juni?", listOf("Festa della Repubblica", "Festa dei Lavoratori", "Ognissanti", "Capodanno"), 0, "**Il due giugno è la Festa della Repubblica.**")
        ask("Was tun viele Italiener an Ferragosto?", listOf("Sie fahren in Urlaub", "Sie arbeiten", "Sie gehen zur Uni", "Sie bleiben zu Hause"), 0, "**molti italiani vanno in vacanza**")
        ask("Was bedeutet „fare il ponte“?", listOf("Den Tag zwischen Feiertag und Wochenende freinehmen", "Eine Brücke bauen", "In den Bergen wandern", "Am Meer schwimmen"), 0, "**fanno il ponte e non lavorano anche il venerdì**")
    }
}
