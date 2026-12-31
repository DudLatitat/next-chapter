package com.dudlatitat.nextchapter.ui.life

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowDown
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
    var fromOutside by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(startAPlus) { if (startAPlus) { page = "aplus"; fromOutside = true; onStarted() } }
    LaunchedEffect(startPage) { if (startPage != null) { page = startPage.takeIf { it != "timer" }; onPageStarted() } }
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
            else -> LifeHome(state, vm, pageState)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LifeHome(state: AppState, vm: MainViewModel, pageState: MutableState<String?>) {
    var page by pageState
    var pickingExam by remember { mutableStateOf(false) }
    var passingExam by remember { mutableStateOf(false) }
    var bodyOpen by remember { mutableStateOf(false) }
    var winsOpen by remember { mutableStateOf(false) }
    val wide = isWide()

    val startJob: (RoutineDay) -> Unit = { job ->
        when (job.kind) {
            "aplus" -> page = "test"
            "aplus-review" -> page = "aplus"
            else -> if (state.timerStart == null) vm.startTimer(if (job.kind == "chinese") "Chinese" else "Other")
        }
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = screenGutter(),
            end = screenGutter(),
            top = Space.m,
            bottom = if (wide) Space.xl else Space.dockClear,
        ),
        verticalArrangement = Arrangement.spacedBy(Space.card),
    ) {
        item {
            val facts = remember(state) { Status.life(state) }
            TabHeader(
                "Life", "生活",
                facts.map { f -> Fact(f, onClick = if (f.startsWith("🌙")) ({ page = "routine" }) else null) },
                accent = Night.violet,
            )
        }

        // Color-Washed Top Bento: A+ Readiness Ring + Body Glance side-by-side
        val topBento: @Composable () -> Unit = {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                val readyPct = APlus.readyPct(state)
                val examDays = daysUntil(APlus.examDate(state))
                val queueSize = APlus.queue(state).size
                ColorTile(Night.violet, Modifier.weight(1f), onClick = { page = "aplus" }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressRing(readyPct / 100f, 44.dp, Night.violet, stroke = 4.dp) {
                            Text("$readyPct%", style = MonoStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold), color = Night.ink)
                        }
                        Spacer(Modifier.width(Space.s))
                        Column(Modifier.weight(1f)) {
                            Text("A+ READY", style = MonoStyle.copy(fontSize = 10.sp, letterSpacing = 1.sp), color = Night.violet)
                            Text(
                                if (queueSize == 0) "Done ✓" else "$queueSize cards",
                                style = MaterialTheme.typography.titleSmall, color = Night.ink, maxLines = 1,
                            )
                            Text(
                                examDays?.takeIf { it >= 0 }?.let { "Exam in ${it}d" } ?: APlus.examName(state),
                                style = MaterialTheme.typography.bodySmall, color = Night.muted, maxLines = 1,
                            )
                        }
                    }
                }

                val day = today()
                val w = Body.latest(state.weights)
                val eaten = Body.caloriesOn(state.calorieAdds, day)
                val calTarget = state.calorieTarget
                ColorTile(Night.mint, Modifier.weight(1f), onClick = { bodyOpen = true }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (calTarget > 0) {
                            ProgressRing((eaten / calTarget.toFloat()).coerceIn(0f, 1f), 44.dp, if (eaten > calTarget) Night.sun else Night.mint, stroke = 4.dp) {
                                Text(Body.cal(eaten), style = MonoStyle.copy(fontSize = 10.sp, fontWeight = FontWeight.Bold), color = Night.ink, maxLines = 1)
                            }
                        } else {
                            IconBadge(Glyph.HEALTH, 44.dp)
                        }
                        Spacer(Modifier.width(Space.s))
                        Column(Modifier.weight(1f)) {
                            Text("BODY", style = MonoStyle.copy(fontSize = 10.sp, letterSpacing = 1.sp), color = Night.mint)
                            Text(
                                w?.let { "${Body.lbs(it.lb)} lb" } ?: "Log weight",
                                style = MaterialTheme.typography.titleSmall, color = Night.ink, maxLines = 1,
                            )
                            Text(
                                if (calTarget > 0) "of ${Body.cal(calTarget)} cal" else "Tap to track",
                                style = MaterialTheme.typography.bodySmall, color = Night.muted, maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        val left: @Composable () -> Unit = {
            HeroCard(accent = Night.violet) {
                TonightJob(state, vm, startJob, bare = true, showRun = false)
            }
            RoutineSummary(state, onOpen = { page = "routine" })
            StudyTimer(state, vm)
        }

        val right: @Composable () -> Unit = {
            SectionLabel("A+ command center")
            APlusCard(state, vm, onStart = { page = "aplus" }, onPickExam = { pickingExam = true }, onTest = { page = "test" }, onPassed = { passingExam = true })
            SectionLabel("Your path")
            ListGroup {
                val next = Career.next(state)?.let { it.copy(status = Career.effective(state, it)) }
                ListRow(
                    "Career path",
                    subtitle = next?.let { "Next: ${it.name.substringBefore(" (")} · ${it.status}" } ?: "Certs, classes and job postings",
                    leading = { IconBadge(Glyph.CAREER) },
                    onClick = { page = "career" },
                )
                val planNav = LocalPlanNav.current
                val prayed = state.prayedDays.count { it in (today() - 6)..today() }
                ListRow(
                    "Faith",
                    subtitle = (if (prayed > 0) "Prayed $prayed of the last 7 days · " else "") + "learn a prayer by heart",
                    leading = { IconBadge(Glyph.FAITH) },
                    onClick = { planNav(DayPlan.Item(DayPlan.Kind.PLAY, "Prayer", "", false, tool = "prayer")) },
                )
                val all = Milestones.all(state)
                val nextWin = all.firstOrNull { !it.done }
                ListRow(
                    "Wins",
                    subtitle = "${all.count { it.done }} milestones" + (nextWin?.let { " · next: ${it.title}" } ?: ""),
                    divider = false,
                    leading = { IconBadge(Glyph.WINS) },
                    onClick = { winsOpen = true },
                )
            }
        }

        item { topBento() }
        if (wide) item {
            TwoPanes(left, right)
        } else {
            item { Column(verticalArrangement = Arrangement.spacedBy(Space.card)) { left() } }
            item { Column(verticalArrangement = Arrangement.spacedBy(Space.card)) { right() } }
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
