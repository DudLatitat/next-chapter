package com.dudlatitat.nextchapter.ui.learn

import androidx.compose.ui.draw.clip
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.launch
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.toMutableStateList
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.ui.components.HanziText
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Card
import com.dudlatitat.nextchapter.data.Deck
import com.dudlatitat.nextchapter.data.Decks
import com.dudlatitat.nextchapter.data.Grade
import com.dudlatitat.nextchapter.data.Srs
import com.dudlatitat.nextchapter.data.today
import com.dudlatitat.nextchapter.ui.components.Bar
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.readable
import com.dudlatitat.nextchapter.ui.components.Collapsible
import com.dudlatitat.nextchapter.ui.components.Pill
import com.dudlatitat.nextchapter.ui.components.PinyinText
import com.dudlatitat.nextchapter.ui.components.ScreenTitle
import com.dudlatitat.nextchapter.ui.components.SectionLabel
import com.dudlatitat.nextchapter.ui.theme.Night

@Composable
fun LearnScreen(
    state: AppState, vm: MainViewModel, startReview: Boolean, onReviewStarted: () -> Unit, startRedo: Boolean = false, startTool: String? = null,
    startDeck: String? = null, onDeckOpened: () -> Unit = {}, onLeave: () -> Unit = {},
) {
    var reviewing by rememberSaveable { mutableStateOf(false) }
    var redoing by rememberSaveable { mutableStateOf(false) }
    var drill by rememberSaveable { mutableStateOf<String?>(null) }
    var openDeck by rememberSaveable { mutableStateOf<String?>(null) }
    var tool by rememberSaveable { mutableStateOf<String?>(null) }
    var calibrating by rememberSaveable { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }

    LaunchedEffect(startTool) {
        if (startTool == "add") { adding = true; onReviewStarted() } // shortcut: straight to "add a phrase"
        else if (startTool != null) { reviewing = false; redoing = false; openDeck = null; tool = startTool; onReviewStarted() }
    }
    // Opening a deck from elsewhere (Progress → By deck).
    LaunchedEffect(startDeck) { if (startDeck != null) { openDeck = startDeck; onDeckOpened() } }
    LaunchedEffect(startReview, startRedo) {
        if (startReview) { tool = null; openDeck = null; reviewing = true; onReviewStarted() }
        if (startRedo) { redoing = true; onReviewStarted() }
    }

    // Where we are, as one key: sub-screens slide in and out, the overview keeps its place.
    val dest = when {
        calibrating -> "calibrate"
        reviewing -> "review"
        redoing -> "redo"
        drill != null -> "drill:$drill"
        tool != null -> "tool:$tool"
        openDeck != null -> "deck:$openDeck"
        else -> "overview"
    }
    // Opened from Today (a ring): closing the review or game goes back to Today.
    var fromOutside by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(startReview, startRedo, startTool) { if (startReview || startRedo || (startTool != null && startTool != "add")) fromOutside = true }
    var lastDest by remember { mutableStateOf(dest) }
    LaunchedEffect(dest) {
        if (dest == "overview" && lastDest != "overview" && fromOutside) { fromOutside = false; onLeave() }
        lastDest = dest
    }
    com.dudlatitat.nextchapter.ui.components.SubNav(dest, isRoot = { it == "overview" }, label = "learn") { d ->
        when {
            d == "calibrate" -> CalibrateScreen(vm, onDone = { calibrating = false })
            d == "review" -> Review(state, vm, onClose = { reviewing = false }, onCalibrate = { calibrating = true })
            d == "redo" -> Review(state, vm, onClose = { redoing = false }, onCalibrate = { calibrating = true }, practice = true)
            d.startsWith("drill:") -> ToneTrainer(vm, onBack = { drill = null }, onCalibrate = { calibrating = true }, focus = d.removePrefix("drill:").split(",").map { it.toInt() }.toSet())
            d.startsWith("deck:") -> DeckDetail(Decks.first { it.id == d.removePrefix("deck:") }, state, vm, onBack = { openDeck = null }, onAdd = { adding = true })
            d.startsWith("tool:") -> when (d.removePrefix("tool:")) {
                "lookup" -> { val nav = com.dudlatitat.nextchapter.ui.components.LocalAppNav.current; LaunchedEffect(Unit) { tool = null; nav.openSearch() } }
                "dialogues" -> DialoguesScreen(vm, onBack = { tool = "dinner" }, onCalibrate = { calibrating = true })
                "writing" -> WritingScreen(state, vm, onBack = { tool = null })
                "drive" -> DriveScreen(vm, onBack = { tool = null })
                "path" -> PathScreen(state, vm, onBack = { tool = null })
                "quiet" -> QuietBreakScreen(state, vm, onBack = { tool = null })
                "placement" -> PlacementScreen(state, vm, onBack = { tool = null })
                "chars" -> CharactersScreen(state, vm, onBack = { tool = null }, onSpot = { tool = "spot" })
                "spot" -> SpotScreen(state, vm, onBack = { tool = null })
                "grammar" -> GrammarScreen(state, vm, onBack = { tool = null })
                "stories" -> StoriesScreen(state, vm, onBack = { tool = null })
                "build" -> BuildScreen(state, vm, onBack = { tool = null }, onCalibrate = { calibrating = true })
                "culture" -> CultureScreen(vm, onBack = { tool = null })
                "tones" -> ToneTrainer(vm, onBack = { tool = null }, onCalibrate = { calibrating = true })
                "phrasebook" -> PhrasebookScreen(state, vm, onBack = { tool = null })
                "callouts" -> CalloutScreen(state, vm, onBack = { tool = null })
                "dinner" -> DinnerScreen(state, vm, onBack = { tool = null }, onListen = { tool = "dialogues" })
                "numbers" -> NumbersScreen(state, vm, onBack = { tool = null })
                "family" -> FamilyScreen(state, vm, onBack = { tool = null })
                "prayer" -> LadderScreen(state, vm, onBack = { tool = null })
                "texts" -> TextingScreen(state, vm, onBack = { tool = null })
                "sprint" -> SprintScreen(state, vm, onBack = { tool = null })
                else -> LaunchedEffect(Unit) { tool = null }
            }
            else -> Overview(
                state, onReview = { reviewing = true }, onDeck = { openDeck = it }, onAdd = { adding = true }, onTool = { tool = it },
                onRedo = { redoing = true }, onDrill = { a, b -> drill = "$a,$b" },
            )
        }
    }

    // 🔍 How do I say… opens over the Chinese tab (it's a quick look-up, not a screen).
    if (adding) AddPhraseDialog(onDismiss = { adding = false }) { h, p, e -> vm.addCard(h, p, e); adding = false }
}

