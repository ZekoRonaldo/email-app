package com.emailapp.core.data.provider.outlook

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
import com.emailapp.core.domain.provider.EmailProvider.ProviderError
import com.emailapp.core.domain.provider.EmailProvider.ProviderFeature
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
 * Mock Microsoft Outlook (Graph) Provider Implementation
 *
 * This is a MOCK implementation for development and testing.
 * Production implementation would use Microsoft Graph SDK for Java/Kotlin
 * with OAuth 2.0 authentication and proper error handling.
 *
 * Required dependencies for production:
 * - com.microsoft.graph:microsoft-graph:6.0.0
 * - com.microsoft.graph:core:2.0.0
 * - com.azure:azure-identity:1.11.0
 */
class OutlookProvider : EmailProvider {
    override val id = "outlook"
    override val displayName = "Outlook"
    override val requiredScopes = listOf(
        "https://graph.microsoft.com/Mail.Read",
        "https://graph.microsoft.com/Mail.Send",
        "https://graph.microsoft.com/Mail.ReadWrite",
        "https://graph.microsoft.com/MailboxSettings.ReadWrite"
    )
    override val optionalScopes = listOf(
        "https://graph.microsoft.com/User.Read",
        "https://graph.microsoft.com/Calendars.Read",
        "https://graph.microsoft.com/Contacts.Read"
    )

    private var pendingCodeVerifier: String? = null

    override suspend fun startAuthentication(redirectUri: String): AuthUrlResult {
        val state = UUID.randomUUID().toString()
        val codeVerifier = generateCodeVerifier()
        val codeChallenge = base64UrlEncode(sha256(codeVerifier))
        pendingCodeVerifier = codeVerifier

        val authUrl = "https://login.microsoftonline.com/common/oauth2/v2.0/authorize?" +
            "client_id=YOUR_CLIENT_ID&" +
            "redirect_uri=$redirectUri&" +
            "response_type=code&" +
            "scope=${requiredScopes.joinToString(" ")}&" +
            "state=$state&" +
            "code_challenge=$codeChallenge&" +
            "code_challenge_method=S256&" +
            "response_mode=query&" +
            "prompt=select_account"

        return AuthUrlResult(
            authUrl = authUrl,
            state = state,
            codeVerifier = codeVerifier,
            codeChallenge = codeChallenge
        )
    }

    override suspend fun exchangeCodeForTokens(code: String, redirectUri: String): TokenResult {
        val tokenResponse = "https://oauth2.microsoft.com/v2.0/token"
        val body = mapOf(
            "code" to code,
            "client_id" to "YOUR_CLIENT_ID",
            "client_secret" to "YOUR_CLIENT_SECRET",
            "redirect_uri" to redirectUri,
            "grant_type" to "authorization_code",
            "code_verifier" to pendingCodeVerifier ?: generateCodeVerifier()
        )

        // In real implementation, this would make an HTTP request to the token endpoint
        // For now, we'll simulate a successful response
        return TokenResult(
            accessToken = "mock_graph_access_token_${UUID.randomUUID()}",
            refreshToken = "mock_graph_refresh_token_${UUID.randomUUID()}",
            expiresIn = 3600,
            scope = requiredScopes.joinToString(" "),
            tokenType = "Bearer",
            idToken = null
        )
    }

    override suspend fun refreshAccessToken(refreshToken: String): TokenResult {
        val tokenResponse = "https://oauth2.microsoft.com/v2.0/token"
        val body = mapOf(
            "refresh_token" to refreshToken,
            "client_id" to "YOUR_CLIENT_ID",
            "client_secret" to "YOUR_CLIENT_SECRET",
            "grant_type" to "refresh_token"
        )

        // In real implementation, this would make an HTTP request to the token endpoint
        return TokenResult(
            accessToken = "mock_graph_refreshed_token_${UUID.randomUUID()}",
            refreshToken = refreshToken,
            expiresIn = 3600,
            scope = requiredScopes.joinToString(" "),
            tokenType = "Bearer",
            idToken = null
        )
    }

    override suspend fun revokeTokens(account: Account): Result<Unit> {
        delay(200)
        return Result.success(Unit)
    }

