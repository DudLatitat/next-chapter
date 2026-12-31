package com.dudlatitat.nextchapter.ui.learn

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.dudlatitat.nextchapter.MainViewModel
import com.dudlatitat.nextchapter.data.AppState
import com.dudlatitat.nextchapter.data.Deck
import com.dudlatitat.nextchapter.data.Pinyin
import com.dudlatitat.nextchapter.ui.components.GlassCard
import com.dudlatitat.nextchapter.ui.components.HanziText
import com.dudlatitat.nextchapter.ui.components.HapticKind
import com.dudlatitat.nextchapter.ui.components.LocalFeedback
import com.dudlatitat.nextchapter.ui.components.Pill
import com.dudlatitat.nextchapter.ui.components.PinyinText
import com.dudlatitat.nextchapter.ui.components.SubHeader
import com.dudlatitat.nextchapter.ui.components.rememberHaptic
import com.dudlatitat.nextchapter.ui.components.screenGutter
import com.dudlatitat.nextchapter.ui.theme.Night
import com.dudlatitat.nextchapter.ui.theme.Space

@Composable
internal fun DeckDetail(deck: Deck, state: AppState, vm: MainViewModel, onBack: () -> Unit, onAdd: () -> Unit) {
    BackHandler(onBack = onBack)
    val feedback = LocalFeedback.current
    val haptic = rememberHaptic()
    val cards = state.cards.filter { it.deck == deck.id }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = screenGutter(), vertical = Space.m),
        verticalArrangement = Arrangement.spacedBy(Space.m),
    ) {
        item {
            SubHeader(
                deck.title,
                onBack = onBack,
                zh = "${deck.hanzi} · tap to listen",
                handleBack = false,
                actions = {
                    if (deck.id == "mine") IconButton(onClick = onAdd) {
                        Icon(Icons.Rounded.Add, "Add phrase", tint = Night.sun)
                    }
                },
            )
        }
        items(cards, key = { it.id }) { card ->
            GlassCard(onClick = { vm.speaker.say(card.hanzi) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        HanziText(card.hanzi, 22f, align = null)
                        PinyinText(card.pinyin, style = MaterialTheme.typography.bodyMedium)
                        Text(card.english, style = MaterialTheme.typography.bodyMedium, color = Night.muted)
                    }
                    RealStar(state, card, vm)
                    when {
                        card.isKnown -> Pill("Known", Night.jade)
                        !card.isNew -> Pill("Learning", Night.violet)
                        else -> Pill("New", Night.muted)
                    }
                    if (card.custom) {
                        IconButton(onClick = {
                            haptic(HapticKind.Tap)
                            vm.deleteCard(card)
                            feedback?.showUndo("Deleted ${card.hanzi}") { vm.restoreCard(card) }
                        }) {
                            Icon(Icons.Rounded.Delete, "Delete ${card.hanzi}", tint = Night.muted)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AddPhraseDialog(initialHanzi: String = "", onDismiss: () -> Unit, onAdd: (String, String, String) -> Unit) {
    var hanzi by remember { mutableStateOf(initialHanzi) }
    var pinyin by remember { mutableStateOf(Pinyin.fromHanzi(initialHanzi) ?: "") }
    var english by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Night.ground1,
        title = { Text("Add a phrase") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Space.s)) {
                Text("Paste a line from WeChat you want to learn.", style = MaterialTheme.typography.bodySmall, color = Night.muted)
                OutlinedTextField(hanzi, { hanzi = it }, label = { Text("Chinese 中文") }, singleLine = false)
                OutlinedTextField(
                    pinyin, { pinyin = it }, label = { Text("Pinyin") }, singleLine = true,
                    trailingIcon = {
                        TextButton(onClick = { Pinyin.fromHanzi(hanzi)?.let { pinyin = it } }, enabled = hanzi.isNotBlank()) { Text("Auto") }
                    },
                )
                OutlinedTextField(english, { english = it }, label = { Text("Meaning") }, singleLine = false)
            }
        },
        confirmButton = {
            TextButton(onClick = { onAdd(hanzi, pinyin, english) }, enabled = hanzi.isNotBlank() && english.isNotBlank()) { Text("Add", color = Night.sun) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}
