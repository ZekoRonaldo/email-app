package com.emailapp.core.data.repository

import com.emailapp.core.data.db.AppDatabase
import com.emailapp.core.data.db.dao.MessageDao
import com.emailapp.core.domain.model.Message
import com.emailapp.core.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessageRepositoryImpl @Inject constructor(
    private val database: AppDatabase
) : MessageRepository {

    private val messageDao: MessageDao = database.messageDao()

    override suspend fun getMessage(id: String): Message? = messageDao.getMessage(id)

    override suspend fun getMessages(ids: List<String>): List<Message> = messageDao.getMessagesByIds(ids)

    override suspend fun getMessagesByThread(threadId: String): List<Message> = messageDao.getMessagesByThread(threadId)

    override val messagesByThreadFlow: (String) -> Flow<List<Message>> = { threadId ->
        messageDao.getMessagesByThreadFlow(threadId)
    }

    override suspend fun getMessagesByFolder(
        folderId: String,
        limit: Int = 50,
        offset: Int = 0,
        sortBy: MessageSort = MessageSort.RECEIVED_AT_DESC
    ): List<Message> = when (sortBy) {
        MessageSort.RECEIVED_AT_DESC -> messageDao.getMessagesByFolderDesc(folderId, limit, offset)
        MessageSort.RECEIVED_AT_ASC -> messageDao.getMessagesByFolderAsc(folderId, limit, offset)
        MessageSort.SENT_AT_DESC -> messageDao.getMessagesByFolderSentDesc(folderId, limit, offset)
        MessageSort.SUBJECT_ASC -> messageDao.getMessagesByFolderSubjectAsc(folderId, limit, offset)
        MessageSort.SENDER_ASC -> messageDao.getMessagesByFolderSenderAsc(folderId, limit, offset)
        MessageSort.SIZE_DESC -> messageDao.getMessagesByFolderSizeDesc(folderId, limit, offset)
        else -> messageDao.getMessagesByFolderDesc(folderId, limit, offset)
    }

    override val messagesByFolderFlow: (String, MessageSort) -> Flow<List<Message>> = { folderId, sortBy ->
        messageDao.getMessagesByFolderFlow(folderId, limit)
    }

    override suspend fun getMessagesByAccount(
        accountId: String,
        limit: Int = 50,
        offset: Int = 0
    ): List<Message> = messageDao.getMessagesByAccount(accountId, limit, offset)

    override suspend fun searchMessages(
        query: String,
        accountId: String? = null,
        folderId: String? = null,
        limit: Int = 50,
        offset: Int = 0
    ): List<Message> {
        // TODO: Implement FTS5 search
        // For now, return empty list
        return emptyList()
    }

    override suspend fun getUnreadCount(folderId: String? = null, accountId: String? = null): Int {
        return when {
            folderId != null -> messageDao.getUnreadCount(folderId)
            accountId != null -> messageDao.getUnreadCountByAccount(accountId)
            else -> 0
        }
    }

    override suspend fun getFlaggedCount(folderId: String? = null, accountId: String? = null): Int {
        return when {
            folderId != null -> messageDao.getFlaggedCount(folderId)
            accountId != null -> messageDao.getFlaggedCountByAccount(accountId)
            else -> 0
        }
    }

    override suspend fun insertMessage(message: Message) = messageDao.insertMessage(message)

    override suspend fun insertMessages(messages: List<Message>) = messageDao.insertMessages(messages)

    override suspend fun updateMessage(message: Message) = messageDao.updateMessage(message)

    override suspend fun updateMessages(messages: List<Message>) = messageDao.updateMessages(messages)

    override suspend fun deleteMessage(id: String) = messageDao.deleteMessageById(id)

    override suspend fun deleteMessages(ids: List<String>) = messageDao.deleteMessagesByIds(ids)

    override suspend fun markAsRead(ids: List<String>) = messageDao.markAsRead(ids, Instant.now().epochMilliseconds)

    override suspend fun markAsUnread(ids: List<String>) = messageDao.markAsUnread(ids, Instant.now().epochMilliseconds)

    override suspend fun flag(ids: List<String>) = messageDao.flagMessages(ids, Instant.now().epochMilliseconds)

    override suspend fun unflag(ids: List<String>) = messageDao.unflagMessages(ids, Instant.now().epochMilliseconds)

    override suspend fun moveToFolder(ids: List<String>, folderId: String) = messageDao.moveToFolder(ids, folderId, Instant.now().epochMilliseconds)

    override suspend fun addLabels(ids: List<String>, labels: List<String>) {
        val now = Instant.now().epochMilliseconds
        ids.forEach { id ->
            val message = messageDao.getMessage(id)
            message?.let {
                val currentLabels = it.labels.toMutableSet()
                currentLabels.addAll(labels)
                messageDao.updateLabels(id, currentLabels.joinToString(","), now)
            }
        }
    }

    override suspend fun removeLabels(ids: List<String>, labels: List<String>) {
        val now = Instant.now().epochMilliseconds
        ids.forEach { id ->
            val message = messageDao.getMessage(id)
            message?.let {
                val currentLabels = it.labels.toMutableSet()
                currentLabels.removeAll(labels)
                messageDao.updateLabels(id, currentLabels.joinToString(","), now)
            }
        }
    }

    override suspend fun updateSyncStatus(ids: List<String>, status: Message.SyncStatus) =
        messageDao.updateSyncStatus(ids, status.name, Instant.now().epochMilliseconds)

    override suspend fun getPendingSyncMessages(): List<Message> = messageDao.getPendingSyncMessages()

    override suspend fun getDrafts(accountId: String): List<Message> = messageDao.getDrafts(accountId)

    override suspend fun saveDraft(message: Message) = messageDao.insertMessage(message)

    override suspend fun deleteDraft(id: String) = messageDao.deleteMessageById(id)
}