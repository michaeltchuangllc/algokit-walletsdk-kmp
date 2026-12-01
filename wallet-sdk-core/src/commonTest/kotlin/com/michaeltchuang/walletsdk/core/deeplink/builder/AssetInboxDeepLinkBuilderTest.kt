package com.michaeltchuang.walletsdk.core.deeplink.builder

import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLink
import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLinkPayload
import com.michaeltchuang.walletsdk.core.deeplink.model.NotificationGroupType
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AssetInboxDeepLinkBuilderTest {
    private val sut = AssetInboxDeepLinkBuilder()

    @Test
    fun `EXPECT requirements met WHEN address and asset inbox group are provided`() {
        assertTrue(sut.doesDeeplinkMeetTheRequirements(payload(NotificationGroupType.ASSET_INBOX)))
    }

    @Test
    fun `EXPECT requirements not met WHEN group is not asset inbox`() {
        assertFalse(sut.doesDeeplinkMeetTheRequirements(payload(NotificationGroupType.OPT_IN)))
        assertFalse(sut.doesDeeplinkMeetTheRequirements(payload(null)))
    }

    @Test
    fun `EXPECT requirements not met WHEN address is missing`() {
        assertFalse(sut.doesDeeplinkMeetTheRequirements(payload(NotificationGroupType.ASSET_INBOX).copy(accountAddress = null)))
    }

    @Test
    fun `EXPECT asset inbox deeplink WHEN payload is valid`() {
        assertEquals(
            DeepLink.AssetInbox(address = ADDRESS, notificationGroupType = NotificationGroupType.ASSET_INBOX),
            sut.createDeepLink(payload(NotificationGroupType.ASSET_INBOX)),
        )
    }

    @Test
    fun `EXPECT default group WHEN group is missing`() {
        val result = sut.createDeepLink(payload(null)) as DeepLink.AssetInbox

        assertEquals(NotificationGroupType.DEFAULT, result.notificationGroupType)
    }

    private fun payload(group: NotificationGroupType?) =
        DeepLinkPayload(accountAddress = ADDRESS, notificationGroupType = group, rawDeepLinkUri = "")

    private companion object {
        const val ADDRESS = "WOLFYW4VEVVGEGVLQWEL4EMJ5SFCD3UCNKDH2DCUB5HQ6HLM6URZBMPXLI"
    }
}
