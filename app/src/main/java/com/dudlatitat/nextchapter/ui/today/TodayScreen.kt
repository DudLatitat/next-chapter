package com.dudlatitat.nextchapter.ui.today

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.graphicsLayer
import com.dudlatitat.nextchapter.ui.components.FullBleedHero
import kotlin.math.absoluteValue
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Body
import com.dudlatitat.nextchapter.data.CheckIn
import com.dudlatitat.nextchapter.data.DayPlan
import com.dudlatitat.nextchapter.data.HerSky
import com.dudlatitat.nextchapter.data.Life
import com.dudlatitat.nextchapter.data.NowPlan
import com.dudlatitat.nextchapter.data.Occasions
import com.dudlatitat.nextchapter.data.Places
import com.dudlatitat.nextchapter.data.Prayers
import com.dudlatitat.nextchapter.data.QuietBreak
import com.dudlatitat.nextchapter.data.Routine
import com.dudlatitat.nextchapter.data.RoutineDay
import com.dudlatitat.nextchapter.data.Stats
import com.dudlatitat.nextchapter.data.TonightLine
import com.dudlatitat.nextchapter.data.TripPrep
import com.dudlatitat.nextchapter.data.daysUntil
import com.dudlatitat.nextchapter.data.money
import com.dudlatitat.nextchapter.data.nextTripDate
import com.dudlatitat.nextchapter.data.phraseOfTheDay
import com.dudlatitat.nextchapter.data.today
import com.dudlatitat.nextchapter.ui.components.ChipSlot
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.Glyph
import com.dudlatitat.nextchapter.ui.components.HapticKind
import com.dudlatitat.nextchapter.ui.components.HeaderCircleButton
import com.dudlatitat.nextchapter.ui.components.IconBadge
import com.dudlatitat.nextchapter.ui.components.ListGroup
import com.dudlatitat.nextchapter.ui.components.ListRow
import com.dudlatitat.nextchapter.ui.components.LocalAppNav
import com.dudlatitat.nextchapter.ui.components.LocalFeedback
import com.dudlatitat.nextchapter.ui.components.Pill
import com.dudlatitat.nextchapter.ui.components.TwoPanes
import com.dudlatitat.nextchapter.ui.components.isWide
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.components.readable
import com.dudlatitat.nextchapter.ui.components.rememberHaptic
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.life.clockLabel
import com.dudlatitat.nextchapter.ui.life.comingUpSummary
import com.dudlatitat.nextchapter.ui.progress.recapSummary
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Radius
import com.dudlatitat.nextchapter.ui.theme.Space
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

private val clockFmt = DateTimeFormatter.ofPattern("h:mm a", Locale.US)
private val dateFmt = DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.US)

