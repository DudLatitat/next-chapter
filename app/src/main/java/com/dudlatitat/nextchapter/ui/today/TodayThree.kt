package com.dudlatitat.nextchapter.ui.today

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.State
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Characters
import com.dudlatitat.nextchapter.data.DayPlan
import com.dudlatitat.nextchapter.data.Ready
import com.dudlatitat.nextchapter.data.today
import com.dudlatitat.nextchapter.ui.components.Collapsible
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.Glyph
import com.dudlatitat.nextchapter.ui.components.GoChip
import com.dudlatitat.nextchapter.ui.components.IconBadge
import com.dudlatitat.nextchapter.ui.components.LocalReduceMotion
import com.dudlatitat.nextchapter.ui.components.Pill
import com.dudlatitat.nextchapter.ui.components.ProgressRing
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Space

/**
 * 今日三件 · Today's three: luminous quest card with glowing progress rings,
 * crisp divider rhythm, and quiet Prayer + Today's Character rows.
 */
@Composable
fun TodayThree(
    state: AppState,
    calm: Boolean,
    onItem: (DayPlan.Item) -> Unit,
    onPrayer: () -> Unit,
    quiet: Boolean = false,
    onChar: () -> Unit = {},
    @Suppress("UNUSED_PARAMETER") onWeek: () -> Unit = {},
) {
    val day = today()
    val plan = remember(state, day) { DayPlan.today(state, day) }
    val titleColor by animateColorAsState(if (plan.finished) Night.jade else Night.ink, label = "threeTitle")
    val dividerColor = if (Night.isLight) Night.outline.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.12f)

    GlassCard(highlight = plan.finished) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    if (plan.finished) "ALL DONE TODAY" else "TODAY'S THREE · 今日三件",
                    style = MonoStyle.copy(fontSize = 11.sp, letterSpacing = 1.2.sp),
                    color = if (plan.finished) Night.jade else Night.muted,
                )
                val sub = when {
                    plan.finished -> "Done for today. Anything more is a bonus."
                    plan.welcomeBack > 0 -> "Welcome back — just the ${DayPlan.COMEBACK_CAP} that matter most."
                    else -> "Three quiet wins"
                }
                Text(sub, style = MaterialTheme.typography.titleMedium, color = titleColor)
            }
            if (plan.doneCount > 0) {
                Text(
                    "${plan.doneCount}/${plan.items.size}",
                    style = MonoStyle.copy(fontSize = 13.sp, fontWeight = FontWeight.Bold),
                    color = Night.jade,
                )
            }
        }
        Spacer(Modifier.height(Space.s))
        val next = plan.items.indexOfFirst { !it.done }
        val still = LocalReduceMotion.current
        plan.items.forEachIndexed { i, item ->
            if (i > 0) HorizontalDivider(thickness = 1.dp, color = dividerColor)
            QuestRow(item, isNext = !quiet && i == next, breathe = !calm && !quiet && !still && i == next) { onItem(item) }
        }

        // Quiet Prayer row
        HorizontalDivider(thickness = 1.dp, color = dividerColor)
        val prayed = day in state.prayedDays
        Row(
            Modifier.fillMaxWidth().heightIn(min = 52.dp).pressClick(onClick = onPrayer).padding(vertical = Space.xs),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconBadge(Glyph.FAITH, 40.dp, filled = prayed, colorOverride = if (prayed) Night.jade else Night.pearl)
            Spacer(Modifier.width(Space.m))
            Text(
                if (prayed) "Prayed today" else "Prayer for today",
                style = MaterialTheme.typography.bodyMedium,
                color = if (prayed) Night.jade else Night.ink,
                modifier = Modifier.weight(1f),
            )
            if (prayed) Icon(Icons.Rounded.Check, "Done", tint = Night.jade)
            else Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = Night.muted)
        }

        // Quiet Today's character row
        val ch = Characters.today(state, day)
        val learned = Characters.learnedToday(state, day)
        if (ch != null || learned != null) {
            HorizontalDivider(thickness = 1.dp, color = dividerColor)
            Row(
                Modifier.fillMaxWidth().heightIn(min = 52.dp).pressClick(onClick = onChar).padding(vertical = Space.xs),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconBadge(ch ?: learned!!, if (ch == null) Night.jade else Night.sun, 40.dp, filled = ch == null)
                Spacer(Modifier.width(Space.m))
                Text(
                    if (ch != null) "Today's character" else "Character learned",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (ch == null) Night.jade else Night.ink,
                    modifier = Modifier.weight(1f),
                )
                if (ch == null) Icon(Icons.Rounded.Check, "Done", tint = Night.jade)
                else Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = Night.muted)
            }
        }
    }
}

