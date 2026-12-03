package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.row

/**
 * Kurs A1 · Unit 1 – Spunti: Italiano elementare 1, Unità 1 («È ora di cominciare»).
 * Inhalt aus dem Buch (v1.4): Aussprache/Doppelkonsonanten, Pronomen + essere/stare, Zahlen, tu/Lei + Grußformeln,
 * unbestimmte Artikel, Bestellen (prendere/volere/vorrei), Plural, bestimmte Artikel, piacere.
 * Beispielsätze stammen aus dem Buch; Übersetzungen und Übungen sind eigene Arbeit (CC BY-NC-SA).
 */
val a1u1 = courseUnit(
    "a1u1", 1, "A1", "Ciao, piacere!", "Begrüßen, essere, Zahlen, Bestellen, piacere", "È ora di cominciare",
    links = listOf("articoli", "presente_irregolare"),
) {
    intro("**Was dich erwartet:** Du begrüßt Leute (du oder Sie?), sagst, wer du bist, zählst, bestellst in der Bar und sagst, was dir gefällt – mit den Themen aus Unità 1 von Spunti.")
    explain {
        heading("Aussprache")
        text("Italienisch schreibt man, wie man spricht. **Doppelte Konsonanten** spricht man wirklich doppelt – sie ändern die Bedeutung.")
        table("einfach", "doppelt") {
            listOf(row("capelli (Haare)", "cappelli (Hüte)"), row("sono (ich bin)", "sonno (Schlaf)"), row("pala (Schaufel)", "palla (Ball)"), row("rosa (rosa)", "rossa (rot)"), row("sete (Durst)", "sette (sieben)"))
        }
        text("**ci/ce** = „tsch“ (ciao, celeste), **chi/che** = „k“ (chiesa, anche), **gi/ge** = „dsch“ (gelato), **ghi/ghe** = „g“ (ghiaccio), **sci/sce** = „sch“ (sciare), **schi/sche** = „sk“ (scherzo), **gn** = „nj“ (gnocchi), **gli** = „lj“ (foglio). Ein einzelnes **s** zwischen Vokalen klingt weich (casa, rosa).")
        heading("Pronomen und essere / stare")
        table("", "essere", "stare") {
            listOf(row("io", "sono", "sto"), row("tu", "sei", "stai"), row("lui, lei, Lei", "è", "sta"), row("noi", "siamo", "stiamo"), row("voi", "siete", "state"), row("loro", "sono", "stanno"))
        }
        text("Das Pronomen kann man meistens weglassen – die Endung zeigt die Person. **Lei** (groß) = „Sie“ (höflich, eine Person), **lei** (klein) = „sie“. Fürs Befinden nimmt man **stare**: Come stai? – Sto bene, grazie.")
        examples("Lucia è italiana." to "Lucia ist Italienerin.", "Noi non siamo di Torino." to "Wir sind nicht aus Turin.", "Come sta, signora Bellino? – Non molto bene." to "Wie geht es Ihnen, Frau Bellino? – Nicht so gut.")
        heading("Zahlen")
        table("", "") {
            listOf(row("1 uno · 2 due · 3 tre · 4 quattro · 5 cinque", "6 sei · 7 sette · 8 otto · 9 nove · 10 dieci"), row("11 undici · 12 dodici · 13 tredici · 14 quattordici · 15 quindici", "16 sedici · 17 diciassette · 18 diciotto · 19 diciannove · 20 venti"), row("30 trenta · 40 quaranta · 50 cinquanta · 60 sessanta", "70 settanta · 80 ottanta · 90 novanta · 100 cento · 1.000 mille"))
        }
        text("21 = ventuno, 22 = ventidue, 23 = **ventitré** (mit Akzent), 200 = duecento, 2.000 = duemila.")
        heading("tu oder Lei?")
        text("**Informell (tu)** mit Familie, Freunden, jungen Leuten. **Formell (Lei)** mit Erwachsenen, die du nicht kennst, mit wichtigen Personen und im Beruf. Lei hat dieselbe Verbform wie lui/lei: *Di dove sei?* (tu) – *Di dov'è?* (Lei). Mehrere Personen: **voi**.")
        table("informell", "formell") {
            listOf(row("ciao (hallo / tschüss)", "buongiorno, buonasera"), row("arrivederci", "arrivederLa (eine Person)"), row("ci vediamo, a presto, a dopo", "–"))
        }
        text("Titel: **signor** Goggi (Herr), **signora** Goggi (Frau), **professore / professoressa**, **dottore / dottoressa**, **avvocato**, **ingegnere**. Gute Nacht: **buonanotte**.")
        heading("Artikel und Substantive")
        text("Nomen auf **-o** sind meist maskulin, auf **-a** feminin, auf **-e** beides (merken!). **-ione** ist immer feminin (la stazione), **-ore** immer maskulin (il dottore). Fremdwörter sind fast immer maskulin (un bar).")
        table("unbestimmt", "maskulin", "feminin") {
            listOf(row("vor Konsonant", "un panino", "una bottiglia"), row("vor Vokal", "un aperitivo", "un'aranciata"), row("s+Konsonant, z, ps, gn", "uno studente, uno zaino", "–"))
        }
        table("bestimmt", "Singular", "Plural") {
            listOf(row("maskulin", "il cornetto · l'aperitivo · lo studente · lo zaino", "i cornetti · gli aperitivi · gli studenti · gli zaini"), row("feminin", "la focaccia · l'isola", "le focacce · le isole"))
        }
        heading("Plural")
        table("", "Singular", "Plural") {
            listOf(row("-o → -i", "panino", "panini"), row("-e → -i", "bicchiere", "bicchieri"), row("-a → -e", "bottiglia", "bottiglie"), row("unverändert", "un bar, un caffè, un cinema, una foto", "due bar, due caffè, due cinema, due foto"))
        }
        text("Bei **-co/-ca/-go/-ga** kommt meist ein **h**: un lago → due laghi, un'amica → due amiche (aber: un amico → due amici; Berufe: biologo → biologi).")
        heading("Bestellen")
        text("**Per me** … (für mich), **Prendo** … (ich nehme), **Vorrei** … (ich möchte – höflicher als *voglio*). Der Kellner fragt: **Desidera?** (eine Person) / **Desiderano?** (mehrere), **Vuole ordinare?** / **Volete ordinare?**")
        table("", "prendere", "volere") {
            listOf(row("io", "prendo", "voglio"), row("tu", "prendi", "vuoi"), row("lui, lei, Lei", "prende", "vuole"), row("noi", "prendiamo", "vogliamo"), row("voi", "prendete", "volete"), row("loro", "prendono", "vogliono"))
        }
        examples("Per me un bombolone, per favore." to "Für mich einen Krapfen, bitte.", "Vorrei un cappuccino." to "Ich möchte einen Cappuccino.", "Prendo un panino con mozzarella e pomodoro." to "Ich nehme ein Brötchen mit Mozzarella und Tomate.")
        heading("piacere – gefallen / mögen")
        text("**Mi piace** + Singular oder Infinitiv, **mi piacciono** + Plural. Wörtlich: „Das Risotto gefällt mir.“ Die Person steht im Dativ: **mi, ti, gli/le, Le, ci, vi, gli**. Mit Namen: **A Paolo piace** la carne. Verneinung: **non** vor das Pronomen. Der Artikel steht immer dabei.")
        examples("Mi piace la pasta." to "Ich mag Nudeln.", "Mi piace mangiare bene." to "Ich esse gern gut.", "Mi piacciono le linguine." to "Ich mag Linguine.", "Non ci piacciono le linguine." to "Wir mögen keine Linguine.", "Ti piacciono i tortellini?" to "Magst du Tortellini?")
    }
    group(
        "Begrüßen & Höflichkeit",
        "buongiorno|guten Morgen / guten Tag",
        "buonasera|guten Abend",
        "buonanotte|gute Nacht",
        "ciao|hallo / tschüss",
        "arrivederci|auf Wiedersehen",
        "arrivederLa|auf Wiedersehen (formell, eine Person)",
        "ci vediamo|bis dann (wir sehen uns)",
        "a presto|bis bald",
        "a dopo|bis später",
        "come stai?|wie geht es dir?",
        "come sta?|wie geht es Ihnen?",
        "bene, grazie|gut, danke",
        "non molto bene|nicht so gut",
        "signor|Herr (vor dem Nachnamen)",
        "signora|Frau (vor dem Nachnamen)",
        "il professore|der Professor / Lehrer",
    )
    group(
        "Pronomen & essere",
        "io|ich",
        "tu|du",
        "lui|er",
        "lei|sie (eine Frau)",
        "Lei|Sie (höfliche Anrede)",
        "noi|wir",
        "voi|ihr",
        "loro|sie (mehrere)",
        "essere|sein",
        "stare|sich befinden / sein (Befinden)",
        "di dove sei?|woher kommst du?",
        "di dov'è?|woher kommen Sie?",
    )
    group(
        "Zahlen",
        "uno|eins",
        "due|zwei",
        "tre|drei",
        "quattro|vier",
        "cinque|fünf",
        "sei|sechs",
        "sette|sieben",
        "otto|acht",
        "nove|neun",
        "dieci|zehn",
        "venti|zwanzig",
        "trenta|dreißig",
        "cento|hundert",
        "mille|tausend",
    )
    group(
        "Bestellen in der Bar",
        "per me|für mich",
        "prendo|ich nehme",
        "vorrei|ich möchte",
        "desidera?|was darf es sein? (eine Person)",
        "vuole ordinare?|möchten Sie bestellen?",
        "per favore|bitte",
        "il panino|das belegte Brötchen",
        "il bombolone|der Krapfen",
        "il cornetto|das Hörnchen",
        "il caffè|der Kaffee",
        "il cappuccino|der Cappuccino",
        "l'aranciata|die Orangenlimonade",
        "la bottiglia|die Flasche",
        "il bicchiere|das Glas",
        "la focaccia|die Focaccia (Fladenbrot)",
        "il gelato|das Eis",
    )
    group(
        "Essen & mögen",
        "la pasta|die Nudeln",
        "le linguine|die Linguine",
        "i tortellini|die Tortellini",
        "il risotto|der Risotto",
        "la carne|das Fleisch",
        "la mozzarella|der Mozzarella",
        "il pomodoro|die Tomate",
        "l'aperitivo|der Aperitif",
        "mi piace|mir gefällt / ich mag (Singular)",
        "mi piacciono|mir gefallen / ich mag (Plural)",
        "ti piace?|magst du?",
        "non mi piace|ich mag nicht",
    )
    step("Lücken & Sätze") {
        gap("Io ___ italiano.", "sono", explain = "essere: io **sono**.", prompt = "Ergänze – essere.")
        gap("Lucia ___ italiana.", "è", explain = "essere: lui/lei **è**.", prompt = "Ergänze – essere.")
        gap("Noi non ___ di Torino.", "siamo", explain = "essere: noi **siamo**.", prompt = "Ergänze – essere.")
        gap("Come ___ , Signora Bellino?", "sta", explain = "Befinden = stare; höflich (Lei): **sta**.", prompt = "Ergänze – stare.")
        gap("Come ___ ? – Bene, grazie.", "stai", explain = "Befinden = stare; tu: **stai**.", prompt = "Ergänze – stare.")
        gap("Io ___ un panino con mozzarella e pomodoro.", "prendo", explain = "prendere: io **prendo**.", prompt = "Ergänze – prendere.")
        gap("Voi ___ ordinare?", "volete", explain = "volere: voi **volete**.", prompt = "Ergänze – volere.")
        gap("Mi ___ la pasta.", "piace", explain = "Singular → mi **piace**.", prompt = "Ergänze – piacere.")
        gap("Mi ___ le linguine.", "piacciono", explain = "Plural → mi **piacciono**.", prompt = "Ergänze – piacere.")
        gap("A Paolo ___ la carne.", "piace", explain = "A Paolo **piace** la carne.", prompt = "Ergänze – piacere.")
        choice("Vorrei ___ panino.", listOf("un", "una", "uno"), 0, "**panino** ist maskulin: un panino.", prompt = "Welcher Artikel?")
        choice("Vorrei ___ bottiglia di vino.", listOf("un", "una", "uno"), 1, "**bottiglia** ist feminin: una bottiglia.", prompt = "Welcher Artikel?")
        choice("Vorrei ___ studente.", listOf("un", "uno", "una"), 1, "Vor s + Konsonant: **uno** studente.", prompt = "Welcher Artikel?")
        choice("Due ___, per favore.", listOf("panini", "panine", "panino"), 0, "-o → -i: un panino → due **panini**.", prompt = "Wähle den Plural.")
        choice("una bottiglia → due ___", listOf("bottiglie", "bottiglii", "bottiglia"), 0, "-a → -e: due **bottiglie**.", prompt = "Wähle den Plural.")
        choice("un caffè → due ___", listOf("caffè", "caffi", "caffe"), 0, "Wörter mit Akzent bleiben gleich: due **caffè**.", prompt = "Wähle den Plural.")
        choice("___ aperitivo (bestimmt, Singular)", listOf("L'", "Il", "Lo"), 0, "Vor Vokal: **l'**aperitivo.", prompt = "Welcher Artikel?")
        choice("___ studenti (bestimmt, Plural)", listOf("Gli", "I", "Le"), 0, "s + Konsonant, Plural: **gli** studenti.", prompt = "Welcher Artikel?")
        order("Für mich einen Krapfen, bitte.", "Per me un bombolone, per favore.")
        order("Ich nehme ein Brötchen mit Mozzarella und Tomate.", "Prendo un panino con mozzarella e pomodoro.")
        order("Ich möchte einen Cappuccino.", "Vorrei un cappuccino.")
        order("Magst du Tortellini?", "Ti piacciono i tortellini?")
    }
    step("Übersetzen & Hören") {
        translate("Übersetze ins Italienische.", "Wir sind nicht aus Turin.", "Noi non siamo di Torino.", "Non siamo di Torino.", explain = "essere: noi **siamo**; Verneinung mit **non**.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Wie geht es dir?", "Come stai?", explain = "Befinden = **stare**: Come stai?", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Ich mag Nudeln.", "Mi piace la pasta.", explain = "**Mi piace la pasta** – mit bestimmtem Artikel.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Wir mögen keine Linguine.", "Non ci piacciono le linguine.", explain = "Plural → **piacciono**; non vor ci.", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Ich möchte einen Cappuccino, bitte.", "Vorrei un cappuccino, per favore.", "Per favore, vorrei un cappuccino.", explain = "**Vorrei** = ich möchte.", sourceIsItalian = false)
        translate("Übersetze ins Deutsche.", "Di dove sei?", "Woher kommst du?", "Woher bist du?", explain = "Di dove sei? (tu) / Di dov'è? (Lei).", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Lucia è italiana.", "Lucia ist Italienerin.", "Lucia ist italienisch.", explain = "essere: lei **è**.", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Mi piace mangiare bene.", "Ich esse gern gut.", "Ich mag gut essen.", "Es gefällt mir, gut zu essen.", explain = "**piace** + Infinitiv.", sourceIsItalian = true)
        dictation("Mi chiamo Lucia.", "Mi chiamo Lucia.")
        dictation("Per me un bombolone, per favore.", "Per me un bombolone, per favore.")
        dictation("Mi piacciono le linguine.", "Mi piacciono le linguine.")
        dictation("Arrivederci e a presto!", "Arrivederci e a presto!")
        listen("Vorrei un cappuccino.", listOf("Ich möchte einen Cappuccino.", "Ich nehme einen Kaffee.", "Für mich ein Wasser.", "Ich mag Cappuccino."), 0, "**Vorrei un cappuccino.**")
        listen("Ti piacciono i tortellini?", listOf("Magst du Tortellini?", "Möchtest du Tortellini?", "Nimmst du Tortellini?", "Wo sind die Tortellini?"), 0, "**Ti piacciono i tortellini?**")
        listen("Come sta, signora Bellino?", listOf("Wie geht es Ihnen, Frau Bellino?", "Wie heißen Sie, Frau Bellino?", "Woher kommen Sie, Frau Bellino?", "Wo ist Frau Bellino?"), 0, "**Come sta, signora Bellino?** (Lei-Form)")
    }
    reading(
        "Al bar",
        "Mi chiamo Lucia. Sono italiana, di Torino. Oggi sono al bar con un amico. Buongiorno! Il cameriere dice: «Desidera?» Per me un cappuccino e un cornetto, per favore. Il mio amico prende un panino con mozzarella e pomodoro. A me piace il cappuccino, ma non mi piacciono le linguine! Il conto, per favore. Arrivederci e a presto!",
        "Ich heiße Lucia. Ich bin Italienerin, aus Turin. Heute bin ich in der Bar mit einem Freund. Guten Tag! Der Kellner sagt: «Was darf es sein?» Für mich einen Cappuccino und ein Hörnchen, bitte. Mein Freund nimmt ein Brötchen mit Mozzarella und Tomate. Ich mag Cappuccino, aber ich mag keine Linguine! Die Rechnung, bitte. Auf Wiedersehen und bis bald!",
    ) {
        ask("Woher ist Lucia?", listOf("Aus Turin", "Aus Rom", "Aus Bologna", "Aus Berlin"), 0, "**Sono italiana, di Torino.**")
        ask("Was bestellt Lucia?", listOf("Cappuccino und Hörnchen", "Kaffee und Eis", "Tee und Pizza", "Wasser und Panino"), 0, "**Per me un cappuccino e un cornetto.**")
        ask("Was nimmt der Freund?", listOf("Ein Brötchen mit Mozzarella und Tomate", "Eine Pizza", "Linguine", "Ein Eis"), 0, "**prende un panino con mozzarella e pomodoro**")
        ask("Was mag Lucia nicht?", listOf("Linguine", "Cappuccino", "Mozzarella", "Cornetti"), 0, "**non mi piacciono le linguine**")
    }
}
