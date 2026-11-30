package com.dudlatitat.nextchapter.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class QuietBreakTest {
    private val monday = java.time.LocalDate.of(2026, 11, 30).toEpochDay()
    private val saturday = java.time.LocalDate.of(2026, 12, 5).toEpochDay()

    @Test fun workModeWithoutPlaces() {
        val s = AppState(wakeMinutes = 6 * 60 + 30, homeMinutes = 17 * 60 + 30, placesOn = false)
        assertTrue(QuietBreak.workMode(s, monday, 11 * 60))
        assertFalse("too early", QuietBreak.workMode(s, monday, 7 * 60))
        assertFalse("almost home time", QuietBreak.workMode(s, monday, 17 * 60 + 10))
        assertFalse("weekend", QuietBreak.workMode(s, saturday, 11 * 60))
    }

    @Test fun picksLearnedPathPhrasesDueFirst() {
        val d = 100L
        assertTrue(QuietBreak.pick(AppState(), d).isEmpty())
        assertNull(QuietBreak.line(AppState(), d))
        val s0 = Path.finish(Path.finish(AppState(), Path.packs[0], d - 5), Path.packs[1], d - 4)
        val s = s0.copy(cards = s0.cards.map { if (it.hanzi == "谢谢") it.copy(due = d - 10) else it })
        val pick = QuietBreak.pick(s, d)
        assertEquals(5, pick.size)
        assertEquals("due first", "谢谢", pick.first().hanzi)
        assertTrue(QuietBreak.line(s, d)!!.startsWith("5 phrases"))
    }
}
