package com.emailapp.core.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.emailapp.core.domain.model.Thread
import kotlinx.coroutines.flow.Flow

@Dao
interface ThreadDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThread(thread: Thread)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertThreads(threads: List<Thread>)

    @Update
    suspend fun updateThread(thread: Thread)

    @Update
    suspend fun updateThreads(threads: List<Thread>)

    @Delete
    suspend fun deleteThread(thread: Thread)

    @Query("DELETE FROM threads WHERE id = :id")
    suspend fun deleteThreadById(id: String)

    @Query("DELETE FROM threads WHERE id IN (:ids)")
    suspend fun deleteThreadsByIds(ids: List<String>)

    @Query("SELECT * FROM threads WHERE id = :id")
    suspend fun getThread(id: String): Thread?

    @Query("SELECT * FROM threads WHERE id IN (:ids)")
    suspend fun getThreadsByIds(ids: List<String>): List<Thread>

    // Folder queries with pagination and sorting
    @Query("SELECT * FROM threads WHERE folderId = :folderId ORDER BY lastMessageAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getThreadsByFolderDesc(
        folderId: String,
        limit: Int,
        offset: Int
    ): List<Thread>

    @Query("SELECT * FROM threads WHERE folderId = :folderId ORDER BY lastMessageAt ASC LIMIT :limit OFFSET :offset")
    suspend fun getThreadsByFolderAsc(
        folderId: String,
        limit: Int,
        offset: Int
    ): List<Thread>

    @Query("SELECT * FROM threads WHERE folderId = :folderId ORDER BY subject ASC LIMIT :limit OFFSET :offset")
    suspend fun getThreadsByFolderSubjectAsc(
        folderId: String,
        limit: Int,
        offset: Int
    ): List<Thread>

    @Query("SELECT * FROM threads WHERE folderId = :folderId ORDER BY unreadCount DESC LIMIT :limit OFFSET :offset")
    suspend fun getThreadsByFolderUnreadDesc(
        folderId: String,
        limit: Int,
        offset: Int
    ): List<Thread>

    @Query("SELECT * FROM threads WHERE folderId = :folderId ORDER BY messageCount DESC LIMIT :limit OFFSET :offset")
    suspend fun getThreadsByFolderMessageCountDesc(
        folderId: String,
        limit: Int,
        offset: Int
    ): List<Thread>

    // Flow versions
    @Query("SELECT * FROM threads WHERE folderId = :folderId ORDER BY lastMessageAt DESC LIMIT :limit")
    fun getThreadsByFolderFlow(folderId: String, limit: Int): Flow<List<Thread>>

    // Unified inbox queries (multiple folder types across accounts)
    @Query("SELECT * FROM threads WHERE folderId IN (:folderIds) ORDER BY lastMessageAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getThreadsByFolderIds(
        folderIds: List<String>,
        limit: Int,
        offset: Int
    ): List<Thread>

    @Query("SELECT * FROM threads WHERE folderId IN (:folderIds) ORDER BY lastMessageAt DESC LIMIT :limit")
    fun getThreadsByFolderIdsFlow(folderIds: List<String>, limit: Int): Flow<List<Thread>>

    // Account queries
    @Query("SELECT * FROM threads WHERE accountId = :accountId ORDER BY lastMessageAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getThreadsByAccount(
        accountId: String,
        limit: Int,
        offset: Int
    ): List<Thread>

    // Counts
    @Query("SELECT COUNT(*) FROM threads WHERE folderId = :folderId")
    suspend fun getThreadCount(folderId: String): Int

    @Query("SELECT COUNT(*) FROM threads WHERE folderId = :folderId AND hasUnread = 1")
    suspend fun getUnreadThreadCount(folderId: String): Int

    @Query("SELECT COUNT(*) FROM threads WHERE accountId = :accountId AND hasUnread = 1")
    suspend fun getUnreadThreadCountByAccount(accountId: String): Int

    // Status updates
    @Query("UPDATE threads SET syncStatus = :status, updatedAt = :updatedAt WHERE id IN (:ids)")
    suspend fun updateSyncStatus(ids: List<String>, status: String, updatedAt: Long)

    @Query("UPDATE threads SET hasUnread = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setHasUnread(id: String, updatedAt: Long)

    @Query("UPDATE threads SET hasUnread = 0, updatedAt = :updatedAt WHERE id = :id")
    suspend fun clearHasUnread(id: String, updatedAt: Long)

    @Query("UPDATE threads SET isFlagged = 1, updatedAt = :updatedAt WHERE id = :id")
    suspend fun flagThread(id: String, updatedAt: Long)

    @Query("UPDATE threads SET isFlagged = 0, updatedAt = :updatedAt WHERE id = :id")
    suspend fun unflagThread(id: String, updatedAt: Long)

    @Query("UPDATE threads SET folderId = :folderId, updatedAt = :updatedAt WHERE id = :id")
    suspend fun moveThread(id: String, folderId: String, updatedAt: Long)

    // Refresh from messages (recalculate counts)
    @Query("""
        UPDATE threads SET
            messageCount = (SELECT COUNT(*) FROM messages WHERE threadId = threads.id),
            unreadCount = (SELECT COUNT(*) FROM messages WHERE threadId = threads.id AND isRead = 0),
            hasUnread = CASE WHEN (SELECT COUNT(*) FROM messages WHERE threadId = threads.id AND isRead = 0) > 0 THEN 1 ELSE 0 END,
            lastMessageAt = (SELECT MAX(receivedAt) FROM messages WHERE threadId = threads.id),
            lastMessageSnippet = (SELECT snippet FROM messages WHERE threadId = threads.id ORDER BY receivedAt DESC LIMIT 1),
            lastMessageSender = (SELECT sender FROM messages WHERE threadId = threads.id ORDER BY receivedAt DESC LIMIT 1),
            hasAttachments = CASE WHEN (SELECT COUNT(*) FROM messages WHERE threadId = threads.id AND hasAttachments = 1) > 0 THEN 1 ELSE 0 END,
            isFlagged = CASE WHEN (SELECT COUNT(*) FROM messages WHERE threadId = threads.id AND isFlagged = 1) > 0 THEN 1 ELSE 0 END,
            labels = (SELECT labels FROM messages WHERE threadId = threads.id ORDER BY receivedAt DESC LIMIT 1),
            updatedAt = :updatedAt
        WHERE id = :threadId
    """)
    suspend fun refreshThreadFromMessages(threadId: String, updatedAt: Long)

    @Query("""
        UPDATE threads SET
            messageCount = (SELECT COUNT(*) FROM messages WHERE threadId = threads.id),
            unreadCount = (SELECT COUNT(*) FROM messages WHERE threadId = threads.id AND isRead = 0),
            hasUnread = CASE WHEN (SELECT COUNT(*) FROM messages WHERE threadId = threads.id AND isRead = 0) > 0 THEN 1 ELSE 0 END,
            lastMessageAt = (SELECT MAX(receivedAt) FROM messages WHERE threadId = threads.id),
            lastMessageSnippet = (SELECT snippet FROM messages WHERE threadId = threads.id ORDER BY receivedAt DESC LIMIT 1),
            lastMessageSender = (SELECT sender FROM messages WHERE threadId = threads.id ORDER BY receivedAt DESC LIMIT 1),
            hasAttachments = CASE WHEN (SELECT COUNT(*) FROM messages WHERE threadId = threads.id AND hasAttachments = 1) > 0 THEN 1 ELSE 0 END,
            isFlagged = CASE WHEN (SELECT COUNT(*) FROM messages WHERE threadId = threads.id AND isFlagged = 1) > 0 THEN 1 ELSE 0 END,
            labels = (SELECT labels FROM messages WHERE threadId = threads.id ORDER BY receivedAt DESC LIMIT 1),
            updatedAt = :updatedAt
    """)
    suspend fun refreshAllThreadCounts(updatedAt: Long)
}