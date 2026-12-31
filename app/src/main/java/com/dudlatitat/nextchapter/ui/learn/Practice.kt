package com.dudlatitat.nextchapter.ui.learn

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.DayPlan
import com.dudlatitat.nextchapter.data.Path
import com.dudlatitat.nextchapter.data.Ready
import com.dudlatitat.nextchapter.data.today
import com.dudlatitat.nextchapter.ui.components.Glyph
import com.dudlatitat.nextchapter.ui.components.IconBadge
import com.dudlatitat.nextchapter.ui.components.ListGroup
import com.dudlatitat.nextchapter.ui.components.ListRow
import com.dudlatitat.nextchapter.ui.components.SegmentedChips
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.components.uiPrefs
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Radius
import com.dudlatitat.nextchapter.ui.theme.Space

/**
 * The Chinese tab's practice tools, grouped into three clear situations with segmented switching.
 */
object PracticeTools {
    data class Tool(val id: String, val zh: String, val name: String, val blurb: String)
    data class Situation(val id: String, val zh: String, val name: String, val blurb: String, val colorProvider: () -> Color, val tools: List<Tool>) {
        val color: Color get() = colorProvider()
    }

    private fun t(id: String, zh: String, name: String, blurb: String) = Tool(id, zh, name, blurb)

    val situations = listOf(
        Situation(
            "family", "家人", "Family & faith", "Her family, manners, prayer", { Night.rose }, listOf(
                t("family", "家谱", "Her family", "Who's who, and how to greet them"),
                t("culture", "礼节", "Etiquette", "Manners at her family's table"),
                t("prayer", "祷告", "Prayer", "Learn a prayer by heart, rung by rung"),
            ),
        ),
        Situation(
            "talk", "对话", "Talk & text", "Scenes, chats, typing, phrasebook", { Night.jade }, listOf(
                t("path", "基础", "Conversation path", "Common phrases five at a time, then a real conversation"),
                t("placement", "测试", "Placement test", "10 minutes: a baseline to measure real progress"),
                t("dinner", "对话", "Talk", "Act out scenes, or just listen"),
                t("texts", "微信", "Texts", "Reply to WeChat chats"),
                t("sprint", "打字", "Typing sprint", "Type pinyin fast"),
                t("build", "造句", "Build", "Make your own sentences"),
                t("phrasebook", "救急", "Phrasebook", "Emergency phrases to show or play"),
            ),
        ),
        Situation(
            "play", "玩", "Play & drill", "Callouts, ears, tones, reading", { Night.sun }, listOf(
                t("callouts", "喊话", "Callouts", "Game callouts, said out loud"),
                t("numbers", "听价格", "Number ears", "Hear prices and times"),
                t("tones", "声调", "Tones", "Hear and say the four tones"),
                t("drive", "开车", "Drive", "Hands-free practice for the car"),
                t("stories", "故事", "Stories", "Short reads, tap any word"),
                t("grammar", "语法", "Grammar", "Patterns in quick quizzes"),
                t("chars", "汉字", "Characters", "One a day, taken apart, with your story"),
                t("spot", "找字", "Spot it", "Pick the right character from look-alikes"),
                t("writing", "写字", "Writing", "Write characters stroke by stroke"),
            ),
        ),
    )

    fun tool(id: String): Tool? = situations.flatMap { it.tools }.firstOrNull { it.id == id }
}

/** "Next up": today's game if you haven't played yet, else the next readiness piece. */
@Composable
fun SuggestedNext(state: AppState, onTool: (String) -> Unit, onDeck: (String) -> Unit) {
    val day = today()
    val play = remember(state, day) { DayPlan.today(state, day) }.items.first { it.kind == DayPlan.Kind.PLAY }
    val game: String? = if (play.done) null else play.tool
    val piece = remember(state) { Ready.family(state) }.next?.missing?.firstOrNull { it.tool != null }
    val pieceTool: String? = piece?.tool
    val (label, go) = when {
        game != null -> {
            val t = PracticeTools.tool(game)
            (if (game == "path") "Today's pack · ${Path.next(state)?.title ?: "Conversation path"}" else "Today's game · ${t?.zh ?: ""} ${t?.name ?: game}") to { onTool(game) }
        }
        piece != null && pieceTool != null -> {
            "Next for her family · ${piece.label}" to {
                when {
                    pieceTool.startsWith("deck:") -> onDeck(pieceTool.removePrefix("deck:"))
                    pieceTool.startsWith("talk:") -> onTool("dinner")
                    pieceTool.startsWith("texts:") -> onTool("texts")
                    else -> onTool(pieceTool)
                }
            }
        }
        else -> return
    }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).pressClick(onClick = go).clip(RoundedCornerShape(Radius.lg))
            .background(Night.rose.copy(alpha = if (Night.isLight) 0.14f else 0.22f)).padding(horizontal = Space.m, vertical = Space.s),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(Glyph.PLAY, 36.dp, filled = true)
        Spacer(Modifier.width(Space.m))
        Text(label, style = MaterialTheme.typography.titleSmall, color = Night.ink, modifier = Modifier.weight(1f), maxLines = 2, overflow = TextOverflow.Ellipsis)
        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, null, tint = Night.rose)
    }
}

/** What a tool's row says under its name: your best, or that you played it today. */
fun toolStatus(state: AppState, id: String, day: Long): String? {
    val todayLabel = if (state.played[id] == day) "played today ✓" else null
    val best = when (id) {
        "callouts" -> state.calloutBest.takeIf { it > 0 }?.let { "best $it" }
        "numbers" -> state.numbersBest.takeIf { it > 0 }?.let { "best $it" }
        "sprint" -> state.sprintBest.takeIf { it > 0 }?.let { "best $it/min" }
        "dinner" -> state.dinnerBest.size.takeIf { it > 0 }?.let { "$it scenes played" }
        "texts" -> state.textBest.size.takeIf { it > 0 }?.let { "$it chats done" }
        "prayer" -> state.prayerSteps.values.maxOrNull()?.takeIf { it > 0 }?.let { "rung $it" }
        "family" -> state.familyNames.size.takeIf { it > 0 }?.let { "$it names saved" }
        else -> null
    }
    return listOfNotNull(todayLabel, best).joinToString(" · ").ifEmpty { null }
}

/** Practice, by situation: segmented chips with its tools listed right underneath. */
@Composable
fun SituationPanel(state: AppState, onTool: (String) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { uiPrefs(context) }
    var pick by rememberSaveable { mutableIntStateOf(prefs.getInt("learn.situation", 0).coerceIn(0, PracticeTools.situations.lastIndex)) }
    val day = today()
    Column {
        SegmentedChips(
            PracticeTools.situations.map { "${it.zh} ${it.name.substringBefore(" &")}" to it.color }, pick,
            onSelect = { pick = it; prefs.edit().putInt("learn.situation", it).apply() },
        )
        Spacer(Modifier.height(Space.m))
        val sit = PracticeTools.situations[pick]
        AnimatedContent(sit, transitionSpec = {
            fadeIn(tween(180, delayMillis = 40)) togetherWith fadeOut(tween(120))
        }, label = "situation") { s ->
            ListGroup {
                s.tools.forEachIndexed { i, t ->
                    val status = toolStatus(state, t.id, day)
                    ListRow(
                        t.name, subtitle = status ?: t.blurb, divider = i < s.tools.lastIndex,
                        leading = { IconBadge(t.zh, s.color, 44.dp) },
                        onClick = { onTool(t.id) },
                    )
                }
            }
        }
    }
}
