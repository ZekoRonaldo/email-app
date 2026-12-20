package com.emailapp.feature.inbox

import com.emailapp.core.domain.usecase.AccountUseCases
import com.emailapp.core.domain.usecase.ThreadUseCases
import com.emailapp.feature.inbox.ui.InboxViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.ActivityRetainedComponent
import javax.inject.Singleton

@Module
@InstallIn(ActivityRetainedComponent::class)
object InboxModule {

    @Provides
    @Singleton
    fun provideInboxViewModel(
        accountUseCases: AccountUseCases,
        threadUseCases: ThreadUseCases
    ): InboxViewModel {
        return InboxViewModel(accountUseCases, threadUseCases)
    }
}