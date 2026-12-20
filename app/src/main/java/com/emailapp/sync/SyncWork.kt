package com.emailapp.sync

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.emailapp.core.domain.usecase.AccountUseCases
import com.emailapp.core.domain.usecase.MessageUseCases
import com.emailapp.core.domain.usecase.ThreadUseCases
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.work.HiltWorkerFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@AndroidEntryPoint
class SyncWork @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters
) : CoroutineWorker(context, params) {

    private val accountUseCases: AccountUseCases by lazy {
        entryPoint.accountUseCases()
    }

    private val entryPoint: SyncWorkEntryPoint by lazy {
        EntryPointAccessors.fromApplication(
            applicationContext,
            SyncWorkEntryPoint::class.java
        )
    }

    interface SyncWorkEntryPoint {
        fun accountUseCases(): AccountUseCases
    }

    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val action = inputData.getString("action") ?: "SYNC_ALL"

        return@withContext when (action) {
            "SYNC_ALL" -> {
                val result = accountUseCases.syncAllAccounts()
                if (result.isSuccess) Result.success() else Result.failure()
            }
            "SYNC_ACCOUNT" -> {
                val accountId = inputData.getString("accountId") ?: return@withContext Result.failure()
                val result = accountUseCases.syncAccount(accountId)
                if (result.isSuccess) Result.success() else Result.failure()
            }
            "ARCHIVE_THREAD" -> {
                val threadId = inputData.getString("threadId") ?: return@withContext Result.failure()
                // In production, use ThreadUseCases to archive
                Result.success()
            }
            "DELETE_THREAD" -> {
                val threadId = inputData.getString("threadId") ?: return@withContext Result.failure()
                // In production, use ThreadUseCases to delete
                Result.success()
            }
            else -> Result.failure()
        }
    }

    companion object {
        fun enqueueSyncAll(context: Context) {
            val work = androidx.work.OneTimeWorkRequest.Builder(SyncWork::class.java)
                .setInputData(androidx.work.Data.Builder().putString("action", "SYNC_ALL").build())
                .build()
            androidx.work.WorkManager.getInstance(context).enqueueUniqueWork(
                "SYNC_ALL",
                androidx.work.ExistingWorkPolicy.REPLACE,
                work
            )
        }

        fun enqueuePeriodicSync(context: Context, intervalMinutes: Long) {
            val work = androidx.work.PeriodicWorkRequest.Builder(SyncWork::class.java, intervalMinutes, java.util.concurrent.TimeUnit.MINUTES)
                .setInputData(androidx.work.Data.Builder().putString("action", "SYNC_ALL").build())
                .build()
            androidx.work.WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                "SYNC_PERIODIC",
                androidx.work.ExistingPeriodicWorkPolicy.REPLACE,
                work
            )
        }
    }
}