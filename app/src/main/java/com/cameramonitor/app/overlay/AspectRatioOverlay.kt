package com.cameramonitor.app.overlay

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import com.cameramonitor.app.AspectRatio

class AspectRatioOverlay @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var aspectRatio = AspectRatio.NONE
    
    private val maskPaint = Paint().apply {
        color = Color.argb(180, 0, 0, 0)
        style = Paint.Style.FILL
    }
    
    private val borderPaint = Paint().apply {
        color = Color.WHITE
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }

    fun setAspectRatio(ratio: AspectRatio) {
        aspectRatio = ratio
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        if (aspectRatio == AspectRatio.NONE) return
        
        val viewWidth = width.toFloat()
        val viewHeight = height.toFloat()
        val viewRatio = viewWidth / viewHeight
        
        val targetRatio = when (aspectRatio) {
            AspectRatio.RATIO_16_9 -> 16f / 9f
            AspectRatio.RATIO_4_3 -> 4f / 3f
            AspectRatio.RATIO_185_1 -> 1.85f
            AspectRatio.RATIO_235_1 -> 2.35f
            AspectRatio.NONE -> return
        }
        
        val contentRect: RectF
        
        if (targetRatio > viewRatio) {
            // Target is wider - add top/bottom bars
            val contentHeight = viewWidth / targetRatio
            val barHeight = (viewHeight - contentHeight) / 2
            contentRect = RectF(0f, barHeight, viewWidth, viewHeight - barHeight)
            
            // Draw top mask
            canvas.drawRect(0f, 0f, viewWidth, barHeight, maskPaint)
            // Draw bottom mask
            canvas.drawRect(0f, viewHeight - barHeight, viewWidth, viewHeight, maskPaint)
        } else {
            // Target is taller - add left/right bars
            val contentWidth = viewHeight * targetRatio
            val barWidth = (viewWidth - contentWidth) / 2
            contentRect = RectF(barWidth, 0f, viewWidth - barWidth, viewHeight)
            
            // Draw left mask
            canvas.drawRect(0f, 0f, barWidth, viewHeight, maskPaint)
            // Draw right mask
            canvas.drawRect(viewWidth - barWidth, 0f, viewWidth, viewHeight, maskPaint)
        }
        
        // Draw border around content area
        canvas.drawRect(contentRect, borderPaint)
    }
}
