package com.emailapp.core.domain.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.datetime.Instant
import kotlinx.serialization.Serializable

@Serializable
@Entity(tableName = "accounts")
data class Account(
    @PrimaryKey val id: String,
    val provider: Provider,
    val email: String,
    val displayName: String,
    val avatarUrl: String?,
    val isDefault: Boolean,
    val syncEnabled: Boolean,
    val lastSyncedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
    // OAuth tokens are stored separately in encrypted storage
    // Not in Room for security
) {
    enum class Provider(val id: String, val displayName: String, val iconRes: String) {
        GMAIL("gmail", "Gmail", "ic_gmail"),
        OUTLOOK("outlook", "Outlook", "ic_outlook"),
        YAHOO("yahoo", "Yahoo", "ic_yahoo"),
        ICLOUD("icloud", "iCloud", "ic_icloud"),
        IMAP("imap", "IMAP", "ic_imap"),
        OTHER("other", "Other", "ic_email")
    }

    companion object {
        fun create(
            provider: Provider,
            email: String,
            displayName: String,
            avatarUrl: String? = null,
            isDefault: Boolean = false
        ): Account {
            val now = Instant.now()
            val id = "${provider.id}_$email".lowercase()
            return Account(
                id = id,
                provider = provider,
                email = email,
                displayName = displayName,
                avatarUrl = avatarUrl,
                isDefault = isDefault,
                syncEnabled = true,
                lastSyncedAt = null,
                createdAt = now,
                updatedAt = now
            )
        }
    }
}