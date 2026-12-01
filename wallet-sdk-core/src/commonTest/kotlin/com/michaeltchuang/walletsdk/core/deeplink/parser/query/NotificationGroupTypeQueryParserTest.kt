package com.michaeltchuang.walletsdk.core.deeplink.parser.query

import com.michaeltchuang.walletsdk.core.deeplink.model.NotificationGroupType
import com.michaeltchuang.walletsdk.core.deeplink.parser.AlgorandUriParserImpl
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class NotificationGroupTypeQueryParserTest {
    private val uriParser = AlgorandUriParserImpl()
    private val sut = NotificationGroupTypeQueryParser()

    @Test
    fun `EXPECT transactions WHEN host and path are asset transactions`() {
        val result = sut.parseQuery(uriParser.parseUri("perawallet://asset/transactions?account=A&asset=1"))

        assertEquals(NotificationGroupType.TRANSACTIONS, result)
    }

    @Test
    fun `EXPECT opt in WHEN host and path are asset opt-in`() {
        val result = sut.parseQuery(uriParser.parseUri("perawallet://asset/opt-in?account=A&asset=1"))

        assertEquals(NotificationGroupType.OPT_IN, result)
    }

    @Test
    fun `EXPECT asset inbox WHEN host is asset-inbox without path`() {
        val result = sut.parseQuery(uriParser.parseUri("perawallet://asset-inbox?account=A"))

        assertEquals(NotificationGroupType.ASSET_INBOX, result)
    }

    @Test
    fun `EXPECT null WHEN host and path are unknown`() {
        val result = sut.parseQuery(uriParser.parseUri("perawallet://discover/browser"))

        assertNull(result)
    }

    @Test
    fun `EXPECT null WHEN uri has no host`() {
        val result = sut.parseQuery(uriParser.parseUri("not a uri"))

        assertNull(result)
    }

    @Test
    fun `EXPECT default notification group type to be transactions`() {
        assertEquals(NotificationGroupType.TRANSACTIONS, NotificationGroupType.DEFAULT)
    }
}
