package br.com.juniorleme.evolutionx.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import br.com.juniorleme.evolutionx.domain.model.ThemeMode
import br.com.juniorleme.evolutionx.domain.repository.SettingsRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class DataStoreSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val themeMode: Flow<ThemeMode> = dataStore.data.map { preferences ->
        ThemeMode.fromStorageKey(preferences[THEME_MODE_KEY])
    }

    override val restSoundEnabled: Flow<Boolean> = dataStore.data.map { it[REST_SOUND_KEY] ?: false }
    override val restVibrationEnabled: Flow<Boolean> = dataStore.data.map { it[REST_VIBRATION_KEY] ?: true }

    override val weightReminderEnabled: Flow<Boolean> = dataStore.data.map { it[WEIGHT_REMINDER_KEY] ?: false }
    override val weightReminderDay: Flow<Int> = dataStore.data.map { it[WEIGHT_REMINDER_DAY_KEY] ?: 1 }

    override val exportReminderEnabled: Flow<Boolean> = dataStore.data.map { it[EXPORT_REMINDER_KEY] ?: false }

    override suspend fun setExportReminderEnabled(enabled: Boolean) {
        dataStore.edit { it[EXPORT_REMINDER_KEY] = enabled }
    }

    override suspend fun setWeightReminder(enabled: Boolean, dayOfWeek: Int) {
        dataStore.edit {
            it[WEIGHT_REMINDER_KEY] = enabled
            it[WEIGHT_REMINDER_DAY_KEY] = dayOfWeek.coerceIn(1, 7)
        }
    }

    override suspend fun setRestSoundEnabled(enabled: Boolean) {
        dataStore.edit { it[REST_SOUND_KEY] = enabled }
    }

    override suspend fun setRestVibrationEnabled(enabled: Boolean) {
        dataStore.edit { it[REST_VIBRATION_KEY] = enabled }
    }

    override suspend fun setThemeMode(mode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[THEME_MODE_KEY] = mode.storageKey
        }
    }

    private companion object {
        val THEME_MODE_KEY = stringPreferencesKey("theme_mode")
        val REST_SOUND_KEY = booleanPreferencesKey("rest_sound")
        val REST_VIBRATION_KEY = booleanPreferencesKey("rest_vibration")
        val WEIGHT_REMINDER_KEY = booleanPreferencesKey("weight_reminder")
        val EXPORT_REMINDER_KEY = booleanPreferencesKey("export_reminder")
        val WEIGHT_REMINDER_DAY_KEY = intPreferencesKey("weight_reminder_day")
    }
}
