package com.dudlatitat.nextchapter.ui.settings

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.SectionLabel
import com.dudlatitat.nextchapter.ui.theme.Night
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(state: AppState, vm: MainViewModel, onBack: () -> Unit) {
    var micTest by remember { mutableStateOf(false) }
    if (micTest) { MicTestScreen(vm, onBack = { micTest = false }); return }
    var onComputer by remember { mutableStateOf(false) }
    if (onComputer) { OnComputerScreen(vm, onBack = { onComputer = false }); return }
    // Settings is a front page of five sections; back from a section goes to the front page.
    var section by androidx.compose.runtime.saveable.rememberSaveable { mutableStateOf<String?>(null) }
    val back: () -> Unit = { if (section != null) section = null else onBack() }
    BackHandler(onBack = back)
    val context = LocalContext.current
    var pickingTime by remember { mutableStateOf(false) }
    var pickingRoutine by remember { mutableStateOf<String?>(null) }

    val feedback = com.dudlatitat.nextchapter.ui.components.LocalFeedback.current
    fun notify(msg: String) {
        feedback?.show(msg) ?: Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
    }
    val askNotify = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        vm.setReminder(granted, state.reminderMinutes)
        if (!granted) notify("Notifications are off for Next Chapter")
    }
    val askEvening = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted) notify("Notifications are off for Next Chapter")
    }
    // Voice log: numbers from your Say-it attempts (no audio), exported to measure tone models on your voice.
    var logTick by remember { mutableStateOf(0) }
    var logOn by remember { mutableStateOf(com.dudlatitat.nextchapter.speech.VoiceLog.enabled(context)) }
    val logCount = remember(logTick) { com.dudlatitat.nextchapter.speech.VoiceLog.read(context).size }
    val exportLog = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val ok = try {
            context.contentResolver.openOutputStream(uri)?.use { it.write(com.dudlatitat.nextchapter.speech.VoiceLog.export(context).toByteArray()) } != null
        } catch (_: Exception) { false }
        notify(if (ok) "Voice log exported" else "Couldn't export the voice log")
    }
    val exportFile = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        val ok = try {
            context.contentResolver.openOutputStream(uri)?.use { it.write(vm.store.export().toByteArray()) } != null
        } catch (_: Exception) { false }
        notify(if (ok) "Backup saved" else "Couldn't save the backup")
    }
    var pendingRestore by remember { mutableStateOf<String?>(null) }
    val importFile = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        // Guard against accidentally selecting a huge non-backup file (10 MB cap).
        val maxBytes = 10 * 1024 * 1024
        pendingRestore = try {
            context.contentResolver.openInputStream(uri)?.use { stream ->
                val buf = java.io.ByteArrayOutputStream()
                val chunk = ByteArray(16 * 1024)
                var total = 0
                while (true) {
                    val n = stream.read(chunk)
                    if (n < 0) break
                    total += n
                    if (total > maxBytes) throw IllegalStateException("File too large")
                    buf.write(chunk, 0, n)
                }
                buf.toString(Charsets.UTF_8.name())
            }
        } catch (_: Exception) { null }
        if (pendingRestore == null) notify("Couldn't read that file (max 10 MB JSON)")
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = com.dudlatitat.nextchapter.ui.components.screenGutter(), vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val titles = mapOf("her" to "You & her", "remind" to "Reminders", "learn" to "Learning & voice", "look" to "Look", "trip" to "Trip & computer", "backup" to "Backup")
        com.dudlatitat.nextchapter.ui.components.SubHeader(
            section?.let { titles[it] } ?: "Settings", onBack = back, zh = if (section == null) "设置" else null, handleBack = false,
        )

        // The front page: five sections, each with what it's set to now.
        if (section == null) {
            com.dudlatitat.nextchapter.ui.components.ListGroup {
                val row = @Composable { id: String, badge: String, color: androidx.compose.ui.graphics.Color, sub: String, last: Boolean ->
                    com.dudlatitat.nextchapter.ui.components.ListRow(
                        titles.getValue(id), subtitle = sub, divider = !last,
                        leading = { com.dudlatitat.nextchapter.ui.components.IconBadge(badge, color) }, onClick = { section = id },
                    )
                }
                row("her", "她", Night.rose, listOf(state.herName, state.herCity).filter { it.isNotBlank() }.joinToString(" · ").ifEmpty { "Her name and city, work and home" }, false)
                row("remind", "铃", Night.sun, if (state.reminderOn) "Practice reminder at ${timeLabel(state.reminderMinutes)} · never 7–8 pm" else "Practice reminder off · evening plan, wake time", false)
                row("learn", "学", Night.jade, "${state.dailyReviews} for today · ${state.newPerDay} new a day · voice", false)
                val lookNow = com.dudlatitat.nextchapter.ui.components.LocalLook.current
                val themeLabel = when (lookNow?.theme?.value) { "light" -> "Daylight"; "trip" -> "Auto in Trip Mode"; else -> "Night-Sea" }
                row("look", "看", Night.pearl, "$themeLabel · " + (if (lookNow?.glass?.value != false) "glass on" else "solid cards"), false)
                row("trip", "旅", Night.violet, "Trip mode · use on my computer", false)
                row("backup", "存", Night.sun, "Save or restore everything", true)
            }
        }

        if (section == "her") {
        SectionLabel("You & her")
        GlassCard {
            var myName by remember { mutableStateOf(state.myName) }
            var herName by remember { mutableStateOf(state.herName) }
            var herCity by remember { mutableStateOf(state.herCity) }
            Text("Names and city on Today", style = MaterialTheme.typography.titleMedium, color = Night.ink)
            Text("Stored only on this phone and your backups.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
            androidx.compose.material3.OutlinedTextField(myName, { myName = it.take(30); vm.setMe(myName) }, label = { Text("Your name (optional)") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            androidx.compose.material3.OutlinedTextField(herName, { herName = it.take(30); vm.setHer(herName, herCity) }, label = { Text("Her name") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
            androidx.compose.material3.OutlinedTextField(herCity, { herCity = it.take(40); vm.setHer(herName, herCity) }, label = { Text("Her city") }, singleLine = true, modifier = Modifier.fillMaxWidth().padding(top = 8.dp))
        }

        WorkHomeCard(state, vm)

        }
        if (section == "remind") {
        SectionLabel("Reminders")
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Remind me to practice", style = MaterialTheme.typography.titleMedium, color = Night.ink)
                    Text("Only when phrases are waiting and you haven't studied yet", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                }
                Switch(
                    checked = state.reminderOn,
                    onCheckedChange = { on ->
                        val needsAsk = on && Build.VERSION.SDK_INT >= 33 &&
                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        if (needsAsk) askNotify.launch(Manifest.permission.POST_NOTIFICATIONS) else vm.setReminder(on, state.reminderMinutes)
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = Night.sun, checkedThumbColor = MaterialTheme.colorScheme.onPrimary),
                )
            }
            if (state.reminderOn) {
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { pickingTime = true }) { Text("At ${timeLabel(state.reminderMinutes)}", color = Night.sun) }
            }
        }

        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Evening routine", style = MaterialTheme.typography.titleMedium, color = Night.ink)
                    Text("\"You're home\" with tonight's job, and a wind-down note at bedtime. Quiet during her call.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                }
                Switch(
                    checked = state.eveningCheck,
                    onCheckedChange = { on ->
                        if (on && Build.VERSION.SDK_INT >= 33 &&
                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) askEvening.launch(Manifest.permission.POST_NOTIFICATIONS)
                        vm.setEveningCheck(on)
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = Night.sun, checkedThumbColor = MaterialTheme.colorScheme.onPrimary),
                )
            }
            Spacer(Modifier.height(8.dp))
            listOf(
                Triple("wake", "Wake up", state.wakeMinutes),
                Triple("home", "You're home", state.homeMinutes),
                Triple("wind", "Wind down", state.windDownMinutes),
            ).forEach { (key, label, m) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(label, style = MaterialTheme.typography.bodyMedium, color = Night.ink, modifier = Modifier.weight(1f))
                    TextButton(onClick = { pickingRoutine = key }) { Text(timeLabel(m), color = Night.sun) }
                }
            }
            Text("Early starts count until 30 minutes after your wake time.", style = MaterialTheme.typography.labelSmall, color = Night.muted)
        }

        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Job deadline reminders", style = MaterialTheme.typography.titleMedium, color = Night.ink)
                    Text("At 12:15 pm, 3 days and 1 day before a saved posting closes (Life tab).", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                }
                Switch(
                    checked = state.jobReminders,
                    onCheckedChange = { on ->
                        if (on && Build.VERSION.SDK_INT >= 33 &&
                            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                        ) askEvening.launch(Manifest.permission.POST_NOTIFICATIONS)
                        vm.setJobReminders(on)
                    },
                    colors = SwitchDefaults.colors(checkedTrackColor = Night.sun, checkedThumbColor = MaterialTheme.colorScheme.onPrimary),
                )
            }
        }

        }
        if (section == "learn") {
        SectionLabel("Learning")
        GlassCard {
            // How many reviews count as "today" (Chinese tab: "10 for today", Today's three).
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Phrases for today", style = MaterialTheme.typography.titleMedium, color = Night.ink)
                    Text("Your daily review number. After it: \"keep going?\"", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                }
                TextButton(
                    onClick = { vm.updatePlan { it.copy(dailyReviews = (it.dailyReviews - 5).coerceAtLeast(5)) } },
                    modifier = Modifier.semantics { contentDescription = "Decrease daily phrases" },
                ) { Text("−", style = MaterialTheme.typography.titleLarge) }
                Text("${state.dailyReviews}", style = MaterialTheme.typography.titleLarge.merge(com.dudlatitat.nextchapter.ui.theme.MonoStyle), color = Night.ink)
                TextButton(
                    onClick = { vm.updatePlan { it.copy(dailyReviews = (it.dailyReviews + 5).coerceAtMost(100)) } },
                    modifier = Modifier.semantics { contentDescription = "Increase daily phrases" },
                ) { Text("+", style = MaterialTheme.typography.titleLarge) }
            }
        }
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("New phrases per day", style = MaterialTheme.typography.titleMedium, color = Night.ink)
                    Text("More means faster progress but more reviews later", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                }
                TextButton(
                    onClick = { vm.updatePlan { it.copy(newPerDay = (it.newPerDay - 1).coerceAtLeast(1)) } },
                    modifier = Modifier.semantics { contentDescription = "Decrease new phrases per day" },
                ) { Text("−", style = MaterialTheme.typography.titleLarge) }
                Text("${state.newPerDay}", style = MaterialTheme.typography.titleLarge, color = Night.ink)
                TextButton(
                    onClick = { vm.updatePlan { it.copy(newPerDay = (it.newPerDay + 1).coerceAtMost(30)) } },
                    modifier = Modifier.semantics { contentDescription = "Increase new phrases per day" },
                ) { Text("+", style = MaterialTheme.typography.titleLarge) }
            }
        }

        SectionLabel("Voice")
        VoiceCard(vm)

        SectionLabel("Speaking check")
        GlassCard(onClick = { micTest = true }) {
            Text("Microphone check →", style = MaterialTheme.typography.titleMedium, color = Night.sun)
            Text("If the check isn't hearing you: room noise, hear your own recording, and what the recognizer hears", style = MaterialTheme.typography.bodySmall, color = Night.muted)
        }
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Voice log", style = MaterialTheme.typography.titleMedium, color = Night.ink)
                    Text(
                        "Keeps the numbers from your last ${com.dudlatitat.nextchapter.speech.VoiceLog.MAX} Say-it checks (pitch shapes and tones, no audio) so the tone check can be measured on your voice. On this phone only.",
                        style = MaterialTheme.typography.bodySmall, color = Night.muted,
                    )
                }
                Switch(
                    checked = logOn,
                    onCheckedChange = { logOn = it; com.dudlatitat.nextchapter.speech.VoiceLog.setEnabled(context, it) },
                    colors = SwitchDefaults.colors(checkedTrackColor = Night.sun, checkedThumbColor = MaterialTheme.colorScheme.onPrimary),
                )
            }
            Text("$logCount ${if (logCount == 1) "attempt" else "attempts"} saved", style = MaterialTheme.typography.labelMedium, color = Night.ink, modifier = Modifier.padding(top = 6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(top = 6.dp)) {
                OutlinedButton(onClick = { exportLog.launch("voice-log-${LocalDate.now()}.json"); logTick++ }, enabled = logCount > 0) { Text("Export", color = Night.jade) }
                TextButton(onClick = { com.dudlatitat.nextchapter.speech.VoiceLog.clear(context); logTick++ }, enabled = logCount > 0) { Text("Clear", color = Night.coral) }
            }
        }

        }
        if (section == "look") {
            val lk = com.dudlatitat.nextchapter.ui.components.LocalLook.current
            val prefs = androidx.compose.runtime.remember { com.dudlatitat.nextchapter.ui.components.uiPrefs(context) }
            if (lk != null) {
                SectionLabel("Theme")
                GlassCard {
                    Text("Color mode", style = MaterialTheme.typography.titleMedium, color = Night.ink)
                    Text("Twilight is colorful dusk; Sunlit boosts outdoor readability.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                    Spacer(Modifier.height(12.dp))
                    val modes = listOf("dark" to "Twilight", "light" to "Sunlit", "trip" to "Auto in Trip")
                    com.dudlatitat.nextchapter.ui.components.SegmentedChips(
                        modes.map { it.second to Night.sun },
                        selected = modes.indexOfFirst { it.first == lk.theme.value }.coerceAtLeast(0),
                        onSelect = { idx ->
                            val picked = modes[idx].first
                            lk.theme.value = picked
                            prefs.edit().putString("look.theme", picked).apply()
                        },
                    )
                }
                SectionLabel("Effects")
                com.dudlatitat.nextchapter.ui.components.ListGroup {
                    LookSwitch("Glass effects", "Frosted cards in Night-Sea. Off: solid cards.", lk.glass.value) { lk.glass.value = it; prefs.edit().putBoolean("look.glass", it).apply() }
                    LookSwitch("Calm motion", "Pauses twinkling stars, breathing glows, sparks, and haptics.", lk.calm.value) { lk.calm.value = it; prefs.edit().putBoolean("look.calm", it).apply() }
                }
            }
            Text("Credits: Nunito, Fraunces, JetBrains Mono (SIL OFL) · Make Me a Hanzi / hanzi-writer-data (Arphic PL) · CC-CEDICT (CC BY-SA 4.0) · Vosk (Apache 2.0) · OpenStreetMap contributors (ODbL).", style = MaterialTheme.typography.labelSmall, color = Night.muted, modifier = Modifier.padding(top = 8.dp))
        }
        if (section == "trip") {
        SectionLabel("Trip mode")
        GlassCard {
            Text("Survival screen on Today", style = MaterialTheme.typography.titleMedium, color = Night.ink)
            Text("Her address, quick yuan and the lines you'll need most. Auto turns it on during a trip in your flight planner.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                listOf("auto" to "Auto", "on" to "On", "off" to "Off").forEach { (v, l) ->
                    androidx.compose.material3.FilterChip(selected = state.tripMode == v, onClick = { vm.setTripMode(v) }, label = { Text(l) })
                }
            }
        }

        SectionLabel("On my computer")
        GlassCard(onClick = { onComputer = true }) {
            Text("Use on my computer →", style = MaterialTheme.typography.titleMedium, color = Night.sun)
            Text("Review and edit phrases on a big screen with a keyboard, over your home Wi-Fi. Pair once; it keeps working in the background while it's on.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
        }

        }
        if (section == "backup") {
        SectionLabel("Backup")
        GlassCard {
            Text("Save everything to a file", style = MaterialTheme.typography.titleMedium, color = Night.ink)
            Text("Your phrases, progress, dates and checklist. Keep it in Drive or Files, and restore it on a new phone.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = { exportFile.launch("next-chapter-${LocalDate.now()}.json") }, modifier = Modifier.weight(1f)) { Text("Back up", color = Night.jade) }
                OutlinedButton(onClick = { importFile.launch(arrayOf("application/json", "text/plain", "application/octet-stream")) }, modifier = Modifier.weight(1f)) { Text("Restore", color = Night.sun) }
            }
        }
        // Which build this is, so screenshots and bug reports say it.
        }
        val version = remember {
            try { context.packageManager.getPackageInfo(context.packageName, 0).versionName } catch (_: Exception) { null }
        }
        Column(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Next Chapter · 新篇章", style = MaterialTheme.typography.labelMedium, color = Night.muted)
            Text("Version ${version ?: "?"}", style = MaterialTheme.typography.labelSmall, color = Night.muted)
        }
        Spacer(Modifier.width(1.dp).height(24.dp))
    }

    pickingRoutine?.let { key ->
        val current = when (key) { "wake" -> state.wakeMinutes; "home" -> state.homeMinutes; else -> state.windDownMinutes }
        val picker = rememberTimePickerState(current / 60, current % 60, is24Hour = false)
        AlertDialog(
            onDismissRequest = { pickingRoutine = null },
            title = { Text(when (key) { "wake" -> "Wake-up time"; "home" -> "\"You're home\" note"; else -> "Wind-down note" }) },
            text = { TimePicker(picker) },
            confirmButton = {
                TextButton(onClick = {
                    val m = picker.hour * 60 + picker.minute
                    vm.setRoutineTimes(
                        wake = if (key == "wake") m else state.wakeMinutes,
                        home = if (key == "home") m else state.homeMinutes,
                        windDown = if (key == "wind") m else state.windDownMinutes,
                    )
                    pickingRoutine = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { pickingRoutine = null }) { Text("Cancel") } },
        )
    }
    if (pickingTime) {
        val picker = rememberTimePickerState(state.reminderMinutes / 60, state.reminderMinutes % 60, is24Hour = false)
        AlertDialog(
            onDismissRequest = { pickingTime = false },
            title = { Text("Reminder time") },
            text = { TimePicker(picker) },
            confirmButton = { TextButton(onClick = { vm.setReminder(true, picker.hour * 60 + picker.minute); pickingTime = false }) { Text("Save") } },
            dismissButton = { TextButton(onClick = { pickingTime = false }) { Text("Cancel") } },
        )
    }
    pendingRestore?.let { text ->
        AlertDialog(
            onDismissRequest = { pendingRestore = null },
            title = { Text("Restore this backup?") },
            text = { Text("Everything in the app now gets replaced by the backup.") },
            confirmButton = {
                TextButton(onClick = {
                    val ok = vm.restore(text)
                    notify(if (ok) "Backup restored" else "That isn't a Next Chapter backup")
                    pendingRestore = null
                }) { Text("Restore", color = Night.coral) }
            },
            dismissButton = { TextButton(onClick = { pendingRestore = null }) { Text("Cancel") } },
        )
    }
}

