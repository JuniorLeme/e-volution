package br.com.juniorleme.evolutionx.ui.settings

import br.com.juniorleme.evolutionx.domain.model.ThemeMode

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isThemeDialogVisible: Boolean = false,
    val restSoundEnabled: Boolean = false,
    val restVibrationEnabled: Boolean = true,
    val weightReminderEnabled: Boolean = false,
    val weightReminderDay: Int = 1,
    val exportReminderEnabled: Boolean = false,
    val isReminderDayDialogVisible: Boolean = false,
)
