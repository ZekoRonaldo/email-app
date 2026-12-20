package com.emailapp.feature.cleaning

import com.emailapp.core.domain.usecase.AccountUseCases
import com.emailapp.core.domain.usecase.CleaningUseCases
import com.emailapp.feature.cleaning.ui.CleaningViewModel
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.ActivityRetainedComponent
import javax.inject.Singleton

@Module
@InstallIn(ActivityRetainedComponent::class)
object CleaningModule {

    @Provides
    @Singleton
    fun provideCleaningViewModel(
        accountUseCases: AccountUseCases,
        cleaningUseCases: CleaningUseCases
    ): CleaningViewModel {
        return CleaningViewModel(accountUseCases, cleaningUseCases)
    }
}