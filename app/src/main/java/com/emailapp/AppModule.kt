package com.emailapp

import com.emailapp.core.data.DataModule
import com.emailapp.feature.account.AccountModule
import com.emailapp.feature.cleaning.CleaningModule
import com.emailapp.feature.compose.ComposeModule
import com.emailapp.feature.inbox.InboxModule
import com.emailapp.feature.search.SearchModule
import com.emailapp.feature.settings.SettingsModule
import com.emailapp.feature.thread.ThreadModule
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    // Feature modules are installed via their respective @InstallIn annotations
    // This module can be used for app-level bindings if needed
}