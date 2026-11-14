package com.italiangrammar.app.data.content

import com.italiangrammar.app.data.Tense.PRESENTE
import com.italiangrammar.app.data.VerbGroup
import com.italiangrammar.app.data.chapter
import com.italiangrammar.app.data.row

val chRiflessivi = chapter(
    "riflessivi", "Reflexive Verben", "mi alzo, ti chiami, ci vediamo",
    unlocksGroups = listOf(VerbGroup.REFLEXIVE),
    srsSeeds = listOf("sedersi" to PRESENTE),
    gapPrompt = "Ergänze im Präsens.",
) {
    rule("Reflexive Verben") {
        text("Reflexive Verben enden im Infinitiv auf **-rsi** (alzarsi). Das Reflexivpronomen steht **vor** dem konjugierten Verb.")
        table("", "Pronomen", "alzarsi", "vestirsi") {
            listOf(
                row("io", "mi", "mi alzo", "mi vesto"),
                row("tu", "ti", "ti alzi", "ti vesti"),
                row("lui/lei", "si", "si alza", "si veste"),
                row("noi", "ci", "ci alziamo", "ci vestiamo"),
                row("voi", "vi", "vi alzate", "vi vestite"),
                row("loro", "si", "si alzano", "si vestono"),
            )
        }
        text("Typische Verben: svegliarsi, lavarsi, chiamarsi, prepararsi, riposarsi, addormentarsi, arrabbiarsi, divertirsi, sentirsi, sedersi.")
        tip("sedersi ist unregelmäßig: mi siedo, ti siedi, si siede, ci sediamo, vi sedete, si siedono.")
        heading("Mit Modalverb")
        text("Das Pronomen steht **vor dem Modalverb** oder hängt **am Infinitiv** (ohne -e): **Mi devo alzare** = **Devo alzarmi**.")
        heading("Verneinung")
        text("non steht vor dem Pronomen: **Non mi** arrabbio.")
        tip("Körperteile ohne Possessiv: Mi lavo **le** mani. (Nicht: le mie mani)")
        tip("Reziprok (einander): Ci vediamo domani! – Wir sehen uns morgen!")
        examples(
            "Come ti chiami?" to "Wie heißt du?",
            "La mattina mi alzo alle sette." to "Morgens stehe ich um sieben auf.",
            "Vuoi sederti?" to "Willst du dich setzen?",
        )
    }
    step("Die Pronomen") {
        table("alzarsi", PRESENTE)
        choice("Come ___ chiami?", listOf("ti", "si", "mi", "ci"), 0, "tu → ti: Come ti chiami?")
        choice("Noi ___ svegliamo alle sette.", listOf("ci", "vi", "si", "ne"), 0, "noi → ci.")
        gap("Loro ___ divertono molto.", "si", explain = "loro → si.")
        gap("Io ___ chiamo Fabian.", "mi", explain = "io → mi.")
        gap("Voi ___ riposate?", "vi", explain = "voi → vi.")
        error("Lui ci alza presto.", "ci", "Lui si alza presto.", "lui → si.")
        order("Wie heißt du?", "Come ti chiami?")
    }
    step("Formen bilden") {
        table("vestirsi", PRESENTE)
        gap("Tu ___ (svegliarsi) presto?", "ti svegli", explain = "ti + svegli (nur ein i).")
        gap("Noi ___ (prepararsi) per la festa.", "ci prepariamo", explain = "ci + prepariamo.")
        gap("Lei ___ (sentirsi) bene.", "si sente", explain = "si + sente.")
        choice("Io ___ qui.", listOf("mi siedo", "mi sedo", "mi siedi", "si siede"), 0, "sedersi ist unregelmäßig: mi siedo.")
        gap("I bambini ___ (addormentarsi) subito.", "si addormentano", explain = "si + addormentano.")
        error("Noi si vestiamo in fretta.", "si", "Noi ci vestiamo in fretta.", "noi → ci.")
        table("sedersi", PRESENTE)
    }
    step("Modalverben & Verneinung") {
        choice("Domani ___ alzarmi presto.", listOf("devo", "mi devo", "devi", "mi deve"), 0, "Hängt das Pronomen am Infinitiv, steht es nicht noch einmal vorne: devo alzarmi.")
        transform("Hänge das Pronomen an den Infinitiv.", "Mi devo alzare.", "Devo alzarmi.", explain = "alzare → alzar + mi.")
        transform("Hänge das Pronomen an den Infinitiv.", "Ti vuoi riposare?", "Vuoi riposarti?", explain = "riposare → riposar + ti.")
        transform("Verneine den Satz.", "Mi arrabbio.", "Non mi arrabbio.", explain = "non steht vor dem Pronomen.")
        gap("Non ___ (sentirsi: io) bene oggi.", "mi sento", explain = "mi + sento.")
        choice("Ci ___ domani!", listOf("vediamo", "vedete", "vedono", "vedi"), 0, "Ci vediamo = wir sehen uns.")
        order("Wir sehen uns morgen um acht.", "Ci vediamo domani alle otto.")
        error("Lei deve alzarla presto.", "alzarla", "Lei deve alzarsi presto.", "Reflexiv bei lei: si → alzarsi.")
    }
}
