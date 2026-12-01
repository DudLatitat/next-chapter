package com.dudlatitat.nextchapter.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Placement
import com.dudlatitat.nextchapter.data.PlacementResult
import com.dudlatitat.nextchapter.data.today
import com.dudlatitat.nextchapter.speech.Offline
import com.dudlatitat.nextchapter.speech.Recorder
import com.dudlatitat.nextchapter.speech.WavFile
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.HeroCard
import com.dudlatitat.nextchapter.ui.components.PrimaryButton
import com.dudlatitat.nextchapter.ui.components.SubHeader
import com.dudlatitat.nextchapter.ui.components.readable
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * 水平测试 · Placement test (about 10 minutes, a quiet room). Part 1: hear each sentence once,
 * count to two, say it back (no text shown, no replays). Part 2: talk about your day for up to
 * two minutes. Scores and recordings are kept so the same test later shows real change.
 */
@Composable
fun PlacementScreen(state: AppState, vm: MainViewModel, onBack: () -> Unit) {
    com.dudlatitat.nextchapter.ui.components.FocusMode()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var stage by remember { mutableStateOf("intro") } // intro, ei, free, done
    var i by remember { mutableIntStateOf(0) }
    val scores = remember { mutableStateMapOf<String, Int>() }
    var phase by remember { mutableStateOf("listen") } // listen, wait, record, busy
    var recording by remember { mutableStateOf(false) }
    var level by remember { mutableFloatStateOf(0f) }
    var stop by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<PlacementResult?>(null) }
    var saved by remember { mutableStateOf<String?>(null) }
    var secondsLeft by remember { mutableIntStateOf(Placement.FREE_SECONDS) }
    val date = remember { java.time.LocalDate.now().toString() }
    var confirmLeave by remember { mutableStateOf(false) }
    BackHandler { if (stage == "intro" || stage == "done") onBack() else confirmLeave = true }
    if (confirmLeave) androidx.compose.material3.AlertDialog(
        onDismissRequest = { confirmLeave = false }, containerColor = Night.ground1,
        title = { Text("Stop the test?") }, text = { Text("Nothing is saved until the end. You can take it again any time.") },
        confirmButton = { TextButton(onClick = { confirmLeave = false }) { Text("Keep going", color = Night.sun) } },
        dismissButton = { TextButton(onClick = { confirmLeave = false; onBack() }) { Text("Stop", color = Night.muted) } },
    )

    // Part 1: play once, a two-second pause, then you repeat.
    LaunchedEffect(stage, i) {
        if (stage != "ei") return@LaunchedEffect
        val s = Placement.sentences[i]
        phase = "listen"
        vm.speaker.say(s.hanzi)
        delay((900 + s.syllables * 320).toLong())
        phase = "wait"
        delay(2000)
        phase = "record"
    }

    fun recordSentence() {
        val s = Placement.sentences[i]
        scope.launch {
            recording = true; stop = false
            val clip = Recorder.record(maxSeconds = 4f + s.syllables * 0.6f, stop = { stop }, level = { level = it })
            recording = false; phase = "busy"
            val heard = Offline.recognize(context, clip, null)
            scores[s.id] = Placement.score(if (heard.ok) heard.text else "", s.hanzi)
            WavFile.save(context, "placement-$date-${s.id}.wav", clip)
            if (i + 1 < Placement.sentences.size) i++ else stage = "free"
        }
    }

    fun recordFree() {
        scope.launch {
            recording = true; stop = false; secondsLeft = Placement.FREE_SECONDS
            val started = System.currentTimeMillis()
            val tick = launch { while (true) { secondsLeft = (Placement.FREE_SECONDS - ((System.currentTimeMillis() - started) / 1000).toInt()).coerceAtLeast(0); delay(500) } }
            val clip = Recorder.record(maxSeconds = Placement.FREE_SECONDS.toFloat(), stop = { stop }, level = { level = it })
            tick.cancel()
            recording = false; phase = "busy"
            val heard = Offline.recognize(context, clip, null)
            val chars = if (heard.ok) com.dudlatitat.nextchapter.data.Path.norm(heard.text) else ""
            val file = "placement-$date-free.wav"
            saved = WavFile.save(context, file, clip)
            val r = PlacementResult(today(), scores.toMap(), chars.length, chars.toSet().size, WavFile.voicedSeconds(clip), file)
            result = r
            vm.savePlacement(r)
            stage = "done"
        }
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).readable().padding(horizontal = screenGutter())) {
        SubHeader("Placement test", { if (stage == "intro" || stage == "done") onBack() else confirmLeave = true }, zh = "水平测试 · about 10 minutes", handleBack = false)
        Spacer(Modifier.height(8.dp))
        when (stage) {
            "intro" -> HeroCard(accent = Night.violet) {
                Text("A baseline, not a grade", style = MaterialTheme.typography.titleLarge, color = Night.ink)
                Spacer(Modifier.height(8.dp))
                listOf(
                    "Part 1 · 20 sentences, short to long. You hear each once (no text), count to two in your head, then say it back. Say whatever you caught; partial is fine.",
                    "Part 2 · Talk about your day in Chinese for up to 2 minutes: what you did, ate, how you feel. Repeating yourself is fine.",
                    "A quiet room, phone close. Your recordings are saved to Downloads/NextChapter so they can be scored again later.",
                ).forEach { Text("•  $it", style = MaterialTheme.typography.bodyMedium, color = Night.ink.copy(alpha = 0.85f), modifier = Modifier.padding(vertical = 3.dp)) }
                state.placements.lastOrNull()?.let { Text("Last test: ${com.dudlatitat.nextchapter.data.Road.weekdayDate(it.day, today())} · ${Placement.total(it)}/${Placement.maxTotal}", style = MonoStyle, color = Night.muted, modifier = Modifier.padding(top = 8.dp)) }
                Spacer(Modifier.height(14.dp))
                PrimaryButton("Start part 1", { stage = "ei"; i = 0; scores.clear() }, Modifier.fillMaxWidth(), color = Night.violet)
            }
            "ei" -> {
                val s = Placement.sentences[i]
                Text("Part 1 · ${i + 1} of ${Placement.sentences.size} · ${s.syllables} syllables", style = MaterialTheme.typography.labelMedium, color = Night.muted)
                Spacer(Modifier.height(16.dp))
                GlassCard(highlight = true) {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            when (phase) { "listen" -> "👂 Listen…"; "wait" -> "Count to two…"; "busy" -> "Got it"; else -> if (recording) "Say it back · tap when done" else "Your turn: tap and say it back" },
                            style = MaterialTheme.typography.headlineSmall, color = if (phase == "record") Night.sun else Night.ink, textAlign = TextAlign.Center,
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                if (phase == "record") Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    MicButton(recording, level, false, onClick = { if (recording) stop = true else recordSentence() })
                    TextButton(onClick = { scores[s.id] = 0; if (i + 1 < Placement.sentences.size) i++ else stage = "free" }) { Text("I didn't catch any of it", color = Night.muted) }
                }
            }
            "free" -> {
                Text("Part 2 · your day", style = MaterialTheme.typography.labelMedium, color = Night.muted)
                Spacer(Modifier.height(12.dp))
                GlassCard(highlight = true) {
                    Text("Tell me about your day, in Chinese", style = MaterialTheme.typography.titleLarge, color = Night.ink)
                    Text("What you did, where you went, what you ate, how you feel, what's next. Keep going as long as you can; up to 2 minutes.", style = MaterialTheme.typography.bodyMedium, color = Night.muted)
                }
                Spacer(Modifier.height(20.dp))
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (phase == "busy") Text("Checking…", style = MaterialTheme.typography.bodyMedium, color = Night.muted)
                    else {
                        MicButton(recording, level, false, onClick = { if (recording) stop = true else recordFree() })
                        Text(if (recording) "%d:%02d left · tap to finish".format(secondsLeft / 60, secondsLeft % 60) else "Tap to start talking", style = MonoStyle, color = Night.muted)
                    }
                }
            }
            "done" -> result?.let { r ->
                HeroCard(accent = Night.jade) {
                    Text("Baseline saved", style = MaterialTheme.typography.labelLarge, color = Night.jade)
                    Text("${Placement.total(r)} / ${Placement.maxTotal}", style = MaterialTheme.typography.displaySmall, color = Night.ink)
                    Text("Repeat-after-me points", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                    Spacer(Modifier.height(10.dp))
                    Text("Span: ${Placement.span(r)} syllables (the longest sentence you said back well)", style = MaterialTheme.typography.bodyMedium, color = Night.ink)
                    Text("Your day: ${r.freeChars} characters heard, ${r.freeUnique} different, ${r.freeVoiced} s of speech" + (Placement.rate(r).takeIf { it > 0 }?.let { " · $it per minute" } ?: ""), style = MaterialTheme.typography.bodyMedium, color = Night.ink)
                    Placement.change(state.placements + r)?.let { Text("Since your first test: $it", style = MaterialTheme.typography.bodyMedium, color = Night.jade, modifier = Modifier.padding(top = 6.dp)) }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Scored by the offline recognizer, so treat the numbers as rough; the change between tests is what matters. " +
                            (saved?.let { "Recordings: $it" } ?: "The recordings couldn't be saved."),
                        style = MaterialTheme.typography.bodySmall, color = Night.muted,
                    )
                    Spacer(Modifier.height(14.dp))
                    PrimaryButton("Done", onBack, Modifier.fillMaxWidth(), color = Night.jade)
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}
