package com.dudlatitat.nextchapter.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Path
import com.dudlatitat.nextchapter.speech.Judge
import com.dudlatitat.nextchapter.speech.Offline
import com.dudlatitat.nextchapter.speech.Recorder
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.HanziText
import com.dudlatitat.nextchapter.ui.components.HeroCard
import com.dudlatitat.nextchapter.ui.components.IconBadge
import com.dudlatitat.nextchapter.ui.components.PinyinText
import com.dudlatitat.nextchapter.ui.components.PrimaryButton
import com.dudlatitat.nextchapter.ui.components.SubHeader
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.components.readable
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night
import kotlinx.coroutines.launch

/**
 * 基础对话 · The conversation path. Home: the next pack (five phrases) and the packs behind you.
 * A pack: hear each phrase and say it → recall them from English → a short spoken conversation
 * that uses only what you've learned. Then they join your reviews as English → say it.
 */
@Composable
fun PathScreen(state: AppState, vm: MainViewModel, onBack: () -> Unit, initialPackId: String? = null) {
    var open by remember(initialPackId) { mutableStateOf(initialPackId) }
    var convoOnly by remember { mutableStateOf(false) }
    val pack = open?.let { id -> Path.packs.firstOrNull { it.id == id } }
    if (pack != null) {
        androidx.compose.runtime.key(pack.id, convoOnly) {
            PackSession(state, vm, pack, startAtConvo = convoOnly, onDone = {
                if (initialPackId != null) onBack() else { open = null; convoOnly = false }
            })
        }
        return
    }
    BackHandler(onBack = onBack)
    val next = Path.next(state)
    val (done, total) = Path.progress(state)
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().verticalScroll(rememberScrollState()).readable().padding(horizontal = screenGutter())) {
        SubHeader("Conversation path", onBack, zh = "基础对话 · five phrases at a time")
        Spacer(Modifier.height(8.dp))
        if (next != null) {
            HeroCard(accent = Night.sun) {
                Text(if (done == 0) "Start here" else "Pack ${done + 1} of $total" + if (Path.doneToday(state)) " · bonus" else "", style = MaterialTheme.typography.labelLarge, color = Night.muted)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(next.title, style = MaterialTheme.typography.headlineSmall, color = Night.ink, modifier = Modifier.weight(1f, fill = false))
                    Spacer(Modifier.width(8.dp))
                    Text(next.zh, style = MaterialTheme.typography.titleMedium, color = Night.sun, modifier = Modifier.padding(bottom = 3.dp))
                }
                Spacer(Modifier.height(10.dp))
                next.items.forEach { Text("•  ${it.english}", style = MaterialTheme.typography.bodyMedium, color = Night.ink.copy(alpha = 0.85f), modifier = Modifier.padding(vertical = 1.dp)) }
                Spacer(Modifier.height(6.dp))
                Text("Hear and say each · recall them · then a real conversation · about 8 min", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                Spacer(Modifier.height(14.dp))
                PrimaryButton(if (done == 0) "Start pack 1" else "Start this pack", { open = next.id }, Modifier.fillMaxWidth())
            }
        } else {
            HeroCard(accent = Night.jade) {
                Text("Every pack done 🎉", style = MaterialTheme.typography.headlineSmall, color = Night.jade)
                Text("Replay any conversation below; your reviews keep them fresh. More packs are coming.", style = MaterialTheme.typography.bodyMedium, color = Night.muted)
            }
        }
        if (done > 0) {
            Spacer(Modifier.height(24.dp))
            Text("YOUR CONVERSATIONS · $done", style = MaterialTheme.typography.labelMedium, color = Night.muted)
            Spacer(Modifier.height(8.dp))
            com.dudlatitat.nextchapter.ui.components.ListGroup {
                val finished = Path.packs.filter { it.id in state.pathDone }
                finished.forEachIndexed { i, p ->
                    com.dudlatitat.nextchapter.ui.components.ListRow(
                        p.title, subtitle = p.items.joinToString(" · ") { it.hanzi },
                        leading = { IconBadge("✓", Night.jade, 36.dp) },
                        trailing = { Text("Talk ›", style = MaterialTheme.typography.labelLarge, color = Night.sun) },
                        onClick = { convoOnly = true; open = p.id }, divider = i < finished.lastIndex,
                    )
                }
            }
        }
        // The path-first switch (new phrases from the big decks wait while it's on).
        Spacer(Modifier.height(24.dp))
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Path first", style = MaterialTheme.typography.titleSmall, color = Night.ink)
                    Text(
                        if (state.pathMode) "New phrases come from the path. Phrases you've studied still come back in reviews." else "The big decks add new phrases too.",
                        style = MaterialTheme.typography.bodySmall, color = Night.muted,
                    )
                }
                Switch(state.pathMode, { vm.setPathMode(it) }, colors = SwitchDefaults.colors(checkedTrackColor = Night.sun))
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