@Composable
private fun Overview(
    state: AppState, onReview: () -> Unit, onDeck: (String) -> Unit, onAdd: () -> Unit, onTool: (String) -> Unit,
    onRedo: () -> Unit, onDrill: (Int, Int) -> Unit,
) {
    val day = today()
    val doneToday = remember(state, day) { state.cards.count { it.last == day } }
    val queue = remember(state, day) { Srs.queue(state, day) }
    val wide = com.dudlatitat.nextchapter.ui.components.isWide()
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = com.dudlatitat.nextchapter.ui.components.screenGutter(), vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            val facts = remember(state, day) { com.dudlatitat.nextchapter.data.Status.chinese(state, day) }
            com.dudlatitat.nextchapter.ui.components.TabHeader("Chinese", "中文", facts.map { com.dudlatitat.nextchapter.ui.components.Fact(it) }, showSearch = false)
        }
        item { val nav = com.dudlatitat.nextchapter.ui.components.LocalAppNav.current; SearchPill(onClick = nav.openSearch) }
        val hero: @Composable () -> Unit = {
            com.dudlatitat.nextchapter.ui.components.HeroCard {
                // Today's slice, never the backlog: "6 for today", then "Keep going? 10 more".
                val slice = remember(state, day) { com.dudlatitat.nextchapter.data.DayPlan.slice(state, day) }
                val reviewed = state.days[day]?.reviews ?: 0
                val left = (slice - reviewed).coerceAtLeast(0)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        when {
                            queue.isEmpty() -> {
                                Text("All caught up ✓", style = MaterialTheme.typography.headlineSmall, color = Night.jade)
                                Text("New phrases arrive tomorrow", style = MaterialTheme.typography.bodyMedium, color = Night.muted)
                            }
                            left > 0 -> {
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text("$left", style = MaterialTheme.typography.displaySmall, color = Night.sun)
                                    Spacer(Modifier.width(8.dp))
                                    Text("for today", style = MaterialTheme.typography.titleMedium, color = Night.ink, modifier = Modifier.padding(bottom = 6.dp))
                                }
                                Text("about ${maxOf(1, left / 2)} min", style = MaterialTheme.typography.bodyMedium, color = Night.muted)
                            }
                            else -> {
                                Text("Today's done ✓", style = MaterialTheme.typography.headlineSmall, color = Night.jade)
                                Text("Keep going? ${com.dudlatitat.nextchapter.data.DayPlan.daily(state)} more, if you feel like it.", style = MaterialTheme.typography.bodyMedium, color = Night.muted)
                            }
                        }
                    }
                    // Never a dead end: caught up, the big button plays today's game instead.
                    val game = remember(state, day) { com.dudlatitat.nextchapter.data.DayPlan.pickGame(state, day) }
                    Button(
                        onClick = { if (queue.isEmpty()) onTool(game) else onReview() },
                        modifier = Modifier.height(56.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = if (queue.isEmpty()) Night.rose else Night.sun, contentColor = Night.ground2),
                    ) {
                        Icon(Icons.Rounded.PlayArrow, null)
                        Text(when { queue.isEmpty() -> " Play"; left > 0 -> " Practice"; else -> " ${com.dudlatitat.nextchapter.data.DayPlan.daily(state)} more" }, style = MaterialTheme.typography.titleMedium)
                    }
                }
                val real = state.realUses.map { it.id }.toSet().size
                if (doneToday > 0 || real > 0) Row(verticalAlignment = Alignment.CenterVertically) {
                    if (doneToday > 0) TextButton(onClick = onRedo, contentPadding = PaddingValues(horizontal = 0.dp)) { Text("↻ Redo today ($doneToday)", color = Night.sun) }
                    if (doneToday > 0 && real > 0) Spacer(Modifier.width(12.dp))
                    // Said it for real ★: the count that matters most.
                    if (real > 0) Pill("★ $real said for real", Night.sun)
                }
                Spacer(Modifier.height(10.dp))
                SuggestedNext(state, onTool, onDeck)
            }
        }
        // Practice: four situations; each opens a sheet with its tools (all 17 are one tap deeper).
        val practice: @Composable () -> Unit = {
            Column {
                SectionLabel("Practice")
                Spacer(Modifier.height(4.dp))
                SituationPanel(state, onTool)
            }
        }
        val decks: @Composable () -> Unit = {
            val visible = Decks.filter { d -> d.id != "mine" || state.cards.any { it.deck == "mine" } }
            val (started, rest) = visible.partition { d -> state.cards.any { it.deck == d.id && !it.isNew } }
            val cols = if (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp >= 600) 3 else 2
            val grid: @Composable (List<Deck>) -> Unit = { list ->
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    list.chunked(cols).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { deck -> DeckTile(deck, state, Modifier.weight(1f)) { onDeck(deck.id) } }
                            repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                        }
                    }
                }
            }
            // The decks you're in, open; the rest wait folded (no wall of "0/293").
            Collapsible("learn.decks2", "Your decks · ${started.size}", summary = started.joinToString(" · ") { it.hanzi }.ifEmpty { "Tap to start one" }, defaultOpen = true) {
                if (started.isNotEmpty()) grid(started)
                TextButton(onClick = onAdd) {
                    Icon(Icons.Rounded.Add, null, tint = Night.sun)
                    Spacer(Modifier.width(4.dp))
                    Text("Add phrase", color = Night.sun)
                }
            }
            if (rest.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))
                Collapsible("learn.moredecks", "More decks · ${rest.size}", summary = "Start one when you're ready") { grid(rest) }
            }
        }
        // Ready for her family: the ladder of real situations, climbed from what you've done.
        val ready: @Composable () -> Unit = {
            com.dudlatitat.nextchapter.ui.today.ReadyLadder(state) { t ->
                when {
                    t.startsWith("deck:") -> onDeck(t.removePrefix("deck:"))
                    t.startsWith("talk:") -> onTool("dinner")
                    t.startsWith("texts:") -> onTool("texts")
                    else -> onTool(t)
                }
            }
        }
        // Unfolded: review and practice on the left, readiness and decks on the right.
        if (wide) item { com.dudlatitat.nextchapter.ui.components.TwoPanes({ hero(); practice() }, { ready(); decks() }) }
        else { item { hero() }; item { practice() }; item { ready() }; item { decks() } }
        // Then your tones and how it's going.
        // "How it's going" at a reading width (stretched across the inner screen, its grid and stats scattered).
        item {
            com.dudlatitat.nextchapter.ui.components.Centered {
                Collapsible("learn.progress", "How it's going", summary = "Your week, tones and the last 12 weeks") {
                    WeakTones(state, onDrill)
                    Spacer(Modifier.height(12.dp))
                    com.dudlatitat.nextchapter.ui.progress.ChineseProgress(state, onOpenDeck = onDeck)
                }
            }
        }
    }
}

