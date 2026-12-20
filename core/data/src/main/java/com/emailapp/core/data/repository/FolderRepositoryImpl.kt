package com.emailapp.core.data.repository

import com.emailapp.core.data.db.AppDatabase
import com.emailapp.core.data.db.dao.FolderDao
import com.emailapp.core.domain.model.Folder
import com.emailapp.core.domain.repository.FolderRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FolderRepositoryImpl @Inject constructor(
    private val database: AppDatabase
) : FolderRepository {

    private val folderDao: FolderDao = database.folderDao()

    override suspend fun getFolder(id: String): Folder? = folderDao.getFolder(id)

    override suspend fun getFolders(accountId: String): List<Folder> = folderDao.getFoldersByAccount(accountId)

    override val foldersByAccountFlow: (String) -> Flow<List<Folder>> = { accountId ->
        folderDao.getFoldersByAccountFlow(accountId)
    }

    override suspend fun getSystemFolders(accountId: String): List<Folder> = folderDao.getSystemFolders(accountId)

    override suspend fun getCustomFolders(accountId: String): List<Folder> = folderDao.getCustomFolders(accountId)

    override suspend fun getFolderTree(accountId: String): List<Folder> {
        val rootFolders = folderDao.getRootFolders(accountId)
        return rootFolders.map { root ->
            populateChildren(root, accountId)
        }
    }

    private fun populateChildren(folder: Folder, accountId: String): Folder {
        val children = folderDao.getChildFolders(folder.id)
        val childrenWithGrandchildren = children.map { populateChildren(it, accountId) }
        return folder.copy(childIds = childrenWithGrandchildren.map { it.id })
    }

    override suspend fun insertFolder(folder: Folder) = folderDao.insertFolder(folder)

    override suspend fun insertFolders(folders: List<Folder>) = folderDao.insertFolders(folders)

    override suspend fun updateFolder(folder: Folder) = folderDao.updateFolder(folder)

    override suspend fun updateFolders(folders: List<Folder>) = folderDao.updateFolders(folders)

    override suspend fun deleteFolder(id: String) = folderDao.deleteFolderById(id)

    override suspend fun updateCounts(folderId: String, messageCount: Int, unreadCount: Int) =
        folderDao.updateCounts(folderId, messageCount, unreadCount, Instant.now().epochMilliseconds)

    override suspend fun setSyncEnabled(folderId: String, enabled: Boolean) =
        folderDao.setSyncEnabled(folderId, enabled, Instant.now().epochMilliseconds)

    override suspend fun updateLastSyncedAt(folderId: String, timestamp: Instant) =
        folderDao.updateLastSyncedAt(folderId, timestamp.epochMilliseconds)
}