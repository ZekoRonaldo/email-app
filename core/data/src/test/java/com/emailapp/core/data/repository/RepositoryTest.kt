package com.emailapp.core.data.repository

import com.emailapp.core.data.db.AppDatabase
import com.emailapp.core.data.db.dao.AccountDao
import com.emailapp.core.data.db.dao.FolderDao
import com.emailapp.core.data.db.dao.MessageDao
import com.emailapp.core.data.db.dao.ThreadDao
import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.model.Folder
import com.emailapp.core.domain.model.Message
import com.emailapp.core.domain.model.Thread
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class RepositoryTest {

    private lateinit var database: AppDatabase
    private lateinit var accountDao: AccountDao
    private lateinit var folderDao: FolderDao
    private lateinit var messageDao: MessageDao
    private lateinit var threadDao: ThreadDao

    @Before
    fun setup() {
        database = AppDatabase.getTestInstance(androidx.test.core.app.ApplicationProvider.getApplicationContext())
        accountDao = database.accountDao()
        folderDao = database.folderDao()
        messageDao = database.messageDao()
        threadDao = database.threadDao()
    }

    @Test
    fun testAccountCrud() = runBlocking {
        val account = Account.create(
            provider = Account.Provider.GMAIL,
            email = "test@gmail.com",
            displayName = "Test User"
        )

        accountDao.insertAccount(account)
        val retrieved = accountDao.getAccount(account.id)
        assertNotNull(retrieved)
        assertEquals(account.email, retrieved?.email)
        assertEquals(account.displayName, retrieved?.displayName)

        val allAccounts = accountDao.getAllAccounts()
        assertEquals(1, allAccounts.size)

        val updatedAccount = account!!.copy(displayName = "Updated Name")
        accountDao.updateAccount(updatedAccount)
        val retrievedUpdated = accountDao.getAccount(account.id)
        assertEquals("Updated Name", retrievedUpdated?.displayName)

        accountDao.deleteAccountById(account.id)
        val deleted = accountDao.getAccount(account.id)
        assertNull(deleted)
    }

    @Test
    fun testDefaultAccount() = runBlocking {
        val account1 = Account.create(
            provider = Account.Provider.GMAIL,
            email = "test1@gmail.com",
            displayName = "Test 1",
            isDefault = false
        )
        val account2 = Account.create(
            provider = Account.Provider.OUTLOOK,
            email = "test2@outlook.com",
            displayName = "Test 2",
            isDefault = true
        )

        accountDao.insertAccount(account1)
        accountDao.insertAccount(account2)

        val defaultAccount = accountDao.getDefaultAccount()
        assertNotNull(defaultAccount)
        assertEquals(account2.id, defaultAccount?.id)

        accountDao.setDefaultAccount(account1.id)
        val newDefault = accountDao.getDefaultAccount()
        assertEquals(account1.id, newDefault?.id)
    }

    @Test
    fun testFolderCrud() = runBlocking {
        val accountId = "test_account"
        val folder = Folder(
            id = "${accountId}_test",
            accountId = accountId,
            name = "test",
            displayName = "Test Folder",
            type = Folder.FolderType.CUSTOM,
            parentId = null,
            childIds = emptyList(),
            messageCount = 0,
            unreadCount = 0,
            isSelectable = true,
            isSystem = false,
            iconRes = "ic_folder",
            color = null,
            syncEnabled = true,
            lastSyncedAt = null,
            serverId = null,
            createdAt = Instant.now(),
            updatedAt = Instant.now()
        )

        folderDao.insertFolder(folder)
        val retrieved = folderDao.getFolder(folder.id)
        assertNotNull(retrieved)
        assertEquals(folder.name, retrieved?.name)

        val folders = folderDao.getFoldersByAccount(accountId)
        assertEquals(1, folders.size)
    }

    @Test
    fun testMessageCrud() = runBlocking {
        val now = Instant.now()
        val message = Message(
            id = "msg_1",
            threadId = "thread_1",
            accountId = "account_1",
            folderId = "inbox",
            messageId = "<msg1@example.com>",
            inReplyTo = null,
            references = emptyList(),
            sender = Message.EmailAddress("Sender", "sender@example.com"),
            to = listOf(Message.EmailAddress("Recipient", "recipient@example.com")),
            cc = emptyList(),
            bcc = emptyList(),
            subject = "Test Subject",
            snippet = "Test snippet",
            bodyText = "Test body",
            bodyHtml = "<p>Test body</p>",
            receivedAt = now,
            sentAt = null,
            isRead = false,
            isFlagged = false,
            isDraft = false,
            isSent = false,
            hasAttachments = false,
            labels = emptyList(),
            size = 1024,
            headers = emptyMap(),
            syncStatus = Message.SyncStatus.SYNCED,
            localModifiedAt = now,
            serverModifiedAt = now,
            createdAt = now,
            updatedAt = now
        )

        messageDao.insertMessage(message)
        val retrieved = messageDao.getMessage(message.id)
        assertNotNull(retrieved)
        assertEquals(message.subject, retrieved?.subject)

        // Test thread queries
        val threadMessages = messageDao.getMessagesByThread(message.threadId)
        assertEquals(1, threadMessages.size)

        // Test folder queries
        val folderMessages = messageDao.getMessagesByFolderDesc(message.folderId, 50, 0)
        assertEquals(1, folderMessages.size)

        // Test status updates
        messageDao.markAsRead(listOf(message.id), now.epochMilliseconds)
        val updated = messageDao.getMessage(message.id)
        assertTrue(updated?.isRead == true)

        messageDao.flagMessages(listOf(message.id), now.epochMilliseconds)
        val flagged = messageDao.getMessage(message.id)
        assertTrue(flagged?.isFlagged == true)
    }

    @Test
    fun testThreadCrud() = runBlocking {
        val now = Instant.now()
        val thread = Thread(
            id = "thread_1",
            accountId = "account_1",
            folderId = "inbox",
            subject = "Test Thread",
            participantEmails = listOf("a@example.com", "b@example.com"),
            participantNames = listOf("Alice", "Bob"),
            messageCount = 2,
            unreadCount = 1,
            lastMessageAt = now,
            lastMessageSnippet = "Latest message",
            lastMessageSender = "Alice",
            hasAttachments = false,
            isFlagged = false,
            hasUnread = true,
            labels = emptyList(),
            syncStatus = Message.SyncStatus.SYNCED,
            localModifiedAt = now,
            serverModifiedAt = now,
            createdAt = now,
            updatedAt = now
        )

        threadDao.insertThread(thread)
        val retrieved = threadDao.getThread(thread.id)
        assertNotNull(retrieved)
        assertEquals(thread.subject, retrieved?.subject)

        val folderThreads = threadDao.getThreadsByFolderDesc(thread.folderId, 50, 0)
        assertEquals(1, folderThreads.size)

        // Test refresh from messages
        threadDao.refreshThreadFromMessages(thread.id, now.epochMilliseconds)
        val refreshed = threadDao.getThread(thread.id)
        assertNotNull(refreshed)
    }

    @Test
    fun testFlowObservation() = runBlocking {
        val account = Account.create(
            provider = Account.Provider.GMAIL,
            email = "flow_test@gmail.com",
            displayName = "Flow Test"
        )

        // Test that flow emits
        val flow = accountDao.getAllAccountsFlow()
        var emissionCount = 0
        flow.take(2).collect { accounts ->
            emissionCount++
            if (emissionCount == 1) {
                assertEquals(0, accounts.size)
            } else {
                assertEquals(1, accounts.size)
                assertEquals(account.email, accounts[0].email)
            }
        }

        accountDao.insertAccount(account)
    }
}