package com.michaeltchuang.walletsdk.core.foundation.utils

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class ListQueuingHelperTest {
    private val nextItems = mutableListOf<Triple<String, Int, Int>>()
    private val completed = mutableListOf<List<Int?>>()

    private val sut =
        ListQueuingHelper<String, Int>().apply {
            initListener(
                object : ListQueuingHelper.Listener<String, Int> {
                    override fun onAllItemsDequeued(dequeuedItemList: List<Int?>) {
                        completed.add(dequeuedItemList)
                    }

                    override fun onNextItemToBeDequeued(
                        item: String,
                        currentItemIndex: Int,
                        totalItemCount: Int,
                    ) {
                        nextItems.add(Triple(item, currentItemIndex, totalItemCount))
                    }
                },
            )
        }

    @Test
    fun `EXPECT items to be dequeued one by one and results reported at the end`() {
        sut.initItemsToBeEnqueued(listOf("a", "b", "c"))
        assertEquals("a", sut.currentItem)

        sut.cacheDequeuedItem(1)
        assertEquals("b", sut.currentItem)

        sut.cacheDequeuedItem(null)
        assertEquals("c", sut.currentItem)

        sut.cacheDequeuedItem(3)

        assertEquals(listOf(Triple("a", 1, 3), Triple("b", 2, 3), Triple("c", 3, 3)), nextItems)
        assertEquals(listOf<List<Int?>>(listOf(1, null, 3)), completed)
        assertNull(sut.currentItem)
    }

    @Test
    fun `EXPECT current item to be announced again WHEN requeued`() {
        sut.initItemsToBeEnqueued(listOf("a", "b"))

        sut.requeueCurrentItem()

        assertEquals(listOf(Triple("a", 1, 2), Triple("a", 1, 2)), nextItems)
        assertEquals("a", sut.currentItem)
    }

    @Test
    fun `EXPECT previous queue to be discarded WHEN new items are enqueued`() {
        sut.initItemsToBeEnqueued(listOf("a", "b"))
        sut.cacheDequeuedItem(1)

        sut.initItemsToBeEnqueued(listOf("x"))
        sut.cacheDequeuedItem(9)

        assertEquals(listOf<List<Int?>>(listOf(9)), completed)
    }

    @Test
    fun `EXPECT nothing to be announced WHEN queue is empty or cleared`() {
        sut.initItemsToBeEnqueued(emptyList())
        assertNull(sut.currentItem)

        sut.initItemsToBeEnqueued(listOf("a"))
        sut.clearCachedData()

        assertNull(sut.currentItem)
        assertEquals(listOf(Triple("a", 1, 1)), nextItems)
        assertTrue(completed.isEmpty())
    }
}
