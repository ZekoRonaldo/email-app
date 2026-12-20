package com.emailapp.core.domain.repository

import com.emailapp.core.domain.model.Account
import kotlinx.coroutines.flow.Flow

interface AccountRepository {
    // Query
    suspend fun getAccount(id: String): Account?
    suspend fun getAllAccounts(): List<Account>
    val allAccountsFlow: Flow<List<Account>>
    suspend fun getDefaultAccount(): Account?
    suspend fun getAccountsByProvider(provider: Account.Provider): List<Account>
    suspend fun getEnabledAccounts(): List<Account>

    // Mutate
    suspend fun insertAccount(account: Account)
    suspend fun updateAccount(account: Account)
    suspend fun deleteAccount(id: String)
    suspend fun setDefaultAccount(id: String)
    suspend fun setSyncEnabled(accountId: String, enabled: Boolean)
    suspend fun updateLastSyncedAt(accountId: String, timestamp: kotlinx.datetime.Instant)
}