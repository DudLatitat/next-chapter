package com.dudlatitat.nextchapter.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Space

/**
 * Calibrated motion language (DESIGN.target.md): fast 150-220ms ease-out transitions
 * (cubic-bezier(0.2, 0.8, 0.2, 1)), subtle 0.97 press states, and strict Calm Motion support.
 */
object Motion {
    val Emph = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)
    val EmphAcc = CubicBezierEasing(0.3f, 0f, 0.8f, 0.15f)
    const val PRESS = 150
    const val ENTER = 220
    const val EXIT = 160

    /** Going deeper (into a sub-screen): the new page slides gently from the right. */
    fun push(calm: Boolean = false): ContentTransform = if (calm) {
        fadeIn(tween(100)) togetherWith fadeOut(tween(80))
    } else {
        (slideInHorizontally(tween(ENTER, easing = Emph)) { it / 8 } + fadeIn(tween(180, delayMillis = 20))) togetherWith
            (slideOutHorizontally(tween(EXIT, easing = EmphAcc)) { -it / 16 } + fadeOut(tween(110)))
    }

    /** Coming back: the page underneath slides back from the left. */
    fun pop(calm: Boolean = false): ContentTransform = if (calm) {
        fadeIn(tween(100)) togetherWith fadeOut(tween(80))
    } else {
        (slideInHorizontally(tween(ENTER, easing = Emph)) { -it / 16 } + fadeIn(tween(180, delayMillis = 20))) togetherWith
            (slideOutHorizontally(tween(EXIT, easing = EmphAcc)) { it / 8 } + fadeOut(tween(110)))
    }

    /** Switching tabs: a quick fade-through settling cleanly from 98% size. */
    fun fadeThrough(calm: Boolean = false): ContentTransform = if (calm) {
        fadeIn(tween(100)) togetherWith fadeOut(tween(80))
    } else {
        (fadeIn(tween(180, delayMillis = 40, easing = Emph)) + scaleIn(tween(180, delayMillis = 40, easing = Emph), initialScale = 0.98f)) togetherWith
            fadeOut(tween(80))
    }
}

/**
 * A tab's own navigator: [root] is its main page, anything else is a pushed sub-screen.
 * The root keeps its scroll position and open sections via SaveableStateHolder.
 */
@Composable
fun <T> SubNav(
    target: T,
    isRoot: (T) -> Boolean,
    label: String,
    fullBleed: (T) -> Boolean = { false },
    content: @Composable (T) -> Unit,
) {
    val holder = rememberSaveableStateHolder()
    val calm = LocalReduceMotion.current
    if (!isRoot(target)) HideDock()
    AnimatedContent(
        target,
        transitionSpec = { if (isRoot(targetState)) Motion.pop(calm) else Motion.push(calm) },
        label = label,
    ) { t ->
        when {
            isRoot(t) -> holder.SaveableStateProvider("root") { content(t) }
            fullBleed(t) -> content(t)
            else -> Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) { ReadableWidth { content(t) } }
        }
    }
}

/** One press: its touch source and the animated scale (0.97 while held, 1.0 under Calm Motion). */
class Press(val source: MutableInteractionSource, val scale: State<Float>)

@Composable
fun rememberPress(): Press {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val calm = LocalReduceMotion.current
    val scale = animateFloatAsState(
        if (pressed && !calm) 0.97f else 1f,
        tween(Motion.PRESS, easing = Motion.Emph),
        label = "press",
    )
    return remember(source) { Press(source, scale) }
}

/** Shrinks with the press (put it before the background so the whole card sinks). */
fun Modifier.pressScale(p: Press): Modifier = graphicsLayer { scaleX = p.scale.value; scaleY = p.scale.value }

/** The click half: ripple, centralized haptic tick, then [onClick]. */
@Composable
fun Modifier.pressClickable(p: Press, enabled: Boolean = true, haptic: Boolean = true, onClick: () -> Unit): Modifier {
    val view = LocalView.current
    val calm = LocalReduceMotion.current
    return clickable(interactionSource = p.source, indication = androidx.compose.material3.ripple(), enabled = enabled) {
        if (haptic) triggerHaptic(view, HapticKind.Tap, calm)
        onClick()
    }
}

/** Press feedback for anything tappable: subtle 0.97 scale + centralized haptic tick. */
@Composable
fun Modifier.pressClick(enabled: Boolean = true, haptic: Boolean = true, onClick: () -> Unit): Modifier {
    val p = rememberPress()
    return pressScale(p).pressClickable(p, enabled, haptic, onClick)
}

/**
 * The one header every sub-screen uses: 48dp Back button (with BackHandler), Fraunces title (22sp),
 * optional Chinese subtitle, and at most one trailing action.
 */
@Composable
fun SubHeader(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    zh: String? = null,
    handleBack: Boolean = true,
    actions: @Composable RowScope.() -> Unit = {},
) {
    if (handleBack) BackHandler(onBack = onBack)
    Row(modifier.fillMaxWidth().padding(top = Space.m, bottom = Space.s), verticalAlignment = Alignment.CenterVertically) {
        HeaderCircleButton(onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, "Back", tint = Night.ink) }
        Spacer(Modifier.width(Space.m))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.headlineSmall, color = Night.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            if (zh != null) Text(zh, style = MaterialTheme.typography.labelMedium, color = Night.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        actions()
    }
}

/** Sub-screens cap at 680dp reading width when unfolded on the Fold inner screen. */
@Composable
fun ReadableWidth(max: Dp = 680.dp, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.fillMaxSize().widthIn(max = max)) { content() }
    }
}

/** A centred block at most [max] wide (for items inside a full-width list). */
@Composable
fun Centered(max: Dp = 760.dp, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
        Box(Modifier.widthIn(max = max)) { content() }
    }
}
