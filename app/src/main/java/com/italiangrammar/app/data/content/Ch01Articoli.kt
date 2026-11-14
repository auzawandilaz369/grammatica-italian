package com.italiangrammar.app.data.content

import com.italiangrammar.app.data.chapter
import com.italiangrammar.app.data.row

val chArticoli = chapter("articoli", "Artikel & Nomen", "il, lo, l', la – Genus und Plural") {
    rule("Artikel & Nomen") {
        heading("Genus")
        text("Nomen auf **-o** sind meist maskulin (il libro), auf **-a** meist feminin (la casa). Nomen auf **-e** können beides sein: il pane, la notte – am besten mit Artikel lernen.")
        tip("Ausnahmen: la mano, la foto, la radio (feminin); il problema, il cinema, il programma (maskulin).")
        heading("Bestimmter Artikel")
        table("vor …", "Singular", "Plural") {
            listOf(
                row("m. Konsonant", "il ragazzo", "i ragazzi"),
                row("m. s+Kons., z, gn, ps, y", "lo studente, lo zaino", "gli studenti, gli zaini"),
                row("m. Vokal", "l'amico", "gli amici"),
                row("f. Konsonant", "la casa", "le case"),
                row("f. Vokal", "l'amica", "le amiche"),
            )
        }
        heading("Unbestimmter Artikel")
        table("vor …", "maskulin", "feminin") {
            listOf(
                row("Konsonant", "un libro", "una casa"),
                row("s+Kons., z, gn, ps, y", "uno studente", "una studentessa"),
                row("Vokal", "un amico", "un'amica"),
            )
        }
        tip("Maskulin vor Vokal steht **un** ohne Apostroph (un amico), feminin **un'** mit Apostroph (un'amica).")
        heading("Plural")
        table("Singular", "Plural", "Beispiel") {
            listOf(
                row("-o", "-i", "il libro → i libri"),
                row("-a (f.)", "-e", "la casa → le case"),
                row("-e", "-i", "il fiore → i fiori"),
                row("-a (m.)", "-i", "il problema → i problemi"),
                row("-ca / -ga", "-che / -ghe", "l'amica → le amiche"),
            )
        }
        text("**Unverändert** bleiben: Wörter mit betonter Endung (la città → le città, il caffè → i caffè), Kurzwörter (la foto → le foto), Wörter auf Konsonant und Fremdwörter (il bar → i bar, lo sport → gli sport).")
        tip("Der Artikel richtet sich nach dem Wort direkt dahinter: lo studente, aber il bravo studente.")
        examples(
            "Lo zaino è nuovo." to "Der Rucksack ist neu.",
            "Gli amici di Marco sono simpatici." to "Marcos Freunde sind nett.",
            "Ho un'amica a Roma." to "Ich habe eine Freundin in Rom.",
        )
    }
    step("Bestimmter Artikel") {
        choice("___ zaino", listOf("il", "lo", "l'", "la"), 1, "Vor z steht lo: lo zaino.")
        choice("___ amica", listOf("la", "l'", "le", "lo"), 1, "Feminin vor Vokal: l'amica.")
        choice("___ studenti", listOf("i", "gli", "le", "lo"), 1, "Vor s+Konsonant heißt der Plural gli: gli studenti.")
        choice("___ case", listOf("i", "gli", "le", "la"), 2, "Feminin Plural: le case.")
        choice("___ libri", listOf("i", "gli", "le", "il"), 0, "Maskulin vor Konsonant, Plural: i libri.")
        gap("___amico di Paolo", "l'", explain = "Maskulin vor Vokal: l'amico.")
        gap("___ psicologo", "lo", explain = "Vor ps steht lo: lo psicologo.")
        gap("___ zii", "gli", explain = "Vor z im Plural: gli zii.")
        choice("___ yogurt", listOf("il", "lo", "l'", "la"), 1, "Vor y steht lo: lo yogurt.")
        gap("___ ragazze", "le", explain = "Feminin Plural: le ragazze.")
    }
    step("Unbestimmter Artikel & Genus") {
        choice("___ amico", listOf("un", "uno", "una", "un'"), 0, "Maskulin vor Vokal: un – ohne Apostroph.")
        choice("___ amica", listOf("un", "uno", "una", "un'"), 3, "Feminin vor Vokal: un'amica – mit Apostroph.")
        choice("___ specchio", listOf("un", "uno", "una", "un'"), 1, "Vor s+Konsonant: uno specchio.")
        choice("___ problema", listOf("un", "uno", "una", "un'"), 0, "problema ist maskulin, obwohl es auf -a endet: un problema.")
        choice("___ mano", listOf("il", "la", "lo", "l'"), 1, "mano ist feminin, obwohl es auf -o endet: la mano.")
        gap("Vorrei ___ caffè.", "un", explain = "caffè ist maskulin: un caffè.")
        gap("C'è ___ studentessa nuova.", "una", explain = "Feminin vor Konsonant: una studentessa.")
        error("Ho uno fratello e una sorella.", "uno", "Ho un fratello e una sorella.", "Vor f steht un – uno nur vor s+Konsonant, z, gn, ps, y.")
        error("Lo cinema è chiuso.", "Lo", "Il cinema è chiuso.", "cinema ist maskulin und beginnt mit c: il cinema.")
        order("Das ist ein Freund von Marco.", "È un amico di Marco.")
    }
    step("Plural") {
        choice("il libro → ?", listOf("i libri", "gli libri", "le libre", "i libro"), 0, "-o wird zu -i, der Artikel il zu i.", prompt = "Wie lautet der Plural?")
        choice("la città → ?", listOf("le città", "le citte", "i città", "le cittàe"), 0, "Betonte Endung: das Wort bleibt gleich.", prompt = "Wie lautet der Plural?")
        choice("lo sport → ?", listOf("gli sport", "gli sporti", "i sport", "lo sports"), 0, "Fremdwörter bleiben unverändert, lo wird zu gli.", prompt = "Wie lautet der Plural?")
        transform("Setze in den Plural.", "l'amica", "le amiche", explain = "-ca wird zu -che, damit das c hart bleibt.")
        transform("Setze in den Plural.", "il problema", "i problemi", explain = "Maskuline Wörter auf -a bilden den Plural auf -i.")
        transform("Setze in den Plural.", "lo zaino", "gli zaini", explain = "lo → gli, -o → -i.")
        transform("Setze in den Plural.", "la foto", "le foto", explain = "foto ist eine Abkürzung (fotografia) und bleibt unverändert.")
        transform("Setze in den Plural.", "l'amico", "gli amici", explain = "amico → amici (Ausnahme zur Regel -co → -chi).")
        error("Gli ragazzi giocano a calcio.", "Gli", "I ragazzi giocano a calcio.", "ragazzo beginnt mit einem einfachen Konsonanten: il ragazzo → i ragazzi.")
        order("Die Studenten sind in der Uni.", "Gli studenti sono all'università.")
        choice("il bar → ?", listOf("i bar", "i bari", "gli bar", "le bar"), 0, "Wörter auf Konsonant bleiben unverändert.", prompt = "Wie lautet der Plural?")
        transform("Setze in den Plural.", "il gioco", "i giochi", explain = "-co → -chi, damit das c hart bleibt.")
    }
}
