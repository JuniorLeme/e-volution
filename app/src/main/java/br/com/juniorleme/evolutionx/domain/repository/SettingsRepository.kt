package br.com.juniorleme.evolutionx.domain.repository

import br.com.juniorleme.evolutionx.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val themeMode: Flow<ThemeMode>

    val restSoundEnabled: Flow<Boolean>
    val restVibrationEnabled: Flow<Boolean>

    val weightReminderEnabled: Flow<Boolean>

    /** Dia da semana do lembrete de peso, no padrão ISO (1 = segunda ... 7 = domingo). */
    val weightReminderDay: Flow<Int>

    /** Lembrete mensal para exportar os dados. Desligado por padrão. */
    val exportReminderEnabled: Flow<Boolean>
    suspend fun setExportReminderEnabled(enabled: Boolean)

    suspend fun setWeightReminder(enabled: Boolean, dayOfWeek: Int)

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setRestSoundEnabled(enabled: Boolean)
    suspend fun setRestVibrationEnabled(enabled: Boolean)
}
