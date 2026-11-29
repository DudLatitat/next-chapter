package com.dudlatitat.nextchapter.speech

import android.content.Context
import com.dudlatitat.nextchapter.data.Anatomy

/**
 * Loads character anatomy (assets/anatomy.json, built in CI from Make Me a Hanzi, Arphic Public
 * License) once. Local builds don't have the file, so a missing asset just gives an empty map.
 * Read it off the main thread: the first call parses ~150 KB of JSON.
 */
object AnatomyAsset {
    @Volatile private var data: Map<String, Anatomy.Entry>? = null

    fun get(context: Context): Map<String, Anatomy.Entry> = data ?: synchronized(this) {
        data ?: try {
            Anatomy.parse(context.applicationContext.assets.open("anatomy.json").bufferedReader().use { it.readText() })
        } catch (_: Exception) {
            emptyMap()
        }.also { data = it }
    }
}
