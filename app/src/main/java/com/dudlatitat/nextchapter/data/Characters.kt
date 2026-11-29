package com.dudlatitat.nextchapter.data

import kotlin.random.Random

/**
 * 汉字 Characters: a path through the characters in YOUR phrases, most useful first (the ones
 * that appear in the most phrases), one new one a day, with how much of your phrases they cover.
 * Plus Spot the character: a phrase with one character blanked, pick it from look-alikes.
 * Pure, tested in CharactersTest.
 */
object Characters {
    fun isHan(c: Char) = c in '一'..'鿿'

    /** Each character → in how many of your phrases it appears (each phrase counts once). */
    fun counts(s: AppState): Map<String, Int> {
        val m = linkedMapOf<String, Int>()
        s.cards.forEach { card -> card.hanzi.filter(::isHan).toSet().forEach { c -> m[c.toString()] = (m[c.toString()] ?: 0) + 1 } }
        return m
    }

    /** Your characters, most phrases first (ties keep the order you met them). */
    fun path(s: AppState): List<String> = counts(s).entries.sortedByDescending { it.value }.map { it.key }

    /** Share (0–100) of all character uses in your phrases that the first [n] of the path cover. */
    fun coverage(s: AppState, n: Int): Int {
        val c = counts(s)
        val total = c.values.sum()
        if (total == 0) return 0
        return path(s).take(n).sumOf { c.getValue(it) } * 100 / total
    }

    /** Share (0–100) of character uses covered by what you've learned. */
    fun learnedCoverage(s: AppState): Int {
        val c = counts(s)
        val total = c.values.sum()
        if (total == 0) return 0
        return s.charsLearned.keys.sumOf { c[it] ?: 0 } * 100 / total
    }

    /** Today's character: the first on the path you haven't learned (null if you learned one today, or all). */
    fun today(s: AppState, day: Long = today()): String? =
        if (s.charsLearned.values.any { it == day }) null else path(s).firstOrNull { it !in s.charsLearned }

    /** The character you learned today, if any. */
    fun learnedToday(s: AppState, day: Long = today()): String? = s.charsLearned.entries.firstOrNull { it.value == day }?.key

    /** "These 20 cover 58% of your phrases" (null with no phrases). */
    fun headline(s: AppState): String? {
        val n = minOf(20, path(s).size)
        if (n == 0) return null
        return "Your top $n characters make up ${coverage(s, n)}% of your phrases"
    }

    /** Your phrases that use a character (for "seen in"). */
    fun usedIn(s: AppState, c: String, max: Int = 3): List<Card> = s.cards.filter { c in it.hanzi }.sortedByDescending { it.reps }.take(max)

    // ---- Spot the character ----

    /** Characters that are easy to mix up by shape. Each group is a set of look-alikes. */
    val lookAlikes: List<List<String>> = listOf(
        listOf("己", "已", "巳"), listOf("人", "入", "八"), listOf("土", "士", "干"), listOf("未", "末", "本"),
        listOf("买", "卖"), listOf("天", "夫", "大", "太"), listOf("日", "目", "白", "自"), listOf("王", "玉", "主"),
        listOf("问", "间", "们"), listOf("住", "往", "任"), listOf("休", "体", "什"), listOf("找", "我", "伐"),
        listOf("午", "牛", "年"), listOf("千", "干", "于"), listOf("贝", "见", "页"), listOf("力", "刀", "万"),
        listOf("今", "令", "会"), listOf("东", "车", "乐"), listOf("吃", "吧", "叫"), listOf("说", "话", "谁"),
        listOf("很", "跟", "根"), listOf("的", "约", "钓"), listOf("么", "公", "去"),
        listOf("里", "黑", "果"), listOf("的", "白", "百"), listOf("口", "日", "田"), listOf("儿", "几", "九"),
        listOf("末", "米", "来"), listOf("妈", "吗", "码"), listOf("你", "他", "们"), listOf("想", "相", "息"),
    ).map { it.distinct() }.filter { it.size >= 2 }

    /** The look-alikes for a character (its groups merged), without itself. */
    fun alikes(c: String): List<String> = lookAlikes.filter { c in it }.flatten().distinct().filter { it != c }

    data class Spot(val cardId: String, val hanzi: String, val pinyin: String, val english: String, val index: Int, val answer: String, val options: List<String>) {
        /** The phrase with the character blanked: 你好 → 你＿ */
        val shown: String get() = hanzi.substring(0, index) + "＿" + hanzi.substring(index + 1)
    }

    /**
     * A round of up to [n]: phrases you've studied, one character blanked, four options. Prefers
     * characters with look-alikes (and pairs you've mixed up before); fills options from your own
     * characters so they're plausible.
     */
    fun round(s: AppState, n: Int = 10, random: Random = Random.Default, similar: (String) -> List<String> = { emptyList() }): List<Spot> {
        val pool = s.cards.filter { !it.isNew && it.hanzi.count(::isHan) >= 2 }.ifEmpty { s.cards.filter { it.hanzi.count(::isHan) >= 2 } }
        val mine = path(s)
        val missed = s.lookAlikeMisses.keys.flatMap { it.split("|") }.toSet()
        // Look-alikes: the hand-made groups first, then characters that share a part (from the anatomy data).
        fun like(c: String) = (alikes(c) + similar(c)).distinct().filter { it != c }
        fun score(c: String) = (if (c in missed) 4 else 0) + (if (like(c).isNotEmpty()) 2 else 0) + random.nextInt(2)
        return pool.shuffled(random).mapNotNull { card ->
            val idx = card.hanzi.indices.filter { isHan(card.hanzi[it]) }.maxByOrNull { score(card.hanzi[it].toString()) } ?: return@mapNotNull null
            val ans = card.hanzi[idx].toString()
            val wrong = (alikes(ans).shuffled(random) + similar(ans).filter { it != ans }.shuffled(random) + mine.filter { it != ans && it !in card.hanzi }.shuffled(random)).distinct().take(3)
            if (wrong.size < 3) return@mapNotNull null
            Spot(card.id, card.hanzi, card.pinyin, card.english, idx, ans, (wrong + ans).shuffled(random))
        }.sortedByDescending { if (it.answer in missed) 1 else 0 }.take(n)
    }

    /** Characters in [among] that share a part with [c], using each character's parts. */
    fun sharingParts(c: String, among: List<String>, parts: (String) -> List<String>): List<String> {
        val mine = parts(c).toSet()
        if (mine.isEmpty()) return emptyList()
        return among.filter { it != c && parts(it).any { p -> p in mine } }
    }

    /** Key for a mix-up between two characters (order doesn't matter). */
    fun pairKey(a: String, b: String) = listOf(a, b).sorted().joinToString("|")
}
