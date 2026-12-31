package com.dudlatitat.nextchapter.security

import android.content.SharedPreferences
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Zero-dependency Android Keystore AES-256-GCM encryption for on-device secrets (SerpApi key,
 * desktop pairing tokens). Transparently migrates legacy plaintext SharedPreferences entries and
 * never pulls in Google Play Services or external crypto libraries.
 */
object SecretStore {
    private const val PROVIDER = "AndroidKeyStore"
    private const val ALIAS = "next_chapter_secrets_v1"
    private const val PREFIX = "enc1:"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_BYTES = 12
    private const val TAG_BITS = 128

    private fun key(): SecretKey? = try {
        val ks = KeyStore.getInstance(PROVIDER).apply { load(null) }
        (ks.getKey(ALIAS, null) as? SecretKey) ?: KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, PROVIDER).run {
            init(
                KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build(),
            )
            generateKey()
        }
    } catch (_: Exception) {
        null
    }

    private fun encrypt(plain: String): String {
        val k = key() ?: return plain
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, k)
            val iv = cipher.iv
            val ct = cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
            val combined = ByteArray(iv.size + ct.size)
            System.arraycopy(iv, 0, combined, 0, iv.size)
            System.arraycopy(ct, 0, combined, iv.size, ct.size)
            PREFIX + Base64.encodeToString(combined, Base64.NO_WRAP)
        } catch (_: Exception) {
            plain
        }
    }

    private fun decrypt(stored: String): String? {
        if (!stored.startsWith(PREFIX)) return stored
        val k = key() ?: return null
        return try {
            val combined = Base64.decode(stored.removePrefix(PREFIX), Base64.NO_WRAP)
            if (combined.size <= IV_BYTES) return null
            val iv = combined.copyOfRange(0, IV_BYTES)
            val ct = combined.copyOfRange(IV_BYTES, combined.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, k, GCMParameterSpec(TAG_BITS, iv))
            String(cipher.doFinal(ct), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    /** Reads a secret string, transparently migrating any legacy plaintext value to Keystore encryption. */
    fun getString(prefs: SharedPreferences, name: String): String? {
        val raw = prefs.getString(name, null) ?: return null
        if (!raw.startsWith(PREFIX)) {
            if (raw.isNotBlank()) putString(prefs, name, raw)
            return raw
        }
        return decrypt(raw)
    }

    fun putString(prefs: SharedPreferences, name: String, value: String?) {
        if (value.isNullOrBlank()) prefs.edit().remove(name).apply()
        else prefs.edit().putString(name, encrypt(value)).apply()
    }

    /** Reads a set of secret strings (e.g., paired computer tokens), migrating plaintext entries automatically. */
    fun getStringSet(prefs: SharedPreferences, name: String): Set<String> {
        val raw = prefs.getStringSet(name, emptySet()).orEmpty()
        if (raw.isEmpty()) return emptySet()
        var needsMigration = false
        val out = raw.mapNotNull { entry ->
            if (!entry.startsWith(PREFIX)) needsMigration = true
            decrypt(entry)
        }.filter { it.isNotBlank() }.toSet()
        if (needsMigration && out.isNotEmpty()) putStringSet(prefs, name, out)
        return out
    }

    fun putStringSet(prefs: SharedPreferences, name: String, values: Set<String>) {
        val enc = values.filter { it.isNotBlank() }.map { encrypt(it) }.toSet()
        prefs.edit().putStringSet(name, enc).apply()
    }
}
