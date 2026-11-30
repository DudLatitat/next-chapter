package com.dudlatitat.nextchapter.data

import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PathTest {
    @Test fun packsAreWellFormed() {
        assertEquals("unique pack ids", Path.packs.size, Path.packs.map { it.id }.toSet().size)
        for (p in Path.packs) {
            assertEquals(p.id, 5, p.items.size)
            assertTrue(p.id, p.turns.size >= 4)
            for (item in p.items) {
                assertTrue(item.hanzi, item.pinyin.isNotBlank() && item.english.isNotBlank())
                assertEquals("pinyin syllables match characters: ${item.hanzi}", Path.norm(item.hanzi).length, Pinyin.syllablesIn(item.pinyin).size)
            }
            // Every answer is something you've learned by the end of this pack.
            val known = Path.packs.takeWhile { it.id != p.id }.flatMap { it.items } + p.items
            for (turn in p.turns) {
                assertTrue(turn.prompt, turn.answers.isNotEmpty())
                assertTrue("${p.id}: ${turn.prompt}", turn.answers.all { a -> known.any { it.hanzi == a.hanzi } })
                assertEquals("speaker line pinyin: ${turn.hanzi}", Path.norm(turn.hanzi).length, Pinyin.syllablesIn(turn.pinyin).size)
            }
            // Each pack's conversation uses every item it teaches at least once.
            assertTrue(p.id, p.items.all { item -> p.turns.any { t -> t.answers.any { it.hanzi == item.hanzi } } })
        }
        assertEquals("each phrase taught once", Path.items.size, Path.packs.sumOf { it.items.size })
    }

    @Test fun judging() {
        val turn = Path.packs.first { it.id == "feel" }.turns.last() // "我想你了" → 我想你 / 我也是
        val known = Path.known(AppState(), Path.packs.first { it.id == "feel" })
        assertEquals(Path.Heard.RIGHT, Path.judge("我想你", turn, known).first)
        assertEquals(Path.Heard.RIGHT, Path.judge("我也是", turn, known).first)
        assertEquals(Path.Heard.OTHER, Path.judge("我很累", turn, known).first)
        assertEquals(Path.Heard.NOTHING, Path.judge("", turn, known).first)
        assertEquals(Path.Heard.CLOSE, Path.judge("我", turn, known).first)
        assertEquals(1f, Path.similarity("你好", "你好！"), 0.001f)
    }

    @Test fun tapChoicesHaveExactlyOneRight() {
        val p = Path.packs.first { it.id == "yesno" }
        val known = Path.known(AppState(), p)
        repeat(20) { seed ->
            for (turn in p.turns) {
                val c = Path.choices(turn, known, Random(seed))
                assertEquals(3, c.size)
                assertEquals(1, c.count { ch -> turn.answers.any { Path.norm(it.hanzi) == Path.norm(ch.hanzi) } })
            }
        }
    }

    @Test fun finishingAddsReviewsAndKeepsProgress() {
        val d = 500L
        val existing = Card(id = "daily:谢谢", hanzi = "谢谢", pinyin = "xièxie", english = "Thanks", deck = "daily", firstSeen = 10, due = 600, interval = 30, reps = 6)
        val fresh = Card(id = "daily:你好", hanzi = "你好", pinyin = "nǐ hǎo", english = "Hi", deck = "daily")
        val s0 = AppState(cards = listOf(existing, fresh))
        assertEquals("hello", Path.next(s0)!!.id)
        val s = Path.finish(s0, Path.packs.first(), d)
        assertEquals("your progress on 谢谢 is kept", existing, s.cards.first { it.id == "daily:谢谢" })
        assertEquals(d + 1, s.cards.first { it.id == "daily:你好" }.due)
        assertTrue(s.cards.any { it.id == "path:不客气" && it.firstSeen == d && it.due == d + 1 })
        assertEquals(5, s.cards.size)
        assertEquals("yesno", Path.next(s)!!.id)
        assertTrue(Path.doneToday(s, d))
        assertFalse(Path.doneToday(s, d + 1))
        assertEquals("finishing again changes nothing", s.cards, Path.finish(s, Path.packs.first(), d + 3).cards)
    }

    @Test fun pathModePausesNewPhrasesFromDecks() {
        val deckCard = Card(id = "daily:x", hanzi = "这", pinyin = "zhè", english = "this", deck = "daily")
        val mine = Card(id = "mine:y", hanzi = "那", pinyin = "nà", english = "that", deck = "mine", custom = true)
        val s = AppState(cards = listOf(deckCard, mine))
        assertEquals(listOf("mine:y"), Srs.queue(s, 100).map { it.id })
        assertEquals(2, Srs.queue(s.copy(pathMode = false), 100).size)
        assertNull(Path.next(s.copy(pathDone = Path.packs.associate { it.id to 1L })))
    }
}

class PathDayTest {
    @Test fun todaysPlayIsTheNextPack() {
        val d = 300L
        val s = AppState()
        val play = DayPlan.today(s, d).items.first { it.kind == DayPlan.Kind.PLAY }
        assertEquals("path", play.tool)
        assertFalse(play.done)
        assertTrue(play.title.contains(Path.packs.first().title))
        val after = Path.finish(s, Path.packs.first(), d)
        assertTrue("done once today's pack is finished", DayPlan.today(after, d).items.first { it.kind == DayPlan.Kind.PLAY }.done)
        assertEquals("next day, the next pack", "path", DayPlan.today(after, d + 1).items.first { it.kind == DayPlan.Kind.PLAY }.tool)
        assertTrue(DayPlan.today(after, d + 1).items.first { it.kind == DayPlan.Kind.PLAY }.title.contains(Path.packs[1].title))
    }
}
