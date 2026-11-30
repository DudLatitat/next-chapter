package com.dudlatitat.nextchapter.data

import kotlin.random.Random

/**
 * 基础对话 · The conversation path: the most common things people actually say, five at a time,
 * in order (survival first, then chatting with her, then out and about). Each pack goes
 * hear → say → recall from English → a short spoken conversation that uses only what you've
 * learned so far. Finished packs become cards (English → say it) in your reviews.
 * Standard Mandarin; pinyin follows Seed.kt (citation tones, 一/不 as spoken). Pure, tested in PathTest.
 */
object Path {
    data class Item(val hanzi: String, val pinyin: String, val english: String)

    /** One exchange: someone says a line; you're asked (in English) to answer; any of [answers] counts. */
    data class Turn(val who: String, val hanzi: String, val pinyin: String, val english: String, val prompt: String, val answers: List<Item>)

    data class Pack(val id: String, val title: String, val zh: String, val items: List<Item>, val turns: List<Turn>)

    private const val HER = "Her 她"
    private const val OWNER = "Shop owner 老板"
    private const val DRIVER = "Driver 师傅"
    private const val WAITER = "Waiter 服务员"
    private const val PASSER = "Passer-by 路人"

    private fun i(h: String, p: String, e: String) = Item(h, p, e)

    // ---- the items, so turns can point at them ----
    private val niHao = i("你好", "nǐ hǎo", "Hello")
    private val xieXie = i("谢谢", "xièxie", "Thank you")
    private val buKeqi = i("不客气", "bú kèqi", "You're welcome")
    private val duiBuQi = i("对不起", "duìbuqǐ", "Sorry")
    private val meiGuanxi = i("没关系", "méi guānxi", "It's okay / no problem")

    private val shi = i("是", "shì", "Yes (it is)")
    private val buShi = i("不是", "bú shì", "No (it isn't)")
    private val haoDe = i("好的", "hǎo de", "Okay")
    private val buYao = i("不要", "bú yào", "No thanks / I don't want it")
    private val keYi = i("可以", "kěyǐ", "Sure / that's allowed")

    private val tingBuDong = i("我听不懂", "wǒ tīng bu dǒng", "I don't understand (what I hear)")
    private val zaiShuo = i("请再说一遍", "qǐng zài shuō yí biàn", "Please say it again")
    private val manYidian = i("请说慢一点", "qǐng shuō màn yìdiǎn", "Please speak a bit slower")
    private val zenmeShuo = i("这个用中文怎么说？", "zhège yòng Zhōngwén zěnme shuō?", "How do you say this in Chinese?")
    private val yidianZhongwen = i("我会说一点中文", "wǒ huì shuō yìdiǎn Zhōngwén", "I speak a little Chinese")

    private val ganMa = i("你在干嘛？", "nǐ zài gàn má?", "What are you doing?")
    private val gongzuo = i("我在工作", "wǒ zài gōngzuò", "I'm working")
    private val chiFan = i("我在吃饭", "wǒ zài chī fàn", "I'm eating")
    private val zaiJia = i("我在家", "wǒ zài jiā", "I'm at home")
    private val niNe = i("你呢？", "nǐ ne?", "And you?")

    private val henHao = i("我很好", "wǒ hěn hǎo", "I'm good")
    private val henLei = i("我很累", "wǒ hěn lèi", "I'm tired")
    private val eLe = i("我饿了", "wǒ è le", "I'm hungry")
    private val xiangNi = i("我想你", "wǒ xiǎng nǐ", "I miss you")
    private val yeShi = i("我也是", "wǒ yě shì", "Me too")

    private val chiLeMa = i("你吃饭了吗？", "nǐ chī fàn le ma?", "Have you eaten?")
    private val chiLe = i("吃了", "chī le", "I have (eaten)")
    private val haiMei = i("还没", "hái méi", "Not yet")
    private val haoChi = i("好吃", "hǎochī", "Tasty")
    private val huoguo = i("我想吃火锅", "wǒ xiǎng chī huǒguō", "I want hotpot")

    private val shuijiao = i("我要睡觉了", "wǒ yào shuìjiào le", "I'm going to sleep")
    private val wanAn = i("晚安", "wǎn'ān", "Good night")
    private val zaoShang = i("早上好", "zǎoshang hǎo", "Good morning")
    private val mingtianJian = i("明天见", "míngtiān jiàn", "See you tomorrow")
    private val aiNi = i("我爱你", "wǒ ài nǐ", "I love you")

