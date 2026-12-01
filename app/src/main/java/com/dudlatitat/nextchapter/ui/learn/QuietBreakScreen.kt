package com.dudlatitat.nextchapter.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Grade
import com.dudlatitat.nextchapter.data.QuietBreak
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.HanziText
import com.dudlatitat.nextchapter.ui.components.HeroCard
import com.dudlatitat.nextchapter.ui.components.PinyinText
import com.dudlatitat.nextchapter.ui.components.PrimaryButton
import com.dudlatitat.nextchapter.ui.components.SecondaryButton
import com.dudlatitat.nextchapter.ui.components.SubHeader
import com.dudlatitat.nextchapter.ui.components.readable
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.theme.Night

/**
 * 安静练习 · A quiet break (for work): five phrases you've learned, English first. Say each in
 * your head or whisper it, then check; "Got it" / "Again" count in your reviews. Then a short,
 * silent Spot the character round. No mic, no sound unless you tap 🔊.
 */
@Composable
fun QuietBreakScreen(state: AppState, vm: MainViewModel, onBack: () -> Unit) {
    com.dudlatitat.nextchapter.ui.components.FocusMode()
    val cards = remember { QuietBreak.pick(state) }
    var i by remember { mutableIntStateOf(0) }
    var shown by remember { mutableStateOf(false) }
    var got by remember { mutableIntStateOf(0) }
    var spot by remember { mutableStateOf(false) }
    if (spot) { SpotScreen(state, vm, onBack = onBack, n = 5, quiet = true); return }
    BackHandler(onBack = onBack)
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).readable().padding(horizontal = screenGutter())) {
        SubHeader("Quiet break", onBack, zh = "安静练习 · no sound needed")
        if (cards.isEmpty()) {
            GlassCard { Text("Finish your first conversation pack and its phrases show up here.", style = MaterialTheme.typography.bodyMedium, color = Night.muted) }
            return@Column
        }
        if (i >= cards.size) {
            Spacer(Modifier.height(12.dp))
            HeroCard(accent = Night.jade) {
                Text("$got of ${cards.size} from memory 🤫", style = MaterialTheme.typography.headlineSmall, color = Night.jade)
                Text("Those all count in your reviews. One quick silent round of Spot the character?", style = MaterialTheme.typography.bodyMedium, color = Night.muted)
                Spacer(Modifier.height(14.dp))
                PrimaryButton("Spot the character · 5", { spot = true }, Modifier.fillMaxWidth(), color = Night.rose)
                TextButton(onClick = onBack, modifier = Modifier.align(Alignment.CenterHorizontally)) { Text("Back to work", color = Night.muted) }
            }
            return@Column
        }
        val c = cards[i]
        Text("${i + 1} of ${cards.size}", style = MaterialTheme.typography.labelMedium, color = Night.muted, modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(10.dp))
        GlassCard(highlight = true) {
            Column(Modifier.fillMaxWidth().heightIn(min = 170.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Text("How do you say", style = MaterialTheme.typography.labelMedium, color = Night.muted)
                Text(c.english, style = MaterialTheme.typography.headlineSmall, color = Night.ink, textAlign = TextAlign.Center)
                AnimatedVisibility(shown, enter = fadeIn()) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(top = 12.dp)) {
                        HanziText(c.hanzi, 40f)
                        PinyinText(c.pinyin, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                        TextButton(onClick = { vm.speaker.say(c.hanzi) }) { Text("🔊 hear it", color = Night.muted) }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
        if (!shown) {
            Text("Say it in your head, or whisper it. Then check.", style = MaterialTheme.typography.bodyMedium, color = Night.muted, modifier = Modifier.align(Alignment.CenterHorizontally))
            Spacer(Modifier.height(10.dp))
            PrimaryButton("Show me", { shown = true }, Modifier.fillMaxWidth())
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                SecondaryButton("Again", { vm.grade(c, Grade.AGAIN, "quiet"); shown = false; i++ }, Modifier.weight(1f))
                PrimaryButton("Got it", { vm.grade(c, Grade.GOOD, "quiet"); got++; shown = false; i++ }, Modifier.weight(1f), color = Night.jade)
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}
