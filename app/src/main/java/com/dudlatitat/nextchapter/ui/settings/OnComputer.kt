package com.dudlatitat.nextchapter.ui.settings

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.sp
import com.dudlatitat.nextchapter.BuildConfig
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.desktop.Desktop
import com.dudlatitat.nextchapter.desktop.DesktopServer
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.ListGroup
import com.dudlatitat.nextchapter.ui.components.ListRow
import com.dudlatitat.nextchapter.ui.components.LocalFeedback
import com.dudlatitat.nextchapter.ui.components.SecondaryButton
import com.dudlatitat.nextchapter.ui.components.SubHeader
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.theme.MonoStyle
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Space
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Settings → Use on my computer: phone-hosted LAN companion with Home Wi-Fi subnet safeguard,
 * Keystore-encrypted pairing tokens, and beta-isolated port (8091 on Beta, 8090 on Stable).
 */
@Composable
fun OnComputerScreen(vm: MainViewModel, onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val feedback = LocalFeedback.current
    var on by remember { mutableStateOf(Desktop.enabled(context)) }
    var homeOnly by remember { mutableStateOf(Desktop.homeOnly(context)) }
    var tick by remember { mutableIntStateOf(0) }
    val server by Desktop.server.collectAsState()
    val idle = remember { MutableStateFlow("") }
    val code by (server?.code ?: idle).collectAsState()
    val pairedLive by (server?.paired ?: MutableStateFlow(-1)).collectAsState()
    val paired = if (pairedLive >= 0) pairedLive else remember(tick) { Desktop.pairedCount(context) }
    val error by (server?.error ?: MutableStateFlow<String?>(null)).collectAsState()
    val addresses = remember(server, tick) { DesktopServer.localAddresses() }
    val trusted = remember(homeOnly, tick, addresses) { Desktop.isTrustedNetwork(context) }
    val savedSubnet = remember(tick) { Desktop.homeSubnet(context) }
    var remote by remember { mutableStateOf(false) }

    DisposableEffect(server, remote) {
        if (!remote) server?.openPairing()
        onDispose { server?.closePairing() }
    }
    if (remote) { RemoteScreen(server, vm) { remote = false }; return }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = screenGutter(), vertical = Space.m),
        verticalArrangement = Arrangement.spacedBy(Space.card),
    ) {
        SubHeader("Use on my computer", onBack = onBack, zh = if (BuildConfig.IS_BETA) "Beta · port ${BuildConfig.DESKTOP_PORT}" else null, handleBack = false)
        GlassCard(highlight = true) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Available on my computer", style = MaterialTheme.typography.titleMedium, color = Night.ink)
                    Text("Runs on home Wi-Fi while enabled.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                }
                Switch(
                    checked = on,
                    onCheckedChange = { v -> on = v; if (v) Desktop.start(context) else Desktop.stop(context); tick++ },
                    colors = SwitchDefaults.colors(checkedTrackColor = Night.sun, checkedThumbColor = MaterialTheme.colorScheme.onPrimary),
                )
            }
            if (on) {
                Spacer(Modifier.height(Space.m))
                when {
                    addresses.isEmpty() -> Text("Connect to Wi-Fi to view your address.", style = MaterialTheme.typography.titleSmall, color = Night.coral)
                    !trusted -> {
                        Text("Paused: foreign Wi-Fi detected", style = MaterialTheme.typography.titleSmall, color = Night.coral)
                        Text("Home Wi-Fi safeguard blocked access on this subnet (${savedSubnet ?: "unpinned"} expected).", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                        Spacer(Modifier.height(Space.s))
                        SecondaryButton("Trust this Wi-Fi", onClick = {
                            val sub = Desktop.trustCurrentNetwork(context)
                            tick++
                            feedback?.show(if (sub != null) "Trusted ${sub}x as home Wi-Fi" else "No Wi-Fi address found")
                        }, color = Night.sun)
                    }
                    else -> {
                        Text("Open on your computer:", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                        addresses.forEach { Text("http://$it:${BuildConfig.DESKTOP_PORT}", style = MonoStyle.copy(fontSize = 20.sp, lineHeight = 26.sp), color = Night.sun) }
                        Spacer(Modifier.height(Space.m))
                        if (code.isNotEmpty()) {
                            Text(if (paired > 0) "Pair another computer:" else "Pairing code (6 digits):", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                            Text(code.chunked(3).joinToString(" "), style = MonoStyle.copy(fontSize = 32.sp, lineHeight = 38.sp, letterSpacing = 4.sp), color = Night.ink)
                        }
                    }
                }
                error?.let { Text("Couldn't start: $it", style = MaterialTheme.typography.bodySmall, color = Night.coral) }
            }
            Spacer(Modifier.height(Space.s))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    when (paired) { 0 -> "No computers paired"; 1 -> "1 computer paired ✓"; else -> "$paired computers paired ✓" },
                    style = MaterialTheme.typography.bodyMedium, color = if (paired > 0) Night.jade else Night.muted, modifier = Modifier.weight(1f),
                )
                if (paired > 0) TextButton(onClick = { Desktop.forgetAll(context); tick++; feedback?.show("All computers unpaired") }) {
                    Text("Forget all", color = Night.coral)
                }
            }
        }

        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Home Wi-Fi only", style = MaterialTheme.typography.titleMedium, color = Night.ink)
                    Text(
                        if (savedSubnet != null) "Auto-pauses outside ${savedSubnet}x (blocks cafe/hotel Wi-Fi)."
                        else "Pins your current subnet when you pair.",
                        style = MaterialTheme.typography.bodySmall, color = Night.muted,
                    )
                }
                Switch(
                    checked = homeOnly,
                    onCheckedChange = { v -> homeOnly = v; Desktop.setHomeOnly(context, v); tick++ },
                    colors = SwitchDefaults.colors(checkedTrackColor = Night.jade, checkedThumbColor = MaterialTheme.colorScheme.onPrimary),
                )
            }
        }

        if (on && server != null && trusted) ListGroup {
            ListRow(
                "Phone remote",
                subtitle = "Review from the couch, speak answers, and scroll",
                divider = false,
                onClick = { remote = true },
            )
        }
    }
}
