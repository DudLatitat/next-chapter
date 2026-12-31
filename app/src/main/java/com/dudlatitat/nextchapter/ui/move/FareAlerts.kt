package com.dudlatitat.nextchapter.ui.move

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.FareAlert
import com.dudlatitat.nextchapter.data.SafeLinks
import com.dudlatitat.nextchapter.data.money
import com.dudlatitat.nextchapter.data.parseDate
import com.dudlatitat.nextchapter.data.prettyDate
import com.dudlatitat.nextchapter.notify.FareWatch
import com.dudlatitat.nextchapter.ui.components.Collapsible
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.HapticKind
import com.dudlatitat.nextchapter.ui.components.LocalFeedback
import com.dudlatitat.nextchapter.ui.components.Pill
import com.dudlatitat.nextchapter.ui.components.StickyFooterCta
import com.dudlatitat.nextchapter.ui.components.SubHeader
import com.dudlatitat.nextchapter.ui.components.readable
import com.dudlatitat.nextchapter.ui.components.rememberHaptic
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Radius
import com.dudlatitat.nextchapter.ui.theme.Space
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Date

private fun shortDate(iso: String) = parseDate(iso)?.format(DateTimeFormatter.ofPattern("MMM d")) ?: iso

/** Fare alerts + collapsible manual fare log in one place. */
@Composable
fun FareAlertsCard(
    state: AppState,
    vm: MainViewModel,
    onOpen: (FareAlert) -> Unit,
    onNewAlert: (FareAlert) -> Unit,
    onLogPrice: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val feedback = LocalFeedback.current
    val haptic = rememberHaptic()
    var hasKey by remember { mutableStateOf(FareWatch.key(context) != null) }
    var editingKey by remember { mutableStateOf(false) }
    var checking by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf<String?>(null) }
    var perDay by remember { mutableIntStateOf(FareWatch.perDay(context)) }
    val used = remember(state.fares.size, state.fareLog.size) { FareWatch.usedThisMonth(context) }
    val askNotify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {}

    fun newAlert() = FareAlert(
        id = "alert:${System.currentTimeMillis()}",
        departStart = (parseDate(state.tripDate) ?: LocalDate.now().plusMonths(2)).minusDays(4).toString(),
        departEnd = (parseDate(state.tripDate) ?: LocalDate.now().plusMonths(2)).plusDays(4).toString(),
        maxPrice = if (state.flightTarget > 0) state.flightTarget else 750,
    )

    Column(verticalArrangement = Arrangement.spacedBy(Space.card)) {
        GlassCard(highlight = true) {
            Text("Fare alerts", style = MaterialTheme.typography.titleMedium, color = Night.ink)
            Text(
                "Checks Google Flights twice a day ($perDay searches) and notifies you when a fare fits",
                style = MaterialTheme.typography.bodySmall, color = Night.muted,
            )
            if (!hasKey) {
                Spacer(Modifier.height(Space.s))
                Text(
                    "One-time setup: create a free SerpApi account, copy your API key, and paste it here. Stored encrypted on this phone.",
                    style = MaterialTheme.typography.bodyMedium, color = Night.ink,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Space.m), modifier = Modifier.padding(top = Space.s)) {
                    OutlinedButton(onClick = {
                        val url = "https://serpapi.com/users/sign_up"
                        if (SafeLinks.isSafeExternalUrl(url)) {
                            try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                        }
                    }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Sign up", color = Night.sun, maxLines = 1) }
                    OutlinedButton(onClick = { editingKey = true }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("Paste key", color = Night.sun, maxLines = 1) }
                }
            } else {
                state.alerts.forEach { a ->
                    Spacer(Modifier.height(Space.m))
                    AlertRow(state, a, onEdit = { onOpen(a) }, onToggle = { vm.saveAlert(a.copy(enabled = !a.enabled)) })
                }
                Spacer(Modifier.height(Space.s))
                Row(horizontalArrangement = Arrangement.spacedBy(Space.m)) {
                    OutlinedButton(onClick = {
                        if (Build.VERSION.SDK_INT >= 33 && ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                            askNotify.launch(Manifest.permission.POST_NOTIFICATIONS)
                        }
                        onNewAlert(newAlert())
                    }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) { Text("+ New alert", color = Night.sun, maxLines = 1) }
                    if (state.alerts.any { it.enabled }) OutlinedButton(
                        onClick = { scope.launch { checking = true; status = FareWatch.checkAll(context); checking = false } },
                        enabled = !checking, modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                    ) { Text(if (checking) "Checking…" else "Check now", color = Night.sun, maxLines = 1) }
                }
                status?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = Night.ink, modifier = Modifier.padding(top = Space.s)) }
                Spacer(Modifier.height(Space.s))
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    Text("Searches a day:", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                    listOf(2, 4, 6, 8).forEach { n ->
                        FilterChip(
                            selected = perDay == n,
                            onClick = { haptic(HapticKind.Select); perDay = n; FareWatch.setPerDay(context, n) },
                            label = { Text("$n", maxLines = 1, softWrap = false) },
                            modifier = Modifier.widthIn(min = 44.dp),
                        )
                    }
                }
                Text(
                    "$used of ${FareWatch.MONTHLY_FREE} free searches used this month · about ${perDay * 30}/mo at this pace (keeps 30 for Check now).",
                    style = MaterialTheme.typography.bodySmall, color = if (used > 220) Night.sun else Night.muted,
                )
                TextButton(onClick = { editingKey = true }) { Text("Change API key", color = Night.muted) }
            }
        }

        // Merged Price Tracker: collapsible log of manually seen fares with visible delete + Undo.
        val low = state.prices.minByOrNull { it.price }
        val priceSummary = buildString {
            if (state.flightTarget > 0) append("Target ${money(state.flightTarget)}")
            if (low != null) append(if (isEmpty()) "" else " · ").append("lowest ${money(low.price)}")
            if (isEmpty()) append("Log fares you see by hand")
        }
        Collapsible("move.prices", "Fares you've seen", summary = priceSummary) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    if (state.prices.isEmpty()) "Spot-check prices as you browse." else "${state.prices.size} logged",
                    style = MaterialTheme.typography.bodySmall, color = Night.muted, modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onLogPrice) { Text("+ Log fare", color = Night.sun) }
            }
            val recent = state.prices.takeLast(30)
            if (recent.size >= 2) PriceChart(recent.map { it.price }, state.flightTarget)
            val latest = state.prices.lastOrNull()
            if (latest != null && state.flightTarget > 0) {
                Text(
                    if (latest.price <= state.flightTarget) "Latest fare is at or under your target." else "Latest is ${money(latest.price - state.flightTarget)} over target",
                    style = MaterialTheme.typography.bodyMedium, color = if (latest.price <= state.flightTarget) Night.jade else Night.muted,
                )
            }
            state.prices.takeLast(6).reversed().forEach { p ->
                Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(prettyDate(p.day) ?: p.day, style = MaterialTheme.typography.bodyMedium, color = Night.ink)
                        if (p.source.isNotBlank()) Text(p.source, style = MaterialTheme.typography.bodySmall, color = Night.muted)
                    }
                    Text(money(p.price), style = MaterialTheme.typography.titleSmall, color = Night.ink)
                    IconButton(onClick = {
                        haptic(HapticKind.Tap)
                        vm.deletePrice(p)
                        feedback?.showUndo("Removed ${money(p.price)}") { vm.restorePrice(p) }
                    }) {
                        Icon(Icons.Rounded.Close, "Remove fare", tint = Night.muted)
                    }
                }
            }
        }
    }

    if (editingKey) {
        var key by remember { mutableStateOf(FareWatch.key(context) ?: "") }
        AlertDialog(
            onDismissRequest = { editingKey = false },
            containerColor = Night.ground1,
            title = { Text("SerpApi key") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
                    Text("Find it on serpapi.com → Dashboard → Your Private API Key.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                    OutlinedTextField(key, { key = it.trim() }, singleLine = true, label = { Text("API key") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    FareWatch.setKey(context, key)
                    hasKey = key.isNotBlank()
                    editingKey = false
                    feedback?.show(if (hasKey) "API key saved" else "API key cleared")
                }) { Text("Save", color = Night.sun) }
            },
            dismissButton = { TextButton(onClick = { editingKey = false }) { Text("Cancel") } },
        )
    }
}

