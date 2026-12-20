package com.emailapp.core.data.repository

import com.emailapp.core.data.db.AppDatabase
import com.emailapp.core.data.db.dao.ThreadDao
import com.emailapp.core.domain.model.Folder
import com.emailapp.core.domain.model.Thread
import com.emailapp.core.domain.repository.ThreadRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ThreadRepositoryImpl @Inject constructor(
    private val database: AppDatabase
) : ThreadRepository {

    private val threadDao: ThreadDao = database.threadDao()

    override suspend fun getThread(id: String): Thread? = threadDao.getThread(id)

    override suspend fun getThreads(ids: List<String>): List<Thread> = threadDao.getThreadsByIds(ids)

    override suspend fun getThreadsByFolder(
        folderId: String,
        limit: Int = 50,
        offset: Int = 0,
        sortBy: ThreadSort = ThreadSort.LAST_MESSAGE_AT_DESC
    ): List<Thread> = when (sortBy) {
        ThreadSort.LAST_MESSAGE_AT_DESC -> threadDao.getThreadsByFolderDesc(folderId, limit, offset)
        ThreadSort.LAST_MESSAGE_AT_ASC -> threadDao.getThreadsByFolderAsc(folderId, limit, offset)
        ThreadSort.SUBJECT_ASC -> threadDao.getThreadsByFolderSubjectAsc(folderId, limit, offset)
        ThreadSort.UNREAD_COUNT_DESC -> threadDao.getThreadsByFolderUnreadDesc(folderId, limit, offset)
        ThreadSort.MESSAGE_COUNT_DESC -> threadDao.getThreadsByFolderMessageCountDesc(folderId, limit, offset)
        else -> threadDao.getThreadsByFolderDesc(folderId, limit, offset)
    }

    override val threadsByFolderFlow: (String, ThreadSort) -> Flow<List<Thread>> = { folderId, sortBy ->
        threadDao.getThreadsByFolderFlow(folderId, limit)
    }

    override suspend fun getUnifiedInboxThreads(
        accountIds: List<String> = emptyList(),
        folderTypes: List<Folder.FolderType> = listOf(Folder.FolderType.INBOX),
        limit: Int = 50,
        offset: Int = 0
    ): List<Thread> {
        // Get folder IDs for the given accounts and folder types
        // This would need to query FolderDao first
        // For now, return empty list
        return emptyList()
    }

    override val unifiedInboxFlow: (List<String>, List<Folder.FolderType>, ThreadSort) -> Flow<List<Thread>> = { _, _, _ ->
        // TODO: Implement unified inbox flow
        // This requires joining across accounts and folder types
        emptyFlow()
    }

    override suspend fun getThreadsByAccount(
        accountId: String,
        limit: Int = 50,
        offset: Int = 0
    ): List<Thread> = threadDao.getThreadsByAccount(accountId, limit, offset)

    override suspend fun getThreadCount(folderId: String): Int = threadDao.getThreadCount(folderId)

    override suspend fun getUnreadThreadCount(folderId: String? = null, accountId: String? = null): Int {
        return when {
            folderId != null -> threadDao.getUnreadThreadCount(folderId)
            accountId != null -> threadDao.getUnreadThreadCountByAccount(accountId)
            else -> 0
        }
    }

    override suspend fun insertThread(thread: Thread) = threadDao.insertThread(thread)

    override suspend fun insertThreads(threads: List<Thread>) = threadDao.insertThreads(threads)

    override suspend fun updateThread(thread: Thread) = threadDao.updateThread(thread)

    override suspend fun updateThreads(threads: List<Thread>) = threadDao.updateThreads(threads)

    override suspend fun deleteThread(id: String) = threadDao.deleteThreadById(id)

    override suspend fun deleteThreads(ids: List<String>) = threadDao.deleteThreadsByIds(ids)

    override suspend fun refreshThreadFromMessages(threadId: String) =
        threadDao.refreshThreadFromMessages(threadId, Instant.now().epochMilliseconds)

    override suspend fun refreshAllThreadCounts() =
        threadDao.refreshAllThreadCounts(Instant.now().epochMilliseconds)

    // Helper for empty flow
    private fun <T> emptyFlow(): Flow<T> = kotlinx.coroutines.flow.flowOf()
}