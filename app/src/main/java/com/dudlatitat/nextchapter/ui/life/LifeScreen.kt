package com.dudlatitat.nextchapter.ui.life

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.dudlatitat.nextchapter.data.CheckIn
import com.dudlatitat.nextchapter.data.Routine
import com.dudlatitat.nextchapter.ui.components.Centered
import com.dudlatitat.nextchapter.ui.components.FullBleedHero
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.HeaderCircleButton
import com.dudlatitat.nextchapter.ui.components.LocalAppNav
import com.dudlatitat.nextchapter.ui.components.LocalFeedback
import com.dudlatitat.nextchapter.ui.components.SecondaryButton
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.theme.Radius
import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.roundToInt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.APlus
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Body
import com.dudlatitat.nextchapter.data.Career
import com.dudlatitat.nextchapter.data.DayPlan
import com.dudlatitat.nextchapter.data.ExamPlan
import com.dudlatitat.nextchapter.data.Grade
import com.dudlatitat.nextchapter.data.Milestones
import com.dudlatitat.nextchapter.data.PracticeExam
import com.dudlatitat.nextchapter.data.RoutineDay
import com.dudlatitat.nextchapter.data.Stats
import com.dudlatitat.nextchapter.data.Status
import com.dudlatitat.nextchapter.data.Study
import com.dudlatitat.nextchapter.data.daysUntil
import com.dudlatitat.nextchapter.data.friendlySpan
import com.dudlatitat.nextchapter.data.today
import com.dudlatitat.nextchapter.drive.DriveService
import com.dudlatitat.nextchapter.ui.components.Bar
import com.dudlatitat.nextchapter.ui.components.ColorTile
import com.dudlatitat.nextchapter.ui.components.Fact
import com.dudlatitat.nextchapter.ui.components.FocusMode
import com.dudlatitat.nextchapter.ui.components.Centered
import com.dudlatitat.nextchapter.ui.components.FullBleedHero
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.Glyph
import com.dudlatitat.nextchapter.ui.components.GoChip
import com.dudlatitat.nextchapter.ui.components.GradientProgressBar
import com.dudlatitat.nextchapter.ui.components.HapticKind
import com.dudlatitat.nextchapter.ui.components.HeroCard
import com.dudlatitat.nextchapter.ui.components.IconBadge
import com.dudlatitat.nextchapter.ui.components.ListGroup
import com.dudlatitat.nextchapter.ui.components.ListRow
import com.dudlatitat.nextchapter.ui.components.LocalPlanNav
import com.dudlatitat.nextchapter.ui.components.PrimaryButton
import com.dudlatitat.nextchapter.ui.components.ProgressRing
import com.dudlatitat.nextchapter.ui.components.SectionLabel
import com.dudlatitat.nextchapter.ui.components.SessionPayoff
import com.dudlatitat.nextchapter.ui.components.SubHeader
import com.dudlatitat.nextchapter.ui.components.SubNav
import com.dudlatitat.nextchapter.ui.components.TabHeader
import com.dudlatitat.nextchapter.ui.components.TwoPanes
import com.dudlatitat.nextchapter.ui.components.isWide
import com.dudlatitat.nextchapter.ui.components.readable
import com.dudlatitat.nextchapter.ui.components.rememberBefore
import com.dudlatitat.nextchapter.ui.components.rememberHaptic
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.move.PickDate
import com.dudlatitat.nextchapter.ui.progress.LifeWins
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Space
import com.dudlatitat.nextchapter.ui.today.BodySheet
import com.dudlatitat.nextchapter.ui.today.TonightJob

