package com.dudlatitat.nextchapter.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlacementTest {
    @Test fun sentencesRiseAndMatchPinyin() {
        val lens = Placement.sentences.map { it.syllables }
        assertEquals(20, lens.size)
        assertEquals(4, lens.first()); assertEquals(18, lens.last())
        assertTrue("never gets shorter", lens.zipWithNext().all { (a, b) -> b >= a })
        for (s in Placement.sentences) assertEquals(s.hanzi, s.syllables, Pinyin.syllablesIn(s.pinyin).size)
        assertEquals(Placement.sentences.size, Placement.sentences.map { it.id }.toSet().size)
    }

    @Test fun scoringScale() {
        val t = "我下个月要去成都看她"
        assertEquals(4, Placement.score("我下个月要去成都看她", t))
        assertEquals(3, Placement.score("我下个月去成都看她", t)) // 9/10
        assertEquals(2, Placement.score("下个月去成都", t)) // 6/10
        assertEquals(1, Placement.score("成都", t))
        assertEquals(0, Placement.score("", t))
        assertEquals(0, Placement.score("你好", t))
    }

    @Test fun spanTotalAndChange() {
        val ids = Placement.sentences.map { it.id }
        val first = PlacementResult(1, ids.take(6).associateWith { 4 } + ids.drop(6).associateWith { 1 }, freeChars = 40, freeVoiced = 60)
        val later = PlacementResult(60, ids.take(12).associateWith { 4 } + ids.drop(12).associateWith { 2 }, freeChars = 150, freeVoiced = 90)
        assertEquals(6 * 4 + 14, Placement.total(first))
        assertEquals(6, Placement.span(first))
        assertEquals(9, Placement.span(later))
        assertEquals(40, Placement.rate(first))
        assertNull(Placement.change(listOf(first)))
        assertTrue(Placement.change(listOf(first, later))!!.startsWith("+"))
    }

    @Test fun reviewLogRecordsHowAndGap() {
        val c = Card(id = "a", hanzi = "你好", pinyin = "nǐ hǎo", english = "hi", deck = "daily", firstSeen = 1, last = 5, interval = 3, due = 8, reps = 2)
        val s = CardEdits.grade(AppState(cards = listOf(c)), "a", Grade.AGAIN, 10, how = "say")
        val e = s.reviewLog.single()
        assertEquals(ReviewEvent(10, "a", 0, "say", 5, 3), e)
        val t = CardEdits.logTalk(s, "a", true, 11)
        assertEquals("talk", t.reviewLog.last().how)
        assertEquals("talk answers don't change the card", s.cards, t.cards)
    }
}
