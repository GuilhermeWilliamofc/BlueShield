package com.blueshield.filter.model

import android.graphics.Color

/**
 * Configuração do filtro de luz azul
 */
data class FilterConfig(
    val enabled: Boolean = false,
    val temperatureKelvin: Int = 3400,
    val intensity: Int = 70,
    val dimming: Int = 20,
    val selectedPresetId: String? = null,
    val autoStart: Boolean = false,
    val shakeFailsafeEnabled: Boolean = true,
    // Agendamento automático
    val scheduleEnabled: Boolean = false,
    val scheduleStartHour: Int = 22,
    val scheduleStartMinute: Int = 0,
    val scheduleEndHour: Int = 7,
    val scheduleEndMinute: Int = 0
) {
    /**
     * Calcula a cor do filtro baseada na temperatura em Kelvin
     */
    fun calculateFilterColor(): Int {
        if (!enabled) return Color.TRANSPARENT
        val alpha = ((intensity.coerceIn(0, 100) / 100f) * 200f).toInt().coerceIn(0, 255)
        if (alpha == 0) return Color.TRANSPARENT
        val (red, green, blue) = kelvinToRgb(temperatureKelvin)
        return Color.argb(alpha, red, green, blue)
    }

    /**
     * Calcula a cor do dimming (camada 2: escurecimento em preto)
     */
    fun calculateDimmingColor(): Int {
        if (!enabled || dimming <= 0) return 0
        val alpha = ((dimming.coerceIn(0, 100) / 100f) * 200f).toInt().coerceIn(0, 255)
        return Color.argb(alpha, 0, 0, 0)
    }

    fun calculateDimmingAlpha(): Float = (dimming / 100f).coerceIn(0f, 1f)

    companion object {
        fun kelvinToRgb(kelvin: Int): Triple<Int, Int, Int> {
            val temp = (kelvin.coerceIn(1000, 6500) / 100.0)
            val r = if (temp <= 66) 255
                    else (329.698727446 * Math.pow(temp - 60, -0.1332047592)).toInt().coerceIn(0, 255)
            val g = if (temp <= 66) (99.4708025861 * Math.log(temp) - 161.1195681661).toInt().coerceIn(0, 255)
                    else (288.1221695283 * Math.pow(temp - 60, -0.0755148492)).toInt().coerceIn(0, 255)
            val b = if (temp >= 66) 255
                    else if (temp <= 19) 0
                    else (138.5177312231 * Math.log(temp - 10) - 305.0447927307).toInt().coerceIn(0, 255)
            return Triple(r, g, b)
        }
    }
}
