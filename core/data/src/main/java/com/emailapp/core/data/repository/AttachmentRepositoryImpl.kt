package com.emailapp.core.data.repository

import com.emailapp.core.data.db.AppDatabase
import com.emailapp.core.data.db.dao.AttachmentDao
import com.emailapp.core.domain.model.Attachment
import com.emailapp.core.domain.repository.AttachmentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AttachmentRepositoryImpl @Inject constructor(
    private val database: AppDatabase
) : AttachmentRepository {

    private val attachmentDao: AttachmentDao = database.attachmentDao()

    override suspend fun getAttachment(id: String): Attachment? = attachmentDao.getAttachment(id)

    override suspend fun getAttachmentsByMessage(messageId: String): List<Attachment> = attachmentDao.getAttachmentsByMessage(messageId)

    override val attachmentsByMessageFlow: (String) -> Flow<List<Attachment>> = { messageId ->
        attachmentDao.getAttachmentsByMessageFlow(messageId)
    }

    override suspend fun getAttachmentsByAccount(
        accountId: String,
        category: Attachment.MimeCategory? = null,
        limit: Int = 50,
        offset: Int = 0
    ): List<Attachment> = if (category != null) {
        attachmentDao.getAttachmentsByAccountAndCategory(accountId, category.name, limit, offset)
    } else {
        attachmentDao.getAttachmentsByAccount(accountId, limit, offset)
    }

    override val attachmentsByAccountFlow: (String, Attachment.MimeCategory?) -> Flow<List<Attachment>> = { accountId, category ->
        if (category != null) {
            attachmentDao.getAttachmentsByAccountAndCategoryFlow(accountId, category.name, 50)
        } else {
            attachmentDao.getAttachmentsByAccountFlow(accountId, 50)
        }
    }

    override suspend fun insertAttachment(attachment: Attachment) = attachmentDao.insertAttachment(attachment)

    override suspend fun insertAttachments(attachments: List<Attachment>) = attachmentDao.insertAttachments(attachments)

    override suspend fun updateAttachment(attachment: Attachment) = attachmentDao.updateAttachment(attachment)

    override suspend fun updateAttachments(attachments: List<Attachment>) = attachmentDao.updateAttachments(attachments)

    override suspend fun deleteAttachment(id: String) = attachmentDao.deleteAttachmentById(id)

    override suspend fun updateDownloadStatus(id: String, status: Attachment.DownloadStatus, localPath: String? = null) =
        attachmentDao.updateDownloadStatus(id, status.name, localPath, Instant.now().epochMilliseconds)

    override suspend fun getPendingDownloads(): List<Attachment> = attachmentDao.getPendingDownloads()
}