package com.italiangrammar.app.data.content

import com.italiangrammar.app.data.Tense.PRESENTE
import com.italiangrammar.app.data.VerbGroup
import com.italiangrammar.app.data.chapter
import com.italiangrammar.app.data.row

val chPresenteRegolare = chapter(
    "presente_regolare", "Präsens – regelmäßig", "-are, -ere, -ire und -isc-",
    unlocksTenses = listOf(PRESENTE),
    unlocksGroups = listOf(VerbGroup.ARE, VerbGroup.ERE, VerbGroup.IRE, VerbGroup.ISC),
    gapPrompt = "Ergänze im Präsens.",
) {
    rule("Präsens – regelmäßige Verben") {
        text("Man nimmt den Stamm (Infinitiv ohne **-are / -ere / -ire**) und hängt die Endung an.")
        table("", "parlare", "prendere", "dormire", "finire") {
            listOf(
                row("io", "parlo", "prendo", "dormo", "finisco"),
                row("tu", "parli", "prendi", "dormi", "finisci"),
                row("lui/lei", "parla", "prende", "dorme", "finisce"),
                row("noi", "parliamo", "prendiamo", "dormiamo", "finiamo"),
                row("voi", "parlate", "prendete", "dormite", "finite"),
                row("loro", "parlano", "prendono", "dormono", "finiscono"),
            )
        }
        text("Das Subjektpronomen lässt man meist weg: **Parlo** italiano. Höflichkeitsform = 3. Person Singular: **Lei** parla tedesco?")
        heading("-ire mit -isc-")
        text("Viele -ire-Verben schieben **-isc-** ein – aber nur bei io, tu, lui/lei und loro: capire, finire, preferire, pulire, spedire.")
        heading("Schreibregeln")
        tip("-care / -gare: h bleibt vor i, damit es hart klingt: tu cerchi, noi paghiamo.")
        tip("-iare: nur ein i: tu mangi, tu studi, noi mangiamo.")
        tip("Bei loro liegt die Betonung auf dem Stamm: pàrlano, prèndono.")
        examples(
            "Lavoro in un ufficio." to "Ich arbeite in einem Büro.",
            "Prendiamo un caffè?" to "Trinken wir einen Kaffee?",
            "Non capisco." to "Ich verstehe nicht.",
        )
    }
    step("Verben auf -are") {
        table("parlare", PRESENTE)
        choice("Noi ___ (abitare) a Berlino.", listOf("abitiamo", "abitano", "abitate", "abitamo"), 0, "noi: -iamo → abitiamo.")
        gap("Tu ___ (lavorare) molto.", "lavori", explain = "tu: -i → lavori.")
        gap("Loro ___ (ascoltare) la musica.", "ascoltano", explain = "loro: -ano → ascoltano.")
        gap("Tu ___ (cercare) le chiavi?", "cerchi", explain = "-care: h einfügen, damit das c hart bleibt → cerchi.")
        gap("Noi ___ (pagare) con la carta.", "paghiamo", explain = "-gare: h einfügen → paghiamo.")
        choice("Tu ___ (mangiare) la pasta?", listOf("mangi", "mangii", "mangia", "mangie"), 0, "-iare: nur ein i → mangi.")
        error("Voi parlano bene l'italiano.", "parlano", "Voi parlate bene l'italiano.", "voi: -ate → parlate.")
        order("Wir lernen jeden Tag Italienisch.", "Studiamo italiano ogni giorno.", "Ogni giorno studiamo italiano.")
    }
    step("Verben auf -ere & -ire") {
        table("prendere", PRESENTE)
        table("dormire", PRESENTE)
        gap("Lui ___ (leggere) il giornale.", "legge", explain = "lui/lei: -e → legge.")
        gap("Voi ___ (scrivere) una mail.", "scrivete", explain = "voi bei -ere: -ete → scrivete.")
        choice("Loro ___ (partire) domani.", listOf("partono", "partiscono", "partano", "partite"), 0, "partire hat kein -isc-: partono.")
        gap("Io ___ (sentire) la musica.", "sento", explain = "io: -o → sento.")
        gap("Tu ___ (vedere) il mare?", "vedi", explain = "tu: -i → vedi.")
        error("Marco aprono la finestra.", "aprono", "Marco apre la finestra.", "Marco = lui → apre.")
    }
    step("Verben mit -isc-") {
        table("finire", PRESENTE)
        choice("Io non ___ (capire).", listOf("capisco", "capo", "capiscio", "capiamo"), 0, "capire hat -isc-: capisco.")
        gap("Noi ___ (preferire) il vino rosso.", "preferiamo", explain = "Bei noi kein -isc-: preferiamo.")
        gap("Loro ___ (pulire) la casa.", "puliscono", explain = "loro mit -isc-: puliscono.")
        gap("Tu ___ (finire) alle cinque?", "finisci", explain = "tu mit -isc-: finisci.")
        choice("Voi ___ (capire) il tedesco?", listOf("capite", "capiscete", "capiscite", "capete"), 0, "Bei voi kein -isc-: capite.")
        error("Noi finisciamo il lavoro alle sei.", "finisciamo", "Noi finiamo il lavoro alle sei.", "noi und voi ohne -isc-: finiamo.")
        order("Verstehst du gut Italienisch?", "Capisci bene l'italiano?")
        transform("Setze in die noi-Form.", "Io dormo poco.", "Noi dormiamo poco.", "Dormiamo poco.", explain = "noi: -iamo → dormiamo.")
    }
}
