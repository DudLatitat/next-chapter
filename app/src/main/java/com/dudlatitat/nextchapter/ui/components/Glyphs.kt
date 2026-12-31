package com.dudlatitat.nextchapter.ui.components

import androidx.compose.ui.graphics.Color
import com.dudlatitat.nextchapter.ui.theme.Night

/**
 * Single source of truth for feature character badges (`IconBadge`).
 * Prevents duplicate glyph collisions and enforces strict pillar color binding.
 */
enum class Glyph(val ch: String, private val colorProvider: () -> Color) {
    TALK("话", { Night.sun }),
    PHRASES("字", { Night.sun }),
    PLAY("玩", { Night.rose }),
    EVENING("晚", { Night.violet }),
    APLUS("考", { Night.violet }),
    EXAM_TEST("试", { Night.violet }),
    EXAM_DRILL("练", { Night.violet }),
    EXAM_DATE("日", { Night.sun }),
    CAREER("业", { Night.violet }),
    CERT_STUDY("读", { Night.violet }),
    DOMAINS("域", { Night.jade }),
    TIMER("时", { Night.violet }),
    ROUTINE_START("刻", { Night.sun }),
    FAITH("祷", { Night.pearl }),
    HEALTH("身", { Night.mint }),
    WINS("赢", { Night.sun }),
    QUIET_BREAK("静", { Night.violet }),
    HEARD_WORD("词", { Night.rose }),
    COMING_UP("近", { Night.sun }),
    LAST_WEEK("周", { Night.jade }),
    DRIVE("车", { Night.violet }),
    LISTEN("听", { Night.jade }),
    SPOT("找", { Night.sun }),
    FLIGHTS("机", { Night.rose }),
    MONEY("钱", { Night.jade }),
    PACKING("包", { Night.sun }),
    PAPERWORK("证", { Night.violet }),
    SETTINGS_HER("她", { Night.rose }),
    SETTINGS_REMIND("铃", { Night.sun }),
    SETTINGS_LEARN("学", { Night.jade }),
    SETTINGS_LOOK("看", { Night.pearl }),
    SETTINGS_TRIP("旅", { Night.violet }),
    SETTINGS_BACKUP("存", { Night.sun });

    val color: Color get() = colorProvider()
}