// ---------------- One pack ----------------

private enum class Stage { LEARN, RECALL, TALK, DONE }

@Composable
private fun PackSession(state: AppState, vm: MainViewModel, pack: Path.Pack, startAtConvo: Boolean, onDone: () -> Unit) {
    com.dudlatitat.nextchapter.ui.components.FocusMode()
    var stage by remember { mutableStateOf(if (startAtConvo) Stage.TALK else Stage.LEARN) }
    // Whisper mode: no mic; say it in your head or whisper, then check yourself. On by itself at work.
    var whisper by remember {
        val now = java.time.LocalTime.now().let { it.hour * 60 + it.minute }
        mutableStateOf(com.dudlatitat.nextchapter.data.QuietBreak.workMode(state, com.dudlatitat.nextchapter.data.today(), now))
    }
    var confirmLeave by remember { mutableStateOf(false) }
    BackHandler { if (stage == Stage.DONE || startAtConvo || stage == Stage.LEARN) onDone() else confirmLeave = true }
    if (confirmLeave) androidx.compose.material3.AlertDialog(
        onDismissRequest = { confirmLeave = false }, containerColor = Night.sheet,
        title = { Text("Leave this pack?") }, text = { Text("You can start it again any time.") },
        confirmButton = { TextButton(onClick = { confirmLeave = false }) { Text("Keep going", color = Night.sun) } },
        dismissButton = { TextButton(onClick = { confirmLeave = false; onDone() }) { Text("Leave", color = Night.muted) } },
    )
    val known = remember(state.pathDone) { Path.known(state, pack) }
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().readable().padding(horizontal = screenGutter())) {
        SubHeader(pack.title, { if (stage == Stage.DONE || startAtConvo || stage == Stage.LEARN) onDone() else confirmLeave = true }, zh = pack.zh + " · " + when (stage) {
            Stage.LEARN -> "1 hear and say"; Stage.RECALL -> "2 from memory"; Stage.TALK -> "3 conversation"; Stage.DONE -> "done"
        }, handleBack = false) {
            if (stage != Stage.DONE) TextButton(onClick = { whisper = !whisper }) { Text(if (whisper) "🤫 Quiet" else "🎤 Out loud", color = if (whisper) Night.violet else Night.muted) }
        }
        // The three steps as a bar.
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(Stage.LEARN, Stage.RECALL, Stage.TALK).forEach { s ->
                Box(Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(50)).background(if (s.ordinal <= stage.ordinal) Night.sun else Night.outline))
            }
        }
        when (stage) {
            Stage.LEARN -> LearnStep(vm, pack, whisper) { stage = Stage.RECALL }
            Stage.RECALL -> RecallStep(vm, pack, known, whisper) { stage = Stage.TALK }
            Stage.TALK -> TalkStep(vm, pack, known, whisper) {
                if (pack.id !in state.pathDone) vm.finishPack(pack.id)
                stage = Stage.DONE
            }
            Stage.DONE -> DoneStep(state, pack, startAtConvo, onDone)
        }
    }
}

