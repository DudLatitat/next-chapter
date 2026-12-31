package com.dudlatitat.nextchapter.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Radius
import com.dudlatitat.nextchapter.ui.theme.Space
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/*
 * Night-Sea Frost v2 Kit (DESIGN.target.md):
 * Unified 4/8px spacing, 5-step radii, 48dp touch targets, drawn chevron chrome,
 * app-level Snackbar+Undo, and Daylight/Night-Sea theme parity.
 */

/** The one card a tab leads with: 24dp corners, 20dp padding, single subtle accent wash. */
@Composable
fun HeroCard(modifier: Modifier = Modifier, accent: Color = Night.sun, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(Radius.xl)
    Column(
        modifier.fillMaxWidth().frost(shape, strong = true)
            .background(Brush.radialGradient(listOf(accent.copy(alpha = if (Night.isLight) 0.08f else 0.12f), Color.Transparent), radius = 900f))
            .border(1.dp, accent.copy(alpha = if (Night.isLight) 0.28f else 0.18f), shape)
            .padding(Space.x),
        content = content,
    )
}

/** Rows that belong together, in one frosted card (20dp corners) with 1dp hairline dividers. */
@Composable
fun ListGroup(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(Radius.lg)
    Column(modifier.fillMaxWidth().frost(shape), content = content)
}

/** One row of a [ListGroup]: full-row clickable (min 56dp), optional badge, drawn chevron. */
@Composable
fun ListRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    divider: Boolean = true,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = Night.muted) },
    titleColor: Color = Night.ink,
    onClick: (() -> Unit)? = null,
) {
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp)
                .then(if (onClick != null) Modifier.pressClick(onClick = onClick) else Modifier)
                .padding(horizontal = Space.l, vertical = Space.m),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (leading != null) { leading(); Spacer(Modifier.width(Space.m)) }
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = titleColor, maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Night.muted, maxLines = 2, overflow = TextOverflow.Ellipsis)
            }
            if (trailing != null) { Spacer(Modifier.width(Space.m)); trailing() }
        }
        if (divider) HorizontalDivider(Modifier.padding(start = if (leading != null) 68.dp else Space.l), thickness = 1.dp, color = Night.outline.copy(alpha = 0.5f))
    }
}

/** A round badge with one or two characters (字, 玩, 考…) in an area's pillar colour. */
@Composable
fun IconBadge(text: String, color: Color, size: Dp = 40.dp, filled: Boolean = false) {
    Box(
        Modifier.size(size).clip(CircleShape).background(if (filled) color else color.copy(alpha = if (Night.isLight) 0.14f else 0.18f)),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text, color = if (filled) (if (Night.isLight) Color.White else Night.ground2) else color,
            fontSize = (size.value * (when (text.length) { 1 -> 0.45f; 2 -> 0.32f; else -> 0.24f })).sp,
            style = MaterialTheme.typography.titleMedium, maxLines = 1,
        )
    }
}

/** Registry-backed overload so every feature uses its canonical glyph & pillar color. */
@Composable
fun IconBadge(glyph: Glyph, size: Dp = 40.dp, filled: Boolean = false, colorOverride: Color? = null) =
    IconBadge(glyph.ch, colorOverride ?: glyph.color, size, filled)

/** Pick one of a few, as a row of 48dp-target chips that scrolls sideways rather than wrapping. */
@Composable
fun SegmentedChips(options: List<Pair<String, Color>>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
        options.forEachIndexed { i, (label, color) ->
            val on = i == selected
            val bg by animateColorAsState(if (on) color.copy(alpha = if (Night.isLight) 0.16f else 0.24f) else Night.card.copy(alpha = 0.9f), label = "chip")
            val fg by animateColorAsState(if (on) color else Night.muted, label = "chipText")
            Text(
                label, style = MaterialTheme.typography.labelLarge, color = fg, maxLines = 1,
                modifier = Modifier.heightIn(min = 44.dp).pressClick { onSelect(i) }.clip(CircleShape).background(bg)
                    .border(1.dp, if (on) color.copy(alpha = 0.5f) else Night.outline.copy(alpha = 0.6f), CircleShape)
                    .padding(horizontal = Space.l, vertical = Space.m),
            )
        }
    }
}

/** A number with a label under it; [big] uses the display serif. */
@Composable
fun StatTile(value: String, label: String, color: Color, modifier: Modifier = Modifier, big: Boolean = false) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = if (big) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineSmall, color = color, maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelMedium, color = Night.muted, maxLines = 1)
    }
}

/** A compact filled action button for rows ("Go", "Study") with guaranteed 48dp interactive touch target. */
@Composable
fun GoChip(text: String, color: Color, onClick: () -> Unit) {
    Box(Modifier.minimumInteractiveComponentSize(), contentAlignment = Alignment.Center) {
        Text(
            text, style = MaterialTheme.typography.labelLarge, color = if (Night.isLight) Color.White else Night.ground2,
            modifier = Modifier.heightIn(min = 44.dp).pressClick(onClick = onClick).clip(CircleShape).background(color)
                .padding(horizontal = Space.l, vertical = Space.m),
        )
    }
}

