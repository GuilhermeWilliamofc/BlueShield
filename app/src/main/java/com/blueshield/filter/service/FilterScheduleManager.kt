package com.blueshield.filter.service

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.blueshield.filter.model.FilterConfig
import java.util.Calendar

/**
 * Gerencia o agendamento automático do filtro usando AlarmManager.
 * Liga o filtro no horário de início e desliga no horário de fim.
 * Suporta horários que cruzam a meia-noite (ex: 22:00 até 07:00).
 */
object FilterScheduleManager {

    private const val REQUEST_START = 2001
    private const val REQUEST_STOP = 2002

    fun scheduleAlarms(context: Context, config: FilterConfig) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        cancelAlarms(context)

        if (!config.scheduleEnabled) return

        val startIntent = PendingIntent.getBroadcast(
            context, REQUEST_START,
            Intent(context, ScheduleAlarmReceiver::class.java).apply {
                action = ScheduleAlarmReceiver.ACTION_SCHEDULE_START
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getBroadcast(
            context, REQUEST_STOP,
            Intent(context, ScheduleAlarmReceiver::class.java).apply {
                action = ScheduleAlarmReceiver.ACTION_SCHEDULE_STOP
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val startTime = nextAlarmMillis(config.scheduleStartHour, config.scheduleStartMinute)
        val stopTime  = nextAlarmMillis(config.scheduleEndHour,   config.scheduleEndMinute)

        setRepeatingAlarm(alarmManager, startTime, startIntent)
        setRepeatingAlarm(alarmManager, stopTime,  stopIntent)

        // Verifica se o filtro já deveria estar ligado agora
        applyCurrentScheduleState(context, config)
    }

    fun cancelAlarms(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        listOf(
            PendingIntent.getBroadcast(context, REQUEST_START,
                Intent(context, ScheduleAlarmReceiver::class.java).apply { action = ScheduleAlarmReceiver.ACTION_SCHEDULE_START },
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE),
            PendingIntent.getBroadcast(context, REQUEST_STOP,
                Intent(context, ScheduleAlarmReceiver::class.java).apply { action = ScheduleAlarmReceiver.ACTION_SCHEDULE_STOP },
                PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_NO_CREATE)
        ).forEach { it?.let { pi -> alarmManager.cancel(pi) } }
    }

    /**
     * Verifica se o momento atual está dentro do intervalo programado e
     * liga/desliga o filtro conforme necessário.
     */
    fun applyCurrentScheduleState(context: Context, config: FilterConfig) {
        if (!config.scheduleEnabled) return
        if (isInScheduledWindow(config)) {
            FilterService.startFilter(context)
        } else {
            FilterService.stopFilter(context)
        }
    }

    /**
     * Retorna true se o horário atual está dentro da janela [start, end).
     * Suporta janelas que cruzam a meia-noite.
     */
    fun isInScheduledWindow(config: FilterConfig): Boolean {
        val now = Calendar.getInstance()
        val nowMin = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)
        val startMin = config.scheduleStartHour * 60 + config.scheduleStartMinute
        val endMin   = config.scheduleEndHour   * 60 + config.scheduleEndMinute

        return if (startMin <= endMin) {
            // Janela no mesmo dia (ex: 09:00 – 17:00)
            nowMin in startMin until endMin
        } else {
            // Janela cruza meia-noite (ex: 22:00 – 07:00)
            nowMin >= startMin || nowMin < endMin
        }
    }

    private fun nextAlarmMillis(hour: Int, minute: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        // Se já passou hoje, agenda para amanhã
        if (cal.timeInMillis <= System.currentTimeMillis()) {
            cal.add(Calendar.DAY_OF_YEAR, 1)
        }
        return cal.timeInMillis
    }

    private fun setRepeatingAlarm(alarmManager: AlarmManager, triggerAt: Long, intent: PendingIntent) {
        // Repete a cada 24 horas
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                // Android 12+ requer SCHEDULE_EXACT_ALARM e permissão do usuário
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && 
                    !alarmManager.canScheduleExactAlarms()) {
                    // Fallback: alarme inexato se não tiver permissão
                    alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, intent)
                } else {
                    alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, intent)
                }
            } else {
                alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, triggerAt, AlarmManager.INTERVAL_DAY, intent)
            }
        } catch (e: SecurityException) {
            // Fallback: se mesmo com permissão declarada houver SecurityException, usa alarme inexato
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, intent)
            } else {
                alarmManager.setRepeating(AlarmManager.RTC_WAKEUP, triggerAt, AlarmManager.INTERVAL_DAY, intent)
            }
        }
    }
}
