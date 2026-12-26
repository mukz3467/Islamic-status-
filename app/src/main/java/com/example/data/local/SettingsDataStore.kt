package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AmbientSound
import com.example.data.model.ExportResolution
import com.example.data.model.LanguageMode
import com.example.data.model.UserSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.noorSettingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "noor_settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val DEFAULT_LANGUAGE = stringPreferencesKey("default_language")
        val DEFAULT_DURATION = intPreferencesKey("default_duration")
        val DEFAULT_RESOLUTION = stringPreferencesKey("default_resolution")
        val DEFAULT_FPS = intPreferencesKey("default_fps")
        val DEFAULT_WATERMARK = booleanPreferencesKey("default_watermark")
        val DEFAULT_WATERMARK_TEXT = stringPreferencesKey("default_watermark_text")
        val LOW_RAM_MODE = booleanPreferencesKey("low_ram_mode")
        val DEFAULT_AMBIENT_SOUND = stringPreferencesKey("default_ambient_sound")
    }

    val settingsFlow: Flow<UserSettings> = context.noorSettingsDataStore.data.map { prefs ->
        UserSettings(
            defaultLanguage = prefs[Keys.DEFAULT_LANGUAGE]
                ?.let { runCatching { LanguageMode.valueOf(it) }.getOrNull() }
                ?: LanguageMode.ARABIC_ENGLISH,
            defaultDurationSeconds = prefs[Keys.DEFAULT_DURATION] ?: 15,
            defaultResolution = prefs[Keys.DEFAULT_RESOLUTION]
                ?.let { runCatching { ExportResolution.valueOf(it) }.getOrNull() }
                ?: ExportResolution.HD_720P,
            defaultFps = prefs[Keys.DEFAULT_FPS] ?: 30,
            defaultWatermarkEnabled = prefs[Keys.DEFAULT_WATERMARK] ?: true,
            defaultWatermarkText = prefs[Keys.DEFAULT_WATERMARK_TEXT] ?: "NoorVideo",
            lowRamMode = prefs[Keys.LOW_RAM_MODE] ?: false,
            defaultAmbientSound = prefs[Keys.DEFAULT_AMBIENT_SOUND]
                ?.let { runCatching { AmbientSound.valueOf(it) }.getOrNull() }
                ?: AmbientSound.RAIN
        )
    }

    suspend fun updateSettings(transform: (UserSettings) -> UserSettings) {
        context.noorSettingsDataStore.edit { prefs ->
            val current = UserSettings(
                defaultLanguage = prefs[Keys.DEFAULT_LANGUAGE]
                    ?.let { runCatching { LanguageMode.valueOf(it) }.getOrNull() }
                    ?: LanguageMode.ARABIC_ENGLISH,
                defaultDurationSeconds = prefs[Keys.DEFAULT_DURATION] ?: 15,
                defaultResolution = prefs[Keys.DEFAULT_RESOLUTION]
                    ?.let { runCatching { ExportResolution.valueOf(it) }.getOrNull() }
                    ?: ExportResolution.HD_720P,
                defaultFps = prefs[Keys.DEFAULT_FPS] ?: 30,
                defaultWatermarkEnabled = prefs[Keys.DEFAULT_WATERMARK] ?: true,
                defaultWatermarkText = prefs[Keys.DEFAULT_WATERMARK_TEXT] ?: "NoorVideo",
                lowRamMode = prefs[Keys.LOW_RAM_MODE] ?: false,
                defaultAmbientSound = prefs[Keys.DEFAULT_AMBIENT_SOUND]
                    ?.let { runCatching { AmbientSound.valueOf(it) }.getOrNull() }
                    ?: AmbientSound.RAIN
            )
            val updated = transform(current)
            prefs[Keys.DEFAULT_LANGUAGE] = updated.defaultLanguage.name
            prefs[Keys.DEFAULT_DURATION] = updated.defaultDurationSeconds
            prefs[Keys.DEFAULT_RESOLUTION] = updated.defaultResolution.name
            prefs[Keys.DEFAULT_FPS] = updated.defaultFps
            prefs[Keys.DEFAULT_WATERMARK] = updated.defaultWatermarkEnabled
            prefs[Keys.DEFAULT_WATERMARK_TEXT] = updated.defaultWatermarkText.trim().ifEmpty { "NoorVideo" }
            prefs[Keys.LOW_RAM_MODE] = updated.lowRamMode
            prefs[Keys.DEFAULT_AMBIENT_SOUND] = updated.defaultAmbientSound.name
        }
    }
}
