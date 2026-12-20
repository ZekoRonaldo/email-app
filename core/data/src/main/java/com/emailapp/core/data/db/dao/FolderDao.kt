package com.emailapp.core.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.emailapp.core.domain.model.Folder
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolder(folder: Folder)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFolders(folders: List<Folder>)

    @Update
    suspend fun updateFolder(folder: Folder)

    @Update
    suspend fun updateFolders(folders: List<Folder>)

    @Delete
    suspend fun deleteFolder(folder: Folder)

    @Query("DELETE FROM folders WHERE id = :id")
    suspend fun deleteFolderById(id: String)

    @Query("SELECT * FROM folders WHERE id = :id")
    suspend fun getFolder(id: String): Folder?

    @Query("SELECT * FROM folders WHERE accountId = :accountId")
    fun getFoldersByAccountFlow(accountId: String): Flow<List<Folder>>

    @Query("SELECT * FROM folders WHERE accountId = :accountId")
    suspend fun getFoldersByAccount(accountId: String): List<Folder>

    @Query("SELECT * FROM folders WHERE accountId = :accountId AND isSystem = 1")
    suspend fun getSystemFolders(accountId: String): List<Folder>

    @Query("SELECT * FROM folders WHERE accountId = :accountId AND isSystem = 0")
    suspend fun getCustomFolders(accountId: String): List<Folder>

    @Query("SELECT * FROM folders WHERE accountId = :accountId AND parentId IS NULL ORDER BY name")
    suspend fun getRootFolders(accountId: String): List<Folder>

    @Query("SELECT * FROM folders WHERE parentId = :parentId ORDER BY name")
    suspend fun getChildFolders(parentId: String): List<Folder>

    @Query("UPDATE folders SET messageCount = :messageCount, unreadCount = :unreadCount, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateCounts(id: String, messageCount: Int, unreadCount: Int, updatedAt: Long)

    @Query("UPDATE folders SET syncEnabled = :enabled, updatedAt = :updatedAt WHERE id = :id")
    suspend fun setSyncEnabled(id: String, enabled: Boolean, updatedAt: Long)

    @Query("UPDATE folders SET lastSyncedAt = :timestamp, updatedAt = :timestamp WHERE id = :id")
    suspend fun updateLastSyncedAt(id: String, timestamp: Long)

    @Query("SELECT * FROM folders WHERE accountId = :accountId AND type = :type")
    suspend fun getFolderByType(accountId: String, type: String): Folder?

    @Query("SELECT COUNT(*) FROM folders WHERE accountId = :accountId")
    suspend fun getFolderCount(accountId: String): Int
}