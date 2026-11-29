package com.dudlatitat.nextchapter.data

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

/**
 * Character anatomy: what parts a character is made of and what each part gives (the meaning or
 * the sound), plus a one-line starter story for remembering it.
 *
 * Data: Make Me a Hanzi's dictionary.txt (github.com/skishore/makemeahanzi), Arphic Public
 * License, built into assets/anatomy.json in CI by tools/make_anatomy.py. Keep the credit.
 *
 * Pure Kotlin (no Android) so it can be unit-tested; the app loads the asset via AnatomyAsset.
 */
object Anatomy {
    data class Entry(
        val char: String,
        val meaning: String,
        val pinyin: String,
        val ids: String,
        val type: String,
        val hint: String,
        val semantic: String,
        val phonetic: String,
    )

    /** Reads anatomy.json ({"好": {"d","p","i","t","h","s","f"}}). Bad input gives an empty map. */
    fun parse(json: String): Map<String, Entry> = try {
        Json.parseToJsonElement(json).jsonObject.mapNotNull { (char, v) ->
            val o = v as? JsonObject ?: return@mapNotNull null
            fun f(k: String) = o[k]?.jsonPrimitive?.content.orEmpty()
            char to Entry(char, f("d"), f("p"), f("i"), f("t"), f("h"), f("s"), f("f"))
        }.toMap()
    } catch (_: Exception) {
        emptyMap()
    }

    private fun isCjk(c: Int) =
        c in 0x4E00..0x9FFF || c in 0x3400..0x4DBF || c in 0x2E80..0x2FD5 || c in 0x20000..0x2FFFF

    /** Component characters from the IDS string, without the ⿰…⿻ layout marks or "？" (unknown). */
    fun parts(e: Entry): List<String> = buildList {
        var i = 0
        while (i < e.ids.length) {
            val cp = e.ids.codePointAt(i)
            if (isCjk(cp) && cp !in 0x2FF0..0x2FFB) add(String(Character.toChars(cp)))
            i += Character.charCount(cp)
        }
    }

    /** What a part does in this character: "meaning", "sound", or null when the data doesn't say. */
    fun role(e: Entry, part: String): String? = when {
        part.isEmpty() -> null
        part == e.semantic -> "meaning"
        part == e.phonetic -> "sound"
        else -> null
    }

    /** The first sense of the definition, at most three words ("to believe, to wish" → "to believe"). */
    fun meaningShort(e: Entry): String {
        val first = e.meaning.split(';', ',').map { it.trim() }.firstOrNull { it.isNotEmpty() } ?: return ""
        return first.split(Regex("\\s+")).take(3).joinToString(" ")
    }

    /** A one-line starter memory story in plain English, or null if the data has nothing useful. */
    fun story(e: Entry, lookup: Map<String, Entry>): String? {
        fun meaningOf(p: String) = lookup[p]?.let { meaningShort(it) }.orEmpty()
        val hint = e.hint.trim()
        return when (e.type) {
            "pictophonetic" -> {
                val sem = e.semantic.takeIf { it.isNotEmpty() }?.let { s ->
                    val m = meaningOf(s).ifEmpty { hint }
                    if (m.isEmpty()) "$s hints at the meaning" else "$s ($m) hints at the meaning"
                }
                val pho = e.phonetic.takeIf { it.isNotEmpty() }?.let { p ->
                    val py = lookup[p]?.pinyin?.substringBefore(',')?.trim().orEmpty()
                    if (py.isEmpty()) "$p gives the sound" else "$p ($py) gives the sound"
                }
                listOfNotNull(sem, pho).joinToString("; ").ifEmpty { null }
            }
            "ideographic" -> {
                val bits = parts(e).map { p -> listOf(p, meaningOf(p)).filter { it.isNotEmpty() }.joinToString(" ") }
                val base = if (bits.size >= 2) bits.joinToString(" + ") else ""
                when {
                    base.isNotEmpty() && hint.isNotEmpty() -> "$base — $hint"
                    base.isNotEmpty() -> base
                    hint.isNotEmpty() -> hint
                    else -> null
                }
            }
            "pictographic" -> {
                val what = hint.ifEmpty { meaningShort(e) }
                when {
                    what.isEmpty() -> null
                    Regex("^(a|an|the)\\s", RegexOption.IGNORE_CASE).containsMatchIn(what) ->
                        "A picture of " + what.replaceFirstChar { it.lowercase() }
                    hint.isEmpty() -> "A picture of $what"
                    else -> "A picture: $what"
                }
            }
            else -> null
        }
    }
}
