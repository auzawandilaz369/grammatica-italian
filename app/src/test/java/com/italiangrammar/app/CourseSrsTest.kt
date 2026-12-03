package com.italiangrammar.app

import com.italiangrammar.app.data.Exercise
import com.italiangrammar.app.data.course.CourseCatalog
import com.italiangrammar.app.data.isTeaching
import com.italiangrammar.app.logic.CourseSrs
import com.italiangrammar.app.logic.LessonPlan
import com.italiangrammar.app.logic.LessonPlanner
import com.italiangrammar.app.logic.ProgressState
import com.italiangrammar.app.logic.Session
import com.italiangrammar.app.logic.SrsItem
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class CourseSrsTest {
    private val today = LocalDate.of(2026, 12, 10)

    @Test fun serializeParseRoundTripAndTolerance() {
        val it = SrsItem("w:a1u1:come ti chiami?", 3, today.plusDays(4), 2)
        assertEquals(it, SrsItem.parse(it.serialize()))
        assertEquals(SrsItem("w:a1u1:ciao", 2, today, 0), SrsItem.parse("w:a1u1:ciao|2|$today"))   // 3-field form
        assertEquals(6, SrsItem.parse("e:a1u1_s8_01|99|$today|0")!!.box)                               // clamped
        assertNull(SrsItem.parse("garbage"))
        assertNull(SrsItem.parse("x|y|2026-01-01"))
        assertEquals("a1u1", SrsItem("w:a1u1:ciao", 1, today).unitId)
        assertEquals("a1u3", SrsItem("e:a1u3_s9_02", 1, today).unitId)
    }

    @Test fun learningSeedsTomorrowWhenCorrectAndTodayWhenWrong() {
        assertEquals(SrsItem("w:a1u1:ciao", 1, today.plusDays(1), 0), CourseSrs.learn("w:a1u1:ciao", true, today))
        val wrong = CourseSrs.learn("w:a1u1:ciao", false, today)
        assertEquals(today, wrong.due); assertEquals(1, wrong.box); assertEquals(1, wrong.lapses)
    }

    @Test fun correctAnswersPushTheItemFurtherOutEachTime() {
        var item = CourseSrs.learn("x", true, today)
        var day = today.plusDays(1)
        var lastGap = 0L
        repeat(5) {
            item = CourseSrs.review(item, true, day)
            val gap = java.time.temporal.ChronoUnit.DAYS.between(day, item.due)
            assertTrue("gap $gap after $lastGap", gap > lastGap)
            lastGap = gap; day = item.due
        }
        assertEquals(CourseSrs.MAX_BOX, item.box)
        assertEquals(32L, lastGap)
        // box stays at the top
        assertEquals(CourseSrs.MAX_BOX, CourseSrs.review(item, true, day).box)
    }

    @Test fun wrongAnswersMakeTheItemDueSoon() {
        val strong = SrsItem("x", 5, today.plusDays(10), 0)
        val w = CourseSrs.review(strong, false, today)
        assertEquals(3, w.box); assertEquals(today, w.due); assertEquals(1, w.lapses)
        assertEquals(1, CourseSrs.review(SrsItem("x", 1, today, 0), false, today).box)
        // a wrong item shows up as due, a correct one does not
        assertEquals(listOf("x"), CourseSrs.due(listOf(w), today).map { it.id })
        assertTrue(CourseSrs.due(listOf(CourseSrs.review(strong.copy(due = today), true, today)), today).isEmpty())
    }

    @Test fun earlyPracticeOnlyPunishesMistakes() {
        val item = SrsItem("x", 3, today.plusDays(5), 0)
        assertEquals(item, CourseSrs.practiceEarly(item, true, today))
        val bad = CourseSrs.practiceEarly(item, false, today)
        assertEquals(today, bad.due); assertEquals(1, bad.box)
    }

    @Test fun dueAndUpcomingOrdering() {
        val a = SrsItem("a", 3, today.minusDays(2)); val b = SrsItem("b", 1, today.minusDays(2)); val c = SrsItem("c", 1, today)
        val d = SrsItem("d", 4, today.plusDays(1)); val e = SrsItem("e", 2, today.plusDays(9))
        assertEquals(listOf("b", "a", "c"), CourseSrs.due(listOf(a, b, c, d, e), today).map { it.id })
        assertEquals(listOf("e", "d"), CourseSrs.upcoming(listOf(a, b, c, d, e), today).map { it.id })
    }

    @Test fun legacySeedsAreStaggered() {
        val days = (0 until 30).map { CourseSrs.seedLegacy("w$it", 3, it, today).due }.toSet()
        assertEquals(6, days.size)
        assertTrue(days.all { it.isAfter(today) })
        assertEquals(3, CourseSrs.seedLegacy("x", 3, 0, today).box); assertEquals(2, CourseSrs.seedLegacy("x", 1, 0, today).box)
    }

    // ---------------- lesson planning ----------------

    private val u1 = CourseCatalog.unit("a1u1")!!
    private val u2 = CourseCatalog.unit("a1u2")!!

    /** State of a learner who finished all of unit 1's word steps one day ago. */
    private fun learnedUnit1(dueToday: Boolean): ProgressState {
        val ids = u1.chapter.steps.take(u1.vocabSteps).flatMap { it.srs.values }.toSet()
        val srs = ids.mapIndexed { i, id -> id to SrsItem(id, 1 + i % 3, if (dueToday) today.minusDays((i % 3).toLong()) else today.plusDays(2 + (i % 4).toLong())) }.toMap()
        return ProgressState(courseSrs = srs, layout = 2)
    }

    @Test fun noReviewWhenNothingWasLearnedYet() {
        val plan = LessonPlanner.forStep(u1.chapter.steps[0], ProgressState(layout = 2), today)
        assertEquals(u1.chapter.steps[0].exercises, plan.exercises)
        assertEquals(0, plan.reviewCount)
    }

    @Test fun lessonsMixInAboutOneThirdDueReview() {
        val st = u2.chapter.steps[0]
        val q = st.exercises.count { !it.isTeaching }
        val plan = LessonPlanner.forStep(st, learnedUnit1(dueToday = true), today)
        val questions = plan.exercises.count { !it.isTeaching }
        assertEquals(LessonPlanner.mixCount(q), plan.reviewCount)
        assertEquals(q + plan.reviewCount, questions)
        val share = plan.reviewCount / questions.toDouble()
        assertTrue("share $share", share in 0.30..0.36)
        // own exercises untouched and in order
        assertEquals(st.exercises, plan.exercises.filter { it.id !in plan.reviewIds })
        // all review items come from EARLIER lessons (not from the step itself) and are due
        val own = st.srs.values.toSet()
        plan.reviewIds.forEach { id ->
            val item = plan.itemOf.getValue(id)
            assertFalse(id, item in own)
            assertTrue(item, !learnedUnit1(true).courseSrs.getValue(item).due.isAfter(today))
        }
    }

    @Test fun dueItemsComeFirstThenWeakestUpcomingOnesTopUp() {
        val base = learnedUnit1(dueToday = false)
        val ids = base.courseSrs.keys.toList()
        val oneDue = base.copy(courseSrs = base.courseSrs + (ids[0] to base.courseSrs.getValue(ids[0]).copy(due = today)))
        val st = u2.chapter.steps[1]
        val plan = LessonPlanner.forStep(st, oneDue, today)
        assertEquals(LessonPlanner.mixCount(st.exercises.count { !it.isTeaching }), plan.reviewCount)
        assertTrue("the due item is part of the mix", plan.itemOf.filterKeys { it in plan.reviewIds }.values.contains(ids[0]))
        // the rest are the weakest (lowest box) not-yet-due items
        val rest = plan.itemOf.filterKeys { it in plan.reviewIds }.values.filter { it != ids[0] }.map { base.courseSrs.getValue(it).box }
        assertTrue(rest.all { it == base.courseSrs.values.minOf { x -> x.box } })
    }

    @Test fun reviewNeverSplitsATeachCardFromItsPractice() {
        val plan = LessonPlanner.forStep(u2.chapter.steps[1], learnedUnit1(true), today)
        val ex = plan.exercises
        ex.forEachIndexed { i, e ->
            if (e is Exercise.Teach) {
                val next = ex.drop(i + 1).firstOrNull { it !is Exercise.Teach }
                assertNotNull(next)
                assertFalse("review right after teach card $i", next!!.id in plan.reviewIds)
            }
        }
        assertTrue("review is spread, not one block", plan.exercises.indices.filter { plan.exercises[it].id in plan.reviewIds }.let { it.last() - it.first() > plan.reviewCount })
    }

    @Test fun sentenceStepsGetEvenlyInterleavedReview() {
        val st = u2.chapter.steps[u2.vocabSteps]
        val plan = LessonPlanner.forStep(st, learnedUnit1(true), today)
        assertTrue(plan.reviewCount in 5..8)
        val pos = plan.exercises.indices.filter { plan.exercises[it].id in plan.reviewIds }
        // not all at the start or the end
        assertTrue(pos.first() > 0 || plan.exercises.first() is Exercise.Note)
        assertTrue(pos.last() < plan.exercises.lastIndex)
        // notes stay in front
        assertTrue(plan.exercises.takeWhile { it is Exercise.Note }.size >= 2)
    }

    @Test fun reviewExercisesOnlyUseLearnedWordsAndRotateForms() {
        val s = learnedUnit1(true)
        val forms = mutableSetOf<String>()
        s.courseSrs.values.filter { it.isWord }.forEach { item ->
            val ex = LessonPlanner.exerciseFor(item, s)!!
            forms += ex::class.simpleName!!
            val ref = CourseCatalog.wordItems.getValue(item.id)
            when (ex) {
                is Exercise.Choice -> assertTrue(ex.answer == ref.word.de || ex.answer == ref.word.it)
                is Exercise.Listen -> assertEquals(ref.word.it, ex.spoken)
                is Exercise.Transform -> assertEquals(ref.word.it, ex.answers[0])
                else -> error("unexpected")
            }
            // distractors are words the learner has seen
            val learned = s.courseSrs.keys.mapNotNull { CourseCatalog.wordItems[it]?.word }
            val texts = learned.flatMap { listOf(it.it, it.de) }.toSet()
            when (ex) { is Exercise.Choice -> ex.options.forEach { o -> assertTrue(o, o in texts) }; is Exercise.Listen -> ex.options.forEach { o -> assertTrue(o, o in texts) }; else -> {} }
        }
        assertTrue(forms.toString(), forms.containsAll(setOf("Choice", "Listen", "Transform")))
        // the same word is asked differently after a lapse
        val item = s.courseSrs.values.first { it.isWord && CourseCatalog.wordItems.getValue(it.id).word.let { w -> w.de.none { c -> c == '/' } } }
        val e1 = LessonPlanner.exerciseFor(item, s)!!
        val e2 = LessonPlanner.exerciseFor(item.copy(lapses = item.lapses + 1), s)!!
        assertTrue(e1.id != e2.id)
    }

    @Test fun reviewRoundHoldsOnlyDueItemsOldestFirstMax15() {
        val s = learnedUnit1(dueToday = true)
        val plan = LessonPlanner.forReview(s, today)
        assertEquals(LessonPlanner.REVIEW_ROUND, plan.exercises.size)
        val dues = plan.exercises.map { s.courseSrs.getValue(plan.itemOf.getValue(it.id)).due }
        assertEquals(dues.sorted(), dues)
        assertTrue(plan.exercises.none { it.isTeaching })
        assertEquals(s.courseSrs.size, LessonPlanner.dueCount(s, today))
        assertEquals(0, LessonPlanner.dueCount(learnedUnit1(false), today))
        assertTrue(LessonPlanner.forReview(learnedUnit1(false), today).exercises.isEmpty())
    }

    @Test fun outcomesUpdateTheSchedule() {
        // learning step: item with three exercises is only "correct" when all were right the first time
        val st = u1.chapter.steps[0]
        val plan = LessonPlanner.forStep(st, ProgressState(layout = 2), today)
        val word = st.srs.values.first { it.startsWith("w:") }
        val exIds = st.srs.filterValues { it == word }.keys
        val allRight = st.srs.keys.associateWith { true }
        val s1 = LessonPlanner.applyOutcomes(emptyMap(), plan, allRight, today)
        assertEquals(CourseSrs.learn(word, true, today), s1[word])
        val oneWrong = allRight + (exIds.first() to false)
        val s2 = LessonPlanner.applyOutcomes(emptyMap(), plan, oneWrong, today)
        assertEquals(today, s2.getValue(word).due)
        assertEquals(today.plusDays(1), s2.values.first { it.id != word }.due)
        // replaying the learning step later: correct answers don't touch, mistakes drop the item
        val later = today.plusDays(3)
        val s3 = LessonPlanner.applyOutcomes(s1, plan, allRight, later)
        assertEquals(s1, s3)
        val s4 = LessonPlanner.applyOutcomes(s1, plan, oneWrong, later)
        assertEquals(later, s4.getValue(word).due)
        // review of a due item: correct -> up, wrong -> down
        val due = SrsItem(word, 3, today, 0)
        val rp = LessonPlan(emptyList(), mapOf("r1" to word), setOf("r1"))
        assertEquals(4, LessonPlanner.applyOutcomes(mapOf(word to due), rp, mapOf("r1" to true), today).getValue(word).box)
        assertEquals(1, LessonPlanner.applyOutcomes(mapOf(word to due), rp, mapOf("r1" to false), today).getValue(word).box)
        // unknown exercise ids are ignored
        assertEquals(s1, LessonPlanner.applyOutcomes(s1, plan, mapOf("nope" to false), today))
    }

    // ---------------- session ----------------

    @Test fun sessionIgnoresTeachingCardsAndUnscoredReview() {
        data class It(val k: String, val kind: Char)
        val items = listOf(It("t1", 't'), It("q1", 'q'), It("r1", 'r'), It("q2", 'q'))
        val s = Session(items, { it.k }, free = { it.kind == 't' }, scored = { it.kind != 'r' })
        assertEquals(2, s.total)
        s.answer(true); s.next()                 // teach card
        assertEquals(0, s.xp)
        s.answer(true); s.next()                 // q1 right
        s.answer(false); s.next()                // review wrong (first try) -> comes back
        s.answer(true); s.next()                 // q2 right
        assertEquals("r1", s.current!!.k)
        s.answer(true); s.next()
        assertTrue(s.isFinished)
        assertEquals(1.0, s.ratio, 0.0)           // review mistake does not hurt the step score
        assertEquals(mapOf("q1" to true, "r1" to false, "q2" to true), s.outcomes)
        assertEquals(1f, s.progress, 0f)
    }
}
