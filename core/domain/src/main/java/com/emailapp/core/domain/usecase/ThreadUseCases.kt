package com.emailapp.core.domain.usecase

import com.emailapp.core.domain.model.Folder
import com.emailapp.core.domain.model.Thread
import kotlinx.coroutines.flow.Flow

interface ThreadUseCases {
    // Query
    suspend fun getThread(id: String): Thread?
    suspend fun getThreadsByFolder(
        folderId: String,
        limit: Int,
        offset: Int,
        sortBy: ThreadRepository.ThreadSort
    ): List<Thread>
    val threadsByFolderFlow: (String, ThreadRepository.ThreadSort) -> Flow<List<Thread>>

    suspend fun getUnifiedInboxThreads(
        accountIds: List<String>,
        folderTypes: List<Folder.FolderType>,
        limit: Int,
        offset: Int
    ): List<Thread>
    val unifiedInboxFlow: (List<String>, List<Folder.FolderType>, ThreadRepository.ThreadSort) -> Flow<List<Thread>>

    suspend fun getUnreadThreadCount(folderId: String?, accountId: String?): Int

    // Actions
    suspend fun refreshThread(threadId: String): Result<Thread>
    suspend fun refreshAllThreads(): Result<Unit>

    // Thread-level actions (affect all messages in thread)
    suspend fun markThreadRead(threadId: String): Result<Unit>
    suspend fun markThreadUnread(threadId: String): Result<Unit>
    suspend fun flagThread(threadId: String): Result<Unit>
    suspend fun unflagThread(threadId: String): Result<Unit>
    suspend fun moveThread(threadId: String, folderId: String): Result<Unit>
    suspend fun deleteThread(threadId: String): Result<Unit>
    suspend fun trashThread(threadId: String): Result<Unit>
    suspend fun archiveThread(threadId: String): Result<Unit>
}

typealias ThreadRepository = com.emailapp.core.domain.repository.ThreadRepository
typealias Folder = com.emailapp.core.domain.model.Folder
typealias Result = com.emailapp.core.domain.usecase.AccountUseCases.Result
typealias UseCaseError = com.emailapp.core.domain.usecase.AccountUseCases.UseCaseError