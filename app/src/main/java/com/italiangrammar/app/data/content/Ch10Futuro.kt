package com.italiangrammar.app.data.content

import com.italiangrammar.app.data.Tense.FUTURO
import com.italiangrammar.app.data.chapter
import com.italiangrammar.app.data.row

val chFuturo = chapter(
    "futuro", "Futuro semplice", "parlerò, sarò, andrò – und Vermutungen",
    level = "A2",
    unlocksTenses = listOf(FUTURO),
    srsSeeds = listOf(
        "essere", "avere", "andare", "potere", "dovere", "sapere", "vedere", "vivere", "fare", "dare",
        "stare", "venire", "volere", "bere", "rimanere", "tenere", "cercare", "mangiare",
    ).map { it to FUTURO },
    gapPrompt = "Ergänze im Futuro.",
) {
    rule("Futuro semplice") {
        heading("Bildung")
        text("Infinitiv ohne **-e** (bei -are wird das a zu **e**) + **-ò, -ai, -à, -emo, -ete, -anno**.")
        table("", "parlare", "prendere", "dormire") {
            listOf(
                row("io", "parlerò", "prenderò", "dormirò"),
                row("tu", "parlerai", "prenderai", "dormirai"),
                row("lui/lei", "parlerà", "prenderà", "dormirà"),
                row("noi", "parleremo", "prenderemo", "dormiremo"),
                row("voi", "parlerete", "prenderete", "dormirete"),
                row("loro", "parleranno", "prenderanno", "dormiranno"),
            )
        }
        tip("-care/-gare: cercherò, pagherò. -ciare/-giare: comincerò, mangerò (das i fällt weg).")
        heading("Unregelmäßige Stämme")
        table("Typ", "Verben") {
            listOf(
                row("ohne Vokal", "andare → andrò, avere → avrò, dovere → dovrò, potere → potrò, sapere → saprò, vedere → vedrò, vivere → vivrò, cadere → cadrò"),
                row("-rr-", "venire → verrò, volere → vorrò, bere → berrò, rimanere → rimarrò, tenere → terrò"),
                row("a bleibt", "fare → farò, dare → darò, stare → starò"),
                row("ganz eigen", "essere → sarò"),
            )
        }
        heading("Gebrauch")
        text("1. **Zukunft**: Domani partirò. – Für die nahe Zukunft nimmt man im Alltag oft das Präsens: Domani parto.")
        text("2. **Vermutung** in der Gegenwart: Che ore sono? – **Saranno** le tre. (Es wird wohl drei sein.) Marco **avrà** quarant'anni.")
        text("3. Nach **quando** und **se** bei zukünftigen Handlungen: Quando arriverò, ti chiamerò.")
        examples(
            "L'anno prossimo andrò in Sicilia." to "Nächstes Jahr fahre ich nach Sizilien.",
            "Dov'è Luca? – Sarà ancora in ufficio." to "Wo ist Luca? – Er wird wohl noch im Büro sein.",
            "Se avrò tempo, verrò alla festa." to "Wenn ich Zeit habe, komme ich zur Party.",
        )
    }
    step("Regelmäßige Formen") {
        table("parlare", FUTURO)
        table("prendere", FUTURO)
        gap("Domani ___ (partire: io) presto.", "partirò", explain = "partire → partir + ò.")
        gap("L'anno prossimo noi ___ (imparare) lo spagnolo.", "impareremo", explain = "imparare → imparer + emo.")
        gap("Loro ___ (finire) il lavoro domani.", "finiranno", explain = "finire → finir + anno (kein -isc- im Futuro).")
        choice("Tu ___ (cercare) un nuovo lavoro?", listOf("cercherai", "cercerai", "cerchrai", "cercari"), 0, "-care: h einfügen → cercherai.")
        gap("Noi ___ (mangiare) al ristorante.", "mangeremo", explain = "-giare: das i fällt weg → mangeremo.")
        error("Domani io pagherà il conto.", "pagherà", "Domani io pagherò il conto.", "io → -ò: pagherò.")
    }
    step("Unregelmäßige Stämme") {
        table("essere", FUTURO)
        table("venire", FUTURO)
        choice("avere → io ___", listOf("avrò", "averò", "avrei", "abbrò"), 0, "avere → avr-: avrò. (avrei ist der Konditional!)")
        gap("Domani ___ (andare: noi) al mare.", "andremo", explain = "andare → andr-: andremo.")
        gap("Stasera ___ (fare: io) una torta.", "farò", explain = "fare → far-: farò.")
        gap("___ (potere: tu) venire alla festa?", "Potrai", explain = "potere → potr-: potrai.")
        gap("I ragazzi ___ (volere) mangiare la pizza.", "vorranno", explain = "volere → vorr-: vorranno.")
        gap("Che cosa ___ (bere: voi)?", "berrete", explain = "bere → berr-: berrete.")
        choice("rimanere → loro ___", listOf("rimarranno", "rimaneranno", "rimarano", "rimangeranno"), 0, "rimanere → rimarr-: rimarranno.")
        error("Domani sarò a casa e averò tempo.", "averò", "Domani sarò a casa e avrò tempo.", "avere → avr-: avrò.")
    }
    step("Sätze umformen") {
        transform("Setze ins Futuro.", "Vado a Roma.", "Andrò a Roma.", explain = "andare → andrò.")
        transform("Setze ins Futuro.", "Siamo stanchi.", "Saremo stanchi.", explain = "essere → saremo.")
        transform("Setze ins Futuro.", "Vieni con noi?", "Verrai con noi?", explain = "venire → verrai.")
        transform("Setze ins Futuro.", "Devo lavorare.", "Dovrò lavorare.", explain = "dovere → dovrò.")
        transform("Setze ins Futuro.", "Loro sanno la verità.", "Loro sapranno la verità.", "Sapranno la verità.", explain = "sapere → sapranno.")
        transform("Setze ins Futuro.", "Vediamo un film.", "Vedremo un film.", explain = "vedere → vedremo.")
        table("fare", FUTURO)
        order("Wenn ich ankomme, rufe ich dich an.", "Quando arriverò, ti chiamerò.", "Ti chiamerò quando arriverò.")
    }
    step("Vermutungen") {
        choice("Che ore sono? – Non lo so, ___ le tre.", listOf("saranno", "sono", "saremo", "sarà"), 0, "Vermutung → Futuro; le tre ist Plural: saranno.")
        choice("Dov'è Marco? – ___ a casa.", listOf("Sarà", "Sarò", "È stato", "Era"), 0, "Vermutung über Marco → sarà.")
        choice("Quanti anni ha? – ___ quarant'anni.", listOf("Avrà", "Avrò", "Ha avuto", "Aveva"), 0, "Vermutung zum Alter → avrà.")
        gap("Il telefono squilla: ___ (essere) la mamma.", "sarà", explain = "Vermutung → sarà.")
        gap("Luca non risponde, ___ (dormire).", "dormirà", explain = "Vermutung → dormirà (er wird wohl schlafen).")
        choice("Sarà vero?", listOf("Ob das wohl stimmt?", "Das wird wahr sein, versprochen.", "Das war wahr.", "Ist es wahr gewesen?"), 0, "Futuro als Vermutung/Zweifel: Sarà vero? = Ob das wohl stimmt?", prompt = "Was bedeutet der Satz?")
        error("Se domani pioverà, noi rimanero a casa.", "rimanero", "Se domani pioverà, noi rimarremo a casa.", "rimanere → rimarr-: rimarremo.")
        order("Marco wird wohl im Büro sein.", "Marco sarà in ufficio.")
    }
}
