package com.example

import com.example.data.security.SecurityUtils
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
class SecurityUtilsTest {

    @Test
    fun `hash uses pbkdf2 format`() {
        val h = SecurityUtils.hashString("1234")
        assertTrue(h.startsWith("pbkdf2$"))
        assertTrue(h.split("$").size == 4)
    }

    @Test
    fun `same input produces different hashes (random salt)`() {
        val a = SecurityUtils.hashString("1234")
        val b = SecurityUtils.hashString("1234")
        assertNotEquals(a, b)
    }

    @Test
    fun `verifyPin accepts correct pin and rejects wrong pin`() {
        val h = SecurityUtils.hashString("secret-pin")
        assertTrue(SecurityUtils.verifyPin("secret-pin", h))
        assertFalse(SecurityUtils.verifyPin("secret-pin ", h))
        assertFalse(SecurityUtils.verifyPin("wrong", h))
        assertFalse(SecurityUtils.verifyPin("", h))
        assertFalse(SecurityUtils.verifyPin("secret-pin", ""))
    }

    @Test
    fun `legacy sha256 hash still verifies`() {
        // Pre-computed sha256("1234" + "NasheetSecretSalt2026") in hex.
        val legacy = java.security.MessageDigest.getInstance("SHA-256")
            .digest(("1234" + "NasheetSecretSalt2026").toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        assertTrue(SecurityUtils.verifyPin("1234", legacy))
        assertTrue(SecurityUtils.needsRehash(legacy))
        assertFalse(SecurityUtils.needsRehash(SecurityUtils.hashString("1234")))
    }
}
