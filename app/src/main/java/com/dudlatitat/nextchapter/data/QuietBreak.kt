package com.dudlatitat.nextchapter.data

/**
 * 安静练习 · A quiet break at work: practice without making a sound. Five path phrases asked
 * English first (you say them in your head or whisper, then check), then a short Spot round.
 * Also decides when "work mode" is on. Pure, tested in QuietBreakTest.
 */
object QuietBreak {
    const val SIZE = 5

    /**
     * Work mode: the app saw you arrive at work (Places), or, without places set up, a weekday
     * (not a day off) between an hour after you wake and half an hour before home time.
     */
    fun workMode(s: AppState, day: Long = today(), now: Int): Boolean {
        if (Places.atWork(s, day, now)) return true
        if (s.placesOn) return false
        val dow = java.time.LocalDate.ofEpochDay(day).dayOfWeek
        if (dow == java.time.DayOfWeek.SATURDAY || dow == java.time.DayOfWeek.SUNDAY) return false
        if (Routine.dayOff(s.daysOff, day) != null) return false
        return now >= s.wakeMinutes + 60 && now < s.homeMinutes - 30
    }

    /**
     * Today's quiet five: path phrases you've learned that are due first, then the ones you
     * reviewed longest ago. Empty before your first pack.
     */
    fun pick(s: AppState, day: Long = today(), n: Int = SIZE): List<Card> {
        val pathIds = Path.items.map { Path.norm(it.hanzi) }.toSet()
        val learned = s.cards.filter { !it.isNew && Path.norm(it.hanzi) in pathIds }
        val due = learned.filter { it.due <= day }.sortedBy { it.due }
        val rest = learned.filter { it.due > day }.sortedBy { it.last ?: 0 }
        return (due + rest).take(n)
    }

    /** One line for the card on Today: "5 phrases · 1 Spot round · about 3 min". */
    fun line(s: AppState, day: Long = today()): String? {
        val n = pick(s, day).size
        if (n == 0) return null
        return "$n phrases you've learned · then Spot the character · about 3 min"
    }
}
