package com.emailapp.feature.settings.ui.state

import com.emailapp.core.domain.model.Account

sealed interface SettingsState {
    data class Content(
        val accounts: List<Account> = emptyList(),
        val theme: ThemeSetting = ThemeSetting.SYSTEM,
        val density: DensitySetting = DensitySetting.COMPACT,
        val notificationsEnabled: Boolean = true,
        val notificationSound: String = "Default",
        val vibrationPattern: VibrationPattern = VibrationPattern.DEFAULT,
        val quietHoursEnabled: Boolean = false,
        val quietHoursStart: Int = 22,
        val quietHoursEnd: Int = 7,
        val autoSyncEnabled: Boolean = true,
        val syncFrequency: SyncFrequency = SyncFrequency.EVERY_15_MIN,
        val autoScanEnabled: Boolean = true,
        val scanFrequency: ScanFrequency = ScanFrequency.WEEKLY,
        val storageUsed: Long = 0
    ) : SettingsState
}

enum class ThemeSetting(val label: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("System default")
}

enum class DensitySetting(val label: String) {
    COMPACT("Compact"),
    COMFORTABLE("Comfortable"),
    SPACIOUS("Spacious")
}

enum class VibrationPattern(val label: String) {
    DEFAULT("Default"),
    SHORT("Short"),
    LONG("Long"),
    DOUBLE("Double"),
    NONE("None")
}

enum class SyncFrequency(val label: String, val intervalMinutes: Int) {
    EVERY_5_MIN("Every 5 minutes", 5),
    EVERY_15_MIN("Every 15 minutes", 15),
    EVERY_30_MIN("Every 30 minutes", 30),
    EVERY_HOUR("Every hour", 60),
    MANUAL("Manual only", -1)
}

enum class ScanFrequency(val label: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    MANUAL_ONLY("Manual only")
}

class SettingsUiState {
    private val _state = kotlinx.coroutines.flow.MutableStateFlow<SettingsState>(SettingsState.Content())
    val stateFlow = _state.asStateFlow()

    val state: SettingsState
        get() = _state.value

    fun updateState(newState: SettingsState) {
        _state.value = newState
    }
}