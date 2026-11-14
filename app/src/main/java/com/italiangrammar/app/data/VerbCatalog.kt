package com.italiangrammar.app.data

import com.italiangrammar.app.data.Aux.ESSERE
import com.italiangrammar.app.data.Conjugator.build
import com.italiangrammar.app.data.VerbGroup.ARE
import com.italiangrammar.app.data.VerbGroup.ERE
import com.italiangrammar.app.data.VerbGroup.IRE
import com.italiangrammar.app.data.VerbGroup.IRREGULAR
import com.italiangrammar.app.data.VerbGroup.ISC
import com.italiangrammar.app.data.VerbGroup.REFLEXIVE

/** All verbs. Verb ids are stable (used in SRS card ids) – only append new verbs. */
object VerbCatalog {
    val verbs: List<Verb> = listOf(
        // ---- regular -are ----
        build("parlare", "sprechen", ARE),
        build("abitare", "wohnen", ARE),
        build("lavorare", "arbeiten", ARE),
        build("mangiare", "essen", ARE),
        build("cercare", "suchen", ARE),
        build("pagare", "bezahlen", ARE),
        build("studiare", "lernen, studieren", ARE),
        build("comprare", "kaufen", ARE),
        build("ascoltare", "zuhören, hören", ARE),
        build("aspettare", "warten", ARE),
        build("cucinare", "kochen", ARE),
        build("giocare", "spielen", ARE),
        build("guardare", "anschauen", ARE),
        build("imparare", "lernen", ARE),
        build("chiamare", "anrufen, rufen", ARE),
        build("viaggiare", "reisen", ARE),
        build("cominciare", "anfangen", ARE),
        build("arrivare", "ankommen", ARE, aux = ESSERE),
        build("tornare", "zurückkommen", ARE, aux = ESSERE),
        build("entrare", "eintreten", ARE, aux = ESSERE),
        build("restare", "bleiben", ARE, aux = ESSERE),
        build("diventare", "werden", ARE, aux = ESSERE),
        // ---- regular -ere (some with irregular participle) ----
        build("credere", "glauben", ERE),
        build("vendere", "verkaufen", ERE),
        build("ricevere", "bekommen", ERE),
        build("ripetere", "wiederholen", ERE),
        build("conoscere", "kennen", ERE, participle = "conosciuto"),
        build("prendere", "nehmen", ERE, participle = "preso"),
        build("leggere", "lesen", ERE, participle = "letto"),
        build("scrivere", "schreiben", ERE, participle = "scritto"),
        build("chiudere", "schließen", ERE, participle = "chiuso"),
        build("mettere", "legen, stellen", ERE, participle = "messo"),
        build("vedere", "sehen", ERE, participle = "visto", futuroStem = "vedr"),
        build("rispondere", "antworten", ERE, participle = "risposto"),
        build("chiedere", "fragen", ERE, participle = "chiesto"),
        build("perdere", "verlieren", ERE, participle = "perso"),
        build("decidere", "entscheiden", ERE, participle = "deciso"),
        build("spendere", "ausgeben", ERE, participle = "speso"),
        build("rompere", "zerbrechen", ERE, participle = "rotto"),
        build("correre", "laufen, rennen", ERE, participle = "corso"),
        build("vivere", "leben", ERE, participle = "vissuto", futuroStem = "vivr"),
        build("nascere", "geboren werden", ERE, aux = ESSERE, participle = "nato"),
        build("cadere", "fallen", ERE, aux = ESSERE, futuroStem = "cadr"),
        // ---- regular -ire ----
        build("dormire", "schlafen", IRE),
        build("partire", "abfahren", IRE, aux = ESSERE),
        build("sentire", "hören, fühlen", IRE),
        build("aprire", "öffnen", IRE, participle = "aperto"),
        build("offrire", "anbieten, einladen", IRE, participle = "offerto"),
        build("seguire", "folgen", IRE),
        // ---- -ire with -isc- ----
        build("finire", "beenden", ISC),
        build("capire", "verstehen", ISC),
        build("preferire", "bevorzugen", ISC),
        build("pulire", "putzen", ISC),
        build("spedire", "verschicken", ISC),
        // ---- irregular ----
        build(
            "essere", "sein", IRREGULAR, aux = ESSERE, participle = "stato",
            presente = listOf("sono", "sei", "è", "siamo", "siete", "sono"),
            imperfetto = listOf("ero", "eri", "era", "eravamo", "eravate", "erano"),
            futuroStem = "sar",
        ),
        build(
            "avere", "haben", IRREGULAR,
            presente = listOf("ho", "hai", "ha", "abbiamo", "avete", "hanno"),
            futuroStem = "avr",
        ),
        build(
            "andare", "gehen, fahren", IRREGULAR, aux = ESSERE,
            presente = listOf("vado", "vai", "va", "andiamo", "andate", "vanno"),
            futuroStem = "andr",
        ),
        build(
            "fare", "machen", IRREGULAR, participle = "fatto",
            presente = listOf("faccio", "fai", "fa", "facciamo", "fate", "fanno"),
            imperfetto = listOf("facevo", "facevi", "faceva", "facevamo", "facevate", "facevano"),
            futuroStem = "far",
        ),
        build(
            "venire", "kommen", IRREGULAR, aux = ESSERE, participle = "venuto",
            presente = listOf("vengo", "vieni", "viene", "veniamo", "venite", "vengono"),
            futuroStem = "verr",
        ),
        build(
            "dire", "sagen", IRREGULAR, participle = "detto",
            presente = listOf("dico", "dici", "dice", "diciamo", "dite", "dicono"),
            imperfetto = listOf("dicevo", "dicevi", "diceva", "dicevamo", "dicevate", "dicevano"),
            futuroStem = "dir",
        ),
        build(
            "uscire", "ausgehen", IRREGULAR, aux = ESSERE,
            presente = listOf("esco", "esci", "esce", "usciamo", "uscite", "escono"),
        ),
        build(
            "potere", "können", IRREGULAR,
            presente = listOf("posso", "puoi", "può", "possiamo", "potete", "possono"),
            futuroStem = "potr",
        ),
        build(
            "volere", "wollen", IRREGULAR,
            presente = listOf("voglio", "vuoi", "vuole", "vogliamo", "volete", "vogliono"),
            futuroStem = "vorr",
        ),
        build(
            "dovere", "müssen", IRREGULAR,
            presente = listOf("devo", "devi", "deve", "dobbiamo", "dovete", "devono"),
            futuroStem = "dovr",
        ),
        build(
            "sapere", "wissen, können", IRREGULAR,
            presente = listOf("so", "sai", "sa", "sappiamo", "sapete", "sanno"),
            futuroStem = "sapr",
        ),
        build(
            "stare", "sein, bleiben, sich befinden", IRREGULAR, aux = ESSERE,
            presente = listOf("sto", "stai", "sta", "stiamo", "state", "stanno"),
            futuroStem = "star",
        ),
        build(
            "dare", "geben", IRREGULAR,
            presente = listOf("do", "dai", "dà", "diamo", "date", "danno"),
            futuroStem = "dar",
        ),
        build(
            "bere", "trinken", IRREGULAR, participle = "bevuto",
            presente = listOf("bevo", "bevi", "beve", "beviamo", "bevete", "bevono"),
            imperfetto = listOf("bevevo", "bevevi", "beveva", "bevevamo", "bevevate", "bevevano"),
            futuroStem = "berr",
        ),
        build(
            "rimanere", "bleiben", IRREGULAR, aux = ESSERE, participle = "rimasto",
            presente = listOf("rimango", "rimani", "rimane", "rimaniamo", "rimanete", "rimangono"),
            futuroStem = "rimarr",
        ),
        build(
            "tenere", "halten", IRREGULAR,
            presente = listOf("tengo", "tieni", "tiene", "teniamo", "tenete", "tengono"),
            futuroStem = "terr",
        ),
        build(
            "salire", "hinaufgehen, einsteigen", IRREGULAR, aux = ESSERE,
            presente = listOf("salgo", "sali", "sale", "saliamo", "salite", "salgono"),
        ),
        build(
            "scegliere", "wählen", IRREGULAR, participle = "scelto",
            presente = listOf("scelgo", "scegli", "sceglie", "scegliamo", "scegliete", "scelgono"),
        ),
        // ---- reflexive ----
        build("alzarsi", "aufstehen", REFLEXIVE),
        build("svegliarsi", "aufwachen", REFLEXIVE),
        build("lavarsi", "sich waschen", REFLEXIVE),
        build("chiamarsi", "heißen", REFLEXIVE),
        build("prepararsi", "sich vorbereiten", REFLEXIVE),
        build("riposarsi", "sich ausruhen", REFLEXIVE),
        build("addormentarsi", "einschlafen", REFLEXIVE),
        build("arrabbiarsi", "sich ärgern", REFLEXIVE),
        build("vestirsi", "sich anziehen", REFLEXIVE),
        build("divertirsi", "sich amüsieren", REFLEXIVE),
        build("sentirsi", "sich fühlen", REFLEXIVE),
        build(
            "sedersi", "sich setzen", REFLEXIVE, participle = "seduto",
            presente = listOf("siedo", "siedi", "siede", "sediamo", "sedete", "siedono"),
        ),
    )

    private val byId = verbs.associateBy { it.id }
    fun get(id: String): Verb = byId[id] ?: error("Unknown verb $id")
    fun find(id: String): Verb? = byId[id]
}
