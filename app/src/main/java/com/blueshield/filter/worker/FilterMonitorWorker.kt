package com.blueshield.filter.worker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.blueshield.filter.data.FilterPreferences
import com.blueshield.filter.service.FilterService
import kotlinx.coroutines.flow.first

/**
 * Worker que verifica periodicamente se o filtro deve estar ativo
 * 
 * Isso ajuda a mitigar o problema da MIUI matar processos em segundo plano,
 * verificando regularmente se o serviço precisa ser reiniciado.
 */
class FilterMonitorWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {
    
    override suspend fun doWork(): Result {
        val preferences = FilterPreferences(applicationContext)
        val config = preferences.filterConfigFlow.first()
        
        // Se o filtro deve estar ativo mas não está rodando, reinicia o serviço
        if (config.enabled) {
            FilterService.startFilter(applicationContext)
        }
        
        return Result.success()
    }
}
