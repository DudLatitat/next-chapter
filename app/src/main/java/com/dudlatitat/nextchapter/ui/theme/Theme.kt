package com.dudlatitat.nextchapter.ui.theme

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.R
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/** Strict 4-point spacing scale (DESIGN.target.md): 4 / 8 / 12 / 16 / 20 / 24 / 32dp. */
object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val x = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val card = 12.dp
}

/** Unified 5-step corner radius scale (DESIGN.target.md). */
object Radius {
    val xs = 4.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 24.dp
}

/** Domain tokens for WeChat texting practice bubbles (no raw hex literals in screens). */
object WeChat {
    val bubble = Color(0xFF95EC69)
    val onBubble = Color(0xFF111111)
    val onBubbleMuted = Color(0xFF2D4F1E)
}

@Immutable
data class ThemePalette(
    val isLight: Boolean,
    val groundTop: Color,
    val ground1: Color,
    val ground2: Color,
    val groundBottom: Color,
    val card: Color,
    val cardHigh: Color,
    val cardTop: Color,
    val cardBottom: Color,
    val sheet: Color,
    val outline: Color,
    val muted: Color,
    val ink: Color,
    val tabBar: Color,
    val sun: Color,
    val onSun: Color,
    val rose: Color,
    val onRose: Color,
    val jade: Color,
    val violet: Color,
    val coral: Color,
    val pearl: Color,
    val mint: Color,
    val lantern: Color,
) {
    val ground: Brush get() = Brush.verticalGradient(0f to groundTop, 0.25f to ground1, 0.6f to ground2, 1f to groundBottom)
    val cardBrush: Brush get() = Brush.verticalGradient(listOf(cardTop, cardBottom))
}

val NightSeaPalette = ThemePalette(
    isLight = false,
    groundTop = Color(0xFF2A3E78),
    ground1 = Color(0xFF17214A),
    ground2 = Color(0xFF0E1532),
    groundBottom = Color(0xFF0B1129),
    card = Color(0xFF18214A),
    cardHigh = Color(0xFF1D2752),
    cardTop = Color(0xFF243063),
    cardBottom = Color(0xFF1A2350),
    sheet = Color(0xFF141D42),
    outline = Color(0xFF2E3866),
    muted = Color(0xFFA9B1D6),
    ink = Color(0xFFEEF1FF),
    tabBar = Color(0xEB090D20),
    sun = Color(0xFFFFCF7A),
    onSun = Color(0xFF1C1404),
    rose = Color(0xFFFF8FB1),
    onRose = Color(0xFF2E0B17),
    jade = Color(0xFF4FB3A9),
    violet = Color(0xFF8E94F2),
    coral = Color(0xFFFF6B6B),
    pearl = Color(0xFFE8E3D3),
    mint = Color(0xFF9BE3C0),
    lantern = Color(0xFFFF8A5B),
)

/** High-contrast Daylight palette (WCAG AA >= 4.5:1) for outdoor travel / Trip Mode or user choice. */
val DaylightPalette = ThemePalette(
    isLight = true,
    groundTop = Color(0xFFE3ECFA),
    ground1 = Color(0xFFF1F5FC),
    ground2 = Color(0xFFF6F7FB),
    groundBottom = Color(0xFFEDF1F8),
    card = Color(0xFFFFFFFF),
    cardHigh = Color(0xFFF8FAFE),
    cardTop = Color(0xFFFFFFFF),
    cardBottom = Color(0xFFF4F6FC),
    sheet = Color(0xFFFFFFFF),
    outline = Color(0xFFD0D6E8),
    muted = Color(0xFF4F5878),
    ink = Color(0xFF141A33),
    tabBar = Color(0xF5FFFFFF),
    sun = Color(0xFF9A6700),
    onSun = Color(0xFFFFFFFF),
    rose = Color(0xFFB8325B),
    onRose = Color(0xFFFFFFFF),
    jade = Color(0xFF1B7A70),
    violet = Color(0xFF4E54B5),
    coral = Color(0xFFC43434),
    pearl = Color(0xFF6B5F42),
    mint = Color(0xFF1E7B54),
    lantern = Color(0xFFC95125),
)

