package com.dudlatitat.nextchapter.ui.life

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.APlus
import com.dudlatitat.nextchapter.data.APlus2
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Career
import com.dudlatitat.nextchapter.data.CertStep
import com.dudlatitat.nextchapter.data.JobPosting
import com.dudlatitat.nextchapter.data.People
import com.dudlatitat.nextchapter.data.Person
import com.dudlatitat.nextchapter.data.PersonDate
import com.dudlatitat.nextchapter.data.Road
import com.dudlatitat.nextchapter.data.SafeLinks
import com.dudlatitat.nextchapter.data.daysUntil
import com.dudlatitat.nextchapter.data.friendlySpan
import com.dudlatitat.nextchapter.data.parseDate
import com.dudlatitat.nextchapter.data.prettyDate
import com.dudlatitat.nextchapter.data.today
import com.dudlatitat.nextchapter.ui.components.Collapsible
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.Glyph
import com.dudlatitat.nextchapter.ui.components.HapticKind
import com.dudlatitat.nextchapter.ui.components.IconBadge
import com.dudlatitat.nextchapter.ui.components.ListGroup
import com.dudlatitat.nextchapter.ui.components.ListRow
import com.dudlatitat.nextchapter.ui.components.LocalFeedback
import com.dudlatitat.nextchapter.ui.components.Pill
import com.dudlatitat.nextchapter.ui.components.PrimaryButton
import com.dudlatitat.nextchapter.ui.components.StickyFooterCta
import com.dudlatitat.nextchapter.ui.components.SubHeader
import com.dudlatitat.nextchapter.ui.components.SubNav
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.components.readable
import com.dudlatitat.nextchapter.ui.components.rememberHaptic
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.move.PickDate
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Radius
import com.dudlatitat.nextchapter.ui.theme.Space
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val careerDayFmt = DateTimeFormatter.ofPattern("MMM d", Locale.US)

/** Career: certs, classes and job postings, with pushed full-screen job editor (zero nested modals). */
@Composable
internal fun CareerPage(state: AppState, vm: MainViewModel, onBack: () -> Unit) {
    val feedback = LocalFeedback.current
    var addingClass by remember { mutableStateOf(false) }
    var editingJob by remember { mutableStateOf<JobPosting?>(null) }

    SubNav(editingJob?.id, isRoot = { it == null }, label = "career") { id ->
        if (id != null && editingJob != null) {
            val j = editingJob!!
            EditJobScreen(
                job = j,
                isNew = state.jobs.none { it.id == j.id },
                onBack = { editingJob = null },
                onSave = {
                    vm.saveJob(it)
                    editingJob = null
                    feedback?.show("Posting saved")
                },
                onDelete = {
                    vm.deleteJob(j.id)
                    editingJob = null
                    feedback?.show("Posting deleted")
                },
            )
        } else {
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = screenGutter(), vertical = Space.m),
                verticalArrangement = Arrangement.spacedBy(Space.card),
            ) {
                item { SubHeader("Career path", onBack, zh = "事业 · certs, classes, jobs") }
                item { CertPath(state, vm) }
                item { Classes(state, vm, onAdd = { addingClass = true }) }
                item {
                    Jobs(
                        state,
                        onEdit = { editingJob = it },
                        onAdd = { editingJob = JobPosting("job:${System.currentTimeMillis()}", "") },
                    )
                }
            }
        }
    }

    if (addingClass) TwoFieldDialog("Add a class", "Class (e.g. CIS 101)", "Term (e.g. Spring 2027)", onDismiss = { addingClass = false }) { a, b ->
        vm.addClass(a, b)
        addingClass = false
        feedback?.show("Added $a")
    }
}

private fun certColor(status: String) = when (status) {
    "studying" -> Night.violet
    "booked" -> Night.sun
    "passed" -> Night.jade
    else -> Night.muted
}

/**
 * Certifications: each tile reflects real status.
 * Modal depth is strictly 1: picking a date closes the sheet first, and "I passed" confirms inline inside the sheet.
 */
