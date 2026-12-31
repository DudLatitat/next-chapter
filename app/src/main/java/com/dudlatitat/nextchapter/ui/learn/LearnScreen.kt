package com.dudlatitat.nextchapter.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import com.dudlatitat.nextchapter.ui.components.FullBleedHero
import kotlin.math.roundToInt
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Card
import com.dudlatitat.nextchapter.data.DayPlan
import com.dudlatitat.nextchapter.data.Deck
import com.dudlatitat.nextchapter.data.Decks
import com.dudlatitat.nextchapter.data.Grade
import com.dudlatitat.nextchapter.data.Path
import com.dudlatitat.nextchapter.data.Srs
import com.dudlatitat.nextchapter.data.Stats
import com.dudlatitat.nextchapter.data.Status
import com.dudlatitat.nextchapter.data.TripPrep
import com.dudlatitat.nextchapter.data.today
import com.dudlatitat.nextchapter.ui.components.Bar
import com.dudlatitat.nextchapter.ui.components.Centered
import com.dudlatitat.nextchapter.ui.components.Collapsible
import com.dudlatitat.nextchapter.ui.components.ColorTile
import com.dudlatitat.nextchapter.ui.components.Fact
import com.dudlatitat.nextchapter.ui.components.FocusMode
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.GradientProgressBar
import com.dudlatitat.nextchapter.ui.components.HanziText
import com.dudlatitat.nextchapter.ui.components.HapticKind
import com.dudlatitat.nextchapter.ui.components.HeaderCircleButton
import com.dudlatitat.nextchapter.ui.components.HeroCard
import com.dudlatitat.nextchapter.ui.components.IconBadge
import com.dudlatitat.nextchapter.ui.components.LocalAppNav
import com.dudlatitat.nextchapter.ui.components.Motion
import com.dudlatitat.nextchapter.ui.components.Pill
import com.dudlatitat.nextchapter.ui.components.PinyinText
import com.dudlatitat.nextchapter.ui.components.PrimaryButton
import com.dudlatitat.nextchapter.ui.components.ProgressRing
import com.dudlatitat.nextchapter.ui.components.SectionLabel
import com.dudlatitat.nextchapter.ui.components.SessionPayoff
import com.dudlatitat.nextchapter.ui.components.SubNav
import com.dudlatitat.nextchapter.ui.components.TabHeader
import com.dudlatitat.nextchapter.ui.components.TwoPanes
import com.dudlatitat.nextchapter.ui.components.isWide
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.components.readable
import com.dudlatitat.nextchapter.ui.components.rememberBefore
import com.dudlatitat.nextchapter.ui.components.rememberHaptic
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.components.toneColor
import com.dudlatitat.nextchapter.ui.progress.ChineseProgress
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Radius
import com.dudlatitat.nextchapter.ui.theme.Space
import com.dudlatitat.nextchapter.ui.today.ReadyLadder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun LearnScreen(
    state: AppState,
    vm: MainViewModel,
    startReview: Boolean,
    onReviewStarted: () -> Unit,
    startRedo: Boolean = false,
    startTool: String? = null,
    startDeck: String? = null,
    onDeckOpened: () -> Unit = {},
    onLeave: () -> Unit = {},
) {
    var reviewing by rememberSaveable { mutableStateOf(false) }
    var redoing by rememberSaveable { mutableStateOf(false) }
    var drill by rememberSaveable { mutableStateOf<String?>(null) }
    var openDeck by rememberSaveable { mutableStateOf<String?>(null) }
    var tool by rememberSaveable { mutableStateOf<String?>(null) }
    var calibrating by rememberSaveable { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }

    LaunchedEffect(startTool) {
        if (startTool == "add") { adding = true; onReviewStarted() }
        else if (startTool != null) { reviewing = false; redoing = false; openDeck = null; tool = startTool; onReviewStarted() }
    }
    LaunchedEffect(startDeck) { if (startDeck != null) { openDeck = startDeck; onDeckOpened() } }
    LaunchedEffect(startReview, startRedo) {
        if (startReview) { tool = null; openDeck = null; reviewing = true; onReviewStarted() }
        if (startRedo) { redoing = true; onReviewStarted() }
    }

    val dest = when {
        calibrating -> "calibrate"
        reviewing -> "review"
        redoing -> "redo"
        drill != null -> "drill:$drill"
        tool != null -> "tool:$tool"
        openDeck != null -> "deck:$openDeck"
        else -> "overview"
    }

    var fromOutside by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(startReview, startRedo, startTool) { if (startReview || startRedo || (startTool != null && startTool != "add")) fromOutside = true }
    var lastDest by remember { mutableStateOf(dest) }
    LaunchedEffect(dest) {
        if (dest == "overview" && lastDest != "overview" && fromOutside) { fromOutside = false; onLeave() }
        lastDest = dest
    }

    SubNav(dest, isRoot = { it == "overview" }, label = "learn", fullBleed = { it == "tool:sky" }) { d ->
        when {
            d == "calibrate" -> CalibrateScreen(vm, onDone = { calibrating = false })
            d == "review" -> Review(state, vm, onClose = { reviewing = false }, onCalibrate = { calibrating = true })
            d == "redo" -> Review(state, vm, onClose = { redoing = false }, onCalibrate = { calibrating = true }, practice = true)
            d.startsWith("drill:") -> ToneTrainer(vm, onBack = { drill = null }, onCalibrate = { calibrating = true }, focus = d.removePrefix("drill:").split(",").map { it.toInt() }.toSet())
            d.startsWith("deck:") -> DeckDetail(Decks.first { it.id == d.removePrefix("deck:") }, state, vm, onBack = { openDeck = null }, onAdd = { adding = true })
            d.startsWith("tool:") -> {
                val tName = d.removePrefix("tool:")
                when {
                    tName == "lookup" -> { val nav = LocalAppNav.current; LaunchedEffect(Unit) { tool = null; nav.openSearch() } }
                    tName == "blitz" -> BlitzScreen(state, vm, onBack = { tool = null })
                    tName == "sky" -> ConstellationScreen(state, vm, onBack = { tool = null })
                    tName == "dialogues" -> DialoguesScreen(vm, onBack = { tool = null }, onCalibrate = { calibrating = true })
                    tName == "writing" -> WritingScreen(state, vm, onBack = { tool = null })
                    tName == "drive" -> DriveScreen(vm, onBack = { tool = null })
                    tName == "path" -> PathScreen(state, vm, onBack = { tool = null })
                    tName.startsWith("path:") -> PathScreen(state, vm, onBack = { tool = null }, initialPackId = tName.removePrefix("path:"))
                    tName == "quiet" -> QuietBreakScreen(state, vm, onBack = { tool = null })
                    tName == "placement" -> PlacementScreen(state, vm, onBack = { tool = null })
                    tName == "chars" -> CharactersScreen(state, vm, onBack = { tool = null }, onSpot = { tool = "spot" })
                    tName == "spot" -> SpotScreen(state, vm, onBack = { tool = null })
                    tName == "grammar" -> GrammarScreen(state, vm, onBack = { tool = null })
                    tName == "stories" -> StoriesScreen(state, vm, onBack = { tool = null })
                    tName == "build" -> BuildScreen(state, vm, onBack = { tool = null }, onCalibrate = { calibrating = true })
                    tName == "culture" -> CultureScreen(vm, onBack = { tool = null })
                    tName == "tones" -> ToneTrainer(vm, onBack = { tool = null }, onCalibrate = { calibrating = true })
                    tName == "phrasebook" -> PhrasebookScreen(state, vm, onBack = { tool = null })
                    tName == "callouts" -> CalloutScreen(state, vm, onBack = { tool = null })
                    tName == "dinner" -> DinnerScreen(state, vm, onBack = { tool = null }, onListen = { tool = "dialogues" })
                    tName == "numbers" -> NumbersScreen(state, vm, onBack = { tool = null })
                    tName == "family" -> FamilyScreen(state, vm, onBack = { tool = null })
                    tName == "prayer" -> LadderScreen(state, vm, onBack = { tool = null })
                    tName == "texts" -> TextingScreen(state, vm, onBack = { tool = null })
                    tName == "sprint" -> SprintScreen(state, vm, onBack = { tool = null })
                    else -> LaunchedEffect(Unit) { tool = null }
                }
            }
            else -> Overview(
                state,
                onReview = { reviewing = true },
                onDeck = { openDeck = it },
                onAdd = { adding = true },
                onTool = { tool = it },
                onRedo = { redoing = true },
                onDrill = { a, b -> drill = "$a,$b" },
            )
        }
    }

    if (adding) AddPhraseDialog(onDismiss = { adding = false }) { h, p, e -> vm.addCard(h, p, e); adding = false }
}

