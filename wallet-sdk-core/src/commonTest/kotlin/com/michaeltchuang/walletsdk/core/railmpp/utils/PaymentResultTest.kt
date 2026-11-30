package com.michaeltchuang.walletsdk.core.railmpp.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class PaymentResultTest {
    @Test
    fun `EXPECT success accessors and callbacks`() {
        val result = PaymentResult.success("tx")
        var successValue: String? = null
        var failure: PaymentError? = null

        val returned = result.onSuccess { successValue = it }.onFailure { failure = it }

        assertSame(result, returned)
        assertTrue(result.isSuccess)
        assertFalse(result.isFailure)
        assertEquals("tx", result.getOrNull())
        assertNull(result.errorOrNull())
        assertEquals("tx", successValue)
        assertNull(failure)
    }

    @Test
    fun `EXPECT failure accessors and callbacks`() {
        val result: PaymentResult<String> = PaymentResult.failure(PaymentError.ChannelNotFound)
        var successValue: String? = null
        var failure: PaymentError? = null

        result.onSuccess { successValue = it }.onFailure { failure = it }

        assertTrue(result.isFailure)
        assertFalse(result.isSuccess)
        assertNull(result.getOrNull())
        assertSame(PaymentError.ChannelNotFound, result.errorOrNull())
        assertNull(successValue)
        assertSame(PaymentError.ChannelNotFound, failure)
    }

    @Test
    fun `EXPECT map to transform success and keep failure`() {
        assertEquals(PaymentResult.Success(4), PaymentResult.success("tx12").map { it.length })

        val failure: PaymentResult<String> = PaymentResult.failure(PaymentError.NothingToSettle)
        assertEquals(PaymentResult.Failure(PaymentError.NothingToSettle), failure.map { it.length })
    }

    @Test
    fun `EXPECT failure from throwable to parse the error`() {
        assertEquals(
            PaymentResult.Failure(PaymentError.VoucherExceedsDeposit),
            PaymentResult.failure(IllegalStateException("Voucher exceeds deposit")),
        )
    }

    @Test
    fun `EXPECT kotlin result to be converted`() {
        assertEquals(PaymentResult.Success(1), Result.success(1).toPaymentResult())
        assertEquals(
            PaymentResult.Failure(PaymentError.PayeeMismatch),
            Result.failure<Int>(IllegalArgumentException("Payee mismatch")).toPaymentResult(),
        )
    }
}