/**
 * Now (Next Chapter 2.0 Rival Mission Stage):
 * Interactive Two-Skies time-travel horizon card, center-stage swipeable quest deck,
 * Flighty-style mini boarding pass stub, inline live fuel + 7-day habit strip, and editorial duo.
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
    val openSearch = LocalAppNav.current.openSearch
    val day = today()
    val feedback = LocalFeedback.current
    val haptic = rememberHaptic()

    val heroStage: @Composable () -> Unit = {
        val greeting = when (part) {
            Life.Part.MORNING -> "Good morning"
            Life.Part.PLAN, Life.Part.CALL -> "Good evening"
            else -> "Good afternoon"
        } + state.myName.trim().let { if (it.isNotEmpty()) ", $it" else "" }

        TwoSkiesFullBleedHero(
            greeting = greeting,
            state = state,
            vm = vm,
            minute = minute,
            onSearch = openSearch,
            onSettings = onSettings,
            onTrip = { onTool("deck:trip") },
        )
    }

    val leftPane: @Composable () -> Unit = {
        if (state.tripModeOn()) TripModeCard(state, vm, onPhrasebook)
        if (!calm) ExamDayCard(state, vm, onWarmUp = onAPlus)

        // Center-Stage Peeking Swipeable Mission Deck (or Calm Call-Time Card)
        if (calm) {
            CallTimeStageCard(
                herName = state.herName.trim().ifEmpty { "her" },
                onQuickSave = { onTool("add") },
            )
        } else {
            SwipeableQuestDeck(
                state = state,
                day = day,
                onStudy = onStudy,
                onAPlus = onAPlus,
                onTool = onTool,
                onOpenJob = { jobOpen = true },
            )
        }

        // Contextual Quiet Break at work
        if (!calm && QuietBreak.workMode(state, day, nowMin)) {
            val quietCards = remember(state, day) { QuietBreak.pick(state, day) }
            if (quietCards.isNotEmpty()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(Radius.lg))
                        .background(Night.violet.copy(alpha = 0.18f))
                        .border(1.dp, Night.violet.copy(alpha = 0.42f), RoundedCornerShape(Radius.lg))
                        .pressClick { onTool("quiet") }
                        .padding(horizontal = Space.l, vertical = Space.m),
                ) {
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Quiet break at work", style = MaterialTheme.typography.titleSmall, color = Night.ink)
                            Text("${quietCards.size} silent phrases · no mic needed", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                        }
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = Night.violet)
                    }
                }
            }
        }
    }

    val rightPane: @Composable () -> Unit = {
        // 4. Flighty-Style Mini Boarding Pass Ticket Stub
        MiniTicketStub(state = state, onClick = onOpenMove)

        // 5. Inline Fuel (+250 cal) + 7-Day Routine Bar
        InlineFuelAndWeekCard(
            state = state,
            day = day,
            onQuickAddCal = {
                haptic(HapticKind.Success)
                vm.addCalories(250)
                feedback?.showUndo("+250 cal logged") { vm.undoCalories() }
            },
            onOpenBody = { bodyOpen = true },
            onOpenRoutine = { jobOpen = true },
        )

        // 6. 2-Column Editorial Duo: Say Tonight + Daily Prayer
        val tonight = state.tonight?.takeIf { TonightLine.showing(it, day, nowMin) }
        val potd = remember(state.cards, day) { state.phraseOfTheDay(day) }
        val sayHanzi = tonight?.hanzi ?: potd?.hanzi ?: "我今天很想你"
        val sayEn = tonight?.english ?: potd?.english ?: "Tap to listen"
        val prayedToday = day in state.prayedDays
        val prayer = remember(day) { Prayers.forDay(day) }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            // Say tonight card
            val roseShape = RoundedCornerShape(Radius.xl)
            Column(
                Modifier
                    .weight(1f)
                    .clip(roseShape)
                    .background(Brush.linearGradient(listOf(Night.rose.copy(alpha = 0.24f), Night.rose.copy(alpha = 0.08f))))
                    .border(1.dp, Night.rose.copy(alpha = 0.36f), roseShape)
                    .pressClick {
                        haptic(HapticKind.Tap)
                        vm.speaker.say(sayHanzi)
                    }
                    .padding(Space.l),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text(if (tonight != null) "Say tonight" else "Daily phrase", style = MaterialTheme.typography.labelMedium, color = Night.rose)
                    Icon(Icons.Rounded.PlayArrow, "Play phrase", tint = Night.rose, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.height(Space.xs))
                Text(sayHanzi, style = MaterialTheme.typography.titleLarge, color = Night.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(sayEn, style = MaterialTheme.typography.bodySmall, color = Night.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }

            // Daily prayer card
            val violetShape = RoundedCornerShape(Radius.xl)
            Column(
                Modifier
                    .weight(1f)
                    .clip(violetShape)
                    .background(Brush.linearGradient(listOf(Night.violet.copy(alpha = 0.24f), Night.violet.copy(alpha = 0.08f))))
                    .border(1.dp, Night.violet.copy(alpha = 0.36f), violetShape)
                    .pressClick { prayerOpen = true }
                    .padding(Space.l),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Daily prayer", style = MaterialTheme.typography.labelMedium, color = Night.violet)
                    if (prayedToday) Icon(Icons.Rounded.Check, "Done", tint = Night.jade, modifier = Modifier.size(18.dp))
                }
                Spacer(Modifier.height(Space.xs))
                Text(
                    if (prayedToday) "Prayed ✓" else prayer.title,
                    style = MaterialTheme.typography.titleLarge,
                    color = if (prayedToday) Night.jade else Night.ink,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text("EN + 中文 · 1 min", style = MaterialTheme.typography.bodySmall, color = Night.muted, maxLines = 1)
            }
        }

        // Contextual Sunday Review / Occasions / Deadlines only when active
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
            .padding(bottom = if (wide) Space.xl else Space.dockClear),
        verticalArrangement = Arrangement.spacedBy(Space.l),
    ) {
        heroStage()
        Column(
            Modifier
                .fillMaxWidth()
                .readable(if (wide) 1100.dp else 720.dp)
                .padding(horizontal = screenGutter()),
            verticalArrangement = Arrangement.spacedBy(Space.card),
        ) {
            if (wide) TwoPanes(leftPane, rightPane, leftWeight = 1.12f) else { leftPane(); rightPane() }
        }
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
 * Full-Bleed Color-Blocked Two-Skies Live Horizon Stage (bleeds seamlessly behind status bar at y = 0):
 * Shows Greeting, Search/Settings circles, Chengdu live clock, horizon sun/moon arc,
 * and interactive 24-hour Time-Travel Scrubber.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TwoSkiesFullBleedHero(
    greeting: String,
    state: AppState,
    vm: MainViewModel,
    @Suppress("UNUSED_PARAMETER") minute: Long,
    onSearch: () -> Unit,
    onSettings: () -> Unit,
    onTrip: () -> Unit,
) {
    var scrubOpen by remember { mutableStateOf(false) }
    var offsetHours by remember { mutableFloatStateOf(0f) }

    val shiftMins = (offsetHours * 60f).roundToInt().toLong()
    val baseNow = ZonedDateTime.now().plusMinutes(shiftMins)
    val her = Life.herTime(baseNow)
    val herMin = her.hour * 60 + her.minute
    val nowMin = baseNow.hour * 60 + baseNow.minute
    val day = today()
    val streak = remember(state, day) { Stats.streak(state, day) }
    val skyPhase = HerSky.phase(herMin)
    val liveSkyColor by animateColorAsState(Color(HerSky.color(herMin)), tween(600), label = "liveSky")
    val herName = state.herName.trim().ifEmpty { "Chengdu" }

    val heroColors = listOf(
        Color(0xFFE8523F),
        Color(0xFFD94A76),
        Color(0xFF4C3FB8),
    )

    FullBleedHero(colors = heroColors) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(LocalDate.now().format(dateFmt), style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.80f))
                Text(greeting, style = MaterialTheme.typography.headlineMedium, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            HeaderCircleButton(onSearch, onColor = true) { Icon(Icons.Rounded.Search, "Search", tint = Color.White) }
            Spacer(Modifier.width(Space.s))
            HeaderCircleButton(onSettings, onColor = true) { Icon(Icons.Rounded.Settings, "Settings", tint = Color.White) }
        }

        Spacer(Modifier.height(Space.l))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                Text(
                    "$herName · ${NowPlan.herPart(baseNow)} ${skyPhase.emoji}",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.90f),
                )
                Text(
                    her.format(clockFmt),
                    style = MonoStyle.copy(fontSize = 40.sp, lineHeight = 44.sp, fontWeight = FontWeight.Black),
                    color = Color.White,
                    maxLines = 1,
                )
                Text(
                    (if (shiftMins == 0L) "Here " else "Preview here ") + baseNow.format(clockFmt) +
                        Life.herDayWord(baseNow).let { if (it.isBlank() || it == "today") "" else " · her $it" },
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.80f),
                    maxLines = 1,
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                if (streak > 0) {
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.22f))
                            .border(1.dp, Color.White.copy(alpha = 0.35f), CircleShape)
                            .padding(horizontal = Space.m, vertical = 5.dp),
                    ) {
                        Text("🔥 ${streak}d streak", style = MonoStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = Color.White)
                    }
                }
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(if (scrubOpen) Color(0xFFFFD166) else Color.Black.copy(alpha = 0.24f))
                        .pressClick {
                            if (scrubOpen) {
                                scrubOpen = false
                                offsetHours = 0f
                            } else {
                                scrubOpen = true
                            }
                        }
                        .padding(horizontal = Space.m, vertical = 6.dp),
                ) {
                    Text(
                        if (scrubOpen) "Reset now" else "Time travel",
                        style = MonoStyle.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold),
                        color = if (scrubOpen) Color(0xFF141322) else Color.White,
                    )
                }
            }
        }

        Spacer(Modifier.height(Space.s))

        // Horizon Sun/Moon Arc
        val arcProgress = (herMin / 1440f).coerceIn(0.04f, 0.96f)
        Canvas(Modifier.fillMaxWidth().height(26.dp)) {
            val w = size.width
            val h = size.height
            val startX = 12f
            val endX = w - 12f
            val path = Path().apply {
                moveTo(startX, h - 4f)
                quadraticTo(w * 0.5f, -6f, endX, h - 4f)
            }
            drawPath(path, Color.White.copy(alpha = 0.42f), style = Stroke(width = 2.2.dp.toPx(), cap = StrokeCap.Round))
            val t = arcProgress
            val inv = 1f - t
            val cx = inv * inv * startX + 2f * inv * t * (w * 0.5f) + t * t * endX
            val cy = inv * inv * (h - 4f) + 2f * inv * t * (-6f) + t * t * (h - 4f)
            drawCircle(Color(0xFFFFD166).copy(alpha = 0.36f), radius = 10.dp.toPx(), center = Offset(cx, cy))
            drawCircle(Color(0xFFFFD166), radius = 4.5.dp.toPx(), center = Offset(cx, cy))
            drawCircle(liveSkyColor.copy(alpha = 0.2f), radius = 1.dp.toPx(), center = Offset(cx, cy))
        }

        Text(
            if (shiftMins == 0L) NowPlan.callLine(nowMin)
            else "Scrubbing ${if (shiftMins > 0) "+" else ""}${offsetHours.roundToInt()}h · tap Reset now to return",
            style = MonoStyle.copy(fontSize = 11.5.sp),
            color = Color.White.copy(alpha = 0.88f),
        )

        AnimatedVisibility(visible = scrubOpen) {
            Column(Modifier.padding(top = Space.xs)) {
                Slider(
                    value = offsetHours,
                    onValueChange = { offsetHours = (it * 2f).roundToInt() / 2f },
                    valueRange = -12f..12f,
                    colors = SliderDefaults.colors(
                        thumbColor = Color(0xFFFFD166),
                        activeTrackColor = Color(0xFFFFD166),
                        inactiveTrackColor = Color.White.copy(alpha = 0.30f),
                    ),
                )
            }
        }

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
                            Color(0xFFFFD166),
                            onClick = onTrip,
                        )
                    }
                }
                if (atWork) {
                    ChipSlot { Pill("Work till ~${clockLabel(Places.workEnd(state.arrivals, day) ?: nowMin)}", Color.White) }
                    if (nowMin >= (Places.workStart(state.arrivals, day) ?: nowMin) + Places.MIN_AT_WORK) {
                        ChipSlot { Pill("I'm home", Color(0xFFFFD166), onClick = { vm.arrivedHomeNow() }) }
                    }
                }
            }
        }
    }
}

/** Center-stage calm card during the sacred 7-8 PM call window. */
@Composable
private fun CallTimeStageCard(herName: String, onQuickSave: () -> Unit) {
    val shape = RoundedCornerShape(28.dp)
    Column(
        Modifier
            .fillMaxWidth()
            .clip(shape)
            .background(Brush.linearGradient(listOf(Color(0xFF9C4BE8), Color(0xFFE8568C))))
            .padding(Space.xl),
    ) {
        Text("Call window open · 7–8 PM", style = MonoStyle.copy(fontSize = 11.5.sp), color = Color.White.copy(alpha = 0.85f))
        Spacer(Modifier.height(Space.xs))
        Text("Enjoy $herName", style = MaterialTheme.typography.headlineMedium, color = Color.White)
        Spacer(Modifier.height(Space.xs))
        Text(
            "Everything else can wait until after your call. If she says a new phrase you want to remember, save it in one tap.",
            style = MaterialTheme.typography.bodyMedium,
            color = Color.White.copy(alpha = 0.88f),
        )
        Spacer(Modifier.height(Space.l))
        Box(
            Modifier
                .clip(CircleShape)
                .background(Color.White)
                .pressClick(onClick = onQuickSave)
                .padding(horizontal = Space.x, vertical = Space.m),
        ) {
            Text("Save a phrase from call", style = MaterialTheme.typography.labelLarge, color = Color(0xFF141530))
        }
    }
}

