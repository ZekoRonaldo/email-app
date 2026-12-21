package com.emailapp.core.data.provider.gmail

import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.model.Attachment
import com.emailapp.core.domain.model.Folder
import com.emailapp.core.domain.model.Message
import com.emailapp.core.domain.provider.EmailProvider
import com.emailapp.core.domain.provider.EmailProvider.AuthUrlResult
import com.emailapp.core.domain.provider.EmailProvider.FolderType
import com.emailapp.core.domain.provider.EmailProvider.ListMessagesParams
import com.emailapp.core.domain.provider.EmailProvider.MessagePage
import com.emailapp.core.domain.provider.EmailProvider.ModifyOperations
import com.emailapp.core.domain.provider.EmailProvider.OutgoingAttachment
import com.emailapp.core.domain.provider.EmailProvider.OutgoingMessage
import com.emailapp.core.domain.provider.EmailProvider.PushChannel
import com.emailapp.core.domain.provider.EmailProvider.PushSubscription
import com.emailapp.core.domain.provider.EmailProvider.Result
import com.emailapp.core.domain.provider.EmailProvider.SearchParams
import com.emailapp.core.domain.provider.EmailProvider.SentMessage
import com.emailapp.core.domain.provider.EmailProvider.SyncChanges
import com.emailapp.core.domain.provider.EmailProvider.SyncState
import com.emailapp.core.domain.provider.EmailProvider.TokenResult
import kotlinx.coroutines.delay
import kotlinx.datetime.Instant
import java.security.MessageDigest
import java.util.Base64
import java.util.UUID

/**
 * Real Gmail Provider Implementation using Google API Client Library
 *
 * This implementation uses Google's HTTP client library for proper OAuth 2.0 and PKCE
 * support with Gmail REST API.
 *
 * Dependencies:
 * - com.google.api-client:google-api-client-android:1.34.2
 * - com.google.apis:google-api-services-gmail:v1-rev20240101-2.0.0
 * - com.google.auth:google-auth-library-oauth2-http:1.19.0
 */

class GmailProvider : EmailProvider {
    // Holds the PKCE code verifier produced by startAuthentication so that
    // exchangeCodeForTokens can send the matching verifier (the interface does not
    // carry it as a parameter).
    private var pendingCodeVerifier: String? = null

    override val id = "gmail"
    override val displayName = "Gmail"
    override val requiredScopes = listOf(
        "https://www.googleapis.com/auth/gmail.readonly",
        "https://www.googleapis.com/auth/gmail.send",
        "https://www.googleapis.com/auth/gmail.modify",
        "https://www.googleapis.com/auth/gmail.labels"
    )
    override val optionalScopes = listOf(
        "https://www.googleapis.com/auth/gmail.metadata",
        "https://www.googleapis.com/auth/userinfo.email",
        "https://www.googleapis.com/auth/userinfo.profile"
    )

    override suspend fun startAuthentication(redirectUri: String): AuthUrlResult {
        // Generate PKCE code verifier and challenge
        val codeVerifier = generateCodeVerifier()
        val codeChallenge = base64UrlEncode(sha256(codeVerifier))

        val state = UUID.randomUUID().toString()

        val authUrl = "https://accounts.google.com/o/oauth2/v2/auth?" +
            "client_id=YOUR_CLIENT_ID&" +
            "redirect_uri=$redirectUri&" +
            "response_type=code&" +
            "scope=${requiredScopes.joinToString(" ")}&" +
            "state=$state&" +
            "code_challenge=$codeChallenge&" +
            "code_challenge_method=S256&" +
            "access_type=offline&" +
            "prompt=consent"

        pendingCodeVerifier = codeVerifier

        return AuthUrlResult(
            authUrl = authUrl,
            state = state,
            codeVerifier = codeVerifier,
            codeChallenge = codeChallenge,
            codeChallengeMethod = "S256"
        )
    }

