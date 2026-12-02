package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.DeepNavyText
import com.example.ui.theme.MintGreen
import com.example.ui.theme.SkyBluePrimary
import com.example.ui.theme.SunnyGold
import com.example.ui.theme.SunnyGoldLight
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun QuestionIllustrationCanvas(
    imageId: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(152.dp),
        shape = RoundedCornerShape(20.dp),
        color = Color(0xFFF4F9FF),
        border = androidx.compose.foundation.BorderStroke(1.5.dp, Color(0xFFD0E4FF))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color.White),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                when (imageId) {
                    "shape_triangle" -> drawPolygonShape(sides = 3, fill = CoralAccent)
                    "shape_square" -> drawSquareShape()
                    "shape_rectangle" -> drawRectangleShape()
                    "shape_circle" -> drawCircleShape()
                    "shape_pentagon" -> drawPolygonShape(sides = 5, fill = Color(0xFF8E24AA))
                    "shape_hexagon" -> drawPolygonShape(sides = 6, fill = MintGreen)
                    "cube_3d" -> drawCube3d()
                    "clock_3_00" -> drawAnalogClock(hour = 3f, minute = 0f)
                    "clock_4_30" -> drawAnalogClock(hour = 4.5f, minute = 30f)
                    "clock_6_00" -> drawAnalogClock(hour = 6f, minute = 0f)
                    "clock_7_30" -> drawAnalogClock(hour = 7.5f, minute = 30f)
                    "clock_9_00" -> drawAnalogClock(hour = 9f, minute = 0f)
                    "clock_12_00" -> drawAnalogClock(hour = 12f, minute = 0f)
                    "fraction_half" -> drawFractionPie(parts = 2, shaded = 1)
                    "fraction_third" -> drawFractionPie(parts = 3, shaded = 1)
                    "fraction_quarter" -> drawFractionPie(parts = 4, shaded = 1)
                    "fraction_three_quarters" -> drawFractionPie(parts = 4, shaded = 3)
                    "count_apples_5" -> drawApples(count = 5)
                    "count_stars_7" -> drawStars(count = 7)
                    "count_blocks_9" -> drawBlocksGrid()
                    "pattern_circle_square" -> drawPatternCircleSquare()
                    "pattern_triangle_star" -> drawPatternTriangleStar()
                    "pattern_color_rgb" -> drawPatternColorRgb()
                    "flag_bangladesh" -> drawBangladeshFlag()
                    "traffic_light" -> drawTrafficLight()
                    "compass_nesw" -> drawCompass()
                    "thermometer_hot" -> drawThermometer()
                    "balance_equal" -> drawBalanceScale()
                    "magnet_ns" -> drawMagnet()
                    "solar_earth" -> drawSolarSystemSnippet()
                }
            }
        }
    }
}

private fun DrawScope.drawPolygonShape(sides: Int, fill: Color) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = minOf(size.width, size.height) * 0.38f
    val path = Path()
    for (i in 0 until sides) {
        val angle = -PI / 2 + (2 * PI * i / sides)
        val x = cx + (r * cos(angle)).toFloat()
        val y = cy + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = fill.copy(alpha = 0.85f))
    drawPath(path, color = DeepNavyText, style = Stroke(width = 4f))
}

private fun DrawScope.drawSquareShape() {
    val side = minOf(size.width, size.height) * 0.68f
    val tl = Offset((size.width - side) / 2f, (size.height - side) / 2f)
    drawRect(SkyBluePrimary.copy(alpha = 0.85f), topLeft = tl, size = Size(side, side))
    drawRect(DeepNavyText, topLeft = tl, size = Size(side, side), style = Stroke(4f))
}

private fun DrawScope.drawRectangleShape() {
    val w = size.width * 0.62f
    val h = size.height * 0.56f
    val tl = Offset((size.width - w) / 2f, (size.height - h) / 2f)
    drawRect(MintGreen.copy(alpha = 0.85f), topLeft = tl, size = Size(w, h))
    drawRect(DeepNavyText, topLeft = tl, size = Size(w, h), style = Stroke(4f))
}

private fun DrawScope.drawCircleShape() {
    val r = minOf(size.width, size.height) * 0.36f
    val c = Offset(size.width / 2f, size.height / 2f)
    drawCircle(SunnyGold, radius = r, center = c)
    drawCircle(DeepNavyText, radius = r, center = c, style = Stroke(4f))
}

