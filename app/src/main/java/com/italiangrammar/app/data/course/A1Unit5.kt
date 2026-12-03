package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.row

/**
 * Kurs A1 · Unit 5 – Spunti: Italiano elementare 1, Unità 5 («È ora di descrivere»).
 * Inhalt aus dem Buch (v1.4): Wohnen (Haus, Zimmer, Möbel, Adjektive), Possessivadjektive, Familie, einfache und
 * zusammengesetzte Präpositionen. Lesetext „Amadou“ gekürzt aus dem Buch; „Le case in Italia“ eigene Zusammenfassung
 * des Kapitels „Le case“. Übersetzungen/Übungen sind eigene Arbeit (CC BY-NC-SA).
 */
val a1u5 = courseUnit(
    "a1u5", 5, "A1", "Casa e famiglia", "Wohnen, Familie, Possessive, Präpositionen", "È ora di descrivere",
    links = listOf("aggettivi_possessivi", "preposizioni", "articoli"), after = listOf(a1u1, a1u2, a1u3, a1u4),
) {
    intro("**Was dich erwartet:** Du beschreibst deine Wohnung, sprichst über deine Familie (mio fratello, la mia famiglia) und benutzt die Präpositionen sicher – Themen aus Unità 5 von Spunti.")
    explain {
        heading("Wohnen in Italien")
        text("Viele Italiener leben in einer **Wohnung** (un appartamento) im **centro storico** oder in einem Neubauviertel, andere in einem Haus (una villetta, una casa di campagna). Fast jede Wohnung hat einen **balcone**; wer keinen Garten hat, pflanzt seinen **orto** auf dem Balkon.")
        text("Von außen: **il balcone / il terrazzo, le finestre, il giardino, l'orto, il garage**. Hinein durch **il portone** und **la porta** in **l'ingresso**. Dann: **la cucina** (il frigo, il forno, i fornelli, il lavandino, la lavastoviglie, il tavolo con le sedie), **il bagno** (il water, la doccia, la vasca, la lavatrice), **il soggiorno / il salone** (un divano, una poltrona, un tavolino, una lampada, gli scaffali), **la camera da letto** (il letto, il comodino, l'armadio), **lo studio** (la scrivania).")
        text("Beschreibung: **spazioso, luminoso** (hell), **accogliente** (gemütlich), **(s)comodo** ((un)bequem), **elegante, rustico, tradizionale, pratico**. Stockwerke: **il pian terreno, il primo piano, il secondo piano** …")
        heading("Possessivadjektive")
        table("", "m. Sg.", "m. Pl.", "f. Sg.", "f. Pl.") {
            listOf(
                row("mein", "il mio", "i miei", "la mia", "le mie"), row("dein", "il tuo", "i tuoi", "la tua", "le tue"),
                row("sein / ihr", "il suo", "i suoi", "la sua", "le sue"), row("Ihr", "il Suo", "i Suoi", "la Sua", "le Sue"),
                row("unser", "il nostro", "i nostri", "la nostra", "le nostre"), row("euer", "il vostro", "i vostri", "la vostra", "le vostre"),
                row("ihr (Pl.)", "il loro", "i loro", "la loro", "le loro"),
            )
        }
        text("Das Possessiv steht **mit Artikel**: *il mio divano, la tua poltrona*. **Ausnahme: Familienmitglieder im Singular** – ohne Artikel: *mio fratello, sua madre*. Aber mit Artikel: **loro** (il loro zio), Kosenamen (il mio papà, la mia sorellina), Zusätze (la mia zia napoletana), Plural (i miei fratelli), Haustiere/Freund(in) (il suo ragazzo) und das Wort **famiglia** (la mia famiglia).")
        heading("Die Familie")
        text("**Famiglia immediata:** il padre / il papà, la madre / la mamma, i genitori, il fratello, la sorella, il figlio, la figlia, i figli, il figlio unico, i gemelli, il marito, la moglie. **Famiglia allargata:** i parenti, il nonno, la nonna, lo zio, la zia, il cugino, la cugina, il nipote (Enkel / Neffe), il suocero, la suocera, il cognato, la cognata. **Altre relazioni:** sposato/a, divorziato/a, single, il ragazzo / la ragazza (Freund/in), il fidanzato / la fidanzata (fest).")
        text("**i miei** = i miei genitori, **i tuoi** = i tuoi genitori.")
        heading("Präpositionen")
        table("Präposition", "Gebrauch", "Beispiel") {
            listOf(
                row("in", "Länder, Regionen, viele Orte, Jahreszeiten, Zimmer", "Vivo in Francia · Sono in cucina · In primavera"),
                row("a", "Städte, viele Orte, Monate; vicino a", "Vivo a Milano · Vado al cinema · A gennaio"),
                row("di", "von, Besitz; aus (Stadt); Art; parlare di", "La casa di Marco · Sono di Bari · un corso di storia"),
                row("da", "von, aus; bei / zu jemandem; lontano da", "Il treno parte da Venezia · Vai da tuo padre?"),
                row("con / per", "mit / für, um zu", "Esco con Davide · Corro per stare in forma"),
                row("su", "auf; über (Thema); in (Zeitung)", "Il libro è sulla scrivania · un film sulla guerra"),
                row("tra / fra", "zwischen, unter", "La banca è tra la farmacia e l'edicola"),
            )
        }
        text("**a, in, di, da, su** verschmelzen mit dem bestimmten Artikel:")
        table("", "il", "lo", "l'", "la", "i", "gli", "le") {
            listOf(
                row("a", "al", "allo", "all'", "alla", "ai", "agli", "alle"), row("in", "nel", "nello", "nell'", "nella", "nei", "negli", "nelle"),
                row("di", "del", "dello", "dell'", "della", "dei", "degli", "delle"), row("da", "dal", "dallo", "dall'", "dalla", "dai", "dagli", "dalle"),
                row("su", "sul", "sullo", "sull'", "sulla", "sui", "sugli", "sulle"),
            )
        }
    }
    group(
        "Haus & Zimmer",
        "la casa|das Haus / die Wohnung",
        "l'appartamento|die Wohnung",
        "il centro storico|die Altstadt",
        "la periferia|der Stadtrand",
        "il balcone|der Balkon",
        "il giardino|der Garten",
        "il garage|die Garage",
        "la porta|die Tür",
        "l'ingresso|der Eingang / Flur",
        "la cucina|die Küche",
        "il bagno|das Badezimmer",
        "il soggiorno|das Wohnzimmer",
        "la camera da letto|das Schlafzimmer",
        "la sala da pranzo|das Esszimmer",
        "il pian terreno|das Erdgeschoss",
        "il primo piano|der erste Stock",
    )
    group(
        "Möbel & Geräte",
        "il frigorifero|der Kühlschrank",
        "il forno|der Backofen",
        "il lavandino|das Waschbecken",
        "la lavastoviglie|die Spülmaschine",
        "il tavolo|der Tisch",
        "la sedia|der Stuhl",
        "la doccia|die Dusche",
        "la vasca|die Badewanne",
        "la lavatrice|die Waschmaschine",
        "il divano|das Sofa",
        "la poltrona|der Sessel",
        "la lampada|die Lampe",
        "lo scaffale|das Regal",
        "il letto|das Bett",
        "l'armadio|der Schrank",
        "la scrivania|der Schreibtisch",
    )
    group(
        "Wohnen beschreiben",
        "spazioso|geräumig",
        "luminoso|hell",
        "accogliente|gemütlich",
        "comodo|bequem",
        "scomodo|unbequem",
        "elegante|elegant",
        "rustico|rustikal",
        "tradizionale|traditionell",
        "pratico|praktisch",
        "affittare|mieten / vermieten",
        "il citofono|die Gegensprechanlage",
    )
    group(
        "Die Familie",
        "il padre|der Vater",
        "la madre|die Mutter",
        "i genitori|die Eltern",
        "il fratello|der Bruder",
        "la sorella|die Schwester",
        "il figlio|der Sohn",
        "la figlia|die Tochter",
        "il marito|der Ehemann",
        "la moglie|die Ehefrau",
        "il nonno|der Großvater",
        "la nonna|die Großmutter",
        "lo zio|der Onkel",
        "la zia|die Tante",
        "il cugino|der Cousin",
        "il nipote|der Enkel / Neffe",
        "i parenti|die Verwandten",
        "sposato|verheiratet",
        "il ragazzo|der Freund (Partner) / Junge",
    )
    group(
        "Mein, dein, … & Präpositionen",
        "mio|mein",
        "tuo|dein",
        "suo|sein / ihr",
        "nostro|unser",
        "vostro|euer",
        "loro|ihr (mehrere Besitzer)",
        "su|auf / über",
        "tra|zwischen",
        "vicino a|nahe bei",
        "lontano da|weit weg von",
        "con|mit",
    )
    step("Lücken & Sätze") {
        gap("___ divano è nuovo. (mein)", "Il mio", explain = "Mit Artikel: **il mio** divano.", prompt = "Ergänze das Possessiv.")
        gap("___ poltrona è comoda. (dein)", "La tua", explain = "**la tua** poltrona.", prompt = "Ergänze das Possessiv.")
        gap("___ cucina è grande. (unser)", "La nostra", explain = "**la nostra** cucina.", prompt = "Ergänze das Possessiv.")
        gap("___ fratello vive a Roma. (mein)", "Mio", explain = "Familie im Singular – ohne Artikel: **mio** fratello.", prompt = "Ergänze das Possessiv.")
        gap("___ madre lavora in banca. (sein)", "Sua", explain = "Ohne Artikel: **sua** madre.", prompt = "Ergänze das Possessiv.")
        gap("___ fratelli sono simpatici. (meine)", "I miei", explain = "Plural – mit Artikel: **i miei** fratelli.", prompt = "Ergänze das Possessiv.")
        gap("___ zio è italiano. (ihr, mehrere)", "Il loro", explain = "**loro** hat immer den Artikel: **il loro** zio.", prompt = "Ergänze das Possessiv.")
        gap("___ famiglia è molto numerosa. (meine)", "La mia", explain = "**famiglia** ist kein Familienmitglied: **la mia** famiglia.", prompt = "Ergänze das Possessiv.")
        gap("Vivo ___ Milano.", "a", explain = "Städte mit **a**.", prompt = "Welche Präposition?")
        gap("Vivo ___ Francia.", "in", explain = "Länder mit **in**.", prompt = "Welche Präposition?")
        gap("Sono ___ cucina.", "in", explain = "Zimmer mit **in**.", prompt = "Welche Präposition?")
        gap("La casa ___ Marco è spaziosa.", "di", explain = "Besitz: **di** Marco.", prompt = "Welche Präposition?")
        gap("Il libro è ___ scrivania. (su + la)", "sulla", explain = "su + la = **sulla**.", prompt = "Verschmelze.")
        gap("Vado ___ cinema. (a + il)", "al", explain = "a + il = **al**.", prompt = "Verschmelze.")
        gap("Vai ___ tuo padre? (da + il)", "dal", explain = "da + il = **dal**.", prompt = "Verschmelze.")
        choice("In cucina c'è ___ frigorifero.", listOf("un", "una", "uno"), 0, "**frigorifero** ist maskulin: un frigorifero.", prompt = "Welcher Artikel?")
        choice("In camera c'è ___ armadio.", listOf("un", "uno", "una"), 0, "Vor Vokal (maskulin): **un** armadio.", prompt = "Welcher Artikel?")
        choice("La banca è ___ la farmacia e l'edicola.", listOf("tra", "su", "con"), 0, "**tra / fra** = zwischen.", prompt = "Welche Präposition?")
        order("Meine Familie ist sehr groß.", "La mia famiglia è molto numerosa.")
        order("Das Buch liegt auf dem Schreibtisch.", "Il libro è sulla scrivania.")
        order("Die Wohnung von Marco ist geräumig.", "La casa di Marco è spaziosa.")
    }
    step("Übersetzen & Hören") {
        translate("Übersetze ins Italienische.", "mein Bruder", "mio fratello", explain = "Familie im Singular: ohne Artikel.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "meine Brüder", "i miei fratelli", explain = "Plural: mit Artikel.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "unsere Küche", "la nostra cucina", explain = "**la nostra** cucina.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Ich wohne in Mailand.", "Vivo a Milano.", "Abito a Milano.", explain = "Städte mit **a**.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Gehst du heute Abend zu deinem Vater?", "Vai da tuo padre stasera?", "Stasera vai da tuo padre?", explain = "zu Personen: **da**; tuo padre ohne Artikel.", sourceIsItalian = false)
        translate("Übersetze ins Deutsche.", "Il suo ragazzo è bello ma scemo.", "Ihr Freund ist schön, aber dumm.", "Ihr Freund ist hübsch, aber dumm.", "Ihr Freund sieht gut aus, ist aber dumm.", explain = "Freund/in: mit Artikel (**il suo ragazzo**).", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "La mia famiglia è molto numerosa.", "Meine Familie ist sehr groß.", "Meine Familie ist sehr zahlreich.", explain = "**famiglia** mit Artikel.", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Corro per stare in forma.", "Ich laufe, um fit zu bleiben.", "Ich renne, um in Form zu bleiben.", explain = "**per** + Infinitiv = um zu.", sourceIsItalian = true)
        dictation("Mio fratello vive da solo.", "Mio fratello vive da solo.")
        dictation("La nostra cucina è luminosa.", "La nostra cucina è luminosa.")
        dictation("Vado dal dentista.", "Vado dal dentista.")
        dictation("I miei genitori abitano a Ravenna.", "I miei genitori abitano a Ravenna.")
        listen("Il libro è sulla scrivania.", listOf("Das Buch liegt auf dem Schreibtisch.", "Das Buch liegt im Schrank.", "Das Buch ist neu.", "Der Schreibtisch ist groß."), 0, "**sulla** = su + la.")
        listen("La mia famiglia è molto numerosa.", listOf("Meine Familie ist sehr groß.", "Meine Familie wohnt in Rom.", "Meine Wohnung ist sehr klein.", "Ich habe keine Geschwister."), 0, "**numerosa** = groß (viele Mitglieder).")
        listen("Il nonno vive in campagna.", listOf("Der Opa lebt auf dem Land.", "Der Opa lebt in der Stadt.", "Die Oma lebt auf dem Land.", "Der Onkel lebt am Meer."), 0, "**in campagna** = auf dem Land.")
    }
    reading(
        "Amadou",
        "Amadou è senegalese. È di Mboro, una cittadina sull'oceano Atlantico. Vive in Italia da due anni con i suoi zii, che sono italiani. Gli zii, i loro due figli e Amadou vivono in un appartamento a Ravenna, dove Amadou lavora in una panetteria. Amadou ha venticinque anni e ha una grande famiglia: suo padre, sua madre e tre sorelle vivono in Senegal, e Amadou manda un po' di soldi a loro all'inizio di ogni mese. Amadou non è sposato: vuole lavorare sodo e risparmiare prima di avere una famiglia. È abbastanza contento in Italia, ma pensa molto al Senegal e alla sua famiglia lontana.",
        "Amadou ist Senegalese. Er kommt aus Mboro, einer Kleinstadt am Atlantischen Ozean. Er lebt seit zwei Jahren mit seinem Onkel und seiner Tante in Italien, die Italiener sind. Onkel und Tante, ihre zwei Kinder und Amadou wohnen in einer Wohnung in Ravenna, wo Amadou in einer Bäckerei arbeitet. Amadou ist fünfundzwanzig und hat eine große Familie: Sein Vater, seine Mutter und drei Schwestern leben im Senegal, und Amadou schickt ihnen am Monatsanfang etwas Geld. Amadou ist nicht verheiratet: Er will hart arbeiten und sparen, bevor er eine Familie hat. Er ist in Italien ziemlich zufrieden, denkt aber viel an den Senegal und an seine weit entfernte Familie.",
    ) {
        ask("Wo wohnt Amadou?", listOf("In Ravenna", "In Mboro", "In Rom", "In Dakar"), 0, "**in un appartamento a Ravenna**")
        ask("Wo arbeitet Amadou?", listOf("In einer Bäckerei", "In einer Bank", "In einem Restaurant", "In einer Schule"), 0, "**lavora in una panetteria**")
        ask("Wer lebt im Senegal?", listOf("Sein Vater, seine Mutter und drei Schwestern", "Seine Frau", "Seine Onkel", "Seine Kinder"), 0, "**suo padre, sua madre e tre sorelle vivono in Senegal**")
        ask("Ist Amadou verheiratet?", listOf("Nein", "Ja", "Er ist geschieden", "Das steht nicht im Text"), 0, "**Amadou non è sposato**")
    }
    reading(
        "Le case in Italia",
        "Molte persone in Italia vivono in un appartamento. L'appartamento ha spesso un balcone, e a volte un piccolo orto. In cucina ci sono il frigo, il forno e un tavolo con le sedie. In bagno ci sono la doccia e la lavatrice. Nel soggiorno ci sono un divano, una poltrona e una lampada. La camera da letto ha un letto e un armadio. Un appartamento è comodo, luminoso e accogliente!",
        "Viele Menschen in Italien leben in einer Wohnung. Die Wohnung hat oft einen Balkon und manchmal einen kleinen Gemüsegarten. In der Küche stehen der Kühlschrank, der Backofen und ein Tisch mit Stühlen. Im Bad sind die Dusche und die Waschmaschine. Im Wohnzimmer stehen ein Sofa, ein Sessel und eine Lampe. Das Schlafzimmer hat ein Bett und einen Schrank. Eine Wohnung ist bequem, hell und gemütlich!",
    ) {
        ask("Wo wohnen viele Italiener?", listOf("In einer Wohnung", "In einem Schloss", "Im Wald", "Im Hotel"), 0, "**vivono in un appartamento**")
        ask("Was steht in der Küche?", listOf("Kühlschrank, Backofen und Tisch mit Stühlen", "Sofa und Lampe", "Bett und Schrank", "Dusche und Sessel"), 0, "**il frigo, il forno e un tavolo con le sedie**")
        ask("Wo ist die Waschmaschine?", listOf("Im Bad", "In der Küche", "Im Schlafzimmer", "Auf dem Balkon"), 0, "**In bagno ci sono la doccia e la lavatrice.**")
        ask("Was hat die Wohnung oft?", listOf("Einen Balkon", "Einen Pool", "Eine Garage", "Einen Keller"), 0, "**ha spesso un balcone**")
    }
}