@Composable
private fun AlertRow(state: AppState, a: FareAlert, onEdit: () -> Unit, onToggle: () -> Unit) {
    val context = LocalContext.current
    val found = state.fares.filter { it.alertId == a.id }
    val bestFit = found.filter { it.fits }.minByOrNull { it.price }
    val cheapest = found.minByOrNull { it.price }
    GlassCard(onClick = onEdit) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("${a.from} → ${a.to.replace(",", "/")}", style = MaterialTheme.typography.titleSmall, color = Night.ink)
                Text(
                    "Leave ${shortDate(a.departStart)}–${shortDate(a.departEnd)}" + dayList(a.departDays, " on ") + " · stay ${a.minDays}–${a.maxDays} days" + dayList(a.returnDays, " · home on "),
                    style = MaterialTheme.typography.bodySmall, color = Night.muted,
                )
                Text(
                    listOfNotNull(
                        "≤ ${money(a.maxPrice)}",
                        when (a.maxStops) { -1 -> null; 0 -> "nonstop"; else -> "≤ ${a.maxStops} stop${if (a.maxStops > 1) "s" else ""}" },
                        if (a.maxHours > 0) "≤ ${a.maxHours}h each way" else null,
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall, color = Night.muted,
                )
            }
            Switch(a.enabled, { onToggle() }, colors = SwitchDefaults.colors(checkedTrackColor = Night.sun))
        }
        Spacer(Modifier.height(Space.s))
        when {
            bestFit != null -> Pill("Best match ${money(bestFit.price)} · ${shortDate(bestFit.depart)}–${shortDate(bestFit.returnDate)}", Night.jade)
            cheapest != null -> Pill("Cheapest seen ${money(cheapest.price)} · none fit yet", Night.sun)
            else -> Pill("Not checked yet", Night.muted)
        }
        val pairs = FareWatch.pairs(a).size
        Text(
            (if (a.lastChecked > 0) "Last checked ${DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT).format(Date(a.lastChecked))} · " else "") +
                "sweeps $pairs date pairs every ${FareWatch.daysToCover(context, a)} days",
            style = MaterialTheme.typography.labelSmall, color = Night.muted, modifier = Modifier.padding(top = Space.xs),
        )
    }
}

