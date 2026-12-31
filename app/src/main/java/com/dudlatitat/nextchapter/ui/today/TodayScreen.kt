package com.dudlatitat.nextchapter.ui.today

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.APlus
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.DayPlan
import com.dudlatitat.nextchapter.data.HerSky
import com.dudlatitat.nextchapter.data.Life
import com.dudlatitat.nextchapter.data.NowPlan
import com.dudlatitat.nextchapter.data.Occasions
import com.dudlatitat.nextchapter.data.Pillars
import com.dudlatitat.nextchapter.data.Places
import com.dudlatitat.nextchapter.data.Prayers
import com.dudlatitat.nextchapter.data.QuietBreak
import com.dudlatitat.nextchapter.data.Road
import com.dudlatitat.nextchapter.data.Routine
import com.dudlatitat.nextchapter.data.RoutineDay
import com.dudlatitat.nextchapter.data.Srs
import com.dudlatitat.nextchapter.data.Stats
import com.dudlatitat.nextchapter.data.TonightLine
import com.dudlatitat.nextchapter.data.TripPrep
import com.dudlatitat.nextchapter.data.daysUntil
import com.dudlatitat.nextchapter.data.nextTripDate
import com.dudlatitat.nextchapter.data.today
import com.dudlatitat.nextchapter.ui.components.ChipSlot
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.Glyph
import com.dudlatitat.nextchapter.ui.components.HanziText
import com.dudlatitat.nextchapter.ui.components.HeaderCircleButton
import com.dudlatitat.nextchapter.ui.components.IconBadge
import com.dudlatitat.nextchapter.ui.components.ListGroup
import com.dudlatitat.nextchapter.ui.components.ListRow
import com.dudlatitat.nextchapter.ui.components.LocalAppNav
import com.dudlatitat.nextchapter.ui.components.Pill
import com.dudlatitat.nextchapter.ui.components.PinyinText
import com.dudlatitat.nextchapter.ui.components.RoadCard
import com.dudlatitat.nextchapter.ui.components.TwoPanes
import com.dudlatitat.nextchapter.ui.components.isWide
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.components.readable
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.life.clockLabel
import com.dudlatitat.nextchapter.ui.life.comingUpSummary
import com.dudlatitat.nextchapter.ui.progress.recapSummary
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Radius
import com.dudlatitat.nextchapter.ui.theme.Space
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val clockFmt = DateTimeFormatter.ofPattern("h:mm a", Locale.US)
private val dateFmt = DateTimeFormatter.ofPattern("EEE · MMM d", Locale.US)

