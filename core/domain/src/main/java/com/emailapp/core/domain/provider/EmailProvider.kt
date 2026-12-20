package com.emailapp.core.domain.provider

import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.model.Attachment
import com.emailapp.core.domain.model.Folder
import com.emailapp.core.domain.model.Message
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable
import java.util.Result

/**
 * Provider-agnostic interface for email services.
 * Implementations: GmailProvider, OutlookProvider, ImapProvider, etc.
 */
interface EmailProvider {
    val id: String
    val displayName: String
    val requiredScopes: List<String>
    val optionalScopes: List<String>

    // Authentication
    suspend fun startAuthentication(redirectUri: String): AuthUrlResult
    suspend fun exchangeCodeForTokens(code: String, redirectUri: String): TokenResult
    suspend fun refreshAccessToken(refreshToken: String): TokenResult
    suspend fun revokeTokens(account: Account): Result<Unit>

    // Folders/Labels
    suspend fun listFolders(account: Account): Result<List<Folder>>
    suspend fun createFolder(account: Account, name: String, parentId: String?): Result<Folder>
    suspend fun updateFolder(account: Account, folder: Folder): Result<Folder>
    suspend fun deleteFolder(account: Account, folderId: String): Result<Unit>

    // Messages
    suspend fun listMessages(
        account: Account,
        folderId: String,
        params: ListMessagesParams
    ): Result<MessagePage>

    suspend fun getMessage(account: Account, messageId: String): Result<Message>
    suspend fun getMessageRaw(account: Account, messageId: String): Result<ByteArray>

    suspend fun sendMessage(account: Account, message: OutgoingMessage): Result<SentMessage>
    suspend fun saveDraft(account: Account, message: OutgoingMessage): Result<Message>

    suspend fun modifyMessages(
        account: Account,
        messageIds: List<String>,
        operations: ModifyOperations
    ): Result<Unit>

    // Search
    suspend fun searchMessages(
        account: Account,
        query: String,
        params: SearchParams
    ): Result<MessagePage>

    // Attachments
    suspend fun downloadAttachment(
        account: Account,
        messageId: String,
        attachmentId: String
    ): Result<ByteArray>

    // Real-time / Push
    suspend fun setupPushNotifications(account: Account, channel: PushChannel): Result<PushSubscription>
    suspend fun teardownPushNotifications(account: Account, subscriptionId: String): Result<Unit>

    // Delta sync
    suspend fun getSyncState(account: Account, folderId: String): Result<SyncState>
    suspend fun syncChanges(
        account: Account,
        folderId: String,
        since: SyncState
    ): Result<SyncChanges>

    // Provider-specific capabilities
    fun supportsFeature(feature: ProviderFeature): Boolean
}

// ===== Data Classes =====

@Serializable
data class AuthUrlResult(
    val authUrl: String,
    val state: String,
    val codeVerifier: String,
    val codeChallenge: String,
    val codeChallengeMethod: String = "S256"
)

@Serializable
data class TokenResult(
    val accessToken: String,
    val refreshToken: String?,
    val expiresIn: Long?, // seconds
    val tokenType: String = "Bearer",
    val scope: String,
    val idToken: String? // For OIDC
)

@Serializable
data class ListMessagesParams(
    val limit: Int = 50,
    val offset: Int = 0,
    val pageToken: String? = null,
    val sortBy: MessageSort = MessageSort.RECEIVED_AT_DESC,
    val includeBody: Boolean = false,
    val labelIds: List<String> = emptyList(),
    val q: String? = null // Provider-specific query
) {
    enum class MessageSort {
        RECEIVED_AT_DESC, RECEIVED_AT_ASC,
        SENT_AT_DESC, SENT_AT_ASC,
        SUBJECT_ASC, SUBJECT_DESC
    }
}

@Serializable
data class MessagePage(
    val messages: List<Message>,
    val nextPageToken: String?,
    val resultSizeEstimate: Long?,
    val historyId: String? // For Gmail delta sync
)

@Serializable
data class OutgoingMessage(
    val to: List<EmailAddress>,
    val cc: List<EmailAddress> = emptyList(),
    val bcc: List<EmailAddress> = emptyList(),
    val subject: String,
    val bodyText: String?,
    val bodyHtml: String?,
    val inReplyTo: String? = null,
    val references: List<String> = emptyList(),
    val attachments: List<OutgoingAttachment> = emptyList(),
    val threadId: String? = null,
    val headers: Map<String, String> = emptyMap()
)

