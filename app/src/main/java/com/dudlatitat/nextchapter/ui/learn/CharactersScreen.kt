package com.dudlatitat.nextchapter.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import com.dudlatitat.nextchapter.data.Anatomy
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Characters
import com.dudlatitat.nextchapter.speech.AnatomyAsset
import com.dudlatitat.nextchapter.ui.components.Bar
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.HanziText
import com.dudlatitat.nextchapter.ui.components.HeroCard
import com.dudlatitat.nextchapter.ui.components.IconBadge
import com.dudlatitat.nextchapter.ui.components.PrimaryButton
import com.dudlatitat.nextchapter.ui.components.SubHeader
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.components.readable
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night

/**
 * 汉字 · Characters: one new character a day from your own phrases (most useful first), taken
 * apart (each part and what it gives: meaning or sound), with a memory story you can make your
 * own. Below: how much of your phrases you can now read, the path ahead, and Spot the character.
 */
@Composable
fun CharactersScreen(state: AppState, vm: MainViewModel, onBack: () -> Unit, onSpot: () -> Unit) {
    val context = LocalContext.current
    // ~150 KB to parse the first time: off the main thread.
    val anatomy by androidx.compose.runtime.produceState(emptyMap<String, Anatomy.Entry>()) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { AnatomyAsset.get(context) }
    }
    val path = remember(state.cards) { Characters.path(state) }
    var open by remember { mutableStateOf<String?>(null) }
    val todayChar = Characters.today(state)
    val doneToday = Characters.learnedToday(state)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).readable().padding(horizontal = screenGutter())) {
        SubHeader("Characters", onBack, zh = "汉字 · from your phrases")
        Spacer(Modifier.height(8.dp))
        val c = todayChar ?: doneToday
        if (c != null) {
            HeroCard(accent = if (todayChar == null) Night.jade else Night.sun) {
                Text(if (todayChar == null) "Today's character ✓" else "Today's character", style = MaterialTheme.typography.labelLarge, color = if (todayChar == null) Night.jade else Night.muted)
                CharDetail(state, vm, c, anatomy, saveLabel = if (todayChar != null) "Got it ✓" else null) { if (todayChar != null) vm.learnChar(c) }
                if (todayChar == null) Text("Next one tomorrow. 一天一个字.", style = MaterialTheme.typography.bodySmall, color = Night.muted, modifier = Modifier.padding(top = 8.dp))
            }
        } else if (path.isEmpty()) {
            GlassCard { Text("Study a few phrases first; your characters come from them.", style = MaterialTheme.typography.bodyMedium, color = Night.muted) }
        } else {
            GlassCard { Text("Every character in your phrases is learned. 了不起！", style = MaterialTheme.typography.titleMedium, color = Night.jade) }
        }

        // How much you can read now.
        Spacer(Modifier.height(12.dp))
        GlassCard {
            val learned = state.charsLearned.size
            val cov = Characters.learnedCoverage(state)
            Row(verticalAlignment = Alignment.Bottom) {
                Text(if (learned == 0) "${path.size}" else "$cov%", style = MaterialTheme.typography.headlineMedium, color = Night.sun)
                Spacer(Modifier.width(8.dp))
                Text(
                    if (learned == 0) "characters in your phrases" else "of your phrases' characters you know",
                    style = MaterialTheme.typography.bodyMedium, color = Night.ink, modifier = Modifier.padding(bottom = 6.dp),
                )
            }
            if (learned > 0) Bar(cov / 100f, Night.jade, Modifier.padding(vertical = 6.dp))
            Characters.headline(state)?.let { Text(it + ", so they come first.", style = MaterialTheme.typography.bodySmall, color = Night.muted) }
        }

        // Spot the character.
        Spacer(Modifier.height(12.dp))
        GlassCard(onClick = onSpot) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconBadge("找", Night.rose, 44.dp)
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text("Spot the character", style = MaterialTheme.typography.titleMedium, color = Night.ink)
                    Text(
                        "Your phrases with one character missing: pick it from look-alikes" +
                            (state.lookAlikeMisses.size.takeIf { it > 0 }?.let { " · $it mix-ups to fix" } ?: ""),
                        style = MaterialTheme.typography.bodySmall, color = Night.muted,
                    )
                }
                Text("›", style = MaterialTheme.typography.titleLarge, color = Night.muted)
            }
        }

        // The path: learned ones lit, the rest waiting. Tap any to see its parts.
        if (path.isNotEmpty()) {
            Spacer(Modifier.height(24.dp))
            Text("YOUR PATH · ${state.charsLearned.size}/${path.size}", style = MaterialTheme.typography.labelMedium, color = Night.muted)
            Spacer(Modifier.height(8.dp))
            val shown = path.take(maxOf(30, state.charsLearned.size + 12))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                shown.chunked(6).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { ch ->
                            val known = ch in state.charsLearned
                            val next = ch == todayChar
                            Box(
                                Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(12.dp))
                                    .background(if (known) Night.jade.copy(alpha = 0.18f) else Night.card.copy(alpha = 0.5f))
                                    .border(if (next) 2.dp else 1.dp, if (next) Night.sun else if (known) Night.jade.copy(alpha = 0.5f) else Night.outline.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                    .pressClick(haptic = false) { open = ch },
                                contentAlignment = Alignment.Center,
                            ) { Text(ch, fontSize = 24.sp, color = if (known) Night.ink else Night.muted) }
                        }
                        repeat(6 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
            }
        }
        Text(
            "Character parts and origins: Make Me a Hanzi (Arphic Public License).",
            style = MaterialTheme.typography.labelSmall, color = Night.muted.copy(alpha = 0.7f), modifier = Modifier.padding(top = 20.dp, bottom = 32.dp),
        )
    }
    open?.let { ch -> CharSheet(state, vm, ch, anatomy) { open = null } }
}

