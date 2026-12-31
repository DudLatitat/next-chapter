package com.dudlatitat.nextchapter.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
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
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.components.rememberHaptic
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Radius
import com.dudlatitat.nextchapter.ui.theme.Space
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class StarNode(
    val card: Card,
    val nx: Float,
    val ny: Float,
    val color: Color,
    val realCount: Int,
)

private fun buildStarField(state: AppState): List<StarNode> {
    val started = state.cards.filter { !it.isNew }
    val cards = if (started.isNotEmpty()) started else state.cards.take(36)
    val decks = cards.map { it.deck }.distinct()
    val realByCard = state.realUses.groupingBy { it.id }.eachCount()
    val palette = listOf(
        Color(0xFF3AE3BD),
        Color(0xFFFF82B2),
        Color(0xFFB8A6FF),
        Color(0xFFFFD166),
        Color(0xFFFF7B89),
        Color(0xFF6CCBFF),
    )

    return cards.map { c ->
        val dIdx = decks.indexOf(c.deck).coerceAtLeast(0)
        val angle = (dIdx * 2.0 * PI / decks.size.coerceAtLeast(1)) - PI / 2.0
        val centerR = if (decks.size <= 1) 0f else 0.28f
        val cx = 0.5f + (cos(angle) * centerR).toFloat()
        val cy = 0.48f + (sin(angle) * centerR * 0.92f).toFloat()
        val h1 = (c.id.hashCode() * 2654435761L)
        val h2 = (c.hanzi.hashCode() * 2246822519L)
        val a = ((h1 and 0xFFFF).toFloat() / 65535f) * (2f * PI.toFloat())
        val r = 0.04f + ((h2 and 0xFFFF).toFloat() / 65535f) * 0.16f
        val nx = (cx + cos(a) * r).coerceIn(0.08f, 0.92f)
        val ny = (cy + sin(a) * r).coerceIn(0.12f, 0.86f)
        StarNode(
            card = c,
            nx = nx,
            ny = ny,
            color = palette[dIdx % palette.size],
            realCount = realByCard[c.id] ?: 0,
        )
    }
}

/** Compact preview card of your Living Phrase Constellation for the Speak tab. */
@Composable
fun MiniConstellationCard(state: AppState, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val stars = remember(state.cards, state.realUses) { buildStarField(state) }
    val realStars = stars.count { it.realCount > 0 }
    val knownStars = state.cards.count { it.isKnown }
    val shape = RoundedCornerShape(Radius.xl)

    Box(
        modifier
            .fillMaxWidth()
            .height(148.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF15194A), Color(0xFF1F2768), Color(0xFF121238)),
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.22f), shape)
            .pressClick(onClick = onOpen),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            // Subtle constellation lines within each deck
            val byDeck = stars.groupBy { it.card.deck }
            byDeck.values.forEach { group ->
                val sorted = group.sortedBy { it.nx }
                for (i in 0 until (sorted.size - 1).coerceAtMost(6)) {
                    val a = sorted[i]
                    val b = sorted[i + 1]
                    drawLine(
                        a.color.copy(alpha = 0.22f),
                        Offset(a.nx * size.width, a.ny * size.height),
                        Offset(b.nx * size.width, b.ny * size.height),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
            }
            stars.forEach { s ->
                val p = Offset(s.nx * size.width, s.ny * size.height)
                val isGold = s.realCount > 0
                val c = if (isGold) Color(0xFFFFD166) else s.color
                val r = if (isGold) 4.5.dp.toPx() else if (s.card.isKnown) 3.dp.toPx() else 2.dp.toPx()
                drawCircle(c.copy(alpha = if (isGold) 0.34f else 0.20f), radius = r * 2.5f, center = p)
                drawCircle(c, radius = r, center = p)
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xCC111336))))
                .padding(Space.l),
            verticalArrangement = Arrangement.Bottom,
        ) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.SpaceBetween) {
                Column(Modifier.weight(1f)) {
                    Text("Phrase Constellation", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        "$knownStars bright stars · $realStars golden ★ said for real",
                        style = MonoStyle.copy(fontSize = 11.5.sp),
                        color = Color(0xFFFFD166),
                    )
                }
                Text("Explore sky →", style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
        }
    }
}

/**
 * Full-Screen Touch-Interactive Phrase Constellation:
 * Every studied phrase shines as a star clustered by deck. Golden 4-point stars mark phrases
 * you actually said for real. Tap any star to lock onto it and hear Xiaoxiao speak it aloud.
 */
