package com.michaeltchuang.walletsdk.core.deeplink.parser

import com.michaeltchuang.walletsdk.core.deeplink.builder.AccountAddressDeepLinkBuilder
import com.michaeltchuang.walletsdk.core.deeplink.builder.AssetOptInDeepLinkBuilder
import com.michaeltchuang.walletsdk.core.deeplink.builder.AssetTransferDeepLinkBuilder
import com.michaeltchuang.walletsdk.core.deeplink.builder.FidoDeepLinkBuilder
import com.michaeltchuang.walletsdk.core.deeplink.builder.KeyRegTransactionDeepLinkBuilder
import com.michaeltchuang.walletsdk.core.deeplink.builder.LiquidAuthDeepLinkBuilder
import com.michaeltchuang.walletsdk.core.deeplink.builder.MnemonicDeepLinkBuilder
import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLink
import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLinkPayload
import com.michaeltchuang.walletsdk.core.deeplink.utils.AssetConstants.ALGO_ID
import kotlin.test.Test
import kotlin.test.assertEquals

class CreateDeepLinkImplTest {
    private var payload = DeepLinkPayload(rawDeepLinkUri = "")

    private val sut =
        CreateDeepLinkImpl(
            parseDeepLinkPayload =
                object : ParseDeepLinkPayload {
                    override fun invoke(url: String): DeepLinkPayload = payload.copy(rawDeepLinkUri = url)
                },
            mnemonicDeepLinkBuilder = MnemonicDeepLinkBuilder(),
            keyRegTransactionDeepLinkBuilder = KeyRegTransactionDeepLinkBuilder(),
            assetTransferDeepLinkBuilder = AssetTransferDeepLinkBuilder(),
            assetOptInDeepLinkBuilder = AssetOptInDeepLinkBuilder(),
            accountAddressDeepLinkBuilder = AccountAddressDeepLinkBuilder(),
            fidoDeepLinkBuilder = FidoDeepLinkBuilder(),
            liquidAuthDeepLinkBuilder = LiquidAuthDeepLinkBuilder(),
        )

    @Test
    fun `EXPECT mnemonic deeplink WHEN payload has only mnemonic`() {
        payload = DeepLinkPayload(mnemonic = MNEMONIC, rawDeepLinkUri = "")

        assertEquals(DeepLink.Mnemonic(MNEMONIC), sut("algorand://mnemonic"))
    }

    @Test
    fun `EXPECT keyreg deeplink WHEN payload type is keyreg even with account address`() {
        payload = DeepLinkPayload(accountAddress = ADDRESS, type = "keyreg", fee = "1000", rawDeepLinkUri = "")

        val result = sut("algorand://$ADDRESS?type=keyreg")

        assertEquals(
            DeepLink.KeyReg(
                senderAddress = ADDRESS,
                type = "keyreg",
                voteKey = null,
                selkey = null,
                sprfkey = null,
                votefst = null,
                votelst = null,
                votekd = null,
                fee = "1000",
                note = null,
                xnote = null,
            ),
            result,
        )
    }

    @Test
    fun `EXPECT asset opt in deeplink WHEN payload has asset and zero amount without address`() {
        payload = DeepLinkPayload(assetId = ASSET_ID, amount = "0", rawDeepLinkUri = "")

        assertEquals(DeepLink.AssetOptIn(assetId = ASSET_ID, amount = "0"), sut("algorand://?amount=0&asset=$ASSET_ID"))
    }

    @Test
    fun `EXPECT asset transfer deeplink WHEN payload has address and amount`() {
        payload = DeepLinkPayload(accountAddress = ADDRESS, amount = "100", note = "hi", rawDeepLinkUri = "")

        val result = sut("algorand://$ADDRESS?amount=100&note=hi")

        assertEquals(
            DeepLink.AssetTransfer(
                assetId = ALGO_ID,
                receiverAccountAddress = ADDRESS,
                amount = "100",
                note = "hi",
                xnote = null,
                label = null,
            ),
            result,
        )
    }

    @Test
    fun `EXPECT account address deeplink WHEN payload has only address and label`() {
        payload = DeepLinkPayload(accountAddress = ADDRESS, label = "Alice", rawDeepLinkUri = "")

        assertEquals(DeepLink.AccountAddress(address = ADDRESS, label = "Alice"), sut("algorand://$ADDRESS?label=Alice"))
    }

    @Test
    fun `EXPECT fido deeplink WHEN url starts with fido scheme`() {
        val url = "FIDO:/1234567890"

        assertEquals(DeepLink.Fido(url), sut(url))
    }

    @Test
    fun `EXPECT liquid auth deeplink WHEN url starts with liquid scheme`() {
        val url = "liquid://auth.example.com/?requestId=abc"

        assertEquals(DeepLink.LiquidAuth(url), sut(url))
    }

    @Test
    fun `EXPECT undefined deeplink WHEN no builder matches`() {
        val url = "https://example.com"

        assertEquals(DeepLink.Undefined(url), sut(url))
    }

    private companion object {
        const val MNEMONIC = "abandon abandon abandon"
        const val ADDRESS = "WOLFYW4VEVVGEGVLQWEL4EMJ5SFCD3UCNKDH2DCUB5HQ6HLM6URZBMPXLI"
        const val ASSET_ID = 10458941L
    }
}
