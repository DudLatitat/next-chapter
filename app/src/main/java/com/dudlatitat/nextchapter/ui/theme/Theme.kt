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

/** Strict 4-point spacing scale: 4 / 8 / 12 / 16 / 20 / 24 / 32dp. */
object Space {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val x = 20.dp
    val xl = 24.dp
    val xxl = 32.dp
    val card = 12.dp
    /** Bottom clearance for scrollable tab screens so content clears the floating dock. */
    val dockClear = 104.dp
}

/** Unified 5-step corner radius scale. */
object Radius {
    val xs = 4.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 20.dp
    val xl = 26.dp
}

/** Domain tokens for WeChat texting practice bubbles. */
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
    val ctaStart: Color,
    val ctaEnd: Color,
    val skyStart: Color,
    val skyMid: Color,
    val skyEnd: Color,
) {
    val ground: Brush get() = Brush.verticalGradient(0f to groundTop, 0.35f to ground1, 0.72f to ground2, 1f to groundBottom)
    val cardBrush: Brush get() = Brush.verticalGradient(listOf(cardTop, cardBottom))
    val ctaBrush: Brush get() = Brush.horizontalGradient(listOf(ctaStart, ctaEnd))
}

/**
 * Deep Ink (Night mode): true obsidian-ink editorial dark theme with solid matte sculpted cards
 * and jewel accents (zero flat v1 navy blue, zero starry fog).
 */
val NightSeaPalette = ThemePalette(
    isLight = false,
    groundTop = Color(0xFF0C0E16),
    ground1 = Color(0xFF0E111B),
    ground2 = Color(0xFF0E111B),
    groundBottom = Color(0xFF0A0C13),
    card = Color(0xFF171B2A),
    cardHigh = Color(0xFF21273C),
    cardTop = Color(0xFF1C2134),
    cardBottom = Color(0xFF161A28),
    sheet = Color(0xFF151928),
    outline = Color(0xFF2F3854),
    muted = Color(0xFFA0AACB),
    ink = Color(0xFFFAFBFD),
    tabBar = Color(0xF5151928),
    sun = Color(0xFFFFC847),
    onSun = Color(0xFF141322),
    rose = Color(0xFFFF6B9E),
    onRose = Color(0xFF240916),
    jade = Color(0xFF29E0B8),
    violet = Color(0xFF9D8AFF),
    coral = Color(0xFFFF6B5B),
    pearl = Color(0xFFF6ECDD),
    mint = Color(0xFF3BE8B0),
    lantern = Color(0xFFFF6B5B),
    ctaStart = Color(0xFFFF6B5B),
    ctaEnd = Color(0xFFFFB83D),
    skyStart = Color(0xFFE8523F),
    skyMid = Color(0xFFFF9654),
    skyEnd = Color(0xFF5D4CE0),
)

/**
 * Sunlit Editorial (Day mode): crisp warm gallery paper canvas, pure white sculpted cards
 * with clean shadows, and saturated jewel accents that let full-bleed color-blocked heroes pop.
 */
val DaylightPalette = ThemePalette(
    isLight = true,
    groundTop = Color(0xFFF7F3EC),
    ground1 = Color(0xFFF7F3EC),
    ground2 = Color(0xFFF4EFE6),
    groundBottom = Color(0xFFEEE7DC),
    card = Color(0xFFFFFFFF),
    cardHigh = Color(0xFFF1EBE0),
    cardTop = Color(0xFFFFFFFF),
    cardBottom = Color(0xFFFFFFFF),
    sheet = Color(0xFFFFFFFF),
    outline = Color(0xFFE3DACD),
    muted = Color(0xFF5A6278),
    ink = Color(0xFF151824),
    tabBar = Color(0xFAFFFFFF),
    sun = Color(0xFFE08510),
    onSun = Color(0xFFFFFFFF),
    rose = Color(0xFFDF3E73),
    onRose = Color(0xFFFFFFFF),
    jade = Color(0xFF0D9F82),
    violet = Color(0xFF5D4CE0),
    coral = Color(0xFFE8523F),
    pearl = Color(0xFF785E3B),
    mint = Color(0xFF0FA67E),
    lantern = Color(0xFFE8523F),
    ctaStart = Color(0xFFE8523F),
    ctaEnd = Color(0xFFF29B2E),
    skyStart = Color(0xFFE8523F),
    skyMid = Color(0xFFF59342),
    skyEnd = Color(0xFF5D4CE0),
)