/** One deck as a small tile: Chinese name, English name, progress. */
@Composable
private fun DeckTile(deck: Deck, state: AppState, modifier: Modifier, onClick: () -> Unit) {
    val cards = state.cards.filter { it.deck == deck.id }
    val started = cards.count { !it.isNew }
    Column(
        modifier.pressClick(onClick = onClick).clip(androidx.compose.foundation.shape.RoundedCornerShape(16.dp)).background(Night.ground2.copy(alpha = 0.5f))
            .padding(10.dp),
    ) {
        Text(deck.hanzi, fontSize = 15.sp, color = Night.sun, maxLines = 1)
        Text(deck.title, style = MaterialTheme.typography.labelLarge, color = Night.ink, maxLines = 1, overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis)
        Spacer(Modifier.height(4.dp))
        Bar(if (cards.isEmpty()) 0f else started.toFloat() / cards.size, Night.jade)
        val opensIn = if (deck.id == "trip") com.dudlatitat.nextchapter.data.TripPrep.opensIn(state, com.dudlatitat.nextchapter.data.today()) else null
        Text(
            if (opensIn != null) "🔒 opens in $opensIn ${if (opensIn == 1L) "day" else "days"}" else "$started/${cards.size}",
            style = MaterialTheme.typography.labelSmall, color = if (opensIn != null) Night.rose else Night.muted,
        )
    }
}