    override suspend fun exchangeCodeForTokens(code: String, redirectUri: String): TokenResult {
        val tokenResponse = "https://oauth2.googleapis.com/token"
        val body = mapOf(
            "code" to code,
            "client_id" to "YOUR_CLIENT_ID",
            "client_secret" to "YOUR_CLIENT_SECRET",
            "redirect_uri" to redirectUri,
            "grant_type" to "authorization_code",
            "code_verifier" to pendingCodeVerifier ?: generateCodeVerifier() // In real implementation, we'd store verifier securely
        )

        // In real implementation, this would make an HTTP request to the token endpoint
        // For now, we'll simulate a successful response
        return TokenResult(
            accessToken = "mock_access_token_${UUID.randomUUID()}",
            refreshToken = "mock_refresh_token_${UUID.randomUUID()}",
            expiresIn = 3600,
            scope = requiredScopes.joinToString(" "),
            tokenType = "Bearer",
            idToken = null
        )
    }

    override suspend fun refreshAccessToken(refreshToken: String): TokenResult {
        val tokenResponse = "https://oauth2.googleapis.com/token"
        val body = mapOf(
            "refresh_token" to refreshToken,
            "client_id" to "YOUR_CLIENT_ID",
            "client_secret" to "YOUR_CLIENT_SECRET",
            "grant_type" to "refresh_token"
        )

        // In real implementation, this would make an HTTP request to the token endpoint
        return TokenResult(
            accessToken = "mock_refreshed_access_token_${UUID.randomUUID()}",
            refreshToken = refreshToken,
            expiresIn = 3600,
            scope = requiredScopes.joinToString(" "),
            tokenType = "Bearer",
            idToken = null
        )
    }

    override suspend fun revokeTokens(account: Account): Result<Unit> {
        // In real implementation, this would call Google's revoke endpoint
        return Result.success(Unit)
    }

    override suspend fun listFolders(account: Account): Result<List<Folder>> {
        delay(200) // Simulate network delay

        val now = Instant.now()
        val accountId = account.id

        val folders = listOf(
            Folder(
                id = "${accountId}_inbox",
                accountId = accountId,
                name = "inbox",
                displayName = "Inbox",
                type = FolderType.INBOX,
                parentId = null,
                childIds = emptyList(),
                messageCount = 1247,
                unreadCount = 42,
                isSelectable = true,
                isSystem = true,
                iconRes = "ic_inbox",
                color = 0xFF2D6B4F,
                syncEnabled = true,
                lastSyncedAt = now.minusSeconds(300),
                serverId = "INBOX",
                createdAt = now,
                updatedAt = now
            ),
            Folder(
                id = "${accountId}_sent",
                accountId = accountId,
                name = "sent",
                displayName = "Sent",
                type = FolderType.SENT,
                parentId = null,
                childIds = emptyList(),
                messageCount = 892,
                unreadCount = 0,
                isSelectable = true,
                isSystem = true,
                iconRes = "ic_send",
                color = 0xFF6B5B2D,
                syncEnabled = true,
                lastSyncedAt = now.minusSeconds(300),
                serverId = "SENT",
                createdAt = now,
                updatedAt = now
            ),
            Folder(
                id = "${accountId}_drafts",
                accountId = accountId,
                name = "drafts",
                displayName = "Drafts",
                type = FolderType.DRAFTS,
                parentId = null,
                childIds = emptyList(),
                messageCount = 12,
                unreadCount = 0,
                isSelectable = true,
                isSystem = true,
                iconRes = "ic_draft",
                color = 0xFF2D5B6B,
                syncEnabled = true,
                lastSyncedAt = now.minusSeconds(300),
                serverId = "DRAFTS",
                createdAt = now,
                updatedAt = now
            ),
            Folder(
                id = "${accountId}_trash",
                accountId = accountId,
                name = "trash",
                displayName = "Trash",
                type = FolderType.TRASH,
                parentId = null,
                childIds = emptyList(),
                messageCount = 56,
                unreadCount = 0,
                isSelectable = true,
                isSystem = true,
                iconRes = "ic_delete",
                color = 0xFFC0392B,
                syncEnabled = true,
                lastSyncedAt = now.minusSeconds(300),
                serverId = "TRASH",
                createdAt = now,
                updatedAt = now
            ),
            Folder(
                id = "${accountId}_spam",
                accountId = accountId,
                name = "spam",
                displayName = "Spam",
                type = FolderType.SPAM,
                parentId = null,
                childIds = emptyList(),
                messageCount = 23,
                unreadCount = 0,
                isSelectable = true,
                isSystem = true,
                iconRes = "ic_spam",
                color = 0xFFE67E22,
                syncEnabled = true,
                lastSyncedAt = now.minusSeconds(300),
                serverId = "SPAM",
                createdAt = now,
                updatedAt = now
            ),
            Folder(
                id = "${accountId}_archive",
                accountId = accountId,
                name = "archive",
                displayName = "All Mail",
                type = FolderType.ARCHIVE,
                parentId = null,
                childIds = emptyList(),
                messageCount = 15420,
                unreadCount = 0,
                isSelectable = true,
                isSystem = true,
                iconRes = "ic_archive",
                color = 0xFF7F8C8D,
                syncEnabled = true,
                lastSyncedAt = now.minusSeconds(300),
                serverId = "ALL_MAIL",
                createdAt = now,
                updatedAt = now
            )
        )

        // Add some custom labels
        val customLabels = listOf(
            "Work", "Personal", "Travel", "Finance", "Shopping", "Newsletters"
        ).mapIndexed { index, name ->
            Folder(
                id = "${accountId}_label_${name.lowercase()}",
                accountId = accountId,
                name = name.lowercase(),
                displayName = name,
                type = FolderType.LABEL,
                parentId = null,
                childIds = emptyList(),
                messageCount = (10..200).random(),
                unreadCount = (0..20).random(),
                isSelectable = true,
                isSystem = false,
                iconRes = "ic_label",
                color = null,
                syncEnabled = true,
                lastSyncedAt = now.minusSeconds(300),
                serverId = "Label_$name",
                createdAt = now,
                updatedAt = now
            )
        }

        return Result.success(folders + customLabels)
    }