/** Records, recognizes against [listenFor], and hands back what was heard ("" if nothing). */
private class Listener {
    var recording by mutableStateOf(false)
    var busy by mutableStateOf(false)
    var level by mutableFloatStateOf(0f)
    var stop = false
}

@Composable
private fun rememberListen(listener: Listener, listenFor: () -> List<String>, onHeard: (String) -> Unit): () -> Unit {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    return rememberMic {
        if (listener.recording) { listener.stop = true; return@rememberMic }
        scope.launch {
            listener.recording = true; listener.stop = false
            val clip = Recorder.record(maxSeconds = 6f, stop = { listener.stop }, level = { listener.level = it })
            listener.recording = false; listener.busy = true
            val grammar = listenFor().flatMap { Judge.grammarFor(it) }.distinct()
            val r = Offline.recognize(context, clip, grammar)
            listener.busy = false
            onHeard(if (r.ok) r.text.replace(" ", "") else "")
        }
    }
}

// Step 1: hear each phrase, see it, say it.
@Composable
private fun LearnStep(vm: MainViewModel, pack: Path.Pack, whisper: Boolean, onNext: () -> Unit) {
    var i by remember { mutableIntStateOf(0) }
    val item = pack.items[i]
    LaunchedEffect(i) { vm.speaker.say(item.hanzi) }
    val listener = remember { Listener() }
    var heard by remember(i) { mutableStateOf<Path.Heard?>(null) }
    val listen = rememberListen(listener, { pack.items.map { Path.norm(it.hanzi) } }) { text ->
        heard = if (Path.similarity(text, item.hanzi) >= 0.75f) Path.Heard.RIGHT else if (text.isBlank()) Path.Heard.NOTHING else Path.Heard.CLOSE
    }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("${i + 1} of ${pack.items.size}", style = MaterialTheme.typography.labelMedium, color = Night.muted, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(12.dp))
        GlassCard(highlight = true, onClick = { vm.speaker.say(item.hanzi) }) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(item.english, style = MaterialTheme.typography.titleLarge, color = Night.ink, textAlign = TextAlign.Center)
                Spacer(Modifier.height(14.dp))
                HanziText(item.hanzi, 48f)
                PinyinText(item.pinyin, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                Spacer(Modifier.height(6.dp))
                Text("🔊 tap to hear again", style = MaterialTheme.typography.labelSmall, color = Night.muted)
            }
        }
        Spacer(Modifier.height(18.dp))
        if (whisper) {
            Text("Whisper it, or say it in your head, twice", style = MaterialTheme.typography.titleSmall, color = Night.violet, textAlign = TextAlign.Center)
        } else {
            Text("Say it out loud", style = MaterialTheme.typography.titleSmall, color = Night.ink)
            MicButton(listener.recording, listener.level, listener.busy, onClick = listen)
            HeardLine(heard, item.hanzi)
        }
        Spacer(Modifier.height(12.dp))
        PrimaryButton(if (i + 1 < pack.items.size) "Next phrase" else "Now from memory", { if (i + 1 < pack.items.size) i++ else onNext() }, Modifier.fillMaxWidth())
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun HeardLine(heard: Path.Heard?, target: String) {
    val (text, color) = when (heard) {
        null -> "" to Night.muted
        Path.Heard.RIGHT -> "✓ Heard it. 很好!" to Night.jade
        Path.Heard.CLOSE -> "Close. Listen once more and try again." to Night.sun
        Path.Heard.OTHER -> "That sounded like something else. Try again." to Night.rose
        Path.Heard.NOTHING -> "Didn't catch that. A little louder, close to the phone." to Night.muted
    }
    if (text.isNotEmpty()) Text(text, style = MaterialTheme.typography.bodyMedium, color = color, textAlign = TextAlign.Center)
}

