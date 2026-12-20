package com.emailapp.feature.bundles.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.emailapp.core.domain.usecase.BundleUseCases
import com.emailapp.feature.bundles.ui.BundlesState
import com.emailapp.feature.bundles.ui.BundlesUiState
import kotlinx.coroutines.launch
import javax.inject.Inject
import dagger.hilt.android.lifecycle.HiltViewModel

@HiltViewModel
class BundlesViewModel @Inject constructor(
    private val bundleUseCases: BundleUseCases
) : ViewModel() {

    private val _uiState = BundlesUiState()
    val uiState = _uiState.stateFlow

    init {
        loadBundles()
    }

    private fun loadBundles() {
        viewModelScope.launch {
            _uiState.updateState(BundlesState.Loading())

            val result = bundleUseCases.getBundles(emptyList()) // All accounts

            result.onSuccess { bundles ->
                val systemBundles = bundles.filter { it.isSystem }.map { mapToUiBundle(it) }
                val customBundles = bundles.filter { !it.isSystem }.map { mapToUiBundle(it) }

                _uiState.updateState(BundlesState.Content(
                    systemBundles = systemBundles,
                    customBundles = customBundles
                ))
            }.onFailure { error ->
                _uiState.updateState(BundlesState.Error(error.message))
            }
        }
    }

    private fun mapToUiBundle(bundle: com.emailapp.core.domain.usecase.Bundle): BundleUi {
        return BundleUi(
            id = bundle.id,
            displayName = bundle.displayName,
            description = bundle.description,
            iconRes = bundle.iconRes,
            color = bundle.color,
            type = if (bundle.isSystem) BundleUi.BundleType.SYSTEM else BundleUi.BundleType.CUSTOM,
            messageCount = bundle.messageCount,
            unreadCount = bundle.unreadCount
        )
    }
}