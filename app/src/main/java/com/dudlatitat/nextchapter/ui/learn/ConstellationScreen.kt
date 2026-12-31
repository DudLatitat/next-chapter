package com.dudlatitat.nextchapter.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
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
import androidx.compose.runtime.mutableFloatStateOf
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Card
import com.dudlatitat.nextchapter.data.Decks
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
import kotlin.math.sqrt

private data class StarNode(
    val card: Card,
    val deckLabel: String,
    val nx: Float,
    val ny: Float,
    val color: Color,
    val realCount: Int,
)

private fun deckTitleFor(deckId: String): String =
    Decks.firstOrNull { it.id == deckId }?.title ?: "My phrases"

/** Wide golden-angle spiral star galaxy clustered by deck (zero vertical stripe clumping). */
private fun buildStarField(state: AppState): List<StarNode> {
    val started = state.cards.filter { !it.isNew }
    val cards = if (started.size >= 12) started else state.cards.take(64)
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

    val goldenAngle = 2.3999632f // radians (~137.5 deg) for natural galaxy distribution
    return cards.mapIndexed { globalIdx, c ->
        val dIdx = decks.indexOf(c.deck).coerceAtLeast(0)
        // Spread deck centers evenly around an ellipse across the full screen width & height
        val deckAngle = (dIdx * 2.0 * PI / decks.size.coerceAtLeast(1)) - PI / 4.0
        val rx = if (decks.size <= 1) 0f else 0.27f
        val ry = if (decks.size <= 1) 0f else 0.24f
        val cx = 0.50f + (cos(deckAngle) * rx).toFloat()
        val cy = 0.46f + (sin(deckAngle) * ry).toFloat()

        // Local golden-angle phyllotaxis scatter around each deck center
        val localHash = ((c.id.hashCode() and 0x7FFFFFFF) % 97) + 1
        val a = localHash * goldenAngle + (globalIdx * 0.13f)
        val r = 0.04f + sqrt((localHash % 29) / 29f) * 0.17f
        val nx = (cx + cos(a) * r).coerceIn(0.08f, 0.92f)
        val ny = (cy + sin(a) * r * 0.92f).coerceIn(0.14f, 0.80f)

        StarNode(
            card = c,
            deckLabel = deckTitleFor(c.deck),
            nx = nx,
            ny = ny,
            color = palette[dIdx % palette.size],
            realCount = realByCard[c.id] ?: 0,
        )
    }
}

/** Compact preview card of your Living Phrase Constellation for Speak -> Journey. */
@Composable
fun MiniConstellationCard(state: AppState, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val stars = remember(state.cards, state.realUses) { buildStarField(state) }
    val realStars = stars.count { it.realCount > 0 }
    val knownStars = state.cards.count { it.isKnown }
    val shape = RoundedCornerShape(Radius.xl)

    Box(
        modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(shape)
            .background(
                Brush.linearGradient(
                    listOf(Color(0xFF0E1230), Color(0xFF1A2352), Color(0xFF0C0E22)),
                ),
            )
            .border(1.dp, Color.White.copy(alpha = 0.16f), shape)
            .pressClick(onClick = onOpen),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val byDeck = stars.groupBy { it.card.deck }
            byDeck.values.forEach { group ->
                val sorted = group.sortedBy { it.nx }
                for (i in 0 until (sorted.size - 1).coerceAtMost(7)) {
                    val a = sorted[i]
                    val b = sorted[i + 1]
                    drawLine(
                        a.color.copy(alpha = 0.24f),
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
                val r = if (isGold) 4.2.dp.toPx() else if (s.card.isKnown) 3.dp.toPx() else 2.dp.toPx()
                drawCircle(c.copy(alpha = if (isGold) 0.34f else 0.22f), radius = r * 2.5f, center = p)
                drawCircle(c, radius = r, center = p)
            }
        }
        Column(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xDD0B0E20))))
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
 * Full-Screen Pan & Pinch-Zoom Touch-Interactive Living Phrase Constellation:
 * Drag to explore, pinch to zoom (0.8x - 3x), tap any star to inspect & hear Xiaoxiao speak it.
 * Safe deck display titles (zero raw internal deck IDs) and full gesture-bar clearance.
 */
