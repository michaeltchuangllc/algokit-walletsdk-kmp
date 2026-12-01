package com.michaeltchuang.walletsdk.core.deeplink.builder

import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLink
import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLinkPayload
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class UriSchemeDeepLinkBuilderTest {
    private val fido = FidoDeepLinkBuilder()
    private val liquidAuth = LiquidAuthDeepLinkBuilder()

    @Test
    fun `EXPECT fido requirements met WHEN uri starts with fido scheme in any case`() {
        assertTrue(fido.doesDeeplinkMeetTheRequirements(payload("fido:/abc")))
        assertTrue(fido.doesDeeplinkMeetTheRequirements(payload("FIDO:/ABC")))
        assertFalse(fido.doesDeeplinkMeetTheRequirements(payload("liquid://abc")))
    }

    @Test
    fun `EXPECT liquid auth requirements met WHEN uri starts with liquid scheme in any case`() {
        assertTrue(liquidAuth.doesDeeplinkMeetTheRequirements(payload("liquid://abc")))
        assertTrue(liquidAuth.doesDeeplinkMeetTheRequirements(payload("LIQUID://ABC")))
        assertFalse(liquidAuth.doesDeeplinkMeetTheRequirements(payload("fido:/abc")))
    }

    @Test
    fun `EXPECT deeplinks to keep the raw uri WHEN created`() {
        assertEquals(DeepLink.Fido("FIDO:/ABC"), fido.createDeepLink(payload("FIDO:/ABC")))
        assertEquals(DeepLink.LiquidAuth("liquid://abc"), liquidAuth.createDeepLink(payload("liquid://abc")))
    }

    private fun payload(raw: String) = DeepLinkPayload(rawDeepLinkUri = raw)
}
