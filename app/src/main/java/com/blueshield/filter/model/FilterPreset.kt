package com.blueshield.filter.model

import java.util.UUID

/**
 * Representa um preset de filtro (fixo ou personalizado pelo usuário)
 */
data class FilterPreset(
    val id: String,
    val name: String,
    val description: String,
    val temperatureKelvin: Int,
    val intensity: Int,
    val dimming: Int,
    val isCustom: Boolean = false
) {
    companion object {
        val MOON = FilterPreset(
            id = "moon", name = "Modo Lua", description = "Azul suave noturno",
            temperatureKelvin = 3400, intensity = 70, dimming = 20
        )
        val CANDLE = FilterPreset(
            id = "candle", name = "Modo Vela", description = "Âmbar cintilante",
            temperatureKelvin = 2200, intensity = 85, dimming = 30
        )
        val SUNSET = FilterPreset(
            id = "sunset", name = "Pôr do Sol", description = "Laranja acolhedor",
            temperatureKelvin = 2800, intensity = 75, dimming = 25
        )
        val LAMP = FilterPreset(
            id = "lamp", name = "Lâmpada", description = "Amarelo suave",
            temperatureKelvin = 4000, intensity = 60, dimming = 15
        )
        val READING = FilterPreset(
            id = "reading", name = "Leitura Profunda", description = "Espectro avermelhado",
            temperatureKelvin = 1200, intensity = 95, dimming = 40
        )

        val ALL_PRESETS = listOf(MOON, CANDLE, SUNSET, LAMP, READING)

        fun createCustom(
            name: String,
            temperatureKelvin: Int,
            intensity: Int,
            dimming: Int
        ) = FilterPreset(
            id = "custom_${UUID.randomUUID()}",
            name = name,
            description = "${temperatureKelvin}K · ${intensity}% int.",
            temperatureKelvin = temperatureKelvin,
            intensity = intensity,
            dimming = dimming,
            isCustom = true
        )
    }
}
