package com.italiangrammar.app

import com.italiangrammar.app.data.Tense
import com.italiangrammar.app.data.VerbCatalog
import com.italiangrammar.app.data.VerbGroup
import com.italiangrammar.app.logic.ConjQuestion
import com.italiangrammar.app.logic.ConjQuiz
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.random.Random

class ConjQuizTest {
    @Test fun poolRespectsGroupsAndTenses() {
        val pool = ConjQuiz.pool(VerbCatalog.verbs, setOf(VerbGroup.IRREGULAR), setOf(Tense.FUTURO))
        assertTrue(pool.isNotEmpty())
        assertTrue(pool.all { it.first.group == VerbGroup.IRREGULAR && it.second == Tense.FUTURO })
    }

    @Test fun questionsAreUnique() {
        val pool = ConjQuiz.pool(VerbCatalog.verbs, VerbGroup.entries, Tense.entries)
        val qs = ConjQuiz.questions(pool, 25, Random(1))
        assertEquals(25, qs.size)
        assertEquals(25, qs.map { it.key }.toSet().size)
    }

    @Test fun blitzOptionsAreUnambiguous() {
        val r = Random(7)
        VerbCatalog.verbs.forEach { v ->
            Tense.entries.forEach { t ->
                (0..5).forEach { p ->
                    val q = ConjQuestion(v, t, p)
                    val opts = ConjQuiz.options(q, r)
                    assertEquals("${q.key} $opts", 4, opts.size)
                    assertEquals(4, opts.toSet().size)
                    assertEquals(1, opts.count { it in q.accepted })
                    assertTrue(q.form.main in opts)
                }
            }
        }
    }
}
