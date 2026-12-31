package com.dudlatitat.nextchapter.ui.move

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import com.dudlatitat.nextchapter.ui.components.FullBleedHero
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import com.dudlatitat.nextchapter.data.APlus
import com.dudlatitat.nextchapter.ui.components.HeaderCircleButton
import com.dudlatitat.nextchapter.ui.components.LocalAppNav
import com.dudlatitat.nextchapter.ui.theme.Radius
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Career
import com.dudlatitat.nextchapter.data.Money
import com.dudlatitat.nextchapter.data.MoveTask
import com.dudlatitat.nextchapter.data.Paperwork
import com.dudlatitat.nextchapter.data.Seed
import com.dudlatitat.nextchapter.data.Status
import com.dudlatitat.nextchapter.data.TaskGroups
import com.dudlatitat.nextchapter.data.daysUntil
import com.dudlatitat.nextchapter.data.friendlySpan
import com.dudlatitat.nextchapter.data.money
import com.dudlatitat.nextchapter.data.nextTripDate
import com.dudlatitat.nextchapter.data.parseDate
import com.dudlatitat.nextchapter.data.prettyDate
import com.dudlatitat.nextchapter.data.savingsProgress
import com.dudlatitat.nextchapter.data.withNextTripDate
import com.dudlatitat.nextchapter.ui.components.Bar
import com.dudlatitat.nextchapter.ui.components.Centered
import com.dudlatitat.nextchapter.ui.components.Collapsible
import com.dudlatitat.nextchapter.ui.components.ColorTile
import com.dudlatitat.nextchapter.ui.components.Fact
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.Glyph
import com.dudlatitat.nextchapter.ui.components.GoChip
import com.dudlatitat.nextchapter.ui.components.HeroCard
import com.dudlatitat.nextchapter.ui.components.IconBadge
import com.dudlatitat.nextchapter.ui.components.Pill
import com.dudlatitat.nextchapter.ui.components.ProgressRing
import com.dudlatitat.nextchapter.ui.components.RoadStrip
import com.dudlatitat.nextchapter.ui.components.SecondaryButton
import com.dudlatitat.nextchapter.ui.components.SectionLabel
import com.dudlatitat.nextchapter.ui.components.SubNav
import com.dudlatitat.nextchapter.ui.components.TabHeader
import com.dudlatitat.nextchapter.ui.components.isWide
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Space
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale

private enum class DateField { MOVE, TRIP }

@Composable
fun MoveScreen(state: AppState, vm: MainViewModel) {
    val pageState = rememberSaveable { mutableStateOf<String?>(null) }
    var page by pageState
    SubNav(page, isRoot = { it == null }, label = "move") { p ->
        when (p) {
            "flights" -> FlightsScreen(state, vm, onBack = { page = null })
            "money" -> MoneyScreen(state, vm, onBack = { page = null })
            "packing" -> PackingScreen(state, vm, onBack = { page = null })
            else -> MoveHome(state, vm, pageState)
        }
    }
}