private data class QuestSlide(
    val kicker: String,
    val meta: String,
    val title: String,
    val subtitle: String,
    val cta: String,
    val progress: Float,
    val done: Boolean,
    val colors: List<Color>,
    val onAction: () -> Unit,
)

/** Swipeable Horizontal Quest Deck: one bold full-color mission card at a time. */
@Composable
private fun SwipeableQuestDeck(
    state: AppState,
    day: Long,
    onStudy: () -> Unit,
    onAPlus: () -> Unit,
    onTool: (String) -> Unit,
    onOpenJob: () -> Unit,
) {
    val plan = remember(state, day) { DayPlan.today(state, day) }
    val scope = rememberCoroutineScope()

    val slides = buildList {
        plan.items.forEachIndexed { idx, item ->
            val grad = when (item.kind) {
                DayPlan.Kind.REVIEW -> listOf(Color(0xFFFF786C), Color(0xFFFFAE5E), Color(0xFF8D5CF6))
                DayPlan.Kind.PLAY -> listOf(Color(0xFF16B89A), Color(0xFF287CD4))
                DayPlan.Kind.LIFE -> listOf(Color(0xFF7B5CFA), Color(0xFFD9538F))
            }
            val cta = when {
                item.done -> "Do more"
                item.kind == DayPlan.Kind.REVIEW -> "Start session"
                item.kind == DayPlan.Kind.PLAY -> "Open"
                item.tool == "aplus" -> "Study A+"
                else -> "Check in"
            }
            add(
                QuestSlide(
                    kicker = "Quest ${idx + 1} of ${plan.items.size}",
                    meta = if (item.done) "Complete ✓" else item.ring,
                    title = item.title,
                    subtitle = item.detail,
                    cta = cta,
                    progress = item.progress,
                    done = item.done,
                    colors = grad,
                    onAction = {
                        when (item.kind) {
                            DayPlan.Kind.REVIEW -> onStudy()
                            DayPlan.Kind.PLAY -> item.tool?.let(onTool) ?: onStudy()
                            DayPlan.Kind.LIFE -> if (item.tool == "aplus") onAPlus() else onOpenJob()
                        }
                    },
                ),
            )
        }
        // Signature 4th card: 60-Second Blitz!
        add(
            QuestSlide(
                kicker = "Quick Sprint",
                meta = if (state.blitzBest > 0) "Best ${state.blitzBest} pts" else "60 seconds",
                title = "60-Second Chinese Blitz",
                subtitle = "Rapid-fire Xiaoxiao audio + ×4 combo multiplier",
                cta = "Start Blitz ⚡",
                progress = if (state.played["blitz"] == day) 1f else 0f,
                done = state.played["blitz"] == day,
                colors = listOf(Color(0xFFE85A47), Color(0xFFF5A623)),
                onAction = { onTool("blitz") },
            ),
        )
    }

    val initialIdx = remember(plan.doneCount) {
        plan.items.indexOfFirst { !it.done }.let { if (it < 0) 0 else it }
    }
    val pagerState = rememberPagerState(initialPage = initialIdx) { slides.size }
    LaunchedEffect(initialIdx) {
        if (pagerState.currentPage != initialIdx && initialIdx < slides.size) {
            pagerState.animateScrollToPage(initialIdx)
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (plan.finished) "All 3 done today" else "Up next · swipe cards",
                style = MaterialTheme.typography.titleSmall,
                color = Night.ink,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                repeat(slides.size) { i ->
                    val sel = pagerState.currentPage == i
                    Box(
                        Modifier
                            .height(8.dp)
                            .width(if (sel) 24.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (sel) Night.coral else Night.outline),
                    )
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            contentPadding = PaddingValues(end = 36.dp),
            pageSpacing = Space.m,
            modifier = Modifier.fillMaxWidth(),
        ) { idx ->
            val s = slides[idx]
            val pageOffset = ((pagerState.currentPage - idx) + pagerState.currentPageOffsetFraction).absoluteValue.coerceIn(0f, 1f)
            val shape = RoundedCornerShape(28.dp)
            Column(
                Modifier
                    .fillMaxWidth()
                    .graphicsLayer {
                        val sc = 1f - (pageOffset * 0.04f)
                        scaleX = sc
                        scaleY = sc
                        alpha = 1f - (pageOffset * 0.25f)
                    }
                    .clip(shape)
                    .background(Brush.linearGradient(s.colors))
                    .padding(Space.x),
            ) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(s.kicker, style = MonoStyle.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold), color = Color.White.copy(alpha = 0.88f))
                    Text(s.meta, style = MonoStyle.copy(fontSize = 11.5.sp, fontWeight = FontWeight.Bold), color = Color.White.copy(alpha = 0.92f))
                }
                Spacer(Modifier.height(Space.m))
                Text(s.title, style = MaterialTheme.typography.headlineSmall, color = Color.White, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(Space.xs))
                Text(s.subtitle, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.88f), maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(Space.m))

                // True progress track (zero fake bar on unstarted quests)
                Box(Modifier.fillMaxWidth().height(6.dp).clip(CircleShape).background(Color.Black.copy(alpha = 0.22f))) {
                    if (s.progress > 0f) {
                        Box(Modifier.fillMaxWidth(s.progress.coerceIn(0f, 1f)).height(6.dp).clip(CircleShape).background(Color.White))
                    }
                }

                Spacer(Modifier.height(Space.l))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier
                            .weight(1f)
                            .clip(CircleShape)
                            .background(Color.White)
                            .pressClick(onClick = s.onAction)
                            .padding(vertical = 13.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(s.cta, style = MaterialTheme.typography.titleSmall, color = Color(0xFF141530))
                    }
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Color.Black.copy(alpha = 0.22f))
                            .pressClick { scope.launch { pagerState.animateScrollToPage((idx + 1) % slides.size) } },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, "Next quest", tint = Color.White)
                    }
                }
            }
        }
    }
}

