package com.emailapp.feature.search

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import com.emailapp.core.domain.model.EmailAddress
import com.emailapp.core.domain.model.Message
import com.emailapp.core.domain.usecase.SearchUseCases
import com.emailapp.feature.search.ui.SearchViewModel
import com.emailapp.feature.search.ui.state.SearchState
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.Instant
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.Mockito.*

class SearchViewModelTest {

    @get:Rule
    val instantExecutorRule = InstantTaskExecutorRule()

    private lateinit var searchUseCases: SearchUseCases
    private lateinit var viewModel: SearchViewModel

    @Before
    fun setup() {
        searchUseCases = mock(SearchUseCases::class.java)
        viewModel = SearchViewModel(searchUseCases)
    }

    @Test
    fun testEmptyQueryShowsIdle() = runBlocking {
        when(searchUseCases.recentSearchesFlow).thenReturn(
            kotlinx.coroutines.flow.flowOf(emptyList())
        )

        viewModel.search("")

        val state = viewModel.uiState.first()
        assertTrue(state is SearchState.Idle)
    }

    @Test
    fun testSearchShowsLoadingThenResults() = runBlocking {
        val mockMessages = listOf(
            Message(
                id = "msg_1",
                threadId = "thread_1",
                accountId = "account_1",
                folderId = "inbox",
                messageId = "<msg1@example.com>",
                inReplyTo = null,
                references = emptyList(),
                sender = EmailAddress("Sender", "sender@example.com"),
                to = listOf(EmailAddress("Recipient", "recipient@example.com")),
                cc = emptyList(),
                bcc = emptyList(),
                subject = "Test Subject",
                snippet = "Test snippet",
                bodyText = "Test body",
                bodyHtml = null,
                receivedAt = Instant.now(),
                sentAt = null,
                isRead = false,
                isFlagged = false,
                isDraft = false,
                isSent = false,
                hasAttachments = false,
                labels = emptyList(),
                size = 1024,
                headers = emptyMap(),
                syncStatus = Message.SyncStatus.SYNCED,
                localModifiedAt = Instant.now(),
                serverModifiedAt = Instant.now(),
                createdAt = Instant.now(),
                updatedAt = Instant.now()
            )
        )

        val searchResult = com.emailapp.core.domain.usecase.SearchUseCases.SearchResult(
            query = "test",
            messages = mockMessages,
            totalEstimate = 1,
            tookMs = 50,
            suggestions = listOf("test", "testing")
        )

        when(searchUseCases.search(
            query = "test",
            accountId = null,
            folderId = null,
            limit = 50,
            offset = 0
        )).thenReturn(
            com.emailapp.core.domain.usecase.AccountUseCases.Result.success(searchResult)
        )

        when(searchUseCases.recentSearchesFlow).thenReturn(
            kotlinx.coroutines.flow.flowOf(emptyList())
        )

        doNothing().when(searchUseCases).addRecentSearch("test")

        viewModel.search("test")

        val states = viewModel.uiState.take(3).toList()

        // First state should be loading
        assertTrue(states[0] is SearchState.Loading)

        // Second state should be results
        assertTrue(states[1] is SearchState.Results)
        val resultsState = states[1] as SearchState.Results
        assertEquals("test", resultsState.query)
        assertEquals(1, resultsState.results.size)
        assertEquals(1, resultsState.totalEstimate)
    }
}