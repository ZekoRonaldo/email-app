package com.emailapp.core.domain.repository

import com.emailapp.core.domain.model.Thread
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Instant

interface ThreadRepository {
    // Query by ID
    suspend fun getThread(id: String): Thread?
    suspend fun getThreads(ids: List<String>): List<Thread>

    // Query by folder/account (for inbox list)
    suspend fun getThreadsByFolder(
        folderId: String,
        limit: Int = 50,
        offset: Int = 0,
        sortBy: ThreadSort = ThreadSort.LAST_MESSAGE_AT_DESC
    ): List<Thread>
    val threadsByFolderFlow: (String, ThreadSort) -> Flow<List<Thread>>

    // Unified inbox (all accounts, specific folder types)
    suspend fun getUnifiedInboxThreads(
        accountIds: List<String> = emptyList(), // empty = all enabled
        folderTypes: List<FolderType> = listOf(FolderType.INBOX),
        limit: Int = 50,
        offset: Int = 0
    ): List<Thread>
    val unifiedInboxFlow: (List<String>, List<FolderType>, ThreadSort) -> Flow<List<Thread>>

    // Query by account
    suspend fun getThreadsByAccount(
        accountId: String,
        limit: Int = 50,
        offset: Int = 0
    ): List<Thread>

    // Counts
    suspend fun getThreadCount(folderId: String): Int
    suspend fun getUnreadThreadCount(folderId: String? = null, accountId: String? = null): Int

    // Mutate
    suspend fun insertThread(thread: Thread)
    suspend fun insertThreads(threads: List<Thread>)
    suspend fun updateThread(thread: Thread)
    suspend fun updateThreads(threads: List<Thread>)
    suspend fun deleteThread(id: String)
    suspend fun deleteThreads(ids: List<String>)

    // Status updates (derived from messages)
    suspend fun refreshThreadFromMessages(threadId: String)
    suspend fun refreshAllThreadCounts()

    enum class ThreadSort {
        LAST_MESSAGE_AT_DESC, LAST_MESSAGE_AT_ASC,
        SUBJECT_ASC, SUBJECT_DESC,
        UNREAD_COUNT_DESC, MESSAGE_COUNT_DESC
    }

    // Re-export FolderType for convenience
    typealias FolderType = com.emailapp.core.domain.model.Folder.FolderType
}