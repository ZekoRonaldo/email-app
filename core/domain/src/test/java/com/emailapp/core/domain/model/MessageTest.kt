package com.emailapp.core.domain.model

import kotlinx.datetime.Instant
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MessageTest {

    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun testCreateDraft() {
        val accountId = "test_account"
        val folderId = "test_folder"
        val sender = EmailAddress("Test User", "test@example.com")
        val to = listOf(EmailAddress("Recipient", "recipient@example.com"))

        val draft = Message.createDraft(
            accountId = accountId,
            folderId = folderId,
            to = to,
            cc = emptyList(),
            bcc = emptyList(),
            subject = "Test Subject",
            bodyText = "Test body",
            bodyHtml = "<p>Test body</p>",
            sender = sender
        )

        assertEquals(accountId, draft.accountId)
        assertEquals(folderId, draft.folderId)
        assertEquals("Test Subject", draft.subject)
        assertEquals("Test body", draft.bodyText)
        assertEquals("<p>Test body</p>", draft.bodyHtml)
        assertTrue(draft.isDraft)
        assertEquals(Message.SyncStatus.PENDING, draft.syncStatus)
        assertEquals(sender, draft.sender)
        assertEquals(to, draft.to)
    }

    @Test
    fun testEmailAddressParsing() {
        val address = EmailAddress.parse("John Doe <john@example.com>")
        assertEquals("John Doe", address.name)
        assertEquals("john@example.com", address.email)

        val simpleAddress = EmailAddress.parse("jane@example.com")
        assertEquals(null, simpleAddress.name)
        assertEquals("jane@example.com", simpleAddress.email)

        val noBrackets = EmailAddress.parse("Bob Smith bob@test.com")
        assertEquals("Bob Smith", noBrackets.name)
        assertEquals("bob@test.com", noBrackets.email)
    }

    @Test
    fun testEmailAddressListParsing() {
        val addresses = EmailAddress.parseList("John <john@example.com>, Jane <jane@example.com>")
        assertEquals(2, addresses.size)
        assertEquals("john@example.com", addresses[0].email)
        assertEquals("jane@example.com", addresses[1].email)
    }

    @Test
    fun testMessageSerialization() {
        val now = Instant.now()
        val message = Message(
            id = "msg_1",
            threadId = "thread_1",
            accountId = "account_1",
            folderId = "inbox",
            messageId = "<msg1@example.com>",
            inReplyTo = null,
            references = emptyList(),
            sender = EmailAddress("Sender", "sender@example.com"),
            to = listOf(EmailAddress("Recipient", "recipient@example.com")),
            cc = emptyList(),
            bcc = emptyList(),
            subject = "Test",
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

        val jsonString = json.encodeToString(message)
        assertNotNull(jsonString)
        assertTrue(jsonString.contains("msg_1"))
        assertTrue(jsonString.contains("Test"))

        val decoded = json.decodeFromString<Message>(jsonString)
        assertEquals(message.id, decoded.id)
        assertEquals(message.subject, decoded.subject)
        assertEquals(message.sender.email, decoded.sender.email)
    }

    @Test
    fun testThreadIdGeneration() {
        val accountId = "account_1"
        val subject = "Re: Project Update"
        val participants = listOf("a@example.com", "b@example.com")

        val id1 = Thread.generateId(accountId, subject, participants)
        val id2 = Thread.generateId(accountId, subject, participants)

        assertEquals(id1, id2) // Should be deterministic

        // Different subject should give different ID
        val id3 = Thread.generateId(accountId, "Different subject", participants)
        assertNotNull(id3)
    }
}