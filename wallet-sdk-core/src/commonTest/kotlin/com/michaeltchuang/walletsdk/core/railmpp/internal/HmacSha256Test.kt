package com.michaeltchuang.walletsdk.core.railmpp.internal

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class HmacSha256Test {
    private fun ByteArray.toHex() = joinToString("") { (it.toInt() and 0xff).toString(16).padStart(2, '0') }

    @Test
    fun `EXPECT RFC 4231 test case 2 digest`() {
        val result = hmacSha256("Jefe".encodeToByteArray(), "what do ya want for nothing?".encodeToByteArray())

        assertEquals("5bdcc146bf60754e6a042426089575c75a003f089d2739839dec58b964ec3843", result.toHex())
    }

    @Test
    fun `EXPECT RFC 4231 test case 6 digest WHEN key is longer than the block size`() {
        val key = ByteArray(131) { 0xaa.toByte() }
        val message = "Test Using Larger Than Block-Size Key - Hash Key First".encodeToByteArray()

        assertEquals("60e431591ee0b67f0d8a26aacbf5b77f8e0bc6213728c5140546040f0ee37f54", hmacSha256(key, message).toHex())
    }

    @Test
    fun `EXPECT constant time equals to compare length and content`() {
        assertTrue(constantTimeEquals(byteArrayOf(1, 2, 3), byteArrayOf(1, 2, 3)))
        assertFalse(constantTimeEquals(byteArrayOf(1, 2, 3), byteArrayOf(1, 2, 4)))
        assertFalse(constantTimeEquals(byteArrayOf(1, 2), byteArrayOf(1, 2, 3)))
        assertTrue(constantTimeEquals(byteArrayOf(), byteArrayOf()))
    }
}
