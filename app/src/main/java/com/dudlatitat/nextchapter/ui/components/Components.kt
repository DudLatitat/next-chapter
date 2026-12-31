package com.dudlatitat.nextchapter.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Radius
import com.dudlatitat.nextchapter.ui.theme.Space

/** A rounded frosted card (20dp corners, 16dp padding), the standard container across every screen. */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    highlight: Boolean = false,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(Radius.lg)
    val press = rememberPress()
    Column(
        modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.pressScale(press) else Modifier)
            .frost(shape, strong = highlight)
            .then(if (onClick != null) Modifier.pressClickable(press, onClick = onClick) else Modifier)
            .padding(Space.l),
        content = content,
    )
}

/** Small uppercase label above a section. */
@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(),
        modifier = modifier.padding(start = Space.xs, top = Space.s, bottom = Space.xs),
        style = MaterialTheme.typography.labelSmall,
        color = Night.muted,
        letterSpacing = 1.2.sp,
    )
}

/** A big number with a caption under it. */
@Composable
fun Stat(value: String, label: String, color: Color = Night.ink, modifier: Modifier = Modifier) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.headlineMedium, color = color)
        Text(label, style = MaterialTheme.typography.labelMedium, color = Night.muted)
    }
}

/** A ring that fills to [progress] (0–1), animated (instant under Calm Motion). */
@Composable
fun ProgressRing(
    progress: Float,
    size: Dp,
    color: Color,
    stroke: Dp = 8.dp,
    modifier: Modifier = Modifier,
    center: @Composable () -> Unit = {},
) {
    val calm = LocalReduceMotion.current
    val target = progress.coerceIn(0f, 1f)
    val p by animateFloatAsState(target, tween(if (calm) 0 else 600), label = "ring")
    val track = if (Night.isLight) Night.outline.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.08f)
    Box(modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val s = stroke.toPx()
            val arc = Size(this.size.width - s, this.size.height - s)
            val tl = Offset(s / 2, s / 2)
            drawArc(track, 0f, 360f, false, tl, arc, style = Stroke(s))
            drawArc(color, -90f, 360f * p, false, tl, arc, style = Stroke(s, cap = StrokeCap.Round))
        }
        center()
    }
}

/** A thin rounded progress bar (4dp corners). */
@Composable
fun Bar(progress: Float, color: Color, modifier: Modifier = Modifier) {
    val calm = LocalReduceMotion.current
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(if (calm) 0 else 500), label = "bar")
    val track = if (Night.isLight) Night.outline.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.08f)
    Box(modifier.fillMaxWidth().height(Space.s).clip(RoundedCornerShape(Radius.xs)).background(track)) {
        Box(Modifier.fillMaxWidth(p).height(Space.s).clip(RoundedCornerShape(Radius.xs)).background(color))
    }
}

/**
 * A pill-shaped chip for actionable exceptions or quick filters.
 * When clickable, guarantees a full 48dp touch target.
 */
@Composable
fun Pill(text: String, color: Color, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val tap = if (onClick != null) Modifier.minimumInteractiveComponentSize().clip(RoundedCornerShape(50)).clickable(onClick = onClick) else Modifier
    val alpha = when {
        Night.isLight && onClick != null -> 0.16f
        Night.isLight -> 0.12f
        onClick != null -> 0.24f
        else -> 0.18f
    }
    Text(
        text,
        modifier = modifier.then(tap).clip(RoundedCornerShape(50)).background(color.copy(alpha = alpha)).padding(horizontal = Space.m, vertical = Space.xs),
        color = color,
        style = MaterialTheme.typography.labelMedium,
    )
}

/** The side margin of a screen: 16dp on the cover screen, 24dp on the wide inner screen. */
@Composable
fun screenGutter(): Dp = if (LocalConfiguration.current.screenWidthDp >= 600) Space.xl else Space.l

/** The Fold's wide inner screen (or any tablet-width window). */
@Composable
fun isWide(): Boolean = LocalConfiguration.current.screenWidthDp >= 600

/** Two columns side by side on the wide screen, each a stack of cards 12dp apart. */
@Composable
fun TwoPanes(left: @Composable () -> Unit, right: @Composable () -> Unit, leftWeight: Float = 1f) {
    Row(horizontalArrangement = Arrangement.spacedBy(Space.l), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(leftWeight), verticalArrangement = Arrangement.spacedBy(Space.card)) { left() }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.card)) { right() }
    }
}

/**
 * Keeps reading-width content centred on the wide inner screen instead of stretched edge to edge
 * (no effect on the narrow cover screen).
 */
fun Modifier.readable(max: Dp = 640.dp): Modifier =
    this.wrapContentWidth(Alignment.CenterHorizontally).widthIn(max = max)
