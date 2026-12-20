package com.emailapp.sync

import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.lifecycle.LifecycleService
import com.emailapp.core.data.db.AppDatabase
import com.emailapp.core.data.provider.ProviderFactory
import com.emailapp.core.domain.usecase.AccountUseCases
import com.emailapp.core.domain.usecase.MessageUseCases
import com.emailapp.core.domain.usecase.ThreadUseCases
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SyncService : LifecycleService() {

    @Inject
    lateinit var accountUseCases: AccountUseCases

    @Inject
    lateinit var providerFactory: ProviderFactory

    @Inject
    lateinit var database: AppDatabase

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        // Initialize foreground service notification
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        // Handle sync intent
        if (intent != null) {
            val action = intent.action
            when (action) {
                "SYNC_ALL" -> syncAllAccounts()
                "SYNC_ACCOUNT" -> {
                    val accountId = intent.getStringExtra("accountId")
                    accountId?.let { syncAccount(it) }
                }
            }
        }
        return START_STICKY
    }

    private fun syncAllAccounts() {
        scope.launch {
            val result = accountUseCases.syncAllAccounts()
            // Handle result
        }
    }

    private fun syncAccount(accountId: String) {
        scope.launch {
            val result = accountUseCases.syncAccount(accountId)
            // Handle result
        }
    }

    override fun onDestroy() {
        scope.coroutineContext.cancelChildren()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}