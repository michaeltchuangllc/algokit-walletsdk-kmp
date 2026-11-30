package com.michaeltchuang.walletsdk.core.foundation.json

import kotlinx.serialization.Serializable
import kotlin.reflect.typeOf
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class JsonSerializerImplTest {
    private val sut = JsonSerializerImpl()

    @Serializable
    data class Sample(
        val name: String,
        val count: Int = 0,
    )

    @Test
    fun `EXPECT object to round trip through json`() {
        val json = sut.toJson(Sample("a", 2), typeOf<Sample>())

        assertEquals("""{"name":"a","count":2}""", json)
        assertEquals(Sample("a", 2), sut.fromJson<Sample>(json, typeOf<Sample>()))
    }

    @Test
    fun `EXPECT unknown keys and unquoted values to be accepted`() {
        assertEquals(Sample("a", 0), sut.fromJson<Sample>("""{name:a,extra:1}""", typeOf<Sample>()))
    }

    @Test
    fun `EXPECT null WHEN json is invalid for the type`() {
        assertNull(sut.fromJson<Sample>("""{"count":1}""", typeOf<Sample>()))
        assertNull(sut.fromJson<Sample>("not json", typeOf<Sample>()))
    }
}
