package com.blueshield.filter.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.blueshield.filter.data.FilterPreferences
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Recebe os alarmes do agendamento e liga/desliga o filtro conforme programado.
 * Também reprograma o próximo alarme de 24h (para Android M+, que usa setExactAndAllowWhileIdle).
 */
class ScheduleAlarmReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        const val ACTION_SCHEDULE_START = "com.blueshield.filter.SCHEDULE_START"
        const val ACTION_SCHEDULE_STOP  = "com.blueshield.filter.SCHEDULE_STOP"
    }

    override fun onReceive(context: Context, intent: Intent) {
        scope.launch {
            val prefs = FilterPreferences(context)
            val config = prefs.filterConfigFlow.first()
            if (!config.scheduleEnabled) return@launch

            when (intent.action) {
                ACTION_SCHEDULE_START -> {
                    prefs.setEnabled(true)
                    FilterService.startFilter(context)
                }
                ACTION_SCHEDULE_STOP -> {
                    prefs.setEnabled(false)
                    FilterService.stopFilter(context)
                }
            }

            // Reprograma o alarme para amanhã (Android M+ com setExactAndAllowWhileIdle)
            FilterScheduleManager.scheduleAlarms(context, config)
        }
    }
}
