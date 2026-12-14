package com.kebulalfarid.management.ui.owner.components

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.kebulalfarid.management.R
import com.kebulalfarid.management.data.owner.SalesTrendPoint
import kotlin.math.max

/**
 * Grafik garis tren penjualan dengan tema Maroon (#800020) dan aksen Gold (#D4AF37).
 */
class OwnerLineChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var points: List<SalesTrendPoint> = emptyList()

    private val primaryColor = ContextCompat.getColor(context, R.color.primary)
    private val secondaryColor = ContextCompat.getColor(context, R.color.secondary)
    private val outlineColor = ContextCompat.getColor(context, R.color.outline)
    private val textSecondaryColor = ContextCompat.getColor(context, R.color.text_secondary)

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = outlineColor
        strokeWidth = 2f
    }

    private val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = primaryColor
        style = Paint.Style.STROKE
        strokeWidth = 6f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(36, 128, 0, 32)
        style = Paint.Style.FILL
    }

    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = secondaryColor
        style = Paint.Style.FILL
    }

    private val dotBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = primaryColor
        style = Paint.Style.STROKE
        strokeWidth = 3f
    }

    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textSecondaryColor
        textSize = 26f
        textAlign = Paint.Align.CENTER
    }

    private val axisPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textSecondaryColor
        textSize = 24f
        textAlign = Paint.Align.LEFT
    }

    private val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textSecondaryColor
        textSize = 32f
        textAlign = Paint.Align.CENTER
    }

    fun setData(data: List<SalesTrendPoint>) {
        points = data
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        if (points.isEmpty()) {
            canvas.drawText("Belum ada data tren penjualan", w / 2f, h / 2f, emptyPaint)
            return
        }

        val leftPad = 24f
        val rightPad = 24f
        val topPad = 40f
        val bottomPad = 56f
        val chartW = w - leftPad - rightPad
        val chartH = h - topPad - bottomPad

        val maxVal = max(points.maxOf { it.total }, 1.0)

        // Horizontal guide lines
        for (i in 0..3) {
            val y = topPad + (chartH * i / 3f)
            canvas.drawLine(leftPad, y, w - rightPad, y, gridPaint)
        }
        canvas.drawText(OwnerFormatters.rupiahCompact(maxVal), leftPad, topPad - 10f, axisPaint)

        val count = points.size
        val stepX = if (count > 1) chartW / (count - 1) else 0f

        val linePath = Path()
        val fillPath = Path()
        val coords = mutableListOf<Pair<Float, Float>>()

        points.forEachIndexed { idx, pt ->
            val x = if (count == 1) leftPad + chartW / 2f else leftPad + idx * stepX
            val ratio = (pt.total / maxVal).toFloat().coerceIn(0f, 1f)
            val y = topPad + chartH - (ratio * chartH)
            coords.add(x to y)
            if (idx == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, topPad + chartH)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }

        val lastX = coords.last().first
        fillPath.lineTo(lastX, topPad + chartH)
        fillPath.close()

        if (count > 1) {
            canvas.drawPath(fillPath, fillPaint)
            canvas.drawPath(linePath, linePaint)
        }

        val labelStride = max(1, count / 5)
        coords.forEachIndexed { idx, (x, y) ->
            canvas.drawCircle(x, y, 8f, dotPaint)
            canvas.drawCircle(x, y, 8f, dotBorderPaint)
            if (idx % labelStride == 0 || idx == count - 1) {
                canvas.drawText(points[idx].label, x, h - 16f, labelPaint)
            }
        }
    }
}

/**
 * Grafik perbandingan 2 batang (Online vs Offline atau Pemasukan vs Pengeluaran).
 */
class OwnerBarComparisonView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var labelA: String = "Online"
    private var valueA: Double = 0.0
    private var colorA: Int = ContextCompat.getColor(context, R.color.primary)

    private var labelB: String = "Offline"
    private var valueB: Double = 0.0
    private var colorB: Int = ContextCompat.getColor(context, R.color.secondary)

    private val textPrimary = ContextCompat.getColor(context, R.color.text_primary)
    private val textSecondary = ContextCompat.getColor(context, R.color.text_secondary)
    private val trackColor = ContextCompat.getColor(context, R.color.surface_variant)

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = trackColor }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textPrimary
        textSize = 32f
        isFakeBoldText = true
    }
    private val valPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = textSecondary
        textSize = 30f
        textAlign = Paint.Align.RIGHT
    }

    fun setComparison(
        firstLabel: String,
        firstValue: Double,
        firstColorRes: Int,
        secondLabel: String,
        secondValue: Double,
        secondColorRes: Int
    ) {
        labelA = firstLabel
        valueA = max(0.0, firstValue)
        colorA = ContextCompat.getColor(context, firstColorRes)
        labelB = secondLabel
        valueB = max(0.0, secondValue)
        colorB = ContextCompat.getColor(context, secondColorRes)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        if (w <= 0f) return

        val pad = 12f
        val barWidth = w - pad * 2
        val maxVal = max(max(valueA, valueB), 1.0)
        val total = valueA + valueB

        drawRow(canvas, pad, 34f, barWidth, labelA, valueA, total, maxVal, colorA)
        drawRow(canvas, pad, 134f, barWidth, labelB, valueB, total, maxVal, colorB)
    }

    private fun drawRow(
        canvas: Canvas,
        x: Float,
        textY: Float,
        barWidth: Float,
        label: String,
        value: Double,
        total: Double,
        maxVal: Double,
        color: Int
    ) {
        val pct = if (total > 0) ((value / total) * 100).toInt() else 0
        canvas.drawText("$label ($pct%)", x, textY, labelPaint)
        canvas.drawText(OwnerFormatters.rupiah(value), x + barWidth, textY, valPaint)

        val barTop = textY + 18f
        val barBottom = barTop + 28f
        val trackRect = RectF(x, barTop, x + barWidth, barBottom)
        canvas.drawRoundRect(trackRect, 14f, 14f, trackPaint)

        val fillW = if (value > 0) max(24f, (barWidth * (value / maxVal).toFloat())) else 0f
        if (fillW > 0f) {
            barPaint.color = color
            val fillRect = RectF(x, barTop, x + fillW.coerceAtMost(barWidth), barBottom)
            canvas.drawRoundRect(fillRect, 14f, 14f, barPaint)
        }
    }
}