// Step 2: English only; say it from memory. Misses come back at the end of the round.
@Composable
private fun RecallStep(vm: MainViewModel, pack: Path.Pack, known: List<Path.Item>, whisper: Boolean, onNext: () -> Unit) {
    val queue = remember { pack.items.shuffled().toMutableList() }
    var current by remember { mutableStateOf(queue.first()) }
    var left by remember { mutableIntStateOf(queue.size) }
    var shown by remember { mutableStateOf(false) }
    var heard by remember { mutableStateOf<Path.Heard?>(null) }
    val listener = remember { Listener() }
    fun advance(again: Boolean) {
        queue.removeAt(0)
        if (again) queue.add(current)
        left = queue.size
        if (queue.isEmpty()) onNext() else { current = queue.first(); shown = false; heard = null }
    }
    val listen = rememberListen(listener, { known.map { Path.norm(it.hanzi) } }) { text ->
        heard = if (Path.similarity(text, current.hanzi) >= 0.75f) Path.Heard.RIGHT else if (text.isBlank()) Path.Heard.NOTHING else Path.Heard.OTHER
        shown = true
        vm.speaker.say(current.hanzi)
    }
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("$left to go · misses come back", style = MaterialTheme.typography.labelMedium, color = Night.muted, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(12.dp))
        GlassCard(highlight = true) {
            Column(Modifier.fillMaxWidth().heightIn(min = 150.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("How do you say", style = MaterialTheme.typography.labelMedium, color = Night.muted)
                Text(current.english, style = MaterialTheme.typography.headlineSmall, color = Night.ink, textAlign = TextAlign.Center)
                AnimatedVisibility(shown, enter = fadeIn()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 12.dp)) {
                        HanziText(current.hanzi, 40f)
                        PinyinText(current.pinyin, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
        if (!shown && whisper) {
            Text("Say it in your head or whisper it, then check", style = MaterialTheme.typography.bodyMedium, color = Night.violet, textAlign = TextAlign.Center)
            Spacer(Modifier.height(10.dp))
            PrimaryButton("Show me", { shown = true }, Modifier.fillMaxWidth())
        } else if (!shown) {
            MicButton(listener.recording, listener.level, listener.busy, onClick = listen)
            Text(if (listener.recording) "Listening…" else "Say it, then tap to stop", style = MaterialTheme.typography.bodySmall, color = Night.muted)
            TextButton(onClick = { shown = true; vm.speaker.say(current.hanzi) }) { Text("Can't say it now? Show me", color = Night.muted) }
        } else {
            HeardLine(heard, current.hanzi)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                com.dudlatitat.nextchapter.ui.components.SecondaryButton("Again later", { advance(again = true) }, Modifier.weight(1f))
                PrimaryButton("I got it", { advance(again = false) }, Modifier.weight(1f))
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

// Step 3: the conversation. They speak; you answer in Chinese from the English prompt.
@Composable
private fun TalkStep(vm: MainViewModel, pack: Path.Pack, known: List<Path.Item>, whisper: Boolean, onNext: () -> Unit) {
    var at by remember { mutableIntStateOf(0) }
    val turn = pack.turns[at]
    var heard by remember(at) { mutableStateOf<Pair<Path.Heard, Path.Item?>?>(null) }
    var tap by remember(at) { mutableStateOf(false) }
    var tapped by remember(at) { mutableStateOf<Path.Item?>(null) }
    val choices = remember(at) { Path.choices(turn, known) }
    val listener = remember { Listener() }
    var revealed by remember(at) { mutableStateOf(false) }
    LaunchedEffect(at) { if (!whisper) vm.speaker.say(turn.hanzi) }
    val listen = rememberListen(listener, { Path.listenFor(turn, known) }) { text ->
        heard = Path.judge(text, turn, known)
        if (heard?.first != Path.Heard.NOTHING) vm.logTalk(turn.answers.first().hanzi, heard?.first == Path.Heard.RIGHT)
        if (heard?.first == Path.Heard.RIGHT) heard?.second?.let { vm.speaker.say(it.hanzi) }
    }
    val right = heard?.first == Path.Heard.RIGHT || (tapped != null && turn.answers.any { Path.norm(it.hanzi) == Path.norm(tapped!!.hanzi) })
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Text("${at + 1} of ${pack.turns.size}", style = MaterialTheme.typography.labelMedium, color = Night.muted, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(10.dp))
        // Their line, as a chat bubble.
        Row(verticalAlignment = Alignment.Top) {
            IconBadge(turn.who.substringAfterLast(" ").take(1), Night.rose, 40.dp)
            Spacer(Modifier.width(10.dp))
            Column(
                Modifier.clip(RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp))
                    .background(Night.rose.copy(alpha = 0.14f)).pressClick { vm.speaker.say(turn.hanzi) }.padding(14.dp),
            ) {
                Text(turn.who, style = MaterialTheme.typography.labelSmall, color = Night.rose)
                HanziText(turn.hanzi, 28f, align = null)
                Text(turn.pinyin, style = MaterialTheme.typography.bodySmall, color = Night.sun)
                Text(turn.english, style = MaterialTheme.typography.bodySmall, color = Night.muted)
            }
        }
        Spacer(Modifier.height(18.dp))
        // What you should say.
        GlassCard(highlight = true) {
            Text("Your turn", style = MaterialTheme.typography.labelMedium, color = Night.muted)
            Text(turn.prompt, style = MaterialTheme.typography.titleLarge, color = Night.ink)
        }
        Spacer(Modifier.height(16.dp))
        val result = heard
        when {
            // Whisper: answer in your head, reveal, and be honest with yourself.
            whisper && !right && result == null && tapped == null -> {
                if (!revealed) {
                    Text("Answer in your head or whisper it, then check", style = MaterialTheme.typography.bodyMedium, color = Night.violet)
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton("Show the answer", { revealed = true }, Modifier.fillMaxWidth())
                } else {
                    ReplyBubble(turn.answers.first(), Night.violet, "One right answer")
                    if (turn.answers.size > 1) Text("Also right: " + turn.answers.drop(1).joinToString(" · ") { it.hanzi }, style = MaterialTheme.typography.bodySmall, color = Night.muted, modifier = Modifier.padding(top = 6.dp))
                    Spacer(Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        com.dudlatitat.nextchapter.ui.components.SecondaryButton("Missed it", { vm.logTalk(turn.answers.first().hanzi, false); if (at + 1 < pack.turns.size) at++ else onNext() }, Modifier.weight(1f))
                        PrimaryButton("I had it", { vm.logTalk(turn.answers.first().hanzi, true); if (at + 1 < pack.turns.size) at++ else onNext() }, Modifier.weight(1f), color = Night.jade)
                    }
                }
            }
            right -> {
                val said = result?.second ?: tapped
                ReplyBubble(said ?: turn.answers.first(), Night.jade, "✓ 对了!")
                if (turn.answers.size > 1) Text("Also right: " + turn.answers.filter { it != said }.joinToString(" · ") { it.hanzi }, style = MaterialTheme.typography.bodySmall, color = Night.muted, modifier = Modifier.padding(top = 6.dp))
                Spacer(Modifier.height(14.dp))
                PrimaryButton(if (at + 1 < pack.turns.size) "Next" else "Finish", { if (at + 1 < pack.turns.size) at++ else onNext() }, Modifier.fillMaxWidth())
            }
            result != null || tapped != null -> {
                val miss = if (tapped != null) "You picked ${tapped!!.hanzi}" else when (result!!.first) {
                    Path.Heard.CLOSE -> "Close! Say it once more."
                    Path.Heard.NOTHING -> "Didn't catch that. Try again, a little louder."
                    else -> result.second?.let { "That sounded like ${it.hanzi} (${it.english})." } ?: "Not quite."
                }
                Text(miss, style = MaterialTheme.typography.bodyMedium, color = Night.rose)
                Spacer(Modifier.height(6.dp))
                Text("Answer: ${turn.answers.first().hanzi}  ${turn.answers.first().pinyin}", style = MaterialTheme.typography.bodyMedium, color = Night.ink)
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    MicButton(listener.recording, listener.level, listener.busy, onClick = { tapped = null; listen() })
                }
                TextButton(onClick = { tapped = turn.answers.first(); vm.speaker.say(turn.answers.first().hanzi) }, modifier = Modifier.align(Alignment.CenterHorizontally)) {
                    Text("Hear it and move on", color = Night.muted)
                }
            }
            !tap -> {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    MicButton(listener.recording, listener.level, listener.busy, onClick = listen)
                    Text(if (listener.recording) "Listening… tap to stop" else if (listener.busy) "Checking…" else "Answer out loud", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                    TextButton(onClick = { tap = true }) { Text("Can't talk right now? Tap instead", color = Night.muted) }
                }
            }
            else -> {
                choices.forEach { c ->
                    Box(
                        Modifier.fillMaxWidth().padding(vertical = 5.dp).heightIn(min = 56.dp).clip(RoundedCornerShape(16.dp))
                            .background(Night.card.copy(alpha = 0.55f)).border(1.dp, Night.outline.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                            .pressClick { tapped = c; vm.logTalk(turn.answers.first().hanzi, turn.answers.any { Path.norm(it.hanzi) == Path.norm(c.hanzi) }); vm.speaker.say(c.hanzi) }.padding(horizontal = 16.dp, vertical = 12.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Column {
                            HanziText(c.hanzi, 24f, align = null)
                            Text(c.pinyin, style = MaterialTheme.typography.bodySmall, color = Night.sun)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ReplyBubble(item: Path.Item, color: Color, label: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Column(
            Modifier.clip(RoundedCornerShape(topStart = 18.dp, topEnd = 4.dp, bottomEnd = 18.dp, bottomStart = 18.dp)).background(color.copy(alpha = 0.16f)).padding(14.dp),
            horizontalAlignment = Alignment.End,
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color)
            HanziText(item.hanzi, 28f, align = null)
            Text(item.pinyin, style = MaterialTheme.typography.bodySmall, color = Night.sun)
        }
    }
}

@Composable
private fun DoneStep(state: AppState, pack: Path.Pack, replay: Boolean, onDone: () -> Unit) {
    Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
        Spacer(Modifier.height(12.dp))
        HeroCard(accent = Night.jade) {
            Text(if (replay) "Nice conversation 💬" else "Pack done 🎉", style = MaterialTheme.typography.headlineSmall, color = Night.jade)
            Spacer(Modifier.height(6.dp))
            Text(
                if (replay) "Every time you say these out loud they stick a little more."
                else "These five are in your reviews now, asked the way conversations ask them: English first, you say it.",
                style = MaterialTheme.typography.bodyMedium, color = Night.ink.copy(alpha = 0.85f),
            )
            Spacer(Modifier.height(10.dp))
            pack.items.forEach { Text("${it.hanzi}  ${it.english}", style = MaterialTheme.typography.bodyMedium, color = Night.ink) }
            Spacer(Modifier.height(10.dp))
            val (d, t) = Path.progress(state)
            Text("Path: $d of $t packs" + if (d < t) " · one a day is plenty" else "", style = MonoStyle, color = Night.muted)
            Spacer(Modifier.height(14.dp))
            PrimaryButton("Done", onDone, Modifier.fillMaxWidth(), color = Night.jade)
        }
        Spacer(Modifier.height(24.dp))
    }
}
