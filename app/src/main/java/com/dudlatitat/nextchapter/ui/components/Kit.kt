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
import androidx.compose.foundation.layout.statusBarsPadding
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
 * Luminous Twilight & Sunlit Chengdu Design Kit:
 * Translucent jewel glass, color-washed Bento tiles, sunset coral-to-gold gradient pill CTAs,
 * frosted circular chrome buttons, and 48dp interactive targets.
 */

/** The signature hero card: luminous multi-stop diagonal color wash + glowing accent hairline. */
@Composable
fun HeroCard(modifier: Modifier = Modifier, accent: Color = Night.coral, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(Radius.xl)
    val wash = if (Night.isLight) {
        Brush.linearGradient(listOf(accent.copy(alpha = 0.14f), Night.sun.copy(alpha = 0.08f), Color.White))
    } else {
        Brush.linearGradient(listOf(accent.copy(alpha = 0.30f), Night.sun.copy(alpha = 0.14f), Color.White.copy(alpha = 0.09f)))
    }
    Column(
        modifier.fillMaxWidth().clip(shape)
            .background(if (Night.isLight) Color.White else Night.card.copy(alpha = 0.52f))
            .background(wash)
            .border(1.2.dp, accent.copy(alpha = if (Night.isLight) 0.28f else 0.44f), shape)
            .padding(Space.x),
        content = content,
    )
}

/** A vibrant color-washed Bento tile (for decks, Move hubs, Life metrics, Quick Launchers). */
@Composable
fun ColorTile(
    color: Color,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(Radius.lg)
    val bg = if (Night.isLight) {
        Brush.linearGradient(listOf(color.copy(alpha = 0.14f), color.copy(alpha = 0.05f), Color.White))
    } else {
        Brush.linearGradient(listOf(color.copy(alpha = 0.26f), color.copy(alpha = 0.10f), Color.White.copy(alpha = 0.07f)))
    }
    Column(
        modifier
            .clip(shape)
            .background(if (Night.isLight) Color.White else Night.card.copy(alpha = 0.55f))
            .background(bg)
            .border(1.dp, color.copy(alpha = if (Night.isLight) 0.28f else 0.38f), shape)
            .then(if (onClick != null) Modifier.pressClick(onClick = onClick) else Modifier)
            .padding(Space.l),
        content = content,
    )
}

/** Multi-stop luminous gradient progress bar. */
@Composable
fun GradientProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    colors: List<Color> = listOf(Night.coral, Night.sun, Night.jade),
    height: Dp = 8.dp,
) {
    val p = progress.coerceIn(0f, 1f)
    Box(
        modifier.fillMaxWidth().height(height).clip(CircleShape)
            .background(if (Night.isLight) Night.outline.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.14f)),
    ) {
        if (p > 0f) {
            Box(
                Modifier.fillMaxWidth(p).height(height).clip(CircleShape)
                    .background(Brush.horizontalGradient(colors)),
            )
        }
    }
}

/** Rows that belong together, in one luminous glass card with subtle dividers. */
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
        if (divider) HorizontalDivider(
            Modifier.padding(start = if (leading != null) 68.dp else Space.l),
            thickness = 1.dp,
            color = if (Night.isLight) Night.outline.copy(alpha = 0.55f) else Color.White.copy(alpha = 0.12f),
        )
    }
}

/** A round jewel badge with one or two characters in its pillar colour. */
@Composable
fun IconBadge(text: String, color: Color, size: Dp = 40.dp, filled: Boolean = false) {
    Box(
        Modifier.size(size).clip(CircleShape)
            .background(if (filled) color else color.copy(alpha = if (Night.isLight) 0.16f else 0.24f))
            .border(1.dp, color.copy(alpha = if (filled) 0f else 0.42f), CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text,
            color = if (filled) (if (Night.isLight) Color.White else Night.onSun) else color,
            fontSize = (size.value * (when (text.length) { 1 -> 0.45f; 2 -> 0.32f; else -> 0.24f })).sp,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
        )
    }
}

