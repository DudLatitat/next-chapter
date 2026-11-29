package com.dudlatitat.nextchapter.data

/**
 * The A+ exam plan, worked out from the exam date: how many new cards a day see every card at
 * least a week before the exam (the last week is for review and practice tests), whether your
 * cards-a-day setting already does that, and how ready you are now. Pure, tested in ExamPlanTest.
 */
object ExamPlan {
    data class Plan(val daysLeft: Long, val newPerDay: Int, val onTrack: Boolean, val readyPct: Int, val unseen: Int) {
        /** One calm line for the A+ card. */
        val line: String get() = when {
            unseen == 0 -> "Every card seen ✓ · reviews and Sunday tests from here"
            onTrack -> "On track: every card seen a week early · tests on Sundays"
            else -> "$newPerDay new a day sees every card a week early"
        }
    }

    /** Review buffer before the exam: the last week is for review and practice tests only. */
    const val BUFFER_DAYS = 7

    fun of(s: AppState, day: Long = today(), total: Int = APlus.deck(s).size): Plan? {
        val exam = APlus.examDate(s)?.let { runCatching { java.time.LocalDate.parse(it).toEpochDay() }.getOrNull() } ?: return null
        val left = exam - day
        if (left < 0) return null
        val ids = APlus.deck(s).map { it.id }.toSet()
        val seen = s.aplus.count { it.id in ids && it.firstSeen != null }
        val unseen = (total - seen).coerceAtLeast(0)
        val days = (left - BUFFER_DAYS).coerceAtLeast(1)
        val need = if (unseen == 0) 0 else ((unseen + days - 1) / days).toInt().coerceIn(1, 30)
        val known = s.aplus.count { it.id in ids && it.interval >= 7 }
        return Plan(left, need, need <= s.aplusPerDay, if (total == 0) 0 else known * 100 / total, unseen)
    }

    /** The day you'll have seen every card at your cards-a-day pace (today if you already have). */
    fun seenBy(s: AppState, day: Long = today()): Long {
        val ids = APlus.deck(s).map { it.id }.toSet()
        val unseen = (ids.size - s.aplus.count { it.id in ids && it.firstSeen != null }).coerceAtLeast(0)
        val perDay = s.aplusPerDay.coerceAtLeast(1)
        return day + (unseen + perDay - 1) / perDay
    }

    /** Average of your last 3 Quick 20s on this core, or null before any. */
    fun testAverage(s: AppState, core: Int = APlus.core(s)): Int? =
        s.tests.filter { it.core == core && it.mode == "quick" && it.total > 0 }.takeLast(3)
            .takeIf { it.isNotEmpty() }?.let { l -> l.sumOf { it.score * 100 / it.total } / l.size }

    /** One forward-looking line: "Every card seen by Jan 9 · tests avg 72% (pass ~75%)". */
    fun forecast(s: AppState, day: Long = today()): String? {
        val by = seenBy(s, day)
        val seen = if (by <= day) "Every card seen ✓" else "Every card seen by ${Road.short(by)} at ${s.aplusPerDay} a day"
        val avg = testAverage(s)?.let { " · tests avg $it%" + if (it >= 75) " ✓" else " (pass ~75%)" } ?: ""
        return if (!APlus.started(s) && avg.isEmpty()) null else seen + avg
    }
}