private fun DrawScope.drawCube3d() {
    val cx = size.width / 2f
    val cy = size.height / 2f + 6f
    val s = minOf(size.width, size.height) * 0.28f
    // Top face
    val top = Path().apply {
        moveTo(cx, cy - s * 1.1f)
        lineTo(cx + s, cy - s * 0.55f)
        lineTo(cx, cy)
        lineTo(cx - s, cy - s * 0.55f)
        close()
    }
    // Left face
    val left = Path().apply {
        moveTo(cx - s, cy - s * 0.55f)
        lineTo(cx, cy)
        lineTo(cx, cy + s)
        lineTo(cx - s, cy + s * 0.45f)
        close()
    }
    // Right face
    val right = Path().apply {
        moveTo(cx + s, cy - s * 0.55f)
        lineTo(cx, cy)
        lineTo(cx, cy + s)
        lineTo(cx + s, cy + s * 0.45f)
        close()
    }
    drawPath(top, Color(0xFF4FC3F7))
    drawPath(left, SkyBluePrimary)
    drawPath(right, Color(0xFF1565C0))
    drawPath(top, DeepNavyText, style = Stroke(3.5f))
    drawPath(left, DeepNavyText, style = Stroke(3.5f))
    drawPath(right, DeepNavyText, style = Stroke(3.5f))
}

private fun DrawScope.drawAnalogClock(hour: Float, minute: Float) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = minOf(size.width, size.height) * 0.42f
    drawCircle(Color(0xFFFFF8E1), radius = r, center = Offset(cx, cy))
    drawCircle(SkyBluePrimary, radius = r, center = Offset(cx, cy), style = Stroke(6f))

    // Hour tick marks
    for (i in 0 until 12) {
        val a = -PI / 2 + (2 * PI * i / 12)
        val inner = if (i % 3 == 0) r * 0.76f else r * 0.85f
        val p1 = Offset(cx + (inner * cos(a)).toFloat(), cy + (inner * sin(a)).toFloat())
        val p2 = Offset(cx + (r * 0.94f * cos(a)).toFloat(), cy + (r * 0.94f * sin(a)).toFloat())
        drawLine(DeepNavyText, p1, p2, strokeWidth = if (i % 3 == 0) 4.5f else 2.5f)
    }

    // Hour hand (short, thick)
    val hourAngle = -PI / 2 + (2 * PI * (hour % 12f) / 12f)
    drawLine(
        color = DeepNavyText,
        start = Offset(cx, cy),
        end = Offset(cx + (r * 0.52f * cos(hourAngle)).toFloat(), cy + (r * 0.52f * sin(hourAngle)).toFloat()),
        strokeWidth = 7f,
        cap = StrokeCap.Round
    )
    // Minute hand (long)
    val minAngle = -PI / 2 + (2 * PI * (minute % 60f) / 60f)
    drawLine(
        color = CoralAccent,
        start = Offset(cx, cy),
        end = Offset(cx + (r * 0.78f * cos(minAngle)).toFloat(), cy + (r * 0.78f * sin(minAngle)).toFloat()),
        strokeWidth = 4.5f,
        cap = StrokeCap.Round
    )
    drawCircle(SunnyGold, radius = 6f, center = Offset(cx, cy))
}

private fun DrawScope.drawFractionPie(parts: Int, shaded: Int) {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = minOf(size.width, size.height) * 0.40f
    val sweep = 360f / parts
    val topLeft = Offset(cx - r, cy - r)
    val arcSize = Size(r * 2f, r * 2f)

    for (i in 0 until parts) {
        val start = -90f + i * sweep
        drawArc(
            color = if (i < shaded) SunnyGold else Color(0xFFEDF2F7),
            startAngle = start,
            sweepAngle = sweep,
            useCenter = true,
            topLeft = topLeft,
            size = arcSize
        )
        drawArc(
            color = DeepNavyText,
            startAngle = start,
            sweepAngle = sweep,
            useCenter = true,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(3.5f)
        )
    }
}

private fun DrawScope.drawApples(count: Int) {
    val spacing = size.width / (count + 1)
    val cy = size.height / 2f + 6f
    for (i in 1..count) {
        val x = spacing * i
        drawCircle(CoralAccent, radius = 22f, center = Offset(x, cy))
        drawLine(Color(0xFF6D4C41), Offset(x, cy - 20f), Offset(x + 2f, cy - 32f), strokeWidth = 4f)
        drawOval(Color(0xFF4CAF50), topLeft = Offset(x + 2f, cy - 34f), size = Size(16f, 9f))
    }
}

private fun DrawScope.drawStars(count: Int) {
    val cols = 4
    val cellW = size.width / (cols + 1)
    for (i in 0 until count) {
        val row = i / cols
        val col = i % cols
        val cx = cellW * (col + 1) + (if (row == 1) cellW * 0.45f else 0f)
        val cy = if (row == 0) size.height * 0.34f else size.height * 0.68f
        drawStarShape(Offset(cx, cy), outerR = 20f, innerR = 9f, color = SunnyGold)
    }
}

