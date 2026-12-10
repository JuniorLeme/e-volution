package br.com.juniorleme.evolutionx.ui.settings

import br.com.juniorleme.evolutionx.domain.model.ThemeMode

data class SettingsUiState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val isThemeDialogVisible: Boolean = false,
    val restSoundEnabled: Boolean = false,
    val restVibrationEnabled: Boolean = true,
)
