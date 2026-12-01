package com.michaeltchuang.walletsdk.core.deeplink.parser.query

import com.michaeltchuang.walletsdk.core.deeplink.parser.AlgorandUriParserImpl
import com.michaeltchuang.walletsdk.core.deeplink.utils.AssetConstants.ALGO_ID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class AssetIdQueryParserTest {
    private val uriParser = AlgorandUriParserImpl()
    private val sut = AssetIdQueryParser()

    @Test
    fun `EXPECT asset id WHEN asset query param is a number`() {
        val result = sut.parseQuery(uriParser.parseUri("algorand://$ADDRESS?amount=1&asset=226701642"))

        assertEquals(226701642L, result)
    }

    @Test
    fun `EXPECT null WHEN asset query param is missing`() {
        val result = sut.parseQuery(uriParser.parseUri("algorand://$ADDRESS?amount=1"))

        assertNull(result)
    }

    @Test
    fun `EXPECT null WHEN asset query param is not a number`() {
        val result = sut.parseQuery(uriParser.parseUri("algorand://$ADDRESS?asset=usdc"))

        assertNull(result)
    }

    @Test
    fun `EXPECT asset id from path WHEN coinbase deeplink has asset id`() {
        val result = sut.parseQuery(uriParser.parseUri("algo:31566704/transfer?address=$ADDRESS"))

        assertEquals(31566704L, result)
    }

    @Test
    fun `EXPECT algo id WHEN coinbase deeplink has no asset id`() {
        val result = sut.parseQuery(uriParser.parseUri("algo:$ADDRESS"))

        assertEquals(ALGO_ID, result)
    }

    private companion object {
        const val ADDRESS = "WOLFYW4VEVVGEGVLQWEL4EMJ5SFCD3UCNKDH2DCUB5HQ6HLM6URZBMPXLI"
    }
}