/** Flighty-Style Mini Boarding Pass Stub linking straight to the Trip tab. */
@Composable
private fun MiniTicketStub(state: AppState, onClick: () -> Unit) {
    val tripDays = daysUntil(state.nextTripDate())
    val moveDays = daysUntil(state.moveDate)
    val bestFare = state.fares.filter { it.fits }.minByOrNull { it.price }
    val sub = when {
        bestFare != null -> "Best fare ${money(bestFare.price)} · tap for boarding pass"
        state.alerts.isNotEmpty() -> "${state.alerts.size} fare alert${if (state.alerts.size == 1) "" else "s"} active"
        moveDays != null && moveDays >= 0 -> "Permanent move in ${moveDays}d"
        else -> "Set flight dates & savings runway"
    }
    GlassCard(onClick = onClick) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Next flight", style = MaterialTheme.typography.labelMedium, color = Night.rose)
                Text("HOME ✈ TFU", style = MonoStyle.copy(fontSize = 19.sp, fontWeight = FontWeight.Black), color = Night.ink)
                Text(sub, style = MaterialTheme.typography.bodySmall, color = Night.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(Modifier.width(Space.m))
            val badgeShape = RoundedCornerShape(Radius.lg)
            Column(
                Modifier
                    .clip(badgeShape)
                    .background(Night.rose.copy(alpha = 0.20f))
                    .border(1.dp, Night.rose.copy(alpha = 0.45f), badgeShape)
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Text(
                    tripDays?.takeIf { it >= 0 }?.toString() ?: "—",
                    style = MonoStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Black),
                    color = Night.rose,
                )
                Text("days", style = MonoStyle.copy(fontSize = 10.sp), color = Night.ink.copy(alpha = 0.8f))
            }
        }
    }
}