@Composable
fun Gap(h: Dp = Space.m) = Spacer(Modifier.height(h))

// ---------------------------------------------------------------------------------------------
// Look settings: glass effects, calm motion, and theme ("dark" / "light" / "trip").
// ---------------------------------------------------------------------------------------------

/** On by default; Settings can turn it off for plain solid cards. */
val LocalGlass = compositionLocalOf { true }

/** Calm motion: no breathing glows, sparks, twinkling stars, or drifting lanterns. */
val LocalReduceMotion = compositionLocalOf { false }

/** The Look settings, so Settings can flip them and every screen follows at once. */
class Look(
    val glass: MutableState<Boolean>,
    val calm: MutableState<Boolean>,
    /** "dark" (Night-Sea default), "light" (Daylight), or "trip" (Daylight automatically during Trip Mode). */
    val theme: MutableState<String> = mutableStateOf("dark"),
)
val LocalLook = staticCompositionLocalOf<Look?> { null }

/** App-level Snackbar controller replacing raw Toast.makeText calls and powering 4s Undo. */
class AppFeedback(val host: SnackbarHostState, val scope: CoroutineScope) {
    fun show(message: String) {
        scope.launch {
            host.currentSnackbarData?.dismiss()
            host.showSnackbar(message = message, duration = SnackbarDuration.Short)
        }
    }

    fun showUndo(message: String, actionLabel: String = "Undo", onUndo: () -> Unit) {
        scope.launch {
            host.currentSnackbarData?.dismiss()
            val res = host.showSnackbar(message = message, actionLabel = actionLabel, duration = SnackbarDuration.Short)
            if (res == SnackbarResult.ActionPerformed) onUndo()
        }
    }
}
val LocalFeedback = staticCompositionLocalOf<AppFeedback?> { null }

/** A tiny tile of random light specks, made once and repeated: the "grain" of frosted glass. */
private val grain: ImageBitmap by lazy {
    val n = 96
    val rnd = java.util.Random(7)
    val px = IntArray(n * n) { if (rnd.nextFloat() < 0.5f) ((rnd.nextInt(10) + 4) shl 24) or 0xFFFFFF else 0 }
    android.graphics.Bitmap.createBitmap(px, n, n, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
}
private val grainBrush by lazy {
    ShaderBrush(ImageShader(grain, TileMode.Repeated, TileMode.Repeated))
}

/** Frosted glass for a card of this [shape]; [strong] for hero cards. Adapts cleanly in Daylight mode. */
@Composable
fun Modifier.frost(shape: Shape, strong: Boolean = false): Modifier {
    if (Night.isLight) {
        val fill = if (strong) Night.card else Night.cardHigh
        return clip(shape).background(fill).border(1.dp, Night.outline, shape)
    }
    if (!LocalGlass.current) return clip(shape).background(if (strong) Night.cardHigh else Night.card).border(1.dp, Color.White.copy(alpha = 0.08f), shape)
    val top = if (strong) 0.78f else 0.66f
    return clip(shape)
        .background(Brush.verticalGradient(listOf(Night.cardTop.copy(alpha = top), Night.cardBottom.copy(alpha = top - 0.12f))))
        .background(grainBrush)
        .border(1.dp, Brush.verticalGradient(listOf(Night.ink.copy(alpha = if (strong) 0.22f else 0.16f), Night.ink.copy(alpha = 0.04f))), shape)
        .drawWithContent {
            drawContent()
            val y = 1.dp.toPx()
            drawLine(
                Brush.horizontalGradient(listOf(Color.Transparent, Night.ink.copy(alpha = 0.22f), Color.Transparent)),
                Offset(size.width * 0.12f, y), Offset(size.width * 0.88f, y), strokeWidth = 1.dp.toPx(),
            )
        }
}

// ---------------------------------------------------------------------------------------------
// Page anatomy: every tab page starts with TabHeader (title, Search, Settings) and StatusStrip.
// ---------------------------------------------------------------------------------------------

class AppNav(val openSearch: () -> Unit, val openSettings: () -> Unit)
val LocalAppNav = staticCompositionLocalOf { AppNav({}, {}) }

/** One fact in a status line; tap to go where it's about. */
class Fact(val text: String, val color: Color = Night.ink, val onClick: (() -> Unit)? = null)

/** The terminal accent: one mono line of <=3 facts, each with a full 48dp touch height. */
@Composable
fun StatusStrip(facts: List<Fact>, modifier: Modifier = Modifier) {
    if (facts.isEmpty()) return
    Row(modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
        facts.take(3).forEachIndexed { i, f ->
            if (i > 0) Box(Modifier.padding(horizontal = Space.m).size(4.dp).clip(CircleShape).background(Night.muted.copy(alpha = 0.6f)))
            Box(
                Modifier.heightIn(min = 48.dp)
                    .then(if (f.onClick != null) Modifier.pressClick(haptic = false, onClick = f.onClick) else Modifier)
                    .padding(vertical = Space.m),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(f.text, style = MonoStyle, color = f.color, maxLines = 1)
            }
        }
    }
}

/** A fixed-height 48dp slot so a row of chips lines up evenly. */
@Composable
fun ChipSlot(content: @Composable () -> Unit) = Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) { content() }

