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
 * Luminous Twilight (Direction B): rich royal-cobalt & twilight-violet canvas crowned with
 * coral-apricot sunset light, translucent glass cards, marigold gold, electric mint & sakura pink.
 */
val NightSeaPalette = ThemePalette(
    isLight = false,
    groundTop = Color(0xFF2B3B96),
    ground1 = Color(0xFF202B72),
    ground2 = Color(0xFF1A2059),
    groundBottom = Color(0xFF151642),
    card = Color(0xFF28347A),
    cardHigh = Color(0xFF334294),
    cardTop = Color(0xFF3C4CA6),
    cardBottom = Color(0xFF273276),
    sheet = Color(0xFF1C2560),
    outline = Color(0xFF5D6EC4),
    muted = Color(0xFFC2CAEB),
    ink = Color(0xFFFDFBFF),
    tabBar = Color(0xE61D2763),
    sun = Color(0xFFFFD166),
    onSun = Color(0xFF1B1538),
    rose = Color(0xFFFF82B2),
    onRose = Color(0xFF2C0D22),
    jade = Color(0xFF3AE3BD),
    violet = Color(0xFFB8A6FF),
    coral = Color(0xFFFF7B89),
    pearl = Color(0xFFFAF0DF),
    mint = Color(0xFF58ECC2),
    lantern = Color(0xFFFF8468),
    ctaStart = Color(0xFFFF8468),
    ctaEnd = Color(0xFFFFC857),
    skyStart = Color(0xFFFF7B89),
    skyMid = Color(0xFFFFAE6D),
    skyEnd = Color(0xFF7D64E6),
)

/**
 * Sunlit Chengdu (Direction A): bright warm sunlit cream canvas, peach-to-sky horizon,
 * crisp white elevated cards, terracotta coral, emerald jade, marigold & royal indigo.
 */
val DaylightPalette = ThemePalette(
    isLight = true,
    groundTop = Color(0xFFFFC988),
    ground1 = Color(0xFFFAF5EE),
    ground2 = Color(0xFFFAF5EE),
    groundBottom = Color(0xFFF2E9DC),
    card = Color(0xFFFFFFFF),
    cardHigh = Color(0xFFFFFBF6),
    cardTop = Color(0xFFFFFFFF),
    cardBottom = Color(0xFFFFF9F2),
    sheet = Color(0xFFFFFFFF),
    outline = Color(0xFFE0D6C8),
    muted = Color(0xFF5B627A),
    ink = Color(0xFF1C2033),
    tabBar = Color(0xF5FFFFFF),
    sun = Color(0xFFD97D0C),
    onSun = Color(0xFFFFFFFF),
    rose = Color(0xFFE04877),
    onRose = Color(0xFFFFFFFF),
    jade = Color(0xFF0E967E),
    violet = Color(0xFF5856D6),
    coral = Color(0xFFE85D4A),
    pearl = Color(0xFF785E3B),
    mint = Color(0xFF16996A),
    lantern = Color(0xFFE85D4A),
    ctaStart = Color(0xFFE85D4A),
    ctaEnd = Color(0xFFF2913D),
    skyStart = Color(0xFFFF9E7D),
    skyMid = Color(0xFFFFC988),
    skyEnd = Color(0xFFA6D8F5),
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
    MaterialTheme(colorScheme = if (light) LightColors else DarkColors, typography = AppTypography, content = content)
}

/** Luminous Twilight sky canvas with warm sunset-violet ambient bloom and gentle starlight. */
@Composable
fun StarryBackdrop(modifier: Modifier = Modifier.fillMaxSize()) {
    val isLight = Night.isLight
    val reduceMotion = com.dudlatitat.nextchapter.ui.components.LocalReduceMotion.current
    val stars = remember {
        val r = Random(13)
        List(42) { floatArrayOf(r.nextFloat(), r.nextFloat() * 0.65f, 0.7f + r.nextFloat() * 1.3f, r.nextFloat() * 2f * PI.toFloat()) }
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
    val bloomRose = Night.rose
    val bloomViolet = Night.skyEnd
    val bloomGold = Night.skyMid
    Canvas(modifier.graphicsLayer()) {
        drawRect(ground)
        if (!isLight) {
            // Subtle luminous sunset-twilight ambient aura across top corners so the whole app feels rich & colorful
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(bloomRose.copy(alpha = 0.22f), bloomViolet.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.04f),
                    radius = size.width * 0.95f,
                ),
                radius = size.width * 0.95f,
                center = Offset(size.width * 0.85f, size.height * 0.04f),
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(bloomGold.copy(alpha = 0.13f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.10f),
                    radius = size.width * 0.75f,
                ),
                radius = size.width * 0.75f,
                center = Offset(size.width * 0.12f, size.height * 0.10f),
            )
            stars.forEach { (x, y, sizePx, phase) ->
                val a = if (reduceMotion) 0.55f else 0.35f + 0.45f * ((sin(t + phase) + 1f) / 2f)
                drawCircle(Color.White.copy(alpha = a), radius = sizePx * density, center = Offset(x * this.size.width, y * this.size.height))
            }
        } else {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(Night.skyStart.copy(alpha = 0.22f), Night.skyMid.copy(alpha = 0.12f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.02f),
                    radius = size.width * 0.95f,
                ),
                radius = size.width * 0.95f,
                center = Offset(size.width * 0.85f, size.height * 0.02f),
            )
        }
    }
}