/** One deck as a single compact line: name, progress bar, count. */
@Composable
private fun DeckRow(deck: Deck, state: AppState, onClick: () -> Unit) {
    val cards = state.cards.filter { it.deck == deck.id }
    val started = cards.count { !it.isNew }
    val known = cards.count { it.isKnown }
    Row(Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(deck.hanzi, fontSize = if (deck.hanzi.length > 3) 13.sp else 17.sp, maxLines = 1, color = Night.sun, modifier = Modifier.width(60.dp))
        Column(Modifier.weight(1f)) {
            Text(deck.title, style = MaterialTheme.typography.bodyLarge, color = Night.ink)
            Bar(if (cards.isEmpty()) 0f else started.toFloat() / cards.size, Night.jade)
        }
        Spacer(Modifier.width(10.dp))
        Text(if (known > 0) "$known✓ $started/${cards.size}" else "$started/${cards.size}", style = MaterialTheme.typography.labelMedium, color = Night.muted)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DeckDetail(deck: Deck, state: AppState, vm: MainViewModel, onBack: () -> Unit, onAdd: () -> Unit) {
    BackHandler(onBack = onBack)
    var confirmDelete by remember { mutableStateOf<Card?>(null) }
    val cards = state.cards.filter { it.deck == deck.id }
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = com.dudlatitat.nextchapter.ui.components.screenGutter(), vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Night.ink) }
                Column(Modifier.weight(1f)) {
                    Text(deck.title, style = MaterialTheme.typography.headlineMedium, color = Night.ink)
                    Text("${deck.hanzi} · tap to listen", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                }
                if (deck.id == "mine") IconButton(onClick = onAdd) { Icon(Icons.Rounded.Add, "Add", tint = Night.sun) }
            }
        }
        items(cards, key = { it.id }) { card ->
            Box(
                Modifier.combinedClickable(
                    onClick = { vm.speaker.say(card.hanzi) },
                    onLongClick = { if (card.custom) confirmDelete = card },
                ),
            ) {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            HanziText(card.hanzi, 22f, align = null)
                            PinyinText(card.pinyin, style = MaterialTheme.typography.bodyMedium)
                            Text(card.english, style = MaterialTheme.typography.bodyMedium, color = Night.muted)
                        }
                        RealStar(state, card, vm)
                        when {
                            card.isKnown -> Pill("Known", Night.jade)
                            !card.isNew -> Pill("Learning", Night.violet)
                            else -> Pill("New", Night.muted)
                        }
                    }
                }
            }
        }
        if (deck.id == "mine") item {
            Text("Long-press a phrase to delete it.", style = MaterialTheme.typography.bodySmall, color = Night.muted, modifier = Modifier.padding(4.dp))
        }
    }
    confirmDelete?.let { card ->
        AlertDialog(
            onDismissRequest = { confirmDelete = null },
            title = { Text("Delete phrase?") },
            text = { Text("${card.hanzi} · ${card.english}") },
            confirmButton = { TextButton(onClick = { vm.deleteCard(card); confirmDelete = null }) { Text("Delete", color = Night.coral) } },
            dismissButton = { TextButton(onClick = { confirmDelete = null }) { Text("Keep") } },
        )
    }
}

/** Which side of the card you're quizzed on. */
private enum class Direction { READ, SAY, LISTEN }

@OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
private fun Review(state: AppState, vm: MainViewModel, onClose: () -> Unit, onCalibrate: () -> Unit, practice: Boolean = false) {
    // A session gets the whole screen: no tab bar to tap by accident.
    com.dudlatitat.nextchapter.ui.components.FocusMode()
    BackHandler(onBack = onClose)
    val payBefore = com.dudlatitat.nextchapter.ui.components.rememberBefore(vm)
    // The queue as it was when the session started; misses go back to the end. Practice mode
    // replays today's cards without touching their schedule.
    // Saveable, so glancing at another tab (or folding the phone) keeps your place in the session.
    val queue = rememberSaveable(saver = idListSaver) {
        mutableStateListOf<String>().apply {
            addAll(if (practice) today().let { d -> state.cards.filter { it.last == d }.shuffled().map { it.id } } else Srs.queue(state).take(com.dudlatitat.nextchapter.data.DayPlan.sessionLimit(state)).map { it.id })
        }
    }
    val startedAt = remember { System.currentTimeMillis() }
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { vm.logSeconds(((System.currentTimeMillis() - startedAt) / 1000).toInt()) }
    }
    // Path first: reviews ask the way a conversation does (English → you say it).
    var direction by rememberSaveable { mutableStateOf(if (state.pathMode) Direction.SAY else Direction.READ) }
    fun gradeCard(card: Card, g: Grade) { if (!practice) vm.grade(card, g, direction.name.lowercase()) }
    val total = rememberSaveable { queue.size.coerceAtLeast(1) }
    var done by rememberSaveable { mutableIntStateOf(0) }
    // Today's reviews before this session, so the bar continues from Today's "4/10" instead of restarting at 0.
    val before = rememberSaveable { if (practice) 0 else (state.days[today()]?.reviews ?: 0) }
    var shown by rememberSaveable { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }
    // Phrases missed at least once this session, for the summary at the end.
    val missed = rememberSaveable(saver = idListSaver) { mutableStateListOf<String>() }
    val haptic = androidx.compose.ui.platform.LocalHapticFeedback.current
    // The grade just made, for a few seconds: Undo puts the card back exactly as it was.
    var undo by remember { mutableStateOf<Pair<Card, Grade>?>(null) }
    var lastGrade by remember { mutableStateOf(Grade.GOOD) }
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    LaunchedEffect(undo) { if (undo != null) { kotlinx.coroutines.delay(4000); undo = null } }

    val card = queue.firstOrNull()?.let { id -> state.cards.firstOrNull { it.id == id } }

    fun advance(c: Card, g: Grade) {
        haptic.performHapticFeedback(androidx.compose.ui.hapticfeedback.HapticFeedbackType.TextHandleMove)
        undo = c to g
        lastGrade = g
        gradeCard(c, g)
        queue.removeAt(0)
        if (g == Grade.AGAIN) { queue.add(c.id); if (c.id !in missed) missed.add(c.id) } else done++
        shown = false
    }
    fun takeBack() {
        val (before, g) = undo ?: return
        if (!practice) vm.ungrade(before)
        if (g == Grade.AGAIN) { val i = queue.lastIndexOf(before.id); if (i >= 0) queue.removeAt(i) } else done = (done - 1).coerceAtLeast(0)
        queue.add(0, before.id)
        shown = true
        undo = null
    }

    LaunchedEffect(card?.id) {
        if (card == null) { if (!practice) vm.finishedSession() }
        else if (direction != Direction.SAY) vm.speaker.say(card.hanzi)
    }

    if (speaking && card != null) SpeakSheet(card, vm, onCalibrate, onDismiss = { speaking = false })

    Column(Modifier.fillMaxSize().readable().padding(horizontal = com.dudlatitat.nextchapter.ui.components.screenGutter(), vertical = 12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onClose) { Icon(Icons.Rounded.Close, "Close", tint = Night.ink) }
            Bar((before + done).toFloat() / (before + total), Night.jade, Modifier.weight(1f))
            Spacer(Modifier.width(12.dp))
            Text(if (before > 0) "${before + done} of ${before + total}" else "${queue.size} left", style = com.dudlatitat.nextchapter.ui.theme.MonoStyle, color = Night.muted)
        }
        Row(Modifier.padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DirChip("Read 读", direction == Direction.READ) { direction = Direction.READ; shown = false }
            DirChip("Say 说", direction == Direction.SAY) { direction = Direction.SAY; shown = false }
            DirChip("Listen 听", direction == Direction.LISTEN) { direction = Direction.LISTEN; shown = false }
        }

        if (card == null) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🎉", fontSize = 56.sp)
                Spacer(Modifier.height(12.dp))
                Text("做得好！", style = MaterialTheme.typography.headlineMedium, color = Night.sun)
                Text("Session done · $done phrases", style = MaterialTheme.typography.titleMedium, color = Night.ink)
                Text(
                    if (missed.isEmpty()) "No misses. 完美!" else "${done - missed.size} right first try · ${missed.size} to keep an eye on",
                    style = MaterialTheme.typography.bodyMedium, color = Night.muted,
                )
                if (missed.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    GlassCard {
                        Text("Tricky ones", style = MaterialTheme.typography.labelMedium, color = Night.muted)
                        missed.mapNotNull { id -> state.cards.firstOrNull { it.id == id } }.forEach { c ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
                                    Text(c.hanzi, fontSize = 20.sp, color = Night.ink)
                                    PinyinText(c.pinyin, style = MaterialTheme.typography.bodyMedium)
                                    Text(c.english, style = MaterialTheme.typography.bodySmall, color = Night.muted)
                                }
                                IconButton(onClick = { vm.speaker.say(c.hanzi) }) { Icon(Icons.Rounded.PlayArrow, "Listen", tint = Night.ink) }
                            }
                        }
                    }
                }
                if (!practice) { Spacer(Modifier.height(16.dp)); com.dudlatitat.nextchapter.ui.components.SessionPayoff(vm, payBefore) }
                Spacer(Modifier.height(24.dp))
                Button(onClick = onClose, colors = ButtonDefaults.buttonColors(containerColor = Night.sun, contentColor = MaterialTheme.colorScheme.onPrimary)) { Text("Back") }
            }
            return@Column
        }

        if (direction == Direction.LISTEN) {
            val options = remember(card.id) {
                (state.cards.filter { it.id != card.id && it.english != card.english }.shuffled().take(3).map { it.english } + card.english).shuffled()
            }
            var picked by remember(card.id) { mutableStateOf<String?>(null) }
            // Right answers move on by themselves; a wrong one waits so you can look at it.
            LaunchedEffect(picked) { if (picked != null && picked == card.english) { kotlinx.coroutines.delay(900); advance(card, Grade.GOOD) } }
            Spacer(Modifier.height(16.dp))
            GlassCard(Modifier.weight(1f), highlight = true) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("What did you hear?", style = MaterialTheme.typography.titleMedium, color = Night.muted)
                    Spacer(Modifier.height(16.dp))
                    Button(
                        onClick = { vm.speaker.say(card.hanzi) }, modifier = Modifier.height(72.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Night.sun.copy(alpha = 0.2f), contentColor = Night.sun),
                    ) { Icon(Icons.Rounded.PlayArrow, null); Text("  Play again", style = MaterialTheme.typography.titleMedium) }
                    TextButton(onClick = { vm.speaker.say(card.hanzi, slow = true) }) { Text("Slow", color = Night.muted) }
                    if (picked != null) {
                        Spacer(Modifier.height(12.dp))
                        HanziText(card.hanzi, 36f)
                        PinyinText(card.pinyin, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                options.forEach { option ->
                    val right = option == card.english
                    val color = when {
                        picked == null -> Night.ink
                        right -> Night.jade
                        option == picked -> Night.rose
                        else -> Night.muted
                    }
                    Button(
                        onClick = {
                            if (picked == null) picked = option
                            else advance(card, if (picked == card.english) Grade.GOOD else Grade.AGAIN)
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = 0.14f), contentColor = color),
                    ) { Text(option, style = MaterialTheme.typography.titleSmall) }
                }
                if (picked != null) Text(
                    if (picked == card.english) "Right! 对了" else "Not quite. Tap any answer to continue.",
                    style = MaterialTheme.typography.bodySmall, color = Night.muted, modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
            return@Column
        }

        Spacer(Modifier.height(16.dp))
        // Each card arrives and leaves: a pass slides it off to the left, a miss drops it down
        // (it's coming back later), and the next one glides in.
        androidx.compose.animation.AnimatedContent(
            card.id, Modifier.weight(1f),
            transitionSpec = {
                val M = com.dudlatitat.nextchapter.ui.components.Motion
                val enter = androidx.compose.animation.slideInHorizontally(tween(240, easing = M.Emph)) { it / 4 } + fadeIn(tween(200))
                if (lastGrade == Grade.AGAIN) {
                    enter togetherWith (androidx.compose.animation.slideOutVertically(tween(200, easing = M.EmphAcc)) { it / 10 } + androidx.compose.animation.fadeOut(tween(160)))
                } else {
                    enter togetherWith (androidx.compose.animation.slideOutHorizontally(tween(200, easing = M.EmphAcc)) { -it / 3 } + androidx.compose.animation.fadeOut(tween(160)))
                }
            },
            label = "card",
        ) { cid ->
        val c = state.cards.firstOrNull { it.id == cid } ?: return@AnimatedContent
        // The leaving card keeps its answer showing; only the current one follows "shown".
        val isShown = if (cid == card.id) shown else true
        GlassCard(Modifier.fillMaxSize(), highlight = true, onClick = { if (cid == card.id) shown = true }) {
            // Centred when it fits; scrolls when a long phrase + pinyin + English don't (cover screen).
            androidx.compose.foundation.layout.BoxWithConstraints(Modifier.fillMaxSize()) {
            Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                if (c.isNew) Pill("New phrase", Night.rose)
                Spacer(Modifier.height(12.dp))
                if (direction == Direction.READ) {
                    HanziText(c.hanzi, 44f, weight = FontWeight.Medium)
                } else {
                    Text(c.english, style = MaterialTheme.typography.headlineMedium, color = Night.ink, textAlign = TextAlign.Center)
                }
                val reveal by animateFloatAsState(if (isShown) 1f else 0f, tween(260, easing = com.dudlatitat.nextchapter.ui.components.Motion.Emph), label = "reveal")
                Spacer(Modifier.height(20.dp))
                Column(Modifier.graphicsLayer { alpha = reveal; translationY = (1f - reveal) * 8.dp.toPx() }, horizontalAlignment = Alignment.CenterHorizontally) {
                    if (direction == Direction.SAY) HanziText(c.hanzi, 40f)
                    PinyinText(c.pinyin, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                    if (direction == Direction.READ) Text(c.english, style = MaterialTheme.typography.titleMedium, color = Night.muted, textAlign = TextAlign.Center)
                }
                Spacer(Modifier.height(16.dp))
                FlowRow(horizontalArrangement = Arrangement.Center) {
                    TextButton(onClick = { vm.speaker.say(c.hanzi) }) {
                        Icon(Icons.Rounded.PlayArrow, null, tint = Night.ink); Text("Listen", color = Night.ink)
                    }
                    TextButton(onClick = { vm.speaker.say(c.hanzi, slow = true) }) { Text("Slow", color = Night.muted) }
                    if (isShown) TextButton(onClick = { speaking = true }) { Text("🎤 Say it", color = Night.sun) }
                    if (isShown && !practice && cid == card.id) RealStar(state, c, vm, onUse = {
                        // Let the ★ burst play before the card moves on.
                        vm.recordReal(c); scope.launch { kotlinx.coroutines.delay(450); if (queue.firstOrNull() == c.id) advance(c, Grade.GOOD) }
                    })
                }
                if (!isShown) Text("Tap to reveal", style = MaterialTheme.typography.bodySmall, color = Night.muted)
            }
            }
        }
        }
        Spacer(Modifier.height(14.dp))
        AnimatedVisibility(shown, enter = fadeIn()) {
          Column {
            // Your memory stories for the characters in this phrase, right where you check yourself.
            val stories = card.hanzi.map { it.toString() }.distinct().mapNotNull { c -> state.charStories[c]?.let { c to it } }
            if (stories.isNotEmpty()) GlassCard(Modifier.padding(bottom = 10.dp)) {
                stories.forEach { (c, st) -> Text("$c  ·  $st", style = MaterialTheme.typography.bodyMedium, color = Night.ink.copy(alpha = 0.85f), modifier = Modifier.padding(vertical = 2.dp)) }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Grade.entries.forEach { g ->
                    val color = when (g) { Grade.AGAIN -> Night.rose; Grade.HARD -> Night.violet; Grade.GOOD -> Night.jade; Grade.EASY -> Night.sun }
                    val next = Srs.grade(card, g)
                    Button(
                        onClick = {
                            if (direction == Direction.SAY && g != Grade.AGAIN) vm.speaker.say(card.hanzi)
                            advance(card, g)
                        },
                        modifier = Modifier.weight(1f).height(64.dp),
                        contentPadding = PaddingValues(4.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = 0.2f), contentColor = color),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(g.label, style = MaterialTheme.typography.labelLarge)
                            Text(if (next.due <= today()) "now" else "${next.interval}d", style = MaterialTheme.typography.labelSmall, color = color.copy(alpha = 0.7f))
                        }
                    }
                }
            }
          }
        }
        if (!shown) Spacer(Modifier.height(64.dp))
        UndoChip(undo, onUndo = ::takeBack)
    }
}

