package com.rsp.vokalmix.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.vocalDataStore by preferencesDataStore(name = "rsp_vokalmix_prefs")

class VocalPreferences(private val context: Context) {
    companion object {
        val KEY_GLUE = floatPreferencesKey("setting_glue")
        val KEY_DUCKING = floatPreferencesKey("setting_ducking")
        val KEY_VOCAL_CENTER = floatPreferencesKey("setting_vocal_center")
        val KEY_REVERB_LR = floatPreferencesKey("setting_reverb_lr")
        val KEY_WIDTH = floatPreferencesKey("setting_width")
        val KEY_ACTIVE_PRESET = stringPreferencesKey("active_preset")
        val KEY_FX_STATE = stringPreferencesKey("fx_state_map") // comma-separated active FX
    }

    val settingsFlow: Flow<VocalSettings> = context.vocalDataStore.data.map { prefs ->
        VocalSettings(
            glue = prefs[KEY_GLUE] ?: 0.5f,
            ducking = prefs[KEY_DUCKING] ?: 0.3f,
            vocalCenter = prefs[KEY_VOCAL_CENTER] ?: 0.8f,
            reverbLr = prefs[KEY_REVERB_LR] ?: 0.5f,
            width = prefs[KEY_WIDTH] ?: 0.7f,
            activePreset = prefs[KEY_ACTIVE_PRESET] ?: "Default Studio",
            fxState = prefs[KEY_FX_STATE] ?: "REVERB,BASS"
        )
    }

    suspend fun saveSettings(settings: VocalSettings) {
        context.vocalDataStore.edit { prefs ->
            prefs[KEY_GLUE] = settings.glue
            prefs[KEY_DUCKING] = settings.ducking
            prefs[KEY_VOCAL_CENTER] = settings.vocalCenter
            prefs[KEY_REVERB_LR] = settings.reverbLr
            prefs[KEY_WIDTH] = settings.width
            prefs[KEY_ACTIVE_PRESET] = settings.activePreset
            prefs[KEY_FX_STATE] = settings.fxState
        }
    }
}

data class VocalSettings(
    val glue: Float = 0.5f,
    val ducking: Float = 0.3f,
    val vocalCenter: Float = 0.8f,
    val reverbLr: Float = 0.5f,
    val width: Float = 0.7f,
    val activePreset: String = "Default Studio",
    val fxState: String = "REVERB,BASS"
)