/**
 * Single semantic color source of truth. Backed by Compose state so switching Night-Sea <-> Daylight
 * recomposes every screen immediately with zero broken references.
 */
object Night {
    var active by mutableStateOf(NightSeaPalette)

    val isLight get() = active.isLight
    val groundTop get() = active.groundTop
    val ground1 get() = active.ground1
    val ground2 get() = active.ground2
    val groundBottom get() = active.groundBottom
    val card get() = active.card
    val cardHigh get() = active.cardHigh
    val cardTop get() = active.cardTop
    val cardBottom get() = active.cardBottom
    val sheet get() = active.sheet
    val outline get() = active.outline
    val muted get() = active.muted
    val ink get() = active.ink
    val tabBar get() = active.tabBar

    val sun get() = active.sun
    val onSun get() = active.onSun
    val rose get() = active.rose
    val onRose get() = active.onRose
    val jade get() = active.jade
    val violet get() = active.violet
    val coral get() = active.coral
    /** Faith (prayer, Sunday). */
    val pearl get() = active.pearl
    /** Health (body, routine nights). */
    val mint get() = active.mint
    /** Celebratory lantern glow. */
    val lantern get() = active.lantern

    val ground get() = active.ground
    val cardBrush get() = active.cardBrush
}

val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_semibold, FontWeight.Medium),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
)

/** JetBrains Mono (OFL, subset): numbers, times, money and the status line only. */
val Mono = FontFamily(Font(R.font.jbmono_medium, FontWeight.Medium), Font(R.font.jbmono_medium, FontWeight.Normal))

/** Mono text for readouts (status line, timers, counts): tabular digits, a touch of tracking. */
val MonoStyle = TextStyle(
    fontFamily = Mono,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
    lineHeight = 16.sp,
    letterSpacing = 0.25.sp,
    fontFeatureSettings = "tnum",
)

val Fraunces = FontFamily(
    Font(R.font.fraunces_light, FontWeight.Light),
    Font(R.font.fraunces_light, FontWeight.Normal),
    Font(R.font.fraunces_medium, FontWeight.Medium),
    Font(R.font.fraunces_semibold, FontWeight.SemiBold),
    Font(R.font.fraunces_semibold, FontWeight.Bold),
    Font(R.font.fraunces_italic, FontWeight.Normal, FontStyle.Italic),
)

/** Disciplined 5-role typography with global tabular numerals (DESIGN.target.md). */
private val AppTypography: Typography = Typography(
    displayLarge = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 44.sp, lineHeight = 50.sp, letterSpacing = (-0.8).sp, fontFeatureSettings = "tnum"),
    displayMedium = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 36.sp, lineHeight = 42.sp, letterSpacing = (-0.6).sp, fontFeatureSettings = "tnum"),
    displaySmall = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.5).sp, fontFeatureSettings = "tnum"),
    headlineLarge = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = (-0.5).sp, fontFeatureSettings = "tnum"),
    headlineMedium = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 26.sp, lineHeight = 32.sp, letterSpacing = (-0.3).sp, fontFeatureSettings = "tnum"),
    headlineSmall = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = (-0.2).sp, fontFeatureSettings = "tnum"),
    titleLarge = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 26.sp, fontFeatureSettings = "tnum"),
    titleMedium = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 17.sp, lineHeight = 22.sp, fontFeatureSettings = "tnum"),
    titleSmall = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Bold, fontSize = 15.sp, lineHeight = 20.sp, fontFeatureSettings = "tnum"),
    bodyLarge = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 23.sp, fontFeatureSettings = "tnum"),
    bodyMedium = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 21.sp, fontFeatureSettings = "tnum"),
    bodySmall = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp, fontFeatureSettings = "tnum"),
    labelLarge = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 19.sp, fontFeatureSettings = "tnum"),
    labelMedium = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 17.sp, fontFeatureSettings = "tnum"),
    labelSmall = TextStyle(fontFamily = Nunito, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp, fontFeatureSettings = "tnum"),
)