@Composable
private fun CertPath(state: AppState, vm: MainViewModel) {
    val certs = Career.certs(state)
    var openId by remember { mutableStateOf<String?>(null) }
    var pickingDateFor by remember { mutableStateOf<CertStep?>(null) }
    val todayDay = today()

    GlassCard {
        val passed = certs.count { Career.effective(state, it) == "passed" }
        Text(if (passed == 0) "Certifications" else "Certifications · $passed/${certs.size} passed", style = MaterialTheme.typography.titleMedium, color = Night.ink)
        Text("Tap a cert for its exam date or status.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
        Spacer(Modifier.height(Space.s))
        Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
            certs.chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    row.forEach { c ->
                        val st = Career.effective(state, c)
                        val color = certColor(st)
                        val date = Career.dateOf(state, c)?.let { parseDate(it) }
                        val active = c.id == (if (APlus.core(state) == 2) "aplus2" else "aplus1") && st != "passed"
                        Column(
                            Modifier.weight(1f).heightIn(min = 76.dp).clip(RoundedCornerShape(Radius.md))
                                .background(color.copy(alpha = 0.12f)).pressClick { openId = c.id }.padding(Space.m),
                        ) {
                            Text(c.name.substringBefore(" ("), style = MaterialTheme.typography.labelLarge, color = Night.ink, maxLines = 1)
                            Text(
                                when {
                                    st == "passed" -> "Passed ✓"
                                    st == "booked" && date != null -> "booked · " + Road.short(date.toEpochDay())
                                    else -> st
                                },
                                style = MaterialTheme.typography.labelSmall, color = color, maxLines = 1,
                            )
                            if (active && APlus.started(state)) Text("${APlus.readyPct(state)}% ready", style = MonoStyle.copy(fontSize = 11.sp), color = Night.muted)
                            else if (st == "booked" && date != null && date.toEpochDay() >= todayDay) Text("in ${date.toEpochDay() - todayDay}d", style = MonoStyle.copy(fontSize = 11.sp), color = Night.muted)
                        }
                    }
                }
            }
        }
    }

    openId?.let { id ->
        certs.firstOrNull { it.id == id }?.let { c ->
            CertSheet(
                state = state,
                vm = vm,
                c = c,
                onPickDate = {
                    openId = null
                    pickingDateFor = c
                },
                onClose = { openId = null },
            )
        }
    }

    pickingDateFor?.let { c ->
        PickDate(Career.dateOf(state, c), onDismiss = { pickingDateFor = null }) { iso ->
            vm.setCertDate(c.id, iso)
            pickingDateFor = null
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CertSheet(
    state: AppState,
    vm: MainViewModel,
    c: CertStep,
    onPickDate: () -> Unit,
    onClose: () -> Unit,
) {
    val haptic = rememberHaptic()
    // Inline confirmation inside the sheet — never nests an AlertDialog over a ModalBottomSheet.
    var passStage by remember(c.id) { mutableStateOf(0) } // 0 = normal, 1 = confirm, 2 = celebrated
    val st = Career.effective(state, c)
    val name = c.name.substringBefore(" (")
    val days = daysUntil(Career.dateOf(state, c))

    ModalBottomSheet(
        onDismissRequest = onClose,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Night.ground1,
    ) {
        Column(Modifier.padding(horizontal = Space.x).padding(bottom = Space.xxl)) {
            Text(name, style = MaterialTheme.typography.titleLarge, color = Night.ink)
            Text(c.name.substringAfter(" (", "").removeSuffix(")").ifEmpty { "CompTIA" } + " · " + st, style = MaterialTheme.typography.bodySmall, color = certColor(st))
            Spacer(Modifier.height(Space.m))

            if (passStage == 2) {
                GlassCard(highlight = true) {
                    Text("$name passed!", style = MaterialTheme.typography.titleMedium, color = Night.jade)
                    Spacer(Modifier.height(Space.xs))
                    Text(passedMessage(c.id), style = MaterialTheme.typography.bodyMedium, color = Night.muted)
                }
                Spacer(Modifier.height(Space.l))
                PrimaryButton("Keep going", onClose, Modifier.fillMaxWidth(), color = Night.jade)
                return@Column
            }

            ListGroup {
                ListRow(
                    when {
                        days == null -> "Set exam date"
                        days < 0 -> "Exam was ${prettyDate(Career.dateOf(state, c))}"
                        days == 0L -> "Exam today"
                        else -> "Exam in ${friendlySpan(days)}"
                    },
                    subtitle = if (days == null) "Booking marks this \"booked\"" else prettyDate(Career.dateOf(state, c)),
                    leading = { IconBadge(Glyph.EXAM_DATE) },
                    onClick = onPickDate,
                    divider = c.id.startsWith("aplus") || st != "passed",
                )
                if (c.id.startsWith("aplus")) {
                    val core = if (c.id == "aplus2") 2 else 1
                    val ids = APlus.cardsOf(core).map { it.id }.toSet()
                    val known = state.aplus.count { it.id in ids && it.interval >= 7 }
                    ListRow(
                        "Study cards · $known/${ids.size} known",
                        subtitle = when {
                            st == "passed" && core == 1 -> "A few come back each day to keep it fresh"
                            APlus.core(state) == core -> "Active on the Life tab"
                            else -> "Starts when Core 1 is passed"
                        },
                        leading = { IconBadge(Glyph.APLUS) },
                        divider = false,
                        trailing = null,
                    )
                } else if (st != "passed") {
                    ListRow(
                        if (c.status == "studying") "Studying this now ✓" else "Mark as studying",
                        subtitle = if (c.status == "studying") "Tap to set back to planned" else "Tap when you start",
                        leading = { IconBadge(Glyph.CERT_STUDY) },
                        divider = false,
                        onClick = { vm.setCertStudying(c.id, c.status != "studying") },
                    )
                }
            }

            Spacer(Modifier.height(Space.l))
            when {
                st == "passed" -> {
                    TextButton(
                        onClick = { vm.setCertPassed(c.id, false) },
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) { Text("Not passed after all? Undo", color = Night.muted) }
                }
                passStage == 1 -> {
                    GlassCard {
                        Text("Mark $name as passed?", style = MaterialTheme.typography.titleSmall, color = Night.ink)
                        Text("This updates Career path and checks it off on Move.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                        Spacer(Modifier.height(Space.m))
                        Row(horizontalArrangement = Arrangement.spacedBy(Space.s), modifier = Modifier.fillMaxWidth()) {
                            OutlinedButton(onClick = { passStage = 0 }, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                                Text("Not yet", color = Night.muted)
                            }
                            Button(
                                onClick = {
                                    haptic(HapticKind.Celebrate)
                                    vm.setCertPassed(c.id, true)
                                    passStage = 2
                                },
                                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Night.jade, contentColor = Night.onSun),
                            ) { Text("Yes, passed") }
                        }
                    }
                }
                else -> {
                    PrimaryButton("I passed", { passStage = 1 }, Modifier.fillMaxWidth(), color = Night.jade)
                }
            }
        }
    }
}

private fun passedMessage(id: String) = when (id) {
    "aplus1" -> "了不起！ Core 2 starts now: ${APlus2.cards.size} new cards weighted like 220-1202. Core 1 returns a few cards a day to stay fresh."
    "aplus2" -> "You're A+ certified. 了不起！ A real step toward IT work in 成都."
    else -> "了不起！ One more milestone on the path."
}

/** Depth-1 dialog used by LifeHome and ExamDayCard when tapping "I passed" directly. */
@Composable
internal fun PassedDialog(state: AppState, vm: MainViewModel, id: String, onClose: () -> Unit) {
    val c = Career.certs(state).firstOrNull { it.id == id } ?: return
    val name = c.name.substringBefore(" (")
    val haptic = rememberHaptic()
    var done by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = onClose,
        containerColor = Night.ground1,
        title = { Text(if (done) "$name passed!" else "Passed $name?", style = MaterialTheme.typography.titleLarge, color = if (done) Night.jade else Night.ink) },
        text = {
            Text(
                if (!done) "This marks it passed on Career path and ticks it on Move." else passedMessage(id),
                style = MaterialTheme.typography.bodyMedium, color = Night.muted,
            )
        },
        confirmButton = {
            if (done) TextButton(onClick = onClose) { Text("Keep going", color = Night.jade) }
            else TextButton(onClick = { haptic(HapticKind.Celebrate); vm.setCertPassed(id, true); done = true }) { Text("Yes, I passed", color = Night.jade) }
        },
        dismissButton = { if (!done) TextButton(onClick = onClose) { Text("Not yet", color = Night.muted) } },
    )
}

@Composable
private fun Classes(state: AppState, vm: MainViewModel, onAdd: () -> Unit) {
    val feedback = LocalFeedback.current
    val haptic = rememberHaptic()
    val left = state.classes.count { !it.done }
    Collapsible(
        "life.classes", "AS in CIS · classes",
        summary = if (state.classes.isEmpty()) "Add the classes you have left" else if (left == 0) "All done" else "$left left",
    ) {
        state.classes.forEach { c ->
            Row(Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { vm.toggleClass(c.id) }, verticalAlignment = Alignment.CenterVertically) {
                Checkbox(c.done, { vm.toggleClass(c.id) }, colors = CheckboxDefaults.colors(checkedColor = Night.jade))
                Column(Modifier.weight(1f)) {
                    Text(c.name, style = MaterialTheme.typography.bodyLarge, color = if (c.done) Night.muted else Night.ink)
                    if (c.term.isNotBlank()) Text(c.term, style = MaterialTheme.typography.labelSmall, color = Night.muted)
                }
                IconButton(onClick = {
                    haptic(HapticKind.Tap)
                    vm.deleteClass(c.id)
                    feedback?.showUndo("Removed ${c.name}") { vm.restoreClass(c) }
                }) {
                    Icon(Icons.Rounded.Close, "Remove ${c.name}", tint = Night.muted)
                }
            }
        }
        TextButton(onClick = onAdd) { Text("+ Add class", color = Night.sun) }
    }
}

@Composable
private fun Jobs(state: AppState, onEdit: (JobPosting) -> Unit, onAdd: () -> Unit) {
    val todayDate = LocalDate.now()
    val open = state.jobs.filter { it.status != "closed" }.sortedWith(compareBy({ it.deadline == null }, { it.deadline }))
    val soonest = open.firstOrNull { it.status == "saved" }?.let { j -> Career.daysLeft(j, todayDate)?.takeIf { it >= 0 }?.let { "${j.title} closes in ${it}d" } }
    Collapsible(
        "life.jobs", "Job postings · ${open.size}",
        summary = soonest ?: if (open.isEmpty()) "Save postings you're watching" else "${open.count { it.status == "applied" }} applied",
    ) {
        Text("Reminders 3 days and 1 day before a deadline.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
        open.forEach { j ->
            val left = Career.daysLeft(j, todayDate)
            Column(Modifier.fillMaxWidth().heightIn(min = 52.dp).clickable { onEdit(j) }.padding(vertical = Space.s)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(j.title, style = MaterialTheme.typography.bodyLarge, color = Night.ink, modifier = Modifier.weight(1f))
                    Pill(j.status, when (j.status) { "applied" -> Night.violet; "interview" -> Night.sun; "offer" -> Night.jade; else -> Night.muted })
                }
                val sub = listOfNotNull(
                    j.org.takeIf { it.isNotBlank() },
                    left?.let { if (it < 0) "closed ${-it}d ago" else if (it == 0L) "closes today" else "closes in ${it}d" },
                ).joinToString(" · ")
                if (sub.isNotBlank()) Text(sub, style = MaterialTheme.typography.labelSmall, color = if (left != null && left in 0..3 && j.status == "saved") Night.coral else Night.muted)
            }
        }
        val closed = state.jobs.count { it.status == "closed" }
        if (closed > 0) Text("$closed closed", style = MaterialTheme.typography.labelSmall, color = Night.muted)
        TextButton(onClick = onAdd) { Text("+ Add posting", color = Night.sun) }
    }
}

/** Full pushed screen for adding or editing a job posting (depth-1 PickDate + SafeLinks + sticky CTA). */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditJobScreen(
    job: JobPosting,
    isNew: Boolean,
    onBack: () -> Unit,
    onSave: (JobPosting) -> Unit,
    onDelete: () -> Unit,
) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val haptic = rememberHaptic()
    var j by remember(job.id) { mutableStateOf(job) }
    var picking by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Column(
            Modifier.weight(1f).fillMaxWidth().readable().verticalScroll(rememberScrollState())
                .padding(horizontal = screenGutter(), vertical = Space.m),
            verticalArrangement = Arrangement.spacedBy(Space.m),
        ) {
            SubHeader(if (isNew) "Add a posting" else "Edit posting", onBack = onBack, zh = "职位", handleBack = false)
            GlassCard {
                OutlinedTextField(j.title, { j = j.copy(title = it) }, label = { Text("Job title") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(j.org, { j = j.copy(org = it) }, label = { Text("Employer (city, county, state…)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(j.url, { j = j.copy(url = it.trim()) }, label = { Text("Link (https://…)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                OutlinedButton(onClick = { picking = true }, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                    Text(j.deadline?.let { "Deadline: ${LocalDate.parse(it).format(careerDayFmt)}" } ?: "Set deadline", color = Night.sun)
                }
                Text("Status", style = MaterialTheme.typography.labelMedium, color = Night.muted)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    Career.jobStatuses.forEach { st ->
                        FilterChip(selected = j.status == st, onClick = { haptic(HapticKind.Select); j = j.copy(status = st) }, label = { Text(st) })
                    }
                }
                OutlinedTextField(j.notes, { j = j.copy(notes = it) }, label = { Text("Notes") }, modifier = Modifier.fillMaxWidth())
                if (j.url.isNotBlank() && SafeLinks.isSafeExternalUrl(j.url)) {
                    TextButton(onClick = {
                        try { context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(j.url)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) } catch (_: Exception) {}
                    }) { Text("Open posting ↗", color = Night.violet) }
                }
            }
            if (!isNew) {
                if (!confirmDelete) {
                    TextButton(onClick = { confirmDelete = true }) { Text("Delete posting", color = Night.coral) }
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(Space.s), verticalAlignment = Alignment.CenterVertically) {
                        Text("Remove this posting?", style = MaterialTheme.typography.bodySmall, color = Night.coral, modifier = Modifier.weight(1f))
                        TextButton(onClick = { confirmDelete = false }) { Text("Keep", color = Night.muted) }
                        TextButton(onClick = { haptic(HapticKind.Warning); onDelete() }) { Text("Confirm delete", color = Night.coral) }
                    }
                }
            }
            Spacer(Modifier.height(Space.m))
        }
        StickyFooterCta(
            text = "Save posting",
            enabled = j.title.isNotBlank(),
            onClick = { onSave(j.copy(title = j.title.trim())) },
        )
    }

    if (picking) PickDate(j.deadline, onDismiss = { picking = false }) {
        j = j.copy(deadline = it)
        picking = false
    }
}

@Composable
private fun TwoFieldDialog(title: String, first: String, second: String?, onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var a by remember { mutableStateOf("") }
    var b by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Night.ground1,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
                OutlinedTextField(a, { a = it.take(60) }, label = { Text(first) }, singleLine = true)
                if (second != null) OutlinedTextField(b, { b = it.take(40) }, label = { Text(second) }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = { if (a.isNotBlank()) onSave(a, b) }, enabled = a.isNotBlank()) { Text("Add", color = Night.sun) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

/** On Today: one line for the closed "Coming up" row, or null when nothing is coming up. */
fun comingUpSummary(state: AppState): String? {
    val todayDate = LocalDate.now()
    val jobs = Career.deadlinesSoon(state, todayDate, within = 7)
    if (jobs.isEmpty()) return null
    return jobs.firstOrNull()?.let { (j, d) -> "${j.title} " + if (d == 0L) "today" else "in ${d}d" }
}

/** Job deadlines in the next week (inside Today's row). */
@Composable
fun ComingUpList(state: AppState, onOpen: () -> Unit) {
    val todayDate = LocalDate.now()
    val jobs = Career.deadlinesSoon(state, todayDate, within = 7)
    Column(Modifier.fillMaxWidth().clickable(onClick = onOpen)) {
        jobs.forEach { (j, days) ->
            Text(
                "${j.title} closes " + if (days == 0L) "today" else "in $days days",
                style = MaterialTheme.typography.bodyLarge,
                color = if (days <= 3) Night.coral else Night.ink,
            )
        }
        Text("Open Life →", style = MaterialTheme.typography.labelMedium, color = Night.sun, modifier = Modifier.padding(top = Space.s))
    }
}

/** Preserved for legacy saved person notes if deep-linked via `person:<id>`. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun PersonScreen(state: AppState, person: Person, vm: MainViewModel, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    var text by remember { mutableStateOf("") }
    var kind by remember { mutableStateOf("idea") }
    var addingDate by remember { mutableStateOf(false) }
    var deletingPerson by remember { mutableStateOf(false) }
    val todayDate = LocalDate.now()

    Column(
        Modifier.fillMaxSize().readable().verticalScroll(rememberScrollState()).padding(horizontal = screenGutter(), vertical = Space.m),
        verticalArrangement = Arrangement.spacedBy(Space.card),
    ) {
        SubHeader(person.name, onBack = onBack, handleBack = false)
        GlassCard {
            Text("Dates", style = MaterialTheme.typography.titleMedium, color = Night.ink)
            if (person.dates.isEmpty()) Text("Birthday, anniversary…", style = MaterialTheme.typography.bodySmall, color = Night.muted)
            person.dates.forEach { d ->
                val on = runCatching { People.next(d, todayDate) }.getOrNull()
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("${d.label} · ${on?.format(careerDayFmt) ?: "${d.month}/${d.day}"}", style = MaterialTheme.typography.bodyLarge, color = Night.ink, modifier = Modifier.weight(1f))
                    on?.let { Text("in ${it.toEpochDay() - todayDate.toEpochDay()}d", style = MaterialTheme.typography.labelSmall, color = Night.muted) }
                    IconButton(onClick = { vm.removePersonDate(person.id, d) }) { Icon(Icons.Rounded.Close, "Remove date", tint = Night.muted) }
                }
            }
            TextButton(onClick = { addingDate = true }) { Text("+ Add date", color = Night.sun) }
        }
        GlassCard {
            Text("Add a note", style = MaterialTheme.typography.titleMedium, color = Night.ink)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                People.kinds.forEach { (k, label) -> FilterChip(selected = kind == k, onClick = { kind = k }, label = { Text(label) }) }
            }
            OutlinedTextField(text, { text = it.take(200) }, modifier = Modifier.fillMaxWidth(), label = { Text("Note") })
            Spacer(Modifier.height(Space.s))
            PrimaryButton("Save", { vm.addNote(person.id, text, kind); text = "" }, enabled = text.isNotBlank())
        }
        val notes = People.notesFor(state, person.id)
        notes.forEach { n ->
            val label = People.kinds.firstOrNull { it.first == n.kind }?.second ?: "Note"
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(label, style = MaterialTheme.typography.labelMedium, color = Night.muted)
                        Text(n.text, style = MaterialTheme.typography.bodyLarge, color = Night.ink)
                    }
                    IconButton(onClick = { vm.deleteNote(n.id) }) { Icon(Icons.Rounded.Close, "Delete note", tint = Night.muted) }
                }
            }
        }
        TextButton(onClick = { deletingPerson = true }) { Text("Remove ${person.name}", color = Night.coral) }
    }

    if (addingDate) DateDialog(onDismiss = { addingDate = false }) { vm.addPersonDate(person.id, it); addingDate = false }
    if (deletingPerson) AlertDialog(
        onDismissRequest = { deletingPerson = false },
        containerColor = Night.ground1,
        title = { Text("Remove ${person.name}?") },
        text = { Text("Their dates and notes are deleted too.") },
        confirmButton = { TextButton(onClick = { vm.deletePerson(person.id); deletingPerson = false; onBack() }) { Text("Remove", color = Night.coral) } },
        dismissButton = { TextButton(onClick = { deletingPerson = false }) { Text("Cancel") } },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DateDialog(onDismiss: () -> Unit, onSave: (PersonDate) -> Unit) {
    var label by remember { mutableStateOf("Birthday") }
    var month by remember { mutableStateOf("") }
    var day by remember { mutableStateOf("") }
    val m = month.toIntOrNull(); val d = day.toIntOrNull()
    val valid = m != null && d != null && runCatching { java.time.MonthDay.of(m, d) }.isSuccess
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Night.ground1,
        title = { Text("Add a date") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    listOf("Birthday", "Anniversary").forEach { l -> FilterChip(selected = label == l, onClick = { label = l }, label = { Text(l) }) }
                }
                OutlinedTextField(label, { label = it.take(30) }, label = { Text("What") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                    OutlinedTextField(month, { month = it.filter(Char::isDigit).take(2) }, label = { Text("Month") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(day, { day = it.filter(Char::isDigit).take(2) }, label = { Text("Day") }, singleLine = true, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = { TextButton(onClick = { if (valid) onSave(PersonDate(label.trim().ifBlank { "Date" }, m!!, d!!)) }, enabled = valid) { Text("Save", color = Night.sun) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
