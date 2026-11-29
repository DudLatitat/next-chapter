package com.dudlatitat.nextchapter.data

/**
 * Exam day: the evening before, the day itself, and the few days after (until you say how it
 * went), worked out from the cert dates on Career path. Pure, tested in ExamDayTest.
 */
object ExamDay {
    enum class Phase { EVE, DAY, AFTER }
    data class Moment(val cert: CertStep, val name: String, val phase: Phase, val date: Long)

    /** What to bring and do, CompTIA-style (Pearson VUE test centre or online). */
    val checklist = listOf(
        "Photo ID (check the name matches your booking)",
        "Confirmation email: time and place, or online check-in 30 min early",
        "Leave so you arrive 15 minutes early",
        "Water and a snack for after",
    )

    /** One calm tactic per phase. */
    fun tip(phase: Phase): String = when (phase) {
        Phase.EVE -> "Light review only tonight, then sleep. What you know is already there."
        Phase.DAY -> "Do the performance-based questions last if they slow you: flag, move on, come back."
        Phase.AFTER -> "Whatever the score, you studied for this. 你很棒."
    }

    /** The nearest exam that's tomorrow, today, or up to 3 days ago and not marked passed. */
    fun now(s: AppState, day: Long = today()): Moment? =
        Career.certs(s).filter { Career.effective(s, it) != "passed" }.mapNotNull { c ->
            val d = parseDate(Career.dateOf(s, c))?.toEpochDay() ?: return@mapNotNull null
            val phase = when (d - day) { 1L -> Phase.EVE; 0L -> Phase.DAY; -1L, -2L, -3L -> Phase.AFTER; else -> null } ?: return@mapNotNull null
            Moment(c, c.name.substringBefore(" ("), phase, d)
        }.minByOrNull { kotlin.math.abs(it.date - day) }
}
