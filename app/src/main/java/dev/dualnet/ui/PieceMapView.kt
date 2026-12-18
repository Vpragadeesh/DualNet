package dev.dualnet.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import dev.dualnet.R

/**
 * Piece/chunk completion grid (Flud's piece map): one canvas rect per
 * piece, ~24 columns. Full height grows with piece count — callers put
 * this inside a fixed-height inner scroll container.
 */
class PieceMapView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    var pieces: BooleanArray? = null
        set(value) {
            if (field != null && value != null && field.contentEquals(value)) return
            field = value
            requestLayout()
            invalidate()
        }

    private val density = resources.displayMetrics.density
    private fun dp(v: Float) = v * density

    private fun colorAttr(attr: Int): Int {
        val a = context.theme.obtainStyledAttributes(intArrayOf(attr))
        try { return a.getColor(0, 0) } finally { a.recycle() }
    }

    private val donePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = colorAttr(R.attr.dn_accent)
    }
    private val pendingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = colorAttr(R.attr.dn_track_bg)
    }

    private val columns = 24
    private val gap = dp(2f)
    private var cell = 0f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        cell = if (w > 0) (w - (columns - 1) * gap) / columns else 0f
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val bits = pieces
        val width = MeasureSpec.getSize(widthMeasureSpec)
        val measuredCell = if (width > 0) (width - (columns - 1) * gap) / columns else 0f
        val rows = if (bits == null || bits.isEmpty()) 0 else (bits.size + columns - 1) / columns
        val height = if (rows == 0 || measuredCell <= 0f) 0 else (rows * (measuredCell + gap) - gap).toInt()
        setMeasuredDimension(width, height)
    }

    override fun onDraw(canvas: Canvas) {
        val bits = pieces ?: return
        if (cell <= 0f) return
        val step = cell + gap
        for (i in bits.indices) {
            val col = i % columns
            val row = i / columns
            val left = col * step
            val top = row * step
            canvas.drawRect(left, top, left + cell, top + cell, if (bits[i]) donePaint else pendingPaint)
        }
    }
}
