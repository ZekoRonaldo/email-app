package com.emailapp.core.data.repository

import com.emailapp.core.data.db.AppDatabase
import com.emailapp.core.data.db.dao.AccountDao
import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Instant
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AccountRepositoryImpl @Inject constructor(
    private val database: AppDatabase
) : AccountRepository {

    private val accountDao: AccountDao = database.accountDao()

    override suspend fun getAccount(id: String): Account? = accountDao.getAccount(id)

    override suspend fun getAllAccounts(): List<Account> = accountDao.getAllAccounts()

    override val allAccountsFlow: Flow<List<Account>> = accountDao.getAllAccountsFlow()

    override suspend fun getDefaultAccount(): Account? = accountDao.getDefaultAccount()

    override suspend fun getAccountsByProvider(provider: Account.Provider): List<Account> =
        accountDao.getAccountsByProvider(provider.id)

    override suspend fun getEnabledAccounts(): List<Account> = accountDao.getEnabledAccounts()

    override suspend fun insertAccount(account: Account) = accountDao.insertAccount(account)

    override suspend fun updateAccount(account: Account) = accountDao.updateAccount(account)

    override suspend fun deleteAccount(id: String) = accountDao.deleteAccountById(id)

    override suspend fun setDefaultAccount(id: String) = accountDao.setDefaultAccount(id)

    override suspend fun setSyncEnabled(accountId: String, enabled: Boolean) =
        accountDao.setSyncEnabled(accountId, enabled)

    override suspend fun updateLastSyncedAt(accountId: String, timestamp: Instant) =
        accountDao.updateLastSyncedAt(accountId, timestamp.epochMilliseconds)
}