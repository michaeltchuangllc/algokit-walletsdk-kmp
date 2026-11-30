package com.michaeltchuang.walletsdk.core.railmpp.spec

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class AuthParamsTest {
    @Test
    fun `EXPECT quoted and token params WHEN header has payment prefix`() {
        val result = AuthParams.parse("""Payment id="abc", realm="api.example.com", method=algorand""")

        assertEquals(mapOf("id" to "abc", "realm" to "api.example.com", "method" to "algorand"), result)
    }

    @Test
    fun `EXPECT keys in header order`() {
        val result = AuthParams.parse("""Payment z="1", a="2", m="3"""")

        assertEquals(listOf("z", "a", "m"), result.keys.toList())
    }

    @Test
    fun `EXPECT commas inside quoted values to be kept`() {
        val result = AuthParams.parse("""Payment description="one, two, three", id="x"""")

        assertEquals("one, two, three", result["description"])
        assertEquals("x", result["id"])
    }

    @Test
    fun `EXPECT escaped quotes and backslashes to be decoded`() {
        val result = AuthParams.parse("""Payment description="say \"hi\" \\ bye"""")

        assertEquals("""say "hi" \ bye""", result["description"])
    }

    @Test
    fun `EXPECT whitespace around equals and tabs to be ignored`() {
        val result = AuthParams.parse("Payment\tid = \"abc\" ,\trealm =  token ")

        assertEquals("abc", result["id"])
        assertEquals("token", result["realm"])
    }

    @Test
    fun `EXPECT header without prefix to be parsed as params`() {
        assertEquals(mapOf("id" to "abc"), AuthParams.parse("""id="abc""""))
    }

    @Test
    fun `EXPECT unterminated quoted value to be accepted`() {
        assertEquals("abc", AuthParams.parse("""Payment id="abc""")["id"])
    }

    @Test
    fun `EXPECT empty value WHEN equals is the last character`() {
        assertEquals("", AuthParams.parse("Payment id=")["id"])
    }

    @Test
    fun `EXPECT parsing to stop WHEN key has no value`() {
        val result = AuthParams.parse("""Payment id="abc", orphan realm="x"""")

        assertEquals(mapOf("id" to "abc"), result)
    }

    @Test
    fun `EXPECT stray quote to be skipped`() {
        val result = AuthParams.parse("""Payment "id="abc"""")

        assertEquals(mapOf("id" to "abc"), result)
    }

    @Test
    fun `EXPECT serialized header to escape values and round trip`() {
        val params = linkedMapOf("id" to "abc", "description" to """a "quoted" \ value""")

        val header = AuthParams.serialize(params)

        assertEquals("""Payment id="abc", description="a \"quoted\" \\ value"""", header)
        assertEquals(params, AuthParams.parse(header))
    }

    @Test
    fun `EXPECT payment prefix to be detected case insensitively`() {
        assertTrue(AuthParams.hasPaymentPrefix("payment abc"))
        assertTrue(AuthParams.hasPaymentPrefix("  PAYMENT abc"))
        assertFalse(AuthParams.hasPaymentPrefix("Bearer abc"))
        assertFalse(AuthParams.hasPaymentPrefix("Paymentabc"))
    }

    @Test
    fun `EXPECT payment prefix to be stripped only when present`() {
        assertEquals("token", AuthParams.stripPaymentPrefix("Payment   token"))
        assertEquals("Bearer token", AuthParams.stripPaymentPrefix("Bearer token"))
    }
}
