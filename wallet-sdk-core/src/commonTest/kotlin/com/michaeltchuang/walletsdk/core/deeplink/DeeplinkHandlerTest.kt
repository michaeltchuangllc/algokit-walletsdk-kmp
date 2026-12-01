package com.michaeltchuang.walletsdk.core.deeplink

import com.michaeltchuang.walletsdk.core.deeplink.DeeplinkHandler.DeepLinkState
import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLink
import com.michaeltchuang.walletsdk.core.deeplink.parser.CreateDeepLink
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class DeeplinkHandlerTest {
    private val dispatcher = UnconfinedTestDispatcher()
    private val deepLinks = mutableMapOf<String, DeepLink>()
    private val sut =
        DeeplinkHandler(
            object : CreateDeepLink {
                override fun invoke(url: String): DeepLink = deepLinks[url] ?: DeepLink.Undefined(url)
            },
        )

    @BeforeTest
    fun setUp() {
        Dispatchers.setMain(dispatcher)
    }

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `EXPECT each deeplink type to emit its state`() =
        runTest(dispatcher) {
            val keyReg =
                DeepLink.KeyReg(
                    senderAddress = "A",
                    type = "keyreg",
                    voteKey = null,
                    selkey = null,
                    sprfkey = null,
                    votefst = null,
                    votelst = null,
                    votekd = null,
                    fee = null,
                    note = null,
                    xnote = null,
                )
            val transfer = DeepLink.AssetTransfer(1L, "A", "1", null, null, null)
            val optIn = DeepLink.AssetOptIn(1L, "0")
            val address = DeepLink.AccountAddress("A", "label")
            deepLinks.putAll(
                mapOf(
                    "mnemonic" to DeepLink.Mnemonic("words"),
                    "keyreg" to keyReg,
                    "transfer" to transfer,
                    "optin" to optIn,
                    "address" to address,
                    "fido" to DeepLink.Fido("fido:/x"),
                    "liquid" to DeepLink.LiquidAuth("liquid://x"),
                    "cards" to DeepLink.Cards("path"),
                ),
            )
            val states = mutableListOf<DeepLinkState>()
            backgroundScope.launch { sut.deepLinkState.collect { states.add(it) } }

            listOf("mnemonic", "keyreg", "transfer", "optin", "address", "fido", "liquid", "cards", "unknown")
                .forEach { sut.handleDeepLink(it) }

            assertEquals(
                listOf(
                    DeepLinkState.OnImportAccountDeepLink("words"),
                    DeepLinkState.KeyReg(keyReg),
                    DeepLinkState.AssetTransfer(transfer),
                    DeepLinkState.AssetOptIn(optIn),
                    DeepLinkState.AccountAddress(address),
                    DeepLinkState.FidoDeepLink("fido:/x"),
                    DeepLinkState.LiquAuthDeepLink("liquid://x"),
                    DeepLinkState.OnUnrecognizedDeepLink,
                    DeepLinkState.OnUnrecognizedDeepLink,
                ),
                states,
            )
        }
}
