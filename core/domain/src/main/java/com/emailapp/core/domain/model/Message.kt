package com.emailapp.core.domain.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "messages",
    indices = [
        Index("threadId"),
        Index("accountId"),
        Index("folderId"),
        Index("receivedAt"),
        Index("isRead"),
        Index("isFlagged"),
    ],
    foreignKeys = [
        ForeignKey(entity = Thread::class, parentColumns = ["id"], childColumns = ["threadId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Account::class, parentColumns = ["id"], childColumns = ["accountId"], onDelete = ForeignKey.CASCADE),
    ]
)
data class Message(
    @PrimaryKey val id: String,
    val threadId: String,
    val accountId: String,
    val folderId: String,
    val messageId: String, // Provider's message ID (RFC 822 Message-ID)
    val inReplyTo: String?, // RFC 822 In-Reply-To
    val references: List<String>, // RFC 822 References
    val sender: EmailAddress,
    val to: List<EmailAddress>,
    val cc: List<EmailAddress>,
    val bcc: List<EmailAddress>,
    val subject: String,
    val snippet: String,
    val bodyText: String?,
    val bodyHtml: String?,
    val receivedAt: Instant,
    val sentAt: Instant?,
    val isRead: Boolean,
    val isFlagged: Boolean,
    val isDraft: Boolean,
    val isSent: Boolean,
    val hasAttachments: Boolean,
    val labels: List<String>, // Gmail labels / Outlook categories
    val size: Long,
    val headers: Map<String, String>, // Key headers for reference
    val syncStatus: SyncStatus,
    val localModifiedAt: Instant,
    val serverModifiedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    enum class SyncStatus {
        SYNCED, PENDING, FAILED, CONFLICT
    }

    // Helper to get all recipients
    fun allRecipients(): List<EmailAddress> = to + cc + bcc

    // Check if this message is from the current user
    fun isFromMe(accountEmail: String): Boolean = sender.email.equals(accountEmail, ignoreCase = true)

    companion object {
        fun createDraft(
            accountId: String,
            folderId: String,
            to: List<EmailAddress>,
            cc: List<EmailAddress>,
            bcc: List<EmailAddress>,
            subject: String,
            bodyText: String?,
            bodyHtml: String?,
            sender: EmailAddress,
        ): Message {
            val now = Instant.now()
            val id = "draft_${now.epochMilliseconds}_${(0..9).random().toString()}"
            return Message(
                id = id,
                threadId = id, // Temporary, will be updated on send
                accountId = accountId,
                folderId = folderId,
                messageId = "",
                inReplyTo = null,
                references = emptyList(),
                sender = sender,
                to = to,
                cc = cc,
                bcc = bcc,
                subject = subject,
                snippet = bodyText?.take(100) ?: "",
                bodyText = bodyText,
                bodyHtml = bodyHtml,
                receivedAt = now,
                sentAt = null,
                isRead = true,
                isFlagged = false,
                isDraft = true,
                isSent = false,
                hasAttachments = false,
                labels = emptyList(),
                size = (bodyText?.length ?: 0).toLong() + (bodyHtml?.length ?: 0).toLong(),
                headers = emptyMap(),
                syncStatus = SyncStatus.PENDING,
                localModifiedAt = now,
                serverModifiedAt = null,
                createdAt = now,
                updatedAt = now
            )
        }
    }
}

@Serializable
data class EmailAddress(
    val name: String?,
    val email: String
) {
    override fun toString(): String = name?.let { "$it <$email>" } ?: email

    companion object {
        fun parse(address: String): EmailAddress {
            // Simple RFC 822 parsing - in production use a proper parser
            val emailRegex = """<?([^<>@\s]+@[^<>@\s]+\.[^<>@\s]+)>?""".toRegex()
            val match = emailRegex.find(address)
            val email = match?.groupValues?.get(1) ?: address
            val name = address.substringBefore(email).trim().trim('"', '<', '>').ifBlank { null }
            return EmailAddress(name, email.lowercase())
        }

        fun parseList(addresses: String): List<EmailAddress> {
            return addresses.split(",").map { parse(it.trim()) }.filter { it.email.isNotBlank() }
        }
    }
}