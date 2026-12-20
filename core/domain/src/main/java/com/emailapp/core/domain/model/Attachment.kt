package com.emailapp.core.domain.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
@Entity(
    tableName = "attachments",
    indices = [
        Index("messageId"),
        Index("accountId"),
        Index("mimeType"),
    ],
    foreignKeys = [
        ForeignKey(entity = Message::class, parentColumns = ["id"], childColumns = ["messageId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = Account::class, parentColumns = ["id"], childColumns = ["accountId"], onDelete = ForeignKey.CASCADE),
    ]
)
data class Attachment(
    @PrimaryKey val id: String,
    val messageId: String,
    val accountId: String,
    val filename: String,
    val mimeType: String,
    val size: Long,
    val contentId: String?, // CID for inline images
    val contentLocation: String?, // URL or local path
    val isInline: Boolean,
    val downloadStatus: DownloadStatus,
    val localPath: String?, // Path to downloaded file
    val thumbnailPath: String?, // Path to generated thumbnail
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    enum class DownloadStatus {
        NOT_DOWNLOADED, DOWNLOADING, DOWNLOADED, FAILED
    }

    val mimeCategory: MimeCategory
        get() = when {
            mimeType.startsWith("image/") -> MimeCategory.IMAGE
            mimeType.startsWith("application/pdf") -> MimeCategory.PDF
            mimeType.startsWith("application/") -> MimeCategory.DOCUMENT
            mimeType.startsWith("text/") -> MimeCategory.TEXT
            mimeType.startsWith("video/") -> MimeCategory.VIDEO
            mimeType.startsWith("audio/") -> MimeCategory.AUDIO
            else -> MimeCategory.OTHER
        }

    val isViewableInline: Boolean
        get() = mimeCategory in listOf(MimeCategory.IMAGE, MimeCategory.PDF, MimeCategory.TEXT)

    val formattedSize: String
        get() = when {
            size < 1024 -> "${size} B"
            size < 1024 * 1024 -> "${(size / 1024.0).roundToInt()} KB"
            size < 1024 * 1024 * 1024 -> String.format("%.1f MB", size / (1024.0 * 1024))
            else -> String.format("%.1f GB", size / (1024.0 * 1024 * 1024))
        }

    enum class MimeCategory {
        IMAGE, PDF, DOCUMENT, TEXT, VIDEO, AUDIO, OTHER
    }

    companion object {
        fun create(
            messageId: String,
            accountId: String,
            filename: String,
            mimeType: String,
            size: Long,
            contentId: String? = null,
            contentLocation: String? = null,
            isInline: Boolean = false
        ): Attachment {
            val now = Instant.now()
            val id = "att_${messageId}_${filename.hashCode()}_${now.epochMilliseconds}"
            return Attachment(
                id = id,
                messageId = messageId,
                accountId = accountId,
                filename = filename,
                mimeType = mimeType,
                size = size,
                contentId = contentId,
                contentLocation = contentLocation,
                isInline = isInline,
                downloadStatus = DownloadStatus.NOT_DOWNLOADED,
                localPath = null,
                thumbnailPath = null,
                createdAt = now,
                updatedAt = now
            )
        }
    }
}