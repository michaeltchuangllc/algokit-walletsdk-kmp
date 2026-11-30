package com.michaeltchuang.walletsdk.core.deeplink.parser.query

import com.michaeltchuang.walletsdk.core.deeplink.parser.AlgorandUriParserImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class WalletConnectUrlQueryParserTest {
    private val uriParser = AlgorandUriParserImpl()
    private val sut = WalletConnectUrlQueryParser()

    @Test
    fun `EXPECT wallet connect uri WHEN deeplink uses wc scheme`() {
        val result = sut.parseQuery(uriParser.parseUri("wc://$WC_URI"))

        assertEquals(WC_URI, result)
    }

    @Test
    fun `EXPECT wallet connect uri WHEN deeplink uses perawallet-wc scheme`() {
        val result = sut.parseQuery(uriParser.parseUri("perawallet-wc://$WC_URI"))

        assertEquals(WC_URI, result)
    }

    @Test
    fun `EXPECT wallet connect uri WHEN app link contains perawallet-wc path`() {
        val result = sut.parseQuery(uriParser.parseUri("https://perawallet.app/perawallet-wc/$WC_URI"))

        assertEquals(WC_URI, result)
    }

    @Test
    fun `EXPECT null WHEN deeplink is not a wallet connect uri`() {
        val result = sut.parseQuery(uriParser.parseUri("algorand://WOLFYW4VEVVGEGVLQWEL4EMJ5SFCD3UCNKDH2DCUB5HQ6HLM6URZBMPXLI"))

        assertNull(result)
    }

    @Test
    fun `EXPECT null WHEN app link has no wallet connect uri`() {
        val result = sut.parseQuery(uriParser.parseUri("https://perawallet.app/qr/something"))

        assertNull(result)
    }

    private companion object {
        const val WC_URI = "wc:b562a118-0cbd-4f4f-92af-e58bf0a9dfb8@1?bridge=https%3A%2F%2Fbridge.example&key=abc123"
    }
}
