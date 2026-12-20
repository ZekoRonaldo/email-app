package com.emailapp.feature.account

import com.emailapp.core.domain.usecase.AccountUseCases
import com.emailapp.feature.account.ui.AccountViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.ActivityRetainedComponent
import javax.inject.Singleton

@Module
@InstallIn(ActivityRetainedComponent::class)
object AccountModule {

    @Provides
    @Singleton
    fun provideAccountViewModel(
        accountUseCases: AccountUseCases
    ): AccountViewModel {
        return AccountViewModel(accountUseCases)
    }
}