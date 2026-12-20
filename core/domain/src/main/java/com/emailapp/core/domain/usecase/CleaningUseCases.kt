package com.emailapp.core.domain.usecase

import com.emailapp.core.domain.model.Message
import kotlinx.datetime.Instant

interface CleaningUseCases {
    // Scanner - analyzes inbox to find cleanable emails
    suspend fun scanInbox(accountIds: List<String>): Result<ScanResult>
    suspend fun scanFolder(accountId: String, folderId: String): Result<ScanResult>
    val lastScanFlow: Flow<ScanResult?>

    // Results grouped by category
    suspend fun getNewsletters(accountIds: List<String>): Result<List<SenderGroup>>
    suspend fun getFrequentSenders(accountIds: List<String>, minCount: Int): Result<List<SenderGroup>>
    suspend fun getLargeAttachments(accountIds: List<String>, minSizeBytes: Long): Result<List<AttachmentGroup>>
    suspend fun getOldMail(accountIds: List<String>, olderThan: Instant): Result<List<DateGroup>>

    // Actions with confirmation
    suspend fun previewUnsubscribe(senderEmail: String): Result<UnsubscribePreview>
    suspend fun unsubscribe(senderEmail: String, confirmationToken: String): Result<UnsubscribeResult>

    suspend fun bulkArchive(groupId: String, messageIds: List<String>): Result<BulkOperationResult>
    suspend fun bulkDelete(groupId: String, messageIds: List<String>): Result<BulkOperationResult>
    suspend fun bulkMoveToFolder(groupId: String, messageIds: List<String>, folderId: String): Result<BulkOperationResult>

    // Undo
    suspend fun undoLastOperation(undoToken: String): Result<UndoResult>

    // Settings
    suspend fun getCleaningSettings(): CleaningSettings
    suspend fun updateCleaningSettings(settings: CleaningSettings): Result<Unit>
}

// ===== Data Classes =====

data class ScanResult(
    val scannedAt: Instant,
    val totalMessagesScanned: Int,
    val newslettersFound: Int,
    val frequentSendersFound: Int,
    val largeAttachmentsFound: Int,
    val oldMailFound: Int,
    val estimatedSpaceSavings: Long,
    val groups: List<CleaningGroup>
)

sealed interface CleaningGroup {
    val id: String
    val title: String
    val description: String
    val messageCount: Int
    val totalSize: Long
    val action: CleaningAction
}

data class SenderGroup(
    override val id: String,
    override val title: String, // Sender name/email
    override val description: String, // "47 emails, 2.3 MB"
    override val messageCount: Int,
    override val totalSize: Long,
    override val action: CleaningAction,
    val senderEmail: String,
    val senderName: String?,
    val hasUnsubscribeLink: Boolean,
    val unsubscribeMethod: UnsubscribeMethod?,
    val sampleSubjects: List<String>,
    val dateRange: DateRange
) : CleaningGroup

data class AttachmentGroup(
    override val id: String,
    override val title: String, // "Large attachments"
    override val description: String,
    override val messageCount: Int,
    override val totalSize: Long,
    override val action: CleaningAction,
    val minSize: Long,
    val maxSize: Long,
    val mimeCategories: List<Attachment.MimeCategory>
) : CleaningGroup

data class DateGroup(
    override val id: String,
    override val title: String, // "Older than 1 year"
    override val description: String,
    override val messageCount: Int,
    override val totalSize: Long,
    override val action: CleaningAction,
    val olderThan: Instant,
    val folderId: String?
) : CleaningGroup

enum class CleaningAction {
    UNSUBSCRIBE_AND_ARCHIVE,
    ARCHIVE,
    DELETE,
    MOVE_TO_FOLDER,
    KEEP
}

enum class UnsubscribeMethod {
    LIST_UNSUBSCRIBE_HEADER, // RFC 8058 - POST to URL
    MAILTO_LINK, // mailto:unsubscribe@example.com
    WEB_FORM, // Requires browser
    UNKNOWN
}

data class UnsubscribePreview(
    val senderEmail: String,
    val senderName: String?,
    val method: UnsubscribeMethod,
    val unsubscribeUrl: String?,
    val mailtoAddress: String?,
    val estimatedMessagesAffected: Int,
    val warning: String? // e.g., "This may unsubscribe you from all lists from this sender"
)

data class UnsubscribeResult(
    val success: Boolean,
    val methodUsed: UnsubscribeMethod,
    val message: String,
    val messagesAffected: Int
)

data class BulkOperationResult(
    val affectedCount: Int,
    val messageIds: List<String>,
    val errors: List<UseCaseError> = emptyList(),
    val undoToken: String?
)

data class UndoResult(
    val restoredCount: Int,
    val message: String
)

data class DateRange(
    val earliest: Instant,
    val latest: Instant
)

data class CleaningSettings(
    val autoScanEnabled: Boolean = true,
    val autoScanFrequency: ScanFrequency = ScanFrequency.WEEKLY,
    val defaultActionForNewsletters: CleaningAction = CleaningAction.UNSUBSCRIBE_AND_ARCHIVE,
    val defaultActionForOldMail: CleaningAction = CleaningAction.ARCHIVE,
    val defaultActionForLargeAttachments: CleaningAction = CleaningAction.MOVE_TO_FOLDER,
    val largeAttachmentThreshold: Long = 10 * 1024 * 1024, // 10 MB
    val oldMailThresholdDays: Int = 365,
    val minFrequencyForFrequentSender: Int = 10,
    val confirmBeforeUnsubscribe: Boolean = true,
    val confirmBeforeDestructiveAction: Boolean = true
) {
    enum class ScanFrequency {
        DAILY, WEEKLY, MONTHLY, MANUAL_ONLY
    }
}

typealias UseCaseError = com.emailapp.core.domain.usecase.AccountUseCases.UseCaseError
typealias Result = com.emailapp.core.domain.usecase.AccountUseCases.Result
typealias Attachment = com.emailapp.core.domain.model.Attachment