    private val duoShao = i("多少钱？", "duōshao qián?", "How much is it?")
    private val taiGui = i("太贵了", "tài guì le", "Too expensive")
    private val pianyi = i("便宜一点吧", "piányi yìdiǎn ba", "A bit cheaper?")
    private val yaoZhege = i("我要这个", "wǒ yào zhège", "I'll take this one")
    private val saoMa = i("可以扫码吗？", "kěyǐ sǎo mǎ ma?", "Can I scan to pay?")

    private val cesuo = i("厕所在哪里？", "cèsuǒ zài nǎli?", "Where's the bathroom?")
    private val zaiZheli = i("在这里", "zài zhèli", "Here")
    private val zaiNali = i("在那里", "zài nàli", "Over there")
    private val miLu = i("我迷路了", "wǒ mílù le", "I'm lost")
    private val ditie = i("地铁站在哪里？", "dìtiě zhàn zài nǎli?", "Where's the subway station?")

    private val quZheli = i("师傅，去这里", "shīfu, qù zhèli", "Driver, take me here")
    private val tingZheli = i("在这里停", "zài zhèli tíng", "Stop here")
    private val duoJiu = i("多久到？", "duō jiǔ dào?", "How long until we get there?")
    private val zuobian = i("左边", "zuǒbian", "Left side")
    private val youbian = i("右边", "yòubian", "Right side")

    private val liangWei = i("两位", "liǎng wèi", "Two people")
    private val caidan = i("可以看菜单吗？", "kěyǐ kàn càidān ma?", "Can I see the menu?")
    private val weiLa = i("微辣", "wēilà", "Mildly spicy")
    private val buLa = i("不要辣", "bú yào là", "Not spicy")
    private val maidan = i("买单", "mǎidān", "The bill, please")

    private val mangMa = i("你忙吗？", "nǐ máng ma?", "Are you busy?")
    private val buMang = i("我不忙", "wǒ bù máng", "I'm not busy")
    private val dengYixia = i("等一下", "děng yíxià", "Wait a moment")
    private val yiqiWan = i("我们一起玩吧", "wǒmen yìqǐ wán ba", "Let's play together")
    private val haoA = i("好啊", "hǎo a", "Sure!")

    private fun t(who: String, h: String, p: String, e: String, prompt: String, vararg a: Item) = Turn(who, h, p, e, prompt, a.toList())

