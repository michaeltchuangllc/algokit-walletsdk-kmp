package com.michaeltchuang.walletsdk.core.deeplink.builder

import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLink
import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLinkPayload
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class KeyRegTransactionDeepLinkBuilderTest {
    private val sut = KeyRegTransactionDeepLinkBuilder()

    @Test
    fun `EXPECT requirements met WHEN type is keyreg`() {
        assertTrue(sut.doesDeeplinkMeetTheRequirements(DeepLinkPayload(type = "keyreg", rawDeepLinkUri = "")))
    }

    @Test
    fun `EXPECT requirements not met WHEN type is missing or different`() {
        assertFalse(sut.doesDeeplinkMeetTheRequirements(DeepLinkPayload(rawDeepLinkUri = "")))
        assertFalse(sut.doesDeeplinkMeetTheRequirements(DeepLinkPayload(type = "pay", rawDeepLinkUri = "")))
    }

    @Test
    fun `EXPECT keyreg deeplink with all key fields WHEN payload is complete`() {
        val payload =
            DeepLinkPayload(
                accountAddress = ADDRESS,
                type = "keyreg",
                fee = "2000000",
                note = "note",
                xnote = "xnote",
                votekey = "VK",
                selkey = "SK",
                sprfkey = "SPK",
                votefst = "1300",
                votelst = "11300",
                votekd = "100",
                rawDeepLinkUri = "",
            )

        val result = sut.createDeepLink(payload)

        assertEquals(
            DeepLink.KeyReg(
                senderAddress = ADDRESS,
                type = "keyreg",
                voteKey = "VK",
                selkey = "SK",
                sprfkey = "SPK",
                votefst = "1300",
                votelst = "11300",
                votekd = "100",
                fee = "2000000",
                note = "note",
                xnote = "xnote",
            ),
            result,
        )
    }

    @Test
    fun `EXPECT sender address from host WHEN account address is missing`() {
        val result =
            sut.createDeepLink(DeepLinkPayload(type = "keyreg", host = ADDRESS, rawDeepLinkUri = "")) as DeepLink.KeyReg

        assertEquals(ADDRESS, result.senderAddress)
    }

    @Test
    fun `EXPECT empty sender address WHEN account address and host are missing`() {
        val result = sut.createDeepLink(DeepLinkPayload(type = "keyreg", rawDeepLinkUri = "")) as DeepLink.KeyReg

        assertEquals("", result.senderAddress)
    }

    private companion object {
        const val ADDRESS = "7IBEAXHK62XEJATU6Q4QYQCDFY475CEKNXGLYQO6QSGCLVMMK4SLVTYLMY"
    }
}
