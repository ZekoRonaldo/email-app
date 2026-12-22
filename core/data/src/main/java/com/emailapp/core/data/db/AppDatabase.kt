package com.emailapp.core.data.db

import android.content.Context
import net.sqlcipher.database.SQLiteDatabase
import net.sqlcipher.database.SupportFactory
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.emailapp.core.data.db.converter.Converters
import com.emailapp.core.data.db.dao.*
import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.model.Attachment
import com.emailapp.core.domain.model.Folder
import com.emailapp.core.domain.model.Message
import com.emailapp.core.domain.model.Thread

@Database(
    entities = [
        Account::class,
        Folder::class,
        Message::class,
        Thread::class,
        Attachment::class
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao
    abstract fun folderDao(): FolderDao
    abstract fun messageDao(): MessageDao
    abstract fun threadDao(): ThreadDao
    abstract fun attachmentDao(): AttachmentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private const val DB_NAME = "email_app.db"
        private const val DB_VERSION = 1

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val passphrase = DbPassphraseManager.getOrCreate(context.applicationContext)
                SQLiteDatabase.loadLibs(context.applicationContext)
                val supportFactory = SupportFactory(passphrase)
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    DB_NAME
                )
                    .openHelperFactory(supportFactory)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }

        // For testing
        fun getTestInstance(context: Context): AppDatabase {
            return Room.inMemoryDatabaseBuilder(
                context.applicationContext,
                AppDatabase::class.java
            )
                .allowMainThreadQueries()
                .build()
        }
    }
}
