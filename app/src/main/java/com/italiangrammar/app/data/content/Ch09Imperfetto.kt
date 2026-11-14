package com.italiangrammar.app.data.content

import com.italiangrammar.app.data.Tense.IMPERFETTO
import com.italiangrammar.app.data.chapter
import com.italiangrammar.app.data.row

val chImperfetto = chapter(
    "imperfetto", "Imperfetto", "Formen und: Imperfetto oder Passato prossimo?",
    level = "A2",
    unlocksTenses = listOf(IMPERFETTO),
    srsSeeds = listOf("essere", "fare", "dire", "bere").map { it to IMPERFETTO },
    gapPrompt = "Ergänze im Imperfetto.",
) {
    rule("Imperfetto") {
        heading("Bildung")
        text("Infinitiv ohne **-re** + **-vo, -vi, -va, -vamo, -vate, -vano**. Fast alle Verben sind regelmäßig.")
        table("", "parlare", "avere", "dormire", "essere") {
            listOf(
                row("io", "parlavo", "avevo", "dormivo", "ero"),
                row("tu", "parlavi", "avevi", "dormivi", "eri"),
                row("lui/lei", "parlava", "aveva", "dormiva", "era"),
                row("noi", "parlavamo", "avevamo", "dormivamo", "eravamo"),
                row("voi", "parlavate", "avevate", "dormivate", "eravate"),
                row("loro", "parlavano", "avevano", "dormivano", "erano"),
            )
        }
        text("Unregelmäßig sind nur **essere** und die Verben mit verkürztem Infinitiv: fare → **facevo**, dire → **dicevo**, bere → **bevevo**.")
        heading("Wann Imperfetto?")
        table("Imperfetto", "Passato prossimo") {
            listOf(
                row("Gewohnheiten: Da bambino giocavo a calcio.", "Einmalige Handlung: Ieri ho giocato a calcio."),
                row("Beschreibung, Zustand: La casa era grande.", "Abgeschlossenes Ereignis: Abbiamo comprato una casa."),
                row("Hintergrund, Handlung im Verlauf: Mentre leggevo …", "Neue Handlung, die eintritt: … è suonato il telefono."),
                row("Uhrzeit, Wetter, Alter: Erano le otto. Avevo dieci anni.", "Begrenzte Dauer: Ho lavorato lì per due anni."),
            )
        }
        tip("Signalwörter Imperfetto: sempre, di solito, ogni giorno, spesso, mentre, da bambino. Passato prossimo: ieri, una volta, all'improvviso, alle otto, per due ore.")
        examples(
            "Quando ero piccolo, abitavo a Graz." to "Als ich klein war, wohnte ich in Graz.",
            "Mentre cucinavo, è arrivato Marco." to "Während ich kochte, kam Marco.",
            "Ogni estate andavamo al mare." to "Jeden Sommer fuhren wir ans Meer.",
        )
    }
    step("Formen") {
        table("parlare", IMPERFETTO)
        table("essere", IMPERFETTO)
        gap("Da bambino ___ (giocare: io) a calcio.", "giocavo", explain = "giocare → gioca + vo.")
        gap("Noi ___ (abitare) a Milano.", "abitavamo", explain = "abitare → abita + vamo.")
        gap("Loro ___ (avere) un cane.", "avevano", explain = "avere → ave + vano.")
        gap("Che cosa ___ (fare: tu)?", "facevi", explain = "fare → face- (von lat. facere): facevi.")
        choice("Quando ero piccolo, mio nonno mi ___ sempre storie.", listOf("raccontava", "raccontavo", "racconta", "raccontavano"), 0, "Gewohnheit in der Vergangenheit, lui → raccontava.")
        error("Quando ero piccolo, andevo spesso al mare.", "andevo", "Quando ero piccolo, andavo spesso al mare.", "andare → anda + vo = andavo.")
        gap("Voi ___ (bere) molto caffè.", "bevevate", explain = "bere → beve- : bevevate.")
    }
    step("Gewohnheit & Beschreibung") {
        choice("Ogni estate ___ in Sardegna.", listOf("andavamo", "siamo andati", "andavano", "andate"), 0, "Gewohnheit (ogni estate) → Imperfetto.", prompt = "Wähle die richtige Form (wir).")
        choice("Quando ___ dieci anni, abitavo a Graz.", listOf("avevo", "ho avuto", "avevi", "ero"), 0, "Alter in der Vergangenheit: avevo dieci anni.")
        choice("Quando ero piccolo, la nostra casa ___ grande e luminosa.", listOf("era", "è stata", "erano", "eri"), 0, "Beschreibung → Imperfetto: era.")
        gap("___ (essere) le nove di sera.", "Erano", explain = "Uhrzeit → Imperfetto; le nove ist Plural: erano.")
        gap("Fuori ___ (piovere).", "pioveva", explain = "Wetter als Hintergrund → Imperfetto.")
        transform("Setze ins Imperfetto.", "Di solito mangio alle otto.", "Di solito mangiavo alle otto.", explain = "di solito → Gewohnheit → mangiavo.")
        transform("Setze ins Imperfetto.", "Ogni domenica andiamo dalla nonna.", "Ogni domenica andavamo dalla nonna.", explain = "andiamo → andavamo.")
        order("Als Kind las ich viel.", "Da bambino leggevo molto.", "Leggevo molto da bambino.")
    }
    step("Imperfetto oder Passato prossimo?", gapPrompt = "Imperfetto oder Passato prossimo?") {
        choice("Ieri ___ Marco al supermercato.", listOf("ho visto", "vedevo", "vedevano", "sono visto"), 0, "Einmalige Handlung mit ieri → Passato prossimo.", prompt = "Wähle die richtige Form (ich).")
        choice("Mentre ___, è suonato il telefono.", listOf("cucinavo", "ho cucinato", "cucino", "cucinato"), 0, "Hintergrundhandlung mit mentre → Imperfetto.", prompt = "Wähle die richtige Form (ich).")
        choice("Da piccola Anna ___ sempre con le bambole.", listOf("giocava", "ha giocato", "gioca", "giocavo"), 0, "Gewohnheit in der Kindheit → Imperfetto.")
        choice("All'improvviso ___ la luce.", listOf("è andata via", "andava via", "va via", "è andato via"), 0, "all'improvviso = plötzliches Ereignis → Passato prossimo; la luce f. → è andata via.")
        gap("Mentre io ___ (leggere), mio fratello guardava la TV.", "leggevo", explain = "Zwei parallele Handlungen im Verlauf → beide Imperfetto.")
        gap("Quando sono arrivato, Paola ___ (dormire).", "dormiva", explain = "Laufende Handlung, in die etwas eintritt → Imperfetto.")
        gap("L'anno scorso ___ (andare: noi) in Grecia.", "siamo andati", "siamo andate", explain = "Abgeschlossene Reise, Zeitangabe → Passato prossimo.")
        error("Quando ero bambino, sono andato ogni giorno a scuola a piedi.", "sono", "Quando ero bambino, andavo ogni giorno a scuola a piedi.", "Gewohnheit (ogni giorno, da bambino) → Imperfetto: andavo.")
        order("Es regnete, als ich das Haus verließ.", "Pioveva quando sono uscito di casa.", "Quando sono uscito di casa pioveva.")
    }
}
