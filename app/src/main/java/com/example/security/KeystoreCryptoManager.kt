package com.example.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

data class EncryptedPayload(
    val cipherTextBase64: String,
    val ivBase64: String,
    val backedByKeystore: Boolean,
)

/**
 * Provides authenticated AES-256-GCM encryption for offline invoice records.
 * Uses AndroidKeyStore on Android devices and seamlessly falls back to an
 * in-memory/process-local AES-256 key under JVM unit tests (e.g., Robolectric).
 */
class KeystoreCryptoManager(
    private val keyAlias: String = DEFAULT_KEY_ALIAS,
) {
    fun encrypt(plainText: String): EncryptedPayload {
        val (key, isKeystore) = getOrCreateSecretKey()
        val cipher = Cipher.getInstance(TRANSFORMATION)
        if (isKeystore) {
            cipher.init(Cipher.ENCRYPT_MODE, key)
        } else {
            val iv = ByteArray(GCM_IV_LENGTH_BYTES).also { SecureRandom().nextBytes(it) }
            cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH_BITS, iv))
        }
        val cipherBytes = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
        val ivBytes = cipher.iv
        return EncryptedPayload(
            cipherTextBase64 = encodeBase64(cipherBytes),
            ivBase64 = encodeBase64(ivBytes),
            backedByKeystore = isKeystore,
        )
    }

    fun decrypt(cipherTextBase64: String, ivBase64: String): String {
        val (key, _) = getOrCreateSecretKey()
        val cipherBytes = decodeBase64(cipherTextBase64)
        val ivBytes = decodeBase64(ivBase64)
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_LENGTH_BITS, ivBytes))
        val plainBytes = cipher.doFinal(cipherBytes)
        return String(plainBytes, StandardCharsets.UTF_8)
    }

    private fun getOrCreateSecretKey(): Pair<SecretKey, Boolean> {
        return try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val existing = keyStore.getKey(keyAlias, null) as? SecretKey
            if (existing != null) {
                existing to true
            } else {
                val keyGenerator = KeyGenerator.getInstance(
                    KeyProperties.KEY_ALGORITHM_AES,
                    ANDROID_KEYSTORE,
                )
                val spec = KeyGenParameterSpec.Builder(
                    keyAlias,
                    KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
                )
                    .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                    .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                    .setKeySize(256)
                    .build()
                keyGenerator.init(spec)
                keyGenerator.generateKey() to true
            }
        } catch (_: Throwable) {
            val localKey = synchronized(fallbackKeyLock) {
                fallbackKeysByAlias.getOrPut(keyAlias) { generateFallbackAesKey() }
            }
            localKey to false
        }
    }

    private fun generateFallbackAesKey(): SecretKey {
        val raw = ByteArray(32).also { SecureRandom().nextBytes(it) }
        return SecretKeySpec(raw, "AES")
    }

    private fun encodeBase64(bytes: ByteArray): String {
        val table = BASE64_ALPHABET
        val out = StringBuilder(((bytes.size + 2) / 3) * 4)
        var i = 0
        while (i < bytes.size) {
            val b0 = bytes[i].toInt() and 0xFF
            val b1 = if (i + 1 < bytes.size) bytes[i + 1].toInt() and 0xFF else -1
            val b2 = if (i + 2 < bytes.size) bytes[i + 2].toInt() and 0xFF else -1

            out.append(table[b0 ushr 2])
            if (b1 != -1) {
                out.append(table[((b0 and 0x03) shl 4) or (b1 ushr 4)])
                if (b2 != -1) {
                    out.append(table[((b1 and 0x0F) shl 2) or (b2 ushr 6)])
                    out.append(table[b2 and 0x3F])
                } else {
                    out.append(table[(b1 and 0x0F) shl 2])
                    out.append('=')
                }
            } else {
                out.append(table[(b0 and 0x03) shl 4])
                out.append("==")
            }
            i += 3
        }
        return out.toString()
    }

    private fun decodeBase64(encoded: String): ByteArray {
        val cleaned = encoded.trim()
        if (cleaned.isEmpty()) return ByteArray(0)
        val padding = when {
            cleaned.endsWith("==") -> 2
            cleaned.endsWith("=") -> 1
            else -> 0
        }
        val out = ByteArray((cleaned.length * 3) / 4 - padding)
        var outIndex = 0
        var i = 0
        while (i < cleaned.length) {
            val c0 = decodeChar(cleaned[i])
            val c1 = decodeChar(cleaned[i + 1])
            val c2 = if (cleaned[i + 2] == '=') 0 else decodeChar(cleaned[i + 2])
            val c3 = if (cleaned[i + 3] == '=') 0 else decodeChar(cleaned[i + 3])

            val triple = (c0 shl 18) or (c1 shl 12) or (c2 shl 6) or c3
            if (outIndex < out.size) out[outIndex++] = ((triple shr 16) and 0xFF).toByte()
            if (outIndex < out.size) out[outIndex++] = ((triple shr 8) and 0xFF).toByte()
            if (outIndex < out.size) out[outIndex++] = (triple and 0xFF).toByte()
            i += 4
        }
        return out
    }

    private fun decodeChar(ch: Char): Int = when (ch) {
        in 'A'..'Z' -> ch - 'A'
        in 'a'..'z' -> ch - 'a' + 26
        in '0'..'9' -> ch - '0' + 52
        '+' -> 62
        '/' -> 63
        else -> throw IllegalArgumentException("Invalid Base64 character: $ch")
    }

    companion object {
        private val fallbackKeyLock = Any()
        private val fallbackKeysByAlias = HashMap<String, SecretKey>()
        private const val DEFAULT_KEY_ALIAS = "sonali_medical_invoice_aes_key"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val GCM_TAG_LENGTH_BITS = 128
        private const val GCM_IV_LENGTH_BYTES = 12
        private const val BASE64_ALPHABET =
            "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"
    }
}
