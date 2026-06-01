package com.example.data.security

import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Secure PIN/password hashing using PBKDF2-HMAC-SHA256 with a random per-user salt.
 *
 * Output format (single self-contained string, safe to store in Room):
 *     pbkdf2$<iterations>$<saltBase64>$<hashBase64>
 *
 * Legacy SHA-256+static-salt hashes (hex, 64 chars) are still verified for
 * backward compatibility with existing user records, then should be re-hashed
 * on next successful verification (call site decides when to update).
 */
object SecurityUtils {

    private const val ALGO = "PBKDF2WithHmacSHA256"
    private const val ITERATIONS = 120_000
    private const val KEY_LEN_BITS = 256
    private const val SALT_LEN_BYTES = 16
    private const val LEGACY_SALT = "NasheetSecretSalt2026"

    private val secureRandom = SecureRandom()

    /** Hashes input with a freshly generated random salt. */
    fun hashString(input: String): String {
        val salt = ByteArray(SALT_LEN_BYTES).also { secureRandom.nextBytes(it) }
        val hash = pbkdf2(input.toCharArray(), salt, ITERATIONS, KEY_LEN_BITS)
        return "pbkdf2$$ITERATIONS$${b64(salt)}$${b64(hash)}"
    }

    /** Verifies an input against a stored hash (supports new PBKDF2 + legacy SHA-256). */
    fun verifyPin(input: String, hashed: String): Boolean {
        if (hashed.isBlank()) return false
        return try {
            if (hashed.startsWith("pbkdf2$")) {
                val parts = hashed.split("$")
                if (parts.size != 4) return false
                val iter = parts[1].toInt()
                val salt = Base64.decode(parts[2], Base64.NO_WRAP)
                val expected = Base64.decode(parts[3], Base64.NO_WRAP)
                val computed = pbkdf2(input.toCharArray(), salt, iter, expected.size * 8)
                constantTimeEquals(expected, computed)
            } else {
                // Legacy SHA-256 + static salt fallback
                val md = MessageDigest.getInstance("SHA-256")
                val digest = md.digest((input + LEGACY_SALT).toByteArray(Charsets.UTF_8))
                val hex = digest.joinToString("") { "%02x".format(it) }
                constantTimeEquals(hex.toByteArray(), hashed.toByteArray())
            }
        } catch (e: Exception) {
            false
        }
    }

    /** True if the stored hash uses the legacy format and should be re-hashed. */
    fun needsRehash(hashed: String): Boolean =
        hashed.isNotBlank() && !hashed.startsWith("pbkdf2$")

    private fun pbkdf2(pwd: CharArray, salt: ByteArray, iter: Int, bits: Int): ByteArray {
        val spec = PBEKeySpec(pwd, salt, iter, bits)
        return try {
            SecretKeyFactory.getInstance(ALGO).generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun b64(data: ByteArray): String =
        Base64.encodeToString(data, Base64.NO_WRAP or Base64.NO_PADDING)

    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var result = 0
        for (i in a.indices) result = result or (a[i].toInt() xor b[i].toInt())
        return result == 0
    }
}
