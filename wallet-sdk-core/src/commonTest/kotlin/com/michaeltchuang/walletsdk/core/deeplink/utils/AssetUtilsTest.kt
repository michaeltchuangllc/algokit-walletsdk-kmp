package com.michaeltchuang.walletsdk.core.deeplink.utils

import com.michaeltchuang.walletsdk.core.deeplink.model.AlgorandUri
import com.michaeltchuang.walletsdk.core.deeplink.utils.AssetConstants.ALGO_ID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue

class AssetUtilsTest {
    @Test
    fun `EXPECT zero WHEN request asset id is algo id`() {
        assertEquals(0L, getSafeAssetIdForRequest(ALGO_ID))
    }

    @Test
    fun `EXPECT same id WHEN request asset id is not algo id`() {
        assertEquals(31566704L, getSafeAssetIdForRequest(31566704L))
    }

    @Test
    fun `EXPECT algo id WHEN response asset id is zero`() {
        assertEquals(ALGO_ID, getSafeAssetIdForResponse(0L))
    }

    @Test
    fun `EXPECT same id WHEN response asset id is not zero`() {
        assertEquals(31566704L, getSafeAssetIdForResponse(31566704L))
    }

    @Test
    fun `EXPECT null WHEN response asset id is null`() {
        assertNull(getSafeAssetIdForResponse(null))
    }

    @Test
    fun `EXPECT usdc id for each network`() {
        assertEquals(AssetConstants.USDC_MAINNET_ID, AssetConstants.usdcIdForNetwork("MainNet"))
        assertEquals(AssetConstants.USDC_FUTURENET_ID, AssetConstants.usdcIdForNetwork("futurenet"))
        assertEquals(AssetConstants.USDC_TESTNET_ID, AssetConstants.usdcIdForNetwork("testnet"))
        assertEquals(AssetConstants.USDC_TESTNET_ID, AssetConstants.usdcIdForNetwork("localnet"))
    }

    @Test
    fun `EXPECT coinbase deeplink WHEN raw uri starts with algo colon in any case`() {
        assertTrue(isCoinbaseDeepLink(uri("algo:31566704/transfer")))
        assertTrue(isCoinbaseDeepLink(uri("ALGO:31566704/transfer")))
    }

    @Test
    fun `EXPECT not coinbase deeplink WHEN raw uri uses another scheme`() {
        assertFalse(isCoinbaseDeepLink(uri("algorand://WOLFY")))
    }

    private fun uri(raw: String) =
        AlgorandUri(
            scheme = null,
            host = null,
            path = null,
            queryParams = emptyMap(),
            fragment = null,
            rawUri = raw,
        )
}
