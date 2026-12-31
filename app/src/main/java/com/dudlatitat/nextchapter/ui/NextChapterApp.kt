package com.dudlatitat.nextchapter.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Place
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.DayPlan
import com.dudlatitat.nextchapter.data.Life
import com.dudlatitat.nextchapter.data.Milestones
import com.dudlatitat.nextchapter.data.Payoff
import com.dudlatitat.nextchapter.data.Stats
import com.dudlatitat.nextchapter.data.today
import com.dudlatitat.nextchapter.ui.components.AppFeedback
import com.dudlatitat.nextchapter.ui.components.AppNav
import com.dudlatitat.nextchapter.ui.components.ColorTile
import com.dudlatitat.nextchapter.ui.components.DayClaim
import com.dudlatitat.nextchapter.ui.components.HapticKind
import com.dudlatitat.nextchapter.ui.components.LocalAppNav
import com.dudlatitat.nextchapter.ui.components.LocalFeedback
import com.dudlatitat.nextchapter.ui.components.LocalFocusMode
import com.dudlatitat.nextchapter.ui.components.LocalGlass
import com.dudlatitat.nextchapter.ui.components.LocalHideDock
import com.dudlatitat.nextchapter.ui.components.LocalLook
import com.dudlatitat.nextchapter.ui.components.LocalReduceMotion
import com.dudlatitat.nextchapter.ui.components.Look
import com.dudlatitat.nextchapter.ui.components.Motion
import com.dudlatitat.nextchapter.ui.components.ProvidePlanNav
import com.dudlatitat.nextchapter.ui.components.ReadableWidth
import com.dudlatitat.nextchapter.ui.components.isWide
import com.dudlatitat.nextchapter.ui.components.pressClick
import com.dudlatitat.nextchapter.ui.components.rememberHaptic
import com.dudlatitat.nextchapter.ui.components.uiPrefs
import com.dudlatitat.nextchapter.ui.learn.LearnScreen
import com.dudlatitat.nextchapter.ui.learn.SearchScreen
import com.dudlatitat.nextchapter.ui.life.LifeScreen
import com.dudlatitat.nextchapter.ui.move.MoveScreen
import com.dudlatitat.nextchapter.ui.settings.SettingsScreen
import com.dudlatitat.nextchapter.ui.theme.NextChapterTheme
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Space
import com.dudlatitat.nextchapter.ui.theme.StarryBackdrop
import com.dudlatitat.nextchapter.ui.today.TodayScreen
import com.dudlatitat.nextchapter.ui.today.tripModeOn

enum class Tab(val label: String, val icon: ImageVector, private val accentProvider: () -> Color) {
    TODAY("Now", Icons.Rounded.Home, { Night.coral }),
    LEARN("Speak", Icons.Rounded.Star, { Night.jade }),
    MOVE("Trip", Icons.Rounded.Place, { Night.rose }),
    LIFE("Life", Icons.Rounded.Person, { Night.violet });

