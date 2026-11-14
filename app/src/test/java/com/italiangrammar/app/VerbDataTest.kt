package com.italiangrammar.app

import com.italiangrammar.app.data.Aux
import com.italiangrammar.app.data.Tense
import com.italiangrammar.app.data.Tense.FUTURO
import com.italiangrammar.app.data.Tense.IMPERFETTO
import com.italiangrammar.app.data.Tense.PASSATO_PROSSIMO
import com.italiangrammar.app.data.Tense.PRESENTE
import com.italiangrammar.app.data.VerbCatalog
import com.italiangrammar.app.data.VerbGroup
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class VerbDataTest {
    private fun forms(verb: String, t: Tense) = VerbCatalog.get(verb).forms.getValue(t).map { it.main }
    private fun check(verb: String, t: Tense, expected: String) = assertEquals("$verb $t", expected.split(", "), forms(verb, t))

    @Test fun regularModelVerbs() {
        check("parlare", PRESENTE, "parlo, parli, parla, parliamo, parlate, parlano")
        check("parlare", IMPERFETTO, "parlavo, parlavi, parlava, parlavamo, parlavate, parlavano")
        check("parlare", FUTURO, "parlerò, parlerai, parlerà, parleremo, parlerete, parleranno")
        check("parlare", PASSATO_PROSSIMO, "ho parlato, hai parlato, ha parlato, abbiamo parlato, avete parlato, hanno parlato")
        check("prendere", PRESENTE, "prendo, prendi, prende, prendiamo, prendete, prendono")
        check("prendere", FUTURO, "prenderò, prenderai, prenderà, prenderemo, prenderete, prenderanno")
        check("prendere", PASSATO_PROSSIMO, "ho preso, hai preso, ha preso, abbiamo preso, avete preso, hanno preso")
        check("dormire", PRESENTE, "dormo, dormi, dorme, dormiamo, dormite, dormono")
        check("dormire", IMPERFETTO, "dormivo, dormivi, dormiva, dormivamo, dormivate, dormivano")
        check("dormire", FUTURO, "dormirò, dormirai, dormirà, dormiremo, dormirete, dormiranno")
        check("finire", PRESENTE, "finisco, finisci, finisce, finiamo, finite, finiscono")
        check("finire", FUTURO, "finirò, finirai, finirà, finiremo, finirete, finiranno")
        check("capire", PASSATO_PROSSIMO, "ho capito, hai capito, ha capito, abbiamo capito, avete capito, hanno capito")
    }

    @Test fun spellingRules() {
        check("cercare", PRESENTE, "cerco, cerchi, cerca, cerchiamo, cercate, cercano")
        check("cercare", FUTURO, "cercherò, cercherai, cercherà, cercheremo, cercherete, cercheranno")
        check("pagare", PRESENTE, "pago, paghi, paga, paghiamo, pagate, pagano")
        check("pagare", FUTURO, "pagherò, pagherai, pagherà, pagheremo, pagherete, pagheranno")
        check("giocare", PRESENTE, "gioco, giochi, gioca, giochiamo, giocate, giocano")
        check("mangiare", PRESENTE, "mangio, mangi, mangia, mangiamo, mangiate, mangiano")
        check("mangiare", FUTURO, "mangerò, mangerai, mangerà, mangeremo, mangerete, mangeranno")
        check("cominciare", FUTURO, "comincerò, comincerai, comincerà, cominceremo, comincerete, cominceranno")
        check("viaggiare", PRESENTE, "viaggio, viaggi, viaggia, viaggiamo, viaggiate, viaggiano")
        check("studiare", PRESENTE, "studio, studi, studia, studiamo, studiate, studiano")
        check("studiare", FUTURO, "studierò, studierai, studierà, studieremo, studierete, studieranno")
        check("conoscere", PASSATO_PROSSIMO, "ho conosciuto, hai conosciuto, ha conosciuto, abbiamo conosciuto, avete conosciuto, hanno conosciuto")
    }

    @Test fun irregularPresent() {
        check("essere", PRESENTE, "sono, sei, è, siamo, siete, sono")
        check("avere", PRESENTE, "ho, hai, ha, abbiamo, avete, hanno")
        check("andare", PRESENTE, "vado, vai, va, andiamo, andate, vanno")
        check("fare", PRESENTE, "faccio, fai, fa, facciamo, fate, fanno")
        check("venire", PRESENTE, "vengo, vieni, viene, veniamo, venite, vengono")
        check("dire", PRESENTE, "dico, dici, dice, diciamo, dite, dicono")
        check("uscire", PRESENTE, "esco, esci, esce, usciamo, uscite, escono")
        check("potere", PRESENTE, "posso, puoi, può, possiamo, potete, possono")
        check("volere", PRESENTE, "voglio, vuoi, vuole, vogliamo, volete, vogliono")
        check("dovere", PRESENTE, "devo, devi, deve, dobbiamo, dovete, devono")
        check("sapere", PRESENTE, "so, sai, sa, sappiamo, sapete, sanno")
        check("stare", PRESENTE, "sto, stai, sta, stiamo, state, stanno")
        check("dare", PRESENTE, "do, dai, dà, diamo, date, danno")
        check("bere", PRESENTE, "bevo, bevi, beve, beviamo, bevete, bevono")
        check("rimanere", PRESENTE, "rimango, rimani, rimane, rimaniamo, rimanete, rimangono")
        check("scegliere", PRESENTE, "scelgo, scegli, sceglie, scegliamo, scegliete, scelgono")
    }

    @Test fun irregularFuture() {
        check("essere", FUTURO, "sarò, sarai, sarà, saremo, sarete, saranno")
        check("avere", FUTURO, "avrò, avrai, avrà, avremo, avrete, avranno")
        check("andare", FUTURO, "andrò, andrai, andrà, andremo, andrete, andranno")
        check("venire", FUTURO, "verrò, verrai, verrà, verremo, verrete, verranno")
        check("volere", FUTURO, "vorrò, vorrai, vorrà, vorremo, vorrete, vorranno")
        check("bere", FUTURO, "berrò, berrai, berrà, berremo, berrete, berranno")
        check("rimanere", FUTURO, "rimarrò, rimarrai, rimarrà, rimarremo, rimarrete, rimarranno")
        check("fare", FUTURO, "farò, farai, farà, faremo, farete, faranno")
        check("stare", FUTURO, "starò, starai, starà, staremo, starete, staranno")
        check("dire", FUTURO, "dirò, dirai, dirà, diremo, direte, diranno")
        assertEquals("potrò", forms("potere", FUTURO)[0])
        assertEquals("dovrò", forms("dovere", FUTURO)[0])
        assertEquals("saprò", forms("sapere", FUTURO)[0])
        assertEquals("vedrò", forms("vedere", FUTURO)[0])
        assertEquals("vivrò", forms("vivere", FUTURO)[0])
        assertEquals("terrò", forms("tenere", FUTURO)[0])
        assertEquals("darò", forms("dare", FUTURO)[0])
        assertEquals("uscirò", forms("uscire", FUTURO)[0])
    }

    @Test fun imperfetto() {
        check("essere", IMPERFETTO, "ero, eri, era, eravamo, eravate, erano")
        check("avere", IMPERFETTO, "avevo, avevi, aveva, avevamo, avevate, avevano")
        check("fare", IMPERFETTO, "facevo, facevi, faceva, facevamo, facevate, facevano")
        check("bere", IMPERFETTO, "bevevo, bevevi, beveva, bevevamo, bevevate, bevevano")
        check("dire", IMPERFETTO, "dicevo, dicevi, diceva, dicevamo, dicevate, dicevano")
        check("andare", IMPERFETTO, "andavo, andavi, andava, andavamo, andavate, andavano")
    }

    @Test fun passatoWithEssereAgrees() {
        val andare = VerbCatalog.get("andare").forms.getValue(PASSATO_PROSSIMO)
        assertEquals(listOf("sono andato", "sono andata"), andare[0].variants)
        assertEquals(listOf("è andato", "è andata"), andare[2].variants)
        assertEquals(listOf("siamo andati", "siamo andate"), andare[3].variants)
        assertEquals("sono andati/e", andare[5].display)
        assertEquals("sono stato", forms("essere", PASSATO_PROSSIMO)[0])
        assertEquals("sono stato", forms("stare", PASSATO_PROSSIMO)[0])
        assertEquals("è rimasto", forms("rimanere", PASSATO_PROSSIMO)[2])
        assertEquals("è nato", forms("nascere", PASSATO_PROSSIMO)[2])
        assertEquals("ho fatto", forms("fare", PASSATO_PROSSIMO)[0])
        assertEquals("ho bevuto", forms("bere", PASSATO_PROSSIMO)[0])
        assertEquals("ho letto", forms("leggere", PASSATO_PROSSIMO)[0])
        assertEquals("ho visto", forms("vedere", PASSATO_PROSSIMO)[0])
        assertEquals("ho aperto", forms("aprire", PASSATO_PROSSIMO)[0])
        assertEquals("ho scelto", forms("scegliere", PASSATO_PROSSIMO)[0])
    }

    @Test fun reflexiveVerbs() {
        check("alzarsi", PRESENTE, "mi alzo, ti alzi, si alza, ci alziamo, vi alzate, si alzano")
        check("alzarsi", PASSATO_PROSSIMO, "mi sono alzato, ti sei alzato, si è alzato, ci siamo alzati, vi siete alzati, si sono alzati")
        check("alzarsi", FUTURO, "mi alzerò, ti alzerai, si alzerà, ci alzeremo, vi alzerete, si alzeranno")
        check("svegliarsi", PRESENTE, "mi sveglio, ti svegli, si sveglia, ci svegliamo, vi svegliate, si svegliano")
        check("vestirsi", PRESENTE, "mi vesto, ti vesti, si veste, ci vestiamo, vi vestite, si vestono")
        check("sedersi", PRESENTE, "mi siedo, ti siedi, si siede, ci sediamo, vi sedete, si siedono")
        assertEquals(listOf("vi siete seduti", "vi siete sedute"), VerbCatalog.get("sedersi").forms.getValue(PASSATO_PROSSIMO)[4].variants)
        VerbCatalog.verbs.filter { it.group == VerbGroup.REFLEXIVE }.forEach { assertEquals(it.id, Aux.ESSERE, it.aux) }
    }

    @Test fun catalogIsWellFormed() {
        val ids = VerbCatalog.verbs.map { it.id }
        assertEquals("duplicate verb ids", ids.size, ids.toSet().size)
        assertTrue("expected a decent verb pool", ids.size >= 80)
        VerbCatalog.verbs.forEach { v ->
            Tense.entries.forEach { t ->
                val f = v.forms.getValue(t)
                assertEquals("${v.id} $t", 6, f.size)
                f.flatMap { it.variants }.forEach { s ->
                    assertTrue("${v.id} $t '$s'", s.isNotBlank() && s == s.trim() && !s.contains("  "))
                }
            }
        }
    }
}