private fun timeLabel(minutes: Int): String =
    LocalTime.of(minutes / 60, minutes % 60).format(DateTimeFormatter.ofPattern("h:mm a", Locale.US))

@Composable
private fun VoiceCard(vm: MainViewModel) {
    val context = LocalContext.current
    val speaker = vm.speaker
    val ready by speaker.ready.collectAsState()
    val voices by speaker.voices.collectAsState()
    val engines by speaker.engines.collectAsState()
    var recorded by remember { mutableStateOf(speaker.useRecordings && speaker.hasRecordings) }
    var engine by remember { mutableStateOf(speaker.engine) }
    var voice by remember { mutableStateOf(speaker.voice) }

    var refused by remember { mutableStateOf(false) }

    GlassCard {
        Text("Voice for phrases", style = MaterialTheme.typography.titleMedium, color = Night.ink)
        Text("Tap one to hear it and use it", style = MaterialTheme.typography.bodySmall, color = Night.muted)
        Spacer(Modifier.height(6.dp))
        if (speaker.hasRecordings) {
            VoiceRow("Natural · Xiaoxiao", "Recorded, most natural (built-in phrases; yours use the phone voice)", recorded) {
                recorded = true; refused = false; speaker.useNatural()
            }
        }
        voices.forEach { v ->
            VoiceRow(v.label, if (v.online) "Phone voice · needs internet" else "Phone voice", !recorded && voice == v.name) {
                recorded = false; voice = v.name; refused = !speaker.setVoice(v.name)
            }
        }
        if (refused) Text(
            "This engine ignored that voice. Switch the engine to Google below.",
            style = MaterialTheme.typography.bodySmall, color = Night.coral,
        )
        if (!ready) Text(
            "No Chinese phone voice found. Pick another engine, or install Chinese (Mandarin) in text-to-speech settings.",
            style = MaterialTheme.typography.bodySmall, color = Night.coral,
        )
        if (engines.size > 1) {
            Spacer(Modifier.height(10.dp))
            Text("Engine", style = MaterialTheme.typography.labelMedium, color = Night.muted)
            engines.forEach { e ->
                val selected = engine == e.pkg || (engine == null && e == engines.first())
                Row(Modifier.fillMaxWidth().clickable { engine = e.pkg; voice = null; refused = false; speaker.setEngine(e.pkg) }.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = selected, onClick = { engine = e.pkg; voice = null; refused = false; speaker.setEngine(e.pkg) })
                    Text(e.label, style = MaterialTheme.typography.bodyLarge, color = Night.ink)
                }
            }
        }
        TextButton(onClick = {
            try { context.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
        }) { Text("Open text-to-speech settings", color = Night.sun) }
    }
}

@Composable
private fun VoiceRow(title: String, sub: String, selected: Boolean, onPick: () -> Unit) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onPick).padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = onPick)
        Column {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = Night.ink)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = Night.muted)
        }
    }
}

@Composable
private fun LookSwitch(title: String, sub: String, on: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Night.ink)
            Text(sub, style = MaterialTheme.typography.bodySmall, color = Night.muted)
        }
        Switch(checked = on, onCheckedChange = onChange, colors = SwitchDefaults.colors(checkedTrackColor = Night.sun, checkedThumbColor = MaterialTheme.colorScheme.onPrimary))
    }
}
