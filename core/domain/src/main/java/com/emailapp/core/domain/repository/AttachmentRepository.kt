package com.emailapp.core.domain.repository

import com.emailapp.core.domain.model.Attachment
import kotlinx.coroutines.flow.Flow

interface AttachmentRepository {
    suspend fun getAttachment(id: String): Attachment?
    suspend fun getAttachmentsByMessage(messageId: String): List<Attachment>
    val attachmentsByMessageFlow: (String) -> Flow<List<Attachment>>

    suspend fun getAttachmentsByAccount(
        accountId: String,
        category: Attachment.MimeCategory? = null,
        limit: Int = 50,
        offset: Int = 0
    ): List<Attachment>
    val attachmentsByAccountFlow: (String, Attachment.MimeCategory?) -> Flow<List<Attachment>>

    suspend fun insertAttachment(attachment: Attachment)
    suspend fun insertAttachments(attachments: List<Attachment>)
    suspend fun updateAttachment(attachment: Attachment)
    suspend fun updateAttachments(attachments: List<Attachment>)
    suspend fun deleteAttachment(id: String)

    suspend fun updateDownloadStatus(id: String, status: Attachment.DownloadStatus, localPath: String? = null)
    suspend fun getPendingDownloads(): List<Attachment>
}