/**
 * Single semantic color source of truth. Backed by Compose state so switching Twilight <-> Sunlit
 * recomposes every screen live.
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
    val pearl get() = active.pearl
    val mint get() = active.mint
    val lantern get() = active.lantern
    val ctaStart get() = active.ctaStart
    val ctaEnd get() = active.ctaEnd
    val skyStart get() = active.skyStart
    val skyMid get() = active.skyMid
    val skyEnd get() = active.skyEnd

    val ground get() = active.ground
    val cardBrush get() = active.cardBrush
    val ctaBrush get() = active.ctaBrush
}

val Nunito = FontFamily(
    Font(R.font.nunito_regular, FontWeight.Normal),
    Font(R.font.nunito_semibold, FontWeight.SemiBold),
    Font(R.font.nunito_semibold, FontWeight.Medium),
    Font(R.font.nunito_bold, FontWeight.Bold),
    Font(R.font.nunito_extrabold, FontWeight.ExtraBold),
)

val Mono = FontFamily(Font(R.font.jbmono_medium, FontWeight.Medium), Font(R.font.jbmono_medium, FontWeight.Normal))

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

private val AppTypography: Typography = Typography(
    displayLarge = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 46.sp, lineHeight = 52.sp, letterSpacing = (-0.8).sp, fontFeatureSettings = "tnum"),
    displayMedium = TextStyle(fontFamily = Fraunces, fontWeight = FontWeight.SemiBold, fontSize = 38.sp, lineHeight = 44.sp, letterSpacing = (-0.6).sp, fontFeatureSettings = "tnum"),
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
    surface = Color(0xFF1D2663),
    onSurface = NightSeaPalette.ink,
    surfaceVariant = Color(0xFF2F3C88),
    onSurfaceVariant = NightSeaPalette.muted,
    surfaceContainerLowest = Color(0xFF131740),
    surfaceContainerLow = Color(0xFF1B245C),
    surfaceContainer = NightSeaPalette.card,
    surfaceContainerHigh = NightSeaPalette.cardHigh,
    surfaceContainerHighest = Color(0xFF3A49A0),
    outline = Color(0xFF7D8CE0),
    outlineVariant = NightSeaPalette.outline,
    error = NightSeaPalette.coral,
)

private val LightColors = lightColorScheme(
    primary = DaylightPalette.coral,
    onPrimary = Color.White,
    secondary = DaylightPalette.rose,
    onSecondary = Color.White,
    tertiary = DaylightPalette.jade,
    background = DaylightPalette.ground2,
    onBackground = DaylightPalette.ink,
    surface = DaylightPalette.card,
    onSurface = DaylightPalette.ink,
    surfaceVariant = Color(0xFFF2E9DC),
    onSurfaceVariant = DaylightPalette.muted,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAF5EE),
    surfaceContainer = DaylightPalette.card,
    surfaceContainerHigh = Color(0xFFF5EDE2),
    surfaceContainerHighest = Color(0xFFEBE0D1),
    outline = Color(0xFF9A8E7E),
    outlineVariant = DaylightPalette.outline,
    error = DaylightPalette.coral,
)

@Composable
fun NextChapterTheme(light: Boolean = false, content: @Composable () -> Unit) {
    Night.active = if (light) DaylightPalette else NightSeaPalette
    val view = androidx.compose.ui.platform.LocalView.current
    androidx.compose.runtime.SideEffect {
        val window = (view.context as? android.app.Activity)?.window ?: return@SideEffect
        val ctrl = androidx.core.view.WindowCompat.getInsetsController(window, view)
        // Top heroes are bold color-blocked with crisp white text; navigation bar follows canvas light/dark.
        ctrl.isAppearanceLightStatusBars = false
        ctrl.isAppearanceLightNavigationBars = light
    }
    MaterialTheme(colorScheme = if (light) LightColors else DarkColors, typography = AppTypography, content = content)
}

/** Clean editorial canvas (Sunlit cream by day, Deep Ink by night — stars now live exclusively in Phrase Sky). */
@Composable
fun StarryBackdrop(modifier: Modifier = Modifier.fillMaxSize()) {
    val ground = Night.ground
    Canvas(modifier.graphicsLayer()) {
        drawRect(ground)
    }
}
