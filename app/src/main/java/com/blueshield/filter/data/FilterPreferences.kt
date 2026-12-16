package com.blueshield.filter.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.blueshield.filter.model.FilterConfig
import com.blueshield.filter.model.FilterPreset
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import org.json.JSONObject

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "filter_settings")

/**
 * Repositório para gerenciar as preferências do filtro
 */
class FilterPreferences(private val context: Context) {

    private val dataStore = context.dataStore

    companion object {
        private val KEY_ENABLED = booleanPreferencesKey("filter_enabled")
        private val KEY_TEMPERATURE = intPreferencesKey("temperature_kelvin")
        private val KEY_INTENSITY = intPreferencesKey("intensity")
        private val KEY_DIMMING = intPreferencesKey("dimming")
        private val KEY_PRESET = stringPreferencesKey("selected_preset")
        private val KEY_AUTO_START = booleanPreferencesKey("auto_start")
        private val KEY_SHAKE_FAILSAFE = booleanPreferencesKey("shake_failsafe_enabled")
        private val KEY_CUSTOM_PRESETS = stringPreferencesKey("custom_presets_json")

        // Agendamento automático
        private val KEY_SCHEDULE_ENABLED = booleanPreferencesKey("schedule_enabled")
        private val KEY_SCHEDULE_START_HOUR = intPreferencesKey("schedule_start_hour")
        private val KEY_SCHEDULE_START_MINUTE = intPreferencesKey("schedule_start_minute")
        private val KEY_SCHEDULE_END_HOUR = intPreferencesKey("schedule_end_hour")
        private val KEY_SCHEDULE_END_MINUTE = intPreferencesKey("schedule_end_minute")
    }

    /**
     * Flow com a configuração atual do filtro
     */
    val filterConfigFlow: Flow<FilterConfig> = dataStore.data.map { preferences ->
        FilterConfig(
            enabled = preferences[KEY_ENABLED] ?: false,
            temperatureKelvin = preferences[KEY_TEMPERATURE] ?: 3400,
            intensity = preferences[KEY_INTENSITY] ?: 70,
            dimming = preferences[KEY_DIMMING] ?: 20,
            selectedPresetId = preferences[KEY_PRESET],
            autoStart = preferences[KEY_AUTO_START] ?: false,
            shakeFailsafeEnabled = preferences[KEY_SHAKE_FAILSAFE] ?: true,
            scheduleEnabled = preferences[KEY_SCHEDULE_ENABLED] ?: false,
            scheduleStartHour = preferences[KEY_SCHEDULE_START_HOUR] ?: 22,
            scheduleStartMinute = preferences[KEY_SCHEDULE_START_MINUTE] ?: 0,
            scheduleEndHour = preferences[KEY_SCHEDULE_END_HOUR] ?: 7,
            scheduleEndMinute = preferences[KEY_SCHEDULE_END_MINUTE] ?: 0
        )
    }

    /**
     * Flow com os presets personalizados do usuário
     */
    val customPresetsFlow: Flow<List<FilterPreset>> = dataStore.data.map { preferences ->
        val json = preferences[KEY_CUSTOM_PRESETS] ?: "[]"
        parseCustomPresets(json)
    }

    /**
     * Atualiza a configuração do filtro
     */
    suspend fun updateConfig(config: FilterConfig) {
        dataStore.edit { preferences ->
            preferences[KEY_ENABLED] = config.enabled
            preferences[KEY_TEMPERATURE] = config.temperatureKelvin
            preferences[KEY_INTENSITY] = config.intensity
            preferences[KEY_DIMMING] = config.dimming
            config.selectedPresetId?.let { preferences[KEY_PRESET] = it }
            preferences[KEY_AUTO_START] = config.autoStart
            preferences[KEY_SHAKE_FAILSAFE] = config.shakeFailsafeEnabled
            preferences[KEY_SCHEDULE_ENABLED] = config.scheduleEnabled
            preferences[KEY_SCHEDULE_START_HOUR] = config.scheduleStartHour
            preferences[KEY_SCHEDULE_START_MINUTE] = config.scheduleStartMinute
            preferences[KEY_SCHEDULE_END_HOUR] = config.scheduleEndHour
            preferences[KEY_SCHEDULE_END_MINUTE] = config.scheduleEndMinute
        }
    }

