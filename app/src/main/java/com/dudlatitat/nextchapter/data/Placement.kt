package com.dudlatitat.nextchapter.data

/**
 * 水平测试 · Placement test, for measuring progress over time (a baseline, then the same test
 * again later). Two parts:
 *  1. Elicited imitation: 20 sentences of rising length (4 → 18 syllables), heard once, repeated
 *     after a short pause. Repeating a sentence you can't parse is hard, so the longest sentence
 *     you repeat well tracks how much Chinese you can hold in your head at once.
 *  2. Free speech: 2 minutes of "tell me about your day".
 * Scoring is automatic (the offline recognizer vs the sentence) on a 0–4 scale modelled on
 * Ortega's elicited-imitation rubric; it's an approximation, so the recordings are also saved
 * for a human (or another recognizer) to rescore. Pure, tested in PlacementTest.
 */
object Placement {
    data class Sentence(val id: String, val hanzi: String, val pinyin: String, val english: String) {
        val syllables: Int get() = Path.norm(hanzi).length
    }

    private fun s(id: String, h: String, p: String, e: String) = Sentence("ei$id", h, p, e)

    /** Ordered by length. Everyday topics; not personal. Version 1: keep it fixed so retests compare. */
    val sentences: List<Sentence> = listOf(
        s("01", "我想喝水", "wǒ xiǎng hē shuǐ", "I'd like some water"),
        s("02", "今天很冷", "jīntiān hěn lěng", "It's cold today"),
        s("03", "我明天上班", "wǒ míngtiān shàngbān", "I work tomorrow"),
        s("04", "这个多少钱？", "zhège duōshao qián?", "How much is this?"),
        s("05", "我今天有点累", "wǒ jīntiān yǒudiǎn lèi", "I'm a bit tired today"),
        s("06", "她在家看电视", "tā zài jiā kàn diànshì", "She's at home watching TV"),
        s("07", "你晚上想吃什么？", "nǐ wǎnshang xiǎng chī shénme?", "What do you want to eat tonight?"),
        s("08", "我们去哪里吃饭？", "wǒmen qù nǎli chī fàn?", "Where shall we go to eat?"),
        s("09", "我们周末去公园吧", "wǒmen zhōumò qù gōngyuán ba", "Let's go to the park this weekend"),
        s("10", "我每天早上喝咖啡", "wǒ měitiān zǎoshang hē kāfēi", "I drink coffee every morning"),
        s("11", "你昨天晚上几点睡觉？", "nǐ zuótiān wǎnshang jǐ diǎn shuìjiào?", "What time did you go to bed last night?"),
        s("12", "她说得太快，我听不懂", "tā shuō de tài kuài, wǒ tīng bu dǒng", "She speaks too fast; I can't understand"),
        s("13", "我下个月要去成都看她", "wǒ xià ge yuè yào qù Chéngdū kàn tā", "I'm going to Chengdu to see her next month"),
        s("14", "这家饭馆的菜特别好吃", "zhè jiā fànguǎn de cài tèbié hǎochī", "This restaurant's food is really good"),
        s("15", "你可以帮我看一下这个吗？", "nǐ kěyǐ bāng wǒ kàn yíxià zhège ma?", "Could you take a look at this for me?"),
        s("16", "如果明天下雨，我们就不去了", "rúguǒ míngtiān xià yǔ, wǒmen jiù bú qù le", "If it rains tomorrow, we won't go"),
        s("17", "我每天下班以后都学一点中文", "wǒ měitiān xiàbān yǐhòu dōu xué yìdiǎn Zhōngwén", "Every day after work I study a little Chinese"),
        s("18", "她妈妈做的四川菜比饭馆的还好吃", "tā māma zuò de Sìchuān cài bǐ fànguǎn de hái hǎochī", "Her mom's Sichuan food is even better than a restaurant's"),
        s("19", "我觉得在成都生活会比在美国便宜很多", "wǒ juéde zài Chéngdū shēnghuó huì bǐ zài Měiguó piányi hěn duō", "I think living in Chengdu will be much cheaper than in America"),
        s("20", "因为工作太忙，我上个星期没有时间打电话", "yīnwèi gōngzuò tài máng, wǒ shàng ge xīngqī méiyǒu shíjiān dǎ diànhuà", "Work was so busy that I had no time to call last week"),
    )

    const val MAX = 4
    const val FREE_SECONDS = 120

    /**
     * 0–4 for one repetition, from how much of the sentence came back in order:
     * 4 all of it, 3 nearly all (≥ 75%), 2 more than half, 1 some, 0 nothing.
     */
    fun score(heard: String, target: String): Int {
        val t = Path.norm(target)
        val h = Path.norm(heard)
        if (h.isEmpty() || t.isEmpty()) return 0
        val lcs = lcs(h, t)
        val recall = lcs.toFloat() / t.length
        val extra = (h.length - lcs).coerceAtLeast(0)
        return when {
            recall >= 1f && extra <= 1 -> 4
            recall >= 0.75f -> 3
            recall > 0.5f -> 2
            recall > 0f -> 1
            else -> 0
        }
    }

    private fun lcs(a: String, b: String): Int {
        val dp = Array(a.length + 1) { IntArray(b.length + 1) }
        for (i in 1..a.length) for (j in 1..b.length) dp[i][j] = if (a[i - 1] == b[j - 1]) dp[i - 1][j - 1] + 1 else maxOf(dp[i - 1][j], dp[i][j - 1])
        return dp[a.length][b.length]
    }

    fun total(r: PlacementResult): Int = r.scores.values.sum()
    val maxTotal: Int get() = sentences.size * MAX

    /** The longest sentence (in syllables) you repeated well (3 or 4); 0 if none. */
    fun span(r: PlacementResult): Int = sentences.filter { (r.scores[it.id] ?: 0) >= 3 }.maxOfOrNull { it.syllables } ?: 0

    /** Characters per minute of voiced speech in the free part (0 without speech). */
    fun rate(r: PlacementResult): Int = if (r.freeVoiced <= 0) 0 else r.freeChars * 60 / r.freeVoiced

    /** Change since the first test, for the results line: "+14 points · span 7 → 11". */
    fun change(all: List<PlacementResult>): String? {
        if (all.size < 2) return null
        val a = all.first(); val b = all.last()
        val d = total(b) - total(a)
        return "${if (d >= 0) "+" else ""}$d points · span ${span(a)} → ${span(b)} · free speech ${a.freeChars} → ${b.freeChars} characters"
    }
}