private fun DrawScope.drawStarShape(center: Offset, outerR: Float, innerR: Float, color: Color) {
    val path = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerR else innerR
        val angle = -PI / 2 + (PI * i / 5)
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
    drawPath(path, color = DeepNavyText, style = Stroke(2.2f))
}

private fun DrawScope.drawBlocksGrid() {
    val colors = listOf(SkyBluePrimary, SunnyGold, CoralAccent, MintGreen)
    val box = 26f
    val gap = 10f
    val startX = (size.width - (3 * box + 2 * gap)) / 2f
    val startY = (size.height - (3 * box + 2 * gap)) / 2f
    for (r in 0 until 3) {
        for (c in 0 until 3) {
            val tl = Offset(startX + c * (box + gap), startY + r * (box + gap))
            drawRoundRect(
                color = colors[(r * 3 + c) % colors.size],
                topLeft = tl,
                size = Size(box, box),
                cornerRadius = CornerRadius(6f, 6f)
            )
            drawRoundRect(
                color = DeepNavyText,
                topLeft = tl,
                size = Size(box, box),
                cornerRadius = CornerRadius(6f, 6f),
                style = Stroke(2.2f)
            )
        }
    }
}

private fun DrawScope.drawPatternCircleSquare() {
    val step = size.width / 6f
    val cy = size.height / 2f
    for (i in 0 until 4) {
        val cx = step * (i + 1)
        if (i % 2 == 0) {
            drawCircle(SkyBluePrimary, radius = 20f, center = Offset(cx, cy))
        } else {
            drawRect(CoralAccent, topLeft = Offset(cx - 18f, cy - 18f), size = Size(36f, 36f))
        }
    }
    // Question box at slot 5
    val qx = step * 5
    drawRoundRect(
        color = SunnyGoldLight,
        topLeft = Offset(qx - 22f, cy - 22f),
        size = Size(44f, 44f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = SunnyGold,
        topLeft = Offset(qx - 22f, cy - 22f),
        size = Size(44f, 44f),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(3.5f)
    )
}

private fun DrawScope.drawPatternTriangleStar() {
    val step = size.width / 6f
    val cy = size.height / 2f
    for (i in 0 until 4) {
        val cx = step * (i + 1)
        if (i % 2 == 0) {
            val p = Path().apply {
                moveTo(cx, cy - 20f)
                lineTo(cx + 20f, cy + 16f)
                lineTo(cx - 20f, cy + 16f)
                close()
            }
            drawPath(p, MintGreen)
        } else {
            drawStarShape(Offset(cx, cy), outerR = 20f, innerR = 9f, color = SunnyGold)
        }
    }
    val qx = step * 5
    drawRoundRect(
        color = SunnyGoldLight,
        topLeft = Offset(qx - 22f, cy - 22f),
        size = Size(44f, 44f),
        cornerRadius = CornerRadius(10f, 10f)
    )
    drawRoundRect(
        color = SkyBluePrimary,
        topLeft = Offset(qx - 22f, cy - 22f),
        size = Size(44f, 44f),
        cornerRadius = CornerRadius(10f, 10f),
        style = Stroke(3.5f)
    )
}

private fun DrawScope.drawPatternColorRgb() {
    val palette = listOf(Color(0xFFE53935), Color(0xFF43A047), Color(0xFF1E88E5))
    val step = size.width / 7f
    val cy = size.height / 2f
    for (i in 0 until 5) {
        drawCircle(palette[i % 3], radius = 20f, center = Offset(step * (i + 1), cy))
    }
    drawCircle(
        color = Color(0xFFE0E0E0),
        radius = 20f,
        center = Offset(step * 6, cy),
        style = Stroke(4f)
    )
}

private fun DrawScope.drawBangladeshFlag() {
    val w = size.width * 0.56f
    val h = w * 0.6f
    val tl = Offset((size.width - w) / 2f, (size.height - h) / 2f)
    drawRect(Color(0xFF006A4E), topLeft = tl, size = Size(w, h))
    drawCircle(
        color = Color(0xFFF42A41),
        radius = h * 0.33f,
        center = Offset(tl.x + w * 0.45f, tl.y + h * 0.5f)
    )
    drawRect(DeepNavyText, topLeft = tl, size = Size(w, h), style = Stroke(3f))
}

private fun DrawScope.drawTrafficLight() {
    val w = 52f
    val h = 114f
    val tl = Offset((size.width - w) / 2f, (size.height - h) / 2f)
    drawRoundRect(Color(0xFF2B2D42), topLeft = tl, size = Size(w, h), cornerRadius = CornerRadius(14f, 14f))
    drawCircle(Color(0xFFFF3B30), radius = 14f, center = Offset(size.width / 2f, tl.y + 24f))
    drawCircle(Color(0xFFFFCC00), radius = 14f, center = Offset(size.width / 2f, tl.y + 57f))
    drawCircle(Color(0xFF34C759), radius = 14f, center = Offset(size.width / 2f, tl.y + 90f))
}

private fun DrawScope.drawCompass() {
    val cx = size.width / 2f
    val cy = size.height / 2f
    val r = minOf(size.width, size.height) * 0.40f
    drawCircle(Color(0xFFE3F2FD), radius = r, center = Offset(cx, cy))
    drawCircle(SkyBluePrimary, radius = r, center = Offset(cx, cy), style = Stroke(4f))
    // North needle (red)
    val nPath = Path().apply {
        moveTo(cx, cy - r * 0.72f)
        lineTo(cx + 12f, cy)
        lineTo(cx - 12f, cy)
        close()
    }
    // South needle (slate)
    val sPath = Path().apply {
        moveTo(cx, cy + r * 0.72f)
        lineTo(cx + 12f, cy)
        lineTo(cx - 12f, cy)
        close()
    }
    drawPath(nPath, CoralAccent)
    drawPath(sPath, DeepNavyText)
    drawCircle(SunnyGold, radius = 6f, center = Offset(cx, cy))
}

private fun DrawScope.drawThermometer() {
    val cx = size.width / 2f
    val topY = size.height * 0.14f
    val botY = size.height * 0.78f
    drawRoundRect(
        color = Color(0xFFE0E7FF),
        topLeft = Offset(cx - 12f, topY),
        size = Size(24f, botY - topY),
        cornerRadius = CornerRadius(12f, 12f)
    )
    drawRoundRect(
        color = CoralAccent,
        topLeft = Offset(cx - 6f, topY + 26f),
        size = Size(12f, botY - topY - 22f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawCircle(CoralAccent, radius = 20f, center = Offset(cx, botY + 8f))
    drawRoundRect(
        color = DeepNavyText,
        topLeft = Offset(cx - 12f, topY),
        size = Size(24f, botY - topY),
        cornerRadius = CornerRadius(12f, 12f),
        style = Stroke(3f)
    )
}

private fun DrawScope.drawBalanceScale() {
    val cx = size.width / 2f
    val baseY = size.height * 0.84f
    val pivotY = size.height * 0.30f
    drawLine(DeepNavyText, Offset(cx, baseY), Offset(cx, pivotY), strokeWidth = 6f)
    drawLine(DeepNavyText, Offset(cx - 42f, baseY), Offset(cx + 42f, baseY), strokeWidth = 7f)
    // Level beam
    drawLine(SkyBluePrimary, Offset(cx - 90f, pivotY), Offset(cx + 90f, pivotY), strokeWidth = 6f)
    // Left and right pans
    drawLine(DeepNavyText, Offset(cx - 86f, pivotY), Offset(cx - 86f, pivotY + 42f), strokeWidth = 3f)
    drawLine(DeepNavyText, Offset(cx + 86f, pivotY), Offset(cx + 86f, pivotY + 42f), strokeWidth = 3f)
    drawArc(SunnyGold, 0f, 180f, true, Offset(cx - 114f, pivotY + 32f), Size(56f, 24f))
    drawArc(SunnyGold, 0f, 180f, true, Offset(cx + 58f, pivotY + 32f), Size(56f, 24f))
}

private fun DrawScope.drawMagnet() {
    val cx = size.width / 2f
    val cy = size.height / 2f
    drawArc(
        color = CoralAccent,
        startAngle = 180f,
        sweepAngle = 180f,
        useCenter = false,
        topLeft = Offset(cx - 42f, cy - 38f),
        size = Size(84f, 76f),
        style = Stroke(width = 20f, cap = StrokeCap.Butt)
    )
    drawRect(Color(0xFFB0BEC5), topLeft = Offset(cx - 52f, cy), size = Size(20f, 34f))
    drawRect(SkyBluePrimary, topLeft = Offset(cx + 32f, cy), size = Size(20f, 34f))
}

private fun DrawScope.drawSolarSystemSnippet() {
    val cx = size.width * 0.28f
    val cy = size.height / 2f
    drawCircle(SunnyGold, radius = 34f, center = Offset(cx, cy))
    drawCircle(
        color = Color(0xFFBBDEFB),
        radius = 86f,
        center = Offset(cx, cy),
        style = Stroke(2.5f)
    )
    drawCircle(SkyBluePrimary, radius = 14f, center = Offset(cx + 86f, cy))
    drawCircle(MintGreen, radius = 6f, center = Offset(cx + 80f, cy - 5f))
}