    suspend fun setEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_ENABLED] = enabled }
    }

    suspend fun setTemperature(kelvin: Int) {
        dataStore.edit { it[KEY_TEMPERATURE] = kelvin }
    }

    suspend fun setIntensity(intensity: Int) {
        dataStore.edit { it[KEY_INTENSITY] = intensity.coerceIn(0, 100) }
    }

    suspend fun setDimming(dimming: Int) {
        dataStore.edit { it[KEY_DIMMING] = dimming.coerceIn(0, 100) }
    }

    suspend fun setPreset(presetId: String?) {
        dataStore.edit { preferences ->
            if (presetId != null) preferences[KEY_PRESET] = presetId
            else preferences.remove(KEY_PRESET)
        }
    }

    suspend fun setAutoStart(autoStart: Boolean) {
        dataStore.edit { it[KEY_AUTO_START] = autoStart }
    }

    suspend fun setShakeFailsafe(enabled: Boolean) {
        dataStore.edit { it[KEY_SHAKE_FAILSAFE] = enabled }
    }

    // ─── Agendamento ────────────────────────────────────────────────────────────

    suspend fun setScheduleEnabled(enabled: Boolean) {
        dataStore.edit { it[KEY_SCHEDULE_ENABLED] = enabled }
    }

    suspend fun setScheduleStart(hour: Int, minute: Int) {
        dataStore.edit {
            it[KEY_SCHEDULE_START_HOUR] = hour
            it[KEY_SCHEDULE_START_MINUTE] = minute
        }
    }

    suspend fun setScheduleEnd(hour: Int, minute: Int) {
        dataStore.edit {
            it[KEY_SCHEDULE_END_HOUR] = hour
            it[KEY_SCHEDULE_END_MINUTE] = minute
        }
    }

    // ─── Presets personalizados ──────────────────────────────────────────────────

    suspend fun saveCustomPreset(preset: FilterPreset) {
        dataStore.edit { preferences ->
            val current = parseCustomPresets(preferences[KEY_CUSTOM_PRESETS] ?: "[]").toMutableList()
            current.removeAll { it.id == preset.id }
            current.add(preset)
            preferences[KEY_CUSTOM_PRESETS] = serializeCustomPresets(current)
        }
    }

    suspend fun deleteCustomPreset(presetId: String) {
        dataStore.edit { preferences ->
            val current = parseCustomPresets(preferences[KEY_CUSTOM_PRESETS] ?: "[]").toMutableList()
            current.removeAll { it.id == presetId }
            preferences[KEY_CUSTOM_PRESETS] = serializeCustomPresets(current)
        }
    }

    private fun parseCustomPresets(json: String): List<FilterPreset> {
        return try {
            val arr = JSONArray(json)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                FilterPreset(
                    id = obj.getString("id"),
                    name = obj.getString("name"),
                    description = obj.optString("description", ""),
                    temperatureKelvin = obj.getInt("temperatureKelvin"),
                    intensity = obj.getInt("intensity"),
                    dimming = obj.getInt("dimming"),
                    isCustom = true
                )
            }
        } catch (e: Exception) {
            emptyList()
        }
    }

    private fun serializeCustomPresets(presets: List<FilterPreset>): String {
        val arr = JSONArray()
        presets.forEach { p ->
            arr.put(JSONObject().apply {
                put("id", p.id)
                put("name", p.name)
                put("description", p.description)
                put("temperatureKelvin", p.temperatureKelvin)
                put("intensity", p.intensity)
                put("dimming", p.dimming)
            })
        }
        return arr.toString()
    }
}
