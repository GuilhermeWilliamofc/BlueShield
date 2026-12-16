package com.blueshield.filter.ui.theme

import androidx.compose.ui.graphics.Color
import com.blueshield.filter.R
import com.blueshield.filter.model.FilterPreset

/**
 * Configuração visual centralizada para cada preset.
 * Mapeamento 1:1 com os IDs do FilterPreset companion object.
 */
data class PresetVisualConfig(
    val iconRes: Int,
    val iconTint: Color,
    val iconBackgroundColor: Color,
    val temperatureLabel: String,
    val showAntiBadge: Boolean = false
)

object PresetConfigs {
    private val configs = mapOf(
        "moon" to PresetVisualConfig(
            iconRes = R.drawable.ic_bedtime,
            iconTint = Primary,                      // #FFC174
            iconBackgroundColor = Color.Transparent,  // SEM fundo, como no preview.html
            temperatureLabel = "3400K · Equilibrado"
        ),
        "candle" to PresetVisualConfig(
            iconRes = R.drawable.ic_local_fire_department,
            iconTint = PrimaryContainer,             // #F59E0B
            iconBackgroundColor = SurfaceContainerLow,  // #181445
            temperatureLabel = "2200K · Relax total"
        ),
        "sunset" to PresetVisualConfig(
            iconRes = R.drawable.ic_wb_twilight,
            iconTint = Tertiary,                     // #F5C80C
            iconBackgroundColor = SurfaceContainerLow,  // #181445
            temperatureLabel = "2800K · Fim de tarde"
        ),
        "lamp" to PresetVisualConfig(
            iconRes = R.drawable.ic_lightbulb,
            iconTint = Secondary,                    // #4EDEA3
            iconBackgroundColor = SurfaceContainerLow,  // #181445
            temperatureLabel = "4000K · Produtivo"
        ),
        "reading" to PresetVisualConfig(
            iconRes = R.drawable.ic_menu_book,
            iconTint = Error,                        // #FFB4AB
            iconBackgroundColor = androidx.compose.ui.graphics.Color(0x4D930010),  // rgba(147,0,10,0.3)
            temperatureLabel = "1200K · Máxima proteção",
            showAntiBadge = true
        )
    )

    /**
     * Retorna a configuração visual para um preset.
     * Para presets customizados (não encontrados no mapa), retorna uma configuração padrão.
     */
    fun get(preset: FilterPreset): PresetVisualConfig {
        // Se encontrado no mapa, retorna
        configs[preset.id]?.let { return it }
        
        // Se não encontrado (preset customizado), retorna configuração genérica
        return PresetVisualConfig(
            iconRes = R.drawable.ic_thermostat,
            iconTint = Primary,                      // #FFC174
            iconBackgroundColor = SurfaceContainerLow,  // #181445
            temperatureLabel = "${preset.temperatureKelvin}K · Personalizado"
        )
    }
}
