package dev.dualnet.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.util.TypedValue
import android.view.View
import dev.dualnet.R

/**
 * Plexo-style combine diagram, adapted: two dashed paths (teal Wi-Fi,
 * amber cellular) merge into one node with an outgoing arrow.
 * Static drawing (no animation loop), so reduced-motion is inherently
 * respected. Labels are set from measured speeds by the activity.
 */
class CombineDiagramView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
) : View(context, attrs) {

    var wifiLabel: String = "Wi-Fi —"
        set(value) {
            if (field == value) return
            field = value
            invalidate()
        }
    var cellularLabel: String = "Cellular —"
        set(value) {
            if (field == value) return
            field = value
            invalidate()
        }

    private val density = resources.displayMetrics.density
    private fun dp(v: Float) = v * density
    private fun sp(v: Float) = TypedValue.applyDimension(
        TypedValue.COMPLEX_UNIT_SP, v, resources.displayMetrics,
    )

    private fun colorAttr(attr: Int): Int {
        val a = context.theme.obtainStyledAttributes(intArrayOf(attr))
        try { return a.getColor(0, 0) } finally { a.recycle() }
    }

    private val teal = colorAttr(R.attr.dn_wifi)
    private val tealText = colorAttr(R.attr.dn_wifi_text)
    private val amber = colorAttr(R.attr.dn_cellular)
    private val amberText = colorAttr(R.attr.dn_cellular_text)
    private val tertiary = colorAttr(R.attr.dn_text_tertiary)
    private val primaryText = colorAttr(R.attr.dn_text_primary)

    private val dash = DashPathEffect(floatArrayOf(dp(7f), dp(6f)), 0f)

    private val pathPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2.5f)
        strokeCap = Paint.Cap.ROUND
        pathEffect = dash
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        color = primaryText
    }
    private val arrowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(3f)
        strokeCap = Paint.Cap.ROUND
        color = primaryText
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL)
        textSize = sp(11f)
    }
    private val microPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD)
        textSize = sp(9f)
        color = tertiary
    }

    // Preallocated paths to avoid object allocation in onDraw during 2 Hz updates.
    private val cellPath = Path()
    private val wifiPath = Path()
    private val headPath = Path()

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val startX = w * 0.38f
        val topY = h * 0.34f
        val botY = h * 0.72f
        val mergeX = w * 0.72f
        val midY = h * 0.53f
        val ctrlX = w * 0.56f

        // Cellular (amber, lower path)
        cellPath.rewind()
        cellPath.moveTo(startX, botY)
        cellPath.quadTo(ctrlX, botY, mergeX, midY)
        pathPaint.color = amber
        canvas.drawPath(cellPath, pathPaint)

        // Wi-Fi (teal, upper path)
        wifiPath.rewind()
        wifiPath.moveTo(startX, topY)
        wifiPath.quadTo(ctrlX, topY, mergeX, midY)
        pathPaint.color = teal
        canvas.drawPath(wifiPath, pathPaint)

        // Start dots
        fillPaint.color = teal
        canvas.drawCircle(startX, topY, dp(4.5f), fillPaint)
        fillPaint.color = amber
        canvas.drawCircle(startX, botY, dp(4.5f), fillPaint)

        // Labels right-aligned before the start dots (Plexo hero style)
        labelPaint.textAlign = Paint.Align.RIGHT
        labelPaint.color = tealText
        canvas.drawText(wifiLabel, startX - dp(12f), topY + sp(12f) / 3f, labelPaint)
        labelPaint.color = amberText
        canvas.drawText(cellularLabel, startX - dp(12f), botY + sp(12f) / 3f, labelPaint)
        labelPaint.textAlign = Paint.Align.LEFT

        // Merge node + outgoing arrow
        val nodeR = dp(9f)
        canvas.drawCircle(mergeX, midY, nodeR, ringPaint)
        fillPaint.color = primaryText
        canvas.drawCircle(mergeX, midY, dp(3f), fillPaint)
        val arrowEndX = w * 0.94f
        canvas.drawLine(mergeX + nodeR, midY, arrowEndX, midY, arrowPaint)
        val head = dp(7f)
        headPath.rewind()
        headPath.moveTo(arrowEndX, midY)
        headPath.lineTo(arrowEndX - head, midY - head * 0.8f)
        headPath.moveTo(arrowEndX, midY)
        headPath.lineTo(arrowEndX - head, midY + head * 0.8f)
        canvas.drawPath(headPath, arrowPaint)

        // Micro label above merge node
        microPaint.textAlign = Paint.Align.CENTER
        canvas.drawText("COMBINED", mergeX, midY - nodeR - dp(6f), microPaint)
        microPaint.textAlign = Paint.Align.LEFT
    }
}