/** A tab page's header: <=3 controls (title + Search + Settings), then the mono status strip. */
@Composable
fun TabHeader(title: String, zh: String, facts: List<Fact> = emptyList(), modifier: Modifier = Modifier, showSearch: Boolean = true) {
    val nav = LocalAppNav.current
    Column(modifier.fillMaxWidth().padding(top = Space.s)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.Bottom) {
                Text(title, style = MaterialTheme.typography.headlineLarge, color = Night.ink, maxLines = 1)
                Spacer(Modifier.width(Space.m))
                Text(zh, style = MaterialTheme.typography.titleMedium, color = Night.muted, maxLines = 1, modifier = Modifier.padding(bottom = Space.xs))
            }
            if (showSearch) IconButton(onClick = nav.openSearch) {
                Icon(Icons.Rounded.Search, "Search", tint = Night.ink.copy(alpha = 0.85f))
            }
            IconButton(onClick = nav.openSettings) {
                Icon(Icons.Rounded.Settings, "Settings", tint = Night.ink.copy(alpha = 0.85f))
            }
        }
        StatusStrip(facts)
    }
}

// ---------------------------------------------------------------------------------------------
// Buttons, sticky form footer, empty states, action rows.
// ---------------------------------------------------------------------------------------------

/** The one filled button on a screen: 52dp tall, tactile scale + haptic, max 320dp wide on Fold inner. */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = Night.sun, enabled: Boolean = true) {
    val haptic = rememberHaptic()
    Button(
        onClick = { haptic(HapticKind.Tap); onClick() },
        enabled = enabled,
        modifier = modifier.fillMaxWidth().widthIn(max = 320.dp).heightIn(min = 52.dp),
        shape = RoundedCornerShape(Radius.md),
        colors = ButtonDefaults.buttonColors(
            containerColor = color,
            contentColor = if (Night.isLight) Color.White else Night.ground2,
        ),
    ) { Text(text, style = MaterialTheme.typography.titleMedium, maxLines = 1) }
}

/** A quieter outlined button for the second choice (48dp min height). */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = Night.ink) {
    val haptic = rememberHaptic()
    OutlinedButton(
        onClick = { haptic(HapticKind.Tap); onClick() },
        modifier = modifier.heightIn(min = 48.dp),
        shape = RoundedCornerShape(Radius.md),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) { Text(text, style = MaterialTheme.typography.labelLarge, color = color, maxLines = 1) }
}

/** Sticky thumb-zone CTA bar for pushed form sub-screens (never buried behind the keyboard). */
@Composable
fun StickyFooterCta(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = Night.sun,
    secondary: (@Composable () -> Unit)? = null,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Night.sheet.copy(alpha = 0.96f),
        tonalElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().imePadding()) {
            HorizontalDivider(thickness = 1.dp, color = Night.outline.copy(alpha = 0.6f))
            Column(
                Modifier.fillMaxWidth().padding(horizontal = screenGutter(), vertical = Space.m),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Space.s),
            ) {
                PrimaryButton(text, onClick, enabled = enabled, color = color)
                secondary?.invoke()
            }
        }
    }
}

/** Nothing here yet: a badge, one friendly line, and one button. */
@Composable
fun EmptyState(badge: String, color: Color, line: String, button: String? = null, onClick: () -> Unit = {}, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(vertical = Space.x, horizontal = Space.s), horizontalAlignment = Alignment.CenterHorizontally) {
        IconBadge(badge, color, 52.dp)
        Spacer(Modifier.height(Space.m))
        Text(line, style = MaterialTheme.typography.bodyLarge, color = Night.ink, textAlign = TextAlign.Center)
        if (button != null) { Spacer(Modifier.height(Space.l)); SecondaryButton(button, onClick, color = color) }
    }
}

/** A row that does something (rather than opening a page): a labelled chip on the right. */
@Composable
fun ActionRow(title: String, action: String, color: Color, onAction: () -> Unit, modifier: Modifier = Modifier, subtitle: String? = null, badge: String? = null, divider: Boolean = true) {
    ListRow(
        title, modifier, subtitle = subtitle, divider = divider,
        leading = badge?.let { b -> { IconBadge(b, color) } },
        trailing = { GoChip(action, color, onAction) },
    )
}

/** Set while a focused session (review, a practice exam) is on screen: the tab bar steps aside. */
val LocalFocusMode = staticCompositionLocalOf<MutableState<Boolean>> { mutableStateOf(false) }

/** Call at the top of a focused session: hides the tab bar while it's shown. */
@Composable
fun FocusMode() {
    val f = LocalFocusMode.current
    DisposableEffect(Unit) { f.value = true; onDispose { f.value = false } }
}
