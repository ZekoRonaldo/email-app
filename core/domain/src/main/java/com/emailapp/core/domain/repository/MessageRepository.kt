package com.emailapp.core.domain.repository

import com.emailapp.core.domain.model.Message
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Instant

interface MessageRepository {
    // Query by ID
    suspend fun getMessage(id: String): Message?
    suspend fun getMessages(ids: List<String>): List<Message>

    // Query by thread
    suspend fun getMessagesByThread(threadId: String): List<Message>
    val messagesByThreadFlow: (String) -> Flow<List<Message>>

    // Query by folder/account
    suspend fun getMessagesByFolder(
        folderId: String,
        limit: Int = 50,
        offset: Int = 0,
        sortBy: MessageSort = MessageSort.RECEIVED_AT_DESC
    ): List<Message>
    val messagesByFolderFlow: (String, MessageSort) -> Flow<List<Message>>

    // Query by account
    suspend fun getMessagesByAccount(
        accountId: String,
        limit: Int = 50,
        offset: Int = 0
    ): List<Message>

    // Search
    suspend fun searchMessages(
        query: String,
        accountId: String? = null,
        folderId: String? = null,
        limit: Int = 50,
        offset: Int = 0
    ): List<Message>

    // Unread/flagged counts
    suspend fun getUnreadCount(folderId: String? = null, accountId: String? = null): Int
    suspend fun getFlaggedCount(folderId: String? = null, accountId: String? = null): Int

    // Mutate
    suspend fun insertMessage(message: Message)
    suspend fun insertMessages(messages: List<Message>)
    suspend fun updateMessage(message: Message)
    suspend fun updateMessages(messages: List<Message>)
    suspend fun deleteMessage(id: String)
    suspend fun deleteMessages(ids: List<String>)

    // Status updates
    suspend fun markAsRead(ids: List<String>)
    suspend fun markAsUnread(ids: List<String>)
    suspend fun flag(ids: List<String>)
    suspend fun unflag(ids: List<String>)
    suspend fun moveToFolder(ids: List<String>, folderId: String)
    suspend fun addLabels(ids: List<String>, labels: List<String>)
    suspend fun removeLabels(ids: List<String>, labels: List<String>)

    // Sync status
    suspend fun updateSyncStatus(ids: List<String>, status: Message.SyncStatus)
    suspend fun getPendingSyncMessages(): List<Message>

    // Drafts
    suspend fun getDrafts(accountId: String): List<Message>
    suspend fun saveDraft(message: Message)
    suspend fun deleteDraft(id: String)

    enum class MessageSort {
        RECEIVED_AT_DESC, RECEIVED_AT_ASC,
        SENT_AT_DESC, SENT_AT_ASC,
        SUBJECT_ASC, SUBJECT_DESC,
        SENDER_ASC, SENDER_DESC,
        SIZE_DESC, SIZE_ASC
    }
}