package com.cameramonitor.app.overlay

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.View

class ZebraOverlay @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var enabled = false
    private var threshold = 80 // IRE threshold (0-100)
    private var overexposedRegions: List<RectF> = emptyList()
    private var zebraBitmap: Bitmap? = null

    private val zebraPaint = Paint().apply {
        style = Paint.Style.FILL
    }

    private val stripePaint = Paint().apply {
        color = Color.WHITE
        strokeWidth = 4f
        style = Paint.Style.STROKE
    }

    fun setEnabled(enable: Boolean) {
        enabled = enable
        invalidate()
    }

    fun setThreshold(value: Int) {
        threshold = value.coerceIn(0, 100)
        invalidate()
    }

    fun analyzeImage(bitmap: Bitmap) {
        if (!enabled) return
        
        // Create zebra pattern bitmap based on overexposed areas
        val scaledBitmap = Bitmap.createScaledBitmap(bitmap, width / 4, height / 4, true)
        zebraBitmap = createZebraMask(scaledBitmap)
        scaledBitmap.recycle()
        invalidate()
    }

    private fun createZebraMask(bitmap: Bitmap): Bitmap {
        val mask = Bitmap.createBitmap(bitmap.width, bitmap.height, Bitmap.Config.ARGB_8888)
        val thresholdValue = (threshold * 255 / 100)
        
        for (x in 0 until bitmap.width) {
            for (y in 0 until bitmap.height) {
                val pixel = bitmap.getPixel(x, y)
                val r = Color.red(pixel)
                val g = Color.green(pixel)
                val b = Color.blue(pixel)
                val luminance = (0.299 * r + 0.587 * g + 0.114 * b).toInt()
                
                if (luminance > thresholdValue) {
                    // Create diagonal stripe pattern for overexposed areas
                    if ((x + y) % 8 < 4) {
                        mask.setPixel(x, y, Color.argb(200, 255, 0, 0))
                    }
                }
            }
        }
        return mask
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        
        if (!enabled) return
        
        zebraBitmap?.let { mask ->
            val destRect = RectF(0f, 0f, width.toFloat(), height.toFloat())
            canvas.drawBitmap(mask, null, destRect, null)
        }
    }
}