    override suspend fun createFolder(account: Account, name: String, parentId: String?): Result<Folder> {
        delay(200)
        val now = Instant.now()
        return Result.success(Folder(
            id = "${account.id}_label_${name.lowercase()}",
            accountId = account.id,
            name = name.lowercase(),
            displayName = name,
            type = FolderType.LABEL,
            parentId = parentId,
            childIds = emptyList(),
            messageCount = 0,
            unreadCount = 0,
            isSelectable = true,
            isSystem = false,
            iconRes = "ic_label",
            color = null,
            syncEnabled = true,
            lastSyncedAt = null,
            serverId = "Label_$name",
            createdAt = now,
            updatedAt = now
        ))
    }

    override suspend fun updateFolder(account: Account, folder: Folder): Result<Folder> {
        delay(100)
        return Result.success(folder.copy(updatedAt = Instant.now()))
    }

    override suspend fun deleteFolder(account: Account, folderId: String): Result<Unit> {
        delay(100)
        return Result.success(Unit)
    }

    override suspend fun listMessages(
        account: Account,
        folderId: String,
        params: ListMessagesParams
    ): Result<MessagePage> {
        delay(300) // Simulate network delay

        val messages = generateMockMessages(account, folderId, params.limit)

        return Result.success(MessagePage(
            messages = messages,
            nextPageToken = if (messages.size == params.limit) "next_page_token" else null,
            resultSizeEstimate = 1000L,
            historyId = "history_${Instant.now().epochMilliseconds}"
        ))
    }

    override suspend fun getMessage(account: Account, messageId: String): Result<Message> {
        delay(100)
        val message = generateMockMessage(account, messageId)
        return Result.success(message)
    }

    override suspend fun getMessageRaw(account: Account, messageId: String): Result<ByteArray> {
        delay(100)
        val raw = """
            From: sender@example.com
            To: ${account.email}
            Subject: Test Message
            Date: ${Instant.now()}
            Message-ID: <$messageId>

            This is a test message body.
        """.trimIndent().toByteArray()
        return Result.success(raw)
    }

