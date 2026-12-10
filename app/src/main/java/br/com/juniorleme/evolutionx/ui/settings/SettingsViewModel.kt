package br.com.juniorleme.evolutionx.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val isThemeDialogVisible = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.themeMode,
        isThemeDialogVisible,
        settingsRepository.restSoundEnabled,
        settingsRepository.restVibrationEnabled,
    ) { mode, dialogVisible, sound, vibration ->
        SettingsUiState(
            themeMode = mode,
            isThemeDialogVisible = dialogVisible,
            restSoundEnabled = sound,
            restVibrationEnabled = vibration,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun onEvent(event: SettingsUiEvent) {
        when (event) {
            SettingsUiEvent.ThemeRowClicked -> isThemeDialogVisible.value = true
            SettingsUiEvent.ThemeDialogDismissed -> isThemeDialogVisible.value = false
            is SettingsUiEvent.RestSoundChanged ->
                viewModelScope.launch { settingsRepository.setRestSoundEnabled(event.enabled) }
            is SettingsUiEvent.RestVibrationChanged ->
                viewModelScope.launch { settingsRepository.setRestVibrationEnabled(event.enabled) }
            is SettingsUiEvent.ThemeSelected -> viewModelScope.launch {
                settingsRepository.setThemeMode(event.mode)
                isThemeDialogVisible.value = false
            }
        }
    }
}
