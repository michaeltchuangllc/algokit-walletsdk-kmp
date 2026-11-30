package com.michaeltchuang.walletsdk.core.deeplink.builder

import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLink
import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLinkPayload
import com.michaeltchuang.walletsdk.core.deeplink.model.WebImportQrCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class DiscoverBrowserDeepLinkBuilderTest {
    private val sut = DiscoverBrowserDeepLinkBuilder()
    private val validPayload = DeepLinkPayload(url = URL, rawDeepLinkUri = "")

    @Test
    fun `EXPECT requirements met WHEN only url is provided`() {
        assertTrue(sut.doesDeeplinkMeetTheRequirements(validPayload))
    }

    @Test
    fun `EXPECT requirements not met WHEN url is missing`() {
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(url = null)))
    }

    @Test
    fun `EXPECT requirements not met WHEN another field is provided`() {
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(accountAddress = "A")))
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(assetId = 1L)))
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(mnemonic = "m")))
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(webImportQrCode = WebImportQrCode("id", "key"))))
    }

    @Test
    fun `EXPECT discover browser deeplink WHEN created`() {
        assertEquals(DeepLink.DiscoverBrowser(URL), sut.createDeepLink(validPayload))
    }

    private companion object {
        const val URL = "https://example.com/dapp"
    }
}
