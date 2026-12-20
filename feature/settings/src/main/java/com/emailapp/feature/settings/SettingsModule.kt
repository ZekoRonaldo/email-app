package com.emailapp.feature.settings

import com.emailapp.core.domain.usecase.AccountUseCases
import com.emailapp.feature.settings.ui.SettingsViewModel
import com.emailapp.feature.settings.ui.AccountDetailViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.ActivityRetainedComponent
import javax.inject.Singleton

@Module
@InstallIn(ActivityRetainedComponent::class)
object SettingsModule {

    @Provides
    @Singleton
    fun provideSettingsViewModel(
        accountUseCases: AccountUseCases
    ): SettingsViewModel {
        return SettingsViewModel(accountUseCases)
    }

    @Provides
    @Singleton
    fun provideAccountDetailViewModel(
        accountUseCases: AccountUseCases
    ): AccountDetailViewModel {
        return AccountDetailViewModel(accountUseCases)
    }
}