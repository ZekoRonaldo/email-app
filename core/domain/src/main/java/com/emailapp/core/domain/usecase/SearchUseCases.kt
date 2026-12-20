package com.emailapp.core.domain.usecase

import kotlinx.coroutines.flow.Flow

interface SearchUseCases {
    suspend fun search(
        query: String,
        accountId: String?,
        folderId: String?,
        limit: Int,
        offset: Int
    ): Result<SearchResult>

    val recentSearchesFlow: Flow<List<String>>
    suspend fun addRecentSearch(query: String)
    suspend fun clearRecentSearches()

    suspend fun getSuggestedFilters(query: String): List<SearchFilter>
}

data class SearchResult(
    val query: String,
    val messages: List<com.emailapp.core.domain.model.Message>,
    val totalEstimate: Long,
    val tookMs: Long,
    val suggestions: List<String> = emptyList()
)

data class SearchFilter(
    val type: FilterType,
    val label: String,
    val queryFragment: String,
    val description: String
) {
    enum class FilterType {
        FROM, TO, SUBJECT, HAS_ATTACHMENT, BEFORE, AFTER,
        LABEL, FOLDER, IS_READ, IS_UNREAD, IS_FLAGGED,
        LARGER_THAN, SMALLER_THAN
    }
}

typealias Result = com.emailapp.core.domain.usecase.AccountUseCases.Result
typealias UseCaseError = com.emailapp.core.domain.usecase.AccountUseCases.UseCaseError