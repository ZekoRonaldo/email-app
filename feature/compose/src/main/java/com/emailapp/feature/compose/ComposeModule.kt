package com.emailapp.feature.compose

import com.emailapp.core.domain.usecase.AccountUseCases
import com.emailapp.core.domain.usecase.MessageUseCases
import com.emailapp.feature.compose.ui.ComposeViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.ActivityRetainedComponent
import javax.inject.Singleton

@Module
@InstallIn(ActivityRetainedComponent::class)
object ComposeModule {

    @Provides
    @Singleton
    fun provideComposeViewModel(
        accountUseCases: AccountUseCases,
        messageUseCases: MessageUseCases
    ): ComposeViewModel {
        return ComposeViewModel(accountUseCases, messageUseCases)
    }
}