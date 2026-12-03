package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.row

/**
 * Kurs A1 · Unit 4 – Spunti: Italiano elementare 1, Unità 4 («È ora di fare»).
 * Inhalt aus dem Buch (v1.4): Uhrzeit (che ora è / a che ora), fare + Redewendungen + Wetter, andare/uscire mit in/a/da,
 * venire, dire, dare, bere, sapere, volere, dovere, potere. Die beiden Lesetexte (Davide; Sara und Valeria) sind
 * gekürzte Fassungen der Texte der Buchautoren. Übersetzungen/Übungen sind eigene Arbeit (CC BY-NC-SA).
 */
val a1u4 = courseUnit(
    "a1u4", 4, "A1", "Che cosa fai?", "Uhrzeit, fare, andare, unregelmäßige Verben", "È ora di fare",
    links = listOf("presente_irregolare", "preposizioni"), after = listOf(a1u1, a1u2, a1u3),
) {
    intro("**Was dich erwartet:** Du sagst die Uhrzeit, erzählst deinen Tagesablauf, sagst, wohin du gehst, und lädst zu etwas ein – Themen aus Unità 4 von Spunti.")
    explain {
        heading("Die Uhrzeit")
        text("Fragen: **Che ora è?** / **Che ore sono?** – Antwort mit **sono le** + Uhrzeit, aber: **è l'una**, **è mezzogiorno**, **è mezzanotte**.")
        examples(
            "È l'una." to "Es ist ein Uhr.", "Sono le dieci." to "Es ist zehn Uhr.", "Sono le undici e dieci." to "Es ist zehn nach elf.",
            "Sono le dieci e un quarto." to "Es ist Viertel nach zehn.", "Sono le sette e mezza." to "Es ist halb acht.",
            "Sono le undici meno un quarto." to "Es ist Viertel vor elf.", "Sono le otto meno cinque." to "Es ist fünf vor acht.",
        )
        text("Umgangssprachlich: **le otto di mattina / di pomeriggio / di sera**. Offiziell (Fahrpläne) zählt man bis 24: **le 13, le 14** …")
        text("**A che ora?** (um wie viel Uhr?) – Antwort mit **a + le**: **alle** dieci, **all'**una, aber **a mezzogiorno / a mezzanotte**. Von – bis: **dalle** sei **alle** sette. Ungefähr: **verso le** cinque. Fast: **sono quasi le** cinque.")
        heading("fare – machen, tun")
        table("", "fare", "andare", "uscire") {
            listOf(row("io", "faccio", "vado", "esco"), row("tu", "fai", "vai", "esci"), row("lui, lei, Lei", "fa", "va", "esce"), row("noi", "facciamo", "andiamo", "usciamo"), row("voi", "fate", "andate", "uscite"), row("loro", "fanno", "vanno", "escono"))
        }
        text("**fare** steckt in vielen Ausdrücken: fare colazione (frühstücken), fare la doccia, fare il bagno, fare una passeggiata, fare un viaggio, fare una gita, fare un esame, fare la spesa (Lebensmittel einkaufen), fare shopping, fare due chiacchiere, fare attenzione, fare tardi, fare la fila, fare la valigia. Das Wetter: **Che tempo fa?** – Fa caldo. Fa freddo.")
        examples("Che cosa fai il martedì sera?" to "Was machst du dienstagabends?", "Studio, vado al corso di yoga, ceno con Paola e guardo la TV." to "Ich lerne, gehe zum Yogakurs, esse mit Paola zu Abend und sehe fern.")
        heading("andare – wohin?")
        table("in", "a", "da") {
            listOf(
                row("Länder, Regionen, viele Orte: in Italia, in Puglia, in montagna, in campagna, in città, in centro, in biblioteca, in palestra, in piscina", "Städte: a Bologna, ad Arezzo; a casa, a scuola, a lezione, a teatro, al cinema, al bar, al mare, al museo", "Personen: da Stefano, da me, da te, dai miei, dal dottore, dal dentista"),
            )
        }
        text("**andare a trovare** = besuchen: *Vado a trovare mia sorella domenica.* **uscire** (ausgehen) benutzt du ohne Ortsangabe: *Stasera esco con Matteo* – mit Ort nimmst du **andare**: *Stasera vado in piscina*.")
        heading("Unregelmäßige Verben")
        table("", "venire", "dire", "dare", "bere") {
            listOf(row("io", "vengo", "dico", "do", "bevo"), row("tu", "vieni", "dici", "dai", "bevi"), row("lui, lei, Lei", "viene", "dice", "dà", "beve"), row("noi", "veniamo", "diciamo", "diamo", "beviamo"), row("voi", "venite", "dite", "date", "bevete"), row("loro", "vengono", "dicono", "danno", "bevono"))
        }
        table("", "volere", "dovere", "potere", "sapere") {
            listOf(row("io", "voglio", "devo", "posso", "so"), row("tu", "vuoi", "devi", "puoi", "sai"), row("lui, lei, Lei", "vuole", "deve", "può", "sa"), row("noi", "vogliamo", "dobbiamo", "possiamo", "sappiamo"), row("voi", "volete", "dovete", "potete", "sapete"), row("loro", "vogliono", "devono", "possono", "sanno"))
        }
        text("Nach **volere, dovere, potere, sapere** steht der **Infinitiv**. *Conoscere* = kennen (Personen, Orte), *sapere* = wissen / können (gelernt).")
        examples("Non voglio andare dal dentista." to "Ich will nicht zum Zahnarzt gehen.", "Luisa deve studiare per un esame stasera?" to "Muss Luisa heute Abend für eine Prüfung lernen?", "Noi non possiamo uscire questo sabato." to "Wir können diesen Samstag nicht ausgehen.", "Lui non sa fare la torta al cioccolato." to "Er kann keinen Schokoladenkuchen backen.")
    }
    group(
        "Die Uhrzeit",
        "che ora è?|wie spät ist es?",
        "che ore sono?|wie spät ist es? (Plural)",
        "a che ora?|um wie viel Uhr?",
        "è l'una|es ist ein Uhr",
        "sono le due|es ist zwei Uhr",
        "mezzogiorno|Mittag (12 Uhr)",
        "mezzanotte|Mitternacht",
        "e un quarto|Viertel nach",
        "e mezza|halb (…:30)",
        "meno un quarto|Viertel vor",
        "meno cinque|fünf vor",
        "alle|um (Uhrzeit, Plural)",
        "verso|gegen / ungefähr",
        "quasi|fast",
        "di mattina|morgens (vormittags)",
        "di sera|abends",
    )
    group(
        "fare im Alltag",
        "fare|machen / tun",
        "fare colazione|frühstücken",
        "fare la doccia|duschen",
        "fare una passeggiata|einen Spaziergang machen",
        "fare la spesa|Lebensmittel einkaufen",
        "fare shopping|shoppen gehen",
        "fare un viaggio|eine Reise machen",
        "fare una gita|einen Ausflug machen",
        "fare due chiacchiere|ein bisschen plaudern",
        "fare attenzione|aufpassen",
        "fare tardi|spät dran sein / spät aufbleiben",
        "fare la fila|Schlange stehen",
        "fare la valigia|den Koffer packen",
        "che tempo fa?|wie ist das Wetter?",
        "fa caldo|es ist heiß",
        "fa freddo|es ist kalt",
    )
    group(
        "andare & uscire",
        "andare|gehen / fahren",
        "uscire|ausgehen / hinausgehen",
        "andare a trovare|besuchen",
        "in centro|in die Innenstadt",
        "in montagna|in die Berge",
        "in campagna|aufs Land",
        "in biblioteca|in die Bibliothek",
        "in palestra|ins Fitnessstudio",
        "a casa|nach Hause",
        "a scuola|in die Schule",
        "a lezione|zum Unterricht",
        "al cinema|ins Kino",
        "al mare|ans Meer",
        "dal dentista|zum Zahnarzt",
        "da me|zu mir",
        "dai miei|zu meinen Eltern",
    )
    group(
        "Einladen & Verabreden",
        "venire|kommen",
        "dire|sagen",
        "dare|geben",
        "bere|trinken",
        "sapere|wissen / können",
        "volere|wollen",
        "dovere|müssen",
        "potere|können / dürfen",
        "stasera|heute Abend",
        "domani|morgen",
        "invitare|einladen",
        "cenare|zu Abend essen",
    )
    step("Lücken & Sätze") {
        gap("Che ora ___ ? – È l'una.", "è", explain = "**Che ora è?** (Singular).", prompt = "Ergänze.")
        gap("Sono le dieci ___ un quarto.", "e", explain = "Viertel nach = **e un quarto**.", prompt = "Ergänze.")
        gap("Sono le undici ___ un quarto. (10:45)", "meno", explain = "Viertel vor = **meno un quarto**.", prompt = "Ergänze.")
        gap("___ che ora hai lezione? – Alle nove.", "A", explain = "**A che ora?** = um wie viel Uhr?", prompt = "Ergänze.")
        choice("Pranzo ___ una. (um ein Uhr)", listOf("all'", "alle", "a le"), 0, "um ein Uhr = **all'una** (a + l').", prompt = "Wähle die richtige Form.")
        gap("Studio ___ sei alle nove. (von … bis)", "dalle", explain = "da + le = **dalle**.", prompt = "Ergänze.")
        gap("Che cosa ___ il martedì sera? (fare, tu)", "fai", explain = "fare: tu **fai**.", prompt = "Konjugiere – fare.")
        gap("Io ___ la spesa. (fare)", "faccio", explain = "fare: io **faccio**.", prompt = "Konjugiere – fare.")
        gap("Noi ___ al cinema. (andare)", "andiamo", explain = "andare: noi **andiamo**.", prompt = "Konjugiere – andare.")
        gap("Stasera io ___ con Matteo. (uscire)", "esco", explain = "uscire: io **esco**.", prompt = "Konjugiere – uscire.")
        gap("Vado ___ Bologna. (Stadt)", "a", explain = "Städte mit **a**: a Bologna.", prompt = "Welche Präposition?")
        gap("Vado ___ Italia.", "in", explain = "Länder mit **in**: in Italia.", prompt = "Welche Präposition?")
        gap("Vado ___ Stefano.", "da", explain = "Zu Personen: **da** Stefano.", prompt = "Welche Präposition?")
        gap("Non ___ andare dal dentista. (volere, io)", "voglio", explain = "volere: io **voglio**.", prompt = "Konjugiere – volere.")
        gap("Luisa ___ studiare stasera. (dovere)", "deve", explain = "dovere: lei **deve**.", prompt = "Konjugiere – dovere.")
        gap("Noi non ___ uscire questo sabato. (potere)", "possiamo", explain = "potere: noi **possiamo**.", prompt = "Konjugiere – potere.")
        choice("Che tempo fa? – ___ freddo.", listOf("Fa", "È", "Ha"), 0, "Wetter mit **fare**: Fa freddo.", prompt = "Wähle die richtige Form.")
        choice("Stasera ___ in piscina. (Ort!)", listOf("vado", "esco", "faccio"), 0, "Mit Ortsangabe nimmt man **andare**.", prompt = "Wähle das richtige Verb.")
        choice("Non ___ sciare bene. (können, gelernt)", listOf("so", "posso", "voglio"), 0, "Gelernte Fähigkeit: **sapere** (io so).", prompt = "Wähle das richtige Verb.")
        order("Es ist halb acht.", "Sono le sette e mezza.")
        order("Ich gehe heute Abend ins Kino.", "Stasera vado al cinema.")
        order("Wir können diesen Samstag nicht ausgehen.", "Noi non possiamo uscire questo sabato.")
    }
    step("Übersetzen & Hören") {
        translate("Übersetze ins Italienische.", "Wie spät ist es?", "Che ora è?", "Che ore sono?", explain = "**Che ora è? / Che ore sono?**", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Es ist ein Uhr.", "È l'una.", "E l'una.", explain = "Bei eins: **è l'una**.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Es ist Viertel nach zehn.", "Sono le dieci e un quarto.", "Sono le dieci e quindici.", explain = "**sono le dieci e un quarto**.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Ich gehe zum Zahnarzt.", "Vado dal dentista.", explain = "zu Personen: **da** + Artikel → **dal dentista**.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Ich muss heute Abend lernen.", "Stasera devo studiare.", "Devo studiare stasera.", explain = "**dovere** + Infinitiv.", sourceIsItalian = false)
        translate("Übersetze ins Deutsche.", "Che cosa fai il martedì sera?", "Was machst du dienstagabends?", "Was machst du am Dienstagabend?", "Was machst du jeden Dienstagabend?", explain = "**il martedì** = jeden Dienstag.", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Vado a trovare mia sorella domenica.", "Ich besuche am Sonntag meine Schwester.", "Ich besuche meine Schwester am Sonntag.", "Ich besuche Sonntag meine Schwester.", explain = "**andare a trovare** = besuchen.", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Lui non sa fare la torta al cioccolato.", "Er kann keinen Schokoladenkuchen machen.", "Er kann keinen Schokoladenkuchen backen.", "Er kann keine Schokoladentorte machen.", explain = "**sapere** + Infinitiv = können (gelernt).", sourceIsItalian = true)
        dictation("Sono le sette e mezza.", "Sono le sette e mezza.")
        dictation("Stasera esco con Matteo.", "Stasera esco con Matteo.")
        dictation("Non voglio andare dal dentista.", "Non voglio andare dal dentista.")
        dictation("Che tempo fa?", "Che tempo fa?")
        listen("È quasi mezzogiorno.", listOf("Es ist fast Mittag.", "Es ist Mitternacht.", "Es ist ein Uhr.", "Es ist Abend."), 0, "**quasi mezzogiorno** = fast Mittag.")
        listen("Vado a trovare mia sorella domenica.", listOf("Ich besuche am Sonntag meine Schwester.", "Meine Schwester besucht mich am Samstag.", "Ich gehe sonntags schwimmen.", "Meine Schwester wohnt in Rom."), 0, "**andare a trovare** = besuchen.")
        listen("Facciamo due chiacchiere.", listOf("Wir plaudern ein bisschen.", "Wir machen eine Reise.", "Wir stehen Schlange.", "Wir kaufen ein."), 0, "**fare due chiacchiere** = plaudern.")
    }
    reading(
        "Davide e la sua settimana",
        "Mi chiamo Davide, sono di Lucca, ho 21 anni e studio matematica all'università di Pisa. Sono al secondo anno. Il lunedì non ho lezione, ma il martedì seguo tre corsi: calcolo alle 9:00 di mattina, analisi alle 13:30 e inglese alle 16:00. Il giovedì ho calcolo alle 11:30 e poi analisi alle 13:30, quindi non ho tempo per una pausa pranzo: faccio una colazione abbondante e pranzo molto tardi, verso le 15:30. Il venerdì ho una lezione di inglese alle 8:30 di mattina: è troppo presto e sono sempre mezzo addormentato. A parte l'università, il venerdì gioco a tennis con due amici. Mi piace anche cucinare per gli amici: preparo un pesto di basilico eccezionale, ma la mia specialità sono le lasagne!",
        "Ich heiße Davide, komme aus Lucca, bin 21 Jahre alt und studiere Mathematik an der Universität Pisa. Ich bin im zweiten Studienjahr. Montags habe ich keine Vorlesung, aber dienstags besuche ich drei Kurse: Calcolo (Differenzialrechnung) um 9:00 Uhr morgens, Analisi (Analysis) um 13:30 und Englisch um 16:00. Donnerstags habe ich um 11:30 Calcolo und dann um 13:30 Analisi, also habe ich keine Zeit für eine Mittagspause: Ich frühstücke ausgiebig und esse sehr spät zu Mittag, gegen 15:30. Freitags habe ich um 8:30 Uhr morgens eine Englischstunde: Das ist zu früh und ich bin immer halb eingeschlafen. Außer der Uni spiele ich freitags mit zwei Freunden Tennis. Ich koche auch gern für meine Freunde: Ich mache ein hervorragendes Basilikum-Pesto, aber meine Spezialität sind Lasagne!",
    ) {
        ask("Wo studiert Davide?", listOf("In Pisa", "In Lucca", "In Mailand", "In Rom"), 0, "**all'università di Pisa**")
        ask("Wann hat Davide montags Unterricht?", listOf("Gar nicht", "Um 9:00", "Um 16:00", "Um 8:30"), 0, "**Il lunedì non ho lezione.**")
        ask("Wann isst Davide donnerstags zu Mittag?", listOf("Gegen 15:30", "Um 12:00", "Um 13:30", "Um 11:30"), 0, "**pranzo molto tardi, verso le 15:30**")
        ask("Was ist Davides Spezialität?", listOf("Lasagne", "Pesto", "Pizza", "Tiramisù"), 0, "**la mia specialità sono le lasagne**")
    }
    reading(
        "Sara e Valeria",
        "Sara e Valeria sono due amiche molto unite. Vivono a Milano, dove studiano all'Università Statale. Sara è americana e vive in Italia con i suoi genitori da dodici anni; invece Valeria è italiana, di Treviso. Le due amiche condividono un piccolo appartamento non lontano dall'università. Sara è la ragazza più mattiniera: le piace svegliarsi presto, alle 6:00, uscire per fare un po' di jogging, poi fare la doccia, fare colazione e andare a lezione alle 9:00. Invece Valeria è una dormigliona: dorme fino alle 9:00, poi beve un caffè veloce e corre per non fare tardi alla sua prima lezione. Le due amiche cenano spesso insieme verso le 20:00: a Valeria piace cucinare ed è molto brava a fare vari tipi di sughi per la pasta.",
        "Sara und Valeria sind zwei sehr enge Freundinnen. Sie leben in Mailand, wo sie an der Università Statale studieren. Sara ist Amerikanerin und lebt seit zwölf Jahren mit ihren Eltern in Italien; Valeria dagegen ist Italienerin, aus Treviso. Die beiden teilen sich eine kleine Wohnung nicht weit von der Universität. Sara ist die Frühaufsteherin: Sie steht gern früh auf, um 6:00, geht joggen, duscht dann, frühstückt und geht um 9:00 zur Vorlesung. Valeria dagegen ist eine Langschläferin: Sie schläft bis 9:00, trinkt dann schnell einen Kaffee und rennt los, um nicht zu spät zu ihrer ersten Vorlesung zu kommen. Die beiden essen oft gegen 20:00 zusammen zu Abend: Valeria kocht gern und kann sehr gut verschiedene Soßen für die Pasta zubereiten.",
    ) {
        ask("Wo wohnen Sara und Valeria?", listOf("In Mailand", "In Treviso", "In Rom", "In Pisa"), 0, "**Vivono a Milano**")
        ask("Wer steht früh auf?", listOf("Sara", "Valeria", "Beide", "Keine"), 0, "**Sara è la ragazza più mattiniera**")
        ask("Bis wann schläft Valeria?", listOf("Bis 9:00", "Bis 6:00", "Bis 12:00", "Bis 8:00"), 0, "**dorme fino alle 9:00**")
        ask("Wer kocht gern?", listOf("Valeria", "Sara", "Beide", "Niemand"), 0, "**a Valeria piace cucinare**")
    }
}
