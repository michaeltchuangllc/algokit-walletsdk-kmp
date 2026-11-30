package com.michaeltchuang.walletsdk.core.deeplink.parser

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AlgorandUriParserImplTest {
    private val sut = AlgorandUriParserImpl()

    @Test
    fun `EXPECT all uri parts to be parsed WHEN uri has scheme host path query and fragment`() {
        val uri = "perawallet://perawallet.app/qr/$ADDRESS?amount=1000&note=hello#section"

        val result = sut.parseUri(uri)

        assertEquals("perawallet", result.scheme)
        assertEquals("perawallet.app", result.host)
        assertEquals("qr/$ADDRESS", result.path)
        assertEquals(mapOf("amount" to "1000", "note" to "hello"), result.queryParams)
        assertEquals("section", result.fragment)
        assertEquals(uri, result.rawUri)
    }

    @Test
    fun `EXPECT host and query params WHEN uri has no path`() {
        val result = sut.parseUri("algorand://$ADDRESS?amount=0&asset=10458941")

        assertEquals("algorand", result.scheme)
        assertEquals(ADDRESS, result.host)
        assertNull(result.path)
        assertEquals("0", result.getQueryParam("amount"))
        assertEquals("10458941", result.getQueryParam("asset"))
        assertNull(result.fragment)
    }

    @Test
    fun `EXPECT null host WHEN uri has only scheme and query`() {
        val result = sut.parseUri("algorand://?amount=0&asset=10458941")

        assertNull(result.host)
        assertEquals("10458941", result.getQueryParam("asset"))
    }

    @Test
    fun `EXPECT empty query params WHEN uri has no query`() {
        val result = sut.parseUri("algorand://$ADDRESS")

        assertTrue(result.queryParams.isEmpty())
    }

    @Test
    fun `EXPECT null value WHEN query param has no equals sign`() {
        val result = sut.parseUri("algorand://host?flag&key=value")

        assertTrue(result.queryParams.containsKey("flag"))
        assertNull(result.queryParams["flag"])
        assertEquals("value", result.getQueryParam("key"))
    }

    @Test
    fun `EXPECT value to keep equals signs WHEN query value contains equals`() {
        val result = sut.parseUri("algorand://host?data=a=b=c")

        assertEquals("a=b=c", result.getQueryParam("data"))
    }

    @Test
    fun `EXPECT raw uri only WHEN string is not a uri`() {
        val result = sut.parseUri(ADDRESS)

        assertNull(result.scheme)
        assertNull(result.host)
        assertNull(result.path)
        assertNull(result.fragment)
        assertTrue(result.queryParams.isEmpty())
        assertEquals(ADDRESS, result.rawUri)
    }

    @Test
    fun `EXPECT raw uri only WHEN uri uses coinbase style scheme without slashes`() {
        val uri = "algo:31566704/transfer?address=$ADDRESS"

        val result = sut.parseUri(uri)

        assertNull(result.scheme)
        assertEquals(uri, result.rawUri)
    }

    @Test
    fun `EXPECT app link WHEN host starts with perawallet app`() {
        val result = sut.parseUri("https://perawallet.app/qr/$ADDRESS")

        assertTrue(result.isAppLink())
    }

    @Test
    fun `EXPECT not an app link WHEN host is different`() {
        val result = sut.parseUri("https://example.com/qr/$ADDRESS")

        assertEquals(false, result.isAppLink())
    }

    @Test
    fun `EXPECT not an app link WHEN host is missing`() {
        val result = sut.parseUri(ADDRESS)

        assertEquals(false, result.isAppLink())
    }

    private companion object {
        const val ADDRESS = "WOLFYW4VEVVGEGVLQWEL4EMJ5SFCD3UCNKDH2DCUB5HQ6HLM6URZBMPXLI"
    }
}
