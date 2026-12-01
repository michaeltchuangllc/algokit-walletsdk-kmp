package com.michaeltchuang.walletsdk.core.deeplink.builder

import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLink
import com.michaeltchuang.walletsdk.core.deeplink.model.DeepLinkPayload
import com.michaeltchuang.walletsdk.core.deeplink.model.WebImportQrCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class WebImportQrCodeDeepLinkBuilderTest {
    private val sut = WebImportQrCodeDeepLinkBuilder()
    private val validPayload =
        DeepLinkPayload(webImportQrCode = WebImportQrCode(BACKUP_ID, ENCRYPTION_KEY), rawDeepLinkUri = "")

    @Test
    fun `EXPECT requirements met WHEN only web import qr code is provided`() {
        assertTrue(sut.doesDeeplinkMeetTheRequirements(validPayload))
    }

    @Test
    fun `EXPECT requirements not met WHEN web import qr code is missing`() {
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(webImportQrCode = null)))
    }

    @Test
    fun `EXPECT requirements not met WHEN another field is provided`() {
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(accountAddress = "A")))
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(url = "https://example.com")))
        assertFalse(sut.doesDeeplinkMeetTheRequirements(validPayload.copy(mnemonic = "m")))
    }

    @Test
    fun `EXPECT web import deeplink WHEN created`() {
        assertEquals(
            DeepLink.WebImportQrCode(backupId = BACKUP_ID, encryptionKey = ENCRYPTION_KEY),
            sut.createDeepLink(validPayload),
        )
    }

    @Test
    fun `EXPECT empty values WHEN created without web import qr code`() {
        assertEquals(
            DeepLink.WebImportQrCode(backupId = "", encryptionKey = ""),
            sut.createDeepLink(validPayload.copy(webImportQrCode = null)),
        )
    }

    private companion object {
        const val BACKUP_ID = "backup-id"
        const val ENCRYPTION_KEY = "encryption-key"
    }
}