    val accent: Color get() = accentProvider()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NextChapterApp(
    vm: MainViewModel,
    openStudy: Boolean = false,
    onStudyOpened: () -> Unit = {},
    openToday: Boolean = false,
    onTodayOpened: () -> Unit = {},
    openGo: String? = null,
    onGoOpened: () -> Unit = {},
) {
    val state by vm.state.collectAsStateWithLifecycle()
    var tab by rememberSaveable { mutableStateOf(Tab.TODAY) }
    var startReview by rememberSaveable { mutableStateOf(false) }
    var startRedo by rememberSaveable { mutableStateOf(false) }
    var startTool by rememberSaveable { mutableStateOf<String?>(null) }
    var startAPlus by rememberSaveable { mutableStateOf(false) }
    var startLife by rememberSaveable { mutableStateOf<String?>(null) }
    var startDeck by rememberSaveable { mutableStateOf<String?>(null) }

    val fresh = remember(state) { Milestones.fresh(state) }
    val quiet = tab == Tab.LEARN || Life.isCallTime(java.time.LocalTime.now())
    if (fresh.isNotEmpty() && !quiet) AlertDialog(
        onDismissRequest = { vm.seeMilestones(fresh.map { it.id }) },
        containerColor = Night.sheet,
        title = { Text(if (fresh.size == 1) "${fresh[0].emoji} ${fresh[0].title}!" else "🏅 ${fresh.size} new milestones!") },
        text = { Column { fresh.forEach { Text("${it.emoji}  ${it.title}: ${it.detail}") } } },
        confirmButton = { TextButton(onClick = { vm.seeMilestones(fresh.map { it.id }) }) { Text("太好了!", color = Night.sun) } },
    )
    var settings by rememberSaveable { mutableStateOf(false) }
    var searching by rememberSaveable { mutableStateOf(false) }
    var quickOpen by remember { mutableStateOf(false) }

    LaunchedEffect(openStudy) {
        if (openStudy) { settings = false; startReview = true; tab = Tab.LEARN; onStudyOpened() }
    }
    LaunchedEffect(openGo) {
        when (openGo) {
            null -> return@LaunchedEffect
            "review" -> { startReview = true; tab = Tab.LEARN }
            "add", "drive", "callouts", "dinner" -> { startTool = openGo; tab = Tab.LEARN }
            "aplus" -> { startAPlus = true; tab = Tab.LIFE }
        }
        settings = false
        onGoOpened()
    }
    LaunchedEffect(openToday) {
        if (openToday) { settings = false; tab = Tab.TODAY; onTodayOpened() }
    }

    val tabStates = rememberSaveableStateHolder()
    val resets = remember { mutableStateMapOf<Tab, Int>() }
    androidx.activity.compose.BackHandler(enabled = tab != Tab.TODAY) { tab = Tab.TODAY }

    var returnToday by rememberSaveable { mutableStateOf(false) }
    val backToToday: () -> Unit = { if (returnToday) { returnToday = false; tab = Tab.TODAY } }
    val wide = isWide()
    val focusMode = remember { mutableStateOf(false) }
    val hideDock = remember { mutableStateOf(0) }
    val pick: (Tab) -> Unit = { t ->
        returnToday = false
        if (tab == t) { tabStates.removeState("${t.name}-${resets[t] ?: 0}"); resets[t] = (resets[t] ?: 0) + 1 } else tab = t
    }

    val planNav: (DayPlan.Item) -> Unit = { item ->
        when (item.kind) {
            DayPlan.Kind.REVIEW -> { startReview = true; tab = Tab.LEARN }
            DayPlan.Kind.PLAY -> { startTool = item.tool; tab = Tab.LEARN }
            DayPlan.Kind.LIFE -> if (item.tool == "aplus") { startAPlus = true; tab = Tab.LIFE } else { returnToday = false; tab = Tab.TODAY }
        }
    }
    val day = today()
    val claim = remember(state, day) { Payoff.claimDue(state, day) }
    val callTime = Life.isCallTime(java.time.LocalTime.now())

    val context = LocalContext.current
    val ui = remember { uiPrefs(context) }
    val look = remember {
        Look(
            mutableStateOf(ui.getBoolean("look.glass", true)),
            mutableStateOf(ui.getBoolean("look.calm", false)),
            mutableStateOf(ui.getString("look.theme", "auto") ?: "auto"),
        )
    }
    val localHour = remember { java.time.LocalTime.now().hour }
    val useLight = when (look.theme.value) {
        "light" -> true
        "dark" -> false
        "trip" -> state.tripModeOn() || localHour in 6..19
        else -> localHour in 6..19 // Auto: Sunlit Editorial by day, Deep Ink after 8 PM
    }
    val systemCalm = remember {
        android.provider.Settings.Global.getFloat(context.contentResolver, android.provider.Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
    }
    val reduceMotion = look.calm.value || systemCalm
    val snackbarHost = remember { SnackbarHostState() }
    val snackbarScope = rememberCoroutineScope()
    val feedback = remember(snackbarHost, snackbarScope) { AppFeedback(snackbarHost, snackbarScope) }
    val appNav = remember { AppNav(openSearch = { searching = true }, openSettings = { settings = true }) }

    NextChapterTheme(light = useLight) {
        CompositionLocalProvider(
            LocalAppNav provides appNav,
            LocalLook provides look,
            LocalGlass provides look.glass.value,
            LocalFocusMode provides focusMode,
            LocalHideDock provides hideDock,
            LocalReduceMotion provides reduceMotion,
            LocalFeedback provides feedback,
        ) {
            ProvidePlanNav(planNav) {
                Box(Modifier.fillMaxSize()) {
                    StarryBackdrop()
                    Row(Modifier.fillMaxSize()) {
                        if (wide && !focusMode.value) {
                            FloatingFoldRail(current = tab, onPick = pick, onQuick = { quickOpen = true })
                        }
                        AnimatedContent(
                            tab,
                            Modifier.weight(1f).then(if (searching || settings) Modifier.clearAndSetSemantics { } else Modifier),
                            transitionSpec = { Motion.fadeThrough(reduceMotion) },
                            label = "tab",
                        ) { t ->
                            tabStates.SaveableStateProvider("${t.name}-${resets[t] ?: 0}") {
                                when (t) {
                                    Tab.TODAY -> TodayScreen(
                                        state, vm,
                                        onStudy = { startReview = true; returnToday = true; tab = Tab.LEARN },
                                        onOpenMove = { tab = Tab.MOVE },
                                        onSettings = { settings = true },
                                        onRedo = { startRedo = true; returnToday = true; tab = Tab.LEARN },
                                        onPhrasebook = { startTool = "phrasebook"; tab = Tab.LEARN },
                                        onOpenLife = { tab = Tab.LIFE },
                                        onAPlus = { startAPlus = true; returnToday = true; tab = Tab.LIFE },
                                        onTool = { tId ->
                                            if (tId.startsWith("deck:")) {
                                                startDeck = tId.removePrefix("deck:")
                                                returnToday = true
                                                tab = Tab.LEARN
                                            } else {
                                                startTool = tId
                                                returnToday = true
                                                tab = Tab.LEARN
                                            }
                                        },
                                        onLifePage = { startLife = it; tab = Tab.LIFE },
                                        onOpenChinese = { tab = Tab.LEARN },
                                    )
                                    Tab.LEARN -> LearnScreen(
                                        state, vm,
                                        startReview = startReview,
                                        onReviewStarted = { startReview = false; startRedo = false; startTool = null },
                                        startRedo = startRedo,
                                        startTool = startTool,
                                        startDeck = startDeck,
                                        onDeckOpened = { startDeck = null },
                                        onLeave = backToToday,
                                    )
                                    Tab.MOVE -> MoveScreen(state, vm)
                                    Tab.LIFE -> LifeScreen(
                                        state, vm,
                                        startAPlus = startAPlus,
                                        onStarted = { startAPlus = false },
                                        startPage = startLife,
                                        onPageStarted = { startLife = null },
                                        onLeave = backToToday,
                                    )
                                }
                            }
                        }
                    }

                    // Detached Floating Capsule Glass Dock with Center (+) Quick-Action Orb
                    val showDock = !wide && !focusMode.value && hideDock.value == 0 && !settings && !searching
                    AnimatedVisibility(
                        visible = showDock,
                        enter = slideInVertically(tween(220, easing = Motion.Emph)) { it } + fadeIn(tween(180)),
                        exit = slideOutVertically(tween(160, easing = Motion.EmphAcc)) { it } + fadeOut(tween(120)),
                        modifier = Modifier.align(Alignment.BottomCenter),
                    ) {
                        FloatingDock(current = tab, onPick = pick, onQuick = { quickOpen = true })
                    }

                    // App-level Snackbar host (sits cleanly above the floating dock)
                    SnackbarHost(
                        hostState = snackbarHost,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(bottom = if (showDock) 86.dp else Space.l, start = Space.l, end = Space.l),
                    ) { data ->
                        Snackbar(
                            snackbarData = data,
                            shape = RoundedCornerShape(16.dp),
                            containerColor = Night.sheet,
                            contentColor = Night.ink,
                            actionColor = Night.sun,
                        )
                    }

                    // Settings overlay
                    AnimatedVisibility(
                        settings,
                        enter = slideInVertically(tween(220, easing = Motion.Emph)) { it / 10 } + fadeIn(tween(180)),
                        exit = slideOutVertically(tween(160, easing = Motion.EmphAcc)) { it / 10 } + fadeOut(tween(140)),
                    ) {
                        Box(
                            Modifier.fillMaxSize().clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                            ) { },
                        ) {
                            StarryBackdrop()
                            Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                                ReadableWidth { SettingsScreen(state, vm, onBack = { settings = false }) }
                            }
                        }
                    }

                    // Search overlay
                    AnimatedVisibility(
                        searching,
                        enter = fadeIn(tween(180)) + slideInVertically(tween(220, easing = Motion.Emph)) { it / 12 },
                        exit = fadeOut(tween(140)),
                    ) {
                        Box(Modifier.fillMaxSize().clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { }) {
                            StarryBackdrop()
                            Box(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
                                ReadableWidth {
                                    SearchScreen(state, vm, onBack = { searching = false }, onDeck = { searching = false; startDeck = it; tab = Tab.LEARN })
                                }
                            }
                        }
                    }

                    // Once-a-day completion moment
                    AnimatedVisibility(
                        claim && tab == Tab.TODAY && !settings && !searching && !callTime,
                        enter = fadeIn(tween(400)),
                        exit = fadeOut(tween(300)) + scaleOut(tween(300), targetScale = 1.04f),
                    ) {
                        DayClaim(state, remember(state, day) { Stats.streak(state, day) }) { vm.celebrate(day) }
                    }

                    // Global Quick-Action Sheet from the Center (+) Orb
                    if (quickOpen) {
                        ModalBottomSheet(
                            onDismissRequest = { quickOpen = false },
                            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                            containerColor = Night.sheet,
                        ) {
                            Column(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = Space.x)
                                    .padding(bottom = Space.xxl),
                                verticalArrangement = Arrangement.spacedBy(Space.s),
                            ) {
                                Text("Quick actions", style = MaterialTheme.typography.titleLarge, color = Night.ink)
                                Spacer(Modifier.height(Space.xs))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                                    ColorTile(Night.coral, Modifier.weight(1f), onClick = {
                                        quickOpen = false; startTool = "blitz"; returnToday = true; tab = Tab.LEARN
                                    }) {
                                        Text("⚡ 60s Blitz", style = MaterialTheme.typography.titleSmall, color = Night.ink)
                                        Text(
                                            if (state.blitzBest > 0) "Best ${state.blitzBest} pts" else "Rapid-fire sprint",
                                            style = MaterialTheme.typography.bodySmall, color = Night.muted,
                                        )
                                    }
                                    ColorTile(Night.sun, Modifier.weight(1f), onClick = {
                                        quickOpen = false; startReview = true; returnToday = true; tab = Tab.LEARN
                                    }) {
                                        Text("▶ Daily Review", style = MaterialTheme.typography.titleSmall, color = Night.ink)
                                        Text("SRS flashcard theater", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                                    ColorTile(Night.mint, Modifier.weight(1f), onClick = {
                                        quickOpen = false
                                        vm.addCalories(250)
                                        feedback.showUndo("+250 cal logged") { vm.undoCalories() }
                                    }) {
                                        Text("🍽 +250 Cal", style = MaterialTheme.typography.titleSmall, color = Night.ink)
                                        Text("Instant fuel log", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                                    }
                                    ColorTile(Night.jade, Modifier.weight(1f), onClick = {
                                        quickOpen = false; startTool = "add"; tab = Tab.LEARN
                                    }) {
                                        Text("＋ Add Phrase", style = MaterialTheme.typography.titleSmall, color = Night.ink)
                                        Text("Auto-pinyin + voice", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                                    }
                                }
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                                    ColorTile(Night.violet, Modifier.weight(1f), onClick = {
                                        quickOpen = false; startTool = "drive"; returnToday = true; tab = Tab.LEARN
                                    }) {
                                        Text("🚗 Drive Mode", style = MaterialTheme.typography.titleSmall, color = Night.ink)
                                        Text("Hands-free audio", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                                    }
                                    ColorTile(Night.rose, Modifier.weight(1f), onClick = {
                                        quickOpen = false; startTool = "sky"; returnToday = true; tab = Tab.LEARN
                                    }) {
                                        Text("🌌 Phrase Sky", style = MaterialTheme.typography.titleSmall, color = Night.ink)
                                        Text("Living star map", style = MaterialTheme.typography.bodySmall, color = Night.muted)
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

/** Bespoke detached floating capsule rail for Galaxy Z Fold unfolded inner display. */
@Composable
private fun FloatingFoldRail(current: Tab, onPick: (Tab) -> Unit, onQuick: () -> Unit) {
    val haptic = rememberHaptic()
    Column(
        Modifier
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(start = Space.m, top = Space.m, bottom = Space.m, end = Space.xs)
            .width(74.dp)
            .clip(RoundedCornerShape(32.dp))
            .background(Night.tabBar)
            .border(1.dp, Night.outline.copy(alpha = 0.7f), RoundedCornerShape(32.dp))
            .padding(vertical = Space.m, horizontal = Space.s),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(Space.s),
    ) {
        Box(
            Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Night.ctaBrush)
                .pressClick(haptic = false) { haptic(HapticKind.Success); onQuick() },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Add, "Quick actions", tint = if (Night.isLight) Color.White else Night.onSun)
        }
        Spacer(Modifier.weight(1f))
        Tab.entries.forEach { t ->
            val selected = t == current
            val c = t.accent
            val bg by animateColorAsState(if (selected) c else Color.Transparent, label = "railBg")
            val fg by animateColorAsState(if (selected) (if (Night.isLight) Color.White else Night.onSun) else Night.muted, label = "railFg")
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(bg)
                    .pressClick(haptic = false) { haptic(HapticKind.Select); onPick(t) }
                    .padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(t.icon, t.label, tint = fg)
                Spacer(Modifier.height(2.dp))
                Text(t.label, style = MaterialTheme.typography.labelSmall, color = fg, maxLines = 1, softWrap = false)
            }
        }
        Spacer(Modifier.weight(1f))
    }
}

/**
 * Detached floating glass capsule dock with Center (+) Quick-Action Orb:
 * [Now] [Speak]  (+)  [Trip] [Life] — safe on narrow Fold cover screens.
 */
@Composable
private fun FloatingDock(current: Tab, onPick: (Tab) -> Unit, onQuick: () -> Unit) {
    val haptic = rememberHaptic()
    val tabs = Tab.entries // TODAY, LEARN, MOVE, LIFE
    Row(
        Modifier
            .navigationBarsPadding()
            .padding(horizontal = Space.s, vertical = Space.m)
            .fillMaxWidth()
            .clip(CircleShape)
            .background(Night.tabBar)
            .border(
                1.dp,
                if (Night.isLight) Night.outline.copy(alpha = 0.85f) else Color.White.copy(alpha = 0.14f),
                CircleShape,
            )
            .padding(horizontal = 6.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        tabs.take(2).forEach { t -> DockTabPill(t, t == current, Modifier.weight(if (t == current) 1.65f else 1f)) { haptic(HapticKind.Select); onPick(t) } }

        // Signature Center (+) Quick-Action Orb
        Box(
            Modifier
                .padding(horizontal = 3.dp)
                .size(46.dp)
                .clip(CircleShape)
                .background(Night.ctaBrush)
                .pressClick(haptic = false) {
                    haptic(HapticKind.Success)
                    onQuick()
                },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Add, contentDescription = "Quick actions", tint = if (Night.isLight) Color.White else Night.onSun)
        }

        tabs.drop(2).forEach { t -> DockTabPill(t, t == current, Modifier.weight(if (t == current) 1.65f else 1f)) { haptic(HapticKind.Select); onPick(t) } }
    }
}

@Composable
private fun DockTabPill(tab: Tab, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val accent = tab.accent
    val pillBg by animateColorAsState(if (selected) accent else Color.Transparent, label = "dockBg")
    val fg by animateColorAsState(
        if (selected) (if (Night.isLight) Color.White else Night.onSun) else Night.muted,
        label = "dockFg",
    )
    Row(
        modifier
            .animateContentSize(tween(200, easing = Motion.Emph))
            .heightIn(min = 46.dp)
            .clip(CircleShape)
            .background(pillBg)
            .pressClick(haptic = false, onClick = onClick)
            .padding(horizontal = 8.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(tab.icon, contentDescription = tab.label, tint = fg)
        if (selected) {
            Spacer(Modifier.width(4.dp))
            Text(tab.label, style = MaterialTheme.typography.labelMedium, color = fg, maxLines = 1, softWrap = false)
        }
    }
}