    val packs: List<Pack> = listOf(
        Pack("hello", "Hello and thanks", "你好", listOf(niHao, xieXie, buKeqi, duiBuQi, meiGuanxi), listOf(
            t(HER, "你好！", "nǐ hǎo!", "Hi!", "Say hi back", niHao),
            t(HER, "这个给你", "zhège gěi nǐ", "This is for you", "Thank her", xieXie),
            t(HER, "谢谢你！", "xièxie nǐ!", "Thank you!", "Say you're welcome", buKeqi),
            t(HER, "对不起，我来晚了", "duìbuqǐ, wǒ lái wǎn le", "Sorry, I'm late", "Tell her it's okay", meiGuanxi),
            t(HER, "你踩到我了！", "nǐ cǎi dào wǒ le!", "You stepped on my foot!", "Apologize", duiBuQi),
        )),
        Pack("yesno", "Yes, no, okay", "是不是", listOf(shi, buShi, haoDe, buYao, keYi), listOf(
            t(HER, "你是美国人吗？", "nǐ shì Měiguó rén ma?", "Are you American?", "Say yes", shi),
            t(HER, "你是四川人吗？", "nǐ shì Sìchuān rén ma?", "Are you from Sichuan?", "Say no", buShi),
            t(HER, "我们明天见，好吗？", "wǒmen míngtiān jiàn, hǎo ma?", "See you tomorrow, okay?", "Say okay", haoDe, keYi),
            t(HER, "要不要喝茶？", "yào bu yào hē chá?", "Do you want some tea?", "Say no thanks", buYao),
            t(HER, "我可以坐这里吗？", "wǒ kěyǐ zuò zhèli ma?", "Can I sit here?", "Say sure", keYi, haoDe),
        )),
        Pack("help", "When you don't understand", "听不懂", listOf(tingBuDong, zaiShuo, manYidian, zenmeShuo, yidianZhongwen), listOf(
            t(OWNER, "你会说中文吗？", "nǐ huì shuō Zhōngwén ma?", "Can you speak Chinese?", "Say you speak a little", yidianZhongwen),
            t(OWNER, "你从哪里来的？来成都多久了？", "nǐ cóng nǎli lái de? lái Chéngdū duō jiǔ le?", "Where are you from? How long have you been in Chengdu?", "Say you don't understand", tingBuDong),
            t(OWNER, "我说，你是哪国人？", "wǒ shuō, nǐ shì nǎ guó rén?", "I said, which country are you from?", "Ask her to speak slower", manYidian, zaiShuo),
            t(OWNER, "你是哪国人？", "nǐ shì nǎ guó rén?", "Which country are you from?", "Ask her to say it again", zaiShuo, manYidian),
            t(OWNER, "你想买什么？", "nǐ xiǎng mǎi shénme?", "What would you like to buy?", "Point at something and ask how to say it in Chinese", zenmeShuo),
        )),
        Pack("doing", "What are you doing?", "你在干嘛", listOf(ganMa, gongzuo, chiFan, zaiJia, niNe), listOf(
            t(HER, "你在干嘛？", "nǐ zài gàn má?", "What are you doing?", "Say you're working", gongzuo),
            t(HER, "我在吃饭。你呢？", "wǒ zài chī fàn. nǐ ne?", "I'm eating. And you?", "Say you're at home", zaiJia),
            t(HER, "你在家干嘛？", "nǐ zài jiā gàn má?", "What are you doing at home?", "Say you're eating", chiFan),
            t(HER, "我刚起床", "wǒ gāng qǐchuáng", "I just got up", "Ask what she's doing", ganMa),
            t(HER, "我今天很好", "wǒ jīntiān hěn hǎo", "I'm good today", "Ask \"and you?\" back", niNe),
        )),
        Pack("feel", "How you feel", "累不累", listOf(henHao, henLei, eLe, xiangNi, yeShi), listOf(
            t(HER, "你好吗？", "nǐ hǎo ma?", "How are you?", "Say you're good", henHao),
            t(HER, "今天工作累不累？", "jīntiān gōngzuò lèi bu lèi?", "Was work tiring today?", "Say you're tired", henLei),
            t(HER, "你想吃什么？", "nǐ xiǎng chī shénme?", "What do you feel like eating?", "Say you're hungry", eLe),
            t(HER, "我好饿", "wǒ hǎo è", "I'm so hungry", "Say me too", yeShi),
            t(HER, "我想你了", "wǒ xiǎng nǐ le", "I miss you", "Tell her you miss her", xiangNi, yeShi),
        )),
        Pack("eat", "Have you eaten?", "吃饭", listOf(chiLeMa, chiLe, haiMei, haoChi, huoguo), listOf(
            t(HER, "我刚下班", "wǒ gāng xiàbān", "I just got off work", "Ask if she's eaten", chiLeMa),
            t(HER, "你吃饭了吗？", "nǐ chī fàn le ma?", "Have you eaten?", "Say not yet", haiMei),
            t(HER, "你想吃什么？", "nǐ xiǎng chī shénme?", "What do you want to eat?", "Say you want hotpot", huoguo),
            t(HER, "我做的菜怎么样？", "wǒ zuò de cài zěnmeyàng?", "How's the food I made?", "Say it's tasty", haoChi),
            t(HER, "你吃了吗？", "nǐ chī le ma?", "Did you eat?", "Say you have", chiLe),
        )),
        Pack("night", "Good morning, good night", "晚安", listOf(zaoShang, shuijiao, wanAn, mingtianJian, aiNi), listOf(
            t(HER, "早上好！", "zǎoshang hǎo!", "Good morning!", "Say good morning", zaoShang),
            t(HER, "你那边很晚了吧？", "nǐ nàbiān hěn wǎn le ba?", "It's late over there, right?", "Say you're going to sleep", shuijiao),
            t(HER, "好，晚安！", "hǎo, wǎn'ān!", "Okay, good night!", "Say good night", wanAn),
            t(HER, "明天见！", "míngtiān jiàn!", "See you tomorrow!", "Say see you tomorrow", mingtianJian),
            t(HER, "我爱你", "wǒ ài nǐ", "I love you", "Say it back", aiNi),
        )),
        Pack("shop", "How much?", "多少钱", listOf(yaoZhege, duoShao, taiGui, pianyi, saoMa), listOf(
            t(OWNER, "你好，要什么？", "nǐ hǎo, yào shénme?", "Hi, what would you like?", "Say you'll take this one", yaoZhege),
            t(OWNER, "这个很新鲜", "zhège hěn xīnxiān", "This one's very fresh", "Ask how much", duoShao),
            t(OWNER, "五十块", "wǔshí kuài", "Fifty yuan", "Say it's too expensive", taiGui),
            t(OWNER, "那你说多少？", "nà nǐ shuō duōshao?", "Then what do you say?", "Ask for a bit cheaper", pianyi),
            t(OWNER, "好吧，四十", "hǎo ba, sìshí", "Fine, forty", "Ask if you can scan to pay", saoMa),
        )),
        Pack("where", "Where is it?", "在哪里", listOf(miLu, ditie, cesuo, zaiZheli, zaiNali), listOf(
            t(PASSER, "你好，需要帮忙吗？", "nǐ hǎo, xūyào bāngmáng ma?", "Hi, do you need help?", "Say you're lost", miLu),
            t(PASSER, "你要去哪里？", "nǐ yào qù nǎli?", "Where are you going?", "Ask where the subway station is", ditie),
            t(PASSER, "还要别的吗？", "hái yào bié de ma?", "Anything else?", "Ask where the bathroom is", cesuo),
            t(HER, "你的手机在哪里？", "nǐ de shǒujī zài nǎli?", "Where's your phone?", "Say it's here", zaiZheli),
            t(HER, "我们的车在哪里？", "wǒmen de chē zài nǎli?", "Where's our car?", "Say it's over there", zaiNali),
        )),
        Pack("taxi", "In a taxi", "打车", listOf(quZheli, duoJiu, zuobian, youbian, tingZheli), listOf(
            t(DRIVER, "去哪里？", "qù nǎli?", "Where to?", "Show the map: take me here", quZheli),
            t(DRIVER, "好的，坐好", "hǎo de, zuò hǎo", "Okay, sit tight", "Ask how long until you get there", duoJiu),
            t(DRIVER, "停左边还是右边？", "tíng zuǒbian háishi yòubian?", "Stop on the left or the right?", "Say the right side", youbian),
            t(DRIVER, "门在哪边？", "mén zài nǎ biān?", "Which side is the door on?", "Say the left side", zuobian),
            t(DRIVER, "是这里吗？", "shì zhèli ma?", "Is it here?", "Say stop here", tingZheli),
        )),
        Pack("order", "Ordering food", "点菜", listOf(liangWei, caidan, weiLa, buLa, maidan), listOf(
            t(WAITER, "几位？", "jǐ wèi?", "How many of you?", "Say two people", liangWei),
            t(WAITER, "坐这里吧", "zuò zhèli ba", "Sit here", "Ask to see the menu", caidan),
            t(WAITER, "要辣的吗？", "yào là de ma?", "Do you want it spicy?", "Say mildly spicy", weiLa, buLa),
            t(WAITER, "这个菜很辣哦", "zhège cài hěn là o", "This dish is very spicy", "Say not spicy", buLa),
            t(WAITER, "还要别的吗？", "hái yào bié de ma?", "Anything else?", "Ask for the bill", maidan),
        )),
        Pack("together", "Plans together", "一起", listOf(mangMa, buMang, dengYixia, yiqiWan, haoA), listOf(
            t(HER, "我今天休息", "wǒ jīntiān xiūxi", "I'm off today", "Ask if she's busy", mangMa),
            t(HER, "你忙吗？", "nǐ máng ma?", "Are you busy?", "Say you're not busy", buMang),
            t(HER, "那我们干嘛？", "nà wǒmen gàn má?", "So what should we do?", "Say let's play together", yiqiWan),
            t(HER, "好啊！你准备好了吗？", "hǎo a! nǐ zhǔnbèi hǎo le ma?", "Sure! Are you ready?", "Ask her to wait a moment", dengYixia),
            t(HER, "好了吗？", "hǎo le ma?", "Ready?", "Say sure!", haoA, haoDe),
        )),
    )

