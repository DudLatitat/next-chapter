package com.dudlatitat.nextchapter.ui.today

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Card
import com.dudlatitat.nextchapter.data.NowPlan
import com.dudlatitat.nextchapter.data.Pillars
import com.dudlatitat.nextchapter.data.Routine
import com.dudlatitat.nextchapter.data.RoutineDay
import com.dudlatitat.nextchapter.data.phraseOfTheDay
import com.dudlatitat.nextchapter.data.today
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.HanziText
import com.dudlatitat.nextchapter.ui.components.HeroCard
import com.dudlatitat.nextchapter.ui.components.IconBadge
import com.dudlatitat.nextchapter.ui.components.PinyinText
import com.dudlatitat.nextchapter.ui.components.PrimaryButton
import com.dudlatitat.nextchapter.ui.components.SecondaryButton
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.life.clockLabel
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Space
import java.time.LocalDate

/**
 * The luminous Right-Now hero card: one clear step for this moment of the day.
 */
@Composable
fun NowHero(
    kind: NowPlan.Kind,
    state: AppState,
    vm: MainViewModel,
    startJob: (RoutineDay) -> Unit,
    onPray: () -> Unit,
    onReview: () -> Unit,
    onDrive: () -> Unit,
    onAPlus: () -> Unit,
) {
    val her = state.herName.trim().ifEmpty { "her" }
    val phrase = state.phraseOfTheDay()
    when (kind) {
        NowPlan.Kind.CALL -> HeroCard(accent = Night.rose) {
            Text("CALL TIME", style = MonoStyle.copy(letterSpacing = 1.2.sp), color = Night.rose)
            Spacer(Modifier.height(Space.xs))
            Text("With $her right now", style = MaterialTheme.typography.headlineSmall, color = Night.ink)
            Text("It's $her's morning. Everything else can wait until 8.", style = MaterialTheme.typography.bodyMedium, color = Night.muted)
            state.tonight?.let { t ->
                Spacer(Modifier.height(Space.m))
                Text("Your line for tonight", style = MaterialTheme.typography.labelMedium, color = Night.rose)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.pressClick { vm.speaker.say(t.hanzi) }) {
                    Column(Modifier.weight(1f)) {
                        HanziText(t.hanzi, 24f, align = null)
                        PinyinText(t.pinyin, style = MaterialTheme.typography.bodyMedium)
                    }
                    Icon(Icons.Rounded.PlayArrow, "Listen", tint = Night.rose)
                }
            }
        }
        NowPlan.Kind.EARLY -> HeroCard(accent = Night.sun) {
            Text("EARLY START", style = MonoStyle.copy(letterSpacing = 1.2.sp), color = Night.sun)
            Spacer(Modifier.height(Space.xs))
            Text("Quiet morning start", style = MaterialTheme.typography.headlineSmall, color = Night.ink)
            Text("A minute to pray, then one A+ card while the coffee's on.", style = MaterialTheme.typography.bodyMedium, color = Night.muted)
            Spacer(Modifier.height(Space.m))
            PrimaryButton("Pray", onPray)
            TextButton(onClick = onAPlus) { Text("One A+ card ›", color = Night.violet) }
        }
        NowPlan.Kind.WORK -> HeroCard(accent = Night.coral) {
            Text("RIGHT NOW · ~3 MIN", style = MonoStyle.copy(letterSpacing = 1.2.sp), color = Night.sun)
            Spacer(Modifier.height(Space.xs))
            Text("Quick 5-phrase break", style = MaterialTheme.typography.headlineSmall, color = Night.ink)
            Text("Lunch or coffee break? Five phrases take three minutes.", style = MaterialTheme.typography.bodyMedium, color = Night.muted)
            Spacer(Modifier.height(Space.m))
            PrimaryButton("Review 5", onReview)
        }
        NowPlan.Kind.HEADING_HOME -> HeroCard(accent = Night.jade) {
            Text("COMMUTE", style = MonoStyle.copy(letterSpacing = 1.2.sp), color = Night.jade)
            Spacer(Modifier.height(Space.xs))
            Text("Heading home", style = MaterialTheme.typography.headlineSmall, color = Night.ink)
            Text("Phrases out loud, hands-free, for the drive.", style = MaterialTheme.typography.bodyMedium, color = Night.muted)
            Spacer(Modifier.height(Space.m))
            PrimaryButton("Drive mode", onDrive, color = Night.jade)
        }
        NowPlan.Kind.EVENING, NowPlan.Kind.AFTER_OPEN -> TonightJob(state, vm, startJob)
        NowPlan.Kind.AFTER_DONE -> HeroCard(accent = Night.jade) {
            val tomorrow = Routine.jobOn(state, LocalDate.now().plusDays(1))
            Text("EVENING DONE", style = MonoStyle.copy(letterSpacing = 1.2.sp), color = Night.jade)
            Spacer(Modifier.height(Space.xs))
            Text("Nice evening ✓", style = MaterialTheme.typography.headlineSmall, color = Night.ink)
            Text(
                "Tomorrow: ${Routine.text(tomorrow.task, state.herName)} at ${clockLabel(tomorrow.minutes)}.",
                style = MaterialTheme.typography.bodyMedium, color = Night.muted,
            )
            phrase?.let { Spacer(Modifier.height(Space.m)); PhraseOfDay(it, vm, "For the morning") }
        }
        NowPlan.Kind.WIND_DOWN -> HeroCard(accent = Night.violet) {
            Text("WIND DOWN", style = MonoStyle.copy(letterSpacing = 1.2.sp), color = Night.violet)
            Spacer(Modifier.height(Space.xs))
            Text("Rest up for tomorrow", style = MaterialTheme.typography.headlineSmall, color = Night.ink)
            Text("Up at ${clockLabel(state.wakeMinutes)}. You did enough today.", style = MaterialTheme.typography.bodyMedium, color = Night.muted)
            phrase?.let { Spacer(Modifier.height(Space.m)); PhraseOfDay(it, vm, "One to fall asleep on") }
        }
        NowPlan.Kind.MORNING -> HeroCard(accent = Night.coral) {
            phrase?.let { PhraseOfDay(it, vm, "PHRASE OF THE DAY") }
            Spacer(Modifier.height(Space.m))
            SecondaryButton("Drive mode", onDrive, color = Night.jade)
        }
        NowPlan.Kind.DAY -> HeroCard(accent = Night.coral) {
            phrase?.let { PhraseOfDay(it, vm, "PHRASE OF THE DAY") }
        }
    }
}

