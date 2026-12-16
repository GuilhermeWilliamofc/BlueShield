package com.blueshield.filter.ui.screen

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.blueshield.filter.R
import com.blueshield.filter.service.FilterScheduleManager
import com.blueshield.filter.ui.MainViewModel
import com.blueshield.filter.ui.components.CustomSwitch
import com.blueshield.filter.ui.theme.*
import kotlinx.coroutines.launch
import java.util.Calendar

@Composable
fun ScheduleScreen(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val config by viewModel.filterConfig.collectAsState()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    
    var showStartTimePicker by remember { mutableStateOf(false) }
    var showEndTimePicker by remember { mutableStateOf(false) }
    
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        
        // Título
        Text(
            text = "Agendamento",
            style = MaterialTheme.typography.displayLarge,
            color = OnSurface
        )
        
        Text(
            text = "Configure quando o filtro deve ativar automaticamente",
            style = MaterialTheme.typography.bodySmall,
            color = OnSurfaceVariant,
            modifier = Modifier.padding(top = 8.dp, bottom = 24.dp)
        )
        
        // Mascote
        Image(
            painter = painterResource(R.drawable.nuvem_dormindo),
            contentDescription = "Mascote dormindo",
            modifier = Modifier
                .size(80.dp)
                .align(Alignment.CenterHorizontally)
        )
        
        Spacer(modifier = Modifier.height(20.dp))
        
        // Ritmo Circadiano Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = SecondaryContainer.copy(alpha = 0.2f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                painter = painterResource(R.drawable.ic_routine),
                                contentDescription = "Ritmo Circadiano",
                                tint = Secondary,
                                modifier = Modifier.size(32.dp)
                            )
                        }
                    }
                    
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Ritmo Circadiano",
                                style = MaterialTheme.typography.headlineMedium,
                                color = OnSurface
                            )
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Secondary.copy(alpha = 0.2f)
                            ) {
                                Text(
                                    text = "Auto",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Secondary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Text(
                            text = "Calibra o filtro conforme o pôr do sol local",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                }
                
                CustomSwitch(
                    checked = config.autoStart,
                    onCheckedChange = { viewModel.setAutoStart(it) }
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        // Agendamento Manual Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainer)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Agendamento Manual",
                            style = MaterialTheme.typography.headlineMedium,
                            color = OnSurface
                        )
                        Text(
                            text = "Defina horários específicos",
                            style = MaterialTheme.typography.bodySmall,
                            color = OnSurfaceVariant
                        )
                    }
                    
                    CustomSwitch(
                        checked = config.scheduleEnabled,
                        onCheckedChange = { viewModel.setScheduleEnabled(it) }
                    )
                }
                
                if (config.scheduleEnabled) {
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Botão Ligar
                        Button(
                            onClick = { showStartTimePicker = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SurfaceContainerHighest
                            )
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_bedtime),
                                contentDescription = "Ligar",
                                tint = Tertiary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Ligar ${String.format("%02d:%02d", config.scheduleStartHour, config.scheduleStartMinute)}",
                                color = OnSurface,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                        
                        // Botão Desligar
                        Button(
                            onClick = { showEndTimePicker = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SurfaceContainerHighest
                            )
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_wb_sunny),
                                contentDescription = "Desligar",
                                tint = Primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Desligar ${String.format("%02d:%02d", config.scheduleEndHour, config.scheduleEndMinute)}",
                                color = OnSurface,
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        // Info Card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = SurfaceContainerLow)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    modifier = Modifier.size(40.dp),
                    shape = RoundedCornerShape(999.dp),
                    color = SurfaceContainerHighest
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            painter = painterResource(R.drawable.ic_info),
                            contentDescription = "Info",
                            tint = Primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                
                Column {
                    Text(
                        text = "Sobre o modo automático",
                        style = MaterialTheme.typography.labelLarge,
                        color = OnSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "O modo circadiano ajusta automaticamente a temperatura do filtro baseado no nascer e pôr do sol da sua localização, ajudando a regular naturalmente a produção de melatonina.",
                        style = MaterialTheme.typography.bodySmall,
                        color = OnSurfaceVariant
                    )
                }
            }
        }
        
        Spacer(modifier = Modifier.height(32.dp))
    }
    
    // TimePicker Dialog para horário de início
    if (showStartTimePicker) {
        TimePickerDialog(
            initialHour = config.scheduleStartHour,
            initialMinute = config.scheduleStartMinute,
            onDismiss = { showStartTimePicker = false },
            onConfirm = { hour, minute ->
                scope.launch {
                    viewModel.setScheduleStart(hour, minute)
                    if (config.scheduleEnabled) {
                        FilterScheduleManager.scheduleAlarms(context, config.copy(
                            scheduleStartHour = hour,
                            scheduleStartMinute = minute
                        ))
                    }
                }
                showStartTimePicker = false
            }
        )
    }
    
    // TimePicker Dialog para horário de fim
    if (showEndTimePicker) {
        TimePickerDialog(
            initialHour = config.scheduleEndHour,
            initialMinute = config.scheduleEndMinute,
            onDismiss = { showEndTimePicker = false },
            onConfirm = { hour, minute ->
                scope.launch {
                    viewModel.setScheduleEnd(hour, minute)
                    if (config.scheduleEnabled) {
                        FilterScheduleManager.scheduleAlarms(context, config.copy(
                            scheduleEndHour = hour,
                            scheduleEndMinute = minute
                        ))
                    }
                }
                showEndTimePicker = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onDismiss: () -> Unit,
    onConfirm: (Int, Int) -> Unit
) {
    val timePickerState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = true
    )
    
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = androidx.compose.ui.graphics.Color(0xFF1C1949),
            modifier = Modifier.padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "Selecione o horário",
                    style = MaterialTheme.typography.headlineSmall,
                    color = androidx.compose.ui.graphics.Color(0xFFE3DFFF),
                    modifier = Modifier.padding(bottom = 24.dp)
                )
                
                TimePicker(
                    state = timePickerState,
                    colors = TimePickerDefaults.colors(
                        clockDialColor = androidx.compose.ui.graphics.Color(0xFF1C1949),
                        selectorColor = androidx.compose.ui.graphics.Color(0xFFFFC174),
                        containerColor = androidx.compose.ui.graphics.Color(0xFF1C1949),
                        periodSelectorBorderColor = androidx.compose.ui.graphics.Color(0xFFE3DFFF),
                        clockDialSelectedContentColor = androidx.compose.ui.graphics.Color(0xFF1C1949),
                        clockDialUnselectedContentColor = androidx.compose.ui.graphics.Color(0xFFE3DFFF),
                        periodSelectorSelectedContainerColor = androidx.compose.ui.graphics.Color(0xFFFFC174),
                        periodSelectorUnselectedContainerColor = androidx.compose.ui.graphics.Color(0xFF1C1949),
                        periodSelectorSelectedContentColor = androidx.compose.ui.graphics.Color(0xFF1C1949),
                        periodSelectorUnselectedContentColor = androidx.compose.ui.graphics.Color(0xFFE3DFFF),
                        timeSelectorSelectedContainerColor = androidx.compose.ui.graphics.Color(0xFFFFC174),
                        timeSelectorUnselectedContainerColor = androidx.compose.ui.graphics.Color(0xFF1C1949),
                        timeSelectorSelectedContentColor = androidx.compose.ui.graphics.Color(0xFF1C1949),
                        timeSelectorUnselectedContentColor = androidx.compose.ui.graphics.Color(0xFFE3DFFF)
                    )
                )
                
                Spacer(modifier = Modifier.height(24.dp))
                
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(
                            text = "Cancelar",
                            color = androidx.compose.ui.graphics.Color(0xFFE3DFFF)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    TextButton(
                        onClick = {
                            onConfirm(timePickerState.hour, timePickerState.minute)
                        }
                    ) {
                        Text(
                            text = "OK",
                            color = androidx.compose.ui.graphics.Color(0xFFFFC174)
                        )
                    }
                }
            }
        }
    }
}
