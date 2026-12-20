package com.emailapp.core.data.db.dao

import androidx.room.Dao
import androidx.room.RawQuery
import androidx.sqlite.db.SimpleSQLiteQuery

@Dao
interface SearchDao {
    // FTS5 virtual table for full-text search
    // This will be created via a migration or in the database callback

    @RawQuery
    suspend fun searchMessages(query: SimpleSQLiteQuery): List<SearchResult>

    @RawQuery
    suspend fun searchMessagesWithRank(query: SimpleSQLiteQuery): List<SearchResultWithRank>

    @RawQuery
    suspend fun getSearchSuggestions(query: SimpleSQLiteQuery): List<String>
}

data class SearchResult(
    val messageId: String,
    val threadId: String,
    val accountId: String,
    val folderId: String,
    val sender: String,
    val subject: String,
    val snippet: String,
    val receivedAt: Long
)

data class SearchResultWithRank(
    val messageId: String,
    val threadId: String,
    val accountId: String,
    val folderId: String,
    val sender: String,
    val subject: String,
    val snippet: String,
    val receivedAt: Long,
    val rank: Double
)