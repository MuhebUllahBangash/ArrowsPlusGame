package com.arrowpulse.game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun IconHeartCustom(filled: Boolean, activeColor: Color, emptyColor: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val p = Path().apply {
            moveTo(w * 0.50f, h * 0.84f)
            cubicTo(w * 0.14f, h * 0.62f, w * 0.08f, h * 0.34f, w * 0.24f, h * 0.22f)
            cubicTo(w * 0.36f, h * 0.13f, w * 0.48f, h * 0.22f, w * 0.50f, h * 0.32f)
            cubicTo(w * 0.52f, h * 0.22f, w * 0.64f, h * 0.13f, w * 0.76f, h * 0.22f)
            cubicTo(w * 0.92f, h * 0.34f, w * 0.86f, h * 0.62f, w * 0.50f, h * 0.84f)
            close()
        }
        if (filled) {
            drawPath(p, activeColor)
        } else {
            drawPath(p, emptyColor.copy(alpha = 0.25f))
            drawPath(p, emptyColor, style = Stroke(w * 0.08f, join = StrokeJoin.Round))
        }
    }
}

@Composable
fun IconBrokenHeartCustom(color: Color, size: Dp = 56.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val p = Path().apply {
            moveTo(w * 0.50f, h * 0.86f)
            cubicTo(w * 0.12f, h * 0.62f, w * 0.08f, h * 0.34f, w * 0.24f, h * 0.21f)
            cubicTo(w * 0.36f, h * 0.12f, w * 0.48f, h * 0.21f, w * 0.50f, h * 0.31f)
            cubicTo(w * 0.52f, h * 0.21f, w * 0.64f, h * 0.12f, w * 0.76f, h * 0.21f)
            cubicTo(w * 0.92f, h * 0.34f, w * 0.88f, h * 0.62f, w * 0.50f, h * 0.86f)
            close()
        }
        drawPath(p, color)
        val crack = Path().apply {
            moveTo(w * 0.50f, h * 0.31f)
            lineTo(w * 0.44f, h * 0.48f)
            lineTo(w * 0.56f, h * 0.58f)
            lineTo(w * 0.48f, h * 0.76f)
        }
        drawPath(crack, Color.White, style = Stroke(w * 0.07f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconCoinCustom(size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        drawCircle(Color(0xFFF59E0B), radius = w * 0.44f)
        drawCircle(Color(0xFFFDE68A), radius = w * 0.31f, style = Stroke(w * 0.08f))
        drawLine(Color(0xFFFEF3C7), Offset(w * 0.50f, h * 0.32f), Offset(w * 0.50f, h * 0.68f), w * 0.10f, StrokeCap.Round)
    }
}

@Composable
fun IconBackArrow(color: Color, size: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val p = Path().apply {
            moveTo(w * 0.62f, h * 0.22f)
            lineTo(w * 0.32f, h * 0.50f)
            lineTo(w * 0.62f, h * 0.78f)
        }
        drawPath(p, color, style = Stroke(w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconNextArrow(color: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val sw = w * 0.11f
        drawLine(color, Offset(w * 0.20f, h * 0.50f), Offset(w * 0.78f, h * 0.50f), sw, StrokeCap.Round)
        val p = Path().apply {
            moveTo(w * 0.54f, h * 0.26f)
            lineTo(w * 0.80f, h * 0.50f)
            lineTo(w * 0.54f, h * 0.74f)
        }
        drawPath(p, color, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconHintBulb(color: Color, size: Dp = 28.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val sw = w * 0.095f
        drawCircle(color, radius = w * 0.25f, center = Offset(w * 0.50f, h * 0.40f), style = Stroke(sw))
        drawLine(color, Offset(w * 0.38f, h * 0.72f), Offset(w * 0.62f, h * 0.72f), sw, StrokeCap.Round)
        drawLine(color, Offset(w * 0.42f, h * 0.85f), Offset(w * 0.58f, h * 0.85f), sw, StrokeCap.Round)
        drawLine(color, Offset(w * 0.50f, h * 0.07f), Offset(w * 0.50f, h * 0.13f), sw * 0.85f, StrokeCap.Round)
        drawLine(color, Offset(w * 0.22f, h * 0.20f), Offset(w * 0.27f, h * 0.25f), sw * 0.85f, StrokeCap.Round)
        drawLine(color, Offset(w * 0.78f, h * 0.20f), Offset(w * 0.73f, h * 0.25f), sw * 0.85f, StrokeCap.Round)
    }
}

@Composable
fun IconResetLoop(color: Color, size: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val sw = w * 0.105f
        drawArc(
            color = color,
            startAngle = -55f,
            sweepAngle = 290f,
            useCenter = false,
            topLeft = Offset(w * 0.18f, h * 0.18f),
            size = Size(w * 0.64f, h * 0.64f),
            style = Stroke(sw, cap = StrokeCap.Round)
        )
        val p = Path().apply {
            moveTo(w * 0.78f, h * 0.16f)
            lineTo(w * 0.80f, h * 0.36f)
            lineTo(w * 0.60f, h * 0.34f)
        }
        drawPath(p, color, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconSoundSpeaker(enabled: Boolean, color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val sw = w * 0.10f
        val body = Path().apply {
            moveTo(w * 0.16f, h * 0.38f)
            lineTo(w * 0.32f, h * 0.38f)
            lineTo(w * 0.50f, h * 0.22f)
            lineTo(w * 0.50f, h * 0.78f)
            lineTo(w * 0.32f, h * 0.62f)
            lineTo(w * 0.16f, h * 0.62f)
            close()
        }
        drawPath(body, color, style = Stroke(sw, join = StrokeJoin.Round))
        if (enabled) {
            drawArc(color, -45f, 90f, false, Offset(w * 0.52f, h * 0.32f), Size(w * 0.24f, h * 0.36f), style = Stroke(sw, cap = StrokeCap.Round))
            drawArc(color, -45f, 90f, false, Offset(w * 0.56f, h * 0.20f), Size(w * 0.34f, h * 0.60f), style = Stroke(sw, cap = StrokeCap.Round))
        } else {
            drawLine(color, Offset(w * 0.64f, h * 0.36f), Offset(w * 0.86f, h * 0.64f), sw, StrokeCap.Round)
            drawLine(color, Offset(w * 0.86f, h * 0.36f), Offset(w * 0.64f, h * 0.64f), sw, StrokeCap.Round)
        }
    }
}

@Composable
fun IconMapGrid(color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val sw = w * 0.095f
        val box = Size(w * 0.30f, h * 0.30f)
        val r = CornerRadius(w * 0.08f, w * 0.08f)
        drawRoundRect(color, Offset(w * 0.15f, h * 0.15f), box, r, Stroke(sw))
        drawRoundRect(color, Offset(w * 0.55f, h * 0.15f), box, r, Stroke(sw))
        drawRoundRect(color, Offset(w * 0.15f, h * 0.55f), box, r, Stroke(sw))
        drawRoundRect(color, Offset(w * 0.55f, h * 0.55f), box, r, Stroke(sw))
    }
}

@Composable
fun IconRankCrown(color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val sw = w * 0.095f
        val p = Path().apply {
            moveTo(w * 0.16f, h * 0.72f)
            lineTo(w * 0.20f, h * 0.32f)
            lineTo(w * 0.38f, h * 0.50f)
            lineTo(w * 0.50f, h * 0.24f)
            lineTo(w * 0.62f, h * 0.50f)
            lineTo(w * 0.80f, h * 0.32f)
            lineTo(w * 0.84f, h * 0.72f)
            close()
        }
        drawPath(p, color, style = Stroke(sw, join = StrokeJoin.Round))
    }
}

@Composable
fun IconCheckCircle(circleBg: Color, borderColor: Color, checkColor: Color, size: Dp = 64.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        drawCircle(circleBg, radius = w * 0.46f)
        drawCircle(borderColor, radius = w * 0.46f, style = Stroke(w * 0.06f))
        val p = Path().apply {
            moveTo(w * 0.29f, h * 0.52f)
            lineTo(w * 0.44f, h * 0.66f)
            lineTo(w * 0.72f, h * 0.35f)
        }
        drawPath(p, checkColor, style = Stroke(w * 0.08f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconLockMini(color: Color, size: Dp = 15.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val sw = w * 0.11f
        drawArc(color, 180f, 180f, false, Offset(w * 0.30f, h * 0.14f), Size(w * 0.40f, h * 0.42f), style = Stroke(sw, cap = StrokeCap.Round))
        drawRoundRect(color, Offset(w * 0.22f, h * 0.44f), Size(w * 0.56f, h * 0.42f), CornerRadius(w * 0.10f), style = Stroke(sw))
    }
}

@Composable
fun IconSettingsGear(color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val sw = w * 0.09f
        drawCircle(color, radius = w * 0.16f, style = Stroke(sw))
        drawCircle(color, radius = w * 0.34f, style = Stroke(sw))
        for (i in 0 until 6) {
            val angle = Math.toRadians(i * 60.0)
            val x1 = w * 0.5f + (w * 0.34f * kotlin.math.cos(angle)).toFloat()
            val y1 = h * 0.5f + (h * 0.34f * kotlin.math.sin(angle)).toFloat()
            val x2 = w * 0.5f + (w * 0.45f * kotlin.math.cos(angle)).toFloat()
            val y2 = h * 0.5f + (h * 0.45f * kotlin.math.sin(angle)).toFloat()
            drawLine(color, Offset(x1, y1), Offset(x2, y2), sw * 1.15f, StrokeCap.Round)
        }
    }
}

@Composable
fun IconGlobeCustom(color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val sw = w * 0.085f
        drawCircle(color, radius = w * 0.40f, style = Stroke(sw))
        drawOval(color, Offset(w * 0.32f, h * 0.10f), Size(w * 0.36f, h * 0.80f), style = Stroke(sw * 0.85f))
        drawLine(color, Offset(w * 0.12f, h * 0.50f), Offset(w * 0.88f, h * 0.50f), sw * 0.85f)
        drawLine(color, Offset(w * 0.18f, h * 0.30f), Offset(w * 0.82f, h * 0.30f), sw * 0.75f)
        drawLine(color, Offset(w * 0.18f, h * 0.70f), Offset(w * 0.82f, h * 0.70f), sw * 0.75f)
    }
}

@Composable
fun IconStarCustom(filled: Boolean, color: Color, size: Dp = 24.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val cx = w * 0.5f; val cy = h * 0.52f
        val outerR = w * 0.44f; val innerR = w * 0.20f
        val p = Path()
        for (i in 0 until 10) {
            val r = if (i % 2 == 0) outerR else innerR
            val ang = Math.toRadians(-90.0 + i * 36.0)
            val px = cx + (r * kotlin.math.cos(ang)).toFloat()
            val py = cy + (r * kotlin.math.sin(ang)).toFloat()
            if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
        }
        p.close()
        if (filled) drawPath(p, color)
        else drawPath(p, color, style = Stroke(w * 0.08f, join = StrokeJoin.Round))
    }
}

@Composable
fun IconShieldCustom(color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val sw = w * 0.09f
        val p = Path().apply {
            moveTo(w * 0.50f, h * 0.12f)
            lineTo(w * 0.84f, h * 0.25f)
            lineTo(w * 0.84f, h * 0.52f)
            cubicTo(w * 0.84f, h * 0.72f, w * 0.65f, h * 0.84f, w * 0.50f, h * 0.90f)
            cubicTo(w * 0.35f, h * 0.84f, w * 0.16f, h * 0.72f, w * 0.16f, h * 0.52f)
            lineTo(w * 0.16f, h * 0.25f)
            close()
        }
        drawPath(p, color, style = Stroke(sw, join = StrokeJoin.Round))
        val tick = Path().apply {
            moveTo(w * 0.36f, h * 0.51f)
            lineTo(w * 0.46f, h * 0.61f)
            lineTo(w * 0.66f, h * 0.40f)
        }
        drawPath(tick, color, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconDocTermsCustom(color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val sw = w * 0.09f
        drawRoundRect(color, Offset(w * 0.20f, h * 0.12f), Size(w * 0.60f, h * 0.76f), CornerRadius(w * 0.10f), Stroke(sw))
        drawLine(color, Offset(w * 0.33f, h * 0.35f), Offset(w * 0.67f, h * 0.35f), sw, StrokeCap.Round)
        drawLine(color, Offset(w * 0.33f, h * 0.52f), Offset(w * 0.67f, h * 0.52f), sw, StrokeCap.Round)
        drawLine(color, Offset(w * 0.33f, h * 0.69f), Offset(w * 0.56f, h * 0.69f), sw, StrokeCap.Round)
    }
}

@Composable
fun IconShareCustom(color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val sw = w * 0.09f
        val p1 = Offset(w * 0.25f, h * 0.50f)
        val p2 = Offset(w * 0.72f, h * 0.24f)
        val p3 = Offset(w * 0.72f, h * 0.76f)
        drawLine(color, p1, p2, sw, StrokeCap.Round)
        drawLine(color, p1, p3, sw, StrokeCap.Round)
        drawCircle(color, w * 0.11f, p1)
        drawCircle(color, w * 0.11f, p2)
        drawCircle(color, w * 0.11f, p3)
    }
}

@Composable
fun IconFeedbackCustom(color: Color, size: Dp = 22.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val sw = w * 0.09f
        val p = Path().apply {
            moveTo(w * 0.16f, h * 0.22f)
            lineTo(w * 0.84f, h * 0.22f)
            lineTo(w * 0.84f, h * 0.68f)
            lineTo(w * 0.42f, h * 0.68f)
            lineTo(w * 0.22f, h * 0.84f)
            lineTo(w * 0.24f, h * 0.68f)
            lineTo(w * 0.16f, h * 0.68f)
            close()
        }
        drawPath(p, color, style = Stroke(sw, join = StrokeJoin.Round))
        drawLine(color, Offset(w * 0.32f, h * 0.40f), Offset(w * 0.68f, h * 0.40f), sw, StrokeCap.Round)
        drawLine(color, Offset(w * 0.32f, h * 0.54f), Offset(w * 0.55f, h * 0.54f), sw, StrokeCap.Round)
    }
}

@Composable
fun IconChevronRight(color: Color, size: Dp = 18.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val p = Path().apply {
            moveTo(w * 0.36f, h * 0.24f)
            lineTo(w * 0.64f, h * 0.50f)
            lineTo(w * 0.36f, h * 0.76f)
        }
        drawPath(p, color, style = Stroke(w * 0.11f, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}

@Composable
fun IconExitDoor(color: Color, size: Dp = 20.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width; val h = this.size.height
        val sw = w * 0.095f
        val frame = Path().apply {
            moveTo(w * 0.56f, h * 0.22f)
            lineTo(w * 0.24f, h * 0.22f)
            lineTo(w * 0.24f, h * 0.78f)
            lineTo(w * 0.56f, h * 0.78f)
        }
        drawPath(frame, color, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
        drawLine(color, Offset(w * 0.44f, h * 0.50f), Offset(w * 0.84f, h * 0.50f), sw, StrokeCap.Round)
        val tip = Path().apply {
            moveTo(w * 0.68f, h * 0.34f)
            lineTo(w * 0.85f, h * 0.50f)
            lineTo(w * 0.68f, h * 0.66f)
        }
        drawPath(tip, color, style = Stroke(sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
    }
}