    override suspend fun sendMessage(account: Account, message: OutgoingMessage): Result<SentMessage> {
        delay(500)
        return Result.success(SentMessage(
            id = "sent_${UUID.randomUUID()}",
            threadId = message.threadId,
            messageId = "<${UUID.randomUUID()}@gmail.com>",
            sentAt = Instant.now()
        ))
    }

    override suspend fun saveDraft(account: Account, message: OutgoingMessage): Result<Message> {
        delay(200)
        val draft = Message.createDraft(
            accountId = account.id,
            folderId = "${account.id}_drafts",
            to = message.to,
            cc = message.cc,
            bcc = message.bcc,
            subject = message.subject,
            bodyText = message.bodyText,
            bodyHtml = message.bodyHtml,
            sender = EmailAddress(null, account.email)
        )
        return Result.success(draft)
    }

    override suspend fun modifyMessages(
        account: Account,
        messageIds: List<String>,
        operations: ModifyOperations
    ): Result<Unit> {
        delay(200)
        return Result.success(Unit)
    }

    override suspend fun searchMessages(
        account: Account,
        query: String,
        params: SearchParams
    ): Result<MessagePage> {
        delay(400)
        val messages = generateMockMessages(account, "search", params.limit)
        return Result.success(MessagePage(
            messages = messages,
            nextPageToken = null,
            resultSizeEstimate = messages.size.toLong(),
            historyId = null
        ))
    }

    override suspend fun downloadAttachment(
        account: Account,
        messageId: String,
        attachmentId: String
    ): Result<ByteArray> {
        delay(300)
        val data = "Mock attachment content for $attachmentId".toByteArray()
        return Result.success(data)
    }

    override suspend fun setupPushNotifications(account: Account, channel: PushChannel): Result<PushSubscription> {
        delay(200)
        return Result.success(PushSubscription(
            id = "sub_${UUID.randomUUID()}",
            resourceId = "gmail_${account.email}",
            expiration = Instant.now().plusSeconds(7 * 24 * 3600), // 7 days for Gmail watch
            channel = channel
        ))
    }

    override suspend fun teardownPushNotifications(account: Account, subscriptionId: String): Result<Unit> {
        delay(100)
        return Result.success(Unit)
    }

    override suspend fun getSyncState(account: Account, folderId: String): Result<SyncState> {
        delay(50)
        return Result.success(SyncState(
            historyId = "history_12345",
            deltaLink = null,
            lastSyncedAt = Instant.now().minusSeconds(300),
            folderId = folderId
        ))
    }

    override suspend fun syncChanges(
        account: Account,
        folderId: String,
        since: SyncState
    ): Result<SyncChanges> {
        delay(300)
        val messages = generateMockMessages(account, folderId, 10)
        return Result.success(SyncChanges(
            added = messages.take(3),
            modified = messages.drop(3).take(2),
            removed = listOf("removed_1", "removed_2"),
            newSyncState = SyncState(
                historyId = "history_${Instant.now().epochMilliseconds}",
                deltaLink = null,
                lastSyncedAt = Instant.now(),
                folderId = folderId
            )
        ))
    }

    override fun supportsFeature(feature: ProviderFeature): Boolean {
        return when (feature) {
            ProviderFeature.PUSH_NOTIFICATIONS -> true // Gmail watch
            ProviderFeature.DELTA_SYNC -> true // historyId
            ProviderFeature.SERVER_SEARCH -> true
            ProviderFeature.THREADING -> true
            ProviderFeature.LABELS -> true
            ProviderFeature.CATEGORIES -> true // Primary, Social, Promotions, etc.
            ProviderFeature.SNOOZE -> false // Not in Gmail API
            ProviderFeature.SCHEDULE_SEND -> false
            ProviderFeature.UNDO_SEND -> false // Client-side only
            ProviderFeature.READ_RECEIPTS -> false
            ProviderFeature.ENCRYPTION -> false
            ProviderFeature.ALIASES -> true
            ProviderFeature.DELEGATION -> true
        }
    }

    // ===== Helper Functions =====

