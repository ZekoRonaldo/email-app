package com.emailapp.core.domain.usecase

import kotlinx.coroutines.flow.Flow

interface NotificationUseCases {
    // Settings
    suspend fun getNotificationSettings(accountId: String?): NotificationSettings
    suspend fun updateNotificationSettings(settings: NotificationSettings): Result<Unit>

    // Channels
    suspend fun createNotificationChannels()
    suspend fun updateNotificationChannel(channelId: String, enabled: Boolean, importance: Int)

    // Push registration
    suspend fun registerForPush(accountId: String): Result<Unit>
    suspend fun unregisterFromPush(accountId: String): Result<Unit>

    // In-app notifications
    suspend fun showNewMailNotification(accountId: String, count: Int)
    suspend fun clearNotifications(accountId: String?)
}

data class NotificationSettings(
    val enabled: Boolean = true,
    val showInForeground: Boolean = false,
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val ledEnabled: Boolean = false,
    val perAccountSettings: Map<String, AccountNotificationSettings> = emptyMap(),
    val vipSenders: List<String> = emptyList(), // Always notify
    val mutedSenders: List<String> = emptyList(), // Never notify
    val quietHoursEnabled: Boolean = false,
    val quietHoursStart: Int = 22, // 10 PM
    val quietHoursEnd: Int = 7, // 7 AM
    val bundleNotifications: Boolean = true, // Group by sender/thread
    val notifyFor: NotifyFor = NotifyFor.ALL
) {
    enum class NotifyFor {
        ALL, UNREAD_ONLY, VIP_ONLY, NONE
    }
}

data class AccountNotificationSettings(
    val enabled: Boolean = true,
    val notifyFor: NotificationSettings.NotifyFor = NotificationSettings.NotifyFor.ALL,
    val folders: List<String> = emptyList(), // Empty = all folders
    val sound: String? = null, // Custom sound URI
    val vibrationPattern: LongArray? = null
)

typealias Result = com.emailapp.core.domain.usecase.AccountUseCases.Result
typealias UseCaseError = com.emailapp.core.domain.usecase.AccountUseCases.UseCaseError