package com.blueshield.filter.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.blueshield.filter.R
import com.blueshield.filter.model.FilterPreset
import com.blueshield.filter.ui.MainViewModel
import com.blueshield.filter.ui.components.CustomSwitch
import com.blueshield.filter.ui.components.CustomSlider
import com.blueshield.filter.ui.theme.*

@Composable
fun MainScreen(
    viewModel: MainViewModel,
    onRequestAccessibilityPermission: () -> Unit,
    onOpenXiaomiAutostart: () -> Unit,
    onRequestIgnoreBatteryOptimization: () -> Unit
) {
    val config by viewModel.filterConfig.collectAsState()
    val isAccessibilityEnabled by viewModel.isAccessibilityEnabled.collectAsState()
    val customPresets by viewModel.customPresets.collectAsState()

    var showSavePresetDialog by remember { mutableStateOf(false) }

    if (showSavePresetDialog) {
        SavePresetDialog(
            onDismiss = { showSavePresetDialog = false },
            onSave = { name ->
                viewModel.saveCustomPreset(name)
                showSavePresetDialog = false
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Surface)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // ── Mascote Greeting ────────────────────────────────────────────────────
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(R.drawable.nuvem_feliz),
                    contentDescription = "Mascote feliz",
                    modifier = Modifier.size(60.dp)
                )
                
                Column {
                    Text(
                        text = "Olá! Seus olhos protegidos",
                        style = MaterialTheme.typography.labelLarge,
                        color = Primary
                    )
                    Text(
                        text = "Filtro ativo para uma noite tranquila",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // ── Toggle principal ────────────────────────────────────────────────────
        FilterToggleCard(
            enabled = config.enabled,
            onToggle = {
                if (!isAccessibilityEnabled) {
                    onRequestAccessibilityPermission()
                } else {
                    viewModel.toggleFilter()
                }
            }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ── Banner de Acessibilidade ────────────────────────────────────────────
        if (!isAccessibilityEnabled) {
            AccessibilityBannerCard(onEnableAccessibility = onRequestAccessibilityPermission)
            Spacer(modifier = Modifier.height(16.dp))
        } else {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SurfaceContainerHigh,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check),
                        contentDescription = "Ativo",
                        tint = Primary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = stringResource(R.string.accessibility_status_active),
                        style = MaterialTheme.typography.labelMedium,
                        color = Primary
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        // ── Presets ─────────────────────────────────────────────────────────────
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.presets_title),
                style = MaterialTheme.typography.headlineMedium,
                color = OnSurface
            )
            TextButton(onClick = { showSavePresetDialog = true }) {
                Text("+ Salvar atual", color = Primary, style = MaterialTheme.typography.labelMedium)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Grid fixo
        PresetGrid(
            presets = FilterPreset.ALL_PRESETS,
            selectedPresetId = config.selectedPresetId,
            onPresetSelected = { viewModel.applyPreset(it) }
        )

        // Presets personalizados
        if (customPresets.isNotEmpty()) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "Meus Presets",
                style = MaterialTheme.typography.labelLarge,
                color = OnSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(customPresets) { preset ->
                    CustomPresetCard(
                        preset = preset,
                        isSelected = preset.id == config.selectedPresetId,
                        onSelected = { viewModel.applyPreset(preset) },
                        onDelete = { viewModel.deleteCustomPreset(preset.id) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ── Controles ───────────────────────────────────────────────────────────
        FilterControls(
            temperatureKelvin = config.temperatureKelvin,
            intensity = config.intensity,
            dimming = config.dimming,
            onTemperatureChange = { viewModel.setTemperature(it) },
            onIntensityChange = { viewModel.setIntensity(it) },
            onDimmingChange = { viewModel.setDimming(it) }
        )

        Spacer(modifier = Modifier.height(32.dp))
    }
}

// ════════════════════════════════════════════════════════════════════════════════
//  Toggle Card
// ════════════════════════════════════════════════════════════════════════════════

@Composable
fun FilterToggleCard(enabled: Boolean, onToggle: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.filter_toggle_title), style = MaterialTheme.typography.headlineMedium, color = OnSurface)
                Text(stringResource(R.string.filter_toggle_description), style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(16.dp))
            CustomSwitch(
                checked = enabled,
                onCheckedChange = { onToggle() }
            )
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════════
//  Preset Grid (fixos) - UMA POR LINHA conforme preview.html
// ════════════════════════════════════════════════════════════════════════════════

@Composable
fun PresetGrid(
    presets: List<FilterPreset>,
    selectedPresetId: String?,
    onPresetSelected: (FilterPreset) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        presets.forEach { preset ->
            PresetCard(
                preset = preset,
                isSelected = preset.id == selectedPresetId,
                onSelected = { onPresetSelected(preset) },
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun PresetCard(preset: FilterPreset, isSelected: Boolean, onSelected: () -> Unit, modifier: Modifier = Modifier) {
    val visualConfig = PresetConfigs.get(preset)  // Passa o preset completo, não apenas o ID
    
    Card(
        modifier = modifier.clickable { onSelected() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) SurfaceContainerHigh else SurfaceContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ícone do preset - container 56dp, raio 16dp
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(16.dp),
                color = visualConfig.iconBackgroundColor
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Icon(
                        painter = painterResource(visualConfig.iconRes),
                        contentDescription = preset.name,
                        tint = visualConfig.iconTint,
                        modifier = Modifier.size(32.dp)
                    )
                }
            }
            
            // Info do preset
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = preset.name,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,  // 700
                        color = OnSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    // Badge "Anti-Insônia" apenas no preset Leitura
                    if (visualConfig.showAntiBadge) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = androidx.compose.ui.graphics.Color(0x33FFB4AB)  // rgba(255,180,171,0.2)
                        ) {
                            Text(
                                text = "Anti-Insônia",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,  // 800
                                color = Error,  // #FFB4AB
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = preset.description,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,  // 600
                    color = OnSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                // Texto exato da temperatura com · Rótulo
                Text(
                    text = visualConfig.temperatureLabel,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,  // 800
                    color = Tertiary  // #F5C80C
                )
            }
            
            // Check badge - SEMPRE presente (visível no selecionado, cinza nos demais)
            Surface(
                modifier = Modifier.size(24.dp),
                shape = CircleShape,
                color = if (isSelected) Primary else SurfaceContainerHighest  // #FFC174 ou #312F5F
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (isSelected) {
                        Icon(
                            painter = painterResource(R.drawable.ic_check),
                            contentDescription = "Selecionado",
                            tint = OnPrimary,  // #472A00
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    // ✓ transparente quando não selecionado (apenas o círculo cinza aparece)
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════════
//  Preset personalizado card (LazyRow)
// ════════════════════════════════════════════════════════════════════════════════

@Composable
fun CustomPresetCard(
    preset: FilterPreset,
    isSelected: Boolean,
    onSelected: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.width(140.dp).clickable { onSelected() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = if (isSelected) SurfaceContainerHigh else SurfaceContainer)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = preset.name,
                    style = MaterialTheme.typography.labelLarge,
                    color = OnSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1
                )
                Box(
                    modifier = Modifier.size(20.dp).clip(CircleShape).background(SurfaceContainerHighest).clickable { onDelete() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = "Deletar",
                        tint = OnSurfaceVariant,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("${preset.temperatureKelvin}K", style = MaterialTheme.typography.labelSmall, color = Tertiary)
            Text("Int: ${preset.intensity}%  Dim: ${preset.dimming}%", style = MaterialTheme.typography.labelSmall, color = OnSurfaceVariant)
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════════
//  Dialog para salvar preset
// ════════════════════════════════════════════════════════════════════════════════

@Composable
fun SavePresetDialog(onDismiss: () -> Unit, onSave: (String) -> Unit) {
    var name by remember { mutableStateOf("") }
    Dialog(onDismissRequest = onDismiss) {
        Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = SurfaceContainer)) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text("Salvar preset", style = MaterialTheme.typography.titleMedium, color = OnSurface, fontWeight = FontWeight.Bold)
                Text(
                    "As configurações atuais (temperatura, intensidade e atenuação) serão salvas.",
                    style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nome do preset") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onDismiss) { Text("Cancelar") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = { onSave(name) },
                        enabled = name.isNotBlank(),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                    ) { Text("Salvar", color = OnPrimary) }
                }
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════════════
//  Controles de filtro
// ════════════════════════════════════════════════════════════════════════════════

@Composable
fun FilterControls(
    temperatureKelvin: Int, intensity: Int, dimming: Int,
    onTemperatureChange: (Int) -> Unit, onIntensityChange: (Int) -> Unit, onDimmingChange: (Int) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        CustomSlider(
            title = stringResource(R.string.temperature_title),
            description = stringResource(R.string.temperature_desc),
            value = temperatureKelvin.toFloat(),
            valueRange = 1000f..5000f,
            steps = 39,
            onValueChange = { onTemperatureChange(it.toInt()) },
            valueLabel = "$temperatureKelvin K",
            iconRes = R.drawable.ic_thermostat,
            iconTint = Primary,  // #FFC174
            valueTint = Primary,
            gradientColors = listOf(PrimaryContainer, Primary)
        )
        
        CustomSlider(
            title = stringResource(R.string.dimming_title),
            description = stringResource(R.string.dimming_desc),
            value = dimming.toFloat(),
            valueRange = 0f..100f,
            steps = 19,
            onValueChange = { onDimmingChange(it.toInt()) },
            valueLabel = "$dimming%",
            iconRes = R.drawable.ic_brightness_medium,
            iconTint = Primary,  // #FFC174 (corrigido de Tertiary)
            valueTint = Tertiary,
            gradientColors = listOf(TertiaryContainer, Tertiary)
        )
    }
}

// ════════════════════════════════════════════════════════════════════════════════
//  Cards de suporte
// ════════════════════════════════════════════════════════════════════════════════

@Composable
fun AccessibilityBannerCard(onEnableAccessibility: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), colors = CardDefaults.cardColors(containerColor = SurfaceContainerHigh)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(
                    painter = painterResource(R.drawable.ic_warning),
                    contentDescription = "Aviso",
                    tint = Tertiary,
                    modifier = Modifier.size(24.dp)
                )
                Text(stringResource(R.string.accessibility_card_title), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = Tertiary)
            }
            Text(stringResource(R.string.accessibility_card_desc), style = MaterialTheme.typography.bodySmall, color = OnSurfaceVariant)
            Button(onClick = onEnableAccessibility, colors = ButtonDefaults.buttonColors(containerColor = Primary), modifier = Modifier.fillMaxWidth()) {
                Text(stringResource(R.string.accessibility_btn_enable), color = OnPrimary)
            }
        }
    }
}
