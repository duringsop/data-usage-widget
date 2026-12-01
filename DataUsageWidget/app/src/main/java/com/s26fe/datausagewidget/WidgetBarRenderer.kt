package com.s26fe.datausagewidget

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import java.text.NumberFormat
import java.util.Locale

/**
 * 4x2 위젯에 맞춘 68dp 높이의 줄어드는 잔여량 게이지 + 24sp 굵은 중앙 글씨를
 * 고해상도 Bitmap으로 렌더링합니다.
 */
object WidgetBarRenderer {

    fun renderGaugeBitmap(context: Context, snapshot: DataUsageSnapshot): Bitmap {
        val density = context.resources.displayMetrics.density
        val widthPx = (320 * density).toInt().coerceAtLeast(640)
        val heightPx = (68 * density).toInt().coerceAtLeast(136)

        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val rect = RectF(0f, 0f, widthPx.toFloat(), heightPx.toFloat())
        val radius = heightPx / 2f

        // 1. 트랙 배경
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#2B3330")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(rect, radius, radius, trackPaint)

        // 2. 줄어드는 잔여량 게이지 (평상시 초록, 잔여 20% 이하 빨강)
        val fillRatio = (snapshot.remainingPercent / 100f).coerceIn(0f, 1f)
        if (fillRatio > 0f) {
            val clipPath = Path().apply {
                addRoundRect(rect, radius, radius, Path.Direction.CW)
            }
            canvas.save()
            canvas.clipPath(clipPath)

            val fillWidth = widthPx * fillRatio
            val startColor = if (snapshot.isWarning) Color.parseColor("#B91C1C") else Color.parseColor("#16A34A")
            val endColor = if (snapshot.isWarning) Color.parseColor("#EF4444") else Color.parseColor("#22C55E")

            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.FILL
                shader = LinearGradient(
                    0f, 0f, fillWidth.coerceAtLeast(1f), 0f,
                    startColor, endColor, Shader.TileMode.CLAMP
                )
            }
            val fillRect = RectF(0f, 0f, fillWidth, heightPx.toFloat())
            canvas.drawRoundRect(fillRect, radius, radius, fillPaint)
            canvas.restore()
        }

        // 3. 중앙 텍스트 (24sp Bold)
        val nf = NumberFormat.getNumberInstance(Locale.KOREA)
        val label = if (snapshot.hasPermission) {
            "${snapshot.remainingPercent}% · ${nf.format(snapshot.remainingMb)} MB"
        } else {
            "터치하여 권한 허용"
        }

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f * density
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }

        val textWidth = textPaint.measureText(label)
        val fm = textPaint.fontMetrics
        val textHeight = fm.descent - fm.ascent

        // 4. A 스타일 다크 캡슐 배지
        val pillPadH = 20f * density
        val pillPadV = 8f * density
        val pillHalfW = (textWidth / 2f) + pillPadH
        val pillHalfH = (textHeight / 2f) + pillPadV
        val cx = widthPx / 2f
        val cy = heightPx / 2f

        val pillRect = RectF(
            (cx - pillHalfW).coerceAtLeast(6f * density),
            (cy - pillHalfH).coerceAtLeast(6f * density),
            (cx + pillHalfW).coerceAtMost(widthPx - 6f * density),
            (cy + pillHalfH).coerceAtMost(heightPx - 6f * density)
        )
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#C20C120F")
            style = Paint.Style.FILL
        }
        canvas.drawRoundRect(pillRect, pillRect.height() / 2f, pillRect.height() / 2f, pillPaint)

        // 5. 중앙 굵은 흰색 글씨
        val baselineY = cy - (fm.ascent + fm.descent) / 2f
        canvas.drawText(label, cx, baselineY, textPaint)

        return bitmap
    }
}
