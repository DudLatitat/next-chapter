package com.dudlatitat.nextchapter.data

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CharactersTest {
    private fun card(id: String, h: String, reps: Int = 2) = Card(id = id, hanzi = h, pinyin = "p", english = "e", deck = "daily", reps = reps, firstSeen = 1, due = 5, interval = 3)
    private val s = AppState(cards = listOf(card("a", "你好"), card("b", "你好吗？"), card("c", "谢谢你"), card("d", "我想你"), card("e", "好吃")))

    @Test fun pathIsMostUsedFirst() {
        assertEquals("你", Characters.path(s).first()) // in 4 phrases
        assertEquals(4, Characters.counts(s)["你"])
        assertEquals("谢 counts once per phrase", 1, Characters.counts(s)["谢"])
        assertTrue(Characters.coverage(s, 1) in 1..99)
        assertEquals(100, Characters.coverage(s, 99))
        assertTrue(Characters.headline(s)!!.contains("%"))
        assertNull(Characters.headline(AppState()))
    }

    @Test fun oneNewCharacterADay() {
        val d = 100L
        assertEquals("你", Characters.today(s, d))
        val learned = s.copy(charsLearned = mapOf("你" to d))
        assertNull("one a day", Characters.today(learned, d))
        assertEquals("你", Characters.learnedToday(learned, d))
        assertEquals("好", Characters.today(learned, d + 1))
        assertTrue(Characters.learnedCoverage(learned) > 0)
    }

    @Test fun spotRoundsAreFair() {
        val r = Characters.round(s, 10, Random(2))
        assertTrue(r.isNotEmpty())
        for (q in r) {
            assertEquals(4, q.options.size)
            assertEquals(4, q.options.toSet().size)
            assertTrue(q.answer in q.options)
            assertEquals(q.answer, q.hanzi[q.index].toString())
            assertTrue(q.shown.contains("＿"))
        }
        assertTrue("look-alikes come first as options", Characters.alikes("己").containsAll(listOf("已", "巳")))
        assertEquals(Characters.pairKey("己", "已"), Characters.pairKey("已", "己"))
        assertTrue(Characters.lookAlikes.all { it.size == it.toSet().size })
        // Parts make look-alikes too: 妈 and 吗 share 马.
        val parts = mapOf("妈" to listOf("女", "马"), "吗" to listOf("口", "马"), "你" to listOf("亻", "尔"))
        assertEquals(listOf("吗"), Characters.sharingParts("妈", listOf("妈", "吗", "你"), { parts[it].orEmpty() }))
    }
}