@Composable
fun IconBadge(glyph: Glyph, size: Dp = 40.dp, filled: Boolean = false, colorOverride: Color? = null) =
    IconBadge(glyph.ch, colorOverride ?: glyph.color, size, filled)

/** Segmented colorful chips: selected chip lights up solid, unselected chips show tinted hint. */
@Composable
fun SegmentedChips(options: List<Pair<String, Color>>, selected: Int, onSelect: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
        options.forEachIndexed { i, (label, color) ->
            val on = i == selected
            val bg by animateColorAsState(
                if (on) color else color.copy(alpha = if (Night.isLight) 0.12f else 0.18f),
                label = "chip",
            )
            val fg by animateColorAsState(
                if (on) (if (Night.isLight) Color.White else Night.onSun) else color,
                label = "chipText",
            )
            Text(
                label, style = MaterialTheme.typography.labelLarge, color = fg, maxLines = 1,
                modifier = Modifier.heightIn(min = 44.dp).pressClick { onSelect(i) }.clip(CircleShape).background(bg)
                    .border(1.dp, if (on) Color.Transparent else color.copy(alpha = 0.34f), CircleShape)
                    .padding(horizontal = Space.l, vertical = Space.m),
            )
        }
    }
}

@Composable
fun StatTile(value: String, label: String, color: Color, modifier: Modifier = Modifier, big: Boolean = false) {
    Column(modifier, horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = if (big) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineSmall, color = color, maxLines = 1)
        Text(label, style = MaterialTheme.typography.labelMedium, color = Night.muted, maxLines = 1)
    }
}

/** A compact pill action button for rows ("Go", "Study") with 48dp touch area. */
@Composable
fun GoChip(text: String, color: Color, onClick: () -> Unit) {
    Box(Modifier.minimumInteractiveComponentSize(), contentAlignment = Alignment.Center) {
        Text(
            text, style = MaterialTheme.typography.labelLarge, color = if (Night.isLight) Color.White else Night.onSun,
            modifier = Modifier.heightIn(min = 44.dp).pressClick(onClick = onClick).clip(CircleShape).background(color)
                .padding(horizontal = Space.l, vertical = Space.m),
        )
    }
}

@Composable
fun Gap(h: Dp = Space.m) = Spacer(Modifier.height(h))

// ---------------------------------------------------------------------------------------------
// Look settings & AppFeedback
// ---------------------------------------------------------------------------------------------

val LocalGlass = compositionLocalOf { true }
val LocalReduceMotion = compositionLocalOf { false }

class Look(
    val glass: MutableState<Boolean>,
    val calm: MutableState<Boolean>,
    val theme: MutableState<String> = mutableStateOf("dark"),
)
val LocalLook = staticCompositionLocalOf<Look?> { null }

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

private val grain: ImageBitmap by lazy {
    val n = 96
    val rnd = java.util.Random(7)
    val px = IntArray(n * n) { if (rnd.nextFloat() < 0.5f) ((rnd.nextInt(9) + 3) shl 24) or 0xFFFFFF else 0 }
    android.graphics.Bitmap.createBitmap(px, n, n, android.graphics.Bitmap.Config.ARGB_8888).asImageBitmap()
}
private val grainBrush by lazy { ShaderBrush(ImageShader(grain, TileMode.Repeated, TileMode.Repeated)) }

/** Crisp sculpted surface: pure elevated white card in Sunlit Editorial; solid matte ink card in Deep Ink. */
@Composable
fun Modifier.frost(shape: Shape, strong: Boolean = false): Modifier {
    if (Night.isLight) {
        val fill = if (strong) Color.White else Night.card
        return clip(shape)
            .background(fill)
            .border(1.dp, Night.outline.copy(alpha = 0.85f), shape)
    }
    val fill = if (strong) Night.cardHigh else Night.card
    return clip(shape)
        .background(fill)
        .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.12f), Color.White.copy(alpha = 0.03f))), shape)
}

/**
 * Full-bleed color-blocked hero stage that flows edge-to-edge behind the transparent status bar
 * (y = 0) with rounded bottom corners, bold color conviction, and automatic status-bar clearance.
 */
