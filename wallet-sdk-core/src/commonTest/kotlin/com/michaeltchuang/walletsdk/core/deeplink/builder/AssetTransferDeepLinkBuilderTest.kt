package com.michaeltchuang.walletsdk.core.deeplink.builder

import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLink
import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLinkPayload
import com.michaeltchuang.walletsdk.core.deeplink.model.NotificationGroupType
import com.michaeltchuang.walletsdk.core.deeplink.model.WebImportQrCode
import com.michaeltchuang.walletsdk.core.deeplink.utils.AssetConstants.ALGO_ID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AssetTransferDeepLinkBuilderTest {
    private val sut = AssetTransferDeepLinkBuilder()

    @Test
    fun `EXPECT requirements met WHEN address and amount are provided`() {
        assertTrue(sut.doesDeeplinkMeetTheRequirements(payload(amount = "1")))
    }

    @Test
    fun `EXPECT requirements met WHEN address and asset id are provided`() {
        assertTrue(sut.doesDeeplinkMeetTheRequirements(payload(assetId = ASSET_ID)))
    }

    @Test
    fun `EXPECT requirements not met WHEN neither amount nor asset id is provided`() {
        assertFalse(sut.doesDeeplinkMeetTheRequirements(payload()))
    }

    @Test
    fun `EXPECT requirements not met WHEN address is missing`() {
        assertFalse(sut.doesDeeplinkMeetTheRequirements(payload(amount = "1").copy(accountAddress = null)))
    }

    @Test
    fun `EXPECT requirements not met WHEN wallet connect url is provided`() {
        assertFalse(sut.doesDeeplinkMeetTheRequirements(payload(amount = "1").copy(walletConnectUrl = "wc:abc")))
    }

    @Test
    fun `EXPECT requirements not met WHEN web import qr code is provided`() {
        assertFalse(
            sut.doesDeeplinkMeetTheRequirements(payload(amount = "1").copy(webImportQrCode = WebImportQrCode("id", "key"))),
        )
    }

    @Test
    fun `EXPECT requirements not met WHEN notification group type is provided`() {
        assertFalse(
            sut.doesDeeplinkMeetTheRequirements(
                payload(amount = "1").copy(notificationGroupType = NotificationGroupType.OPT_IN),
            ),
        )
    }

    @Test
    fun `EXPECT asset transfer with all fields WHEN payload is complete`() {
        val result =
            sut.createDeepLink(
                payload(amount = "5", assetId = ASSET_ID).copy(
                    note = "note",
                    xnote = "xnote",
                    label = "label",
                    chainId = "mainnet",
                ),
            )

        assertEquals(
            DeepLink.AssetTransfer(
                assetId = ASSET_ID,
                receiverAccountAddress = ADDRESS,
                amount = "5",
                note = "note",
                xnote = "xnote",
                label = "label",
                chainId = "mainnet",
            ),
            result,
        )
    }

    @Test
    fun `EXPECT algo id and zero amount defaults WHEN asset id and amount are missing`() {
        val result = sut.createDeepLink(payload()) as DeepLink.AssetTransfer

        assertEquals(ALGO_ID, result.assetId)
        assertEquals("0", result.amount)
    }

    private fun payload(
        amount: String? = null,
        assetId: Long? = null,
    ) = DeepLinkPayload(
        accountAddress = ADDRESS,
        amount = amount,
        assetId = assetId,
        rawDeepLinkUri = "algorand://$ADDRESS",
    )

    private companion object {
        const val ADDRESS = "WOLFYW4VEVVGEGVLQWEL4EMJ5SFCD3UCNKDH2DCUB5HQ6HLM6URZBMPXLI"
        const val ASSET_ID = 226701642L
    }
}