    override suspend fun listFolders(account: Account): Result<List<Folder>> {
        delay(200)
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
                messageCount = 892,
                unreadCount = 28,
                isSelectable = true,
                isSystem = true,
                iconRes = "ic_inbox",
                color = 0xFF0078D4, // Microsoft blue
                syncEnabled = true,
                lastSyncedAt = now.minusSeconds(300),
                serverId = "inbox",
                createdAt = now,
                updatedAt = now
            ),
            Folder(
                id = "${accountId}_sent",
                accountId = accountId,
                name = "sentitems",
                displayName = "Sent Items",
                type = FolderType.SENT,
                parentId = null,
                childIds = emptyList(),
                messageCount = 567,
                unreadCount = 0,
                isSelectable = true,
                isSystem = true,
                iconRes = "ic_send",
                color = 0xFF107C10, // Microsoft green
                syncEnabled = true,
                lastSyncedAt = now.minusSeconds(300),
                serverId = "sentitems",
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
                messageCount = 8,
                unreadCount = 0,
                isSelectable = true,
                isSystem = true,
                iconRes = "ic_draft",
                color = 0xFF5C2D91, // Microsoft purple
                syncEnabled = true,
                lastSyncedAt = now.minusSeconds(300),
                serverId = "drafts",
                createdAt = now,
                updatedAt = now
            ),
            Folder(
                id = "${accountId}_deleted",
                accountId = accountId,
                name = "deleteditems",
                displayName = "Deleted Items",
                type = FolderType.TRASH,
                parentId = null,
                childIds = emptyList(),
                messageCount = 34,
                unreadCount = 0,
                isSelectable = true,
                isSystem = true,
                iconRes = "ic_delete",
                color = 0xFFC0392B,
                syncEnabled = true,
                lastSyncedAt = now.minusSeconds(300),
                serverId = "deleteditems",
                createdAt = now,
                updatedAt = now
            ),
            Folder(
                id = "${accountId}_junk",
                accountId = accountId,
                name = "junkemail",
                displayName = "Junk Email",
                type = FolderType.SPAM,
                parentId = null,
                childIds = emptyList(),
                messageCount = 12,
                unreadCount = 0,
                isSelectable = true,
                isSystem = true,
                iconRes = "ic_spam",
                color = 0xFFE67E22,
                syncEnabled = true,
                lastSyncedAt = now.minusSeconds(300),
                serverId = "junkemail",
                createdAt = now,
                updatedAt = now
            ),
            Folder(
                id = "${accountId}_archive",
                accountId = accountId,
                name = "archive",
                displayName = "Archive",
                type = FolderType.ARCHIVE,
                parentId = null,
                childIds = emptyList(),
                messageCount = 8920,
                unreadCount = 0,
                isSelectable = true,
                isSystem = true,
                iconRes = "ic_archive",
                color = 0xFF7F8C8D,
                syncEnabled = true,
                lastSyncedAt = now.minusSeconds(300),
                serverId = "archive",
                createdAt = now,
                updatedAt = now
            )
        )

        // Outlook categories as custom folders
        val categories = listOf(
            "Blue Category", "Green Category", "Yellow Category", "Red Category", "Purple Category"
        ).mapIndexed { index, name ->
            Folder(
                id = "${accountId}_category_${name.lowercase().replace(" ", "_")}",
                accountId = accountId,
                name = name.lowercase().replace(" ", "_"),
                displayName = name,
                type = FolderType.CATEGORY,
                parentId = null,
                childIds = emptyList(),
                messageCount = (5..150).random(),
                unreadCount = (0..15).random(),
                isSelectable = true,
                isSystem = false,
                iconRes = "ic_category",
                color = null,
                syncEnabled = true,
                lastSyncedAt = now.minusSeconds(300),
                serverId = "Category_$name",
                createdAt = now,
                updatedAt = now
            )
        }

        return Result.success(folders + categories)
    }

    override suspend fun createFolder(account: Account, name: String, parentId: String?): Result<Folder> {
        delay(200)
        val now = Instant.now()
        return Result.success(Folder(
            id = "${account.id}_folder_${name.lowercase()}",
            accountId = account.id,
            name = name.lowercase(),
            displayName = name,
            type = FolderType.CUSTOM,
            parentId = parentId,
            childIds = emptyList(),
            messageCount = 0,
            unreadCount = 0,
            isSelectable = true,
            isSystem = false,
            iconRes = "ic_folder",
            color = null,
            syncEnabled = true,
            lastSyncedAt = null,
            serverId = "Folder_$name",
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
        delay(300)
        val messages = generateMockMessages(account, folderId, params.limit)
        return Result.success(MessagePage(
            messages = messages,
            nextPageToken = if (messages.size == params.limit) "next_page_token" else null,
            resultSizeEstimate = 500L,
            historyId = null // Graph uses deltaLink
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

            This is a test message body from Outlook.
        """.trimIndent().toByteArray()
        return Result.success(raw)
    }

    override suspend fun sendMessage(account: Account, message: OutgoingMessage): Result<SentMessage> {
        delay(500)
        return Result.success(SentMessage(
            id = "sent_${UUID.randomUUID()}",
            threadId = message.threadId,
            messageId = "<${UUID.randomUUID()}@outlook.com>",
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
        val data = "Mock Outlook attachment content for $attachmentId".toByteArray()
        return Result.success(data)
    }

    override suspend fun setupPushNotifications(account: Account, channel: PushChannel): Result<PushSubscription> {
        delay(200)
        return Result.success(PushSubscription(
            id = "sub_${UUID.randomUUID()}",
            resourceId = "graph_${account.email}",
            expiration = Instant.now().plusSeconds(3 * 24 * 3600), // Graph subscriptions expire in ~3 days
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
            historyId = null,
            deltaLink = "https://graph.microsoft.com/v1.0/me/mailFolders/$folderId/messages/delta?\$deltatoken=abc123",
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
                historyId = null,
                deltaLink = "https://graph.microsoft.com/v1.0/me/mailFolders/$folderId/messages/delta?\$deltatoken=xyz789",
                lastSyncedAt = Instant.now(),
                folderId = folderId
            )
        ))
    }

    override fun supportsFeature(feature: ProviderFeature): Boolean {
        return when (feature) {
            ProviderFeature.PUSH_NOTIFICATIONS -> true // Graph subscriptions
            ProviderFeature.DELTA_SYNC -> true // deltaLink
            ProviderFeature.SERVER_SEARCH -> true
            ProviderFeature.THREADING -> true // conversationId
            ProviderFeature.LABELS -> false // Uses categories/folders
            ProviderFeature.CATEGORIES -> true // Outlook categories
            ProviderFeature.SNOOZE -> false
            ProviderFeature.SCHEDULE_SEND -> true // Graph supports sendLater
            ProviderFeature.UNDO_SEND -> false
            ProviderFeature.READ_RECEIPTS -> true
            ProviderFeature.ENCRYPTION -> true // S/MIME
            ProviderFeature.ALIASES -> true
            ProviderFeature.DELEGATION -> true
        }
    }

    // ===== Mock Data Generation =====

    private fun generateMockMessages(account: Account, folderId: String, count: Int): List<Message> {
        val now = Instant.now()
        val senders = listOf(
            "Michael Scott <michael@dundermifflin.com>",
            "Azure DevOps <noreply@devops.azure.com>",
            "Microsoft 365 <noreply@microsoft.com>",
            "Team Foundation Server <tfs@company.com>",
            "SharePoint <noreply@sharepoint.com>",
            "OneDrive <noreply@onedrive.com>",
            "Teams <noreply@teams.microsoft.com>",
            "Power BI <noreply@powerbi.com>",
            "GitHub Enterprise <noreply@github.com>",
            "Jira <jira@company.com>"
        )

        val subjects = listOf(
            "Re: Sprint planning meeting notes",
            "Build completed: #247 - Feature deployment",
            "Your Microsoft 365 security report",
            "TFVC changeset #12345 completed",
            "Document shared: Q4 Budget.xlsx",
            "Files synced to OneDrive",
            "You were mentioned in General channel",
            "Dataset refresh failed: Sales Dashboard",
            "PR #892 ready for review",
            "JIRA-1234: Bug fix deployed to staging"
        )

        val snippets = listOf(
            "Thanks everyone for the productive meeting...",
            "Build #247 completed successfully with 0 failures...",
            "Here's your monthly security summary...",
            "Changeset includes updates to authentication module...",
            "John shared a spreadsheet with you...",
            "Your files have been synced across devices...",
            "@you Please review the updated specs...",
            "Scheduled refresh failed due to gateway timeout...",
            "This PR adds the new payment integration...",
            "Fix for login issue deployed to staging..."
        )

        return (0 until count).map { i ->
            val sender = senders.random()
            val subject = subjects.random()
            val snippet = snippets.random()
            val isRead = (0..1).random() == 1
            val hasAttachments = (0..4).random() == 0

            Message(
                id = "msg_${account.id}_${folderId}_$i",
                threadId = "conv_${account.id}_${i / 3}",
                accountId = account.id,
                folderId = folderId,
                messageId = "<msg_${UUID.randomUUID()}@outlook.com>",
                inReplyTo = if (i % 3 == 0) null else "<msg_${UUID.randomUUID()}@outlook.com>",
                references = if (i % 3 == 0) emptyList() else listOf("<msg_${UUID.randomUUID()}@outlook.com>"),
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
                labels = if (folderId.contains("category")) listOf(folderId.substringAfterLast("_")) else emptyList(),
                size = (1000..500000).random().toLong(),
                headers = emptyMap(),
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

    // PKCE helpers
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
}