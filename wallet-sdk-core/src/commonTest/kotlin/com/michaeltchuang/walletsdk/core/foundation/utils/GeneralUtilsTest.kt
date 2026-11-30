package com.michaeltchuang.walletsdk.core.foundation.utils

import com.ionspin.kotlin.bignum.integer.BigInteger
import com.michaeltchuang.walletsdk.core.network.model.TransactionParams
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class GeneralUtilsTest {
    private fun params(
        fee: Long,
        minFee: Long?,
    ) = TransactionParams(
        minFee = minFee,
        fee = fee,
        genesisId = "testnet-v1.0",
        genesisHash = "hash",
        lastRound = 1L,
    )

    @Test
    fun `EXPECT minimum fee of at least the protocol minimum`() {
        assertEquals(MIN_FEE, params(fee = 0, minFee = null).getMinimumFee())
        assertEquals(MIN_FEE, params(fee = 0, minFee = 10).getMinimumFee())
        assertEquals(2000L, params(fee = 0, minFee = 2000).getMinimumFee())
    }

    @Test
    fun `EXPECT minimum fee WHEN fee per byte is zero`() {
        assertEquals(MIN_FEE, params(fee = 0, minFee = 1000).getTxFee(ByteArray(250)))
    }

    @Test
    fun `EXPECT fee based on signed transaction size WHEN fee per byte is set`() {
        assertEquals(2500L, params(fee = 10, minFee = 1000).getTxFee(ByteArray(250)))
    }

    @Test
    fun `EXPECT fee based on max data size WHEN signed transaction is missing`() {
        assertEquals(DATA_SIZE_FOR_MAX * 10L, params(fee = 10, minFee = 1000).getTxFee())
    }

    @Test
    fun `EXPECT lesser than comparison to handle null`() {
        assertTrue(BigInteger(1) isLesserThan BigInteger(2))
        assertFalse(BigInteger(2) isLesserThan BigInteger(2))
        assertFalse(BigInteger(3) isLesserThan BigInteger(2))
        assertFalse(null isLesserThan BigInteger(2))
    }

    @Test
    fun `EXPECT byte arrays to be concatenated in order`() {
        val result = listOf(byteArrayOf(1, 2), byteArrayOf(), byteArrayOf(3)).flatten()

        assertContentEquals(byteArrayOf(1, 2, 3), result)
        assertContentEquals(byteArrayOf(), emptyList<ByteArray>().flatten())
    }

    @Test
    fun `EXPECT byte array to be zeroed and an empty array returned WHEN cleared from memory`() {
        val secret = byteArrayOf(1, 2, 3)

        val result = secret.clearFromMemory()

        assertContentEquals(byteArrayOf(0, 0, 0), secret)
        assertEquals(0, result.size)
    }

    @Test
    fun `EXPECT algo amount with thousands separators`() {
        assertEquals("1,234,567", "1234567".toAlgoAmount())
        assertEquals("123", "123".toAlgoAmount())
        assertEquals("1,000.5", "1000.5".toAlgoAmount())
        assertEquals("1,000.", "1000.".toAlgoAmount())
    }

    @Test
    fun `EXPECT algo amount to keep zero empty and invalid input`() {
        assertEquals("0", "".toAlgoAmount())
        assertEquals("0", "0".toAlgoAmount())
        assertEquals("abc", "abc".toAlgoAmount())
    }

    @Test
    fun `EXPECT formatted amount to keep invalid input`() {
        assertEquals("abc", "abc".formatAmount())
    }

    @Test
    fun `EXPECT formatted amount to round up through every decimal and integer digit`() {
        assertEquals("10.000000", "9.9999999".formatAmount(convertToMicroAmount = false))
        assertEquals("1.234500", "1.2345".formatAmount(convertToMicroAmount = false))
        assertEquals("1.000000", "1.0000004".formatAmount(convertToMicroAmount = false))
    }
}