private fun deckAccent(id: String): Color = when (id) {
    "yuling", "sweet" -> Night.rose
    "daily", "food" -> Night.sun
    "games", "idv" -> Night.violet
    "trip", "path" -> Night.jade
    "family", "manners" -> Night.coral
    else -> Night.mint
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Overview(
    state: AppState,
    onReview: () -> Unit,
    onDeck: (String) -> Unit,
    onAdd: () -> Unit,
    onTool: (String) -> Unit,
    onRedo: () -> Unit,
    onDrill: (Int, Int) -> Unit,
) {
    val day = today()
    val doneToday = remember(state, day) { state.cards.count { it.last == day } }
    val queue = remember(state, day) { Srs.queue(state, day) }
    val wide = isWide()
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Journey, 1 = Decks, 2 = Lab
    val nav = LocalAppNav.current
    val realUnique = remember(state.realUses) { state.realUses.map { it.id }.toSet().size }
    val streak = remember(state, day) { com.dudlatitat.nextchapter.data.Stats.streak(state, day) }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = if (wide) Space.xl else Space.dockClear),
        verticalArrangement = Arrangement.spacedBy(Space.card),
    ) {
        // Full-Bleed Emerald-Teal Speak Studio Hero + Integrated 3-Mode Switcher
        item {
            FullBleedHero(colors = listOf(Color(0xFF0C9E80), Color(0xFF0E7C94), Color(0xFF1A4F8B))) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Speak Chinese", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                        Text(
                            buildString {
                                if (realUnique > 0) append("★ $realUnique said for real · ")
                                append(if (streak > 0) "${streak}d streak" else "${state.cards.count { !it.isNew }} phrases started")
                            },
                            style = MonoStyle.copy(fontSize = 12.sp),
                            color = Color(0xFFFFE599),
                        )
                    }
                    HeaderCircleButton(onAdd, onColor = true) { Icon(Icons.Rounded.Add, "Add phrase", tint = Color.White) }
                    Spacer(Modifier.width(Space.s))
                    HeaderCircleButton(nav.openSearch, onColor = true) { Icon(Icons.Rounded.Search, "Search", tint = Color.White) }
                    Spacer(Modifier.width(Space.s))
                    HeaderCircleButton(nav.openSettings, onColor = true) { Icon(Icons.Rounded.Settings, "Settings", tint = Color.White) }
                }

                Spacer(Modifier.height(Space.l))

                // Integrated 3-mode switcher on emerald hero
                val labels = listOf("Journey", "Decks", "Practice Lab")
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.22f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    labels.forEachIndexed { idx, label ->
                        val active = subTab == idx
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) Color.White else Color.Transparent)
                                .pressClick { subTab = idx }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color(0xFF0E3A40) else Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        when (subTab) {
            // MODE 1: JOURNEY (Pinned Review Banner, True Bezier Winding Path, Living Constellation)
            0 -> {
                item {
                    Centered(if (wide) 980.dp else 760.dp) {
                        Box(Modifier.padding(horizontal = screenGutter())) {
                            val slice = remember(state, day) { DayPlan.slice(state, day) }
                            val reviewed = state.days[day]?.reviews ?: 0
                            val left = (slice - reviewed).coerceAtLeast(0)
                            GlassCard {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(
                                            when {
                                                queue.isEmpty() -> "Reviews caught up ✓"
                                                left > 0 -> "$left reviews ready"
                                                else -> "Today's slice complete ✓"
                                            },
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Night.ink,
                                        )
                                        Text(
                                            if (queue.isEmpty()) "Run a 60s Blitz or advance the path below"
                                            else "Say mode · about ${maxOf(1, left / 2)} min",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Night.muted,
                                        )
                                    }
                                    Spacer(Modifier.width(Space.s))
                                    Box(
                                        Modifier
                                            .clip(CircleShape)
                                            .background(Night.ctaBrush)
                                            .pressClick { if (queue.isEmpty()) onTool("blitz") else onReview() }
                                            .padding(horizontal = Space.l, vertical = 11.dp),
                                    ) {
                                        Text(
                                            if (queue.isEmpty()) "60s Blitz ⚡" else "Practice",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (Night.isLight) Color.White else Night.onSun,
                                        )
                                    }
                                }

                                FlowRow(
                                    Modifier.padding(top = Space.m),
                                    horizontalArrangement = Arrangement.spacedBy(Space.s),
                                    verticalArrangement = Arrangement.spacedBy(Space.xs),
                                ) {
                                    if (queue.isNotEmpty()) {
                                        Pill(
                                            if (state.blitzBest > 0) "⚡ 60s Blitz · ${state.blitzBest}" else "⚡ 60s Blitz",
                                            Night.coral,
                                            onClick = { onTool("blitz") },
                                        )
                                    }
                                    if (doneToday > 0) Pill("↻ Redo ($doneToday)", Night.sun, onClick = onRedo)
                                    Pill("🚗 Drive mode", Night.violet, onClick = { onTool("drive") })
                                }
                            }
                        }
                    }
                }

                // True Cubic-Bezier Winding Course Path
                item {
                    Centered(if (wide) 980.dp else 760.dp) {
                        Box(Modifier.padding(horizontal = screenGutter())) {
                            WindingCoursePath(
                                state = state,
                                onOpenPack = { packId -> onTool("path:$packId") },
                            )
                        }
                    }
                }

                // Interactive Living Phrase Constellation Preview
                item {
                    Centered(if (wide) 980.dp else 760.dp) {
                        Box(Modifier.padding(horizontal = screenGutter())) {
                            MiniConstellationCard(state = state, onOpen = { onTool("sky") })
                        }
                    }
                }
            }

            // MODE 2: DECKS (Tactile Layered Card Stacks with Watermarks)
            1 -> {
                val visible = Decks.filter { d -> d.id != "mine" || state.cards.any { it.deck == "mine" } }
                val cols = if (wide) 3 else 2
                item {
                    Centered(if (wide) 980.dp else 760.dp) {
                        Column(
                            Modifier.padding(horizontal = screenGutter()),
                            verticalArrangement = Arrangement.spacedBy(Space.s),
                        ) {
                            visible.chunked(cols).forEach { row ->
                                Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                                    row.forEach { deck -> DeckTile(deck, state, Modifier.weight(1f)) { onDeck(deck.id) } }
                                    repeat(cols - row.size) { Spacer(Modifier.weight(1f)) }
                                }
                            }
                        }
                    }
                }
                item {
                    Centered(if (wide) 980.dp else 760.dp) {
                        Box(Modifier.padding(horizontal = screenGutter())) {
                            ReadyLadder(state) { t ->
                                when {
                                    t.startsWith("deck:") -> onDeck(t.removePrefix("deck:"))
                                    t.startsWith("talk:") -> onTool("dinner")
                                    t.startsWith("texts:") -> onTool("texts")
                                    else -> onTool(t)
                                }
                            }
                        }
                    }
                }
            }

            // MODE 3: PRACTICE LAB (4 Vibrant Situation Studios + Tones & Heatmap)
            else -> {
                item {
                    Centered(if (wide) 980.dp else 760.dp) {
                        Column(
                            Modifier.padding(horizontal = screenGutter()),
                            verticalArrangement = Arrangement.spacedBy(Space.card),
                        ) {
                            PracticeStudioCard(
                                title = "Speed & Commute",
                                subtitle = "Instant sprints, hands-free audio & quiet work drills",
                                accent = Night.coral,
                                chips = listOf(
                                    "⚡ 60s Blitz" to { onTool("blitz") },
                                    "Drive mode" to { onTool("drive") },
                                    "Quiet break" to { onTool("quiet") },
                                    "Redo today" to onRedo,
                                ),
                            )
                            PracticeStudioCard(
                                title = "Real Conversations",
                                subtitle = "WeChat texting, family dinner & gaming callouts",
                                accent = Night.rose,
                                chips = listOf(
                                    "WeChat Texts" to { onTool("texts") },
                                    "Typing sprint" to { onTool("sprint") },
                                    "Family dinner" to { onTool("dinner") },
                                    "Dialogues" to { onTool("dialogues") },
                                    "IDV Callouts" to { onTool("callouts") },
                                    "Her family map" to { onTool("family") },
                                ),
                            )
                            PracticeStudioCard(
                                title = "Ears, Tones & Sky",
                                subtitle = "Pitch coaching, price/time listening & star galaxy",
                                accent = Night.jade,
                                chips = listOf(
                                    "Tone coach" to { onTool("tones") },
                                    "Number ears ¥" to { onTool("numbers") },
                                    "Placement test" to { onTool("placement") },
                                    "Living Sky ✦" to { onTool("sky") },
                                ),
                            )
                            PracticeStudioCard(
                                title = "Read, Write & Build",
                                subtitle = "Sentence building, Hanzi anatomy & phrasebook",
                                accent = Night.sun,
                                chips = listOf(
                                    "Build 造句" to { onTool("build") },
                                    "Characters 汉字" to { onTool("chars") },
                                    "Spot look-alikes" to { onTool("spot") },
                                    "Stroke writing" to { onTool("writing") },
                                    "Stories" to { onTool("stories") },
                                    "Grammar" to { onTool("grammar") },
                                    "Phrasebook" to { onTool("phrasebook") },
                                    "Etiquette" to { onTool("culture") },
                                    "Prayer ladder" to { onTool("prayer") },
                                ),
                            )
                            GlassCard {
                                WeakTones(state, onDrill)
                                Spacer(Modifier.height(Space.m))
                                ChineseProgress(state, onOpenDeck = onDeck)
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * True Cubic-Bezier Winding Course Path:
 * One shared coordinate system computes exact circle centers for BOTH the glowing S-curve spine
 * and each PathStepNode, so the path connects dead-center through all 12 circles on Phone and Fold.
 */
@Composable
private fun WindingCoursePath(state: AppState, onOpenPack: (String) -> Unit) {
    val packs = Path.packs
    val (doneCount, total) = Path.progress(state)
    val nextId = Path.next(state)?.id
    val pct = if (total == 0) 0 else (doneCount * 100) / total
    // Clean left / right alternating S-curve fractions (circles never overlap labels!)
    val xFracs = listOf(0.16f, 0.84f, 0.16f, 0.84f, 0.16f, 0.84f, 0.16f, 0.84f, 0.16f, 0.84f, 0.16f, 0.84f)
    val rowHeight = 82.dp
    val nodeSize = 62.dp

    GlassCard {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Conversation Path", style = MaterialTheme.typography.titleLarge, color = Night.ink)
                Text("$doneCount of $total packs mastered · 5 phrases each", style = MaterialTheme.typography.bodySmall, color = Night.muted)
            }
            Text("$pct%", style = MonoStyle.copy(fontSize = 15.sp, fontWeight = FontWeight.Black), color = Night.jade)
        }
        Spacer(Modifier.height(Space.m))

        BoxWithConstraints(Modifier.fillMaxWidth().height(rowHeight * packs.size)) {
            val totalW = maxWidth
            val dash = remember { PathEffect.dashPathEffect(floatArrayOf(14f, 12f), 0f) }

            // Smooth S-curve Bezier spine connecting exact circle centers
            Canvas(Modifier.fillMaxSize()) {
                val stepY = size.height / packs.size
                for (i in 0 until packs.lastIndex) {
                    val x1 = xFracs[i % xFracs.size] * size.width
                    val y1 = stepY * i + stepY * 0.5f
                    val x2 = xFracs[(i + 1) % xFracs.size] * size.width
                    val y2 = stepY * (i + 1) + stepY * 0.5f
                    val midY = (y1 + y2) * 0.5f
                    val curve = androidx.compose.ui.graphics.Path().apply {
                        moveTo(x1, y1)
                        cubicTo(x1, midY, x2, midY, x2, y2)
                    }
                    val completed = packs[i].id in state.pathDone
                    drawPath(
                        path = curve,
                        color = if (completed) Night.jade.copy(alpha = 0.72f) else Night.outline.copy(alpha = 0.55f),
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, pathEffect = if (completed) null else dash),
                    )
                }
            }

            // Place every node circle & its label cleanly beside its exact S-curve coordinate
            packs.forEachIndexed { idx, pack ->
                val done = pack.id in state.pathDone
                val active = pack.id == nextId
                val frac = xFracs[idx % xFracs.size]
                val onRight = frac > 0.5f
                val nodeLeft = (totalW * frac) - (nodeSize / 2)
                val rowTop = rowHeight * idx

                // Circle node positioned at exact Bezier anchor
                Box(
                    Modifier
                        .offset(x = nodeLeft, y = rowTop + (rowHeight - nodeSize) / 2)
                        .pressClick { onOpenPack(pack.id) },
                ) {
                    PathStepNode(idx + 1, pack.zh.take(1), done, active)
                }

                // Label positioned cleanly on the opposite side of the node (never crossed by curve!)
                val labelStart = if (onRight) 12.dp else (nodeLeft + nodeSize + Space.m)
                val labelWidth = (if (onRight) (nodeLeft - 24.dp) else (totalW - labelStart - 12.dp)).coerceAtLeast(100.dp)
                Column(
                    Modifier
                        .offset(x = labelStart, y = rowTop)
                        .width(labelWidth)
                        .height(rowHeight)
                        .pressClick { onOpenPack(pack.id) },
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = if (onRight) Alignment.End else Alignment.Start,
                ) {
                    Text(
                        pack.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = if (active) Night.ink else Night.ink.copy(alpha = 0.90f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        if (active) "Up next · ${pack.zh}" else if (done) "Completed · ${pack.zh}" else pack.zh,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (active) Night.coral else if (done) Night.jade else Night.muted,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
private fun PathStepNode(number: Int, glyph: String, done: Boolean, active: Boolean) {
    Box(Modifier.size(62.dp), contentAlignment = Alignment.Center) {
        if (active) {
            Box(
                Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(Night.coral.copy(alpha = 0.25f))
                    .border(2.dp, Night.sun.copy(alpha = 0.65f), CircleShape),
            )
        }
        Box(
            Modifier
                .size(50.dp)
                .clip(CircleShape)
                .background(
                    when {
                        active -> Night.ctaBrush
                        done -> Brush.linearGradient(listOf(Night.jade, Night.mint))
                        else -> Brush.linearGradient(listOf(Night.cardHigh, Night.card))
                    },
                )
                .border(
                    width = if (active || done) 0.dp else 1.5.dp,
                    color = if (active || done) Color.Transparent else Night.outline,
                    shape = CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (done) "✓" else glyph,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = if (active || done) Night.onSun else Night.ink,
                )
                Text(
                    "$number",
                    style = MonoStyle.copy(fontSize = 9.5.sp, fontWeight = FontWeight.Bold),
                    color = if (active || done) Night.onSun.copy(alpha = 0.8f) else Night.muted,
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PracticeStudioCard(
    title: String,
    subtitle: String,
    accent: Color,
    chips: List<Pair<String, () -> Unit>>,
) {
    ColorTile(accent) {
        Text(title, style = MaterialTheme.typography.titleLarge, color = Night.ink)
        Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Night.muted)
        Spacer(Modifier.height(Space.m))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s), verticalArrangement = Arrangement.spacedBy(Space.s)) {
            chips.forEach { (label, onClick) ->
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(if (Night.isLight) Color.White.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f))
                        .border(1.dp, accent.copy(alpha = 0.40f), CircleShape)
                        .pressClick(onClick = onClick)
                        .padding(horizontal = Space.m, vertical = 9.dp),
                ) {
                    Text(label, style = MaterialTheme.typography.labelLarge, color = Night.ink)
                }
            }
        }
    }
}

/** Tactile color-washed deck tile with faint Hanzi watermark and real-life ★ count. */
@Composable
private fun DeckTile(deck: Deck, state: AppState, modifier: Modifier, onClick: () -> Unit) {
    val cards = state.cards.filter { it.deck == deck.id }
    val started = cards.count { !it.isNew }
    val cardIds = remember(cards) { cards.map { it.id }.toSet() }
    val realCount = remember(state.realUses, cardIds) { state.realUses.count { it.id in cardIds } }
    val accent = deckAccent(deck.id)
    val opensIn = if (deck.id == "trip") TripPrep.opensIn(state, today()) else null

    ColorTile(accent, modifier, onClick = onClick) {
        Box(Modifier.fillMaxWidth()) {
            Text(
                deck.hanzi.take(1),
                fontSize = 52.sp,
                fontWeight = FontWeight.Black,
                color = accent.copy(alpha = 0.14f),
                modifier = Modifier.align(Alignment.BottomEnd),
            )
            Column(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Box(
                        Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.24f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(deck.hanzi.take(1), fontSize = 16.sp, fontWeight = FontWeight.Black, color = accent)
                    }
                    if (realCount > 0) {
                        Text("★ $realCount", style = MonoStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = Night.sun)
                    } else if (opensIn != null) {
                        Text("in ${opensIn}d", style = MonoStyle.copy(fontSize = 11.sp), color = Night.rose)
                    }
                }
                Spacer(Modifier.height(Space.m))
                Text(deck.title, style = MaterialTheme.typography.titleSmall, color = Night.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("$started / ${cards.size}", style = MonoStyle.copy(fontSize = 11.5.sp), color = Night.muted)
                Spacer(Modifier.height(Space.s))
                Bar(if (cards.isEmpty()) 0f else started.toFloat() / cards.size, accent)
            }
        }
    }
}

private enum class Direction { READ, SAY, LISTEN }

/** Theater-Stage Flashcard Review: full-height glowing stage, gradient progress hairline, colorful grade pads. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Review(state: AppState, vm: MainViewModel, onClose: () -> Unit, onCalibrate: () -> Unit, practice: Boolean = false) {
    FocusMode()
    BackHandler(onBack = onClose)
    val payBefore = rememberBefore(vm)
    val queue = rememberSaveable(saver = idListSaver) {
        mutableStateListOf<String>().apply {
            addAll(
                if (practice) today().let { d -> state.cards.filter { it.last == d }.shuffled().map { it.id } }
                else Srs.queue(state).take(DayPlan.sessionLimit(state)).map { it.id },
            )
        }
    }
    val startedAt = remember { System.currentTimeMillis() }
    DisposableEffect(Unit) {
        onDispose {
            vm.speaker.stop()
            vm.logSeconds(((System.currentTimeMillis() - startedAt) / 1000).toInt())
        }
    }
    var direction by rememberSaveable { mutableStateOf(if (state.pathMode) Direction.SAY else Direction.READ) }
    fun gradeCard(card: Card, g: Grade) { if (!practice) vm.grade(card, g, direction.name.lowercase()) }
    val total = rememberSaveable { queue.size.coerceAtLeast(1) }
    var done by rememberSaveable { mutableIntStateOf(0) }
    val before = rememberSaveable { if (practice) 0 else (state.days[today()]?.reviews ?: 0) }
    var shown by rememberSaveable { mutableStateOf(false) }
    var speaking by remember { mutableStateOf(false) }
    val missed = rememberSaveable(saver = idListSaver) { mutableStateListOf<String>() }
    val haptic = rememberHaptic()
    var undo by remember { mutableStateOf<Pair<Card, Grade>?>(null) }
    var lastGrade by remember { mutableStateOf(Grade.GOOD) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(undo) { if (undo != null) { delay(4000); undo = null } }

    val card = queue.firstOrNull()?.let { id -> state.cards.firstOrNull { it.id == id } }

    fun advance(c: Card, g: Grade) {
        haptic(if (g == Grade.AGAIN) HapticKind.Warning else HapticKind.Select)
        vm.speaker.stop()
        undo = c to g
        lastGrade = g
        gradeCard(c, g)
        queue.removeAt(0)
        if (g == Grade.AGAIN) { queue.add(c.id); if (c.id !in missed) missed.add(c.id) } else done++
        shown = false
    }
    fun takeBack() {
        val (prev, g) = undo ?: return
        vm.speaker.stop()
        if (!practice) vm.ungrade(prev)
        if (g == Grade.AGAIN) { val i = queue.lastIndexOf(prev.id); if (i >= 0) queue.removeAt(i) } else done = (done - 1).coerceAtLeast(0)
        queue.add(0, prev.id)
        shown = true
        undo = null
    }

    LaunchedEffect(card?.id, direction) {
        if (card == null) {
            vm.speaker.stop()
            if (!practice) vm.finishedSession()
        } else if (direction != Direction.SAY) {
            vm.speaker.say(card.hanzi)
        }
    }
    LaunchedEffect(card?.id, shown, direction) {
        if (card != null && shown && direction == Direction.SAY) {
            vm.speaker.say(card.hanzi)
        }
    }

    if (speaking && card != null) SpeakSheet(card, vm, onCalibrate, onDismiss = { speaking = false })

    Column(Modifier.fillMaxSize().readable().padding(horizontal = screenGutter(), vertical = Space.m)) {
        // Focus Top Bar with Gradient Progress Hairline
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.m)) {
            HeaderCircleButton(onClose) { Icon(Icons.Rounded.Close, "Close", tint = Night.ink) }
            GradientProgressBar(
                progress = (before + done).toFloat() / (before + total),
                modifier = Modifier.weight(1f),
            )
            Text(
                if (before > 0) "${before + done}/${before + total}" else "${queue.size} left",
                style = MonoStyle.copy(fontWeight = FontWeight.Bold),
                color = Night.sun,
            )
        }

        // Centered Mode Selector Pills
        Row(Modifier.fillMaxWidth().padding(top = Space.m), horizontalArrangement = Arrangement.spacedBy(Space.s, Alignment.CenterHorizontally)) {
            DirChip("Read 读", direction == Direction.READ) { direction = Direction.READ; shown = false }
            DirChip("Say 说", direction == Direction.SAY) { direction = Direction.SAY; shown = false }
            DirChip("Listen 听", direction == Direction.LISTEN) { direction = Direction.LISTEN; shown = false }
        }

        if (card == null) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🎉", fontSize = 52.sp)
                Spacer(Modifier.height(Space.m))
                Text("做得好！", style = MaterialTheme.typography.headlineMedium, color = Night.sun)
                Text("Session done · $done phrases", style = MaterialTheme.typography.titleMedium, color = Night.ink)
                Text(
                    if (missed.isEmpty()) "No misses. 完美!" else "${done - missed.size} right first try · ${missed.size} to keep an eye on",
                    style = MaterialTheme.typography.bodyMedium, color = Night.muted,
                )
                if (missed.isNotEmpty()) {
                    Spacer(Modifier.height(Space.l))
                    GlassCard {
                        Text("Tricky ones", style = MaterialTheme.typography.labelMedium, color = Night.rose)
                        missed.mapNotNull { id -> state.cards.firstOrNull { it.id == id } }.forEach { c ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f).padding(vertical = 6.dp)) {
                                    Text(c.hanzi, fontSize = 20.sp, color = Night.ink)
                                    PinyinText(c.pinyin, style = MaterialTheme.typography.bodyMedium)
                                    Text(c.english, style = MaterialTheme.typography.bodySmall, color = Night.muted)
                                }
                                IconButton(onClick = { vm.speaker.say(c.hanzi) }) { Icon(Icons.Rounded.PlayArrow, "Listen", tint = Night.jade) }
                            }
                        }
                    }
                }
                if (!practice) { Spacer(Modifier.height(Space.l)); SessionPayoff(vm, payBefore) }
                Spacer(Modifier.height(Space.xl))
                PrimaryButton("Back", onClose)
            }
            return@Column
        }

        if (direction == Direction.LISTEN) {
            val options = remember(card.id) {
                (state.cards.filter { it.id != card.id && it.english != card.english }.shuffled().take(3).map { it.english } + card.english).shuffled()
            }
            var picked by remember(card.id) { mutableStateOf<String?>(null) }
            LaunchedEffect(picked) { if (picked != null && picked == card.english) { delay(900); advance(card, Grade.GOOD) } }
            Spacer(Modifier.height(Space.l))
            HeroCard(Modifier.weight(1f), accent = Night.jade) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("WHAT DID YOU HEAR?", style = MonoStyle.copy(letterSpacing = 1.2.sp), color = Night.jade)
                    Spacer(Modifier.height(Space.l))
                    PrimaryButton("Play again", { vm.speaker.say(card.hanzi) }, color = Night.jade)
                    TextButton(onClick = { vm.speaker.say(card.hanzi, slow = true) }) { Text("Slow", color = Night.muted) }
                    if (picked != null) {
                        Spacer(Modifier.height(Space.m))
                        HanziText(card.hanzi, 38f)
                        PinyinText(card.pinyin, style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
            Spacer(Modifier.height(Space.m))
            Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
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
                        shape = RoundedCornerShape(Radius.md),
                        colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = 0.16f), contentColor = color),
                    ) { Text(option, style = MaterialTheme.typography.titleSmall) }
                }
                if (picked != null) Text(
                    if (picked == card.english) "Right! 对了" else "Not quite. Tap any answer to continue.",
                    style = MaterialTheme.typography.bodySmall, color = Night.muted, modifier = Modifier.align(Alignment.CenterHorizontally),
                )
            }
            return@Column
        }

        Spacer(Modifier.height(Space.l))
        AnimatedContent(
            card.id, Modifier.weight(1f),
            transitionSpec = {
                val enter = slideInHorizontally(tween(220, easing = Motion.Emph)) { it / 4 } + fadeIn(tween(180))
                if (lastGrade == Grade.AGAIN) {
                    enter togetherWith (slideOutVertically(tween(180, easing = Motion.EmphAcc)) { it / 10 } + fadeOut(tween(150)))
                } else {
                    enter togetherWith (slideOutHorizontally(tween(180, easing = Motion.EmphAcc)) { -it / 3 } + fadeOut(tween(150)))
                }
            },
            label = "card",
        ) { cid ->
            val c = state.cards.firstOrNull { it.id == cid } ?: return@AnimatedContent
            val isShown = if (cid == card.id) shown else true
            val accent = deckAccent(c.deck)
            val stageShape = RoundedCornerShape(28.dp)
            val stageBg = if (Night.isLight) {
                Brush.verticalGradient(listOf(Color.White, accent.copy(alpha = 0.08f)))
            } else {
                Brush.verticalGradient(listOf(accent.copy(alpha = if (isShown) 0.28f else 0.18f), Night.violet.copy(alpha = 0.18f), Night.card.copy(alpha = 0.65f)))
            }

            Box(
                Modifier
                    .fillMaxSize()
                    .clip(stageShape)
                    .background(if (Night.isLight) Color.White else Night.ground1.copy(alpha = 0.55f))
                    .background(stageBg)
                    .border(1.4.dp, if (isShown) accent.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.20f), stageShape)
                    .pressClick(haptic = false) { if (cid == card.id) shown = true }
                    .padding(Space.x),
            ) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    Column(
                        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).heightIn(min = maxHeight),
                        verticalArrangement = Arrangement.Center,
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        val deckTitle = Decks.firstOrNull { it.id == c.deck }?.title ?: "Phrase"
                        Pill(if (c.isNew) "New · $deckTitle" else deckTitle, accent)
                        Spacer(Modifier.height(Space.l))
                        if (direction == Direction.READ) {
                            HanziText(c.hanzi, 48f, weight = FontWeight.Medium)
                        } else {
                            Text(c.english, style = MaterialTheme.typography.headlineMedium, color = Night.ink, textAlign = TextAlign.Center)
                        }

                        val reveal by animateFloatAsState(if (isShown) 1f else 0f, tween(220, easing = Motion.Emph), label = "reveal")
                        if (isShown) {
                            Box(
                                Modifier.padding(vertical = Space.l).width(56.dp).height(2.dp).clip(CircleShape)
                                    .background(Brush.horizontalGradient(listOf(Color.Transparent, accent, Color.Transparent))),
                            )
                        } else {
                            Spacer(Modifier.height(Space.x))
                        }

                        Column(
                            Modifier.graphicsLayer { alpha = reveal; translationY = (1f - reveal) * 8.dp.toPx() },
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            if (direction == Direction.SAY) HanziText(c.hanzi, 44f)
                            PinyinText(c.pinyin, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
                            if (direction == Direction.READ) Text(c.english, style = MaterialTheme.typography.titleMedium, color = Night.muted, textAlign = TextAlign.Center)
                        }

                        Spacer(Modifier.height(Space.l))
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s, Alignment.CenterHorizontally), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                            Pill("Listen", Night.jade, onClick = { vm.speaker.say(c.hanzi) })
                            Pill("Slow", Night.muted, onClick = { vm.speaker.say(c.hanzi, slow = true) })
                            if (isShown) Pill("Say it", Night.sun, onClick = { speaking = true })
                            if (isShown && !practice && cid == card.id) RealStar(state, c, vm, onUse = {
                                vm.recordReal(c)
                                scope.launch { delay(450); if (queue.firstOrNull() == c.id) advance(c, Grade.GOOD) }
                            })
                        }
                        if (!isShown) {
                            Spacer(Modifier.height(Space.m))
                            Text("Tap card to reveal", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(Space.m))
        if (!shown) {
            PrimaryButton("Reveal answer", { shown = true }, Modifier.fillMaxWidth())
        } else {
            Column {
                val stories = card.hanzi.map { it.toString() }.distinct().mapNotNull { ch -> state.charStories[ch]?.let { ch to it } }
                if (stories.isNotEmpty()) GlassCard(Modifier.padding(bottom = Space.s)) {
                    stories.forEach { (ch, st) -> Text("$ch  ·  $st", style = MaterialTheme.typography.bodyMedium, color = Night.ink.copy(alpha = 0.88f), modifier = Modifier.padding(vertical = 2.dp)) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    Grade.entries.forEach { g ->
                        val color = when (g) {
                            Grade.AGAIN -> Night.rose
                            Grade.HARD -> Night.violet
                            Grade.GOOD -> Night.jade
                            Grade.EASY -> Night.sun
                        }
                        val next = Srs.grade(card, g)
                        val padShape = RoundedCornerShape(Radius.md)
                        Column(
                            Modifier
                                .weight(1f)
                                .height(64.dp)
                                .clip(padShape)
                                .background(color.copy(alpha = if (Night.isLight) 0.14f else 0.22f))
                                .border(1.dp, color.copy(alpha = 0.45f), padShape)
                                .pressClick(haptic = false) {
                                    advance(card, g)
                                },
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(g.label, style = MaterialTheme.typography.labelLarge, color = color)
                            Text(if (next.due <= today()) "now" else "${next.interval}d", style = MonoStyle.copy(fontSize = 11.sp), color = color.copy(alpha = 0.85f))
                        }
                    }
                }
            }
        }
        UndoChip(undo, onUndo = ::takeBack)
    }
}

@Composable
private fun UndoChip(undo: Pair<Card, Grade>?, onUndo: () -> Unit) {
    AnimatedVisibility(undo != null, enter = fadeIn(), exit = fadeOut()) {
        val (c, g) = undo ?: return@AnimatedVisibility
        Row(Modifier.fillMaxWidth().padding(top = Space.s), horizontalArrangement = Arrangement.Center) {
            TextButton(onClick = onUndo) { Text("↶  Undo ${g.label} · ${c.hanzi}", color = Night.sun) }
        }
    }
}

private val idListSaver = listSaver<SnapshotStateList<String>, String>(
    save = { it.toList() },
    restore = { it.toMutableStateList() },
)

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun SpeakSheet(card: Card, vm: MainViewModel, onCalibrate: () -> Unit, onDismiss: () -> Unit) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = Night.sheet) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = Space.x).padding(bottom = Space.xxl),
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
        selected = selected,
        onClick = onClick,
        label = { Text(label) },
        shape = CircleShape,
        colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Night.coral,
            selectedLabelColor = if (Night.isLight) Color.White else Night.onSun,
            labelColor = Night.muted,
            containerColor = if (Night.isLight) Color.White.copy(alpha = 0.7f) else Color.White.copy(alpha = 0.09f),
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = if (Night.isLight) Night.outline else Color.White.copy(alpha = 0.15f),
            selectedBorderColor = Color.Transparent,
        ),
    )
}

@Composable
private fun WeakTones(state: AppState, onDrill: (Int, Int) -> Unit) {
    val acc = Stats.toneAccuracy(state)
    if (acc.values.all { it == null }) return
    val d = today()
    val now = Stats.toneAccuracyBetween(state, d - 6, d, min = 3)
    val before = Stats.toneAccuracyBetween(state, d - 30, d - 7, min = 3)
    val pair = Stats.weakestPair(state)
    GlassCard {
        Text("Your tones · last 30 days", style = MaterialTheme.typography.labelMedium, color = Night.muted)
        Spacer(Modifier.height(Space.s))
        (1..4).forEach { t ->
            val a = acc[t]
            val n = now[t]; val b = before[t]
            val trend = if (n != null && b != null) when { n > b + 0.05f -> " · ↑ better this week"; n < b - 0.05f -> " · ↓ dipped this week"; else -> "" } else ""
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 3.dp)) {
                Text("Tone $t", style = MaterialTheme.typography.labelMedium, color = toneColor(t), modifier = Modifier.width(56.dp))
                Column(Modifier.weight(1f)) {
                    Bar(a ?: 0f, toneColor(t).copy(alpha = 0.9f))
                    Text(Stats.toneWord(a) + trend, style = MaterialTheme.typography.labelSmall, color = Night.muted)
                }
            }
        }
        if (pair != null) {
            Spacer(Modifier.height(Space.m))
            PrimaryButton("Practice tones ${pair.first} & ${pair.second} · 2 min", { onDrill(pair.first, pair.second) }, color = Night.violet)
        }
    }
}
