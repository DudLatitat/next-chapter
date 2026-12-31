package com.dudlatitat.nextchapter.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Radius
import com.dudlatitat.nextchapter.ui.theme.Space

/**
 * One consistent loading skeleton matching real geometry (Unslop Rule 10).
 * Pulses softly when motion is enabled and stays static under Calm Motion.
 */
@Composable
fun FrostSkeleton(modifier: Modifier = Modifier, shape: Shape = RoundedCornerShape(Radius.sm)) {
    val calm = LocalReduceMotion.current
    val alpha = if (calm) {
        0.10f
    } else {
        val transition = rememberInfiniteTransition(label = "skeleton")
        val a by transition.animateFloat(
            initialValue = 0.06f,
            targetValue = 0.16f,
            animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Reverse),
            label = "skelAlpha",
        )
        a
    }
    Box(
        modifier
            .clearAndSetSemantics { }
            .clip(shape)
            .background(Night.ink.copy(alpha = alpha)),
    )
}

/** Matches a ListRow (40dp badge + 2 text lines) inside a ListGroup. */
@Composable
fun RowSkeletonList(count: Int = 3, modifier: Modifier = Modifier) {
    ListGroup(modifier) {
        repeat(count) { i ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = Space.l, vertical = Space.m),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FrostSkeleton(Modifier.size(40.dp), CircleShape)
                Spacer(Modifier.width(Space.m))
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(Space.s)) {
                    FrostSkeleton(Modifier.fillMaxWidth(if (i % 2 == 0) 0.55f else 0.7f).height(16.dp))
                    FrostSkeleton(Modifier.fillMaxWidth(0.85f).height(12.dp))
                }
            }
        }
    }
}

/** Matches a standard FrostCard / phrase card. */
@Composable
fun CardSkeleton(height: Dp = 112.dp, modifier: Modifier = Modifier) {
    GlassCard(modifier) {
        FrostSkeleton(Modifier.fillMaxWidth(0.45f).height(20.dp))
        Spacer(Modifier.height(Space.s))
        FrostSkeleton(Modifier.fillMaxWidth(0.8f).height(14.dp))
        Spacer(Modifier.height(Space.s))
        FrostSkeleton(Modifier.fillMaxWidth(0.6f).height(14.dp))
        if (height > 112.dp) {
            Spacer(Modifier.height(Space.l))
            FrostSkeleton(Modifier.fillMaxWidth().height(44.dp), RoundedCornerShape(Radius.md))
        }
    }
}
