package com.michaeltchuang.walletsdk.core.deeplink.parser.query

import com.michaeltchuang.walletsdk.core.deeplink.model.AlgorandUri
import com.michaeltchuang.walletsdk.core.foundation.json.JsonSerializerImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class MnemonicQueryParserTest {
    private val sut = MnemonicQueryParser(JsonSerializerImpl())

    private fun rawUri(raw: String) =
        AlgorandUri(
            scheme = null,
            host = null,
            path = null,
            queryParams = emptyMap(),
            fragment = null,
            rawUri = raw,
        )

    @Test
    fun `EXPECT mnemonic WHEN raw uri is a mnemonic json payload`() {
        val result = sut.parseQuery(rawUri("""{"version":1.0,"mnemonic":"$MNEMONIC"}"""))

        assertEquals(MNEMONIC, result)
    }

    @Test
    fun `EXPECT mnemonic WHEN json payload has no version and unknown keys`() {
        val result = sut.parseQuery(rawUri("""{"mnemonic":"$MNEMONIC","extra":true}"""))

        assertEquals(MNEMONIC, result)
    }

    @Test
    fun `EXPECT null WHEN json payload has no mnemonic`() {
        val result = sut.parseQuery(rawUri("""{"version":1.0}"""))

        assertNull(result)
    }

    @Test
    fun `EXPECT null WHEN raw uri is not json`() {
        val result = sut.parseQuery(rawUri("algorand://WOLFYW4VEVVGEGVLQWEL4EMJ5SFCD3UCNKDH2DCUB5HQ6HLM6URZBMPXLI"))

        assertNull(result)
    }

    private companion object {
        const val MNEMONIC = "abandon abandon abandon abandon abandon abandon abandon abandon abandon abandon abandon about"
    }
}