@Composable
fun ConstellationScreen(state: AppState, vm: MainViewModel, onBack: () -> Unit) {
    FocusMode()
    BackHandler(onBack = onBack)
    val haptic = rememberHaptic()
    val stars = remember(state.cards, state.realUses) { buildStarField(state) }
    var selected by remember { mutableStateOf<StarNode?>(stars.firstOrNull { it.realCount > 0 } ?: stars.firstOrNull()) }

    val knownCount = state.cards.count { it.isKnown }
    val realTotal = state.realUses.size

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0E1238), Color(0xFF1A225C), Color(0xFF0D0E29)),
                ),
            ),
    ) {
        // Touch-interactive sky canvas
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(stars) {
                    detectTapGestures { tap ->
                        val hit = stars.minByOrNull { s ->
                            hypot(s.nx * size.width - tap.x, s.ny * size.height - tap.y)
                        }
                        if (hit != null && hypot(hit.nx * size.width - tap.x, hit.ny * size.height - tap.y) < 48.dp.toPx()) {
                            selected = hit
                            haptic(HapticKind.Tap)
                            vm.speaker.say(hit.card.hanzi)
                        }
                    }
                },
        ) {
            // Soft nebula blooms
            drawCircle(
                Brush.radialGradient(listOf(Color(0x33FF7B89), Color.Transparent), Offset(size.width * 0.8f, size.height * 0.2f), size.width * 0.6f),
                radius = size.width * 0.6f,
                center = Offset(size.width * 0.8f, size.height * 0.2f),
            )
            drawCircle(
                Brush.radialGradient(listOf(Color(0x333AE3BD), Color.Transparent), Offset(size.width * 0.2f, size.height * 0.55f), size.width * 0.55f),
                radius = size.width * 0.55f,
                center = Offset(size.width * 0.2f, size.height * 0.55f),
            )

            // Constellation lines per deck
            val byDeck = stars.groupBy { it.card.deck }
            byDeck.values.forEach { group ->
                val ordered = group.sortedBy { it.nx }
                for (i in 0 until (ordered.size - 1).coerceAtMost(14)) {
                    val a = ordered[i]
                    val b = ordered[i + 1]
                    drawLine(
                        a.color.copy(alpha = 0.22f),
                        Offset(a.nx * size.width, a.ny * size.height),
                        Offset(b.nx * size.width, b.ny * size.height),
                        strokeWidth = 1.2.dp.toPx(),
                    )
                }
            }

            // Draw each star
            stars.forEach { s ->
                val pos = Offset(s.nx * size.width, s.ny * size.height)
                val isGold = s.realCount > 0
                val isSel = selected?.card?.id == s.card.id
                val col = if (isGold) Color(0xFFFFD166) else s.color
                val baseR = when {
                    isSel -> 7.dp.toPx()
                    isGold -> 5.5.dp.toPx()
                    s.card.isKnown -> 4.dp.toPx()
                    else -> 2.5.dp.toPx()
                }
                if (isSel) {
                    drawCircle(col.copy(alpha = 0.35f), radius = baseR * 3.6f, center = pos)
                    drawCircle(Color.White.copy(alpha = 0.65f), radius = baseR * 2.1f, center = pos, style = androidx.compose.ui.graphics.drawscope.Stroke(1.5.dp.toPx()))
                } else {
                    drawCircle(col.copy(alpha = if (isGold) 0.30f else 0.18f), radius = baseR * 2.5f, center = pos)
                }

                if (isGold) {
                    // Draw glowing 4-point diamond star
                    val p = Path().apply {
                        moveTo(pos.x, pos.y - baseR * 1.5f)
                        lineTo(pos.x + baseR * 0.45f, pos.y - baseR * 0.45f)
                        lineTo(pos.x + baseR * 1.5f, pos.y)
                        lineTo(pos.x + baseR * 0.45f, pos.y + baseR * 0.45f)
                        lineTo(pos.x, pos.y + baseR * 1.5f)
                        lineTo(pos.x - baseR * 0.45f, pos.y + baseR * 0.45f)
                        lineTo(pos.x - baseR * 1.5f, pos.y)
                        lineTo(pos.x - baseR * 0.45f, pos.y - baseR * 0.45f)
                        close()
                    }
                    drawPath(p, Color(0xFFFFE599))
                } else {
                    drawCircle(col, radius = baseR, center = pos)
                }
            }
        }

        // Top HUD
        Row(
            Modifier.fillMaxWidth().padding(horizontal = screenGutter(), vertical = Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeaderCircleButton(onBack) { Icon(Icons.Rounded.Close, "Close", tint = Color.White) }
            Spacer(Modifier.width(Space.m))
            Column(Modifier.weight(1f)) {
                Text("Living Phrase Sky", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                    "$knownCount bright · $realTotal ★ said for real · tap any star",
                    style = MonoStyle.copy(fontSize = 11.5.sp),
                    color = Color(0xFFFFD166),
                )
            }
        }

        // Selected star frosted detail card at bottom
        AnimatedVisibility(
            visible = selected != null,
            enter = slideInVertically { it / 2 } + fadeIn(),
            modifier = Modifier.align(Alignment.BottomCenter).padding(horizontal = screenGutter(), vertical = Space.l),
        ) {
            selected?.let { node ->
                GlassCard(strong = true) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${node.card.deck.uppercase()} · " + if (node.realCount > 0) "★ said ${node.realCount}× for real" else if (node.card.isKnown) "Known star" else "Growing star",
                                style = MonoStyle.copy(fontSize = 10.5.sp, letterSpacing = 1.sp),
                                color = if (node.realCount > 0) Night.sun else node.color,
                            )
                            Spacer(Modifier.height(4.dp))
                            HanziText(node.card.hanzi, max = 28f, align = androidx.compose.ui.text.style.TextAlign.Start)
                            PinyinText(node.card.pinyin, style = MaterialTheme.typography.titleSmall, textAlign = androidx.compose.ui.text.style.TextAlign.Start)
                            Text(node.card.english, style = MaterialTheme.typography.bodyMedium, color = Night.ink.copy(alpha = 0.88f))
                        }
                        Spacer(Modifier.width(Space.m))
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.s)) {
                            Box(
                                Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Night.jade)
                                    .pressClick { vm.speaker.say(node.card.hanzi) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.PlayArrow, "Listen", tint = Night.onSun)
                            }
                            Box(
                                Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Night.sun.copy(alpha = 0.22f))
                                    .border(1.dp, Night.sun, CircleShape)
                                    .pressClick {
                                        haptic(HapticKind.Confirm)
                                        vm.recordReal(node.card)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Star, "Said it for real", tint = Night.sun, modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