@Composable
fun FullBleedHero(
    colors: List<Color>,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
    Column(
        modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(colors))
            .statusBarsPadding()
            .padding(horizontal = screenGutter(), vertical = Space.l),
        content = content,
    )
}

// ---------------------------------------------------------------------------------------------
// Page anatomy: luminous TabHeader with frosted circular chrome buttons & StatusStrip
// ---------------------------------------------------------------------------------------------

class AppNav(val openSearch: () -> Unit, val openSettings: () -> Unit)
val LocalAppNav = staticCompositionLocalOf { AppNav({}, {}) }

class Fact(val text: String, val color: Color = Night.ink, val onClick: (() -> Unit)? = null)

@Composable
fun StatusStrip(facts: List<Fact>, modifier: Modifier = Modifier) {
    if (facts.isEmpty()) return
    Row(modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), verticalAlignment = Alignment.CenterVertically) {
        facts.take(3).forEachIndexed { i, f ->
            if (i > 0) Box(Modifier.padding(horizontal = Space.m).size(4.dp).clip(CircleShape).background(Night.ink.copy(alpha = 0.4f)))
            Box(
                Modifier.heightIn(min = 44.dp)
                    .then(if (f.onClick != null) Modifier.pressClick(haptic = false, onClick = f.onClick) else Modifier)
                    .padding(vertical = Space.s),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(f.text, style = MonoStyle, color = f.color, maxLines = 1)
            }
        }
    }
}

@Composable
fun ChipSlot(content: @Composable () -> Unit) = Box(Modifier.heightIn(min = 48.dp), contentAlignment = Alignment.Center) { content() }

/** Frosted circular 44dp icon button for top headers (works on both color-blocked heroes and cards). */
@Composable
fun HeaderCircleButton(onClick: () -> Unit, onColor: Boolean = false, content: @Composable () -> Unit) {
    Box(
        Modifier.size(44.dp).clip(CircleShape)
            .background(
                when {
                    onColor -> Color.White.copy(alpha = 0.20f)
                    Night.isLight -> Color.White
                    else -> Night.cardHigh
                },
            )
            .border(
                1.dp,
                when {
                    onColor -> Color.White.copy(alpha = 0.34f)
                    Night.isLight -> Night.outline
                    else -> Night.outline
                },
                CircleShape,
            )
            .pressClick(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

/** Luminous tab header with soft tinted top gradient, Fraunces title, frosted circle actions & mono status strip. */
@Composable
fun TabHeader(
    title: String,
    zh: String,
    facts: List<Fact> = emptyList(),
    modifier: Modifier = Modifier,
    showSearch: Boolean = true,
    accent: Color = Night.coral,
) {
    val nav = LocalAppNav.current
    val shape = RoundedCornerShape(Radius.xl)
    Column(
        modifier.fillMaxWidth().clip(shape)
            .background(
                Brush.linearGradient(
                    if (Night.isLight) listOf(accent.copy(alpha = 0.22f), Night.skyMid.copy(alpha = 0.24f), Color.White.copy(alpha = 0.65f))
                    else listOf(accent.copy(alpha = 0.34f), Night.skyEnd.copy(alpha = 0.24f), Color.White.copy(alpha = 0.06f)),
                ),
            )
            .border(1.dp, if (Night.isLight) accent.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.18f), shape)
            .padding(horizontal = Space.x, vertical = Space.l),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Row(Modifier.weight(1f), verticalAlignment = Alignment.Bottom) {
                Text(title, style = MaterialTheme.typography.headlineLarge, color = Night.ink, maxLines = 1)
                Spacer(Modifier.width(Space.m))
                Text(zh, style = MaterialTheme.typography.titleMedium, color = accent, maxLines = 1, modifier = Modifier.padding(bottom = Space.xs))
            }
            if (showSearch) {
                HeaderCircleButton(nav.openSearch) {
                    Icon(Icons.Rounded.Search, "Search", tint = Night.ink)
                }
                Spacer(Modifier.width(Space.s))
            }
            HeaderCircleButton(nav.openSettings) {
                Icon(Icons.Rounded.Settings, "Settings", tint = Night.ink)
            }
        }
        if (facts.isNotEmpty()) {
            Spacer(Modifier.height(Space.xs))
            StatusStrip(facts)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Buttons, sticky footer, empty states, action rows
// ---------------------------------------------------------------------------------------------

/** Signature sunset coral-to-gold gradient pill button (52dp height, full pill). */
@Composable
fun PrimaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = Night.sun, enabled: Boolean = true) {
    val haptic = rememberHaptic()
    val useGradient = color == Night.sun || color == Night.coral
    val bgBrush = if (useGradient) Night.ctaBrush else Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.82f)))
    val fg = if (Night.isLight) Color.White else Night.onSun
    Box(
        modifier
            .fillMaxWidth()
            .widthIn(max = 320.dp)
            .heightIn(min = 52.dp)
            .clip(CircleShape)
            .background(if (enabled) bgBrush else Brush.horizontalGradient(listOf(Night.muted.copy(alpha = 0.3f), Night.muted.copy(alpha = 0.3f))))
            .then(if (enabled) Modifier.pressClick { haptic(HapticKind.Tap); onClick() } else Modifier)
            .padding(horizontal = Space.x, vertical = Space.m),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, color = if (enabled) fg else Night.muted, maxLines = 1)
    }
}

