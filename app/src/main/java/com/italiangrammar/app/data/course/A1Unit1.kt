package com.italiangrammar.app.data.course

import com.italiangrammar.app.data.row

/** Kurs A1 · Unit 1 – nach den Themen von Spunti: Italiano elementare 1, Unità 1 («È ora di cominciare»). */
val a1u1 = courseUnit(
    "a1u1", 1, "A1", "Ciao, piacere!", "Begrüßen, vorstellen, im Bar bestellen, Zahlen", "È ora di cominciare",
    links = listOf("articoli", "presente_irregolare"),
) {
    intro("**Was dich erwartet:** Du lernst, dich zu begrüßen und vorzustellen, im Café zu bestellen und zu sagen, was du magst. Zuerst siehst du die Wörter (mit Vorlesen 🔊), dann werden sie abgefragt – falsche Antworten kommen später nochmal.")
    explain {
        heading("Du oder Sie?")
        text("Unter Freunden sagst du **tu** (ciao, come stai?). Höflich sagt man **Lei** (buongiorno, come sta?). „Lei“ heißt hier „Sie“ – nicht „sie“ (das ist „lei“ klein).")
        heading("essere – sein")
        table("", "essere") {
            listOf(row("io", "sono"), row("tu", "sei"), row("lui/lei, Lei", "è"), row("noi", "siamo"), row("voi", "siete"), row("loro", "sono"))
        }
        heading("Bestellen & mögen")
        text("**Vorrei** … = „ich möchte …“ (höflich). **Mi piace** + Singular (mi piace il gelato), **mi piacciono** + Plural (mi piacciono le lasagne).")
        tip("Aussprache: **c** vor e/i = „tsch“ (ciao, cappuccino), sonst „k“ (caffè). **ch** = k (che). **gn** = „nj“ (gnocchi). **sc** vor e/i = „sch“ (pesce). Doppelte Konsonanten wirklich doppelt sprechen: pala – palla.")
        heading("Monate")
        text("gennaio, febbraio, marzo, aprile, maggio, giugno, luglio, agosto, settembre, ottobre, novembre, dicembre.")
    }
    group(
        "Begrüßen & vorstellen",
        "buongiorno|guten Morgen / guten Tag",
        "buonasera|guten Abend",
        "ciao|hallo / tschüss",
        "arrivederci|auf Wiedersehen",
        "grazie|danke",
        "prego|bitte (Antwort auf Danke)",
        "per favore|bitte (Bitte um etwas)",
        "scusi|Entschuldigung (höflich)",
        "mi chiamo|ich heiße",
        "come ti chiami?|wie heißt du?",
        "come si chiama?|wie heißen Sie?",
        "piacere|freut mich",
        "come stai?|wie geht es dir?",
        "sto bene|mir geht es gut",
    )
    group(
        "Im Bar",
        "il caffè|der Kaffee",
        "il cappuccino|der Cappuccino",
        "l'acqua|das Wasser",
        "il tè|der Tee",
        "il succo di frutta|der Fruchtsaft",
        "la birra|das Bier",
        "il vino|der Wein",
        "il cornetto|das Hörnchen",
        "il panino|das belegte Brötchen",
        "la pizza|die Pizza",
        "la pasta|die Nudeln",
        "il gelato|das Eis",
        "il menù|die Speisekarte",
        "il cameriere|der Kellner",
        "il conto|die Rechnung",
        "vorrei|ich möchte",
    )
    group(
        "Zahlen & Herkunft",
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
        "cento|hundert",
        "tedesco|deutsch (männlich)",
        "italiana|italienisch (weiblich)",
        "americano|amerikanisch (männlich)",
        "di dove sei?|woher kommst du?",
    )
    step("Lücken & Sätze") {
        gap("Io ___ Marco.", "sono", explain = "essere: io **sono**.", prompt = "Ergänze – essere.")
        gap("Tu ___ tedesco?", "sei", explain = "essere: tu **sei**.", prompt = "Ergänze – essere.")
        gap("Lei ___ di Roma.", "è", explain = "essere: lui/lei **è**.", prompt = "Ergänze – essere.")
        gap("Noi ___ amici.", "siamo", explain = "essere: noi **siamo**.", prompt = "Ergänze – essere.")
        gap("Voi ___ studenti?", "siete", explain = "essere: voi **siete**.", prompt = "Ergänze – essere.")
        choice("Vorrei ___ caffè, per favore.", listOf("un", "una", "uno"), 0, "**caffè** ist maskulin: un caffè.", prompt = "Welcher Artikel?")
        choice("Vorrei ___ birra.", listOf("un", "una", "uno"), 1, "**birra** ist feminin: una birra.", prompt = "Welcher Artikel?")
        choice("Mi ___ la pizza.", listOf("piace", "piacciono", "piacete"), 0, "Ein Ding im Singular: mi **piace**.", prompt = "Wähle die richtige Form.")
        choice("Mi ___ gli spaghetti.", listOf("piace", "piacciono", "piacete"), 1, "Plural: mi **piacciono**.", prompt = "Wähle die richtige Form.")
        order("Guten Tag, ich möchte einen Kaffee.", "Buongiorno, vorrei un caffè.")
        order("Ich heiße Anna und bin aus Berlin.", "Mi chiamo Anna e sono di Berlino.")
        order("Die Rechnung, bitte.", "Il conto, per favore.", "Per favore, il conto.")
        order("Zwei Cappuccini und ein Hörnchen, bitte.", "Due cappuccini e un cornetto, per favore.")
    }
    step("Übersetzen & Hören") {
        translate("Übersetze ins Italienische.", "Ich bin Deutscher.", "Sono tedesco.", explain = "essere: io **sono**; tedesco (männlich).", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Wie heißt du?", "Come ti chiami?", explain = "**Come ti chiami?** – unter Freunden (tu).", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Danke, auf Wiedersehen!", "Grazie, arrivederci!", explain = "**Grazie, arrivederci!**", sourceIsItalian = false)
        translate("Übersetze ins Italienische.", "Ich möchte ein Wasser, bitte.", "Vorrei un'acqua, per favore.", "Vorrei dell'acqua, per favore.", explain = "**acqua** ist feminin: un'acqua.", sourceIsItalian = false)
        translate("Übersetze ins Deutsche.", "Di dove sei?", "Woher kommst du?", "Woher bist du?", explain = "**Di dove sei?** = Woher kommst du?", sourceIsItalian = true)
        translate("Übersetze ins Deutsche.", "Mi piace il gelato.", "Ich mag Eis.", "Das Eis gefällt mir.", "Mir schmeckt das Eis.", "Ich mag das Eis.", explain = "**mi piace** = es gefällt mir / ich mag.", sourceIsItalian = true)
        dictation("Buongiorno, come stai?", "Buongiorno, come stai?", explain = "Schreibe, was du hörst.")
        dictation("Vorrei un cappuccino.", "Vorrei un cappuccino.")
        dictation("Sono di Berlino.", "Sono di Berlino.")
        dictation("Il conto, per favore.", "Il conto, per favore.")
        listen("Mi chiamo Anna e sono tedesca.", listOf("Ich heiße Anna und bin Deutsche.", "Ich heiße Anna und bin Italienerin.", "Ich bin Anna und komme aus Rom.", "Anna ist Studentin."), 0, "**Mi chiamo Anna e sono tedesca.**")
        listen("Due cappuccini, per favore.", listOf("Zwei Cappuccini, bitte.", "Drei Kaffee, bitte.", "Ein Cappuccino, danke.", "Zwei Wasser, bitte."), 0, "**Due cappuccini, per favore.**")
    }
    reading(
        "Al bar",
        "Mi chiamo Anna e sono tedesca. Sono di Berlino, ma adesso sono a Roma. Oggi sono al bar. Vorrei un cappuccino e un cornetto. Il cappuccino è molto buono! Mi piace anche il gelato. Il conto, per favore. Grazie e arrivederci!",
        "Ich heiße Anna und bin Deutsche. Ich komme aus Berlin, bin aber jetzt in Rom. Heute bin ich in der Bar. Ich möchte einen Cappuccino und ein Hörnchen. Der Cappuccino ist sehr gut! Ich mag auch Eis. Die Rechnung, bitte. Danke und auf Wiedersehen!",
    ) {
        ask("Woher kommt Anna?", listOf("Aus Berlin", "Aus Rom", "Aus Mailand", "Aus Wien"), 0, "**Sono di Berlino.**")
        ask("Wo ist Anna heute?", listOf("In einer Bar", "In der Universität", "Im Hotel", "Im Park"), 0, "**Oggi sono al bar.**")
        ask("Was bestellt Anna?", listOf("Cappuccino und Hörnchen", "Kaffee und Pizza", "Tee und Eis", "Wasser und Bier"), 0, "**Vorrei un cappuccino e un cornetto.**")
        ask("Was mag Anna auch?", listOf("Eis", "Wein", "Pasta", "Pizza"), 0, "**Mi piace anche il gelato.**")
    }
}
