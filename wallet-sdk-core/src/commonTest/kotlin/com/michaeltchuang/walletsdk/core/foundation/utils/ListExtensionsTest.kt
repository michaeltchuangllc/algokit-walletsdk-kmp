package com.michaeltchuang.walletsdk.core.foundation.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class ListExtensionsTest {
    @Test
    fun `EXPECT float array to be partitioned by index`() {
        val (even, odd) = floatArrayOf(1f, 2f, 3f, 4f, 5f).partitionIndexed { index, _ -> index % 2 == 0 }

        assertEquals(listOf(1f, 3f, 5f), even)
        assertEquals(listOf(2f, 4f), odd)
    }

    @Test
    fun `EXPECT number list as query string`() {
        assertEquals("1,12,123", listOf(1, 12L, 123).toQueryString())
        assertEquals("", emptyList<Number>().toQueryString())
    }

    @Test
    fun `EXPECT list as csv string`() {
        assertEquals("a,1,null", listOf("a", 1, null).toCsvString())
    }

    @Test
    fun `EXPECT first matching element to be removed and returned`() {
        val list = mutableListOf(1, 2, 3, 4)

        assertEquals(2, list.popIfOrNull { it % 2 == 0 })
        assertEquals(listOf(1, 3, 4), list)
    }

    @Test
    fun `EXPECT null and unchanged list WHEN no element matches`() {
        val list = mutableListOf(1, 3)

        assertNull(list.popIfOrNull { it > 5 })
        assertEquals(listOf(1, 3), list)
    }

    @Test
    fun `EXPECT mapped list WHEN every element maps to a value`() {
        assertEquals(listOf(2, 4), listOf<Int?>(1, 2).mapToNotNullableListOrNull { it?.times(2) })
    }

    @Test
    fun `EXPECT null WHEN any element maps to null`() {
        assertNull(listOf<Int?>(1, null, 3).mapToNotNullableListOrNull { it?.times(2) })
    }
}
