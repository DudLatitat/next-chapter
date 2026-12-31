package com.dudlatitat.nextchapter.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SafeLinksTest {
    @Test fun allowsOnlyCleanHttpsUrls() {
        assertTrue(SafeLinks.isSafeExternalUrl("https://www.google.com/travel/flights?q=LAX+CTU"))
        assertTrue(SafeLinks.isSafeExternalUrl("https://www.google.com/travel/flights", setOf("google.com")))
        assertFalse(SafeLinks.isSafeExternalUrl("http://www.google.com/travel/flights"))
        assertFalse(SafeLinks.isSafeExternalUrl("intent://scan/#Intent;end"))
        assertFalse(SafeLinks.isSafeExternalUrl("javascript:alert(1)"))
        assertFalse(SafeLinks.isSafeExternalUrl("file:///etc/passwd"))
        assertFalse(SafeLinks.isSafeExternalUrl("tel:+15551234567"))
        assertFalse(SafeLinks.isSafeExternalUrl("https://evil.example.com/flights", setOf("google.com")))
        assertFalse(SafeLinks.isSafeExternalUrl("https://notgoogle.com/flights", setOf("google.com")))
        assertFalse(SafeLinks.isSafeExternalUrl(""))
    }

    @Test fun stripsSecretsFromErrorMessages() {
        val raw = "HTTP 401 for https://serpapi.com/search.json?engine=google_flights&api_key=SUPERSECRET123&hl=en"
        val clean = SafeLinks.sanitizeErrorMessage(raw)
        assertFalse(clean.contains("SUPERSECRET123"))
        assertTrue(clean.contains("[redacted]"))
        assertEquals("Timeout", SafeLinks.sanitizeErrorMessage("Timeout"))
        assertEquals("Network error", SafeLinks.sanitizeErrorMessage(null))
    }
}
