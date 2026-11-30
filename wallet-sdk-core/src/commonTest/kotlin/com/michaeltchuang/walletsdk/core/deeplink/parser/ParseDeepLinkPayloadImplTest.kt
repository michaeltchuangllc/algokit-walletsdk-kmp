package com.michaeltchuang.walletsdk.core.deeplink.parser

import com.michaeltchuang.walletsdk.core.deeplink.model.AlgorandUri
import com.michaeltchuang.walletsdk.core.deeplink.parser.query.DeepLinkQueryParser
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ParseDeepLinkPayloadImplTest {
    private val parsedUris = mutableListOf<AlgorandUri>()

    private val sut =
        ParseDeepLinkPayloadImpl(
            algorandUriParser = AlgorandUriParserImpl(),
            accountAddressQueryParser = recordingParser { it.host },
            mnemonicQueryParser = recordingParser { it.getQueryParam("m") },
            assetIdQueryParser = recordingParser { it.getQueryParam("asset")?.toLongOrNull() },
        )

    private fun <T> recordingParser(block: (AlgorandUri) -> T): DeepLinkQueryParser<T> =
        object : DeepLinkQueryParser<T> {
            override fun parseQuery(algorandUri: AlgorandUri): T {
                parsedUris.add(algorandUri)
                return block(algorandUri)
            }
        }

    @Test
    fun `EXPECT all query params mapped to payload WHEN url contains them`() {
        val url =
            "algorand://$ADDRESS?amount=1000&asset=31566704&note=n&xnote=x&label=Alice" +
                "&transactionId=TX1&transactionStatus=confirmed&m=words&fee=2000&votekey=VK&selkey=SK" +
                "&sprfkey=SPK&votefst=1&votelst=2&votekd=3&type=keyreg&path=some/path&chainId=mainnet"

        val result = sut(url)

        assertEquals(ADDRESS, result.accountAddress)
        assertEquals(31566704L, result.assetId)
        assertEquals("1000", result.amount)
        assertEquals("n", result.note)
        assertEquals("x", result.xnote)
        assertEquals("Alice", result.label)
        assertEquals("TX1", result.transactionId)
        assertEquals("confirmed", result.transactionStatus)
        assertEquals("words", result.mnemonic)
        assertEquals("2000", result.fee)
        assertEquals("VK", result.votekey)
        assertEquals("SK", result.selkey)
        assertEquals("SPK", result.sprfkey)
        assertEquals("1", result.votefst)
        assertEquals("2", result.votelst)
        assertEquals("3", result.votekd)
        assertEquals("keyreg", result.type)
        assertEquals("some/path", result.path)
        assertEquals(ADDRESS, result.host)
        assertEquals("mainnet", result.chainId)
        assertEquals(url, result.rawDeepLinkUri)
    }

    @Test
    fun `EXPECT optional fields to be null WHEN url has no query params`() {
        val url = "algorand://$ADDRESS"

        val result = sut(url)

        assertEquals(ADDRESS, result.accountAddress)
        assertNull(result.assetId)
        assertNull(result.amount)
        assertNull(result.note)
        assertNull(result.mnemonic)
        assertNull(result.type)
        assertNull(result.chainId)
        assertNull(result.walletConnectUrl)
        assertNull(result.webImportQrCode)
        assertNull(result.notificationGroupType)
    }

    @Test
    fun `EXPECT the same parsed uri to be passed to every query parser`() {
        val url = "algorand://$ADDRESS?asset=1"

        sut(url)

        assertEquals(3, parsedUris.size)
        assertEquals(1, parsedUris.toSet().size)
        assertEquals(url, parsedUris.first().rawUri)
    }

    private companion object {
        const val ADDRESS = "WOLFYW4VEVVGEGVLQWEL4EMJ5SFCD3UCNKDH2DCUB5HQ6HLM6URZBMPXLI"
    }
}
