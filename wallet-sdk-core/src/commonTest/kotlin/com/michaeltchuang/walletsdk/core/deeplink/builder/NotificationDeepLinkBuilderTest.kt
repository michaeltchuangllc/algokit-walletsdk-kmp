package com.michaeltchuang.walletsdk.core.deeplink.builder

import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLink
import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLinkPayload
import com.michaeltchuang.walletsdk.core.deeplink.model.NotificationGroupType
import com.michaeltchuang.walletsdk.core.deeplink.utils.AssetConstants.ALGO_ID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class NotificationDeepLinkBuilderTest {
    private val sut = NotificationDeepLinkBuilder()

    private val validPayload =
        DeepLinkPayload(
            accountAddress = ADDRESS,
            assetId = ASSET_ID,
            notificationGroupType = NotificationGroupType.OPT_IN,
            rawDeepLinkUri = "",
        )

    @Test
    fun `EXPECT requirements met WHEN address asset and notification group are provided`() {
        assertTrue(sut.doesDeeplinkMeetTheRequirements(validPayload))
    }

    @Test
    fun `EXPECT requirements not met WHEN a required field is missing`() {
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(accountAddress = null)))
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(assetId = null)))
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(notificationGroupType = null)))
    }

    @Test
    fun `EXPECT requirements not met WHEN a conflicting field is provided`() {
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(amount = "1")))
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(walletConnectUrl = "wc:abc")))
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(url = "https://example.com")))
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(note = "n")))
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(xnote = "x")))
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(label = "l")))
    }

    @Test
    fun `EXPECT notification deeplink WHEN payload is valid`() {
        assertEquals(
            DeepLink.Notification(
                address = ADDRESS,
                assetId = ASSET_ID,
                notificationGroupType = NotificationGroupType.OPT_IN,
            ),
            sut.createDeepLink(validPayload),
        )
    }

    @Test
    fun `EXPECT algo id WHEN asset id is zero`() {
        val result = sut.createDeepLink(validPayload.copy(assetId = 0L)) as DeepLink.Notification

        assertEquals(ALGO_ID, result.assetId)
    }

    @Test
    fun `EXPECT algo id and transactions group WHEN asset id and group are missing`() {
        val result =
            sut.createDeepLink(validPayload.copy(assetId = null, notificationGroupType = null)) as DeepLink.Notification

        assertEquals(ALGO_ID, result.assetId)
        assertEquals(NotificationGroupType.TRANSACTIONS, result.notificationGroupType)
    }

    private companion object {
        const val ADDRESS = "WOLFYW4VEVVGEGVLQWEL4EMJ5SFCD3UCNKDH2DCUB5HQ6HLM6URZBMPXLI"
        const val ASSET_ID = 31566704L
    }
}