@Serializable
data class EmailAddress(
    val name: String?,
    val email: String
)

@Serializable
data class OutgoingAttachment(
    val filename: String,
    val mimeType: String,
    val content: ByteArray,
    val contentId: String? = null, // For inline images (cid:)
    val isInline: Boolean = false
)

@Serializable
data class SentMessage(
    val id: String,
    val threadId: String?,
    val messageId: String, // RFC 822 Message-ID
    val sentAt: kotlinx.datetime.Instant
)

@Serializable
data class ModifyOperations(
    val addLabels: List<String> = emptyList(),
    val removeLabels: List<String> = emptyList(),
    val markRead: Boolean? = null,
    val markFlagged: Boolean? = null,
    val moveToFolder: String? = null,
    val trash: Boolean = false,
    val untrash: Boolean = false
)

@Serializable
data class SearchParams(
    val limit: Int = 50,
    val offset: Int = 0,
    val pageToken: String? = null,
    val folderId: String? = null,
    val sortBy: ListMessagesParams.MessageSort = ListMessagesParams.MessageSort.RECEIVED_AT_DESC
)

@Serializable
data class PushChannel(
    val type: PushChannelType,
    val endpoint: String, // FCM topic, webhook URL, etc.
    val credentials: Map<String, String> = emptyMap()
) {
    enum class PushChannelType {
        FCM_TOPIC, WEBHOOK, GRAPH_SUBSCRIPTION, GMAIL_WATCH
    }
}

@Serializable
data class PushSubscription(
    val id: String,
    val resourceId: String,
    val expiration: kotlinx.datetime.Instant?,
    val channel: PushChannel
)

@Serializable
data class SyncState(
    val historyId: String?, // Gmail
    val deltaLink: String?, // Graph/Outlook
    val lastSyncedAt: kotlinx.datetime.Instant,
    val folderId: String
)

@Serializable
data class SyncChanges(
    val added: List<Message> = emptyList(),
    val modified: List<Message> = emptyList(),
    val removed: List<String> = emptyList(), // Message IDs
    val newSyncState: SyncState
)

enum class ProviderFeature {
    PUSH_NOTIFICATIONS,
    DELTA_SYNC,
    SERVER_SEARCH,
    THREADING,
    LABELS, // vs folders
    CATEGORIES, // Gmail categories (Primary, Social, Promotions)
    SNOOZE,
    SCHEDULE_SEND,
    UNDO_SEND,
    READ_RECEIPTS,
    ENCRYPTION, // PGP/S/MIME
    ALIASES,
    DELEGATION
}

// ===== Result wrapper for Kotlin =====
// Using a simple sealed class instead of java.util.Result
sealed class Result<out T> {
    data class Success<out T>(val value: T) : Result<T>()
    data class Failure(val error: ProviderError) : Result<Nothing>()

    companion object {
        fun <T> success(value: T): Result<T> = Success(value)
        fun <T> failure(error: ProviderError): Result<T> = Failure(error)
    }

    fun isSuccess(): Boolean = this is Success<*>
    fun isFailure(): Boolean = this is Failure

    fun getOrNull(): T? = if (this is Success) value else null
    fun getOrThrow(): T = if (this is Success) value else throw error
    fun getErrorOrNull(): ProviderError? = if (this is Failure) error else null
}

@Serializable
data class ProviderError(
    val code: ErrorCode,
    val message: String,
    val isRetryable: Boolean = false,
    val retryAfter: Long? = null, // seconds
    val details: Map<String, String> = emptyMap()
) {
    enum class ErrorCode {
        AUTHENTICATION_FAILED,
        TOKEN_EXPIRED,
        TOKEN_REVOKED,
        INSUFFICIENT_SCOPES,
        RATE_LIMITED,
        QUOTA_EXCEEDED,
        NETWORK_ERROR,
        SERVER_ERROR,
        NOT_FOUND,
        INVALID_REQUEST,
        UNSUPPORTED_OPERATION,
        CONFLICT,
        UNKNOWN
    }
}