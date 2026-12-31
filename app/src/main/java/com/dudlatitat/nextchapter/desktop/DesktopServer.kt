package com.dudlatitat.nextchapter.desktop

import android.content.Context
import com.dudlatitat.nextchapter.data.APlus
import com.dudlatitat.nextchapter.data.CardEdits
import com.dudlatitat.nextchapter.data.Store
import com.dudlatitat.nextchapter.data.Card
import com.dudlatitat.nextchapter.data.Decks
import com.dudlatitat.nextchapter.data.Grade
import com.dudlatitat.nextchapter.data.Pinyin
import com.dudlatitat.nextchapter.data.Srs
import com.dudlatitat.nextchapter.data.Stats
import com.dudlatitat.nextchapter.data.nextTripDate
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.asCoroutineDispatcher
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.ByteArrayOutputStream
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket

@Serializable data class DCard(val id: String, val hanzi: String, val pinyin: String, val english: String, val deck: String, val isNew: Boolean, val custom: Boolean, val known: Boolean, val voice: String, val real: Int = 0)
@Serializable data class DDeck(val id: String, val title: String, val hanzi: String, val count: Int, val started: Int)
/** The PC Home view: today's three, the pillars, her time and the call, the road, what's coming. */
@Serializable data class DItem(val kind: String, val title: String, val detail: String, val done: Boolean, val tool: String? = null)
@Serializable data class DPillar(val glyph: String, val name: String, val value: String)
@Serializable data class DMark(val label: String, val date: String, val kind: String, val at: Float)
@Serializable data class DOccasion(val name: String, val greeting: String, val pinyin: String, val english: String, val days: Long)
@Serializable data class DHome(
    val three: List<DItem>, val streak: Int, val pillars: List<DPillar>, val herName: String, val herTime: String, val herPart: String,
    val callLine: String, val trip: Long?, val road: List<DMark>, val examLine: String?, val occasions: List<DOccasion>, val now: String,
)
@Serializable data class DSummary(val due: Int, val fresh: Int, val streak: Int, val known: Int, val decks: List<DDeck>)
@Serializable data class PairIn(val code: String)
@Serializable data class PairOut(val token: String)
@Serializable data class GradeIn(val id: String, val grade: Int)
@Serializable data class CardIn(val id: String? = null, val hanzi: String, val pinyin: String = "", val english: String = "")
@Serializable data class IdIn(val id: String)
@Serializable data class PinyinOut(val pinyin: String)
@Serializable data class Msg(val ok: Boolean, val message: String = "")
/** A press on the phone remote, for the page: show, grade (1–4), play, tab (0 phrases, 1 review), scroll (pixels). */
@Serializable data class DAQ(val id: String, val domain: Int, val q: String, val a: String, val isNew: Boolean)
@Serializable data class DDomain(val n: Int, val name: String, val share: Int, val strength: Float)
@Serializable data class DAPlus(val exam: String?, val done: Int, val domains: List<DDomain>, val weakest: Int?, val queue: List<DAQ>)
@Serializable data class DLine(val hanzi: String, val pinyin: String, val english: String, val voice: String)
@Serializable data class DBeat(val who: String, val line: DLine, val replies: List<DLine>, val tip: String)
@Serializable data class DScene(val id: String, val group: String, val groupTitle: String, val icon: String, val title: String, val hanzi: String, val beats: List<DBeat>)
@Serializable data class DTMsg(val hanzi: String, val pinyin: String, val english: String, val voice: Boolean, val v: String)
@Serializable data class DTTurn(val them: List<DTMsg>, val accept: List<List<String>>, val examples: List<DLine>, val words: List<String>, val tip: String)
@Serializable data class DThread(val id: String, val contact: String, val avatar: String, val title: String, val turns: List<DTTurn>)
@Serializable data class DSprint(val hanzi: String, val pinyin: String, val english: String, val voice: String)
@Serializable data class DFound(val hanzi: String, val pinyin: String, val english: String, val keys: String, val voice: String)
@Serializable data class DLookup(val phrases: List<DFound>, val words: List<DFound>, val hasDict: Boolean)
@Serializable data class RemoteCmd(val id: Long, val cmd: String, val value: Int = 0, val text: String = "")
@Serializable data class RemoteOut(val last: Long, val cmds: List<RemoteCmd>)
/** What the page is showing, so the phone remote can mirror it. */
@Serializable data class PageState(val view: String = "", val english: String = "", val hanzi: String = "", val pinyin: String = "", val shown: Boolean = false, val left: Int = 0)