@Composable
private fun MoveHome(state: AppState, vm: MainViewModel, pageState: MutableState<String?>) {
    var page by pageState
    var picking by remember { mutableStateOf<DateField?>(null) }
    var editingMoney by remember { mutableStateOf(false) }
    var addingTask by remember { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<MoveTask?>(null) }
    var subTab by rememberSaveable { mutableIntStateOf(0) } // 0 = Plan, 1 = Flights, 2 = Money, 3 = Pack
    var passFlipped by remember { mutableStateOf(false) }
    val wide = isWide()
    val nav = LocalAppNav.current

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = if (wide) Space.xl else Space.dockClear),
        verticalArrangement = Arrangement.spacedBy(Space.card),
    ) {
        // Full-Bleed Magenta-Indigo Boarding Stage + True 3D Spring-Flipping Boarding Pass
        item {
            FullBleedHero(colors = listOf(Color(0xFFC72B6B), Color(0xFF7B33C9), Color(0xFF2E3FA8))) {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Chengdu Move", style = MaterialTheme.typography.headlineLarge, color = Color.White)
                        val target = state.herCity.trim().ifEmpty { "Chengdu · 成都" }
                        Text(target, style = MonoStyle.copy(fontSize = 12.sp), color = Color(0xFFFFE599))
                    }
                    HeaderCircleButton(nav.openSearch, onColor = true) { Icon(Icons.Rounded.Search, "Search", tint = Color.White) }
                    Spacer(Modifier.width(Space.s))
                    HeaderCircleButton(nav.openSettings, onColor = true) { Icon(Icons.Rounded.Settings, "Settings", tint = Color.White) }
                }

                Spacer(Modifier.height(Space.l))

                FlippingBoardingPass(
                    state = state,
                    flipped = passFlipped,
                    onFlip = { passFlipped = !passFlipped },
                    onPickTrip = { picking = DateField.TRIP },
                    onPickMove = { picking = DateField.MOVE },
                )

                Spacer(Modifier.height(Space.m))

                // Integrated 4-tab bar right on the hero
                val tabs = listOf("Plan", "Flights", "Money", "Pack")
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
                                .pressClick { subTab = idx }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (active) Color(0xFF43166B) else Color.White.copy(alpha = 0.86f),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        when (subTab) {
            // PLAN: Roadmap Checklist
            0 -> {
                val done = state.tasks.count { it.done }
                item {
                    Centered(if (wide) 980.dp else 760.dp) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = screenGutter()), verticalAlignment = Alignment.CenterVertically) {
                            SectionLabel(if (done == 0) "Move roadmap · ${state.tasks.size} steps" else "Move roadmap · $done/${state.tasks.size}", Modifier.weight(1f))
                            TextButton(onClick = { addingTask = true }) {
                                Icon(Icons.Rounded.Add, null, tint = Night.coral)
                                Spacer(Modifier.width(Space.xs))
                                Text("Add step", color = Night.coral)
                            }
                        }
                    }
                }
                val groups = (TaskGroups + state.tasks.map { it.group }).distinct().filter { g -> state.tasks.any { it.group == g } }
                groups.chunked(if (wide) 2 else 1).forEach { row ->
                    item(key = "g:${row.first()}") {
                        Centered(if (wide) 980.dp else 760.dp) {
                            Row(Modifier.padding(horizontal = screenGutter()), horizontalArrangement = Arrangement.spacedBy(Space.m)) {
                                row.forEach { group -> TaskGroupCard(group, state.tasks.filter { it.group == group }, vm, Modifier.weight(1f)) { deleting = it } }
                                if (row.size == 1 && wide) Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            // FLIGHTS: Trips + Live Fare Alerts Inline
            1 -> {
                item {
                    Centered(if (wide) 980.dp else 760.dp) {
                        Column(Modifier.padding(horizontal = screenGutter()), verticalArrangement = Arrangement.spacedBy(Space.m)) {
                            val bestFare = state.fares.filter { it.fits }.minByOrNull { it.price }
                            ColorTile(Night.rose, onClick = { page = "flights" }) {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Trips & Fare Watch", style = MaterialTheme.typography.titleLarge, color = Night.ink)
                                        Text(
                                            when {
                                                bestFare != null -> "Best fit seen: ${money(bestFare.price)} (${bestFare.airline})"
                                                state.alerts.isNotEmpty() -> "${state.alerts.size} active fare alert${if (state.alerts.size == 1) "" else "s"}"
                                                else -> "Track trips, prices & Google Flights alerts"
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Night.muted,
                                        )
                                    }
                                    GoChip("Open", Night.rose) { page = "flights" }
                                }
                            }
                            if (state.trips.isNotEmpty()) {
                                GlassCard {
                                    Text("Planned trips", style = MaterialTheme.typography.titleSmall, color = Night.ink)
                                    Spacer(Modifier.height(Space.s))
                                    state.trips.take(3).forEachIndexed { idx, tr ->
                                        if (idx > 0) HorizontalDivider(Modifier.padding(vertical = Space.s), color = Night.outline.copy(alpha = 0.35f))
                                        Row(Modifier.fillMaxWidth().pressClick { page = "flights" }, verticalAlignment = Alignment.CenterVertically) {
                                            Column(Modifier.weight(1f)) {
                                                Text(tr.airline.ifBlank { "Chengdu trip" }, style = MaterialTheme.typography.titleSmall, color = Night.ink)
                                                Text(
                                                    (prettyDate(tr.depart) ?: tr.depart) + (tr.returnDate?.let { " → ${prettyDate(it) ?: it}" } ?: ""),
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = Night.muted,
                                                )
                                            }
                                            val d = daysUntil(tr.depart)
                                            if (d != null && d >= 0) Text("${d}d", style = MonoStyle.copy(fontWeight = FontWeight.Bold), color = Night.rose)
                                        }
                                    }
                                }
                            }
                            if (state.flightTarget > 0) {
                                GlassCard {
                                    Text("Target fare: ${money(state.flightTarget)} or less round-trip", style = MaterialTheme.typography.bodyMedium, color = Night.sun)
                                }
                            }
                        }
                    }
                }
            }

            // MONEY: Savings Vault + 12-Month Glowing Runway + Yuan Converter
            2 -> {
                item {
                    Centered(if (wide) 980.dp else 760.dp) {
                        Box(Modifier.padding(horizontal = screenGutter())) {
                            GlassCard {
                                val yuan = Money.toYuan(state.saved.toDouble(), state.rate)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ProgressRing(state.savingsProgress(), 60.dp, Night.jade, stroke = 6.dp) {
                                        Text("${(state.savingsProgress() * 100).toInt()}%", style = MonoStyle, color = Night.ink)
                                    }
                                    Spacer(Modifier.width(Space.m))
                                    Column(Modifier.weight(1f)) {
                                        Text("Move savings", style = MaterialTheme.typography.labelMedium, color = Night.jade)
                                        Text(
                                            money(state.saved) + if (state.savingsGoal > 0) " / ${money(state.savingsGoal)}" else "",
                                            style = MaterialTheme.typography.titleLarge, color = Night.ink, maxLines = 1,
                                        )
                                        Text("≈ ¥${"%,d".format(Locale.US, yuan)} CNY", style = MonoStyle.copy(fontSize = 12.sp), color = Night.sun)
                                        perMonth(state)?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = Night.jade) }
                                    }
                                    IconButton(onClick = { editingMoney = true }) { Icon(Icons.Rounded.Edit, "Edit savings goal", tint = Night.muted) }
                                }
                                Spacer(Modifier.height(Space.m))
                                Row(horizontalArrangement = Arrangement.spacedBy(Space.s), verticalAlignment = Alignment.CenterVertically) {
                                    listOf(50, 100, 500).forEach { n ->
                                        Pill("+$$n", Night.jade, onClick = { vm.updatePlan { it.copy(saved = it.saved + n) } })
                                    }
                                }
                                HorizontalDivider(Modifier.padding(vertical = Space.m), color = Night.outline.copy(alpha = 0.4f))
                                Runway(
                                    state,
                                    onOpen = { page = "money" },
                                    onStarter = { vm.updatePlan { it.copy(budget = Seed.withStarterBudget(it.budget)) } },
                                )
                                Spacer(Modifier.height(Space.m))
                                SecondaryButton("Full budget & yuan converter →", onClick = { page = "money" }, modifier = Modifier.fillMaxWidth(), color = Night.jade)
                            }
                        }
                    }
                }
            }

            // PACK: Inline Checkable Packing List
            else -> {
                item {
                    Centered(if (wide) 980.dp else 760.dp) {
                        Box(Modifier.padding(horizontal = screenGutter())) {
                            val packed = state.packing.count { it.done }
                            GlassCard {
                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text("Packing list", style = MaterialTheme.typography.titleLarge, color = Night.ink)
                                        Text(
                                            if (state.packing.isEmpty()) "Add items for Chengdu" else "$packed of ${state.packing.size} packed",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = Night.muted,
                                        )
                                    }
                                    GoChip("Edit list", Night.sun) { page = "packing" }
                                }
                                if (state.packing.isNotEmpty()) {
                                    Spacer(Modifier.height(Space.m))
                                    state.packing.take(10).forEach { item ->
                                        Row(
                                            Modifier
                                                .fillMaxWidth()
                                                .pressClick { vm.togglePack(item) }
                                                .padding(vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(if (item.done) Night.sun else Color.Transparent)
                                                    .border(2.dp, if (item.done) Night.sun else Night.outline, CircleShape),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                if (item.done) Icon(Icons.Rounded.Check, null, tint = Night.onSun, modifier = Modifier.size(14.dp))
                                            }
                                            Spacer(Modifier.width(Space.m))
                                            Text(
                                                item.title,
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = if (item.done) Night.muted else Night.ink,
                                                textDecoration = if (item.done) TextDecoration.LineThrough else null,
                                            )
                                        }
                                    }
                                    if (state.packing.size > 10) {
                                        TextButton(onClick = { page = "packing" }) {
                                            Text("See all ${state.packing.size} items →", color = Night.sun)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    picking?.let { field ->
        PickDate(
            initial = if (field == DateField.MOVE) state.moveDate else state.nextTripDate(),
            onDismiss = { picking = null },
            onPick = { iso ->
                vm.updatePlan { if (field == DateField.MOVE) it.copy(moveDate = iso) else it.withNextTripDate(iso) }
                picking = null
            },
        )
    }
    if (editingMoney) MoneyDialog(state, onDismiss = { editingMoney = false }) { goal, saved, flight ->
        vm.updatePlan { it.copy(savingsGoal = goal, saved = saved, flightTarget = flight) }
        editingMoney = false
    }
    if (addingTask) AddTaskDialog(onDismiss = { addingTask = false }) { title, group -> vm.addTask(title, group); addingTask = false }
    deleting?.let { task ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            containerColor = Night.sheet,
            title = { Text("Remove step?") },
            text = { Text(task.title) },
            confirmButton = { TextButton(onClick = { vm.deleteTask(task); deleting = null }) { Text("Remove", color = Night.coral) } },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("Keep") } },
        )
    }
}

/**
 * True 3D Spring-Flipping Flighty Boarding Pass with BlendMode.Clear Transparent Cutout Notches:
 * Front = Next Visit Boarding Pass (HOME -> TFU flight arc, perforated cutouts, days left + runway)
 * Back = Permanent Move Passport (Readiness stamps + Chengdu purchasing power in yuan/months)
 */
@Composable
private fun FlippingBoardingPass(
    state: AppState,
    flipped: Boolean,
    onFlip: () -> Unit,
    onPickTrip: () -> Unit,
    onPickMove: () -> Unit,
) {
    val tripDays = daysUntil(state.nextTripDate())
    val moveDays = daysUntil(state.moveDate)
    val monthly = state.budget.sumOf { it.rmb }
    val runwayMonths = if (monthly > 0 && state.saved > 0) Money.monthsCovered(state.saved, state.rate, monthly) else 0.0
    val shape = RoundedCornerShape(28.dp)
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 320f),
        label = "passFlip3D",
    )
    val isBack = rotation > 90f

    Box(
        Modifier
            .fillMaxWidth()
            .graphicsLayer {
                rotationY = rotation
                cameraDistance = 14f * density
                compositingStrategy = CompositingStrategy.Offscreen
            }
            .clip(shape)
            .background(
                if (isBack) Brush.linearGradient(listOf(Color(0xFF1E295E), Color(0xFF3E2A8A)))
                else Brush.linearGradient(listOf(Color(0xFF191D33), Color(0xFF28204B))),
            )
            .border(1.dp, Color.White.copy(alpha = 0.22f), shape)
            .pressClick(onClick = onFlip),
    ) {
        // Real transparent ticket-notch cutouts using BlendMode.Clear
        Canvas(Modifier.matchParentSize()) {
            val cy = size.height * 0.57f
            val r = 12.dp.toPx()
            drawCircle(Color.Black, radius = r, center = Offset(0f, cy), blendMode = BlendMode.Clear)
            drawCircle(Color.Black, radius = r, center = Offset(size.width, cy), blendMode = BlendMode.Clear)
            drawLine(
                color = Color.White.copy(alpha = 0.28f),
                start = Offset(r + 10.dp.toPx(), cy),
                end = Offset(size.width - r - 10.dp.toPx(), cy),
                strokeWidth = 1.5.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
            )
        }

        // Counter-rotate back face by 180 deg so text reads forward
        Box(
            Modifier
                .fillMaxWidth()
                .graphicsLayer { rotationY = if (isBack) 180f else 0f },
        ) {
            if (!isBack) {
                Column(Modifier.fillMaxWidth().padding(Space.x)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("BOARDING PASS · TAP TO FLIP", style = MonoStyle.copy(fontSize = 10.5.sp, letterSpacing = 1.sp), color = Color.White.copy(alpha = 0.78f))
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .pressClick(onClick = onPickMove)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(
                                moveDays?.takeIf { it >= 0 }?.let { "MOVE ${it}D" } ?: "SET MOVE",
                                style = MonoStyle.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold),
                                color = Color(0xFFFFD166),
                            )
                        }
                    }
                    Spacer(Modifier.height(Space.m))
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Column {
                            Text("HOME", style = MonoStyle.copy(fontSize = 28.sp, fontWeight = FontWeight.Black), color = Color.White)
                            Text("Departure", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.72f))
                        }
                        Column(Modifier.weight(1f).padding(horizontal = Space.m), horizontalAlignment = Alignment.CenterHorizontally) {
                            Canvas(Modifier.fillMaxWidth().height(26.dp)) {
                                val p = Path().apply {
                                    moveTo(6f, size.height - 4f)
                                    quadraticTo(size.width * 0.5f, -6f, size.width - 6f, size.height - 4f)
                                }
                                drawPath(
                                    p, Color.White.copy(alpha = 0.65f),
                                    style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f))),
                                )
                                drawCircle(Color(0xFFFFD166), radius = 4.5.dp.toPx(), center = Offset(size.width * 0.5f, 8f))
                            }
                            Text("✈ CHENGDU", style = MonoStyle.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = Color(0xFFFF82B2))
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("TFU", style = MonoStyle.copy(fontSize = 28.sp, fontWeight = FontWeight.Black), color = Color.White)
                            Text(state.herCity.trim().ifEmpty { "Sichuan" }, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.72f))
                        }
                    }

                    Spacer(Modifier.height(Space.xl))

                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                        Column(Modifier.pressClick(onClick = onPickTrip)) {
                            Text("Countdown · tap date", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.72f))
                            Text(
                                tripDays?.takeIf { it >= 0 }?.let { "$it days" } ?: "Set trip date",
                                style = MonoStyle.copy(fontSize = 23.sp, fontWeight = FontWeight.Black),
                                color = Color.White,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Runway funded", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.72f))
                            Text(
                                if (runwayMonths > 0) "%.1f / 12 mo".format(Locale.US, runwayMonths) else money(state.saved),
                                style = MonoStyle.copy(fontSize = 21.sp, fontWeight = FontWeight.Black),
                                color = Color(0xFFFFD166),
                            )
                        }
                    }
                }
            } else {
                val yuan = Money.toYuan(state.saved.toDouble(), state.rate)
                val aplusReady = APlus.readyPct(state)
                val tasksDone = state.tasks.count { it.done }
                val knownZh = state.cards.count { it.isKnown }
                Column(Modifier.fillMaxWidth().padding(Space.x)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("MOVE PASSPORT · TAP TO FLIP", style = MonoStyle.copy(fontSize = 10.5.sp, letterSpacing = 1.sp), color = Color(0xFFFFD166))
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .pressClick(onClick = onPickMove)
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                        ) {
                            Text(prettyDate(state.moveDate) ?: "Set date", style = MonoStyle.copy(fontSize = 10.5.sp, fontWeight = FontWeight.Bold), color = Color.White)
                        }
                    }
                    Spacer(Modifier.height(Space.m))
                    Text(
                        moveDays?.takeIf { it >= 0 }?.let { "${friendlySpan(it)} to Chengdu" } ?: "Set your target move date",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                    )
                    Text(
                        "${money(state.saved)} = ¥${"%,d".format(Locale.US, yuan)}" +
                            if (runwayMonths > 0) " · %.1f months of life in Chengdu".format(Locale.US, runwayMonths) else "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                    Spacer(Modifier.height(Space.xl))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        PassportStamp("A+", "$aplusReady%")
                        PassportStamp("CHINESE", "$knownZh")
                        PassportStamp("STEPS", "$tasksDone/${state.tasks.size}")
                        PassportStamp("RUNWAY", if (runwayMonths > 0) "%.0fmo".format(Locale.US, runwayMonths) else "—")
                    }
                }
            }
        }
    }
}

