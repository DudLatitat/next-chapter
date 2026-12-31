package com.dudlatitat.nextchapter.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Card
import com.dudlatitat.nextchapter.ui.components.FocusMode
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.HapticKind
import com.dudlatitat.nextchapter.ui.components.HanziText
import com.dudlatitat.nextchapter.ui.components.HeaderCircleButton
import com.dudlatitat.nextchapter.ui.components.PinyinText
import com.dudlatitat.nextchapter.ui.components.PrimaryButton
import com.dudlatitat.nextchapter.ui.components.SecondaryButton
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.components.readable
import com.dudlatitat.nextchapter.ui.components.rememberHaptic
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Radius
import com.dudlatitat.nextchapter.ui.theme.Space
import kotlinx.coroutines.delay

/**
 * 60-Second Rapid-Fire Chinese Blitz:
 * High-dopamine speed recall built on your real learned phrases + native Xiaoxiao audio.
 * Combo multiplier (x1 -> x4) with escalating haptics, optional Ears-only mode, and saved Personal Best.
 */
@Composable
fun BlitzScreen(state: AppState, vm: MainViewModel, onBack: () -> Unit) {
    FocusMode()
    BackHandler(onBack = onBack)
    DisposableEffect(Unit) { onDispose { vm.speaker.stop() } }
    val haptic = rememberHaptic()

    val pool = remember(state.cards) {
        val started = state.cards.filter { !it.isNew }
        val base = if (started.size >= 8) started else state.cards
        base.distinctBy { it.english.lowercase() }
    }

    var started by remember { mutableStateOf(false) }
    var earsOnly by remember { mutableStateOf(false) }
    var secondsLeft by remember { mutableIntStateOf(60) }
    var score by remember { mutableIntStateOf(0) }
    var combo by remember { mutableIntStateOf(0) }
    var bestCombo by remember { mutableIntStateOf(0) }
    var hits by remember { mutableIntStateOf(0) }
    var misses by remember { mutableIntStateOf(0) }
    var finished by remember { mutableStateOf(false) }
    var roundIdx by remember { mutableIntStateOf(0) }
    var lastFlash by remember { mutableStateOf<Boolean?>(null) }
    var lastPickedId by remember { mutableStateOf<String?>(null) }

    data class BlitzRound(val target: Card, val options: List<Card>)

    val timerAnim = remember { Animatable(1f) }
    var lastTargetId by remember { mutableStateOf<String?>(null) }

    fun nextRound(seed: Int, excludeId: String? = lastTargetId): BlitzRound? {
        if (pool.size < 4) return null
        val rng = java.util.Random(System.nanoTime() + seed * 31L)
        val candidates = pool.filter { it.id != excludeId }.ifEmpty { pool }
        val target = candidates[rng.nextInt(candidates.size)]
        lastTargetId = target.id
        val distractors = pool.filter { it.id != target.id }.shuffled(rng).take(3)
        return BlitzRound(target, (distractors + target).shuffled(rng))
    }

    var round by remember { mutableStateOf<BlitzRound?>(null) }

    fun startRun() {
        score = 0
        combo = 0
        bestCombo = 0
        hits = 0
        misses = 0
        secondsLeft = 60
        finished = false
        lastFlash = null
        lastPickedId = null
        roundIdx = 0
        round = nextRound(1)
        started = true
    }

    // Smooth 60fps timer animation + second counter
    LaunchedEffect(started, finished) {
        if (!started || finished) return@LaunchedEffect
        timerAnim.snapTo(1f)
        timerAnim.animateTo(0f, tween(durationMillis = 60_000, easing = LinearEasing))
    }
    LaunchedEffect(started, finished) {
        if (!started || finished) return@LaunchedEffect
        while (secondsLeft > 0) {
            delay(1000)
            secondsLeft -= 1
        }
        finished = true
        vm.saveBlitzScore(score)
        haptic(HapticKind.Success)
    }

    // Auto-speak each new card
    LaunchedEffect(round?.target?.id, roundIdx, started, finished) {
        val target = round?.target ?: return@LaunchedEffect
        if (started && !finished) {
            vm.speaker.say(target.hanzi)
        }
    }

    // Clear brief flash after pick
    LaunchedEffect(lastPickedId, roundIdx) {
        if (lastPickedId != null) {
            delay(320)
            lastPickedId = null
            lastFlash = null
            roundIdx += 1
            round = nextRound(roundIdx + 7)
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .readable()
            .padding(horizontal = screenGutter(), vertical = Space.m),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        // Top header bar
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            HeaderCircleButton(onBack) { Icon(Icons.Rounded.Close, "Close", tint = Night.ink) }
            Spacer(Modifier.width(Space.m))
            Column(Modifier.weight(1f)) {
                Text("60-Second Blitz", style = MaterialTheme.typography.titleLarge, color = Night.ink)
                Text(
                    if (state.blitzBest > 0) "Personal best · ${state.blitzBest} pts" else "Rapid-fire speed recall",
                    style = MonoStyle.copy(fontSize = 11.5.sp),
                    color = Night.sun,
                )
            }
            // Ears-only toggle pill
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(if (earsOnly) Night.violet else Night.cardHigh)
                    .border(1.dp, if (earsOnly) Night.violet else Night.outline, CircleShape)
                    .pressClick { earsOnly = !earsOnly }
                    .padding(horizontal = Space.m, vertical = 8.dp),
            ) {
                Text(
                    if (earsOnly) "Ears only" else "Show Hanzi",
                    style = MonoStyle.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                    color = if (earsOnly) Color.White else Night.ink,
                )
            }
        }

        if (!started) {
            // Ready Stage
            Column(
                Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                val shape = RoundedCornerShape(32.dp)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(shape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Night.coral.copy(alpha = 0.28f),
                                    Night.sun.copy(alpha = 0.20f),
                                    Night.violet.copy(alpha = 0.24f),
                                ),
                            ),
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.24f), shape)
                        .padding(Space.xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text("⚡", fontSize = 54.sp)
                    Spacer(Modifier.height(Space.m))
                    Text("60 seconds on the clock", style = MaterialTheme.typography.headlineMedium, color = Night.ink, textAlign = TextAlign.Center)
                    Spacer(Modifier.height(Space.s))
                    Text(
                        "Hear Xiaoxiao speak from your ${pool.size} phrases. Tap the meaning fast to build a ×4 combo streak.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Night.ink.copy(alpha = 0.85f),
                        textAlign = TextAlign.Center,
                    )
                    Spacer(Modifier.height(Space.l))
                    PrimaryButton("Start 60s Blitz", onClick = { startRun() })
                }
            }
            Spacer(Modifier.height(Space.l))
        } else if (finished) {
            // End Scorecard
            val isNewBest = score > 0 && score >= state.blitzBest
            Column(
                Modifier.fillMaxWidth().weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                GlassCard {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (isNewBest) "NEW PERSONAL BEST" else "TIME'S UP", style = MonoStyle.copy(letterSpacing = 1.4.sp), color = if (isNewBest) Night.sun else Night.jade)
                        Spacer(Modifier.height(Space.s))
                        Text("$score", style = MonoStyle.copy(fontSize = 58.sp, lineHeight = 62.sp, fontWeight = FontWeight.Black), color = Night.ink)
                        Text("points", style = MaterialTheme.typography.titleMedium, color = Night.muted)
                        Spacer(Modifier.height(Space.l))
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("$hits", style = MonoStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold), color = Night.jade)
                                Text("Hits", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("${bestCombo}x", style = MonoStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold), color = Night.sun)
                                Text("Top streak", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                val acc = if (hits + misses == 0) 0 else (hits * 100) / (hits + misses)
                                Text("$acc%", style = MonoStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Bold), color = Night.violet)
                                Text("Accuracy", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                            }
                        }
                        Spacer(Modifier.height(Space.x))
                        PrimaryButton("Play again", onClick = { startRun() })
                        Spacer(Modifier.height(Space.s))
                        SecondaryButton("Done", onClick = onBack, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
            Spacer(Modifier.height(Space.l))
        } else {
            // Active Game Stage
            val mult = when {
                combo >= 10 -> 4
                combo >= 6 -> 3
                combo >= 3 -> 2
                else -> 1
            }
            val timerColor = when {
                secondsLeft <= 10 -> Night.coral
                secondsLeft <= 20 -> Night.sun
                else -> Night.jade
            }

            // Score + Glowing Circular Timer + Combo Ribbon
            Row(
                Modifier.fillMaxWidth().padding(vertical = Space.s),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text("SCORE", style = MonoStyle.copy(fontSize = 10.sp, letterSpacing = 1.sp), color = Night.muted)
                    Text("$score", style = MonoStyle.copy(fontSize = 28.sp, fontWeight = FontWeight.Black), color = Night.ink)
                }

                // Smooth 60fps Glowing 68dp Neon Timer Ring
                Box(Modifier.size(68.dp), contentAlignment = Alignment.Center) {
                    val progress = timerAnim.value
                    Canvas(Modifier.fillMaxSize()) {
                        val stroke = 5.dp.toPx()
                        drawCircle(Night.outline.copy(alpha = 0.35f), style = Stroke(stroke))
                        drawArc(
                            brush = Brush.sweepGradient(listOf(Night.coral, Night.sun, Night.jade, Night.coral)),
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(stroke, cap = StrokeCap.Round),
                        )
                    }
                    Text("${secondsLeft}s", style = MonoStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Black), color = timerColor)
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text("COMBO", style = MonoStyle.copy(fontSize = 10.sp, letterSpacing = 1.sp), color = Night.muted)
                    Text(
                        if (combo > 0) "×$mult · $combo" else "×1",
                        style = MonoStyle.copy(fontSize = 24.sp, fontWeight = FontWeight.Black),
                        color = if (mult >= 3) Night.coral else if (mult == 2) Night.sun else Night.muted,
                    )
                }
            }

            // Prompt Card
            val cur = round
            if (cur != null) {
                val borderTint by animateColorAsState(
                    when (lastFlash) {
                        true -> Night.jade
                        false -> Night.coral
                        null -> Night.outline
                    },
                    tween(160),
                    label = "flash",
                )
                val cardShape = RoundedCornerShape(30.dp)
                Column(
                    Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = Space.s)
                        .clip(cardShape)
                        .background(
                            Brush.linearGradient(
                                listOf(
                                    Night.violet.copy(alpha = 0.22f),
                                    Night.coral.copy(alpha = 0.16f),
                                    Night.card,
                                ),
                            ),
                        )
                        .border(2.dp, borderTint, cardShape)
                        .pressClick { vm.speaker.say(cur.target.hanzi) }
                        .padding(Space.x),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    if (earsOnly) {
                        Box(
                            Modifier.size(72.dp).clip(CircleShape).background(Night.jade.copy(alpha = 0.22f)).border(1.5.dp, Night.jade, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.PlayArrow, "Replay audio", tint = Night.jade, modifier = Modifier.size(38.dp))
                        }
                        Spacer(Modifier.height(Space.m))
                        Text("Listen closely · tap to replay", style = MaterialTheme.typography.bodyMedium, color = Night.muted)
                    } else {
                        HanziText(cur.target.hanzi, max = 38f, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(Space.s))
                        PinyinText(cur.target.pinyin, style = MaterialTheme.typography.titleMedium)
                        Spacer(Modifier.height(Space.m))
                        Row(
                            Modifier
                                .clip(CircleShape)
                                .background(Night.cardHigh)
                                .border(1.dp, Night.outline, CircleShape)
                                .padding(horizontal = Space.m, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Rounded.Refresh, null, tint = Night.sun, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Tap card to replay", style = MonoStyle.copy(fontSize = 11.sp), color = Night.ink.copy(alpha = 0.85f))
                        }
                    }
                }

                // 4 Rapid-Tap Options
                Column(verticalArrangement = Arrangement.spacedBy(Space.s), modifier = Modifier.padding(bottom = Space.m)) {
                    cur.options.forEach { opt ->
                        val isTarget = opt.id == cur.target.id
                        val isPicked = opt.id == lastPickedId
                        val bg = when {
                            lastPickedId != null && isTarget -> Night.jade.copy(alpha = 0.30f)
                            isPicked && !isTarget -> Night.coral.copy(alpha = 0.32f)
                            else -> Night.cardHigh
                        }
                        val brd = when {
                            lastPickedId != null && isTarget -> Night.jade
                            isPicked && !isTarget -> Night.coral
                            else -> Night.outline.copy(alpha = 0.65f)
                        }
                        val optShape = RoundedCornerShape(Radius.lg)
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clip(optShape)
                                .background(bg)
                                .border(1.5.dp, brd, optShape)
                                .pressClick(haptic = false) {
                                    if (lastPickedId != null) return@pressClick
                                    lastPickedId = opt.id
                                    if (isTarget) {
                                        combo += 1
                                        if (combo > bestCombo) bestCombo = combo
                                        hits += 1
                                        val m = when {
                                            combo >= 10 -> 4
                                            combo >= 6 -> 3
                                            combo >= 3 -> 2
                                            else -> 1
                                        }
                                        score += 10 * m
                                        lastFlash = true
                                        haptic(if (combo % 3 == 0) HapticKind.Success else HapticKind.Tap)
                                    } else {
                                        combo = 0
                                        misses += 1
                                        lastFlash = false
                                        haptic(HapticKind.Warning)
                                    }
                                }
                                .padding(horizontal = Space.l, vertical = Space.m),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Text(
                                opt.english,
                                style = MaterialTheme.typography.titleSmall,
                                color = Night.ink,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }
    }
}
