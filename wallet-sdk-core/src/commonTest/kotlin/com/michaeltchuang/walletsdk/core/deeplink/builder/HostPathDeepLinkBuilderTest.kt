package com.michaeltchuang.walletsdk.core.deeplink.builder

import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLink
import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLinkPayload
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HostPathDeepLinkBuilderTest {
    private val cards = CardsDeepLinkBuilder()
    private val discover = DiscoverDeepLinkBuilder()
    private val staking = StakingDeepLinkBuilder()

    @Test
    fun `EXPECT each builder to match only its own host WHEN path is provided`() {
        assertTrue(cards.doesDeeplinkMeetTheRequirements(payload("cards", "home")))
        assertTrue(discover.doesDeeplinkMeetTheRequirements(payload("discover", "home")))
        assertTrue(staking.doesDeeplinkMeetTheRequirements(payload("staking", "home")))

        assertFalse(cards.doesDeeplinkMeetTheRequirements(payload("discover", "home")))
        assertFalse(discover.doesDeeplinkMeetTheRequirements(payload("staking", "home")))
        assertFalse(staking.doesDeeplinkMeetTheRequirements(payload("cards", "home")))
    }

    @Test
    fun `EXPECT requirements not met WHEN path is missing`() {
        assertFalse(cards.doesDeeplinkMeetTheRequirements(payload("cards", null)))
        assertFalse(discover.doesDeeplinkMeetTheRequirements(payload("discover", null)))
        assertFalse(staking.doesDeeplinkMeetTheRequirements(payload("staking", null)))
    }

    @Test
    fun `EXPECT deeplink with path WHEN created`() {
        assertEquals(DeepLink.Cards("a/b"), cards.createDeepLink(payload("cards", "a/b")))
        assertEquals(DeepLink.Discover("a/b"), discover.createDeepLink(payload("discover", "a/b")))
        assertEquals(DeepLink.Staking("a/b"), staking.createDeepLink(payload("staking", "a/b")))
    }

    @Test
    fun `EXPECT empty path WHEN created without path`() {
        assertEquals(DeepLink.Cards(""), cards.createDeepLink(payload("cards", null)))
        assertEquals(DeepLink.Discover(""), discover.createDeepLink(payload("discover", null)))
        assertEquals(DeepLink.Staking(""), staking.createDeepLink(payload("staking", null)))
    }

    private fun payload(
        host: String?,
        path: String?,
    ) = DeepLinkPayload(host = host, path = path, rawDeepLinkUri = "perawallet://$host")
}
