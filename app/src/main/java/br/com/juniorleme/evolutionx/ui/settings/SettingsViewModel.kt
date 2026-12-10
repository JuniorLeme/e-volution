package br.com.juniorleme.evolutionx.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import br.com.juniorleme.evolutionx.data.reminder.ReminderScheduler
import br.com.juniorleme.evolutionx.domain.model.ThemeMode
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
    private val reminders: ReminderScheduler,
) : ViewModel() {

    private val isThemeDialogVisible = MutableStateFlow(false)
    private val isReminderDayVisible = MutableStateFlow(false)

    val uiState: StateFlow<SettingsUiState> = combine(
        settingsRepository.themeMode,
        isThemeDialogVisible,
        settingsRepository.restSoundEnabled,
        settingsRepository.restVibrationEnabled,
        settingsRepository.weightReminderEnabled,
        settingsRepository.weightReminderDay,
        isReminderDayVisible,
        settingsRepository.exportReminderEnabled,
    ) { values ->
        SettingsUiState(
            themeMode = values[0] as ThemeMode,
            isThemeDialogVisible = values[1] as Boolean,
            restSoundEnabled = values[2] as Boolean,
            restVibrationEnabled = values[3] as Boolean,
            weightReminderEnabled = values[4] as Boolean,
            weightReminderDay = values[5] as Int,
            isReminderDayDialogVisible = values[6] as Boolean,
            exportReminderEnabled = values[7] as Boolean,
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
            is SettingsUiEvent.WeightReminderChanged -> viewModelScope.launch {
                val day = uiState.value.weightReminderDay
                settingsRepository.setWeightReminder(event.enabled, day)
                reminders.scheduleWeeklyWeight(event.enabled, day)
            }
            is SettingsUiEvent.ExportReminderChanged -> viewModelScope.launch {
                settingsRepository.setExportReminderEnabled(event.enabled)
                reminders.scheduleMonthlyExport(event.enabled)
            }
            SettingsUiEvent.ReminderDayRowClicked -> isReminderDayVisible.value = true
            SettingsUiEvent.ReminderDayDismissed -> isReminderDayVisible.value = false
            is SettingsUiEvent.ReminderDaySelected -> viewModelScope.launch {
                val enabled = uiState.value.weightReminderEnabled
                settingsRepository.setWeightReminder(enabled, event.dayOfWeek)
                reminders.scheduleWeeklyWeight(enabled, event.dayOfWeek)
                isReminderDayVisible.value = false
            }
            is SettingsUiEvent.ThemeSelected -> viewModelScope.launch {
                settingsRepository.setThemeMode(event.mode)
                isThemeDialogVisible.value = false
            }
        }
    }
}
