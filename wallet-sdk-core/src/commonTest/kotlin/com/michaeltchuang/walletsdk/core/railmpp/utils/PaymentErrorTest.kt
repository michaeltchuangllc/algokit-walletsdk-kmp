package com.michaeltchuang.walletsdk.core.railmpp.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class PaymentErrorTest {
    @Test
    fun `EXPECT each contract assert message to map to its error`() {
        val cases =
            mapOf(
                "Channel does not exist" to PaymentError.ChannelNotFound,
                "Only payer can top up" to PaymentError.OnlyPayerCanDeposit,
                "Only payer can reopen channel" to PaymentError.OnlyPayerCanDeposit,
                "Only payer can update voucher" to PaymentError.OnlyPayerCanUpdateVoucher,
                "Only payer can set authorized signer" to PaymentError.OnlyPayerCanSetSigner,
                "Only payer can request close" to PaymentError.OnlyPayerCanRequestClose,
                "Only payer can withdraw" to PaymentError.OnlyPayerCanWithdraw,
                "Only payee can settle" to PaymentError.OnlyPayeeCanSettle,
                "Only payee can close" to PaymentError.OnlyPayeeCanClose,
                "Only creator can opt in USDC" to PaymentError.OnlyContractCreatorCanOptIn,
                "Voucher exceeds deposit" to PaymentError.VoucherExceedsDeposit,
                "Voucher not increasing" to PaymentError.VoucherNotIncreasing,
                "Voucher below settled amount" to PaymentError.VoucherBelowSettled,
                "Nothing new to settle" to PaymentError.NothingToSettle,
                "Settle exceeds latest voucher" to PaymentError.SettleExceedsVoucher,
                "Unclaimed voucher funds remain" to PaymentError.UnclaimedFundsRemain,
                "Close not requested" to PaymentError.CloseNotRequested,
                "Close grace period not elapsed" to PaymentError.CloseGracePeriodActive,
                "Authorized signer public key not set yet" to PaymentError.SignerPublicKeyNotSet,
                "Authorized signer pubkey required" to PaymentError.SignerPublicKeyNotSet,
                "Invalid signer pubkey" to PaymentError.InvalidSignerPublicKey,
                "Authorized signer hash mismatch" to PaymentError.SignerHashMismatch,
                "Signer hash must be 32 bytes" to PaymentError.SignerHashWrongLength,
                "Invalid Ed25519 signature length" to PaymentError.InvalidSignatureLength,
                "Invalid signature" to PaymentError.InvalidSignature,
                "Deposit must be > 0" to PaymentError.DepositMustBePositive,
                "Payment sender mismatch" to PaymentError.DepositSenderMismatch,
                "Payment asset must be USDC" to PaymentError.DepositMustBeUsdc,
                "Payment must be to contract" to PaymentError.DepositReceiverMismatch,
                "Clawback transfer not allowed" to PaymentError.ClawbackNotAllowed,
                "Asset close not allowed" to PaymentError.AssetCloseNotAllowed,
                "Payee mismatch" to PaymentError.PayeeMismatch,
                "Transaction not confirmed in time" to PaymentError.TransactionNotConfirmed,
                "Transaction did not confirm" to PaymentError.TransactionNotConfirmed,
                "Session snapshot not found" to PaymentError.SessionNotFound,
                "Session data not found" to PaymentError.SessionNotFound,
            )

        cases.forEach { (message, expected) ->
            assertSame(expected, PaymentError.parse("logic eval error: assert failed: $message"), message)
            assertTrue(expected.userMessage.isNotBlank(), message)
        }
    }

    @Test
    fun `EXPECT matching to ignore case`() {
        assertSame(PaymentError.ChannelNotFound, PaymentError.parse("CHANNEL DOES NOT EXIST"))
    }

    @Test
    fun `EXPECT signer not found with address WHEN message contains the address`() {
        val result = PaymentError.parse("Signer not found for address: ABC123 on device")

        assertEquals(PaymentError.SignerNotFound("ABC123"), result)
        assertTrue(result.userMessage.contains("ABC123"))
    }

    @Test
    fun `EXPECT signer not found without address WHEN message has no address`() {
        assertEquals(PaymentError.SignerNotFound(""), PaymentError.parse("signer not found"))
    }

    @Test
    fun `EXPECT unknown error with cause WHEN message is not recognized`() {
        val cause = IllegalStateException("boom")

        val result = PaymentError.parse("something odd", cause)

        assertEquals(PaymentError.Unknown("something odd", cause), result)
        assertEquals("An unexpected error occurred: something odd", result.userMessage)
    }

    @Test
    fun `EXPECT unknown error without details WHEN message is blank`() {
        val result = PaymentError.from(RuntimeException())

        assertIs<PaymentError.Unknown>(result)
        assertNull(result.message)
        assertEquals("An unexpected error occurred: no details available", result.userMessage)
    }

    @Test
    fun `EXPECT from to parse the throwable message`() {
        assertSame(PaymentError.NothingToSettle, PaymentError.from(IllegalStateException("Nothing new to settle")))
    }

    @Test
    fun `EXPECT settle exceeds voucher WHEN broadcast opcodes contain less or equal assert`() {
        val message = """broadcast failed: {"message":"logic eval error: pc=10. Details: opcodes=frame_dig 1; <=; assert"}"""

        assertSame(PaymentError.SettleExceedsVoucher, PaymentError.parse(message))
    }

    @Test
    fun `EXPECT invalid signer key WHEN broadcast opcodes contain equals assert`() {
        val message = """broadcast failed: {"message":"logic eval error: Details: opcodes=sha256; ==; assert"}"""

        assertSame(PaymentError.InvalidSignerPublicKey, PaymentError.parse(message))
    }

    @Test
    fun `EXPECT voucher not increasing WHEN broadcast opcodes contain greater assert`() {
        val message = """broadcast failed: {"message":"logic eval error: Details: opcodes=btoi; >; assert"}"""

        assertSame(PaymentError.VoucherNotIncreasing, PaymentError.parse(message))
    }

    @Test
    fun `EXPECT broadcast failed with cleaned node message WHEN no opcodes are present`() {
        val message =
            """broadcast failed: {"message":"TransactionPool.Remember: transaction ABC: overspend (account X). Details: more"}"""

        val result = PaymentError.parse(message)

        assertEquals(PaymentError.BroadcastFailed("transaction ABC: overspend (account X)"), result)
        assertEquals(
            "Insufficient ALGO balance to cover transaction fees. Please add ALGO to your wallet.",
            result.userMessage,
        )
    }

    @Test
    fun `EXPECT broadcast failed to keep raw message WHEN node json has no message`() {
        val result = PaymentError.parse("broadcast failed: timeout")

        assertEquals(PaymentError.BroadcastFailed("broadcast failed: timeout"), result)
    }

    @Test
    fun `EXPECT broadcast user messages for known node errors`() {
        assertTrue(PaymentError.BroadcastFailed("balance below min").userMessage.contains("minimum required amount"))
        assertTrue(PaymentError.BroadcastFailed("asset not opted in").userMessage.contains("opted into"))
        assertTrue(PaymentError.BroadcastFailed("asset not found").userMessage.contains("opted into"))
        assertTrue(PaymentError.BroadcastFailed("fee too small").userMessage.contains("higher fee"))
        assertTrue(PaymentError.BroadcastFailed("logic eval error").userMessage.contains("smart contract"))
        assertEquals(
            "The transaction was rejected by the network. other",
            PaymentError.BroadcastFailed("other").userMessage,
        )
        assertTrue(PaymentError.BroadcastFailed(" ").userMessage.contains("could not be submitted"))
    }
}