/** "↶ Undo" for a few seconds after each grade, in case of a mis-tap. */
@Composable
private fun UndoChip(undo: Pair<Card, Grade>?, onUndo: () -> Unit) {
    AnimatedVisibility(undo != null, enter = fadeIn(), exit = androidx.compose.animation.fadeOut()) {
        val (c, g) = undo ?: return@AnimatedVisibility
        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.Center) {
            TextButton(onClick = onUndo) { Text("↶  Undo ${g.label} · ${c.hanzi}", color = Night.sun) }
        }
    }
}

private val idListSaver = androidx.compose.runtime.saveable.listSaver<androidx.compose.runtime.snapshots.SnapshotStateList<String>, String>(
    save = { it.toList() }, restore = { it.toMutableStateList() },
)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun SpeakSheet(card: Card, vm: MainViewModel, onCalibrate: () -> Unit, onDismiss: () -> Unit) {
    androidx.compose.material3.ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Night.ground1) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HanziText(card.hanzi, 34f)
            PinyinText(card.pinyin, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            TextButton(onClick = { vm.speaker.say(card.hanzi) }) { Icon(Icons.Rounded.PlayArrow, null, tint = Night.sun); Text(" Hear it first", color = Night.sun) }
            SpeakPanel(card.hanzi, card.pinyin, vm, onCalibrate = { onDismiss(); onCalibrate() })
        }
    }
}