    /** Every item on the path, in order. */
    val items: List<Item> by lazy { packs.flatMap { it.items }.distinctBy { it.hanzi } }

    /** The card id for an item: an existing card with the same hanzi if you have one, else "path:<hanzi>". */
    fun cardId(s: AppState, item: Item): String = s.cards.firstOrNull { norm(it.hanzi) == norm(item.hanzi) }?.id ?: "path:${item.hanzi}"

    fun norm(h: String) = h.filter { it in '一'..'鿿' }

    /** The next pack to do (null when the path is done). */
    fun next(s: AppState): Pack? = packs.firstOrNull { it.id !in s.pathDone }

    /** Whether a pack was finished today (one new pack a day is the plan; more is a bonus). */
    fun doneToday(s: AppState, day: Long = today()): Boolean = s.pathDone.values.any { it == day }

    /** Items from finished packs plus [pack]: what a conversation may use. */
    fun known(s: AppState, pack: Pack? = null): List<Item> =
        packs.filter { it.id in s.pathDone || it.id == pack?.id }.flatMap { it.items }

    /** Three tap-backup choices for a turn: the main answer and two others you know (no other right answer). */
    fun choices(turn: Turn, known: List<Item>, random: Random = Random.Default): List<Item> {
        val ok = turn.answers.map { norm(it.hanzi) }.toSet()
        val wrong = known.filter { norm(it.hanzi) !in ok }.distinctBy { it.hanzi }.shuffled(random).take(2)
        return (wrong + turn.answers.first()).shuffled(random)
    }