@Composable
fun LifeScreen(
    state: AppState,
    vm: MainViewModel,
    startAPlus: Boolean = false,
    onStarted: () -> Unit = {},
    startPage: String? = null,
    onPageStarted: () -> Unit = {},
    onLeave: () -> Unit = {},
) {
    val pageState = rememberSaveable { mutableStateOf<String?>(null) }
    var page by pageState
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0 = A+ Exam, 1 = Body, 2 = Routine
    var fromOutside by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(startAPlus) { if (startAPlus) { page = "aplus"; fromOutside = true; onStarted() } }
    LaunchedEffect(startPage) {
        if (startPage != null) {
            if (startPage == "timer") { subTab = 0; page = null } else { page = startPage }
            onPageStarted()
        }
    }
    var last by remember { mutableStateOf(page) }
    LaunchedEffect(page) {
        if (page == null && last != null && fromOutside) { fromOutside = false; onLeave() }
        last = page
    }
    SubNav(page, isRoot = { it == null }, label = "life") { p ->
        when {
            p == "aplus" -> APlusReview(state, vm, onBack = { page = null })
            p == "test" -> PracticeExamScreen(state, vm, onBack = { page = null })
            p == "routine" -> RoutineScreen(state, vm, onBack = { page = null })
            p == "career" -> CareerPage(state, vm, onBack = { page = null })
            p?.startsWith("person:") == true -> {
                val person = state.people.firstOrNull { it.id == p.removePrefix("person:") }
                if (person != null) PersonScreen(state, person, vm, onBack = { page = null }) else LaunchedEffect(Unit) { page = null }
            }
            else -> LifeHome(state, vm, pageState, subTab = subTab, onSubTab = { subTab = it })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LifeHome(
    state: AppState,
    vm: MainViewModel,
    pageState: MutableState<String?>,
    subTab: Int,
    onSubTab: (Int) -> Unit,
) {
    var page by pageState
    var pickingExam by remember { mutableStateOf(false) }
    var passingExam by remember { mutableStateOf(false) }
    var bodyOpen by remember { mutableStateOf(false) }
    var winsOpen by remember { mutableStateOf(false) }
    var selectedDayIdx by rememberSaveable { mutableIntStateOf(LocalDate.now().dayOfWeek.value - 1) }
    val wide = isWide()
    val nav = LocalAppNav.current
    val feedback = LocalFeedback.current
    val haptic = rememberHaptic()
    val day = today()

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = if (wide) Space.xl else Space.dockClear),
        verticalArrangement = Arrangement.spacedBy(Space.card),
    ) {
        // Full-Bleed Royal Violet Life OS Hero + Integrated 3-Workspace Switcher
        item {
            val readyPct = APlus.readyPct(state)
            val latestW = Body.latest(state.weights)
            val weekStreak = Routine.streak(state.routineChecks, day)
            FullBleedHero(colors = listOf(Color(0xFF5B45DE), Color(0xFF7E3BD4), Color(0xFFB3388A))) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Life OS", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                        Text(
                            "A+ $readyPct%" +
                                (latestW?.let { " · ${Body.lbs(it.lb)} lb" } ?: "") +
                                (if (weekStreak > 0) " · ${weekStreak}d routine" else ""),
                            style = MonoStyle.copy(fontSize = 12.sp),
                            color = Color(0xFFFFE599),
                        )
                    }
                    HeaderCircleButton(nav.openSearch, onColor = true) { Icon(Icons.Rounded.Search, "Search", tint = Color.White) }
                    Spacer(Modifier.width(Space.s))
                    HeaderCircleButton(nav.openSettings, onColor = true) { Icon(Icons.Rounded.Settings, "Settings", tint = Color.White) }
                }

                Spacer(Modifier.height(Space.l))

                val tabs = listOf("A+ Exam", "Body", "Routine")
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.24f))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    tabs.forEachIndexed { idx, label ->
                        val active = subTab == idx
                        Box(
                            Modifier
                                .weight(1f)
                                .clip(CircleShape)
                                .background(if (active) Color.White else Color.Transparent)
                                .pressClick { onSubTab(idx) }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color(0xFF3A1E85) else Color.White.copy(alpha = 0.86f),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        when (subTab) {
            // WORKSPACE 1: A+ EXAM STUDIO + FOCUS POD (zero duplicate legacy APlusCard!)
            0 -> {
                item {
                    Centered(if (wide) 980.dp else 760.dp) {
                        Column(Modifier.padding(horizontal = screenGutter()), verticalArrangement = Arrangement.spacedBy(Space.card)) {
                            val readyPct = APlus.readyPct(state)
                            val examDays = daysUntil(APlus.examDate(state))
                            val queueSize = APlus.queue(state).size
                            GlassCard {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(APlus.examName(state), style = MaterialTheme.typography.labelMedium, color = Night.violet)
                                        Text("$readyPct% ready", style = MonoStyle.copy(fontSize = 30.sp, fontWeight = FontWeight.Black), color = Night.ink)
                                        Text(
                                            (examDays?.takeIf { it >= 0 }?.let { "Exam in ${it}d · " } ?: "") +
                                                if (queueSize == 0) "All cards caught up ✓" else "$queueSize cards due",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Night.muted,
                                        )
                                    }
                                    Box(
                                        Modifier
                                            .clip(CircleShape)
                                            .background(Night.ctaBrush)
                                            .pressClick { page = "aplus" }
                                            .padding(horizontal = Space.l, vertical = 11.dp),
                                    ) {
                                        Text("Study", style = MaterialTheme.typography.labelLarge, color = if (Night.isLight) Color.White else Night.onSun)
                                    }
                                }

                                val planNav = LocalPlanNav.current
                                Spacer(Modifier.height(Space.m))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(Radius.lg))
                                            .background(Night.cardHigh)
                                            .border(1.dp, Night.outline.copy(alpha = 0.6f), RoundedCornerShape(Radius.lg))
                                            .pressClick { page = "test" }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("20-Q Mock Exam", style = MaterialTheme.typography.labelLarge, color = Night.ink)
                                    }
                                    Box(
                                        Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(Radius.lg))
                                            .background(Night.cardHigh)
                                            .border(1.dp, Night.outline.copy(alpha = 0.6f), RoundedCornerShape(Radius.lg))
                                            .pressClick {
                                                DriveService.preferKind = "aplus"
                                                planNav(DayPlan.Item(DayPlan.Kind.PLAY, "Drive", "", false, tool = "drive"))
                                            }
                                            .padding(vertical = 12.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text("A+ by ear", style = MaterialTheme.typography.labelLarge, color = Night.ink)
                                    }
                                }
                            }

                            // Visual Domain Strength Bars + Daily Goal Stepper
                            val strength = APlus.strength(state)
                            val weakest = APlus.weakest(state)
                            GlassCard {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text("Exam Domains", style = MaterialTheme.typography.titleSmall, color = Night.ink)
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        if (examDays != null && examDays <= 0) {
                                            TextButton(onClick = { passingExam = true }) { Text("I passed", color = Night.jade) }
                                        }
                                        TextButton(onClick = { pickingExam = true }) {
                                            Text(if (APlus.examDate(state) == null) "Set date" else "Change date", color = Night.violet)
                                        }
                                    }
                                }
                                APlus.domains(state).forEach { (d, meta) ->
                                    val s0 = strength[d] ?: 0f
                                    val isWeak = d == weakest
                                    val col = if (isWeak) Night.coral else Night.jade
                                    Column(Modifier.padding(vertical = 5.dp)) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(meta.first, style = MaterialTheme.typography.bodyMedium, color = Night.ink)
                                            Text("${(s0 * 100).toInt()}%", style = MonoStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Bold), color = col)
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Bar(s0, col)
                                    }
                                }
                                Spacer(Modifier.height(Space.xs))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("New A+ cards/day: ${state.aplusPerDay}", style = MaterialTheme.typography.bodySmall, color = Night.muted, modifier = Modifier.weight(1f))
                                    TextButton(onClick = { vm.setAPlusPerDay(state.aplusPerDay - 2) }) { Text("−", color = Night.muted) }
                                    TextButton(onClick = { vm.setAPlusPerDay(state.aplusPerDay + 2) }) { Text("+", color = Night.violet) }
                                }
                            }

                            StudyTimer(state, vm)
                        }
                    }
                }
            }

            // WORKSPACE 2: LIVE INLINE BODY STUDIO (Local draft weigh-in stepper + instant calories!)
            1 -> {
                item {
                    Centered(if (wide) 980.dp else 760.dp) {
                        Column(Modifier.padding(horizontal = screenGutter()), verticalArrangement = Arrangement.spacedBy(Space.card)) {
                            val latest = Body.latest(state.weights)
                            val eaten = Body.caloriesOn(state.calorieAdds, day)
                            val goal = state.calorieTarget
                            val pct = if (goal > 0) (eaten / goal.toFloat()).coerceIn(0f, 1f) else 0f
                            val weekDiff = Body.weekChange(state.weights)

                            GlassCard {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
                                    Column {
                                        Text("Calories today", style = MaterialTheme.typography.labelMedium, color = Night.mint)
                                        Text(Body.cal(eaten), style = MonoStyle.copy(fontSize = 34.sp, fontWeight = FontWeight.Black), color = Night.ink)
                                        Text(
                                            if (goal > 0) {
                                                if (eaten <= goal) "${Body.cal(goal - eaten)} left of ${Body.cal(goal)}"
                                                else "${Body.cal(eaten - goal)} over ${Body.cal(goal)}"
                                            } else "Tap Full log to set daily target",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Night.muted,
                                        )
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Weight", style = MaterialTheme.typography.labelMedium, color = Night.muted)
                                        Text(
                                            latest?.let { "${Body.lbs(it.lb)} lb" } ?: "—",
                                            style = MonoStyle.copy(fontSize = 22.sp, fontWeight = FontWeight.Black),
                                            color = Night.ink,
                                        )
                                        weekDiff?.let { c ->
                                            Text(
                                                if (c < -0.05) "↓ ${Body.lbs(-c)} this wk" else if (c > 0.05) "↑ ${Body.lbs(c)} this wk" else "Steady",
                                                style = MonoStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                                                color = if (c < -0.05) Night.jade else Night.muted,
                                            )
                                        }
                                    }
                                }

                                if (goal > 0) {
                                    Spacer(Modifier.height(Space.m))
                                    Box(Modifier.fillMaxWidth().height(10.dp).clip(CircleShape).background(Night.outline.copy(alpha = 0.35f))) {
                                        Box(
                                            Modifier
                                                .fillMaxWidth(pct)
                                                .height(10.dp)
                                                .clip(CircleShape)
                                                .background(
                                                    if (eaten > goal) Brush.horizontalGradient(listOf(Night.sun, Night.coral))
                                                    else Brush.horizontalGradient(listOf(Night.jade, Night.sun)),
                                                ),
                                        )
                                    }
                                }

                                Spacer(Modifier.height(Space.l))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                                    listOf(100, 250, 500).forEach { amt ->
                                        Box(
                                            Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(Radius.lg))
                                                .background(Night.cardHigh)
                                                .border(1.dp, Night.mint.copy(alpha = 0.45f), RoundedCornerShape(Radius.lg))
                                                .pressClick {
                                                    haptic(HapticKind.Success)
                                                    vm.addCalories(amt)
                                                    feedback?.showUndo("+$amt cal logged") { vm.undoCalories() }
                                                }
                                                .padding(vertical = 13.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text("+$amt", style = MonoStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Black), color = Night.ink)
                                        }
                                    }
                                }
                                if (eaten > 0) {
                                    Spacer(Modifier.height(Space.xs))
                                    TextButton(onClick = { vm.undoCalories() }) {
                                        Text("Undo last calorie add", color = Night.muted)
                                    }
                                }
                            }

                            // Local-Draft Weigh-In Stepper (zero DB/snackbar spam!)
                            val savedLb = latest?.lb ?: 180.0
                            var draftLb by remember(savedLb) { mutableStateOf(savedLb) }
                            val dirty = kotlin.math.abs(draftLb - savedLb) >= 0.05 || latest?.day != day
                            GlassCard {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Quick weigh-in", style = MaterialTheme.typography.labelMedium, color = Night.muted)
                                        Text(
                                            "${Body.lbs(draftLb)} lb" + (state.goalWeight?.let { "  → ${Body.lbs(it)} lb" } ?: ""),
                                            style = MonoStyle.copy(fontSize = 20.sp, fontWeight = FontWeight.Black),
                                            color = Night.ink,
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(Space.xs), verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(Night.cardHigh)
                                                .border(1.dp, Night.outline, CircleShape)
                                                .pressClick { draftLb = ((draftLb - 0.2) * 10.0).roundToInt() / 10.0 },
                                            contentAlignment = Alignment.Center,
                                        ) { Text("−", style = MaterialTheme.typography.titleLarge, color = Night.ink) }
                                        Box(
                                            Modifier
                                                .size(42.dp)
                                                .clip(CircleShape)
                                                .background(Night.cardHigh)
                                                .border(1.dp, Night.outline, CircleShape)
                                                .pressClick { draftLb = ((draftLb + 0.2) * 10.0).roundToInt() / 10.0 },
                                            contentAlignment = Alignment.Center,
                                        ) { Text("+", style = MaterialTheme.typography.titleLarge, color = Night.ink) }
                                        if (dirty) {
                                            Box(
                                                Modifier
                                                    .clip(CircleShape)
                                                    .background(Night.mint)
                                                    .pressClick {
                                                        haptic(HapticKind.Success)
                                                        vm.logWeight(draftLb)
                                                        feedback?.show("Saved ${Body.lbs(draftLb)} lb")
                                                    }
                                                    .padding(horizontal = Space.m, vertical = 10.dp),
                                            ) {
                                                Text("Save", style = MaterialTheme.typography.labelLarge, color = if (Night.isLight) Color.White else Night.onSun)
                                            }
                                        }
                                    }
                                }
                                Spacer(Modifier.height(Space.m))
                                SecondaryButton("Charts, 60-day history & goals →", onClick = { bodyOpen = true }, modifier = Modifier.fillMaxWidth(), color = Night.mint)
                            }
                        }
                    }
                }
            }

            // WORKSPACE 3: INTERACTIVE 7-DAY ROUTINE & CAREER
            else -> {
                item {
                    Centered(if (wide) 980.dp else 760.dp) {
                        Column(Modifier.padding(horizontal = screenGutter()), verticalArrangement = Arrangement.spacedBy(Space.card)) {
                            val todayDate = LocalDate.now()
                            val monday = todayDate.with(DayOfWeek.MONDAY)
                            val letters = listOf("M", "T", "W", "T", "F", "S", "S")
                            val selDate = monday.plusDays(selectedDayIdx.toLong())
                            val selJob = Routine.jobOn(state, selDate)
                            val isToday = selDate == todayDate

                            GlassCard {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    for (i in 0..6) {
                                        val d = monday.plusDays(i.toLong())
                                        val ep = d.toEpochDay()
                                        val ck = Routine.checkFor(state.routineChecks, ep)
                                        val done = ck == CheckIn.DONE || ck == CheckIn.MINIMUM
                                        val selected = i == selectedDayIdx
                                        Box(
                                            Modifier
                                                .weight(1f)
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(
                                                    when {
                                                        selected -> Night.violet
                                                        done -> Night.jade.copy(alpha = 0.22f)
                                                        else -> Night.cardHigh
                                                    },
                                                )
                                                .border(
                                                    1.dp,
                                                    if (selected) Night.violet else if (done) Night.jade.copy(alpha = 0.5f) else Night.outline.copy(alpha = 0.4f),
                                                    RoundedCornerShape(14.dp),
                                                )
                                                .pressClick { selectedDayIdx = i }
                                                .padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                if (done && !selected) "✓" else letters[i],
                                                style = MonoStyle.copy(fontSize = 12.sp, fontWeight = FontWeight.Black),
                                                color = if (selected) Color.White else if (done) Night.jade else Night.ink,
                                            )
                                        }
                                    }
                                }

                                Spacer(Modifier.height(Space.m))
                                ColorTile(Night.violet) {
                                    Text(
                                        if (isToday) "Tonight's focus" else selDate.dayOfWeek.name.lowercase().replaceFirstChar { it.uppercase() },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Night.violet,
                                    )
                                    Text(Routine.text(selJob.task, state.herName), style = MaterialTheme.typography.titleLarge, color = Night.ink)
                                    Text(selJob.firstStep.ifBlank { selJob.minimum }, style = MaterialTheme.typography.bodySmall, color = Night.muted)
                                    Spacer(Modifier.height(Space.m))
                                    if (isToday) {
                                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                                            PrimaryButton("Mark done", onClick = { vm.checkIn(CheckIn.DONE); feedback?.show("Tonight done ✓") }, modifier = Modifier.weight(1f))
                                            SecondaryButton("Min", onClick = { vm.checkIn(CheckIn.MINIMUM); feedback?.show("Minimum done ✓") }, color = Night.jade)
                                        }
                                    } else {
                                        SecondaryButton("Edit weekly routine →", onClick = { page = "routine" }, modifier = Modifier.fillMaxWidth(), color = Night.violet)
                                    }
                                }
                            }

                            ListGroup {
                                ListRow(
                                    "Full weekly routine",
                                    subtitle = "Edit days, anchors & days off",
                                    leading = { IconBadge("🌙", Night.violet) },
                                    onClick = { page = "routine" },
                                )
                                val next = Career.next(state)?.let { it.copy(status = Career.effective(state, it)) }
                                ListRow(
                                    "Career & Certifications",
                                    subtitle = next?.let { "Next: ${it.name.substringBefore(" (")} · ${it.status}" } ?: "Certs, classes & job postings",
                                    leading = { IconBadge(Glyph.CAREER) },
                                    onClick = { page = "career" },
                                )
                                val planNav = LocalPlanNav.current
                                val prayed = state.prayedDays.count { it in (today() - 6)..today() }
                                ListRow(
                                    "Faith & Prayer ladder",
                                    subtitle = (if (prayed > 0) "Prayed $prayed of last 7 days · " else "") + "learn by heart",
                                    leading = { IconBadge(Glyph.FAITH) },
                                    onClick = { planNav(DayPlan.Item(DayPlan.Kind.PLAY, "Prayer", "", false, tool = "prayer")) },
                                )
                                val all = Milestones.all(state)
                                val nextWin = all.firstOrNull { !it.done }
                                ListRow(
                                    "Milestones & Wins",
                                    subtitle = "${all.count { it.done }} unlocked" + (nextWin?.let { " · next: ${it.title}" } ?: ""),
                                    divider = false,
                                    leading = { IconBadge(Glyph.WINS) },
                                    onClick = { winsOpen = true },
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (pickingExam) PickDate(APlus.examDate(state), onDismiss = { pickingExam = false }) { vm.setAPlusExam(it); pickingExam = false }
    if (passingExam) PassedDialog(state, vm, if (APlus.core(state) == 2) "aplus2" else "aplus1") { passingExam = false }
    if (bodyOpen) ModalBottomSheet(
        onDismissRequest = { bodyOpen = false },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Night.sheet,
    ) { BodySheet(state, vm) }
    if (winsOpen) ModalBottomSheet(
        onDismissRequest = { winsOpen = false },
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Night.sheet,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(horizontal = Space.x).padding(bottom = Space.xxl)) {
            Text("Wins · 成就", style = MaterialTheme.typography.titleLarge, color = Night.ink)
            Spacer(Modifier.height(Space.m))
            LifeWins(state)
        }
    }
}

@Composable
private fun APlusCard(state: AppState, vm: MainViewModel, onStart: () -> Unit, onPickExam: () -> Unit, onTest: () -> Unit, onPassed: () -> Unit) {
    val queue = APlus.queue(state)
    val strength = APlus.strength(state)
    val weakest = APlus.weakest(state)
    val known = APlus.known(state)
    val days = daysUntil(APlus.examDate(state))
    val exam = APlus.examName(state)
    var details by rememberSaveable { mutableStateOf(false) }

    ListGroup {
        ListRow(
            if (known > 0) "$exam · $known known" else exam,
            subtitle = if (queue.isEmpty()) "All done for today" else "${queue.size} cards · about ${maxOf(1, queue.size / 4)} min" + (weakest?.let { " · focus ${APlus.domains(state).getValue(it).first}" } ?: ""),
            leading = {
                ProgressRing(known / APlus.deck(state).size.toFloat(), 44.dp, Night.violet, stroke = 4.dp) {
                    Text(Glyph.APLUS.ch, style = MaterialTheme.typography.titleMedium, color = Night.violet)
                }
            },
            trailing = if (queue.isEmpty()) ({ Icon(Icons.Rounded.Check, "Done", tint = Night.jade) }) else ({ GoChip("Study", Night.violet, onStart) }),
            onClick = if (queue.isEmpty()) null else onStart,
        )
        val plan = remember(state) { ExamPlan.of(state) }
        ListRow(
            when {
                days == null -> "Set your exam date"
                days < 0 -> "How did the exam go?"
                days == 0L -> "Exam day"
                else -> "Exam in ${friendlySpan(days)}"
            },
            subtitle = listOfNotNull(plan?.line ?: if (days == null) "A date turns this into a plan" else null, ExamPlan.forecast(state)).joinToString("\n").ifEmpty { null },
            titleColor = if (days != null && days in 0..14) Night.coral else Night.ink,
            leading = { IconBadge(Glyph.EXAM_DATE) },
            onClick = onPickExam,
            trailing = if (days != null && days <= 0) ({ GoChip("I passed", Night.jade, onPassed) }) else null,
        )
        val planNav = LocalPlanNav.current
        ListRow(
            "Drive mode · A+ by ear",
            subtitle = "Hear a question, answer out loud, hear the answer",
            leading = { IconBadge(Glyph.DRIVE) },
            onClick = {
                DriveService.preferKind = "aplus"
                planNav(DayPlan.Item(DayPlan.Kind.PLAY, "Drive", "", false, tool = "drive"))
            },
        )
        val last = state.tests.lastOrNull()
        ListRow(
            "Practice exam · Quick 20 or drill",
            subtitle = listOfNotNull(
                last?.let { t -> val pct = t.score * 100 / maxOf(1, t.total); "Last: ${t.score}/${t.total} ($pct%)" + if (pct >= 75) " · pass level" else " · pass is ~75%" },
                PracticeExam.stillMissed(state, APlus.core(state)).size.takeIf { it > 0 }?.let { "$it to drill" },
            ).joinToString(" · ").ifEmpty { null },
            leading = { IconBadge(Glyph.EXAM_TEST) },
            onClick = onTest,
        )
        ListRow(
            "Domains & cards a day",
            subtitle = "${state.aplusPerDay} new cards a day",
            divider = false,
            leading = { IconBadge(Glyph.DOMAINS) },
            trailing = { Icon(Icons.Rounded.KeyboardArrowDown, if (details) "Collapse" else "Expand", tint = Night.muted, modifier = Modifier.rotate(if (details) 180f else 0f)) },
            onClick = { details = !details },
        )
        AnimatedVisibility(details) {
            Column(Modifier.padding(horizontal = Space.l).padding(bottom = Space.m)) {
                val short = if (APlus.core(state) == 2) mapOf(1 to "Systems", 2 to "Security", 3 to "Fixes", 4 to "Procedures")
                else mapOf(1 to "Mobile", 2 to "Network", 3 to "Hardware", 4 to "Cloud", 5 to "Fixes")
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    APlus.domains(state).forEach { (d, _) ->
                        val s0 = strength[d] ?: 0f
                        val c = if (d == weakest) Night.coral else Night.jade
                        Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(short.getValue(d), fontSize = 11.sp, color = if (d == weakest) Night.coral else Night.muted, maxLines = 1, softWrap = false)
                            Bar(s0, c, Modifier.padding(vertical = 3.dp))
                            Text("${(s0 * 100).toInt()}%", style = MonoStyle.copy(fontSize = 11.sp), color = Night.muted, maxLines = 1)
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("New cards a day: ${state.aplusPerDay}", style = MaterialTheme.typography.bodySmall, color = Night.muted, modifier = Modifier.weight(1f))
                    TextButton(onClick = { vm.setAPlusPerDay(state.aplusPerDay - 2) }, modifier = Modifier.semantics { contentDescription = "Fewer A+ cards a day" }) { Text("−", color = Night.muted) }
                    TextButton(onClick = { vm.setAPlusPerDay(state.aplusPerDay + 2) }, modifier = Modifier.semantics { contentDescription = "More A+ cards a day" }) { Text("+", color = Night.muted) }
                }
            }
        }
    }
}

@Composable
private fun APlusReview(state: AppState, vm: MainViewModel, onBack: () -> Unit) {
    FocusMode()
    BackHandler(onBack = onBack)
    val haptic = rememberHaptic()
    val payBefore = rememberBefore(vm)
    val queue = remember { mutableStateListOf<String>().apply { addAll(APlus.queue(state).map { it.id }) } }
    val total = remember { queue.size }
    var done by remember { mutableIntStateOf(0) }
    var shown by remember { mutableStateOf(false) }
    val card = queue.firstOrNull()?.let { id -> APlus.find(id) }

    Column(Modifier.fillMaxSize().readable().verticalScroll(rememberScrollState()).padding(horizontal = screenGutter(), vertical = Space.m)) {
        SubHeader(APlus.examName(state), onBack = onBack, zh = "$done of $total", handleBack = false)
        GradientProgressBar(
            progress = if (total == 0) 1f else done / total.toFloat(),
            colors = listOf(Night.violet, Night.rose, Night.jade),
            modifier = Modifier.padding(vertical = Space.s),
        )
        if (card == null) {
            Spacer(Modifier.height(Space.xxl))
            Text("Done for today", style = MaterialTheme.typography.headlineMedium, color = Night.jade, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Text("One step closer to passing. 加油!", style = MaterialTheme.typography.bodyLarge, color = Night.muted, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
            Spacer(Modifier.height(Space.x))
            SessionPayoff(vm, payBefore)
            Spacer(Modifier.height(Space.m))
            PrimaryButton("Back to Life", onBack, Modifier.fillMaxWidth())
            return@Column
        }
        Spacer(Modifier.height(Space.m))
        HeroCard(accent = Night.violet, modifier = Modifier.animateContentSize().clickable { shown = true }) {
            Text(APlus.domainName(card), style = MonoStyle, color = Night.violet)
            Spacer(Modifier.height(Space.m))
            Text(card.q, style = MaterialTheme.typography.headlineSmall, color = Night.ink)
            Spacer(Modifier.height(Space.l))
            if (shown) Text(card.a, style = MaterialTheme.typography.titleMedium, color = Night.sun)
            else Text("Answer in your head, then tap to check", style = MaterialTheme.typography.bodySmall, color = Night.muted)
        }
        Spacer(Modifier.height(Space.l))
        AnimatedVisibility(shown, enter = fadeIn()) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                Grade.entries.forEach { g ->
                    val color = when (g) { Grade.AGAIN -> Night.coral; Grade.HARD -> Night.violet; Grade.GOOD -> Night.jade; Grade.EASY -> Night.sun }
                    val next = APlus.grade(APlus.review(state, card.id), g)
                    Button(
                        onClick = {
                            haptic(if (g == Grade.AGAIN) HapticKind.Warning else HapticKind.Tap)
                            vm.gradeAPlus(card.id, g)
                            queue.removeAt(0)
                            if (g == Grade.AGAIN) queue.add(card.id) else done++
                            shown = false
                        },
                        modifier = Modifier.weight(1f).height(64.dp),
                        contentPadding = PaddingValues(Space.xs),
                        colors = ButtonDefaults.buttonColors(containerColor = color.copy(alpha = 0.24f), contentColor = color),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(g.label, style = MaterialTheme.typography.labelLarge)
                            Text(if (next.due <= today()) "now" else "${next.interval}d", style = MonoStyle.copy(fontSize = 11.sp), color = color.copy(alpha = 0.8f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MorningAPlus(state: AppState, vm: MainViewModel, onMore: () -> Unit) {
    if (state.aplus.any { it.last == today() }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("A+ · studied today", style = MaterialTheme.typography.bodyMedium, color = Night.jade, modifier = Modifier.weight(1f))
            val left = APlus.queue(state).size
            if (left > 0) TextButton(onClick = onMore) { Text("$left more →", color = Night.sun) }
        }
        return
    }
    val card = APlus.queue(state).firstOrNull() ?: return
    var shown by remember(card.id) { mutableStateOf(false) }
    Text("A+ card · ${APlus.domainName(card)}", style = MaterialTheme.typography.labelMedium, color = Night.muted)
    Column(Modifier.fillMaxWidth().animateContentSize().clickable { shown = true }) {
        Text(card.q, style = MaterialTheme.typography.titleMedium, color = Night.ink)
        if (shown) Text(card.a, style = MaterialTheme.typography.bodyLarge, color = Night.sun)
        else Text("Tap to check", style = MaterialTheme.typography.bodySmall, color = Night.muted)
    }
    if (shown) Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
        OutlinedButton(onClick = { vm.gradeAPlus(card.id, Grade.AGAIN) }) { Text("Missed it", color = Night.coral) }
        Button(
            onClick = { vm.gradeAPlus(card.id, Grade.GOOD) },
            colors = ButtonDefaults.buttonColors(containerColor = Night.jade, contentColor = Night.onSun),
        ) { Text("Got it") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StudyTimer(state: AppState, vm: MainViewModel) {
    var subject by rememberSaveable { mutableStateOf(Study.subjects.first()) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    val running = state.timerStart != null
    LaunchedEffect(state.timerStart) {
        while (state.timerStart != null) { now = System.currentTimeMillis(); kotlinx.coroutines.delay(1000) }
    }
    val week = Study.week(state, Stats.weekStart())
    var open by rememberSaveable { mutableStateOf(false) }
    if (!running && !open) {
        ListGroup {
            ListRow(
                "Study timer · $subject",
                subtitle = if (week.values.sum() == 0) "Time your A+, school or Chinese study" else "Today ${Study.label(Study.dayTotal(state))} · this week ${Study.label(week.values.sum())}",
                divider = false,
                leading = { IconBadge(Glyph.TIMER) },
                trailing = { GoChip("Start", Night.jade) { vm.startTimer(subject) } },
                onClick = { open = true },
            )
        }
        return
    }
    ColorTile(if (running) Night.coral else Night.sun, Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("Study timer", style = MaterialTheme.typography.titleMedium, color = Night.ink)
                Text("Today ${Study.label(Study.dayTotal(state))} · this week ${Study.label(week.values.sum())}", style = MaterialTheme.typography.bodySmall, color = Night.muted)
            }
            if (running) {
                val secs = ((now - state.timerStart!!) / 1000).coerceAtLeast(0)
                Text("%d:%02d".format(secs / 60, secs % 60), style = MaterialTheme.typography.headlineSmall.merge(MonoStyle), color = Night.sun)
            }
        }
        Spacer(Modifier.height(Space.s))
        if (!running) FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            Study.subjects.forEach { sub -> FilterChip(selected = subject == sub, onClick = { subject = sub }, label = { Text(sub) }) }
        } else Text("Studying ${state.timerSubject}", style = MaterialTheme.typography.bodyMedium, color = Night.ink)
        Spacer(Modifier.height(Space.s))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
            Button(
                onClick = { if (running) vm.stopTimer() else vm.startTimer(subject) },
                colors = ButtonDefaults.buttonColors(containerColor = if (running) Night.coral else Night.jade, contentColor = Night.onSun),
            ) { Text(if (running) "Stop and save" else "Start") }
            if (!running) TextButton(onClick = { vm.addStudy(subject, 15) }) { Text("+15 min I forgot", color = Night.muted) }
            if (!running) TextButton(onClick = { open = false }) { Text("Close", color = Night.muted) }
        }
        if (week.isNotEmpty()) Text(
            "This week: " + week.entries.sortedByDescending { it.value }.joinToString(" · ") { "${it.key} ${Study.label(it.value)}" },
            style = MaterialTheme.typography.labelSmall, color = Night.muted, modifier = Modifier.padding(top = Space.s),
        )
    }
}
