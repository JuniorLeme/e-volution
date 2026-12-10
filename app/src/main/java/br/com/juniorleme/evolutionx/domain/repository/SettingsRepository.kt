package br.com.juniorleme.evolutionx.domain.repository

import br.com.juniorleme.evolutionx.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>

    suspend fun setThemeMode(mode: ThemeMode)
}