private val DarkColors = darkColorScheme(
    primary = NightSeaPalette.sun,
    onPrimary = NightSeaPalette.onSun,
    secondary = NightSeaPalette.rose,
    onSecondary = NightSeaPalette.onRose,
    tertiary = NightSeaPalette.jade,
    background = NightSeaPalette.ground2,
    onBackground = NightSeaPalette.ink,
    surface = Color(0xFF131B40),
    onSurface = NightSeaPalette.ink,
    surfaceVariant = Color(0xFF263160),
    onSurfaceVariant = NightSeaPalette.muted,
    surfaceContainerLowest = Color(0xFF0A0F26),
    surfaceContainerLow = Color(0xFF151D44),
    surfaceContainer = NightSeaPalette.card,
    surfaceContainerHigh = NightSeaPalette.cardHigh,
    surfaceContainerHighest = Color(0xFF263160),
    outline = Color(0xFF6E77A3),
    outlineVariant = NightSeaPalette.outline,
    error = NightSeaPalette.coral,
)

private val LightColors = lightColorScheme(
    primary = DaylightPalette.sun,
    onPrimary = DaylightPalette.onSun,
    secondary = DaylightPalette.rose,
    onSecondary = DaylightPalette.onRose,
    tertiary = DaylightPalette.jade,
    background = DaylightPalette.ground2,
    onBackground = DaylightPalette.ink,
    surface = DaylightPalette.card,
    onSurface = DaylightPalette.ink,
    surfaceVariant = Color(0xFFE6EBF5),
    onSurfaceVariant = DaylightPalette.muted,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF6F8FC),
    surfaceContainer = DaylightPalette.card,
    surfaceContainerHigh = Color(0xFFECEFF7),
    surfaceContainerHighest = Color(0xFFE1E6F2),
    outline = Color(0xFF8C95B2),
    outlineVariant = DaylightPalette.outline,
    error = DaylightPalette.coral,
)

@Composable
fun NextChapterTheme(light: Boolean = false, content: @Composable () -> Unit) {
    Night.active = if (light) DaylightPalette else NightSeaPalette
    MaterialTheme(colorScheme = if (light) LightColors else DarkColors, typography = AppTypography, content = content)
}

/** The night ground with slowly twinkling stars (pauses cleanly under Calm Motion or Daylight mode). */
@Composable
fun StarryBackdrop(modifier: Modifier = Modifier.fillMaxSize()) {
    val isLight = Night.isLight
    val reduceMotion = com.dudlatitat.nextchapter.ui.components.LocalReduceMotion.current
    val stars = remember {
        val r = Random(13)
        List(36) { floatArrayOf(r.nextFloat(), r.nextFloat() * 0.7f, 0.6f + r.nextFloat() * 1.2f, r.nextFloat() * 2f * PI.toFloat()) }
    }
    var t by remember { androidx.compose.runtime.mutableFloatStateOf(0f) }
    androidx.compose.runtime.LaunchedEffect(isLight, reduceMotion) {
        if (isLight || reduceMotion) return@LaunchedEffect
        val start = System.nanoTime()
        while (true) {
            kotlinx.coroutines.delay(100)
            androidx.compose.runtime.withFrameMillis { }
            t = (((System.nanoTime() - start) / 1e9 / 9.0) % 1.0 * 2 * PI).toFloat()
        }
    }
    val ground = Night.ground
    Canvas(modifier.graphicsLayer()) {
        drawRect(ground)
        if (!isLight) {
            stars.forEach { (x, y, size, phase) ->
                val a = if (reduceMotion) 0.55f else 0.35f + 0.45f * ((sin(t + phase) + 1f) / 2f)
                drawCircle(Color.White.copy(alpha = a), radius = size * density, center = Offset(x * this.size.width, y * this.size.height))
            }
        }
    }
}
