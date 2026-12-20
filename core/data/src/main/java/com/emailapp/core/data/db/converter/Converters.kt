package com.emailapp.core.data.db.converter

import androidx.room.TypeConverter
import com.emailapp.core.domain.model.Account
import com.emailapp.core.domain.model.Attachment
import com.emailapp.core.domain.model.EmailAddress
import com.emailapp.core.domain.model.Folder
import com.emailapp.core.domain.model.Message
import com.emailapp.core.domain.model.Thread
import kotlinx.datetime.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.format.DateTimeFormatter
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    // ===== Instant Converter =====
    @TypeConverter
    fun fromInstant(value: Instant?): Long? = value?.epochMilliseconds

    @TypeConverter
    fun toInstant(value: Long?): Instant? = value?.let { Instant.ofEpochMilliseconds(it) }

    // ===== List<String> Converter =====
    @TypeConverter
    fun fromStringList(value: List<String>?): String? = value?.let { json.encodeToString(it) }

    @TypeConverter
    fun toStringList(value: String?): List<String> = value?.let { json.decodeFromString(it) } ?: emptyList()

    // ===== Map<String, String> Converter =====
    @TypeConverter
    fun fromStringMap(value: Map<String, String>?): String? = value?.let { json.encodeToString(it) }

    @TypeConverter
    fun toStringMap(value: String?): Map<String, String> = value?.let { json.decodeFromString(it) } ?: emptyMap()

    // ===== EmailAddress Converter =====
    @TypeConverter
    fun fromEmailAddress(value: EmailAddress?): String? = value?.let { json.encodeToString(it) }

    @TypeConverter
    fun toEmailAddress(value: String?): EmailAddress? = value?.let { json.decodeFromString(it) }

    // ===== List<EmailAddress> Converter =====
    @TypeConverter
    fun fromEmailAddressList(value: List<EmailAddress>?): String? = value?.let { json.encodeToString(it) }

    @TypeConverter
    fun toEmailAddressList(value: String?): List<EmailAddress> = value?.let { json.decodeFromString(it) } ?: emptyList()

    // ===== Enum Converters =====
    @TypeConverter
    fun fromAccountProvider(value: Account.Provider?): String? = value?.id

    @TypeConverter
    fun toAccountProvider(value: String?): Account.Provider? = value?.let { Account.Provider.valueOf(it.uppercase()) }

    @TypeConverter
    fun fromFolderType(value: Folder.FolderType?): String? = value?.name

    @TypeConverter
    fun toFolderType(value: String?): Folder.FolderType? = value?.let { Folder.FolderType.valueOf(it.uppercase()) }

    @TypeConverter
    fun fromMessageSyncStatus(value: Message.SyncStatus?): String? = value?.name

    @TypeConverter
    fun toMessageSyncStatus(value: String?): Message.SyncStatus? = value?.let { Message.SyncStatus.valueOf(it.uppercase()) }

    @TypeConverter
    fun fromAttachmentDownloadStatus(value: Attachment.DownloadStatus?): String? = value?.name

    @TypeConverter
    fun toAttachmentDownloadStatus(value: String?): Attachment.DownloadStatus? = value?.let { Attachment.DownloadStatus.valueOf(it.uppercase()) }

    @TypeConverter
    fun fromAttachmentMimeCategory(value: Attachment.MimeCategory?): String? = value?.name

    @TypeConverter
    fun toAttachmentMimeCategory(value: String?): Attachment.MimeCategory? = value?.let { Attachment.MimeCategory.valueOf(it.uppercase()) }
}