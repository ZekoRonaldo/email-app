package com.emailapp.core.domain.usecase

import com.emailapp.core.domain.model.EmailAddress
import com.emailapp.core.domain.model.Message
import com.emailapp.core.domain.model.OutgoingAttachment
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.Instant

interface MessageUseCases {
    // Query
    suspend fun getMessage(id: String): Message?
    suspend fun getMessagesByThread(threadId: String): List<Message>
    val messagesByThreadFlow: (String) -> Flow<List<Message>>

    suspend fun getMessagesByFolder(
        folderId: String,
        limit: Int,
        offset: Int,
        sortBy: MessageRepository.MessageSort
    ): List<Message>
    val messagesByFolderFlow: (String, MessageRepository.MessageSort) -> Flow<List<Message>>

    suspend fun searchMessages(
        query: String,
        accountId: String?,
        folderId: String?,
        limit: Int,
        offset: Int
    ): List<Message>

    suspend fun getUnreadCount(folderId: String?, accountId: String?): Int
    suspend fun getFlaggedCount(folderId: String?, accountId: String?): Int

    // Compose & Send
    suspend fun createDraft(
        accountId: String,
        folderId: String,
        to: List<EmailAddress>,
        cc: List<EmailAddress>,
        bcc: List<EmailAddress>,
        subject: String,
        bodyText: String?,
        bodyHtml: String?,
        sender: EmailAddress
    ): Result<Message>

    suspend fun updateDraft(message: Message): Result<Message>
    suspend fun deleteDraft(messageId: String): Result<Unit>

    suspend fun sendMessage(message: Message): Result<Message>
    suspend fun scheduleSend(message: Message, sendAt: Instant): Result<Message>

    suspend fun replyToMessage(
        originalMessage: Message,
        to: List<EmailAddress>,
        cc: List<EmailAddress>,
        bcc: List<EmailAddress>,
        bodyText: String,
        bodyHtml: String?,
        attachments: List<OutgoingAttachment>
    ): Result<Message>

    suspend fun forwardMessage(
        originalMessage: Message,
        to: List<EmailAddress>,
        cc: List<EmailAddress>,
        bcc: List<EmailAddress>,
        bodyText: String?,
        bodyHtml: String?,
        attachments: List<OutgoingAttachment>
    ): Result<Message>

    // Message actions
    suspend fun markAsRead(messageIds: List<String>): Result<Unit>
    suspend fun markAsUnread(messageIds: List<String>): Result<Unit>
    suspend fun flagMessages(messageIds: List<String>): Result<Unit>
    suspend fun unflagMessages(messageIds: List<String>): Result<Unit>
    suspend fun moveMessages(messageIds: List<String>, folderId: String): Result<Unit>
    suspend fun addLabels(messageIds: List<String>, labels: List<String>): Result<Unit>
    suspend fun removeLabels(messageIds: List<String>, labels: List<String>): Result<Unit>
    suspend fun deleteMessages(messageIds: List<String>): Result<Unit>
    suspend fun trashMessages(messageIds: List<String>): Result<Unit>
    suspend fun untrashMessages(messageIds: List<String>): Result<Unit>

    // Bulk operations (for cleaning mode)
    suspend fun bulkArchive(senderEmails: List<String>, beforeDate: Instant?): Result<BulkOperationResult>
    suspend fun bulkDelete(senderEmails: List<String>, beforeDate: Instant?): Result<BulkOperationResult>
    suspend fun bulkUnsubscribe(senderEmails: List<String>): Result<BulkOperationResult>

    // Attachments
    suspend fun downloadAttachment(messageId: String, attachmentId: String): Result<ByteArray>
    suspend fun saveAttachment(messageId: String, attachmentId: String, destinationPath: String): Result<Unit>
}

data class BulkOperationResult(
    val affectedCount: Int,
    val messageIds: List<String>,
    val errors: List<UseCaseError> = emptyList(),
    val undoToken: String? // For undo functionality
)

typealias MessageRepository = com.emailapp.core.domain.repository.MessageRepository
typealias UseCaseError = com.emailapp.core.domain.usecase.AccountUseCases.UseCaseError
typealias Result = com.emailapp.core.domain.usecase.AccountUseCases.Result