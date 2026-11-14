package com.italiangrammar.app.data.content

import com.italiangrammar.app.data.Tense.PRESENTE
import com.italiangrammar.app.data.VerbGroup
import com.italiangrammar.app.data.chapter
import com.italiangrammar.app.data.row

val chPresenteIrregolare = chapter(
    "presente_irregolare", "Präsens – unregelmäßig", "essere, avere, andare, fare & Co.",
    unlocksGroups = listOf(VerbGroup.IRREGULAR),
    gapPrompt = "Ergänze im Präsens.",
    srsSeeds = listOf(
        "essere", "avere", "andare", "fare", "venire", "dire", "uscire", "potere", "volere",
        "dovere", "sapere", "stare", "dare", "bere", "rimanere", "tenere", "salire", "scegliere",
    ).map { it to PRESENTE },
) {
    rule("Präsens – unregelmäßige Verben") {
        text("Die wichtigsten Verben sind unregelmäßig – sie musst du auswendig können.")
        table("", "essere", "avere", "andare", "fare") {
            listOf(
                row("io", "sono", "ho", "vado", "faccio"),
                row("tu", "sei", "hai", "vai", "fai"),
                row("lui/lei", "è", "ha", "va", "fa"),
                row("noi", "siamo", "abbiamo", "andiamo", "facciamo"),
                row("voi", "siete", "avete", "andate", "fate"),
                row("loro", "sono", "hanno", "vanno", "fanno"),
            )
        }
        table("", "venire", "dire", "uscire", "stare") {
            listOf(
                row("io", "vengo", "dico", "esco", "sto"),
                row("tu", "vieni", "dici", "esci", "stai"),
                row("lui/lei", "viene", "dice", "esce", "sta"),
                row("noi", "veniamo", "diciamo", "usciamo", "stiamo"),
                row("voi", "venite", "dite", "uscite", "state"),
                row("loro", "vengono", "dicono", "escono", "stanno"),
            )
        }
        table("", "dare", "bere", "rimanere", "sapere") {
            listOf(
                row("io", "do", "bevo", "rimango", "so"),
                row("tu", "dai", "bevi", "rimani", "sai"),
                row("lui/lei", "dà", "beve", "rimane", "sa"),
                row("noi", "diamo", "beviamo", "rimaniamo", "sappiamo"),
                row("voi", "date", "bevete", "rimanete", "sapete"),
                row("loro", "danno", "bevono", "rimangono", "sanno"),
            )
        }
        heading("Modalverben + Infinitiv")
        table("", "potere", "volere", "dovere") {
            listOf(
                row("io", "posso", "voglio", "devo"),
                row("tu", "puoi", "vuoi", "devi"),
                row("lui/lei", "può", "vuole", "deve"),
                row("noi", "possiamo", "vogliamo", "dobbiamo"),
                row("voi", "potete", "volete", "dovete"),
                row("loro", "possono", "vogliono", "devono"),
            )
        }
        text("Wie tenere (tengo, tieni) gehen auch salire (salgo) und scegliere (scelgo, scegli, sceglie, scegliamo, scegliete, scelgono).")
        tip("Mit **avere**: avere fame/sete/freddo/caldo, avere 30 anni. Mit **fare**: fare colazione, fa caldo. Mit **stare**: Come stai? – Sto bene.")
        tip("**c'è** = es gibt (Singular), **ci sono** = es gibt (Plural).")
        examples(
            "Ho trent'anni." to "Ich bin dreißig.",
            "Stasera esco con gli amici." to "Heute Abend gehe ich mit Freunden aus.",
            "Puoi ripetere, per favore?" to "Kannst du das bitte wiederholen?",
        )
    }
    step("essere & avere") {
        table("essere", PRESENTE)
        table("avere", PRESENTE)
        choice("Quanti anni ___?", listOf("hai", "sei", "ha", "hanno"), 0, "Alter mit avere: Quanti anni hai?", prompt = "Wähle die richtige Form (du).")
        choice("Noi ___ stanchi.", listOf("siamo", "abbiamo", "sono", "stiamo"), 0, "müde sein = essere stanco: siamo stanchi.")
        gap("Loro ___ (avere) fame.", "hanno", explain = "avere fame = Hunger haben: hanno.")
        gap("Voi ___ (essere) di Vienna?", "siete", explain = "voi siete.")
        error("Io sono trent'anni.", "sono", "Io ho trent'anni.", "Das Alter drückt man mit avere aus: ho trent'anni.")
        choice("___ molti turisti in centro.", listOf("C'è", "Ci sono", "Sono", "Hanno"), 1, "Plural: ci sono = es gibt.")
    }
    step("andare, fare, venire, stare") {
        table("andare", PRESENTE)
        table("fare", PRESENTE)
        gap("Noi ___ (fare) colazione al bar.", "facciamo", explain = "fare: facciamo.")
        gap("Loro ___ (andare) in vacanza.", "vanno", explain = "andare: vanno.")
        gap("Tu ___ (venire) alla festa?", "vieni", explain = "venire: vieni.")
        choice("Come ___ i bambini?", listOf("stanno", "stano", "stiamo", "state"), 0, "stare, loro: stanno.")
        gap("Io ___ (venire) da Monaco.", "vengo", explain = "venire: vengo.")
        error("Oggi noi andiamo al mare e loro vadano in montagna.", "vadano", "Oggi noi andiamo al mare e loro vanno in montagna.", "andare, loro: vanno.")
    }
    step("dire, uscire, bere & Co.") {
        table("uscire", PRESENTE)
        gap("Che cosa ___ (dire) tu?", "dici", explain = "dire: dici.")
        gap("Stasera io ___ (uscire) con Giulia.", "esco", explain = "uscire: esco.")
        gap("Io ___ (bere) un caffè.", "bevo", explain = "bere geht auf bev- zurück: bevo.")
        gap("Loro ___ (rimanere) a casa.", "rimangono", explain = "rimanere: rimangono.")
        choice("Non lo ___ (sapere: io).", listOf("so", "sappio", "sa", "sono"), 0, "sapere: so.")
        choice("Lui mi ___ il suo numero.", listOf("dà", "da", "dai", "danno"), 0, "dare, lui: dà – mit Akzent, im Unterschied zur Präposition da.")
        error("Noi beviamo vino e loro bevano birra.", "bevano", "Noi beviamo vino e loro bevono birra.", "bere, loro: bevono.")
        table("dire", PRESENTE)
    }
    step("potere, volere, dovere") {
        table("volere", PRESENTE)
        choice("___ aiutarmi?", listOf("Puoi", "Poi", "Può", "Possi"), 0, "potere, tu: puoi.", prompt = "Wähle die richtige Form (du).")
        gap("Noi ___ (dovere) partire presto.", "dobbiamo", explain = "dovere: dobbiamo.")
        gap("Loro ___ (volere) un gelato.", "vogliono", explain = "volere: vogliono.")
        gap("Lei ___ (potere) ripetere, per favore?", "può", explain = "Höflichkeitsform Lei = 3. Person: può.")
        choice("Io ___ lavorare domani.", listOf("devo", "dovo", "deve", "devi"), 0, "dovere, io: devo.")
        order("Ich will heute Abend ausgehen.", "Voglio uscire stasera.", "Stasera voglio uscire.")
        error("Voi potete venire, ma loro non possano.", "possano", "Voi potete venire, ma loro non possono.", "potere, loro: possono.")
        table("potere", PRESENTE)
    }
}
