package com.emailapp.core.domain.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "threads",
    indices = [
        Index("accountId"),
        Index("folderId"),
        Index("lastMessageAt"),
        Index("hasUnread"),
        Index("isFlagged"),
    ]
)
data class Thread(
    @PrimaryKey val id: String,
    val accountId: String,
    val folderId: String,
    val subject: String,
    val participantEmails: List<String>,
    val participantNames: List<String>,
    val messageCount: Int,
    val unreadCount: Int,
    val lastMessageAt: Instant,
    val lastMessageSnippet: String,
    val lastMessageSender: String,
    val hasAttachments: Boolean,
    val isFlagged: Boolean,
    val hasUnread: Boolean,
    val labels: List<String>,
    val syncStatus: Message.SyncStatus,
    val localModifiedAt: Instant,
    val serverModifiedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    // Display name for the thread (first participant or sender)
    val displayName: String
        get() = participantNames.firstOrNull()?.ifBlank { null } ?: participantEmails.firstOrNull() ?: "Unknown"

    // Short participant list for UI
    val participantSummary: String
        get() = when (participantEmails.size) {
            0 -> "No participants"
            1 -> displayName
            2 -> "${participantNames[0].ifBlank { participantEmails[0] }}, ${participantNames[1].ifBlank { participantEmails[1] }}"
            else -> "${participantNames[0].ifBlank { participantEmails[0] }} + ${participantEmails.size - 1} others"
        }

    companion object {
        fun generateId(accountId: String, subject: String, participantEmails: List<String>): String {
            // Generate a stable thread ID based on normalized subject and participants
            val normalizedSubject = subject.trim().lowercase()
                .replace(Regex("""^\s*(re|fwd|fw):\s*""", RegexOption.IGNORE_CASE), "")
                .replace(Regex("\\s+"), " ")
            val participantsHash = participantEmails.sorted().joinToString(",").hashCode()
            return "${accountId}_${normalizedSubject.hashCode()}_$participantsHash".replace("-", "m")
        }
    }
}