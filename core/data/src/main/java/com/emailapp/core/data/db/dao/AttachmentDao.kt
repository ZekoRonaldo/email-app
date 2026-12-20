package com.emailapp.core.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.emailapp.core.domain.model.Attachment
import kotlinx.coroutines.flow.Flow

@Dao
interface AttachmentDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttachment(attachment: Attachment)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttachments(attachments: List<Attachment>)

    @Update
    suspend fun updateAttachment(attachment: Attachment)

    @Update
    suspend fun updateAttachments(attachments: List<Attachment>)

    @Delete
    suspend fun deleteAttachment(attachment: Attachment)

    @Query("DELETE FROM attachments WHERE id = :id")
    suspend fun deleteAttachmentById(id: String)

    @Query("SELECT * FROM attachments WHERE id = :id")
    suspend fun getAttachment(id: String): Attachment?

    @Query("SELECT * FROM attachments WHERE messageId = :messageId")
    fun getAttachmentsByMessageFlow(messageId: String): Flow<List<Attachment>>

    @Query("SELECT * FROM attachments WHERE messageId = :messageId")
    suspend fun getAttachmentsByMessage(messageId: String): List<Attachment>

    @Query("SELECT * FROM attachments WHERE accountId = :accountId ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getAttachmentsByAccount(
        accountId: String,
        limit: Int,
        offset: Int
    ): List<Attachment>

    @Query("SELECT * FROM attachments WHERE accountId = :accountId AND mimeCategory = :category ORDER BY createdAt DESC LIMIT :limit OFFSET :offset")
    suspend fun getAttachmentsByAccountAndCategory(
        accountId: String,
        category: String,
        limit: Int,
        offset: Int
    ): List<Attachment>

    @Query("SELECT * FROM attachments WHERE accountId = :accountId ORDER BY createdAt DESC LIMIT :limit")
    fun getAttachmentsByAccountFlow(accountId: String, limit: Int): Flow<List<Attachment>>

    @Query("SELECT * FROM attachments WHERE accountId = :accountId AND mimeCategory = :category ORDER BY createdAt DESC LIMIT :limit")
    fun getAttachmentsByAccountAndCategoryFlow(accountId: String, category: String, limit: Int): Flow<List<Attachment>>

    @Query("UPDATE attachments SET downloadStatus = :status, localPath = :path, updatedAt = :updatedAt WHERE id = :id")
    suspend fun updateDownloadStatus(id: String, status: String, path: String?, updatedAt: Long)

    @Query("SELECT * FROM attachments WHERE downloadStatus = 'DOWNLOADING' OR downloadStatus = 'NOT_DOWNLOADED'")
    suspend fun getPendingDownloads(): List<Attachment>

    @Query("SELECT COUNT(*) FROM attachments WHERE messageId = :messageId")
    suspend fun getAttachmentCount(messageId: String): Int
}