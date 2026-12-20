package com.emailapp.feature.search.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Attachment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.emailapp.core.designsystem.component.EmailButton
import com.emailapp.core.designsystem.component.EmailCard
import com.emailapp.core.designsystem.component.EmailChip
import com.emailapp.core.designsystem.component.EmailEmptyState
import com.emailapp.core.designsystem.component.EmailLoadingState
import com.emailapp.core.designsystem.component.EmailSearchField
import com.emailapp.core.designsystem.theme.Theme
import com.emailapp.core.domain.model.Message
import com.emailapp.feature.search.ui.state.SearchState
import com.emailapp.feature.search.ui.state.SearchUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchScreen(
    viewModel: SearchViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onBackClick: () -> Unit,
    onResultClick: (Message) -> Unit,
    onFilterClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val query = remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }

    Scaffold(
        topBar = {
            SearchTopAppBar(
                uiState = uiState,
                query = query.value,
                onQueryChange = { query.value = it },
                onBackClick = onBackClick,
                onSearchClick = { viewModel.search(query.value) },
                onFilterClick = onFilterClick,
                focusRequester = focusRequester
            )
        },
        content = { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                when (uiState) {
                    is SearchState.Idle -> {
                        SearchIdleContent(
                            recentSearches = uiState.recentSearches,
                            onRecentSearchClick = { q ->
                                query.value = q
                                viewModel.search(q)
                            },
                            onClearHistory = { viewModel.clearHistory() }
                        )
                    }
                    is SearchState.Loading -> {
                        EmailLoadingState(message = uiState.message)
                    }
                    is SearchState.Results -> {
                        SearchResultsContent(
                            uiState = uiState,
                            onResultClick = onResultClick
                        )
                    }
                    is SearchState.Error -> {
                        com.emailapp.core.designsystem.component.EmailErrorState(
                            title = "Search failed",
                            message = uiState.message,
                            retryAction = { viewModel.search(query.value) }
                        )
                    }
                }
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchTopAppBar(
    uiState: SearchState,
    query: String,
    onQueryChange: (String) -> Unit,
    onBackClick: () -> Unit,
    onSearchClick: () -> Unit,
    onFilterClick: () -> Unit,
    focusRequester: FocusRequester
) {
    TopAppBar(
        modifier = Modifier.fillMaxWidth(),
        title = {
            EmailSearchField(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .focusRequester(focusRequester),
                value = query,
                onValueChange = onQueryChange,
                placeholder = "Search emails...",
                onSearchClick = onSearchClick,
                onFilterClick = onFilterClick,
                isExpanded = true
            )
        },
        navigationIcon = {
            androidx.compose.material.IconButton(
                onClick = onBackClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                androidx.compose.material.Icon(
                    imageVector = Icons.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface
        )
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchIdleContent(
    recentSearches: List<String>,
    onRecentSearchClick: (String) -> Unit,
    onClearHistory: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(24.dp)
    ) {
        // Search suggestions
        androidx.compose.material.Icon(
            imageVector = Icons.Filled.Search,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .size(64.dp)
                .wrapContentSize(Alignment.Center)
        )

        Text(
            text = "Search your emails",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center
        )

        Text(
            text = "Try searching for sender, subject, keywords, or use filters like \"from:john\" or \"has:attachment\"",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        // Quick filters
        SearchQuickFilters()

        // Recent searches
        if (recentSearches.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Recent searches",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    EmailButton(
                        onClick = onClearHistory,
                        label = "Clear",
                        variant = com.emailapp.core.designsystem.component.ButtonVariant.TEXT
                    )
                }

                androidx.compose.foundation.layout.FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    recentSearches.forEach { search ->
                        EmailChip(
                            label = search,
                            variant = com.emailapp.core.designsystem.component.ChipVariant.INPUT,
                            onClick = { onRecentSearchClick(search) },
                            trailingIcon = Icons.Filled.History
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchQuickFilters() {
    val filters = listOf(
        SearchFilter("from:", "Sender", Icons.Filled.Person, "Emails from a specific person"),
        SearchFilter("to:", "Recipient", Icons.Filled.PersonAdd, "Emails sent to someone"),
        SearchFilter("subject:", "Subject", Icons.Filled.Subject, "Words in subject line"),
        SearchFilter("has:attachment", "Attachments", Icons.Filled.Attachment, "Emails with attachments"),
        SearchFilter("is:unread", "Unread", Icons.Filled.MarkEmailUnread, "Unread emails only"),
        SearchFilter("is:flagged", "Flagged", Icons.Filled.Flag, "Flagged emails only"),
        SearchFilter("before:", "Before date", Icons.Filled.CalendarMonth, "Emails before a date"),
        SearchFilter("after:", "After date", Icons.Filled.CalendarMonth, "Emails after a date"),
        SearchFilter("label:", "Label", Icons.Filled.Label, "Emails with a label"),
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Quick filters",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface
        )

        androidx.compose.foundation.layout.FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            filters.forEach { filter ->
                EmailChip(
                    label = filter.label,
                    variant = com.emailapp.core.designsystem.component.ChipVariant.ASSIST,
                    leadingIcon = filter.icon,
                    onClick = { /* Insert filter into search field */ }
                )
            }
        }
    }
}

data class SearchFilter(
    val query: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val description: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultsContent(
    uiState: SearchState.Results,
    onResultClick: (Message) -> Unit
) {
    val results = uiState.results
    val query = uiState.query
    val totalEstimate = uiState.totalEstimate

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Results header
        if (totalEstimate > 0) {
            EmailCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                variant = com.emailapp.core.designsystem.component.CardVariant.FILLED
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material.Icon(
                        imageVector = Icons.Filled.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "\"$query\"",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${if (totalEstimate > results.size) "Showing ${results.size} of ~$totalEstimate" else "~$totalEstimate results"} • ${uiState.tookMs}ms",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (totalEstimate > results.size) {
                        EmailButton(
                            onClick = { /* Load more / search server */ },
                            label = "Search server",
                            variant = com.emailapp.core.designsystem.component.ButtonVariant.TEXT
                        )
                    }
                }
            }
        }

        // Results list
        if (results.isEmpty()) {
            EmailEmptyState(
                icon = Icons.Filled.SearchOff,
                title = "No results",
                message = "Try different keywords or search the server"
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(results) { message ->
                    SearchResultItem(
                        message = message,
                        onClick = { onResultClick(message) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchResultItem(
    message: Message,
    onClick: () -> Unit
) {
    EmailCard(
        variant = com.emailapp.core.designsystem.component.CardVariant.ELEVATED,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = message.sender.name ?: message.sender.email,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = if (!message.isRead) FontWeight(600) else FontWeight(400)
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
                    )
                    Text(
                        text = message.subject,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (!message.isRead) FontWeight(600) else FontWeight(400)
                        ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = formatTime(message.receivedAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = message.snippet,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = androidx.compose.ui.text.overflow.TextOverflow.Ellipsis
            )

            // Labels/folder
            if (message.labels.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    message.labels.forEach { label ->
                        EmailChip(
                            label = label,
                            variant = com.emailapp.core.designsystem.component.ChipVariant.ASSIST,
                            colors = com.emailapp.core.designsystem.component.EmailChipColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                unselectedContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
                                contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                borderColor = MaterialTheme.colorScheme.tertiary
                            )
                        )
                    }
                }
            }
        }
    }
}

fun formatTime(instant: kotlinx.datetime.Instant): String {
    val now = kotlinx.datetime.Instant.now()
    val diff = now.epochMilliseconds - instant.epochMilliseconds
    val minutes = diff / (1000 * 60)
    val hours = minutes / 60
    val days = hours / 24

    return when {
        minutes < 1 -> "Just now"
        minutes < 60 -> "${minutes}m"
        hours < 24 -> "${hours}h"
        days < 7 -> "${days}d"
        else -> {
            val formatter = java.time.format.DateTimeFormatter.ofPattern("MMM d")
            try {
                java.time.LocalDate.parse(instant.toString().substring(0, 10)).format(formatter)
            } catch (e: Exception) {
                instant.toString().substring(0, 10)
            }
        }
    }
}