@Composable
private fun DirChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(
        selected = selected, onClick = onClick, label = { Text(label) },
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Night.sun.copy(alpha = 0.18f), selectedLabelColor = Night.sun,
            labelColor = Night.muted, containerColor = Color.Transparent,
        ),
    )
}

@Composable
fun AddPhraseDialog(initialHanzi: String = "", onDismiss: () -> Unit, onAdd: (String, String, String) -> Unit) {
    var hanzi by remember { mutableStateOf(initialHanzi) }
    var pinyin by remember { mutableStateOf(com.dudlatitat.nextchapter.data.Pinyin.fromHanzi(initialHanzi) ?: "") }
    var english by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add a phrase") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Paste a line from WeChat you want to learn.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                OutlinedTextField(hanzi, { hanzi = it }, label = { Text("Chinese 中文") }, singleLine = false)
                OutlinedTextField(
                    pinyin, { pinyin = it }, label = { Text("Pinyin") }, singleLine = true,
                    trailingIcon = {
                        TextButton(onClick = { com.dudlatitat.nextchapter.data.Pinyin.fromHanzi(hanzi)?.let { pinyin = it } }, enabled = hanzi.isNotBlank()) { Text("Auto") }
                    },
                )
                OutlinedTextField(english, { english = it }, label = { Text("Meaning") }, singleLine = false)
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(hanzi, pinyin, english) }, enabled = hanzi.isNotBlank() && english.isNotBlank()) { Text("Add") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/** Accuracy for each tone lately, and a drill for the pair you mix up most. */
@Composable
private fun WeakTones(state: AppState, onDrill: (Int, Int) -> Unit) {
    val S = com.dudlatitat.nextchapter.data.Stats
    val acc = S.toneAccuracy(state)
    if (acc.values.all { it == null }) return
    val d = today()
    // This week vs the three weeks before, so you see the direction, not just a number.
    val now = S.toneAccuracyBetween(state, d - 6, d, min = 3)
    val before = S.toneAccuracyBetween(state, d - 30, d - 7, min = 3)
    val pair = S.weakestPair(state)
    GlassCard {
        Text("Your tones · last 30 days", style = MaterialTheme.typography.labelMedium, color = Night.muted)
        Spacer(Modifier.height(8.dp))
        (1..4).forEach { t ->
            val a = acc[t]
            val n = now[t]; val b = before[t]
            val trend = if (n != null && b != null) when { n > b + 0.05f -> " · ↑ better this week"; n < b - 0.05f -> " · ↓ dipped this week"; else -> "" } else ""
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                Text("Tone $t", style = MaterialTheme.typography.labelMedium, color = com.dudlatitat.nextchapter.ui.components.toneColor(t), modifier = Modifier.width(56.dp))
                Column(Modifier.weight(1f)) {
                    Bar(a ?: 0f, com.dudlatitat.nextchapter.ui.components.toneColor(t).copy(alpha = 0.8f))
                    Text(S.toneWord(a) + trend, style = MaterialTheme.typography.labelSmall, color = Night.muted)
                }
            }
        }
        if (pair != null) {
            Spacer(Modifier.height(10.dp))
            Button(
                onClick = { onDrill(pair.first, pair.second) }, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = Night.violet.copy(alpha = 0.2f), contentColor = Night.violet),
            ) { Text("Practice tones ${pair.first} & ${pair.second} · 2 min") }
        }
    }
}