/**
 * Today (Luminous Twilight / Sunlit Chengdu):
 * Full-bleed live Chengdu sky dome with horizon arc, one luminous Right-Now hero,
 * Today's Three quest card, and the interactive 6-pillar jewel bar.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodayScreen(
    state: AppState,
    vm: MainViewModel,
    onStudy: () -> Unit,
    onOpenMove: () -> Unit,
    onSettings: () -> Unit,
    onRedo: () -> Unit,
    onPhrasebook: () -> Unit = {},
    onOpenLife: () -> Unit = {},
    onAPlus: () -> Unit = {},
    onTool: (String) -> Unit = {},
    onLifePage: (String) -> Unit = {},
    onOpenChinese: () -> Unit = {},
) {
    val minute = rememberMinute()
    LaunchedEffect(minute) {
        if (today() !in state.wakeDays && Life.earlyStart(LocalTime.now(), state.wakeMinutes)) vm.markEarlyStart()
    }
    val part = Life.partOf(LocalTime.now())
    var prayerOpen by remember { mutableStateOf(false) }
    var jobOpen by remember { mutableStateOf(false) }
    var bodyOpen by remember { mutableStateOf(false) }

    val startJob: (RoutineDay) -> Unit = { job ->
        jobOpen = false
        when (job.kind) {
            "aplus" -> onLifePage("test")
            "aplus-review" -> onAPlus()
            else -> {
                if (state.timerStart == null) vm.startTimer(if (job.kind == "chinese") "Chinese" else "Other")
                onLifePage("timer")
            }
        }
    }

    val wide = isWide()
    val nowMin = LocalTime.now().let { it.hour * 60 + it.minute }
    val kind = remember(state, minute) { NowPlan.of(state) }
    val calm = kind == NowPlan.Kind.CALL
    val quiet = kind == NowPlan.Kind.WIND_DOWN
    val openSearch = LocalAppNav.current.openSearch

    val top: @Composable () -> Unit = {
        ChengduSkyDome(
            state = state,
            vm = vm,
            minute = minute,
            onSettings = onSettings,
            onOpenMove = onOpenMove,
            onOpenLife = onOpenLife,
            onTrip = onStudy,
            onSearch = openSearch,
        )
        if (state.tripModeOn()) TripModeCard(state, vm, onPhrasebook)
        if (!calm) ExamDayCard(state, vm, onWarmUp = onAPlus)
        NowHero(
            kind, state, vm, startJob,
            onPray = { prayerOpen = true },
            onReview = { if (Srs.queue(state).isEmpty()) onRedo() else onStudy() },
            onDrive = { onTool("drive") },
            onAPlus = onAPlus,
        )
        if (!calm && NowPlan.afterCall(nowMin)) {
            ListGroup {
                ListRow(
                    "Heard a word on the call?",
                    subtitle = "Look it up and save in one tap",
                    divider = false,
                    leading = { IconBadge(Glyph.HEARD_WORD) },
                    onClick = openSearch,
                )
            }
        } else if (!calm && QuietBreak.workMode(state, today(), nowMin)) {
            QuietBreak.line(state)?.let { line ->
                ListGroup {
                    ListRow(
                        "Quiet break",
                        subtitle = line,
                        divider = false,
                        leading = { IconBadge(Glyph.QUIET_BREAK) },
                        onClick = { onTool("quiet") },
                    )
                }
            }
        }
        if (!calm) TodayThree(
            state, calm = calm, quiet = quiet,
            onItem = { item ->
                when (item.kind) {
                    DayPlan.Kind.REVIEW -> if (Srs.queue(state).isEmpty()) onRedo() else onStudy()
                    DayPlan.Kind.PLAY -> item.tool?.let(onTool)
                    DayPlan.Kind.LIFE -> if (item.tool == "aplus") onAPlus() else jobOpen = true
                }
            },
            onPrayer = { prayerOpen = true },
            onChar = { onTool("chars") },
        )
    }

    val rest: @Composable () -> Unit = {
        if (!calm) {
            PillarStrip(state) { id ->
                when (id) {
                    Pillars.Id.TALK -> onOpenChinese()
                    Pillars.Id.CAREER -> onOpenLife()
                    Pillars.Id.MONEY, Pillars.Id.US -> onOpenMove()
                    Pillars.Id.HEALTH -> bodyOpen = true
                    Pillars.Id.FAITH -> prayerOpen = true
                }
            }
            if (Road.marks(state).isNotEmpty()) GlassCard(onClick = onOpenMove) {
                RoadCard(state)
            }
        }
        if (!calm && TonightLine.showing(state.tonight, today(), nowMin)) state.tonight?.let { t ->
            GlassCard(highlight = true, onClick = { vm.speaker.say(t.hanzi) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Say this to ${state.herName.trim().ifEmpty { "her" }} tonight", style = MaterialTheme.typography.labelMedium, color = Night.rose)
                        Spacer(Modifier.height(Space.s))
                        HanziText(t.hanzi, 24f, align = null)
                        PinyinText(t.pinyin, style = MaterialTheme.typography.bodyMedium)
                        Text(t.english, style = MaterialTheme.typography.bodySmall, color = Night.muted)
                    }
                    Icon(Icons.Rounded.PlayArrow, "Listen", tint = Night.sun)
                }
            }
        }
        val sundayAfternoon = LocalDate.now().dayOfWeek == DayOfWeek.SUNDAY && part != Life.Part.MORNING && !calm
        if (sundayAfternoon) SundayReview(state, vm, onOpenRoutine = { onLifePage("routine") })

        val monday = LocalDate.now().dayOfWeek == DayOfWeek.MONDAY && state.studyDays.isNotEmpty()
        val coming = comingUpSummary(state)
        val occasions = remember(minute / 1440) { Occasions.upcoming(LocalDate.now(), Occasions.Table) }
        if (!calm && occasions.isNotEmpty()) ListGroup {
            occasions.take(2).forEachIndexed { i, u ->
                ListRow(
                    u.occasion.name + if (u.daysAway == 0L) " · today" else " in ${u.daysAway} ${if (u.daysAway == 1L) "day" else "days"}",
                    subtitle = "${u.occasion.greeting} · ${u.occasion.pinyin} · ${u.occasion.english}",
                    divider = i < minOf(occasions.size, 2) - 1,
                    leading = { IconBadge(u.occasion.zh.take(1), Night.rose) },
                    trailing = { Icon(Icons.Rounded.PlayArrow, "Listen", tint = Night.sun) },
                    onClick = { vm.speaker.say(u.occasion.greeting) },
                )
            }
        }
        if (!calm && (coming != null || monday)) ListGroup {
            if (coming != null) ListRow(
                "Coming up", subtitle = coming, divider = monday,
                leading = { IconBadge(Glyph.COMING_UP) }, onClick = onOpenLife,
            )
            if (monday) ListRow(
                "Last week", subtitle = recapSummary(state, lastWeek = true), divider = false,
                leading = { IconBadge(Glyph.LAST_WEEK) }, onClick = { onLifePage("routine") },
            )
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .readable(if (wide) 1100.dp else 720.dp)
            .padding(horizontal = screenGutter())
            .padding(top = Space.m, bottom = if (wide) Space.xl else Space.dockClear),
        verticalArrangement = Arrangement.spacedBy(Space.card),
    ) {
        if (wide) TwoPanes(top, rest, leftWeight = 1.1f) else { top(); rest() }
    }

    if (prayerOpen) {
        ModalBottomSheet(
            onDismissRequest = { prayerOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Night.sheet,
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 22.dp).padding(bottom = 32.dp)) {
                Text("Prayer · 祈祷", style = MaterialTheme.typography.labelMedium, color = Night.pearl)
                Spacer(Modifier.height(Space.s))
                PrayerBlock(vm, Prayers.forDay(today()))
                Spacer(Modifier.height(Space.l))
                AmenButton(state, vm)
                TextButton(onClick = { prayerOpen = false; onTool("prayer") }) {
                    Text("Learn it by heart ›", color = Night.sun)
                }
            }
        }
    }
    if (bodyOpen) {
        ModalBottomSheet(
            onDismissRequest = { bodyOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Night.sheet,
        ) { BodySheet(state, vm) }
    }
    if (jobOpen) {
        ModalBottomSheet(
            onDismissRequest = { jobOpen = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = Night.sheet,
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = 22.dp).padding(bottom = 32.dp)) {
                TonightJob(state, vm, startJob, bare = true)
                val tomorrow = today() + 1
                val off = Routine.dayOff(state.daysOff, tomorrow)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = { if (off == null) vm.setDayOff(tomorrow, 6) else vm.removeDayOff(tomorrow) }) {
                        Text(if (off == null) "Tomorrow off 🏖" else "Tomorrow's off · undo", color = Night.jade)
                    }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = { jobOpen = false; onLifePage("routine") }) { Text("The whole week →", color = Night.sun) }
                }
            }
        }
    }
}

/**
 * Full-bleed atmospheric Chengdu Live Sky Dome:
 * Luminous sunset/twilight sky gradient (live Chengdu color), dual clocks,
 * drawn sun/moon horizon arc, and floating trip/streak pills.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ChengduSkyDome(
    state: AppState,
    vm: MainViewModel,
    @Suppress("UNUSED_PARAMETER") minute: Long,
    onSettings: () -> Unit,
    onOpenMove: () -> Unit,
    onOpenLife: () -> Unit,
    onTrip: () -> Unit,
    onSearch: () -> Unit,
) {
    val now = ZonedDateTime.now()
    val her = Life.herTime(now)
    val herMin = her.hour * 60 + her.minute
    val nowMin = now.hour * 60 + now.minute
    val day = today()
    val streak = remember(state, day) { Stats.streak(state, day) }
    val trip = daysUntil(state.nextTripDate())
    val aplusDays = daysUntil(APlus.examDate(state))
    val skyPhase = HerSky.phase(herMin)
    val liveSkyColor by animateColorAsState(Color(HerSky.color(herMin)), tween(1200), label = "liveSky")
    val shape = RoundedCornerShape(Radius.xl)
    val headerTitle = state.myName.trim().let { if (it.isNotEmpty()) "Today · $it" else "Today" }
    val herName = state.herName.trim().ifEmpty { "Chengdu" }

    val domeBrush = if (Night.isLight) {
        Brush.linearGradient(listOf(Night.skyStart, Night.skyMid, Night.skyEnd.copy(alpha = 0.85f)))
    } else {
        Brush.linearGradient(
            listOf(
                Night.skyStart.copy(alpha = 0.62f),
                Night.skyMid.copy(alpha = 0.42f),
                liveSkyColor.copy(alpha = 0.72f),
                Night.skyEnd.copy(alpha = 0.35f),
            ),
        )
    }

    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(if (Night.isLight) Color.White else Night.groundTop)
            .background(domeBrush)
            .border(1.dp, if (Night.isLight) Color.White.copy(alpha = 0.65f) else Color.White.copy(alpha = 0.24f), shape)
            .padding(horizontal = Space.x, vertical = Space.l),
    ) {
        // Top date + Title + Frosted circle buttons
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    LocalDate.now().format(dateFmt).uppercase(Locale.US),
                    style = MonoStyle.copy(fontSize = 11.sp, letterSpacing = 1.2.sp),
                    color = Night.ink.copy(alpha = 0.75f),
                )
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(headerTitle, style = MaterialTheme.typography.headlineLarge, color = Night.ink, maxLines = 1)
                    Spacer(Modifier.width(Space.s))
                    Text("今天", style = MaterialTheme.typography.titleMedium, color = Night.ink.copy(alpha = 0.72f), modifier = Modifier.padding(bottom = Space.xs))
                }
            }
            HeaderCircleButton(onSearch) { Icon(Icons.Rounded.Search, "Search", tint = Night.ink) }
            Spacer(Modifier.width(Space.s))
            HeaderCircleButton(onSettings) { Icon(Icons.Rounded.Settings, "Settings", tint = Night.ink) }
        }

        Spacer(Modifier.height(Space.m))

        // Live Dual-Clock + Trip/Streak readout
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Bottom) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.size(8.dp).clip(CircleShape).background(if (Night.isLight) Night.coral else Night.sun))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        "$herName · ${NowPlan.herPart(now)} ${skyPhase.emoji}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Night.ink.copy(alpha = 0.9f),
                        maxLines = 1,
                    )
                }
                Text(
                    her.format(clockFmt),
                    style = MonoStyle.copy(fontSize = 36.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold),
                    color = Night.ink,
                    maxLines = 1,
                )
                Text(
                    "Here ${now.format(clockFmt)}" + Life.herDayWord(now).let { if (it.isBlank() || it == "today") "" else " · her $it" },
                    style = MaterialTheme.typography.bodySmall,
                    color = Night.ink.copy(alpha = 0.74f),
                    maxLines = 1,
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                if (trip != null && trip >= 0) {
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(if (Night.isLight) Color.White.copy(alpha = 0.72f) else Color.White.copy(alpha = 0.20f))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .pressClick(onClick = onOpenMove)
                            .padding(horizontal = Space.m, vertical = 6.dp),
                    ) {
                        Text("✈ ${trip}d trip", style = MonoStyle.copy(fontWeight = FontWeight.Bold), color = Night.ink)
                    }
                }
                if (streak > 0) {
                    Text(
                        "🔥 ${streak}d streak",
                        style = MonoStyle.copy(fontWeight = FontWeight.Bold, fontSize = 12.5.sp),
                        color = if (Night.isLight) Night.ink else Night.sun,
                    )
                }
            }
        }

        Spacer(Modifier.height(Space.m))

        // Drawn Horizon Sun/Moon Arc tracking Chengdu's day
        val arcProgress = (herMin / 1440f).coerceIn(0.04f, 0.96f)
        val arcColor = if (Night.isLight) Night.ink.copy(alpha = 0.22f) else Color.White.copy(alpha = 0.42f)
        val orbColor = if (Night.isLight) Color.White else Night.sun
        Canvas(Modifier.fillMaxWidth().height(26.dp)) {
            val w = size.width
            val h = size.height
            val startX = 12f
            val endX = w - 12f
            val path = Path().apply {
                moveTo(startX, h - 4f)
                quadraticTo(w * 0.5f, -6f, endX, h - 4f)
            }
            drawPath(path, arcColor, style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
            // Point on quadratic Bezier B(t) = (1-t)^2 P0 + 2(1-t)t P1 + t^2 P2
            val t = arcProgress
            val inv = 1f - t
            val cx = inv * inv * startX + 2f * inv * t * (w * 0.5f) + t * t * endX
            val cy = inv * inv * (h - 4f) + 2f * inv * t * (-6f) + t * t * (h - 4f)
            drawCircle(orbColor.copy(alpha = 0.32f), radius = 10.dp.toPx(), center = Offset(cx, cy))
            drawCircle(orbColor, radius = 4.5.dp.toPx(), center = Offset(cx, cy))
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(NowPlan.callLine(nowMin), style = MonoStyle, color = Night.ink.copy(alpha = 0.85f))
            if (aplusDays != null && aplusDays >= 0) {
                Text(
                    "A+ · ${aplusDays}d",
                    style = MonoStyle.copy(fontWeight = FontWeight.Bold),
                    color = if (Night.isLight) Night.violet else Night.ink,
                    modifier = Modifier.pressClick(onClick = onOpenLife),
                )
            }
        }

        // Contextual live pills only when applicable
        val atWork = Places.atWork(state, day, nowMin)
        if (TripPrep.open(state, day) || atWork) {
            FlowRow(
                Modifier.padding(top = Space.s),
                horizontalArrangement = Arrangement.spacedBy(Space.s),
                verticalArrangement = Arrangement.spacedBy(0.dp),
            ) {
                if (TripPrep.open(state, day)) {
                    val said = TripPrep.saidToday(state, day)
                    ChipSlot {
                        Pill(
                            if (said >= TripPrep.GOAL) "✈ trip phrases ✓" else if (said == 0) "✈ ${TripPrep.GOAL} trip phrases" else "✈ trip $said/${TripPrep.GOAL}",
                            Night.rose,
                            onClick = onTrip,
                        )
                    }
                }
                if (atWork) {
                    ChipSlot { Pill("Work till ~${clockLabel(Places.workEnd(state.arrivals, day) ?: nowMin)}", Night.violet) }
                    if (nowMin >= (Places.workStart(state.arrivals, day) ?: nowMin) + Places.MIN_AT_WORK) {
                        ChipSlot { Pill("I'm home", Night.sun, onClick = { vm.arrivedHomeNow() }) }
                    }
                }
            }
        }
    }
}

@Composable
fun rememberMinute(): Long {
    var m by remember { mutableLongStateOf(System.currentTimeMillis() / 60_000) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(60_000 - System.currentTimeMillis() % 60_000 + 50)
            m = System.currentTimeMillis() / 60_000
        }
    }
    androidx.lifecycle.compose.LifecycleResumeEffect(Unit) { m = System.currentTimeMillis() / 60_000; onPauseOrDispose { } }
    return m
}
