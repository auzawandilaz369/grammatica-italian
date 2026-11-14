package com.italiangrammar.app.data.content

import com.italiangrammar.app.data.chapter
import com.italiangrammar.app.data.row

val chPreposizioni = chapter("preposizioni", "Präpositionen", "di, a, da, in, su – und wie sie verschmelzen") {
    rule("Präpositionen") {
        heading("Die wichtigsten Präpositionen")
        table("Präp.", "Bedeutung", "Beispiel") {
            listOf(
                row("di", "von, aus (Herkunft)", "Sono di Monaco."),
                row("a", "in/nach (Stadt), zu, um (Uhrzeit)", "Abito a Roma. Alle otto."),
                row("da", "von … her, bei/zu (Person), seit", "Vengo da Berlino. Vado da Maria."),
                row("in", "in (Land, Region), mit (Verkehrsmittel)", "Abito in Italia. Vado in treno."),
                row("su", "auf, über", "Il libro è sul tavolo."),
                row("con / per", "mit / für", "con te, per te"),
                row("tra / fra", "zwischen, in (Zeit)", "tra dieci minuti"),
            )
        }
        heading("Verschmelzung mit dem Artikel")
        text("**di, a, da, in, su** verschmelzen mit dem bestimmten Artikel. con, per, tra/fra nicht (con il, per la).")
        table("", "il", "lo", "l'", "la", "i", "gli", "le") {
            listOf(
                row("di", "del", "dello", "dell'", "della", "dei", "degli", "delle"),
                row("a", "al", "allo", "all'", "alla", "ai", "agli", "alle"),
                row("da", "dal", "dallo", "dall'", "dalla", "dai", "dagli", "dalle"),
                row("in", "nel", "nello", "nell'", "nella", "nei", "negli", "nelle"),
                row("su", "sul", "sullo", "sull'", "sulla", "sui", "sugli", "sulle"),
            )
        }
        heading("Wohin? Wo? – feste Wendungen")
        table("a", "in", "da") {
            listOf(
                row("a casa", "in ufficio", "dal medico"),
                row("a scuola", "in banca", "da Maria"),
                row("al cinema", "in centro", "dal parrucchiere"),
                row("al mare", "in montagna", "dagli amici"),
                row("a piedi", "in treno / in macchina", ""),
            )
        }
        tip("Städte mit **a**, Länder und Regionen mit **in**: a Milano, in Italia, in Toscana.")
        tip("Seit = **da** + Präsens: Studio italiano da due anni. (Ich lerne seit zwei Jahren Italienisch.)")
        examples(
            "Le chiavi sono nella borsa." to "Die Schlüssel sind in der Tasche.",
            "Il negozio apre alle nove." to "Der Laden öffnet um neun.",
            "Stasera vado dai miei genitori." to "Heute Abend gehe ich zu meinen Eltern.",
        )
    }
    step("Einfache Präpositionen") {
        choice("Abito ___ Roma.", listOf("a", "in", "da", "di"), 0, "Städte mit a: a Roma.")
        choice("Abito ___ Germania.", listOf("a", "in", "da", "di"), 1, "Länder mit in: in Germania.")
        choice("Sono ___ Monaco.", listOf("a", "di", "in", "su"), 1, "Herkunft mit essere: sono di Monaco = ich komme aus München.")
        choice("Vado ___ treno.", listOf("in", "a", "con", "da"), 0, "Verkehrsmittel mit in: in treno, in macchina.")
        choice("Vado ___ piedi.", listOf("in", "a", "con", "da"), 1, "Feste Wendung: a piedi = zu Fuß.")
        gap("Domani vado ___ Maria.", "da", explain = "Zu einer Person gehen: da Maria.")
        gap("Studio italiano ___ due anni.", "da", explain = "Seit = da + Präsens.")
        gap("Questo regalo è ___ te.", "per", explain = "für = per.")
        choice("Il treno parte ___ dieci minuti.", listOf("tra", "da", "a", "di"), 0, "In (zeitlich, ab jetzt) = tra/fra: tra dieci minuti.")
        order("Ich wohne seit drei Jahren in Mailand.", "Abito a Milano da tre anni.", "Da tre anni abito a Milano.")
    }
    step("Verschmolzene Präpositionen") {
        choice("Il libro è ___ tavolo.", listOf("sul", "sullo", "sulla", "su il"), 0, "su + il = sul.")
        choice("Vado ___ stazione.", listOf("alla", "al", "all'", "a la"), 0, "a + la = alla.")
        choice("Le chiavi sono ___ borsa.", listOf("nella", "nel", "in la", "nelle"), 0, "in + la = nella.")
        gap("È la casa ___ zio di Anna.", "dello", explain = "di + lo = dello (vor z).")
        gap("Torno ___ufficio alle sei.", "dall'", explain = "da + l' = dall'.")
        gap("Il negozio apre ___ nove.", "alle", explain = "Uhrzeit: a + le = alle nove.")
        gap("I bambini giocano ___ giardino.", "nel", explain = "in + il = nel.")
        choice("Ho letto un articolo ___ studenti italiani.", listOf("sugli", "sui", "sulli", "su i"), 0, "su + gli = sugli (vor s+Konsonant).")
        error("Vado al cinema con gli amici alla otto.", "alla", "Vado al cinema con gli amici alle otto.", "Uhrzeiten sind Plural (le otto): alle otto. Nur l'una: all'una.")
        error("Il libro è nel zaino.", "nel", "Il libro è nello zaino.", "lo zaino → in + lo = nello.")
    }
    step("Wohin? Wo? Woher?") {
        choice("Stasera vado ___ cinema.", listOf("al", "nel", "a", "in"), 0, "Feste Wendung: al cinema.")
        choice("Lavoro ___ banca.", listOf("in", "alla", "a", "nella"), 0, "Feste Wendung: in banca.")
        choice("Devo andare ___ medico.", listOf("dal", "al", "nel", "da"), 0, "Zu einer Person mit Artikel: da + il = dal medico.")
        choice("Quest'estate andiamo ___ mare.", listOf("al", "nel", "a", "in"), 0, "Feste Wendung: al mare.")
        choice("D'inverno andiamo ___ montagna.", listOf("in", "a", "alla", "nella"), 0, "Feste Wendung: in montagna.")
        gap("Vengo ___ Berlino, ma sono di Monaco.", "da", explain = "Woher man gerade kommt: venire da.")
        gap("Oggi resto ___ casa tutto il giorno.", "a", explain = "Feste Wendung: a casa.")
        gap("Lavoro dalle nove ___ cinque.", "alle", explain = "von … bis: dalle … alle.")
        gap("Il prezzo ___ biglietti è alto.", "dei", explain = "di + i = dei.")
        order("Heute Abend gehe ich mit Freunden ins Restaurant.", "Stasera vado al ristorante con gli amici.", "Stasera vado con gli amici al ristorante.")
        error("Abito in Roma da cinque anni.", "in", "Abito a Roma da cinque anni.", "Bei Städten steht a: a Roma.")
    }
}
