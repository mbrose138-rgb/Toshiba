package com.rosestudios.toshibaremote

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

/** Round D-pad: four arrow wedges around a centre OK button. */
class DPadView(context: Context) : View(context) {

    var onPress: ((String) -> Unit)? = null
    var onLongPress: ((String) -> Unit)? = null

    private val density = resources.displayMetrics.density
    private var pressedId: String? = null
    private var longPressFired = false

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val glyphPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.WHITE
    }
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textAlign = Paint.Align.CENTER
        isFakeBoldText = true
    }
    private val rect = RectF()
    private val path = Path()

    private var cx = 0f
    private var cy = 0f
    private var outer = 0f
    private var inner = 0f

    private val normal = Color.parseColor("#3B4250")
    private val hot = Color.parseColor("#6C7A95")
    private val centre = Color.parseColor("#2A303B")

    // id, start angle of the 90-degree wedge (canvas angles: 0 = right, clockwise)
    private val wedges = listOf("up" to 225f, "right" to 315f, "down" to 45f, "left" to 135f)

    private val longPress = Runnable {
        val id = pressedId
        if (id != null) {
            longPressFired = true
            onLongPress?.invoke(id)
        }
    }

    override fun onMeasure(widthSpec: Int, heightSpec: Int) {
        val avail = MeasureSpec.getSize(widthSpec)
        val cap = (280 * density).toInt()
        val size = if (avail > 0) min(avail, cap) else cap
        setMeasuredDimension(size, size)
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        cx = w / 2f
        cy = h / 2f
        outer = min(w, h) / 2f - 4 * density
        inner = outer * 0.36f
    }

    override fun onDraw(canvas: Canvas) {
        val gap = 4 * density
        val ringW = outer - (inner + gap)
        val mid = inner + gap + ringW / 2f
        rect.set(cx - mid, cy - mid, cx + mid, cy + mid)
        ringPaint.strokeWidth = ringW

        for ((id, start) in wedges) {
            ringPaint.color = if (pressedId == id) hot else normal
            canvas.drawArc(rect, start + 1.5f, 87f, false, ringPaint)

            val rad = Math.toRadians((start + 45f).toDouble())
            val x = cx + (mid * cos(rad)).toFloat()
            val y = cy + (mid * sin(rad)).toFloat()
            val s = ringW * 0.2f
            path.reset()
            when (id) {
                "up" -> { path.moveTo(x, y - s); path.lineTo(x - s, y + s * 0.8f); path.lineTo(x + s, y + s * 0.8f) }
                "down" -> { path.moveTo(x, y + s); path.lineTo(x - s, y - s * 0.8f); path.lineTo(x + s, y - s * 0.8f) }
                "left" -> { path.moveTo(x - s, y); path.lineTo(x + s * 0.8f, y - s); path.lineTo(x + s * 0.8f, y + s) }
                else -> { path.moveTo(x + s, y); path.lineTo(x - s * 0.8f, y - s); path.lineTo(x - s * 0.8f, y + s) }
            }
            path.close()
            canvas.drawPath(path, glyphPaint)
        }

        fillPaint.color = if (pressedId == "ok") hot else centre
        canvas.drawCircle(cx, cy, inner, fillPaint)
        textPaint.textSize = inner * 0.6f
        canvas.drawText("OK", cx, cy + textPaint.textSize * 0.35f, textPaint)
    }

    private fun hit(x: Float, y: Float): String? {
        val dx = x - cx
        val dy = y - cy
        val dist = hypot(dx, dy)
        if (dist > outer) return null
        if (dist <= inner) return "ok"
        var angle = Math.toDegrees(atan2(dy, dx).toDouble()).toFloat()
        if (angle < 0f) angle += 360f
        return when {
            angle >= 45f && angle < 135f -> "down"
            angle >= 135f && angle < 225f -> "left"
            angle >= 225f && angle < 315f -> "up"
            else -> "right"
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                val id = hit(e.x, e.y)
                if (id != null) {
                    pressedId = id
                    longPressFired = false
                    invalidate()
                    performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                    onPress?.invoke(id)
                    postDelayed(longPress, 700)
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                removeCallbacks(longPress)
                pressedId = null
                invalidate()
            }
        }
        return true
    }
}
