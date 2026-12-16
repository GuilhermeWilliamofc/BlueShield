package com.blueshield.filter.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.blueshield.filter.data.FilterPreferences
import com.blueshield.filter.service.FilterScheduleManager
import com.blueshield.filter.service.FilterService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Receiver que inicia o filtro automaticamente quando o dispositivo liga
 * e reprograma os alarmes de agendamento.
 */
class BootReceiver : BroadcastReceiver() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED ||
            intent.action == "android.intent.action.QUICKBOOT_POWERON") {

            scope.launch {
                val preferences = FilterPreferences(context)
                val config = preferences.filterConfigFlow.first()

                // Reativa o filtro se estava ligado
                if (config.autoStart && config.enabled) {
                    FilterService.startFilter(context)
                }

                // Reprograma alarmes de agendamento
                if (config.scheduleEnabled) {
                    FilterScheduleManager.scheduleAlarms(context, config)
                }
            }
        }
    }
}
