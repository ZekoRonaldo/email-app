package com.emailapp.feature.search

import com.emailapp.core.domain.usecase.SearchUseCases
import com.emailapp.feature.search.ui.SearchViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.ActivityRetainedComponent
import javax.inject.Singleton

@Module
@InstallIn(ActivityRetainedComponent::class)
object SearchModule {

    @Provides
    @Singleton
    fun provideSearchViewModel(
        searchUseCases: SearchUseCases
    ): SearchViewModel {
        return SearchViewModel(searchUseCases)
    }
}