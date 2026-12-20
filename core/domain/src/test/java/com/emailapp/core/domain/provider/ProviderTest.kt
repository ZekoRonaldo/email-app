package com.emailapp.core.domain.provider

import com.emailapp.core.data.provider.gmail.GmailProvider
import com.emailapp.core.data.provider.outlook.OutlookProvider
import com.emailapp.core.domain.model.Account
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ProviderTest {

    @Test
    fun testGmailProviderCapabilities() {
        val provider = GmailProvider()
        runBlocking {
            assertEquals("gmail", provider.id)
            assertEquals("Gmail", provider.displayName)
            assertTrue(provider.requiredScopes.contains("https://www.googleapis.com/auth/gmail.readonly"))
            assertTrue(provider.requiredScopes.contains("https://www.googleapis.com/auth/gmail.send"))
            assertTrue(provider.supportsFeature(ProviderFeature.PUSH_NOTIFICATIONS))
            assertTrue(provider.supportsFeature(ProviderFeature.DELTA_SYNC))
            assertTrue(provider.supportsFeature(ProviderFeature.LABELS))
            assertTrue(provider.supportsFeature(ProviderFeature.CATEGORIES))
        }
    }

    @Test
    fun testOutlookProviderCapabilities() {
        val provider = OutlookProvider()
        runBlocking {
            assertEquals("outlook", provider.id)
            assertEquals("Outlook", provider.displayName)
            assertTrue(provider.requiredScopes.contains("https://graph.microsoft.com/Mail.Read"))
            assertTrue(provider.requiredScopes.contains("https://graph.microsoft.com/Mail.Send"))
            assertTrue(provider.supportsFeature(ProviderFeature.PUSH_NOTIFICATIONS))
            assertTrue(provider.supportsFeature(ProviderFeature.DELTA_SYNC))
            assertTrue(provider.supportsFeature(ProviderFeature.CATEGORIES))
            assertTrue(provider.supportsFeature(ProviderFeature.SCHEDULE_SEND))
            assertTrue(provider.supportsFeature(ProviderFeature.READ_RECEIPTS))
            assertTrue(provider.supportsFeature(ProviderFeature.ENCRYPTION))
        }
    }

    @Test
    fun testGmailProviderAuthFlow() {
        val provider = GmailProvider()
        runBlocking {
            val result = provider.startAuthentication("com.emailapp://oauth2redirect")
            assertTrue(result.isSuccess)
            val authUrl = result.getOrNull()?.authUrl
            assertNotNull(authUrl)
            assertTrue(authUrl!!.contains("accounts.google.com"))
            assertTrue(authUrl.contains("code_challenge_method=S256"))
            assertTrue(authUrl.contains("access_type=offline"))
        }
    }

    @Test
    fun testOutlookProviderAuthFlow() {
        val provider = OutlookProvider()
        runBlocking {
            val result = provider.startAuthentication("com.emailapp://oauth2redirect")
            assertTrue(result.isSuccess)
            val authUrl = result.getOrNull()?.authUrl
            assertNotNull(authUrl)
            assertTrue(authUrl!!.contains("login.microsoftonline.com"))
            assertTrue(authUrl.contains("code_challenge_method=S256"))
            assertTrue(authUrl.contains("prompt=select_account"))
        }
    }

    @Test
    fun testTokenExchange() {
        val gmailProvider = GmailProvider()
        runBlocking {
            val result = gmailProvider.exchangeCodeForTokens("test_code", "com.emailapp://oauth2redirect")
            assertTrue(result.isSuccess)
            val tokens = result.getOrNull()
            assertNotNull(tokens?.accessToken)
            assertNotNull(tokens?.refreshToken)
            assertEquals(3600, tokens?.expiresIn)
        }
    }

    @Test
    fun testTokenRefresh() {
        val gmailProvider = GmailProvider()
        runBlocking {
            val result = gmailProvider.refreshAccessToken("test_refresh_token")
            assertTrue(result.isSuccess)
            val tokens = result.getOrNull()
            assertNotNull(tokens?.accessToken)
            assertEquals("test_refresh_token", tokens?.refreshToken) // Same refresh token returned
        }
    }

    @Test
    fun testGmailListFolders() {
        val provider = GmailProvider()
        val account = Account.create(
            provider = Account.Provider.GMAIL,
            email = "test@gmail.com",
            displayName = "Test User"
        )
        runBlocking {
            val result = provider.listFolders(account)
            assertTrue(result.isSuccess)
            val folders = result.getOrNull()
            assertNotNull(folders)
            assertTrue(folders!!.size >= 6) // Inbox, Sent, Drafts, Trash, Spam, Archive
            val inbox = folders.find { it.type == com.emailapp.core.domain.model.Folder.FolderType.INBOX }
            assertNotNull(inbox)
            assertEquals("INBOX", inbox?.serverId)
        }
    }

    @Test
    fun testOutlookListFolders() {
        val provider = OutlookProvider()
        val account = Account.create(
            provider = Account.Provider.OUTLOOK,
            email = "test@outlook.com",
            displayName = "Test User"
        )
        runBlocking {
            val result = provider.listFolders(account)
            assertTrue(result.isSuccess)
            val folders = result.getOrNull()
            assertNotNull(folders)
            assertTrue(folders!!.size >= 6) // Inbox, Sent, Drafts, Deleted, Junk, Archive
            val inbox = folders.find { it.type == com.emailapp.core.domain.model.Folder.FolderType.INBOX }
            assertNotNull(inbox)
            assertEquals("inbox", inbox?.serverId)
        }
    }

    @Test
    fun testProviderFactory() {
        val factory = com.emailapp.core.data.provider.ProviderFactoryImpl(
            GmailProvider(),
            OutlookProvider()
        )

        val gmailAccount = Account.create(
            provider = Account.Provider.GMAIL,
            email = "test@gmail.com",
            displayName = "Test"
        )
        val outlookAccount = Account.create(
            provider = Account.Provider.OUTLOOK,
            email = "test@outlook.com",
            displayName = "Test"
        )

        val gmailProvider = factory.getProvider(gmailAccount)
        val outlookProvider = factory.getProvider(outlookAccount)

        assertEquals("gmail", gmailProvider.id)
        assertEquals("outlook", outlookProvider.id)

        assertEquals(gmailProvider, factory.getProvider("gmail"))
        assertEquals(outlookProvider, factory.getProvider("outlook"))
        assertNull(factory.getProvider("unknown"))
    }
}