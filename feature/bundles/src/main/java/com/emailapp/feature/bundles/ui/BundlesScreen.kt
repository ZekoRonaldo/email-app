package com.emailapp.feature.bundles.ui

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
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.LocalOffer
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.emailapp.core.designsystem.component.EmailCard
import com.emailapp.core.designsystem.component.EmailChip
import com.emailapp.core.designsystem.component.EmailEmptyState
import com.emailapp.core.designsystem.theme.Theme
import com.emailapp.feature.bundles.ui.state.BundlesState
import com.emailapp.feature.bundles.ui.state.BundlesUiState
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BundlesScreen(
    viewModel: BundlesViewModel = androidx.lifecycle.viewmodel.compose.viewModel(),
    onBackClick: () -> Unit,
    onBundleClick: (String) -> Unit // bundleId
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            BundlesTopAppBar(onBackClick = onBackClick)
        },
        content = { innerPadding ->
            Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                BundlesContent(
                    uiState = uiState,
                    onBundleClick = onBundleClick
                )
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BundlesTopAppBar(onBackClick: () -> Unit) {
    androidx.compose.material3.TopAppBar(
        modifier = Modifier.fillMaxWidth(),
        title = {
            Text(
                text = "Bundles",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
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
fun BundlesContent(
    uiState: BundlesState,
    onBundleClick: (String) -> Unit
) {
    when (uiState) {
        is BundlesState.Loading -> {
            com.emailapp.core.designsystem.component.EmailLoadingState(message = uiState.message)
        }
        is BundlesState.Error -> {
            com.emailapp.core.designsystem.component.EmailErrorState(
                title = "Unable to load bundles",
                message = uiState.message,
                retryAction = { /* viewModel.loadBundles() */ }
            )
        }
        is BundlesState.Content -> {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp, 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // System bundles
                uiState.systemBundles.forEach { bundle ->
                    item {
                        BundleCard(
                            bundle = bundle,
                            onClick = { onBundleClick(bundle.id) }
                        )
                    }
                }

                // Custom bundles
                if (uiState.customBundles.isNotEmpty()) {
                    item {
                        androidx.compose.foundation.layout.Spacer(Modifier.height(8.dp))
                    }
                    item {
                        Text(
                            text = "Custom Bundles",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    uiState.customBundles.forEach { bundle ->
                        item {
                            BundleCard(
                                bundle = bundle,
                                onClick = { onBundleClick(bundle.id) }
                            )
                        }
                    }
                }

                // Create new bundle
                item {
                    CreateBundleCard(onClick = { /* Navigate to create bundle */ })
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BundleCard(
    bundle: BundleUi,
    onClick: () -> Unit
) {
    val icon = when (bundle.id) {
        "bundle_primary" -> Icons.Filled.Mail
        "bundle_promotions" -> Icons.Filled.LocalOffer
        "bundle_social" -> Icons.Filled.Share
        "bundle_updates" -> Icons.Filled.SystemUpdate
        "bundle_newsletters" -> Icons.Filled.Newspaper
        "bundle_travel" -> Icons.Filled.Flight
        "bundle_finance" -> Icons.Filled.AccountBalance
        else -> Icons.Filled.Category
    }

    val color = com.emailapp.core.designsystem.theme.BundleColor(bundle.id)

    EmailCard(
        variant = com.emailapp.core.designsystem.component.CardVariant.ELEVATED,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon with background
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(color.copy(alpha = 0.15f))
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material.Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = bundle.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = bundle.description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Count badges
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (bundle.unreadCount > 0) {
                    com.emailapp.core.designsystem.component.UnreadCountChip(
                        count = bundle.unreadCount
                    )
                }
                Text(
                    text = "${bundle.messageCount}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                androidx.compose.material.Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateBundleCard(onClick: () -> Unit) {
    EmailCard(
        variant = com.emailapp.core.designsystem.component.CardVariant.OUTLINED,
        onClick = onClick
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                androidx.compose.material.Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Create custom bundle",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Group emails by sender, subject, or custom rules",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ===== Data Classes =====

data class BundleUi(
    val id: String,
    val displayName: String,
    val description: String,
    val iconRes: String,
    val color: Int,
    val type: BundleType,
    val isSystem: Boolean,
    val messageCount: Int,
    val unreadCount: Int
) {
    enum class BundleType {
        SYSTEM, CUSTOM
    }
}

sealed interface BundlesState {
    data class Loading(val message: String = "Loading bundles...") : BundlesState
    data class Content(
        val systemBundles: List<BundleUi> = emptyList(),
        val customBundles: List<BundleUi> = emptyList()
    ) : BundlesState
    data class Error(val message: String) : BundlesState
}

class BundlesUiState {
    private val _state = kotlinx.coroutines.flow.MutableStateFlow<BundlesState>(BundlesState.Loading())
    val stateFlow = _state.asStateFlow()

    val state: BundlesState
        get() = _state.value

    fun updateState(newState: BundlesState) {
        _state.value = newState
    }
}