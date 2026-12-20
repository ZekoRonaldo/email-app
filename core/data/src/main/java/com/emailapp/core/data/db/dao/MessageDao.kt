package com.emailapp.core.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RawQuery
import androidx.room.Update
import androidx.sqlite.db.SimpleSQLiteQuery
import com.emailapp.core.domain.model.Message
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessages(messages: List<Message>)

    @Update
    suspend fun updateMessage(message: Message)

    @Update
    suspend fun updateMessages(messages: List<Message>)

    @Delete
    suspend fun deleteMessage(message: Message)

    @Query("DELETE FROM messages WHERE id = :id")
    suspend fun deleteMessageById(id: String)

    @Query("DELETE FROM messages WHERE id IN (:ids)")
    suspend fun deleteMessagesByIds(ids: List<String>)

    @Query("SELECT * FROM messages WHERE id = :id")
    suspend fun getMessage(id: String): Message?

    @Query("SELECT * FROM messages WHERE id IN (:ids)")
    suspend fun getMessagesByIds(ids: List<String>): List<Message>

    @Query("SELECT * FROM messages WHERE threadId = :threadId ORDER BY receivedAt ASC")
    fun getMessagesByThreadFlow(threadId: String): Flow<List<Message>>

    @Query("SELECT * FROM messages WHERE threadId = :threadId ORDER BY receivedAt ASC")
    suspend fun getMessagesByThread(threadId: String): List<Message>

    // Folder queries with pagination and sorting
    @Query("SELECT * FROM messages WHERE folderId = :folderId ORDER BY receivedAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getMessagesByFolderDesc(
        folderId: String,
        limit: Int,
        offset: Int
    ): List<Message>

    @Query("SELECT * FROM messages WHERE folderId = :folderId ORDER BY receivedAt ASC LIMIT :limit OFFSET :offset")
    suspend fun getMessagesByFolderAsc(
        folderId: String,
        limit: Int,
        offset: Int
    ): List<Message>

    @Query("SELECT * FROM messages WHERE folderId = :folderId ORDER BY sentAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getMessagesByFolderSentDesc(
        folderId: String,
        limit: Int,
        offset: Int
    ): List<Message>

    @Query("SELECT * FROM messages WHERE folderId = :folderId ORDER BY subject ASC LIMIT :limit OFFSET :offset")
    suspend fun getMessagesByFolderSubjectAsc(
        folderId: String,
        limit: Int,
        offset: Int
    ): List<Message>

    @Query("SELECT * FROM messages WHERE folderId = :folderId ORDER BY sender ASC LIMIT :limit OFFSET :offset")
    suspend fun getMessagesByFolderSenderAsc(
        folderId: String,
        limit: Int,
        offset: Int
    ): List<Message>

    @Query("SELECT * FROM messages WHERE folderId = :folderId ORDER BY size DESC LIMIT :limit OFFSET :offset")
    suspend fun getMessagesByFolderSizeDesc(
        folderId: String,
        limit: Int,
        offset: Int
    ): List<Message>

    // Flow versions for reactive UI
    @Query("SELECT * FROM messages WHERE folderId = :folderId ORDER BY receivedAt DESC LIMIT :limit")
    fun getMessagesByFolderFlow(folderId: String, limit: Int): Flow<List<Message>>

    // Account queries
    @Query("SELECT * FROM messages WHERE accountId = :accountId ORDER BY receivedAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getMessagesByAccount(
        accountId: String,
        limit: Int,
        offset: Int
    ): List<Message>

    // Search (uses FTS5 virtual table - defined separately)
    @RawQuery
    suspend fun searchMessages(query: SimpleSQLiteQuery): List<Message>

    // Status queries
    @Query("SELECT COUNT(*) FROM messages WHERE folderId = :folderId AND isRead = 0")
    suspend fun getUnreadCount(folderId: String): Int

    @Query("SELECT COUNT(*) FROM messages WHERE accountId = :accountId AND isRead = 0")
    suspend fun getUnreadCountByAccount(accountId: String): Int

    @Query("SELECT COUNT(*) FROM messages WHERE folderId = :folderId AND isFlagged = 1")
    suspend fun getFlaggedCount(folderId: String): Int

    @Query("SELECT COUNT(*) FROM messages WHERE accountId = :accountId AND isFlagged = 1")
    suspend fun getFlaggedCountByAccount(accountId: String): Int

    // Batch status updates
    @Query("UPDATE messages SET isRead = 1, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun markAsRead(ids: List<String>, updatedAt: Long)

    @Query("UPDATE messages SET isRead = 0, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun markAsUnread(ids: List<String>, updatedAt: Long)

    @Query("UPDATE messages SET isFlagged = 1, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun flagMessages(ids: List<String>, updatedAt: Long)

    @Query("UPDATE messages SET isFlagged = 0, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun unflagMessages(ids: List<String>, updatedAt: Long)

    @Query("UPDATE messages SET folderId = :folderId, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun moveToFolder(ids: List<String>, folderId: String, updatedAt: Long)

    // Labels (JSON array operations - simplified)
    @Query("SELECT * FROM messages WHERE id IN (:ids)")
    suspend fun getMessagesForLabelUpdate(ids: List<String>): List<Message>

    @Query("UPDATE messages SET labels = :labels, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateLabels(id: String, labels: String, updatedAt: Long)

    // Sync status
    @Query("UPDATE messages SET syncStatus = :status, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun updateSyncStatus(ids: List<String>, status: String, updatedAt: Long)

    @Query("SELECT * FROM messages WHERE syncStatus = 'PENDING' OR syncStatus = 'FAILED'")
    suspend fun getPendingSyncMessages(): List<Message>

    // Drafts
    @Query("SELECT * FROM messages WHERE accountId = :accountId AND isDraft = 1 ORDER BY updatedAt DESC")
    suspend fun getDrafts(accountId: String): List<Message>

    // Count
    @Query("SELECT COUNT(*) FROM messages WHERE folderId = :folderId")
    suspend fun getMessageCount(folderId: String): Int
}