private fun badgeOf(item: DayPlan.Item) = when (item.kind) {
    DayPlan.Kind.REVIEW -> "字"
    DayPlan.Kind.PLAY -> "玩"
    DayPlan.Kind.LIFE -> if (item.tool == "aplus") "考" else "晚"
}

@Composable
private fun QuestRow(item: DayPlan.Item, isNext: Boolean, breathe: Boolean, onClick: () -> Unit) {
    val color = when (item.kind) {
        DayPlan.Kind.REVIEW -> Night.sun
        DayPlan.Kind.PLAY -> Night.rose
        DayPlan.Kind.LIFE -> Night.violet
    }
    val ringColor by animateColorAsState(if (item.done) Night.jade else color, label = "ringColor")
    val breath: State<Float> = if (breathe) {
        rememberInfiniteTransition(label = "breathe").animateFloat(
            0f, 1f,
            infiniteRepeatable(tween(1600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
            label = "breath",
        )
    } else remember { mutableFloatStateOf(0f) }

    Row(
        Modifier.fillMaxWidth().heightIn(min = 64.dp).pressClick(onClick = onClick).padding(vertical = Space.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            if (breathe) Canvas(Modifier.size(48.dp)) {
                drawCircle(
                    Brush.radialGradient(listOf(color.copy(alpha = 0.16f + 0.30f * breath.value), Color.Transparent), center = center, radius = size.minDimension / 2),
                    radius = size.minDimension / 2,
                )
            }
            ProgressRing(item.progress, 44.dp, ringColor, stroke = 3.5.dp) {
                IconBadge(if (item.done) "✓" else badgeOf(item), if (item.done) Night.jade else color, 34.dp, filled = item.done)
            }
        }
        Spacer(Modifier.width(Space.m))
        Column(Modifier.weight(1f)) {
            Text(
                item.title,
                style = MaterialTheme.typography.titleSmall,
                color = if (item.done) Night.muted else Night.ink,
                textDecoration = if (item.done) TextDecoration.LineThrough else null,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(item.detail, style = MaterialTheme.typography.bodySmall, color = if (item.done) Night.jade else Night.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.width(Space.s))
        when {
            item.done -> Icon(Icons.Rounded.Check, "Done", tint = Night.jade)
            isNext -> GoChip("Go", color, onClick)
            else -> Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = color)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReadyLadder(state: AppState, onPiece: (String) -> Unit) {
    val ladder = Ready.family(state)
    val next = ladder.next
    Collapsible(
        "learn.ready2", "准备好了吗 · Ready for her family",
        summary = if (next == null) "Every step climbed ✓" else "${ladder.climbed}/${ladder.rungs.size} · next: ${next.title}",
        defaultOpen = true,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
            ladder.rungs.forEach { r ->
                val c: Color = when {
                    r.done -> Night.jade
                    r === next -> Night.sun
                    else -> if (Night.isLight) Night.outline.copy(alpha = 0.45f) else Color.White.copy(alpha = 0.14f)
                }
                Box(Modifier.weight(1f).height(8.dp).clip(RoundedCornerShape(50)).background(c))
            }
        }
        Spacer(Modifier.height(Space.m))
        if (next == null) {
            Text("You can get through a whole visit in Chinese. 了不起！", style = MaterialTheme.typography.bodyMedium, color = Night.jade)
            return@Collapsible
        }
        Text("Step ${ladder.rungs.indexOf(next) + 1} of ${ladder.rungs.size} · ${next.hanzi} ${next.title}", style = MaterialTheme.typography.titleSmall, color = Night.sun)
        Spacer(Modifier.height(Space.s))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s), verticalArrangement = Arrangement.spacedBy(Space.s)) {
            next.pieces.forEach { p ->
                val tool = p.tool
                Pill((if (p.done) "✓ " else "") + p.label, if (p.done) Night.jade else Night.rose, onClick = if (!p.done && tool != null) ({ onPiece(tool) }) else null)
            }
        }
        if (ladder.climbed > 0) {
            Spacer(Modifier.height(Space.s))
            Text(
                "Climbed: " + ladder.rungs.take(ladder.climbed).joinToString(" · ") { it.title },
                style = MaterialTheme.typography.bodySmall, color = Night.muted,
            )
        }
        Spacer(Modifier.height(Space.xs))
        Text("Ready for the trip: ${ladder.percent}%", style = MaterialTheme.typography.labelMedium, color = Night.muted)
    }
}