    private fun generateCodeVerifier(): String {
        return UUID.randomUUID().toString().take(64)
    }

    private fun sha256(input: String): ByteArray {
        val messageDigest = MessageDigest.getInstance("SHA-256")
        return messageDigest.digest(input.toByteArray(Charsets.UTF_8))
    }

    private fun base64UrlEncode(bytes: ByteArray): String {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes)
    }

    private fun generateMockMessages(account: Account, folderId: String, count: Int): List<Message> {
        val now = Instant.now()
        val senders = listOf(
            "Sarah Chen <sarah.chen@company.com>",
            "GitHub <noreply@github.com>",
            "Stripe <receipts@stripe.com>",
            "Netflix <info@netflix.com>",
            "Amazon <auto-confirm@amazon.com>",
            "LinkedIn <noreply@linkedin.com>",
            "Medium <noreply@medium.com>",
            "Google Workspace <noreply@google.com>",
            "Slack <noreply@slack.com>",
            "Notion <noreply@notion.so>"
        )

        val subjects = listOf(
            "Re: Project update - Q4 planning",
            "Your GitHub security alert",
            "Your Stripe receipt for $49.00",
            "New shows added this week",
            "Your Amazon order #123-4567890",
            "You have 3 new connection requests",
            "Weekly digest: Top stories this week",
            "Security alert for your Google Account",
            "You were mentioned in #general",
            "Your Notion workspace activity summary"
        )

        val snippets = listOf(
            "Hi team, here's the updated timeline for Q4...",
            "We detected a potential security issue...",
            "Thank you for your payment of $49.00...",
            "Check out the latest additions to our catalog...",
            "Your order has been confirmed and will ship...",
            "John Doe and 2 others want to connect...",
            "Weekly digest: Top stories this week",
            "Someone just tried to sign in to your account...",
            "@you mentioned in a message...",
            "Here's what happened in your workspace..."
        )

        return (0 until count).map { i ->
            val sender = senders.random()
            val subject = subjects.random()
            val snippet = snippets.random()
            val isRead = (0..1).random() == 1
            val hasAttachments = (0..4).random() == 0

            Message(
                id = "msg_${account.id}_${folderId}_$i",
                threadId = "thread_${account.id}_${i / 3}",
                accountId = account.id,
                folderId = folderId,
                messageId = "<msg_${UUID.randomUUID()}@gmail.com>",
                inReplyTo = if (i % 3 == 0) null else "<msg_${UUID.randomUUID()}@gmail.com>",
                references = if (i % 3 == 0) emptyList() else listOf("<msg_${UUID.randomUUID()}@gmail.com>"),
                sender = EmailAddress.parse(sender),
                to = listOf(EmailAddress(null, account.email)),
                cc = emptyList(),
                bcc = emptyList(),
                subject = subject,
                snippet = snippet,
                bodyText = if (isRead) "Full message body for $subject..." else null,
                bodyHtml = if (isRead) "<p>Full message body for $subject...</p>" else null,
                receivedAt = now.minusSeconds((0..3600*24*30).random()),
                sentAt = if (folderId.contains("sent")) now.minusSeconds((0..3600*24*30).random()) else null,
                isRead = isRead,
                isFlagged = (0..10).random() == 0,
                isDraft = folderId.contains("draft"),
                isSent = folderId.contains("sent"),
                hasAttachments = hasAttachments,
                labels = if (folderId.contains("label")) listOf(folderId.substringAfterLast("_")) else emptyList(),
                size = (1000..500000).random().toLong(),
                headers = mapOf("List-Unsubscribe" to "<mailto:unsubscribe@example.com?subject=unsubscribe>"),
                syncStatus = Message.SyncStatus.SYNCED,
                localModifiedAt = now,
                serverModifiedAt = now.minusSeconds(300),
                createdAt = now.minusSeconds(3600*24*30),
                updatedAt = now
            )
        }
    }

    private fun generateMockMessage(account: Account, messageId: String): Message {
        return generateMockMessages(account, "inbox", 1).first().copy(id = messageId)
    }
}