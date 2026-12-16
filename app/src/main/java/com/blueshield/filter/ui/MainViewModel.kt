package com.blueshield.filter.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.blueshield.filter.data.FilterPreferences
import com.blueshield.filter.model.FilterConfig
import com.blueshield.filter.model.FilterPreset
import com.blueshield.filter.service.FilterScheduleManager
import com.blueshield.filter.service.FilterService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel principal do aplicativo
 */
class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val preferences = FilterPreferences(application)

    // ─── Estado de permissão de acessibilidade ───────────────────────────────────
    private val _isAccessibilityEnabled = MutableStateFlow(false)
    val isAccessibilityEnabled: StateFlow<Boolean> = _isAccessibilityEnabled

    fun updateAccessibilityStatus(isEnabled: Boolean) {
        _isAccessibilityEnabled.value = isEnabled
    }

    // ─── Configuração do filtro ──────────────────────────────────────────────────
    val filterConfig: StateFlow<FilterConfig> = preferences.filterConfigFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FilterConfig())

    // ─── Presets personalizados ──────────────────────────────────────────────────
    val customPresets: StateFlow<List<FilterPreset>> = preferences.customPresetsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // ─── Toggle do filtro ────────────────────────────────────────────────────────
    fun toggleFilter() {
        viewModelScope.launch {
            val current = filterConfig.value
            val newEnabled = !current.enabled
            preferences.setEnabled(newEnabled)
            if (newEnabled) FilterService.startFilter(getApplication())
            else FilterService.stopFilter(getApplication())
        }
    }

    // ─── Sliders ─────────────────────────────────────────────────────────────────
    fun setTemperature(kelvin: Int) {
        viewModelScope.launch {
            preferences.setTemperature(kelvin)
            preferences.setPreset(null)
            if (filterConfig.value.enabled) FilterService.updateFilter(getApplication())
        }
    }

    fun setIntensity(intensity: Int) {
        viewModelScope.launch {
            preferences.setIntensity(intensity)
            preferences.setPreset(null)
            if (filterConfig.value.enabled) FilterService.updateFilter(getApplication())
        }
    }

    fun setDimming(dimming: Int) {
        viewModelScope.launch {
            preferences.setDimming(dimming)
            preferences.setPreset(null)
            if (filterConfig.value.enabled) FilterService.updateFilter(getApplication())
        }
    }

    // ─── Presets fixos ───────────────────────────────────────────────────────────
    fun applyPreset(preset: FilterPreset) {
        viewModelScope.launch {
            val newConfig = filterConfig.value.copy(
                temperatureKelvin = preset.temperatureKelvin,
                intensity = preset.intensity,
                dimming = preset.dimming,
                selectedPresetId = preset.id
            )
            preferences.updateConfig(newConfig)
            if (filterConfig.value.enabled) FilterService.updateFilter(getApplication())
        }
    }

    // ─── Presets personalizados ──────────────────────────────────────────────────
    fun saveCustomPreset(name: String) {
        viewModelScope.launch {
            val current = filterConfig.value
            val preset = FilterPreset.createCustom(
                name = name.trim().ifEmpty { "Meu Preset" },
                temperatureKelvin = current.temperatureKelvin,
                intensity = current.intensity,
                dimming = current.dimming
            )
            preferences.saveCustomPreset(preset)
            preferences.setPreset(preset.id)
        }
    }

    fun deleteCustomPreset(presetId: String) {
        viewModelScope.launch {
            preferences.deleteCustomPreset(presetId)
            if (filterConfig.value.selectedPresetId == presetId) {
                preferences.setPreset(null)
            }
        }
    }

    // ─── Configurações gerais ────────────────────────────────────────────────────
    fun setAutoStart(enabled: Boolean) {
        viewModelScope.launch { preferences.setAutoStart(enabled) }
    }

    fun setShakeFailsafe(enabled: Boolean) {
        viewModelScope.launch { preferences.setShakeFailsafe(enabled) }
    }

    // ─── Agendamento ─────────────────────────────────────────────────────────────
    fun setScheduleEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferences.setScheduleEnabled(enabled)
            val config = filterConfig.value.copy(scheduleEnabled = enabled)
            if (enabled) {
                FilterScheduleManager.scheduleAlarms(getApplication(), config)
            } else {
                FilterScheduleManager.cancelAlarms(getApplication())
            }
        }
    }

    fun setScheduleStart(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferences.setScheduleStart(hour, minute)
            val config = filterConfig.value.copy(scheduleStartHour = hour, scheduleStartMinute = minute)
            if (config.scheduleEnabled) FilterScheduleManager.scheduleAlarms(getApplication(), config)
        }
    }

    fun setScheduleEnd(hour: Int, minute: Int) {
        viewModelScope.launch {
            preferences.setScheduleEnd(hour, minute)
            val config = filterConfig.value.copy(scheduleEndHour = hour, scheduleEndMinute = minute)
            if (config.scheduleEnabled) FilterScheduleManager.scheduleAlarms(getApplication(), config)
        }
    }
}
