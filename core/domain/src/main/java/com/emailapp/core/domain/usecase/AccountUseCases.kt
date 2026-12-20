package com.emailapp.core.domain.usecase

import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.provider.EmailProvider
import com.emailapp.core.domain.provider.TokenResult
import com.emailapp.core.domain.repository.AccountRepository
import kotlinx.coroutines.flow.Flow

interface AccountUseCases {
    // Query
    val allAccountsFlow: Flow<List<Account>>
    suspend fun getAccount(id: String): Account?
    suspend fun getDefaultAccount(): Account?
    suspend fun getEnabledAccounts(): List<Account>

    // Account management
    suspend fun addAccount(provider: Account.Provider, email: String, displayName: String, avatarUrl: String?): Result<Account>
    suspend fun removeAccount(accountId: String): Result<Unit>
    suspend fun updateAccount(account: Account): Result<Unit>
    suspend fun setDefaultAccount(accountId: String): Result<Unit>
    suspend fun setSyncEnabled(accountId: String, enabled: Boolean): Result<Unit>

    // Authentication flow
    suspend fun startAuthentication(provider: Account.Provider): Result<EmailProvider.AuthUrlResult>
    suspend fun completeAuthentication(provider: Account.Provider, code: String, state: String, codeVerifier: String): Result<Account>
    suspend fun refreshAccountToken(accountId: String): Result<TokenResult>

    // Sync
    suspend fun syncAccount(accountId: String): Result<SyncResult>
    suspend fun syncAllAccounts(): Result<List<SyncResult>>

    // Provider
    fun getProvider(provider: Account.Provider): EmailProvider
}

sealed class Result<out T> {
    data class Success<out T>(val value: T) : Result<T>()
    data class Failure(val error: UseCaseError) : Result<Nothing>()

    companion object {
        fun <T> success(value: T): Result<T> = Success(value)
        fun <T> failure(error: UseCaseError): Result<T> = Failure(error)
    }

    fun isSuccess(): Boolean = this is Success<*>
    fun isFailure(): Boolean = this is Failure
    fun getOrNull(): T? = if (this is Success) value else null
    fun getOrThrow(): T = if (this is Success) value else throw error
}

data class UseCaseError(
    val code: ErrorCode,
    val message: String,
    val cause: Throwable? = null
) {
    enum class ErrorCode {
        ACCOUNT_NOT_FOUND,
        ACCOUNT_ALREADY_EXISTS,
        AUTHENTICATION_FAILED,
        TOKEN_EXPIRED,
        TOKEN_REVOKED,
        INSUFFICIENT_SCOPES,
        NETWORK_ERROR,
        SERVER_ERROR,
        SYNC_FAILED,
        PROVIDER_ERROR,
        VALIDATION_ERROR,
        PERMISSION_DENIED,
        UNKNOWN
    }
}

data class SyncResult(
    val accountId: String,
    val foldersSynced: Int,
    val messagesAdded: Int,
    val messagesModified: Int,
    val messagesRemoved: Int,
    val errors: List<UseCaseError> = emptyList(),
    val durationMs: Long
)