@Composable
fun ConstellationScreen(state: AppState, vm: MainViewModel, onBack: () -> Unit) {
    FocusMode()
    BackHandler(onBack = onBack)
    val haptic = rememberHaptic()
    val stars = remember(state.cards, state.realUses) { buildStarField(state) }
    var selected by remember { mutableStateOf<StarNode?>(stars.firstOrNull { it.realCount > 0 } ?: stars.firstOrNull()) }
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }

    val knownCount = state.cards.count { it.isKnown }
    val realTotal = state.realUses.size

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF0A0D24), Color(0xFF141B44), Color(0xFF090B1A)),
                ),
            ),
    ) {
        // Pan + Pinch-Zoom + Tap Star Galaxy Canvas
        Canvas(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    detectTransformGestures { _, panChange, zoomChange, _ ->
                        val nextZoom = (zoom * zoomChange).coerceIn(0.8f, 3.0f)
                        zoom = nextZoom
                        val maxOffset = size.width * 0.45f * nextZoom
                        pan = Offset(
                            (pan.x + panChange.x).coerceIn(-maxOffset, maxOffset),
                            (pan.y + panChange.y).coerceIn(-maxOffset, maxOffset),
                        )
                    }
                }
                .pointerInput(stars) {
                    detectTapGestures { tap ->
                        val cx = size.width * 0.5f
                        val cy = size.height * 0.5f
                        val hit = stars.minByOrNull { s ->
                            val sx = cx + (s.nx * size.width - cx) * zoom + pan.x
                            val sy = cy + (s.ny * size.height - cy) * zoom + pan.y
                            hypot(sx - tap.x, sy - tap.y)
                        }
                        if (hit != null) {
                            val sx = cx + (hit.nx * size.width - cx) * zoom + pan.x
                            val sy = cy + (hit.ny * size.height - cy) * zoom + pan.y
                            if (hypot(sx - tap.x, sy - tap.y) < 48.dp.toPx()) {
                                selected = hit
                                haptic(HapticKind.Tap)
                                vm.speaker.say(hit.card.hanzi)
                            }
                        }
                    }
                },
        ) {
            val cx = size.width * 0.5f
            val cy = size.height * 0.5f
            fun project(nx: Float, ny: Float): Offset =
                Offset(cx + (nx * size.width - cx) * zoom + pan.x, cy + (ny * size.height - cy) * zoom + pan.y)

            // Nebula depth blooms
            drawCircle(
                Brush.radialGradient(listOf(Color(0x33FF6B9E), Color.Transparent), Offset(size.width * 0.82f, size.height * 0.22f), size.width * 0.6f),
                radius = size.width * 0.6f,
                center = Offset(size.width * 0.82f, size.height * 0.22f),
            )
            drawCircle(
                Brush.radialGradient(listOf(Color(0x3329E0B8), Color.Transparent), Offset(size.width * 0.18f, size.height * 0.58f), size.width * 0.55f),
                radius = size.width * 0.55f,
                center = Offset(size.width * 0.18f, size.height * 0.58f),
            )

            // Constellation lines connecting stars inside each deck
            val byDeck = stars.groupBy { it.card.deck }
            byDeck.values.forEach { group ->
                val ordered = group.sortedBy { it.nx }
                for (i in 0 until (ordered.size - 1).coerceAtMost(14)) {
                    val a = ordered[i]
                    val b = ordered[i + 1]
                    drawLine(
                        a.color.copy(alpha = 0.24f),
                        project(a.nx, a.ny),
                        project(b.nx, b.ny),
                        strokeWidth = 1.2.dp.toPx(),
                    )
                }
            }

            // Draw each star
            stars.forEach { s ->
                val pos = project(s.nx, s.ny)
                val isGold = s.realCount > 0
                val isSel = selected?.card?.id == s.card.id
                val col = if (isGold) Color(0xFFFFD166) else s.color
                val baseR = when {
                    isSel -> 7.dp.toPx()
                    isGold -> 5.5.dp.toPx()
                    s.card.isKnown -> 4.dp.toPx()
                    else -> 2.8.dp.toPx()
                }
                if (isSel) {
                    drawCircle(col.copy(alpha = 0.36f), radius = baseR * 3.6f, center = pos)
                    drawCircle(Color.White.copy(alpha = 0.72f), radius = baseR * 2.1f, center = pos, style = Stroke(1.5.dp.toPx()))
                } else {
                    drawCircle(col.copy(alpha = if (isGold) 0.30f else 0.20f), radius = baseR * 2.4f, center = pos)
                }

                if (isGold) {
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

        // Top HUD safely below status bar
        Row(
            Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = screenGutter(), vertical = Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            HeaderCircleButton(onBack, onColor = true) { Icon(Icons.Rounded.Close, "Close", tint = Color.White) }
            Spacer(Modifier.width(Space.m))
            Column(Modifier.weight(1f)) {
                Text("Living Phrase Sky", style = MaterialTheme.typography.titleLarge, color = Color.White)
                Text(
                    "$knownCount bright · $realTotal ★ real · pinch to zoom",
                    style = MonoStyle.copy(fontSize = 11.5.sp),
                    color = Color(0xFFFFD166),
                )
            }
            if (zoom != 1f || pan != Offset.Zero) {
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                        .pressClick { zoom = 1f; pan = Offset.Zero }
                        .padding(horizontal = Space.m, vertical = 6.dp),
                ) {
                    Text("Reset", style = MonoStyle.copy(fontSize = 11.sp), color = Color.White)
                }
            }
        }

        // Selected star detail card safely padded above Android gesture bar
        AnimatedVisibility(
            visible = selected != null,
            enter = slideInVertically { it / 2 } + fadeIn(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(horizontal = screenGutter(), vertical = Space.l),
        ) {
            selected?.let { node ->
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Radius.xl))
                        .background(Color(0xEE161B30))
                        .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(Radius.xl))
                        .padding(Space.l),
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(
                                "${node.deckLabel.uppercase()} · " + if (node.realCount > 0) "★ said ${node.realCount}× for real" else if (node.card.isKnown) "Known star" else "Growing star",
                                style = MonoStyle.copy(fontSize = 10.5.sp, letterSpacing = 1.sp),
                                color = if (node.realCount > 0) Color(0xFFFFD166) else node.color,
                            )
                            Spacer(Modifier.height(4.dp))
                            HanziText(node.card.hanzi, max = 28f, color = Color.White, align = TextAlign.Start)
                            PinyinText(node.card.pinyin, style = MaterialTheme.typography.titleSmall, textAlign = TextAlign.Start)
                            Text(node.card.english, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.88f))
                        }
                        Spacer(Modifier.width(Space.m))
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(Space.s)) {
                            Box(
                                Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF29E0B8))
                                    .pressClick { vm.speaker.say(node.card.hanzi) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.PlayArrow, "Listen", tint = Color(0xFF0E111B))
                            }
                            Box(
                                Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFFFD166).copy(alpha = 0.22f))
                                    .border(1.dp, Color(0xFFFFD166), CircleShape)
                                    .pressClick {
                                        haptic(HapticKind.Success)
                                        vm.recordReal(node.card)
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Star, "Said it for real", tint = Color(0xFFFFD166), modifier = Modifier.size(20.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
