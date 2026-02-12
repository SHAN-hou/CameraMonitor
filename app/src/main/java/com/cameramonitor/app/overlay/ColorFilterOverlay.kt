package com.cameramonitor.app.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffColorFilter
import android.util.AttributeSet
import android.view.View
import com.cameramonitor.app.ColorMode

class ColorFilterOverlay @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var colorMode = ColorMode.NORMAL
    
    private val filterPaint = Paint()

    fun setColorMode(mode: ColorMode) {
        colorMode = mode
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        when (colorMode) {
            ColorMode.NORMAL -> {
                // No filter
            }
            ColorMode.RED -> {
                filterPaint.color = Color.argb(128, 255, 0, 0)
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), filterPaint)
            }
            ColorMode.GREEN -> {
                filterPaint.color = Color.argb(128, 0, 255, 0)
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), filterPaint)
            }
            ColorMode.BLUE -> {
                filterPaint.color = Color.argb(128, 0, 0, 255)
                canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), filterPaint)
            }
        }
    }
}
