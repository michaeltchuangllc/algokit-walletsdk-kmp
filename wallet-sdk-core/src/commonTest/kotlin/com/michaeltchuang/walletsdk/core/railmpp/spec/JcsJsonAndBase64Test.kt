package com.michaeltchuang.walletsdk.core.railmpp.spec

import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class JcsJsonAndBase64Test {
    @Test
    fun `EXPECT object keys sorted recursively and compact output`() {
        val json =
            buildJsonObject {
                put("b", 1)
                put(
                    "a",
                    buildJsonObject {
                        put("z", true)
                        put("c", "x")
                    },
                )
                put(
                    "list",
                    buildJsonArray {
                        add(
                            buildJsonObject {
                                put("y", 2)
                                put("x", 1)
                            },
                        )
                        add(JsonPrimitive("s"))
                    },
                )
            }

        assertEquals("""{"a":{"c":"x","z":true},"b":1,"list":[{"x":1,"y":2},"s"]}""", JcsJson.canonicalize(json))
    }

    @Test
    fun `EXPECT array order and primitives to be kept`() {
        assertEquals("""[3,1,2]""", JcsJson.canonicalize(JsonArray(listOf(3, 1, 2).map { JsonPrimitive(it) })))
        assertEquals("\"text\"", JcsJson.canonicalize(JsonPrimitive("text")))
    }

    @Test
    fun `EXPECT base64url without padding and url safe alphabet`() {
        val bytes = byteArrayOf(0xfb.toByte(), 0xff.toByte(), 0xfe.toByte(), 0x01)

        val encoded = Base64Url.encode(bytes)

        assertEquals("-__-AQ", encoded)
        assertFalse(encoded.contains('='))
        assertContentEquals(bytes, Base64Url.decode(encoded))
    }

    @Test
    fun `EXPECT base64url decode to accept padding`() {
        assertEquals("hi", Base64Url.decodeToString("aGk="))
        assertEquals("hi", Base64Url.decodeToString("aGk"))
    }

    @Test
    fun `EXPECT base64url string round trip`() {
        val text = """{"a":"ü/+?"}"""

        assertEquals(text, Base64Url.decodeToString(Base64Url.encode(text)))
    }

    @Test
    fun `EXPECT standard base64 with padding and round trip`() {
        val bytes = byteArrayOf(0xfb.toByte(), 0xff.toByte())

        assertEquals("+/8=", Base64Std.encode(bytes))
        assertContentEquals(bytes, Base64Std.decode("+/8="))
        assertContentEquals(bytes, Base64Std.decode("+/8"))
    }
}
