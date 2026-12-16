package com.blueshield.filter.view

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.MotionEvent
import android.view.View

/**
 * View customizada para o overlay do filtro de luz azul
 * 
 * Implementa o sistema de duas camadas (baseado na engenharia reversa do app original):
 * 1. Camada base: cor do filtro de luz azul (temperatura Kelvin calculada)
 * 2. Camada superior: dimming adicional (escurecimento em preto via Paint)
 * 
 * Configurada para nunca interceptar toques (touch passthrough total).
 */
class FilterView(context: Context) : View(context) {
    
    private var filterColor: Int = 0
    private var dimmingColor: Int = 0
    private val dimmingPaint = Paint().apply {
        isAntiAlias = false
    }
    
    init {
        // Garante que a view nunca capture foco ou clique
        isFocusable = false
        isClickable = false
    }
    
    /**
     * Define a cor do filtro (temperatura em Kelvin com alpha de intensidade)
     */
    fun setFilterColor(color: Int) {
        if (this.filterColor != color) {
            this.filterColor = color
            invalidate()
        }
    }
    
    /**
     * Define a cor do dimming (escurecimento adicional em preto com alpha)
     */
    fun setDimmingColor(color: Int) {
        if (this.dimmingColor != color) {
            this.dimmingColor = color
            invalidate()
        }
    }
    
    override fun onTouchEvent(event: MotionEvent?): Boolean {
        // Garante que o touch nunca seja consumido por esta View
        return false
    }
    
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        // Camada 1: Cor do filtro (temperatura Kelvin)
        if (Color.alpha(filterColor) > 0) {
            canvas.drawColor(filterColor)
        }
        
        // Camada 2: Dimming (escurecimento em preto)
        if (Color.alpha(dimmingColor) > 0) {
            dimmingPaint.color = dimmingColor
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), dimmingPaint)
        }
    }
}
