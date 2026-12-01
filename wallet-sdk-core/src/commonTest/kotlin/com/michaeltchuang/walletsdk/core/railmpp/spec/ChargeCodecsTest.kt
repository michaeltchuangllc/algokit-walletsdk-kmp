package com.michaeltchuang.walletsdk.core.railmpp.spec

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ChargeCodecsTest {
    private val request =
        buildJsonObject {
            put("amount", "1000")
            put("currency", "USDC")
            put("recipient", RECIPIENT)
            put("description", "Article")
            put(
                "methodDetails",
                buildJsonObject {
                    put("network", "testnet")
                    put("asaId", "10458941")
                    put("challengeReference", "ref-1")
                    put("lease", "lease-1")
                    put("feePayer", true)
                    put("feePayerKey", "FEEPAYER")
                    put(
                        "suggestedParams",
                        buildJsonObject {
                            put("firstValid", 100)
                            put("lastValid", 1100)
                            put("genesisHash", "hash")
                            put("genesisId", "testnet-v1.0")
                            put("fee", 0)
                            put("minFee", 1000)
                        },
                    )
                },
            )
        }

    private val challenge =
        ChargeChallenge(
            id = "challenge-id",
            realm = "api.example.com",
            method = "algorand",
            intent = "charge",
            request = request,
            expires = "2026-12-01T00:00:00Z",
            description = "Pay, please",
            digest = "sha-256=abc",
            opaque = buildJsonObject { put("session", "s1") },
        )

    @Test
    fun `EXPECT challenge to round trip through the auth header`() {
        val header = ChargeChallengeCodec.toAuthHeader(challenge)

        assertTrue(header.startsWith("Payment "))
        assertEquals(challenge, ChargeChallengeCodec.fromAuthHeader(header))
    }

    @Test
    fun `EXPECT optional challenge fields to be omitted WHEN null`() {
        val minimal = challenge.copy(expires = null, description = null, digest = null, opaque = null)

        val header = ChargeChallengeCodec.toAuthHeader(minimal)

        assertFalse(header.contains("expires="))
        assertFalse(header.contains("opaque="))
        assertEquals(minimal, ChargeChallengeCodec.fromAuthHeader(header))
    }

    @Test
    fun `EXPECT error WHEN challenge header is missing a required param`() {
        val error = assertFailsWith<IllegalStateException> { ChargeChallengeCodec.fromAuthHeader("""Payment id="x"""") }

        assertEquals("MPP challenge missing 'realm'", error.message)
    }

    @Test
    fun `EXPECT computed id to verify only with the same key and fields`() {
        val signed = challenge.copy(id = ChargeChallengeCodec.computeId(challenge, SECRET))

        assertTrue(ChargeChallengeCodec.verifyId(signed, SECRET))
        assertFalse(ChargeChallengeCodec.verifyId(signed, "other-secret"))
        assertFalse(ChargeChallengeCodec.verifyId(signed.copy(realm = "evil.example.com"), SECRET))
        assertFalse(ChargeChallengeCodec.verifyId(challenge, SECRET))
    }

    @Test
    fun `EXPECT computed id to ignore request key order`() {
        val reordered = JsonObject(request.entries.reversed().associate { it.key to it.value })

        assertEquals(
            ChargeChallengeCodec.computeId(challenge, SECRET),
            ChargeChallengeCodec.computeId(challenge.copy(request = reordered), SECRET),
        )
        assertNotEquals(
            ChargeChallengeCodec.computeId(challenge, SECRET),
            ChargeChallengeCodec.computeId(challenge.copy(expires = null), SECRET),
        )
    }

    @Test
    fun `EXPECT algorand request fields to be parsed`() {
        val result = ChargeRequestCodec.parseAlgorandRequest(request)

        assertEquals(
            ChargeRequest(
                amount = "1000",
                currency = "USDC",
                recipient = RECIPIENT,
                description = "Article",
                externalId = null,
                network = "testnet",
                asaId = "10458941",
                challengeReference = "ref-1",
                lease = "lease-1",
                feePayer = true,
                feePayerKey = "FEEPAYER",
                suggestedParams =
                    SuggestedParams(
                        firstValid = 100,
                        lastValid = 1100,
                        genesisHash = "hash",
                        genesisId = "testnet-v1.0",
                        fee = 0,
                        minFee = 1000,
                    ),
            ),
            result,
        )
    }

    @Test
    fun `EXPECT error WHEN algorand request has no method details`() {
        val noDetails =
            buildJsonObject {
                put("amount", "1")
                put("currency", "ALGO")
                put("recipient", RECIPIENT)
            }

        val error = assertFailsWith<IllegalStateException> { ChargeRequestCodec.parseAlgorandRequest(noDetails) }

        assertEquals("Missing 'challengeReference'", error.message)
    }

    @Test
    fun `EXPECT solana request fields to be parsed and blank values treated as null`() {
        val solana =
            buildJsonObject {
                put("amount", "5")
                put("currency", "USDC")
                put("recipient", "SolRecipient")
                put("externalId", " ")
                put(
                    "methodDetails",
                    buildJsonObject {
                        put("network", "devnet")
                        put("mint", "Mint111")
                    },
                )
            }

        assertEquals(
            SolanaChargeRequest(
                amount = "5",
                currency = "USDC",
                recipient = "SolRecipient",
                description = null,
                externalId = null,
                network = "devnet",
                mint = "Mint111",
            ),
            ChargeRequestCodec.parseSolanaRequest(solana),
        )
    }

    @Test
    fun `EXPECT algorand credential to round trip through the auth header`() {
        val credential =
            ChargeCredential(
                challenge = challenge,
                payload = ChargePayload(paymentGroup = listOf("dHgx", "dHgy"), paymentIndex = 1),
                source = "did:example:payer",
            )

        val header = ChargeCredentialCodec.toAuthHeader(credential)

        assertTrue(header.startsWith("Payment "))
        assertEquals(credential, ChargeCredentialCodec.fromAuthHeader(header))
    }

    @Test
    fun `EXPECT solana credential to round trip without optional fields`() {
        val credential =
            ChargeCredential(
                challenge = challenge.copy(expires = null, description = null, digest = null, opaque = null),
                payload = ChargePayload(signedTransaction = "c2lnbmVk"),
            )

        val result = ChargeCredentialCodec.fromAuthHeader(ChargeCredentialCodec.toAuthHeader(credential))

        assertEquals(credential, result)
        assertNull(result.payload.paymentGroup)
        assertNull(result.source)
    }

    @Test
    fun `EXPECT error WHEN credential is missing challenge or payload`() {
        val noChallenge = "Payment " + Base64Url.encode("""{"payload":{}}""")
        val noPayload =
            "Payment " +
                Base64Url.encode(
                    """{"challenge":{"id":"i","realm":"r","method":"m","intent":"c","request":"${
                        ChargeRequestCodec.serialize(request)
                    }"}}""",
                )

        assertEquals(
            "MPP credential missing 'challenge'",
            assertFailsWith<IllegalStateException> { ChargeCredentialCodec.fromAuthHeader(noChallenge) }.message,
        )
        assertEquals(
            "MPP credential missing 'payload'",
            assertFailsWith<IllegalStateException> { ChargeCredentialCodec.fromAuthHeader(noPayload) }.message,
        )
    }

    @Test
    fun `EXPECT receipt to round trip through the header`() {
        val receipt =
            ChargeReceipt(
                method = "algorand",
                reference = "TXID",
                status = "success",
                timestamp = "2026-11-30T12:00:00Z",
            )

        val header = ChargeReceiptCodec.toHeader(receipt)

        assertTrue(header.startsWith("Payment "))
        assertEquals(receipt, ChargeReceiptCodec.fromHeader(header))
    }

    @Test
    fun `EXPECT receipt defaults WHEN header has only reference`() {
        val result = ChargeReceiptCodec.fromHeader("Payment " + Base64Url.encode("""{"reference":"TXID"}"""))

        assertEquals("algorand", result.method)
        assertEquals("TXID", result.reference)
        assertEquals("success", result.status)
        assertTrue(result.timestamp.isNotBlank())
    }

    @Test
    fun `EXPECT request codec to serialize canonical base64url json`() {
        val encoded =
            ChargeRequestCodec.serialize(
                buildJsonObject {
                    put("b", 1)
                    put("a", 2)
                },
            )

        assertEquals("""{"a":2,"b":1}""", Base64Url.decodeToString(encoded))
        assertEquals(
            buildJsonObject {
                put("a", 2)
                put("b", 1)
            },
            ChargeRequestCodec.deserialize(encoded),
        )
    }

    private companion object {
        const val SECRET = "server-secret"
        const val RECIPIENT = "WOLFYW4VEVVGEGVLQWEL4EMJ5SFCD3UCNKDH2DCUB5HQ6HLM6URZBMPXLI"
    }
}
