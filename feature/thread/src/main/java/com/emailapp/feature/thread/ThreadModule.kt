package com.emailapp.feature.thread

import com.emailapp.core.domain.usecase.MessageUseCases
import com.emailapp.core.domain.usecase.ThreadUseCases
import com.emailapp.feature.thread.ui.ThreadViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.ActivityRetainedComponent
import javax.inject.Singleton

@Module
@InstallIn(ActivityRetainedComponent::class)
object ThreadModule {

    @Provides
    @Singleton
    fun provideThreadViewModel(
        threadUseCases: ThreadUseCases,
        messageUseCases: MessageUseCases
    ): ThreadViewModel {
        return ThreadViewModel(threadUseCases, messageUseCases)
    }
}