package br.com.juniorleme.evolutionx.domain.repository

import br.com.juniorleme.evolutionx.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>

    val restSoundEnabled: Flow<Boolean>
    val restVibrationEnabled: Flow<Boolean>

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setRestSoundEnabled(enabled: Boolean)
    suspend fun setRestVibrationEnabled(enabled: Boolean)
}
