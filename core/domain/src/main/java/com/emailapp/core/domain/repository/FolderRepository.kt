package com.emailapp.core.domain.repository

import com.emailapp.core.domain.model.Folder
import kotlinx.coroutines.flow.Flow

interface FolderRepository {
    suspend fun getFolder(id: String): Folder?
    suspend fun getFolders(accountId: String): List<Folder>
    val foldersByAccountFlow: (String) -> Flow<List<Folder>>

    suspend fun getSystemFolders(accountId: String): List<Folder>
    suspend fun getCustomFolders(accountId: String): List<Folder>
    suspend fun getFolderTree(accountId: String): List<Folder> // With children populated

    suspend fun insertFolder(folder: Folder)
    suspend fun insertFolders(folders: List<Folder>)
    suspend fun updateFolder(folder: Folder)
    suspend fun updateFolders(folders: List<Folder>)
    suspend fun deleteFolder(id: String)

    suspend fun updateCounts(folderId: String, messageCount: Int, unreadCount: Int)
    suspend fun setSyncEnabled(folderId: String, enabled: Boolean)
    suspend fun updateLastSyncedAt(folderId: String, timestamp: kotlinx.datetime.Instant)
}