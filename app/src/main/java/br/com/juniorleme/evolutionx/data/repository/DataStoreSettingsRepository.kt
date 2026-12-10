package br.com.juniorleme.evolutionx.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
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
    }
}
