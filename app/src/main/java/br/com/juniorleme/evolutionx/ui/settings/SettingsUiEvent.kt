package br.com.juniorleme.evolutionx.ui.settings

import br.com.juniorleme.evolutionx.domain.model.ThemeMode

sealed interface SettingsUiEvent {
    data object ThemeRowClicked : SettingsUiEvent

    data object ThemeDialogDismissed : SettingsUiEvent

    data class ThemeSelected(val mode: ThemeMode) : SettingsUiEvent

    data class RestSoundChanged(val enabled: Boolean) : SettingsUiEvent

    data class RestVibrationChanged(val enabled: Boolean) : SettingsUiEvent
}