/** A character taken apart: big, its sound and meaning, each part with its role, your story, where you've seen it. */
@Composable
private fun CharDetail(state: AppState, vm: MainViewModel, c: String, anatomy: Map<String, Anatomy.Entry>, saveLabel: String?, onSave: () -> Unit) {
    val e = anatomy[c]
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 6.dp)) {
        Box(Modifier.pressClick { vm.speaker.say(c) }) { HanziText(c, 72f, align = null) }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            if (e != null && e.pinyin.isNotBlank()) Text(e.pinyin, style = MaterialTheme.typography.titleLarge, color = Night.sun)
            if (e != null) Text(Anatomy.meaningShort(e), style = MaterialTheme.typography.titleMedium, color = Night.ink)
            Text("🔊 tap to hear", style = MaterialTheme.typography.labelSmall, color = Night.muted)
        }
    }
    // The parts, and what each one does.
    val parts = e?.let { Anatomy.parts(it) }.orEmpty()
    if (parts.isNotEmpty()) {
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            parts.forEach { p ->
                val pe = anatomy[p]
                val role = Anatomy.role(e!!, p)
                val color = when (role) { "meaning" -> Night.jade; "sound" -> Night.violet; else -> Night.muted }
                Column(
                    Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(color.copy(alpha = 0.12f)).padding(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(p, fontSize = 28.sp, color = Night.ink)
                    pe?.let { Text(Anatomy.meaningShort(it), style = MaterialTheme.typography.labelMedium, color = Night.ink, textAlign = TextAlign.Center, maxLines = 2) }
                    if (role != null) Text(if (role == "meaning") "gives the meaning" else "gives the sound" + (pe?.pinyin?.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""), style = MaterialTheme.typography.labelSmall, color = color, textAlign = TextAlign.Center)
                }
            }
        }
    }
    // Your story (starts from the app's suggestion; make it yours).
    val suggestion = e?.let { Anatomy.story(it, anatomy) }
    var story by rememberSaveable(c, e != null) { mutableStateOf(state.charStories[c] ?: suggestion ?: "") }
    Spacer(Modifier.height(12.dp))
    OutlinedTextField(
        story, { story = it.take(200) }, modifier = Modifier.fillMaxWidth(),
        label = { Text("Your memory story") },
        placeholder = { Text("Picture it: what do the parts do together?") },
    )
    val usedIn = Characters.usedIn(state, c, 2)
    if (usedIn.isNotEmpty()) {
        Spacer(Modifier.height(8.dp))
        Text("In your phrases: " + usedIn.joinToString("  ·  ") { "${it.hanzi} ${it.english}" }, style = MaterialTheme.typography.bodySmall, color = Night.muted, maxLines = 2)
    }
    Spacer(Modifier.height(12.dp))
    if (saveLabel != null) {
        PrimaryButton(saveLabel, { if (story.isNotBlank()) vm.setCharStory(c, story); onSave() }, Modifier.fillMaxWidth())
    } else if (story != (state.charStories[c] ?: suggestion ?: "")) {
        TextButton(onClick = { vm.setCharStory(c, story) }) { Text("Save story", color = Night.sun) }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CharSheet(state: AppState, vm: MainViewModel, c: String, anatomy: Map<String, Anatomy.Entry>, onClose: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onClose, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true), containerColor = Night.ground1) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 28.dp)) {
            CharDetail(state, vm, c, anatomy, saveLabel = null) {}
            val known = c in state.charsLearned
            TextButton(onClick = { if (known) vm.unlearnChar(c) else vm.learnChar(c) }) {
                Text(if (known) "✓ Learned · tap to undo" else "I know this one", color = if (known) Night.jade else Night.sun)
            }
        }
    }
}

// ---------------- Spot the character ----------------