@Composable
private fun PassportStamp(label: String, value: String) {
    Column(
        Modifier
            .clip(RoundedCornerShape(14.dp))
            .background(Color.White.copy(alpha = 0.14f))
            .border(1.dp, Color.White.copy(alpha = 0.30f), RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 7.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(value, style = MonoStyle.copy(fontSize = 14.sp, fontWeight = FontWeight.Black), color = Color.White)
        Text(label, style = MonoStyle.copy(fontSize = 9.5.sp), color = Color(0xFFFFD166))
    }
}

private fun perMonth(state: AppState): String? {
    val days = daysUntil(state.moveDate) ?: return null
    val each = Money.savePerMonth(state.savingsGoal, state.saved, days) ?: return null
    return "Save ${money(each)}/month to make it"
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PickDate(initial: String?, onDismiss: () -> Unit, onPick: (String?) -> Unit) {
    val start = (parseDate(initial) ?: LocalDate.now().plusMonths(1)).atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
    val picker = rememberDatePickerState(initialSelectedDateMillis = start)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = {
                val ms = picker.selectedDateMillis
                onPick(ms?.let { Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate().toString() })
            }) { Text("Save", color = Night.sun) }
        },
        dismissButton = {
            Row {
                if (initial != null) TextButton(onClick = { onPick(null) }) { Text("Clear", color = Night.coral) }
                TextButton(onClick = onDismiss) { Text("Cancel") }
            }
        },
    ) { DatePicker(picker) }
}