/** Inline Live Fuel (+250 cal) & 7-Day Routine Strip right on Now. */
@Composable
private fun InlineFuelAndWeekCard(
    state: AppState,
    day: Long,
    onQuickAddCal: () -> Unit,
    onOpenBody: () -> Unit,
    onOpenRoutine: () -> Unit,
) {
    val eaten = Body.caloriesOn(state.calorieAdds, day)
    val goal = state.calorieTarget
    val pct = if (goal > 0) (eaten / goal.toFloat()).coerceIn(0f, 1f) else 0f
    val todayDate = LocalDate.now()
    val monday = todayDate.with(DayOfWeek.MONDAY)
    val dayLetters = listOf("M", "T", "W", "T", "F", "S", "S")

    GlassCard {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Today's fuel", style = MaterialTheme.typography.labelMedium, color = Night.mint)
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(Body.cal(eaten), style = MonoStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Black), color = Night.ink)
                    Text(
                        if (goal > 0) " / ${Body.cal(goal)} cal" else " cal",
                        style = MaterialTheme.typography.bodySmall,
                        color = Night.muted,
                        modifier = Modifier.padding(bottom = 2.dp),
                    )
                }
            }
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(Night.jade.copy(alpha = 0.22f))
                    .border(1.dp, Night.jade.copy(alpha = 0.45f), CircleShape)
                    .pressClick(onClick = onQuickAddCal)
                    .padding(horizontal = Space.m, vertical = 7.dp),
            ) {
                Text("+250", style = MonoStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Black), color = Night.jade)
            }
            Spacer(Modifier.width(Space.xs))
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(Night.cardHigh)
                    .border(1.dp, Night.outline, CircleShape)
                    .pressClick(onClick = onOpenBody)
                    .padding(horizontal = Space.m, vertical = 7.dp),
            ) {
                Text("Log", style = MonoStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = Night.ink)
            }
        }

        if (goal > 0) {
            Spacer(Modifier.height(Space.s))
            Box(Modifier.fillMaxWidth().height(7.dp).clip(CircleShape).background(Night.outline.copy(alpha = 0.35f))) {
                Box(
                    Modifier
                        .fillMaxWidth(pct)
                        .height(7.dp)
                        .clip(CircleShape)
                        .background(
                            if (eaten > goal) Brush.horizontalGradient(listOf(Night.sun, Night.coral))
                            else Brush.horizontalGradient(listOf(Night.jade, Night.mint)),
                        ),
                )
            }
        }

        Spacer(Modifier.height(Space.m))
        Row(
            Modifier.fillMaxWidth().pressClick(onClick = onOpenRoutine),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("This week", style = MaterialTheme.typography.labelMedium, color = Night.muted)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                for (i in 0..6) {
                    val d = monday.plusDays(i.toLong())
                    val ep = d.toEpochDay()
                    val check = Routine.checkFor(state.routineChecks, ep)
                    val isToday = ep == day
                    val done = check == CheckIn.DONE || check == CheckIn.MINIMUM
                    val bg = when {
                        done -> Night.jade
                        isToday -> Color.Transparent
                        else -> Night.cardHigh
                    }
                    val brd = when {
                        isToday && !done -> Night.sun
                        done -> Night.jade
                        else -> Night.outline.copy(alpha = 0.5f)
                    }
                    Box(
                        Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(bg)
                            .border(if (isToday) 2.dp else 1.dp, brd, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            if (done) "✓" else dayLetters[i],
                            style = MonoStyle.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                            color = if (done) Night.onSun else if (isToday) Night.sun else Night.muted,
                        )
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
