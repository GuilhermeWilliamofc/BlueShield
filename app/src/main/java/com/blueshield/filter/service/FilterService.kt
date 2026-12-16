package com.blueshield.filter.service

import android.accessibilityservice.AccessibilityService
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Gravity
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import androidx.core.app.NotificationCompat
import com.blueshield.filter.MainActivity
import com.blueshield.filter.R
import com.blueshield.filter.data.FilterPreferences
import com.blueshield.filter.model.FilterConfig
import com.blueshield.filter.view.FilterView
import kotlin.math.sqrt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Serviço de acessibilidade e foreground que mantém o filtro de luz azul ativo.
 * 
 * No Android 12+ (API 31+), o Google bloqueia toques que passam por cima de outros apps
 * (BLOCK_UNTRUSTED_TOUCHES) a menos que o overlay seja do tipo TYPE_ACCESSIBILITY_OVERLAY.
 * Por isso, este serviço atua como AccessibilityService e ForegroundService ao mesmo tempo,
 * garantindo resposta a toques em qualquer lugar do sistema e alta prioridade de execução.
 */
class FilterService : AccessibilityService() {
    
    private lateinit var windowManager: WindowManager
    private var overlayView: FilterView? = null
    private lateinit var preferences: FilterPreferences
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main)
    
    private var currentConfig: FilterConfig? = null
    
    // Fail-safe por hardware: Acelerômetro para Chacoalhar e Desligar
    private var sensorManager: SensorManager? = null
    private var shakeListener: SensorEventListener? = null
    private var lastShakeTime = 0L
    
    companion object {
        private const val NOTIFICATION_ID = 1001
        private const val CHANNEL_ID = "blue_shield_filter"
        
        const val ACTION_START_FILTER = "com.blueshield.filter.START_FILTER"
        const val ACTION_STOP_FILTER = "com.blueshield.filter.STOP_FILTER"
        const val ACTION_UPDATE_FILTER = "com.blueshield.filter.UPDATE_FILTER"
        
        @Volatile
        var instance: FilterService? = null
            private set
            
        @Volatile
        var isAccessibilityConnected: Boolean = false
            private set
        
        /**
         * Inicia o serviço do filtro
         */
        fun startFilter(context: Context) {
            val intent = Intent(context, FilterService::class.java).apply {
                action = ACTION_START_FILTER
            }
            try {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    context.startForegroundService(intent)
                } else {
                    context.startService(intent)
                }
            } catch (e: Exception) {
                // Fallback para quando o serviço já estiver conectado via Acessibilidade
                instance?.let { service ->
                    service.serviceScope.launch {
                        val config = service.preferences.filterConfigFlow.first()
                        if (config.enabled) {
                            service.showOverlay(config)
                        }
                    }
                }
            }
        }
        
        /**
         * Para o serviço do filtro
         */
        fun stopFilter(context: Context) {
            val intent = Intent(context, FilterService::class.java).apply {
                action = ACTION_STOP_FILTER
            }
            try {
                context.startService(intent)
            } catch (e: Exception) {
                instance?.removeOverlay()
            }
        }
        
        /**
         * Atualiza o filtro com novas configurações
         */
        fun updateFilter(context: Context) {
            val intent = Intent(context, FilterService::class.java).apply {
                action = ACTION_UPDATE_FILTER
            }
            try {
                context.startService(intent)
            } catch (e: Exception) {
                instance?.let { service ->
                    service.serviceScope.launch {
                        val config = service.preferences.filterConfigFlow.first()
                        service.updateOverlay(config)
                    }
                }
            }
        }
    }
    
    override fun onCreate() {
        super.onCreate()
        instance = this
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        preferences = FilterPreferences(this)
        
        createNotificationChannel()
        
        // Observa mudanças na configuração
        serviceScope.launch {
            preferences.filterConfigFlow.collect { config ->
                currentConfig = config
                if (config.enabled) {
                    updateOverlay(config)
                } else {
                    removeOverlay()
                }
            }
        }
    }
    
    override fun onServiceConnected() {
        super.onServiceConnected()
        instance = this
        isAccessibilityConnected = true
        
        // Quando o serviço de acessibilidade conecta, garante que o overlay
        // use o TYPE_ACCESSIBILITY_OVERLAY (isento do bloqueio de toques)
        serviceScope.launch {
            val config = preferences.filterConfigFlow.first()
            if (config.enabled) {
                removeOverlay()
                showOverlay(config)
            }
        }
    }
    
    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        // Não consome nem monitora eventos do usuário para máxima privacidade e performance
    }
    
    override fun onInterrupt() {
        // Chamado quando o sistema interrompe o serviço de acessibilidade
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        instance = this
        when (intent?.action) {
            ACTION_START_FILTER -> {
                startForeground(NOTIFICATION_ID, createNotification())
                serviceScope.launch {
                    val config = preferences.filterConfigFlow.first()
                    if (config.enabled) {
                        showOverlay(config)
                    }
                }
            }
            ACTION_STOP_FILTER -> {
                serviceScope.launch {
                    preferences.setEnabled(false)
                }
                removeOverlay()
                stopForeground(STOP_FOREGROUND_REMOVE)
                if (!isAccessibilityConnected) {
                    stopSelf()
                }
            }
            ACTION_UPDATE_FILTER -> {
                serviceScope.launch {
                    val config = preferences.filterConfigFlow.first()
                    updateOverlay(config)
                }
            }
        }
        
        // START_STICKY garante que o serviço seja reiniciado pelo Android se for morto pela memória
        return START_STICKY
    }
    
    override fun onUnbind(intent: Intent?): Boolean {
        isAccessibilityConnected = false
        if (instance == this) {
            instance = null
        }
        return super.onUnbind(intent)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        isAccessibilityConnected = false
        if (instance == this) {
            instance = null
        }
        removeOverlay()
        serviceScope.cancel()
    }
    
    /**
     * Mostra o overlay do filtro na tela
     */
    private fun showOverlay(config: FilterConfig) {
        if (overlayView != null) {
            updateOverlay(config)
            return
        }
        
        // Cria a FilterView customizada com duas camadas
        val view = FilterView(this).apply {
            setFilterColor(config.calculateFilterColor())
            setDimmingColor(config.calculateDimmingColor())
        }
        
        // Se acessibilidade estiver ativa, usa TYPE_ACCESSIBILITY_OVERLAY (2032)
        // Isso é o segredo para o toque funcionar em TODOS os outros aplicativos no Android 12+
        val layoutFlag = if (isAccessibilityConnected && Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP_MR1) {
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
        } else {
            @Suppress("DEPRECATION")
            WindowManager.LayoutParams.TYPE_SYSTEM_OVERLAY
        }
        
        // FLAGS CRUCIAIS: FLAG_NOT_TOUCHABLE permite passagem de toques
        val flags = WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS
        
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            layoutFlag,
            flags,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }
        
        try {
            windowManager.addView(view, params)
            overlayView = view
            registerShakeDetector()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
    
    /**
     * Atualiza o overlay com novas configurações
     */
    private fun updateOverlay(config: FilterConfig) {
        overlayView?.let { view ->
            view.setFilterColor(config.calculateFilterColor())
            view.setDimmingColor(config.calculateDimmingColor())
        } ?: run {
            if (config.enabled) {
                showOverlay(config)
            }
        }
    }
    
    /**
     * Remove o overlay da tela
     */
    private fun removeOverlay() {
        unregisterShakeDetector()
        overlayView?.let { view ->
            try {
                windowManager.removeView(view)
            } catch (e: Exception) {
                e.printStackTrace()
            }
            overlayView = null
        }
    }
    
    /**
     * Trava de segurança por hardware: ao chacoalhar o celular com firmeza,
     * o filtro e qualquer escurecimento são desligados imediatamente.
     */
    private fun registerShakeDetector() {
        // Respeita a preferência do usuário
        if (currentConfig?.shakeFailsafeEnabled == false) return
        if (shakeListener != null) return
        if (sensorManager == null) {
            sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        }
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) ?: return
        
        shakeListener = object : SensorEventListener {
            private var lastX = 0f
            private var lastY = 0f
            private var lastZ = 0f
            
            override fun onSensorChanged(event: SensorEvent?) {
                if (event == null) return
                val now = System.currentTimeMillis()
                if (now - lastShakeTime < 1500) return
                
                val x = event.values[0]
                val y = event.values[1]
                val z = event.values[2]
                
                val deltaX = x - lastX
                val deltaY = y - lastY
                val deltaZ = z - lastZ
                
                lastX = x
                lastY = y
                lastZ = z
                
                val delta = sqrt((deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ).toDouble())
                // Chacoalhada firme desativa o filtro imediatamente
                if (delta > 14.0) {
                    lastShakeTime = now
                    stopFilterFromEmergency()
                }
            }
            
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        
        sensorManager?.registerListener(shakeListener, accelerometer, SensorManager.SENSOR_DELAY_UI)
    }
    
    private fun unregisterShakeDetector() {
        shakeListener?.let {
            sensorManager?.unregisterListener(it)
            shakeListener = null
        }
    }
    
    private fun stopFilterFromEmergency() {
        serviceScope.launch {
            preferences.setEnabled(false)
        }
        removeOverlay()
        stopForeground(STOP_FOREGROUND_REMOVE)
    }
    
    /**
     * Cria o canal de notificação (Android 8+)
     */
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                getString(R.string.service_notification_channel_name),
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = getString(R.string.service_notification_channel_desc)
                setShowBadge(false)
            }
            
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    /**
     * Cria a notificação persistente do foreground service
     */
    private fun createNotification(): Notification {
        val intent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE
        )
        
        val stopIntent = Intent(this, FilterService::class.java).apply {
            action = ACTION_STOP_FILTER
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            1,
            stopIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.service_notification_title))
            .setContentText(getString(R.string.service_notification_desc))
            .setSmallIcon(R.drawable.ic_notification)
            .setContentIntent(pendingIntent)
            .addAction(
                R.drawable.ic_notification,
                getString(R.string.service_notification_action_stop),
                stopPendingIntent
            )
            .setOngoing(true)
            .setShowWhen(false)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setCategory(NotificationCompat.CATEGORY_SERVICE)
            .build()
    }
}