/** Full pushed screen for creating or editing a fare alert (depth-1 date pickers, sticky Save CTA). */
@Composable
fun EditFareAlertScreen(
    alert: FareAlert,
    isNew: Boolean,
    onBack: () -> Unit,
    onSave: (FareAlert) -> Unit,
    onDelete: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val haptic = rememberHaptic()
    var a by remember(alert.id) { mutableStateOf(alert) }
    var picking by remember { mutableStateOf<String?>(null) }
    var price by remember(alert.id) { mutableStateOf(alert.maxPrice.toString()) }
    var minD by remember(alert.id) { mutableStateOf(alert.minDays.toString()) }
    var maxD by remember(alert.id) { mutableStateOf(alert.maxDays.toString()) }
    var hours by remember(alert.id) { mutableStateOf(if (alert.maxHours > 0) alert.maxHours.toString() else "") }
    var confirmDelete by remember { mutableStateOf(false) }
    val digits = KeyboardOptions(keyboardType = KeyboardType.Number)

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().readable().verticalScroll(rememberScrollState())
                .padding(horizontal = screenGutter(), vertical = Space.m),
            verticalArrangement = Arrangement.spacedBy(Space.m),
        ) {
            SubHeader(if (isNew) "New fare alert" else "Edit fare alert", onBack = onBack, zh = "降价提醒", handleBack = false)
            GlassCard {
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    OutlinedTextField(
                        a.from, { a = a.copy(from = it.uppercase().filter { c -> c.isLetter() || c == ',' }) },
                        label = { Text("From") }, singleLine = true, modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        a.to, { a = a.copy(to = it.uppercase().filter { c -> c.isLetter() || c == ',' }) },
                        label = { Text("To") }, singleLine = true, modifier = Modifier.weight(1f),
                    )
                }
                Text("CTU and TFU are both Chengdu airports.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                Spacer(Modifier.height(Space.xs))
                Text("Leave between", style = MaterialTheme.typography.labelMedium, color = Night.muted)
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    OutlinedButton(onClick = { picking = "start" }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text(prettyDate(a.departStart) ?: "Pick start", color = Night.sun, maxLines = 1)
                    }
                    OutlinedButton(onClick = { picking = "end" }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                        Text(prettyDate(a.departEnd) ?: "Pick end", color = Night.sun, maxLines = 1)
                    }
                }
                WeekdayPicker("Only leave on", a.departDays) { a = a.copy(departDays = it) }
                WeekdayPicker("Only fly home on", a.returnDays) { a = a.copy(returnDays = it) }
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    OutlinedTextField(minD, { minD = it.filter(Char::isDigit).take(2) }, label = { Text("Stay min (days)") }, singleLine = true, keyboardOptions = digits, modifier = Modifier.weight(1f))
                    OutlinedTextField(maxD, { maxD = it.filter(Char::isDigit).take(2) }, label = { Text("Stay max") }, singleLine = true, keyboardOptions = digits, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(price, { price = it.filter(Char::isDigit).take(5) }, label = { Text("Max round-trip price ($)") }, singleLine = true, keyboardOptions = digits, modifier = Modifier.fillMaxWidth())
                Text("Stops each way", style = MaterialTheme.typography.labelMedium, color = Night.muted)
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    listOf(0 to "Nonstop", 1 to "≤ 1", 2 to "≤ 2", -1 to "Any").forEach { (v, l) ->
                        FilterChip(selected = a.maxStops == v, onClick = { haptic(HapticKind.Select); a = a.copy(maxStops = v) }, label = { Text(l) })
                    }
                }
                OutlinedTextField(hours, { hours = it.filter(Char::isDigit).take(2) }, label = { Text("Max travel time each way (hours, optional)") }, singleLine = true, keyboardOptions = digits, modifier = Modifier.fillMaxWidth())
            }
            if (!isNew) {
                if (!confirmDelete) {
                    TextButton(onClick = { confirmDelete = true }) { Text("Delete alert", color = Night.coral) }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.s), verticalAlignment = Alignment.CenterVertically) {
                        Text("Delete this alert and its saved fares?", style = MaterialTheme.typography.bodySmall, color = Night.coral, modifier = Modifier.weight(1f))
                        TextButton(onClick = { confirmDelete = false }) { Text("Keep", color = Night.muted) }
                        TextButton(onClick = { haptic(HapticKind.Warning); onDelete() }) { Text("Confirm delete", color = Night.coral) }
                    }
                }
            }
            Spacer(Modifier.height(Space.m))
        }
        StickyFooterCta(
            text = "Save alert",
            enabled = a.from.isNotBlank() && a.to.isNotBlank(),
            onClick = {
                val lo = minD.toIntOrNull()?.coerceIn(1, 90) ?: 12
                val hi = (maxD.toIntOrNull() ?: lo).coerceIn(lo, 90)
                val start = parseDate(a.departStart)
                val end = parseDate(a.departEnd)
                val fixed = if (start != null && end != null && end.isBefore(start)) a.copy(departEnd = a.departStart) else a
                onSave(fixed.copy(minDays = lo, maxDays = hi, maxPrice = price.toIntOrNull() ?: 750, maxHours = hours.toIntOrNull() ?: 0, cursor = 0))
            },
        )
    }

    picking?.let { which ->
        PickDate(
            initial = if (which == "start") a.departStart else a.departEnd,
            onDismiss = { picking = null },
            onPick = { iso ->
                if (iso != null) a = if (which == "start") a.copy(departStart = iso) else a.copy(departEnd = iso)
                picking = null
            },
        )
    }
}

private val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

private fun dayList(days: List<Int>, prefix: String) =
    if (days.isEmpty() || days.size == 7) "" else prefix + days.sorted().joinToString("/") { dayNames[it - 1] }

/** Seven 48dp-tall day chips; none selected means any day. */
@Composable
private fun WeekdayPicker(label: String, days: List<Int>, onChange: (List<Int>) -> Unit) {
    val haptic = rememberHaptic()
    Column {
        Text(label + if (days.isEmpty()) " · any day" else "", style = MaterialTheme.typography.labelMedium, color = Night.muted)
        Row(Modifier.fillMaxWidth().padding(top = Space.xs), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
            (1..7).forEach { d ->
                val on = d in days
                Box(
                    Modifier.weight(1f).height(48.dp)
                        .clip(RoundedCornerShape(Radius.sm))
                        .background(if (on) Night.sun.copy(alpha = 0.25f) else Night.card)
                        .clickable { haptic(HapticKind.Select); onChange(if (on) days - d else (days + d).sorted()) },
                    contentAlignment = Alignment.Center,
                ) { Text(dayNames[d - 1].take(2), style = MaterialTheme.typography.labelMedium, color = if (on) Night.sun else Night.muted) }
            }
        }
    }
}
