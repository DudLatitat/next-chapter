package com.dudlatitat.nextchapter.ui.today

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.APlus
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.ExamDay
import com.dudlatitat.nextchapter.ui.components.HeroCard
import com.dudlatitat.nextchapter.ui.components.IconBadge
import com.dudlatitat.nextchapter.ui.components.PrimaryButton
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.theme.Night

/**
 * 考试日 · Exam day on Today: the evening before (light review, early night), the day itself
 * (a checklist to tick, a 5-card warm-up), and afterwards one question: how did it go?
 * Ticks live only on screen; nothing here is saved except "I passed".
 */
@Composable
fun ExamDayCard(state: AppState, vm: MainViewModel, onWarmUp: () -> Unit) {
    val m = ExamDay.now(state) ?: return
    var passing by rememberSaveable { mutableStateOf(false) }
    var notThisTime by rememberSaveable { mutableStateOf(false) }
    HeroCard(accent = Night.violet) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge("考", Night.violet, 48.dp, filled = m.phase == ExamDay.Phase.DAY)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    when (m.phase) {
                        ExamDay.Phase.EVE -> "Tomorrow: ${m.name}"
                        ExamDay.Phase.DAY -> "Exam day 💪"
                        ExamDay.Phase.AFTER -> "How did ${m.name} go?"
                    },
                    style = MaterialTheme.typography.titleLarge, color = Night.ink,
                )
                Text(
                    if (m.phase == ExamDay.Phase.DAY) "${m.name} · 考试日" else ExamDay.tip(m.phase),
                    style = MaterialTheme.typography.bodySmall, color = Night.muted,
                )
            }
        }
        when (m.phase) {
            ExamDay.Phase.EVE, ExamDay.Phase.DAY -> {
                Spacer(Modifier.height(10.dp))
                ExamDay.checklist.forEachIndexed { i, item -> CheckRow("examday.$i.${m.date}", item) }
                Spacer(Modifier.height(6.dp))
                if (m.phase == ExamDay.Phase.DAY) Text(ExamDay.tip(m.phase), style = MaterialTheme.typography.bodySmall, color = Night.ink.copy(alpha = 0.8f))
                val known = APlus.known(state)
                if (known > 0) Text("You know $known cards. They're coming with you.", style = MaterialTheme.typography.bodySmall, color = Night.violet, modifier = Modifier.padding(top = 4.dp))
                Spacer(Modifier.height(12.dp))
                PrimaryButton(if (m.phase == ExamDay.Phase.EVE) "5 light cards, then sleep" else "5-card warm-up", onWarmUp, Modifier.fillMaxWidth(), color = Night.violet)
            }
            ExamDay.Phase.AFTER -> {
                Spacer(Modifier.height(12.dp))
                if (notThisTime) {
                    Text(
                        "That's okay. CompTIA lets you retake; set a new date on Career path when you're ready. Your cards keep going.",
                        style = MaterialTheme.typography.bodyMedium, color = Night.ink.copy(alpha = 0.85f),
                    )
                } else {
                    PrimaryButton("I passed 🎉", { passing = true }, Modifier.fillMaxWidth(), color = Night.jade)
                    TextButton(onClick = { notThisTime = true }, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Not this time", color = Night.muted) }
                }
            }
        }
    }
    if (passing) com.dudlatitat.nextchapter.ui.life.PassedDialog(state, vm, m.cert.id) { passing = false }
}

/** A tick row that only lives for today (on screen, not in saved data). */
@Composable
private fun CheckRow(key: String, text: String) {
    var on by rememberSaveable(key) { mutableStateOf(false) }
    val c by animateColorAsState(if (on) Night.jade else Night.muted, label = "check")
    Row(Modifier.fillMaxWidth().heightIn(min = 40.dp).pressClick { on = !on }, verticalAlignment = Alignment.CenterVertically) {
        Text(if (on) "✓" else "○", style = MaterialTheme.typography.titleMedium, color = c, modifier = Modifier.width(28.dp))
        Text(text, style = MaterialTheme.typography.bodyMedium, color = if (on) Night.muted else Night.ink)
    }
}