    /** What the speech check listens for: the right answers plus a few other things you know (so a wrong answer can be heard as wrong). */
    fun listenFor(turn: Turn, known: List<Item>): List<String> =
        (turn.answers.map { norm(it.hanzi) } + known.map { norm(it.hanzi) }).filter { it.isNotEmpty() }.distinct()

    /** Similarity 0–1 of two strings of characters (shared characters in order, relative to both lengths). */
    fun similarity(a: String, b: String): Float {
        val x = norm(a); val y = norm(b)
        if (x.isEmpty() || y.isEmpty()) return 0f
        val dp = Array(x.length + 1) { IntArray(y.length + 1) }
        for (i in 1..x.length) for (j in 1..y.length) dp[i][j] = if (x[i - 1] == y[j - 1]) dp[i - 1][j - 1] + 1 else maxOf(dp[i - 1][j], dp[i][j - 1])
        return 2f * dp[x.length][y.length] / (x.length + y.length)
    }

    enum class Heard { RIGHT, CLOSE, OTHER, NOTHING }

    /**
     * Judges what the recognizer heard against the right answers: RIGHT at 0.75+ similarity,
     * CLOSE at 0.4+, OTHER when it matches something else you know better, NOTHING if empty.
     */
    fun judge(heard: String, turn: Turn, known: List<Item>): Pair<Heard, Item?> {
        if (norm(heard).isEmpty()) return Heard.NOTHING to null
        val best = turn.answers.maxBy { similarity(heard, it.hanzi) }
        val score = similarity(heard, best.hanzi)
        val other = known.filter { k -> turn.answers.none { norm(it.hanzi) == norm(k.hanzi) } }.maxByOrNull { similarity(heard, it.hanzi) }
        return when {
            score >= 0.75f -> Heard.RIGHT to best
            other != null && similarity(heard, other.hanzi) > score && similarity(heard, other.hanzi) >= 0.75f -> Heard.OTHER to other
            score >= 0.4f -> Heard.CLOSE to best
            else -> Heard.OTHER to other
        }
    }

    /**
     * Finishing a pack: its phrases join your reviews (due tomorrow, asked English → say it).
     * A phrase you already have keeps its card and progress; a new one becomes a "path" card.
     */
    fun finish(s: AppState, pack: Pack, day: Long = today()): AppState {
        var cards = s.cards
        pack.items.forEach { item ->
            val existing = cards.firstOrNull { norm(it.hanzi) == norm(item.hanzi) }
            cards = when {
                existing == null -> cards + Card(id = "path:${item.hanzi}", hanzi = item.hanzi, pinyin = item.pinyin, english = item.english, deck = "path", firstSeen = day, due = day + 1, interval = 1, reps = 1)
                existing.isNew -> cards.map { if (it.id == existing.id) it.copy(firstSeen = day, due = day + 1, interval = 1, reps = 1) else it }
                else -> cards
            }
        }
        return s.copy(cards = cards, pathDone = s.pathDone + (pack.id to (s.pathDone[pack.id] ?: day)), played = s.played + ("path" to day))
    }

    /** "Pack 3 of 12" style progress, and how many phrases you've taken in. */
    fun progress(s: AppState): Pair<Int, Int> = s.pathDone.size to packs.size
}
