package com.emailapp.core.domain.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "folders",
    indices = [
        Index("accountId"),
        Index("parentId"),
        Index("type"),
    ],
    foreignKeys = [
        ForeignKey(entity = Account::class, parentColumns = ["id"], childColumns = ["accountId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Folder::class, parentColumns = ["id"], childColumns = ["parentId"], onDelete = ForeignKey.CASCADE),
    ]
)
data class Folder(
    @PrimaryKey val id: String,
    val accountId: String,
    val name: String,
    val displayName: String,
    val type: FolderType,
    val parentId: String?,
    val childIds: List<String>,
    val messageCount: Int,
    val unreadCount: Int,
    val isSelectable: Boolean,
    val isSystem: Boolean,
    val iconRes: String?,
    val color: Int?, // ARGB for custom folder colors
    val syncEnabled: Boolean,
    val lastSyncedAt: Instant?,
    val serverId: String?, // Provider's folder ID
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    enum class FolderType {
        INBOX, SENT, DRAFTS, TRASH, SPAM, ARCHIVE, IMPORTANT, STARRED,
        CUSTOM, LABEL, CATEGORY, SEARCH_FOLDER
    }

    // Standard system folder IDs per provider
    companion object {
        const val INBOX_ID = "inbox"
        const val SENT_ID = "sent"
        const val DRAFTS_ID = "drafts"
        const val TRASH_ID = "trash"
        const val SPAM_ID = "spam"
        const val ARCHIVE_ID = "archive"
        const val ALL_MAIL_ID = "all"

        fun systemFolderId(type: FolderType): String = when (type) {
            FolderType.INBOX -> INBOX_ID
            FolderType.SENT -> SENT_ID
            FolderType.DRAFTS -> DRAFTS_ID
            FolderType.TRASH -> TRASH_ID
            FolderType.SPAM -> SPAM_ID
            FolderType.ARCHIVE -> ARCHIVE_ID
            else -> type.name.lowercase()
        }

        fun createSystemFolders(accountId: String): List<Folder> {
            val now = Instant.now()
            return FolderType.values().filter { it != FolderType.CUSTOM && it != FolderType.LABEL && it != FolderType.CATEGORY && it != FolderType.SEARCH_FOLDER }.map { type ->
                Folder(
                    id = "${accountId}_${systemFolderId(type)}",
                    accountId = accountId,
                    name = type.name.lowercase(),
                    displayName = when (type) {
                        FolderType.INBOX -> "Inbox"
                        FolderType.SENT -> "Sent"
                        FolderType.DRAFTS -> "Drafts"
                        FolderType.TRASH -> "Trash"
                        FolderType.SPAM -> "Spam"
                        FolderType.ARCHIVE -> "Archive"
                        FolderType.IMPORTANT -> "Important"
                        FolderType.STARRED -> "Starred"
                        else -> type.name
                    },
                    type = type,
                    parentId = null,
                    childIds = emptyList(),
                    messageCount = 0,
                    unreadCount = 0,
                    isSelectable = true,
                    isSystem = true,
                    iconRes = when (type) {
                        FolderType.INBOX -> "ic_inbox"
                        FolderType.SENT -> "ic_send"
                        FolderType.DRAFTS -> "ic_draft"
                        FolderType.TRASH -> "ic_delete"
                        FolderType.SPAM -> "ic_spam"
                        FolderType.ARCHIVE -> "ic_archive"
                        FolderType.IMPORTANT -> "ic_important"
                        FolderType.STARRED -> "ic_star"
                        else -> "ic_folder"
                    },
                    color = null,
                    syncEnabled = true,
                    lastSyncedAt = null,
                    serverId = null,
                    createdAt = now,
                    updatedAt = now
                )
            }
        }
    }
}