@Composable
fun PhraseOfDay(card: Card, vm: MainViewModel, label: String) {
    Row(Modifier.fillMaxWidth().pressClick { vm.speaker.say(card.hanzi) }, verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(label, style = MonoStyle.copy(letterSpacing = 1.sp), color = Night.sun)
            Spacer(Modifier.height(Space.xs))
            HanziText(card.hanzi, 26f, align = null)
            PinyinText(card.pinyin, style = MaterialTheme.typography.bodyMedium)
            Text(card.english, style = MaterialTheme.typography.bodySmall, color = Night.muted)
        }
        Icon(Icons.Rounded.PlayArrow, "Listen", tint = Night.sun)
    }
}

/**
 * Interactive 6-Pillar Jewel Strip: 6 colorful circular glyph badges + bold mono values
 * in one sleek, scannable row. Tap any pillar to jump straight to its home.
 */
@Composable
fun PillarStrip(state: AppState, onPillar: (Pillars.Id) -> Unit) {
    val day = today()
    val pillars = remember(state, day) { Pillars.all(state, day) }
    val colors = mapOf(
        Pillars.Id.TALK to Night.sun,
        Pillars.Id.CAREER to Night.violet,
        Pillars.Id.MONEY to Night.jade,
        Pillars.Id.HEALTH to Night.mint,
        Pillars.Id.FAITH to Night.coral,
        Pillars.Id.US to Night.rose,
    )
    GlassCard {
        Text("YOUR THREE YEARS", style = MonoStyle.copy(fontSize = 11.sp, letterSpacing = 1.2.sp), color = Night.muted)
        Spacer(Modifier.height(Space.m))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.xs)) {
            pillars.forEach { p ->
                val c = colors.getValue(p.id)
                Column(
                    Modifier
                        .weight(1f)
                        .heightIn(min = 64.dp)
                        .pressClick { onPillar(p.id) }
                        .padding(vertical = Space.xs),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    IconBadge(p.glyph, c, 36.dp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        p.value,
                        style = MonoStyle.copy(fontSize = 11.sp, fontWeight = FontWeight.Bold),
                        color = c,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        p.name,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = Night.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
