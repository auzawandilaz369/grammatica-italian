package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.row

/** Kurs A1 · Unit 3 – nach den Themen von Spunti: Italiano elementare 1, Unità 3 («È ora di fare»). */
val a1u3 = courseUnit(
    "a1u3", 3, "A1", "Studio e tempo libero", "Wochentage, Studium, Verben im Präsens, Pläne", "È ora di fare",
    links = listOf("presente_regolare", "presente_irregolare"), after = listOf(a1u1, a1u2),
) {
    intro("**Was dich erwartet:** Du erzählst von deiner Woche, vom Studium und von deinen Plänen. Wichtig sind die Verben im Präsens – ausführlich erklärt in den Grammatik-Kapiteln unten.")
    explain {
        heading("Präsens – die drei Gruppen")
        table("", "parlare", "leggere", "dormire") {
            listOf(row("io", "parlo", "leggo", "dormo"), row("tu", "parli", "leggi", "dormi"), row("lui/lei", "parla", "legge", "dorme"), row("noi", "parliamo", "leggiamo", "dormiamo"), row("voi", "parlate", "leggete", "dormite"), row("loro", "parlano", "leggono", "dormono"))
        }
        heading("volere, dovere, potere")
        table("", "volere", "dovere", "potere") {
            listOf(row("io", "voglio", "devo", "posso"), row("tu", "vuoi", "devi", "puoi"), row("lui/lei", "vuole", "deve", "può"), row("noi", "vogliamo", "dobbiamo", "possiamo"), row("voi", "volete", "dovete", "potete"), row("loro", "vogliono", "devono", "possono"))
        }
        tip("Nach **volere / dovere / potere** steht der Infinitiv: **Voglio uscire, ma devo studiare.**")
        heading("Wochentage")
        text("Ohne Artikel = heute/diese Woche (**lunedì ho lezione**). Mit Artikel = jeden Montag (**il lunedì ho lezione**).")
        heading("Monate")
        text("gennaio, febbraio, marzo, aprile, maggio, giugno, luglio, agosto, settembre, ottobre, novembre, dicembre – klein geschrieben.")
    }
    group(
        "Tage & Jahreszeiten",
        "lunedì|Montag",
        "martedì|Dienstag",
        "mercoledì|Mittwoch",
        "giovedì|Donnerstag",
        "venerdì|Freitag",
        "sabato|Samstag",
        "domenica|Sonntag",
        "la primavera|der Frühling",
        "l'estate|der Sommer",
        "l'autunno|der Herbst",
        "l'inverno|der Winter",
        "oggi|heute",
        "domani|morgen",
        "ieri|gestern",
    )
    group(
        "Studium",
        "l'università|die Universität",
        "il corso|der Kurs",
        "la lezione|die Unterrichtsstunde",
        "l'esame|die Prüfung",
        "la biblioteca|die Bibliothek",
        "il libro|das Buch",
        "la storia|die Geschichte",
        "la matematica|die Mathematik",
        "la biologia|die Biologie",
        "l'informatica|die Informatik",
        "la lingua|die Sprache",
        "lo studente|der Student",
        "la studentessa|die Studentin",
        "studiare|studieren, lernen",
        "imparare|lernen",
        "gli amici|die Freunde",
    )
    group(
        "Wichtige Verben",
        "parlare|sprechen",
        "mangiare|essen",
        "bere|trinken",
        "leggere|lesen",
        "scrivere|schreiben",
        "dormire|schlafen",
        "capire|verstehen",
        "finire|beenden",
        "fare|machen, tun",
        "andare|gehen, fahren",
        "uscire|ausgehen",
        "volere|wollen",
        "potere|können",
        "dovere|müssen",
        "avere|haben",
        "abitare|wohnen",
    )
    step("Lücken & Sätze") {
        gap("Io ___ italiano. (parlare)", "parlo", explain = "-are: io parl**o**.", prompt = "Konjugiere im Präsens.")
        gap("Tu ___ la pizza. (mangiare)", "mangi", explain = "mangiare → tu mang**i** (ein i genügt).", prompt = "Konjugiere im Präsens.")
        gap("Lei ___ un libro. (leggere)", "legge", explain = "-ere: lui/lei legg**e**.", prompt = "Konjugiere im Präsens.")
        gap("Noi ___ all'università. (andare)", "andiamo", explain = "andare: noi **andiamo**.", prompt = "Konjugiere im Präsens.")
        gap("Io ___ venti anni. (avere)", "ho", explain = "avere: io **ho**.", prompt = "Konjugiere im Präsens.")
        gap("Marco ___ un caffè. (volere)", "vuole", explain = "volere: lui **vuole**.", prompt = "Konjugiere im Präsens.")
        gap("Noi ___ studiare. (dovere)", "dobbiamo", explain = "dovere: noi **dobbiamo**.", prompt = "Konjugiere im Präsens.")
        gap("Loro ___ la lezione. (capire)", "capiscono", explain = "capire (-isc-): loro cap**isc**ono.", prompt = "Konjugiere im Präsens.")
        choice("Oggi ___ lunedì.", listOf("è", "sono", "ha"), 0, "**Oggi è lunedì.**", prompt = "Wähle die richtige Form.")
        choice("Il martedì ___ lezione di storia.", listOf("ho", "sono", "faccio"), 0, "**avere lezione** = Unterricht haben.", prompt = "Wähle die richtige Form.")
        order("Ich studiere an der Universität Geschichte.", "Studio storia all'università.", "All'università studio storia.")
        order("Heute gehe ich mit Anna in die Bibliothek.", "Oggi vado in biblioteca con Anna.")
        order("Ich will ausgehen, aber ich muss lernen.", "Voglio uscire ma devo studiare.", "Voglio uscire, ma devo studiare.")
        order("Am Dienstag habe ich Mathematikunterricht.", "Il martedì ho lezione di matematica.")
    }
    step("Übersetzen & Hören") {
        translate("Übersetze ins Italienische.", "Am Montag habe ich Unterricht.", "Il lunedì ho lezione.", "Lunedì ho lezione.", explain = "**avere lezione**", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Ich will ein Buch lesen.", "Voglio leggere un libro.", explain = "volere + Infinitiv.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Wir gehen in die Bibliothek.", "Andiamo in biblioteca.", "Andiamo alla biblioteca.", explain = "**andare in biblioteca**", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Was studierst du?", "Che cosa studi?", "Cosa studi?", "Che studi?", explain = "**Che cosa studi?**", sourceIsItalian = false)
        translate("Übersetze ins Deutsche.", "Domani devo studiare.", "Morgen muss ich lernen.", "Morgen muss ich studieren.", explain = "**dovere** = müssen.", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Non capisco.", "Ich verstehe nicht.", explain = "**non capisco** = ich verstehe nicht.", sourceIsItalian = true)
        dictation("Oggi vado all'università.", "Oggi vado all'università.")
        dictation("Voglio bere un caffè.", "Voglio bere un caffè.")
        dictation("Studio la storia.", "Studio la storia.")
        listen("Il sabato dormo fino a tardi.", listOf("Samstags schlafe ich lange.", "Samstags gehe ich aus.", "Sonntags lerne ich.", "Freitags habe ich Unterricht."), 0, "**Il sabato dormo fino a tardi.**")
        listen("Devo preparare l'esame.", listOf("Ich muss die Prüfung vorbereiten.", "Ich will die Prüfung machen.", "Ich kann nicht lernen.", "Ich habe keine Prüfung."), 0, "**Devo preparare l'esame.**")
    }
    reading(
        "La settimana di Luca",
        "Luca è uno studente di storia. Il lunedì e il mercoledì ha lezione all'università. Il martedì studia in biblioteca. Il venerdì sera esce con gli amici e mangia una pizza. Il sabato dorme fino a tardi. La domenica vuole riposare, ma deve preparare l'esame.",
        "Luca ist Geschichtsstudent. Montags und mittwochs hat er Unterricht an der Universität. Dienstags lernt er in der Bibliothek. Freitagabend geht er mit Freunden aus und isst eine Pizza. Samstags schläft er lange. Sonntags will er sich ausruhen, muss aber die Prüfung vorbereiten.",
    ) {
        ask("Was studiert Luca?", listOf("Geschichte", "Mathematik", "Informatik", "Biologie"), 0, "**uno studente di storia**")
        ask("Wo lernt Luca am Dienstag?", listOf("In der Bibliothek", "An der Universität", "Zu Hause", "Im Café"), 0, "**Il martedì studia in biblioteca.**")
        ask("Was macht er am Freitagabend?", listOf("Er geht mit Freunden aus", "Er hat Unterricht", "Er schläft lange", "Er bereitet die Prüfung vor"), 0, "**esce con gli amici e mangia una pizza**")
        ask("Wann schläft Luca lange?", listOf("Samstags", "Sonntags", "Montags", "Freitags"), 0, "**Il sabato dorme fino a tardi.**")
        ask("Was muss Luca am Sonntag tun?", listOf("Die Prüfung vorbereiten", "Ausgehen", "Pizza essen", "In die Bibliothek gehen"), 0, "**deve preparare l'esame**")
    }
}
