package com.emailapp.core.data

import android.content.Context
import com.emailapp.core.data.db.AppDatabase
import com.emailapp.core.data.repository.AccountRepositoryImpl
import com.emailapp.core.data.repository.AttachmentRepositoryImpl
import com.emailapp.core.data.repository.FolderRepositoryImpl
import com.emailapp.core.data.repository.MessageRepositoryImpl
import com.emailapp.core.data.repository.ThreadRepositoryImpl
import com.emailapp.core.domain.repository.AccountRepository
import com.emailapp.core.domain.repository.AttachmentRepository
import com.emailapp.core.domain.repository.FolderRepository
import com.emailapp.core.domain.repository.MessageRepository
import com.emailapp.core.domain.repository.ThreadRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataModule {

    @Provides
    @Singleton
    fun provideDatabase(@dagger.hilt.android.qualifiers.ApplicationContext context: Context): AppDatabase {
        return AppDatabase.getInstance(context)
    }

    @Provides
    @Singleton
    fun provideAccountRepository(database: AppDatabase): AccountRepository {
        return AccountRepositoryImpl(database)
    }

    @Provides
    @Singleton
    fun provideMessageRepository(database: AppDatabase): MessageRepository {
        return MessageRepositoryImpl(database)
    }

    @Provides
    @Singleton
    fun provideThreadRepository(database: AppDatabase): ThreadRepository {
        return ThreadRepositoryImpl(database)
    }

    @Provides
    @Singleton
    fun provideFolderRepository(database: AppDatabase): FolderRepository {
        return FolderRepositoryImpl(database)
    }

    @Provides
    @Singleton
    fun provideAttachmentRepository(database: AppDatabase): AttachmentRepository {
        return AttachmentRepositoryImpl(database)
    }
}