/**
 * "Use on my computer": a small web server on the phone, for the desktop page (assets/desktop).
 * Run by DesktopService. Only answers the home network; a computer pairs once with the 6-digit
 * code and then keeps its token (saved here too, so it survives restarts until "Forget"). Every
 * change goes through Store with the same CardEdits the phone uses, so the phone's data is the
 * only copy and nothing needs syncing.
 */
class DesktopServer(
    private val context: Context,
    private val store: Store,
    val port: Int = com.dudlatitat.nextchapter.BuildConfig.DESKTOP_PORT,
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private var scope: CoroutineScope? = null
    private var socket: ServerSocket? = null
    private val prefs = context.getSharedPreferences("desktop", Context.MODE_PRIVATE)
    private val tokens = com.dudlatitat.nextchapter.security.SecretStore.getStringSet(prefs, "tokens").toMutableSet()
    /** Wakes the phone briefly after each request, so a page in use stays quick with the screen off. */
    private val wake = (context.getSystemService(Context.POWER_SERVICE) as android.os.PowerManager)
        .newWakeLock(android.os.PowerManager.PARTIAL_WAKE_LOCK, "NextChapter:desktop").apply { setReferenceCounted(false) }
    private val gate = PairGate()
    /** Pairing is allowed only while the phone's "Use on my computer" screen is open. */
    fun openPairing() = gate.open()
    fun closePairing() = gate.close()
    // Its own few threads (not the app's shared IO pool), and a cap on open connections.
    private var pool: java.util.concurrent.ExecutorService? = null
    private val slots = java.util.concurrent.Semaphore(12)

    private val _code = MutableStateFlow(Http.pairingCode())
    /** The code to type on the computer (a new one each start, and after 5 wrong tries). */
    val code: StateFlow<String> = _code
    private val _paired = MutableStateFlow(tokens.size)
    /** How many computers are paired (remembered until "Forget my computers"). */
    val paired: StateFlow<Int> = _paired

    // ---- Phone remote ----
    private val remoteLock = Object()
    private val cmds = ArrayDeque<RemoteCmd>()
    private var nextCmd = 1L
    private val _page = MutableStateFlow<PageState?>(null)
    /** The card the computer page is on (null until a page reports in). */
    val page: StateFlow<PageState?> = _page
    private val _seen = MutableStateFlow(0L)
    /** When the computer page last checked in (it's always waiting on /api/remote while open). */
    val seen: StateFlow<Long> = _seen

    /** A button on the phone remote: handed to the page waiting on /api/remote. */
    fun send(cmd: String, value: Int = 0, text: String = "") = synchronized(remoteLock) {
        cmds.addLast(RemoteCmd(nextCmd++, cmd, value, text))
        while (cmds.size > 50) cmds.removeFirst()
        remoteLock.notifyAll()
    }

    /** Commands after [after], waiting up to 20 s for one (long-poll). after < 0: just the newest id. */
    private fun remoteAfter(after: Long): RemoteOut = synchronized(remoteLock) {
        if (after < 0) return RemoteOut(nextCmd - 1, emptyList())
        val deadline = System.currentTimeMillis() + 20_000
        while (cmds.none { it.id > after }) {
            val wait = deadline - System.currentTimeMillis()
            if (wait <= 0) break
            remoteLock.wait(wait)
        }
        RemoteOut(nextCmd - 1, cmds.filter { it.id > after })
    }

    /** Unpairs every computer; they'll need the code again. */
    fun forgetAll() {
        synchronized(tokens) {
            tokens.clear()
            com.dudlatitat.nextchapter.security.SecretStore.putStringSet(prefs, "tokens", emptySet())
        }
        _paired.value = 0
        _code.value = Http.pairingCode()
    }
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error

    companion object {
        /** This phone's addresses on the home network (what to type on the computer). */
        fun localAddresses(): List<String> = try {
            java.net.NetworkInterface.getNetworkInterfaces().toList().filter { it.isUp && !it.isLoopback }
                .flatMap { it.inetAddresses.toList() }
                .filter { it is java.net.Inet4Address && it.isSiteLocalAddress }
                .map { it.hostAddress ?: "" }.filter { it.isNotEmpty() }.distinct()
        } catch (_: Exception) { emptyList() }
    }

    fun start() {
        if (scope != null) return
        val exec = java.util.concurrent.Executors.newFixedThreadPool(12)
        pool = exec
        val dispatcher = exec.asCoroutineDispatcher()
        val s = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope = s
        s.launch {
            try {
                val server = ServerSocket().apply { reuseAddress = true; bind(InetSocketAddress(port)) }
                socket = server
                while (isActive) {
                    val client = server.accept()
                    // Full: refuse rather than queue, so nothing on the network can pile up work.
                    if (!slots.tryAcquire()) { try { client.close() } catch (_: Exception) {}; continue }
                    launch(dispatcher) { try { handle(client) } finally { slots.release() } }
                }
            } catch (e: Exception) {
                if (scope != null) _error.value = e.message ?: "Couldn't start"
            }
        }
    }

    fun stop() {
        val s = scope; scope = null // first, so the closing socket isn't reported as an error
        try { socket?.close() } catch (_: Exception) {}
        socket = null
        s?.cancel()
        pool?.shutdownNow()
        pool = null
        if (wake.isHeld) wake.release()
    }

    private fun handle(client: Socket) {
        client.use { c ->
            try {
                c.soTimeout = 10_000
                if (!Http.isLocal(c.inetAddress)) { c.getOutputStream().write(Http.response(403, "text/plain", "Home network only".toByteArray())); return }
                if (!c.inetAddress.isLoopbackAddress && !Desktop.isTrustedNetwork(context)) {
                    c.getOutputStream().write(Http.response(403, "text/plain", "Paused: not on your home Wi-Fi. Trust this Wi-Fi in Settings -> Use on my computer.".toByteArray()))
                    return
                }
                val input = c.getInputStream()
                // Read the head (up to the blank line), then the body by Content-Length.
                val head = ByteArrayOutputStream()
                var last4 = 0
                val deadline = System.currentTimeMillis() + 10_000 // the whole head, not per byte
                while (true) {
                    if (System.currentTimeMillis() > deadline) return
                    val b = input.read(); if (b < 0) return
                    head.write(b); last4 = (last4 shl 8) or b
                    if (last4 == 0x0D0A0D0A) break
                    if (head.size() > 16 * 1024) return
                }
                val (method, target, headers) = Http.parseHead(head.toString(Charsets.UTF_8.name()).trimEnd()) ?: return
                if (!Http.isLocalHostHeader(headers["host"], port)) {
                    c.getOutputStream().write(Http.response(403, "text/plain", "Invalid host".toByteArray()))
                    return
                }
                if (method == "POST" && !Http.isSameOrigin(headers["origin"], headers["host"])) {
                    c.getOutputStream().write(Http.response(403, "text/plain", "Cross-origin blocked".toByteArray()))
                    return
                }
                val length = headers["content-length"]?.toIntOrNull() ?: 0
                if (length < 0) { c.getOutputStream().write(Http.response(400, "text/plain", "Bad Content-Length".toByteArray())); return }
                if (length > Http.MAX_BODY) { c.getOutputStream().write(Http.response(413, "text/plain", ByteArray(0))); return }
                val body = ByteArray(length).also { var n = 0; while (n < length) { val r = input.read(it, n, length - n); if (r < 0) break; n += r } }
                val (path, query) = Http.splitTarget(target)
                c.getOutputStream().write(route(method, path, query, headers, String(body, Charsets.UTF_8)))
            } catch (_: Exception) {}
        }
    }

    private fun ok(any: String) = Http.response(200, "application/json; charset=utf-8", any.toByteArray())
    private fun bad(status: Int, message: String) = Http.response(status, "application/json; charset=utf-8", json.encodeToString(Msg(false, message)).toByteArray())

    private fun DCardOf(c: Card, real: Int = 0) = DCard(c.id, c.hanzi, c.pinyin, c.english, c.deck, c.isNew, c.custom, c.isKnown, com.dudlatitat.nextchapter.Speaker.md5(c.hanzi.trim()), real)

    private fun fontResId(key: String): Int? = when (key) {
        "fraunces-medium" -> com.dudlatitat.nextchapter.R.font.fraunces_medium
        "fraunces-semibold" -> com.dudlatitat.nextchapter.R.font.fraunces_semibold
        "nunito-regular" -> com.dudlatitat.nextchapter.R.font.nunito_regular
        "nunito-semibold" -> com.dudlatitat.nextchapter.R.font.nunito_semibold
        "nunito-bold" -> com.dudlatitat.nextchapter.R.font.nunito_bold
        "jbmono-medium" -> com.dudlatitat.nextchapter.R.font.jbmono_medium
        else -> null
    }

    private fun route(method: String, path: String, query: Map<String, String>, headers: Map<String, String>, body: String): ByteArray {
        if (method == "GET" && (path == "/" || path == "/index.html")) {
            val page = context.assets.open("desktop/index.html").use { it.readBytes() }
            return Http.htmlResponse(page)
        }
        // Bundled desktop SPA modules (/app/*.js, /app/*.css) and res/font/*.ttf (0 KB APK bloat).
        if (method == "GET") Http.appAsset(path)?.let { (asset, mime) ->
            val bytes = try { context.assets.open(asset).use { it.readBytes() } } catch (_: Exception) { return bad(404, "Not found") }
            return Http.response(200, mime, bytes)
        }
        if (method == "GET") Http.fontKey(path)?.let { key ->
            val id = fontResId(key) ?: return bad(404, "No such font")
            val bytes = try { context.resources.openRawResource(id).use { it.readBytes() } } catch (_: Exception) { return bad(404, "No such font") }
            return Http.response(200, "font/ttf", bytes, cacheControl = "public, max-age=604800")
        }
        // IT Lab practice files: public study material (no personal data), so like the page itself
        // they load without the pairing token (a script tag can't send one).
        if (method == "GET") Http.labAsset(path)?.let { asset ->
            val bytes = try { context.assets.open(asset).use { it.readBytes() } } catch (_: Exception) { return bad(404, "No such lab") }
            return Http.response(200, "application/javascript; charset=utf-8", bytes)
        }
        if (method == "POST" && path == "/api/pair") {
            when (val c = gate.check(System.currentTimeMillis())) {
                PairGate.Closed -> return bad(403, "On your phone, open Settings → Use on my computer, then try the code.")
                is PairGate.Locked -> return bad(429, "Too many wrong codes. Try again in ${c.seconds} s.")
                PairGate.Ok -> {}
            }
            val code = try { json.decodeFromString<PairIn>(body).code.trim() } catch (_: Exception) { "" }
            if (!Http.same(code, _code.value)) {
                // Five wrong: locked for a while, and a fresh code on the phone.
                if (gate.wrong(System.currentTimeMillis())) _code.value = Http.pairingCode()
                return bad(401, "That code doesn't match. Check the phone.")
            }
            gate.paired()
            if (Desktop.homeSubnet(context) == null) Desktop.trustCurrentNetwork(context)
            val t = Http.token()
            synchronized(tokens) {
                tokens += t
                com.dudlatitat.nextchapter.security.SecretStore.putStringSet(prefs, "tokens", tokens.toSet())
            }
            _paired.value = tokens.size
            return ok(json.encodeToString(PairOut(t)))
        }
        // Strict header-only token: never accept tokens in URL query strings (?t=) where they leak to logs/history.
        val token = headers["x-token"]
        if (synchronized(tokens) { tokens.none { Http.same(it, token) } }) return bad(401, "Not paired")
        // Paired requests only: keep the phone awake a little so the page stays quick with the screen off.
        // (Not the remote's waiting request, which is always open while the page is.)
        if (path != "/api/remote") wake.acquire(5 * 60 * 1000L)

        Http.voiceAsset(path)?.let { asset ->
            val bytes = try { context.assets.open(asset).use { it.readBytes() } } catch (_: Exception) { return bad(404, "No recording") }
            return Http.response(200, "audio/mpeg", bytes)
        }
        val s = store.state.value
        return when ("$method $path") {
            "GET /api/summary" -> {
                val decks = Decks.mapNotNull { d ->
                    val cs = s.cards.filter { it.deck == d.id }
                    if (cs.isEmpty()) null else DDeck(d.id, d.title, d.hanzi, cs.size, cs.count { !it.isNew })
                }
                val q = Srs.queue(s)
                ok(json.encodeToString(DSummary(q.count { !it.isNew }, q.count { it.isNew }, Stats.streak(s), s.cards.count { it.isKnown }, decks)))
            }
            "GET /api/home" -> {
                val d = com.dudlatitat.nextchapter.data.today()
                val now = java.time.ZonedDateTime.now()
                val her = com.dudlatitat.nextchapter.data.Life.herTime(now)
                val hm = java.time.format.DateTimeFormatter.ofPattern("h:mm a", java.util.Locale.US)
                val plan = com.dudlatitat.nextchapter.data.DayPlan.today(s, d)
                val marks = com.dudlatitat.nextchapter.data.Road.marks(s, d)
                val end = marks.lastOrNull()?.day ?: d
                ok(json.encodeToString(DHome(
                    three = plan.items.map { DItem(it.kind.name, it.title, it.detail, it.done, it.tool) },
                    streak = Stats.streak(s, d),
                    pillars = com.dudlatitat.nextchapter.data.Pillars.all(s, d).map { DPillar(it.glyph, it.name, it.value) },
                    herName = s.herName.trim().ifEmpty { "Her" }, herTime = her.format(hm),
                    herPart = com.dudlatitat.nextchapter.data.NowPlan.herPart(now),
                    callLine = com.dudlatitat.nextchapter.data.NowPlan.callLine(now.hour * 60 + now.minute),
                    trip = com.dudlatitat.nextchapter.data.daysUntil(s.nextTripDate())?.takeIf { it >= 0 },
                    road = marks.map { DMark(it.label, com.dudlatitat.nextchapter.data.Road.short(it.day), it.kind.name, it.at(d, end)) },
                    examLine = com.dudlatitat.nextchapter.data.ExamPlan.of(s, d)?.let { "A+ exam in ${it.daysLeft}d · ${it.line}" },
                    occasions = com.dudlatitat.nextchapter.data.Occasions.upcoming(java.time.LocalDate.ofEpochDay(d), com.dudlatitat.nextchapter.data.Occasions.Table)
                        .map { DOccasion(it.occasion.name, it.occasion.greeting, it.occasion.pinyin, it.occasion.english, it.daysAway) },
                    now = now.format(hm),
                )))
            }
            "GET /api/queue" -> ok(json.encodeToString(Srs.queue(s).map { DCardOf(it) }))
            "GET /api/cards" -> {
                val deck = query["deck"].orEmpty(); val q = query["q"].orEmpty().trim().lowercase()
                val list = s.cards.filter { (deck.isEmpty() || it.deck == deck) && (q.isEmpty() || q in it.hanzi || q in it.pinyin.lowercase() || q in it.english.lowercase()) }
                val real = CardEdits.realCounts(s) // ★ uses, for gold stars in the Sky
                ok(json.encodeToString(list.take(3000).map { DCardOf(it, real[it.id] ?: 0) }))
            }
            "POST /api/grade" -> {
                val g = try { json.decodeFromString<GradeIn>(body) } catch (_: Exception) { return bad(400, "Bad grade") }
                val card = s.cards.firstOrNull { it.id == g.id } ?: return bad(404, "No such card")
                val grade = Grade.entries.getOrNull(g.grade - 1) ?: return bad(400, "Grade is 1–4")
                store.edit { CardEdits.grade(it, card.id, grade) }
                ok(json.encodeToString(Msg(true)))
            }
            "POST /api/card" -> {
                val c = try { json.decodeFromString<CardIn>(body) } catch (_: Exception) { return bad(400, "Bad card") }
                if (c.hanzi.isBlank() && c.id == null) return bad(400, "Chinese is needed")
                val pinyin = c.pinyin.ifBlank { Pinyin.fromHanzi(c.hanzi) ?: "" }
                if (c.id == null) store.edit { CardEdits.add(it, c.hanzi.take(60), pinyin.take(120), c.english.take(120)) }
                else store.edit { CardEdits.update(it, c.id, c.hanzi.take(60), pinyin.take(120), c.english.take(120)) }
                ok(json.encodeToString(Msg(true)))
            }
            "POST /api/delete" -> {
                val id = try { json.decodeFromString<IdIn>(body).id } catch (_: Exception) { return bad(400, "Bad id") }
                val card = s.cards.firstOrNull { it.id == id && it.custom } ?: return bad(403, "Only your own phrases can be deleted")
                store.edit { CardEdits.delete(it, card.id) }
                ok(json.encodeToString(Msg(true)))
            }
            "GET /api/lookup" -> {
                // "How do I say…": the same search as the phone (app phrases, then dictionary words).
                val q = query["q"].orEmpty().take(80)
                val r = kotlinx.coroutines.runBlocking { com.dudlatitat.nextchapter.lookup.Lookup.search(context, s, q) }
                fun f(h: String, p: String, e: String) = DFound(h, p, e, com.dudlatitat.nextchapter.data.Finder.typeKeys(p), com.dudlatitat.nextchapter.Speaker.md5(h.trim()))
                ok(json.encodeToString(DLookup(r.phrases.map { f(it.hanzi, it.pinyin, it.english) }, r.words.map { f(it.hanzi, it.pinyin, it.meanings.take(3).joinToString("; ")) }, r.hasDict)))
            }
            "GET /api/texts" -> {
                fun v(h: String) = com.dudlatitat.nextchapter.Speaker.md5(h.trim())
                val T = com.dudlatitat.nextchapter.data.Texting
                ok(json.encodeToString(T.threads.map { th ->
                    DThread(th.id, th.contact, th.avatar, th.title, th.turns.map { t ->
                        DTTurn(t.them.map { DTMsg(it.hanzi, it.pinyin, it.english, it.voice, v(it.hanzi)) }, t.accept,
                            t.examples.map { DLine(it.hanzi, it.pinyin, it.english, v(it.hanzi)) }, t.words, t.tip)
                    })
                }))
            }
            "GET /api/sprint" -> ok(json.encodeToString(com.dudlatitat.nextchapter.data.Texting.sprintPool(s).shuffled().take(80)
                .map { DSprint(it.hanzi, it.pinyin, it.english, com.dudlatitat.nextchapter.Speaker.md5(it.hanzi.trim())) }))
            "GET /api/callouts" -> ok(json.encodeToString((if (query["game"] == "fortnite") com.dudlatitat.nextchapter.data.Talk.fortniteCallouts else com.dudlatitat.nextchapter.data.Talk.csCallouts).map {
                DLine(it.hanzi, it.pinyin, it.english, com.dudlatitat.nextchapter.Speaker.md5(it.hanzi.trim()))
            }))
            "GET /api/talk" -> {
                // Conversation scenes for the computer's Talk tab; voice = the recording's name.
                fun v(h: String) = com.dudlatitat.nextchapter.Speaker.md5(h.trim())
                val scenes = com.dudlatitat.nextchapter.data.Talk.scenes.map { sc ->
                    DScene(sc.id, sc.group.name.lowercase(), "${sc.group.title} · ${sc.group.hanzi}", sc.icon, sc.title, sc.hanzi, sc.beats.map { b ->
                        DBeat(b.who, DLine(b.hanzi, b.pinyin, b.english, v(b.hanzi)), b.replies.map { r -> DLine(r.hanzi, r.pinyin, r.english, v(r.hanzi)) }, b.tip)
                    })
                }
                ok(json.encodeToString(scenes))
            }
            "GET /api/aplus" -> {
                val strength = APlus.strength(s)
                val reviews = s.aplus.associateBy { it.id }
                val queue = APlus.queue(s).map { DAQ(it.id, it.domain, it.q, it.a, reviews[it.id]?.firstSeen == null) }
                val domains = APlus.domains(s).map { (n, v) -> DDomain(n, v.first, v.second, strength[n] ?: 0f) }
                val day = com.dudlatitat.nextchapter.data.today()
                val done = s.aplus.count { it.last == day && it.due > day }
                ok(json.encodeToString(DAPlus(APlus.examDate(s), done, domains, APlus.weakest(s), queue)))
            }
            "POST /api/aplus/grade" -> {
                val g = try { json.decodeFromString<GradeIn>(body) } catch (_: Exception) { return bad(400, "Bad grade") }
                if (APlus.find(g.id) == null) return bad(404, "No such card")
                val grade = Grade.entries.getOrNull(g.grade - 1) ?: return bad(400, "Grade is 1–4")
                store.edit { APlus.graded(it, g.id, grade) }
                ok(json.encodeToString(Msg(true)))
            }
            "GET /api/remote" -> {
                _seen.value = System.currentTimeMillis()
                val out = remoteAfter(query["after"]?.toLongOrNull() ?: -1)
                _seen.value = System.currentTimeMillis()
                ok(json.encodeToString(out))
            }
            "POST /api/state" -> {
                _page.value = try { json.decodeFromString<PageState>(body) } catch (_: Exception) { return bad(400, "Bad state") }
                ok(json.encodeToString(Msg(true)))
            }
            "GET /api/pinyin" -> ok(json.encodeToString(PinyinOut(Pinyin.fromHanzi(query["h"].orEmpty()) ?: "")))
            else -> bad(404, "Not found")
        }
    }
}