/** 找字 · Spot the character: a phrase with one character missing; pick it from look-alikes. */
@Composable
fun SpotScreen(state: AppState, vm: MainViewModel, onBack: () -> Unit, n: Int = 10, quiet: Boolean = false) {
    BackHandler(onBack = onBack)
    com.dudlatitat.nextchapter.ui.components.FocusMode()
    val context = LocalContext.current
    // Wait for the anatomy data (a moment) so options can be characters that share a part.
    val anatomy by androidx.compose.runtime.produceState<Map<String, Anatomy.Entry>?>(null) {
        value = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) { AnatomyAsset.get(context) }
    }
    val a = anatomy ?: return
    val round = remember {
        val path = Characters.path(state)
        fun parts(c: String) = a[c]?.let { Anatomy.parts(it) }.orEmpty()
        Characters.round(state, n, similar = { c -> Characters.sharingParts(c, path, ::parts) })
    }
    var i by rememberSaveable { mutableIntStateOf(0) }
    var picked by remember { mutableStateOf<String?>(null) }
    var right by rememberSaveable { mutableIntStateOf(0) }
    val mixups = remember { mutableStateListOf<Pair<String, String>>() }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).readable().padding(horizontal = screenGutter())) {
        SubHeader("Spot the character", onBack, zh = "找字" + if (round.isNotEmpty() && i < round.size) " · ${i + 1} of ${round.size}" else "", handleBack = false)
        if (round.isEmpty()) {
            GlassCard { Text("Study a few more phrases first; this game uses your own.", style = MaterialTheme.typography.bodyMedium, color = Night.muted) }
            return@Column
        }
        if (i >= round.size) {
            Spacer(Modifier.height(12.dp))
            HeroCard(accent = Night.rose) {
                Text("$right / ${round.size}", style = MaterialTheme.typography.displaySmall, color = if (right * 10 >= round.size * 8) Night.jade else Night.sun)
                Text(if (right == round.size) "Every one. 眼力真好!" else "Mix-ups come back next time so they stick.", style = MaterialTheme.typography.bodyMedium, color = Night.muted)
                if (mixups.isNotEmpty()) {
                    Spacer(Modifier.height(10.dp))
                    mixups.distinct().forEach { (a, b) -> Text("$a  not  $b", style = MaterialTheme.typography.titleMedium, color = Night.ink) }
                }
                Spacer(Modifier.height(14.dp))
                PrimaryButton("Done", onBack, Modifier.fillMaxWidth(), color = Night.rose)
            }
            return@Column
        }
        val q = round[i]
        // Progress dots.
        Row(Modifier.padding(vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            round.indices.forEach { k -> Box(Modifier.size(8.dp).clip(CircleShape).background(if (k < i) Night.rose else if (k == i) Night.ink else Night.outline)) }
        }
        GlassCard(highlight = true) {
            Text(q.english, style = MaterialTheme.typography.titleMedium, color = Night.ink)
            Text(q.pinyin, style = MaterialTheme.typography.bodyMedium, color = Night.sun)
            Spacer(Modifier.height(14.dp))
            // The phrase with its gap; the gap fills once you pick.
            HanziText(if (picked == null) q.shown else q.hanzi, 44f, modifier = Modifier.fillMaxWidth())
        }
        Spacer(Modifier.height(14.dp))
        q.options.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(vertical = 5.dp)) {
                row.forEach { o ->
                    val tone: Color = when {
                        picked == null -> Night.outline
                        o == q.answer -> Night.jade
                        o == picked -> Night.rose
                        else -> Night.outline.copy(alpha = 0.4f)
                    }
                    val bg by animateColorAsState(if (picked != null && (o == q.answer || o == picked)) tone.copy(alpha = 0.18f) else Night.card.copy(alpha = 0.55f), label = "spotBg")
                    Box(
                        Modifier.weight(1f).heightIn(min = 88.dp).clip(RoundedCornerShape(18.dp)).background(bg).border(1.5.dp, tone, RoundedCornerShape(18.dp))
                            .pressClick(enabled = picked == null) {
                                picked = o
                                if (o == q.answer) right++ else { vm.spotMiss(q.answer, o); mixups.add(q.answer to o) }
                                if (!quiet) vm.speaker.say(q.hanzi)
                            },
                        contentAlignment = Alignment.Center,
                    ) { Text(o, fontSize = 40.sp, color = Night.ink) }
                }
            }
        }
        if (picked != null) {
            Spacer(Modifier.height(8.dp))
            if (picked != q.answer) Text("${q.answer}, not $picked. Look at the difference, then go on.", style = MaterialTheme.typography.bodyMedium, color = Night.rose)
            state.charStories[q.answer]?.let { Text("Your story for ${q.answer}: $it", style = MaterialTheme.typography.bodySmall, color = Night.muted, modifier = Modifier.padding(top = 4.dp)) }
            Spacer(Modifier.height(12.dp))
            PrimaryButton(if (i + 1 < round.size) "Next" else "See how I did", {
                picked = null
                i++
                if (i >= round.size) vm.spotDone()
            }, Modifier.fillMaxWidth(), color = Night.rose)
        }
        Spacer(Modifier.height(32.dp))
    }
}