@Composable
private fun MoneyDialog(state: AppState, onDismiss: () -> Unit, onSave: (Int, Int, Int) -> Unit) {
    var goal by remember { mutableStateOf(if (state.savingsGoal > 0) state.savingsGoal.toString() else "") }
    var saved by remember { mutableStateOf(if (state.saved > 0) state.saved.toString() else "") }
    var flight by remember { mutableStateOf(if (state.flightTarget > 0) state.flightTarget.toString() else "") }
    fun num(s: String) = s.filter { it.isDigit() }.take(9).toIntOrNull() ?: 0
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Night.sheet,
        title = { Text("Money plan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
                val digits = KeyboardOptions(keyboardType = KeyboardType.Number)
                OutlinedTextField(goal, { goal = it }, label = { Text("Savings goal ($)") }, singleLine = true, keyboardOptions = digits)
                OutlinedTextField(saved, { saved = it }, label = { Text("Saved so far ($)") }, singleLine = true, keyboardOptions = digits)
                OutlinedTextField(flight, { flight = it }, label = { Text("Flight price target ($)") }, singleLine = true, keyboardOptions = digits)
            }
        },
        confirmButton = { TextButton(onClick = { onSave(num(goal), num(saved), num(flight)) }) { Text("Save", color = Night.sun) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun AddTaskDialog(onDismiss: () -> Unit, onAdd: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var group by remember { mutableStateOf(TaskGroups.first()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Night.sheet,
        title = { Text("Add a step") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
                OutlinedTextField(title, { title = it }, label = { Text("What needs doing?") })
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    TaskGroups.take(2).forEach { g -> FilterChip(selected = group == g, onClick = { group = g }, label = { Text(g) }) }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    TaskGroups.drop(2).forEach { g -> FilterChip(selected = group == g, onClick = { group = g }, label = { Text(g) }) }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onAdd(title, group) }, enabled = title.isNotBlank()) { Text("Add", color = Night.sun) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TaskGroupCard(group: String, tasks: List<MoveTask>, vm: MainViewModel, modifier: Modifier, onDelete: (MoveTask) -> Unit) {
    val done = tasks.count { it.done }
    val next = tasks.firstOrNull { !it.done }
    Collapsible(
        "move.group.$group",
        if (done == 0) "$group · ${tasks.size} steps" else "$group · $done/${tasks.size}",
        modifier,
        summary = next?.let { "Next: ${it.title}" } ?: "All done ✓",
    ) {
        Bar(done.toFloat() / tasks.size, Night.sun)
        Spacer(Modifier.height(Space.s))
        tasks.forEach { task ->
            Row(
                Modifier.fillMaxWidth().combinedClickable(onClick = { vm.toggleTask(task) }, onLongClick = { onDelete(task) }),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(
                    checked = task.done, onCheckedChange = { vm.toggleTask(task) },
                    colors = CheckboxDefaults.colors(checkedColor = Night.jade, uncheckedColor = Night.muted, checkmarkColor = Night.onSun),
                )
                Column(Modifier.weight(1f)) {
                    Text(
                        task.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (task.done) Night.muted else Night.ink,
                        textDecoration = if (task.done) TextDecoration.LineThrough else null,
                    )
                    Paperwork.label(task, vm.state.value.moveDate)?.let { l ->
                        Text(l, style = MonoStyle, color = if (l == "start now") Night.sun else Night.muted)
                    }
                    if (task.id in Career.linkedTasks) {
                        Text("Linked to the Life tab", style = MaterialTheme.typography.labelSmall, color = Night.violet)
                    }
                }
                IconButton(onClick = { onDelete(task) }) {
                    Icon(Icons.Rounded.Close, "Remove ${task.title}", tint = Night.muted.copy(alpha = 0.7f))
                }
            }
        }
    }
}

@Composable
private fun Countdown(state: AppState, onTrip: () -> Unit, onMove: () -> Unit) {
    val trip = daysUntil(state.nextTripDate())?.takeIf { it >= 0 }
    val move = daysUntil(state.moveDate)?.takeIf { it >= 0 }
    HeroCard(accent = Night.rose) {
        Text("NEXT TRIP · 下次见面", style = MonoStyle.copy(fontSize = 11.sp, letterSpacing = 1.2.sp), color = Night.rose)
        Spacer(Modifier.height(Space.xs))
        Column(Modifier.pressClick(onClick = onTrip)) {
            if (trip != null) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(friendlySpan(trip), style = MaterialTheme.typography.displayMedium, color = Night.ink)
                    Spacer(Modifier.width(Space.s))
                    Text("to 成都 ✈", style = MaterialTheme.typography.titleMedium, color = Night.sun, modifier = Modifier.padding(bottom = 6.dp))
                }
                prettyDate(state.nextTripDate())?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Night.muted) }
            } else {
                Text("Set your next trip ✈", style = MaterialTheme.typography.titleLarge, color = Night.rose)
            }
        }
        Spacer(Modifier.height(Space.l))
        RoadStrip(state)
        Spacer(Modifier.height(Space.s))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Today", style = MaterialTheme.typography.labelMedium, color = Night.muted, modifier = Modifier.weight(1f))
            Text(
                if (move != null) "搬家 · ${prettyDate(state.moveDate)}" else "Set the move date",
                style = MaterialTheme.typography.labelLarge, color = Night.sun,
                modifier = Modifier.pressClick(onClick = onMove).padding(vertical = 6.dp),
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Runway(state: AppState, onOpen: () -> Unit, onStarter: () -> Unit = {}) {
    val monthly = state.budget.sumOf { it.rmb }
    Column(Modifier.fillMaxWidth().pressClick(haptic = false, onClick = onOpen)) {
        Text("LIFE THERE · 生活费", style = MonoStyle.copy(fontSize = 10.5.sp, letterSpacing = 1.sp), color = Night.muted)
        if (monthly <= 0) {
            Text("Start from a rough Sichuan monthly budget and make it yours.", style = MaterialTheme.typography.bodyMedium, color = Night.ink)
            Spacer(Modifier.height(Space.s))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s), verticalArrangement = Arrangement.spacedBy(Space.xs)) {
                GoChip("Use a starter month", Night.jade, onStarter)
                SecondaryButton("Enter my own", onOpen)
            }
            return@Column
        }
        if (state.saved <= 0) {
            Text("Add what you've saved above to light the lanterns.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
            return@Column
        }
        val months = Money.monthsCovered(state.saved, state.rate, monthly)
        Text(
            if (months >= 12) "Over a year of life there ✨" else "≈ ${"%.1f".format(Locale.US, months)} months of life there",
            style = MaterialTheme.typography.titleMedium, color = Night.ink,
        )
        Spacer(Modifier.height(Space.s))
        Row(horizontalArrangement = Arrangement.spacedBy(Space.xs), verticalAlignment = Alignment.Bottom) {
            Money.runway(months).forEachIndexed { i, f ->
                val lit by animateFloatAsState(f, tween(500, delayMillis = i * 50), label = "lantern")
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.size(18.dp, 26.dp).clip(RoundedCornerShape(8.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        Night.sun.copy(alpha = 0.14f + 0.80f * lit),
                                        Night.coral.copy(alpha = 0.12f + 0.78f * lit),
                                    ),
                                ),
                            ),
                    )
                    Text("${i + 1}", style = MonoStyle.copy(fontSize = 10.sp), color = if (lit > 0.5f) Night.ink else Night.muted)
                }
            }
        }
        Text("${yuan(monthly)} a month · ${money(state.saved)} saved", style = MaterialTheme.typography.labelSmall, color = Night.muted)
    }
}
