package com.michaeltchuang.walletsdk.core.foundation.utils

import com.michaeltchuang.walletsdk.core.foundation.WalletSdkResult
import com.michaeltchuang.walletsdk.utils.DataResource
import kotlinx.coroutines.test.runTest
import kotlinx.io.IOException
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertSame
import kotlin.test.assertTrue

class ResultTypesTest {
    private val exception = IllegalStateException("failure")

    @Test
    fun `EXPECT result success to call success callback and map data`() =
        runTest {
            val result: Result<String> = Result.Success("data")
            var received: String? = null

            result.use(onSuccess = { received = it }, onFailed = { _, _ -> error("not expected") })

            assertEquals("data", received)
            assertEquals(Result.Success(4), result.map { it.length })
        }

    @Test
    fun `EXPECT result error to call failed callback and keep error on map`() =
        runTest {
            val result: Result<String> = Result.Error(exception, 500)
            var received: Pair<Exception, Int?>? = null

            result.use(onSuccess = { error("not expected") }, onFailed = { e, code -> received = e to code })
            Result.Success("x").use()

            assertEquals(exception to 500, received)
            assertEquals(Result.Error(exception, 500), result.map { it.length })
        }

    @Test
    fun `EXPECT result error message as resource error`() {
        assertEquals("io", Result.Error(IOException("io")).getAsResourceError())
        assertEquals("failure", Result.Error(exception).getAsResourceError())
    }

    @Test
    fun `EXPECT algokit result accessors for success and error`() =
        runTest {
            val success: AlgoKitResult<String> = AlgoKitResult.Success("data")
            val error: AlgoKitResult<String> = AlgoKitResult.Error(exception, 404)

            assertTrue(success.isSuccess)
            assertFalse(success.isFailed)
            assertEquals("data", success.getDataOrNull())
            assertNull(success.getExceptionOrNull())
            assertEquals("ok:data", success.use({ "ok:$it" }, { _, _ -> "failed" }))
            assertEquals(AlgoKitResult.Success(4), success.map { it.length })

            assertTrue(error.isFailed)
            assertFalse(error.isSuccess)
            assertNull(error.getDataOrNull())
            assertSame(exception, error.getExceptionOrNull())
            assertEquals("failed:404", error.use({ "ok" }, { _, code -> "failed:$code" }))
            assertEquals(AlgoKitResult.Error(exception, 404), error.map { it.length })
        }

    @Test
    fun `EXPECT wallet sdk result accessors for success and error`() =
        runTest {
            val success: WalletSdkResult<String> = WalletSdkResult.Success("data")
            val error: WalletSdkResult<String> = WalletSdkResult.Error(exception, 404)

            assertTrue(success.isSuccess)
            assertFalse(success.isFailed)
            assertEquals("data", success.getDataOrNull())
            assertNull(success.getExceptionOrNull())
            assertEquals("ok:data", success.use({ "ok:$it" }, { _, _ -> "failed" }))
            assertEquals(WalletSdkResult.Success(4), success.map { it.length })

            assertTrue(error.isFailed)
            assertFalse(error.isSuccess)
            assertNull(error.getDataOrNull())
            assertSame(exception, error.getExceptionOrNull())
            assertEquals("failed:404", error.use({ "ok" }, { _, code -> "failed:$code" }))
            assertEquals(WalletSdkResult.Error(exception, 404), error.map { it.length })
        }

    @Test
    fun `EXPECT data resource to call the matching callback`() =
        runTest {
            val calls = mutableListOf<String>()
            val apiError = DataResource.Error.Api<String>(exception, 500)
            val localError = DataResource.Error.Local<String>(exception)

            DataResource.Success("data").useSuspended(onSuccess = { calls.add("success:$it") })
            apiError.useSuspended(onFailed = { calls.add("api:${it.code}") })
            localError.useSuspended(onFailed = { calls.add("local:${it.exception?.message}") })
            DataResource.Loading<String>().useSuspended(onLoading = { calls.add("loading") })
            DataResource.Loading<String>().useSuspended()

            assertEquals(listOf("success:data", "api:500", "local:failure", "loading"), calls)
            assertIs<DataResource.Error<String>>(apiError)
            assertNull(localError.code)
            assertNull(apiError.data)
        }
}
