package com.emailapp.core.data.provider

import com.emailapp.core.data.provider.gmail.GmailProvider
import com.emailapp.core.data.provider.outlook.OutlookProvider
import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.provider.EmailProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ProviderModule {

    @Provides
    @Singleton
    fun provideGmailProvider(): EmailProvider = GmailProvider()

    @Provides
    @Singleton
    fun provideOutlookProvider(): EmailProvider = OutlookProvider()

    @Provides
    @Singleton
    fun provideProviderFactory(
        gmailProvider: EmailProvider,
        outlookProvider: EmailProvider
    ): ProviderFactory = ProviderFactoryImpl(gmailProvider, outlookProvider)
}

interface ProviderFactory {
    fun getProvider(account: Account): EmailProvider
    fun getProvider(providerId: String): EmailProvider?
}

class ProviderFactoryImpl(
    private val gmailProvider: EmailProvider,
    private val outlookProvider: EmailProvider
) : ProviderFactory {

    private val providers = mapOf(
        "gmail" to gmailProvider,
        "outlook" to outlookProvider
    )

    override fun getProvider(account: Account): EmailProvider {
        return providers[account.provider.id] ?: throw IllegalArgumentException("Unknown provider: ${account.provider.id}")
    }

    override fun getProvider(providerId: String): EmailProvider? = providers[providerId]
}