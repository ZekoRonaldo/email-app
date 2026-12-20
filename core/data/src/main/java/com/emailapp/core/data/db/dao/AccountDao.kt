package com.emailapp.core.data.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.emailapp.core.domain.model.Account
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccount(account: Account)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccounts(accounts: List<Account>)

    @Update
    suspend fun updateAccount(account: Account)

    @Update
    suspend fun updateAccounts(accounts: List<Account>)

    @Delete
    suspend fun deleteAccount(account: Account)

    @Query("DELETE FROM accounts WHERE id = :id")
    suspend fun deleteAccountById(id: String)

    @Query("SELECT * FROM accounts WHERE id = :id")
    suspend fun getAccount(id: String): Account?

    @Query("SELECT * FROM accounts")
    fun getAllAccountsFlow(): Flow<List<Account>>

    @Query("SELECT * FROM accounts")
    suspend fun getAllAccounts(): List<Account>

    @Query("SELECT * FROM accounts WHERE isDefault = 1")
    suspend fun getDefaultAccount(): Account?

    @Query("SELECT * FROM accounts WHERE provider = :provider")
    suspend fun getAccountsByProvider(provider: String): List<Account>

    @Query("SELECT * FROM accounts WHERE syncEnabled = 1")
    suspend fun getEnabledAccounts(): List<Account>

    @Query("UPDATE accounts SET isDefault = CASE WHEN id = :id THEN 1 ELSE 0 END")
    suspend fun setDefaultAccount(id: String)

    @Query("UPDATE accounts SET syncEnabled = :enabled WHERE id = :id")
    suspend fun setSyncEnabled(id: String, enabled: Boolean)

    @Query("UPDATE accounts SET lastSyncedAt = :timestamp, updatedAt = :timestamp WHERE id = :id")
    suspend fun updateLastSyncedAt(id: String, timestamp: Long)

    @Query("SELECT COUNT(*) FROM accounts")
    suspend fun getAccountCount(): Int
}