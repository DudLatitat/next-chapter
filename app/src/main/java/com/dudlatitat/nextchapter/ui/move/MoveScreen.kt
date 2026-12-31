package com.dudlatitat.nextchapter.ui.move

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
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
    val wide = isWide()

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
            val facts = remember(state) { Status.move(state) }
            TabHeader(
                "Move", "搬家",
                facts.map { f -> Fact(f, onClick = if (f.endsWith("runway")) ({ page = "money" }) else null) },
                accent = Night.rose,
            )
        }

        item {
            Centered {
                Countdown(state, onTrip = { picking = DateField.TRIP }, onMove = { picking = DateField.MOVE })
            }
        }

        // 2x2 Color-Washed Bento Hub Grid: Flights, Money, Packing, Paperwork
        item {
            Centered {
                val packedDone = state.packing.count { it.done }
                val packSub = if (packedDone == 0) "${state.packing.size} to pack" else "$packedDone/${state.packing.size} packed"
                val nextPaper = Paperwork.next(state)
                val monthly = state.budget.sumOf { it.rmb }
                val moneySub = if (monthly > 0 && state.saved > 0) {
                    val m = Money.monthsCovered(state.saved, state.rate, monthly)
                    "%.1f mo runway".format(Locale.US, m)
                } else if (state.saved > 0) money(state.saved) else "Budget & yuan"
                val bestFare = state.fares.filter { it.fits }.minByOrNull { it.price }
                val flightSub = bestFare?.let { "Best ${money(it.price)}" }
                    ?: if (state.alerts.isNotEmpty()) "${state.alerts.size} alert${if (state.alerts.size == 1) "" else "s"}" else "Trips & alerts"

                Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                        ColorTile(Night.rose, Modifier.weight(1f), onClick = { page = "flights" }) {
                            IconBadge(Glyph.FLIGHTS, 36.dp)
                            Spacer(Modifier.height(Space.s))
                            Text("Flights", style = MaterialTheme.typography.titleSmall, color = Night.ink, maxLines = 1)
                            Text(flightSub, style = MaterialTheme.typography.bodySmall, color = Night.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        ColorTile(Night.jade, Modifier.weight(1f), onClick = { page = "money" }) {
                            IconBadge(Glyph.MONEY, 36.dp)
                            Spacer(Modifier.height(Space.s))
                            Text("Money", style = MaterialTheme.typography.titleSmall, color = Night.ink, maxLines = 1)
                            Text(moneySub, style = MaterialTheme.typography.bodySmall, color = Night.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                        ColorTile(Night.sun, Modifier.weight(1f), onClick = { page = "packing" }) {
                            IconBadge(Glyph.PACKING, 36.dp)
                            Spacer(Modifier.height(Space.s))
                            Text("Packing", style = MaterialTheme.typography.titleSmall, color = Night.ink, maxLines = 1)
                            Text(packSub, style = MaterialTheme.typography.bodySmall, color = Night.muted, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                        ColorTile(
                            Night.violet,
                            Modifier.weight(1f),
                            onClick = nextPaper?.let { t -> { vm.toggleTask(t) } },
                        ) {
                            IconBadge(Glyph.PAPERWORK, 36.dp)
                            Spacer(Modifier.height(Space.s))
                            Text("Paperwork", style = MaterialTheme.typography.titleSmall, color = Night.ink, maxLines = 1)
                            Text(
                                nextPaper?.title ?: "All clear ✓",
                                style = MaterialTheme.typography.bodySmall, color = if (nextPaper == null) Night.jade else Night.muted,
                                maxLines = 1, overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }
        }

        // Savings & 12 Glowing Lanterns Runway
        item {
            Centered {
                GlassCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ProgressRing(state.savingsProgress(), 56.dp, Night.jade, stroke = 6.dp) {
                            Text("${(state.savingsProgress() * 100).toInt()}%", style = MonoStyle, color = Night.ink)
                        }
                        Spacer(Modifier.width(Space.m))
                        Column(Modifier.weight(1f)) {
                            Text("SAVINGS · 存钱", style = MonoStyle.copy(fontSize = 10.5.sp, letterSpacing = 1.sp), color = Night.jade)
                            Text(
                                money(state.saved) + if (state.savingsGoal > 0) " of ${money(state.savingsGoal)}" else "",
                                style = MaterialTheme.typography.titleMedium, color = Night.ink, maxLines = 1,
                            )
                            if (state.savingsGoal > 0) perMonth(state)?.let { Text(it, style = MaterialTheme.typography.labelSmall, color = Night.jade) }
                            else Text("Set a savings goal", style = MaterialTheme.typography.labelSmall, color = Night.muted)
                        }
                        IconButton(onClick = { editingMoney = true }) { Icon(Icons.Rounded.Edit, "Edit savings goal", tint = Night.muted) }
                    }
                    Spacer(Modifier.height(Space.m))
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.s), verticalAlignment = Alignment.CenterVertically) {
                        listOf(50, 100, 500).forEach { n ->
                            Pill("+$$n", Night.jade, onClick = { vm.updatePlan { it.copy(saved = it.saved + n) } })
                        }
                    }
                    if (state.flightTarget > 0) Text(
                        "✈ Book LAX ⇄ CTU at ${money(state.flightTarget)} or less",
                        style = MaterialTheme.typography.labelMedium, color = Night.rose, modifier = Modifier.padding(top = Space.s),
                    )
                    HorizontalDivider(Modifier.padding(vertical = Space.m), color = Night.outline.copy(alpha = 0.4f))
                    Runway(
                        state,
                        onOpen = { page = "money" },
                        onStarter = { vm.updatePlan { it.copy(budget = Seed.withStarterBudget(it.budget)) } },
                    )
                }
            }
        }

        // Checklist
        val done = state.tasks.count { it.done }
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SectionLabel(if (done == 0) "Checklist · ${state.tasks.size} steps" else "Checklist · $done/${state.tasks.size}", Modifier.weight(1f))
                TextButton(onClick = { addingTask = true }) {
                    Icon(Icons.Rounded.Add, null, tint = Night.sun)
                    Spacer(Modifier.width(Space.xs))
                    Text("Add step", color = Night.sun)
                }
            }
        }
        val groups = (TaskGroups + state.tasks.map { it.group }).distinct().filter { g -> state.tasks.any { it.group == g } }
        groups.chunked(if (wide) 2 else 1).forEach { row ->
            item(key = "g:${row.first()}") {
                Row(horizontalArrangement = Arrangement.spacedBy(Space.m)) {
                    row.forEach { group -> TaskGroupCard(group, state.tasks.filter { it.group == group }, vm, Modifier.weight(1f)) { deleting = it } }
                    if (row.size == 1 && wide) Spacer(Modifier.weight(1f))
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