/** Outlined secondary pill button (48dp min height). */
@Composable
fun SecondaryButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, color: Color = Night.ink) {
    val haptic = rememberHaptic()
    OutlinedButton(
        onClick = { haptic(HapticKind.Tap); onClick() },
        modifier = modifier.heightIn(min = 48.dp),
        shape = CircleShape,
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
    ) { Text(text, style = MaterialTheme.typography.labelLarge, color = color, maxLines = 1) }
}

/** Sticky thumb-zone CTA bar for pushed form sub-screens. */
@Composable
fun StickyFooterCta(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    color: Color = Night.sun,
    secondary: (@Composable () -> Unit)? = null,
) {
    HideDock()
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Night.sheet.copy(alpha = 0.96f),
        tonalElevation = 0.dp,
    ) {
        Column(Modifier.fillMaxWidth().navigationBarsPadding().imePadding()) {
            HorizontalDivider(thickness = 1.dp, color = Night.outline.copy(alpha = 0.5f))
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

@Composable
fun EmptyState(badge: String, color: Color, line: String, button: String? = null, onClick: () -> Unit = {}, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(vertical = Space.x, horizontal = Space.s), horizontalAlignment = Alignment.CenterHorizontally) {
        IconBadge(badge, color, 52.dp)
        Spacer(Modifier.height(Space.m))
        Text(line, style = MaterialTheme.typography.bodyLarge, color = Night.ink, textAlign = TextAlign.Center)
        if (button != null) { Spacer(Modifier.height(Space.l)); SecondaryButton(button, onClick, color = color) }
    }
}

@Composable
fun ActionRow(title: String, action: String, color: Color, onAction: () -> Unit, modifier: Modifier = Modifier, subtitle: String? = null, badge: String? = null, divider: Boolean = true) {
    ListRow(
        title, modifier, subtitle = subtitle, divider = divider,
        leading = badge?.let { b -> { IconBadge(b, color) } },
        trailing = { GoChip(action, color, onAction) },
    )
}

val LocalFocusMode = staticCompositionLocalOf<MutableState<Boolean>> { mutableStateOf(false) }

@Composable
fun FocusMode() {
    val f = LocalFocusMode.current
    DisposableEffect(Unit) { f.value = true; onDispose { f.value = false } }
}

val LocalHideDock = staticCompositionLocalOf<MutableState<Int>> { mutableStateOf(0) }

/** Temporarily hides the floating bottom capsule dock on phone while a pushed sub-screen or sticky footer is visible. */
@Composable
fun HideDock() {
    val depth = LocalHideDock.current
    DisposableEffect(Unit) {
        depth.value += 1
        onDispose { depth.value = (depth.value - 1).coerceAtLeast(0) }
    }
}
