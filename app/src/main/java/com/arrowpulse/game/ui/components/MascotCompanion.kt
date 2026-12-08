package com.arrowpulse.game.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpulse.game.model.RankTier
import com.arrowpulse.game.ui.theme.AppColors

@Composable
fun AnimatedStageMascot(
    rank: RankTier,
    label: String = "Let's Go!",
    modifier: Modifier = Modifier
) {
    val inf = rememberInfiniteTransition(label = "stageMascot")
    val waveAngle by inf.animateFloat(
        initialValue = -22f,
        targetValue = 26f,
        animationSpec = infiniteRepeatable(tween(420, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pawWave"
    )
    val bobY by inf.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(tween(950, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )
    val tailSwing by inf.animateFloat(
        initialValue = -14f,
        targetValue = 18f,
        animationSpec = infiniteRepeatable(tween(650, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tail"
    )
    val blinkProgress by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = keyframes {
                durationMillis = 3200
                0f at 0
                0f at 2900
                1f at 3020
                0f at 3160
            },
            repeatMode = RepeatMode.Restart
        ),
        label = "blink"
    )

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xF5FFFFFF),
            shadowElevation = 4.dp
        ) {
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.ExtraBold,
                color = rank.accentColor,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
        }
        Spacer(Modifier.height(2.dp))

        Crossfade(
            targetState = rank,
            animationSpec = tween(durationMillis = 500),
            label = "mascotCrossfade"
        ) { activeRank ->
            Canvas(modifier = Modifier.size(88.dp)) {
                val w = size.width
                val h = size.height
                val oy = bobY

                // Ground shadow
                drawOval(
                    color = Color(0xFF0F172A).copy(alpha = 0.14f),
                    topLeft = Offset(w * 0.22f, h * 0.85f),
                    size = Size(w * 0.56f, h * 0.10f)
                )

                when (activeRank) {
                    RankTier.BRONZE   -> drawCat(w, h, oy, waveAngle, tailSwing, blinkProgress)
                    RankTier.SILVER   -> drawDog(w, h, oy, waveAngle, tailSwing, blinkProgress)
                    RankTier.GOLD     -> drawHen(w, h, oy, waveAngle, blinkProgress)
                    RankTier.PLATINUM -> drawElephant(w, h, oy, waveAngle, tailSwing, blinkProgress)
                    RankTier.DIAMOND  -> drawBunny(w, h, oy, waveAngle, tailSwing, blinkProgress)
                    RankTier.LEGEND   -> drawRoyalPanda(w, h, oy, waveAngle, blinkProgress)
                }
            }
        }
    }
}

private fun DrawScope.drawEyesAndSmile(w: Float, h: Float, oy: Float, blink: Float, noseColor: Color, eyeYRatio: Float = 0.34f) {
    val eyeH = (h * 0.065f) * (1f - blink * 0.85f)
    val eyeY = h * eyeYRatio + oy + (h * 0.065f - eyeH) * 0.5f
    drawOval(Color(0xFF1E293B), Offset(w * 0.35f, eyeY), Size(w * 0.065f, eyeH))
    drawOval(Color(0xFF1E293B), Offset(w * 0.58f, eyeY), Size(w * 0.065f, eyeH))
    if (blink < 0.3f) {
        drawCircle(Color.White, w * 0.015f, Offset(w * 0.37f, h * (eyeYRatio + 0.015f) + oy))
        drawCircle(Color.White, w * 0.015f, Offset(w * 0.60f, h * (eyeYRatio + 0.015f) + oy))
    }
    drawCircle(Color(0xFFFDA4AF).copy(alpha = 0.65f), w * 0.045f, Offset(w * 0.30f, h * (eyeYRatio + 0.09f) + oy))
    drawCircle(Color(0xFFFDA4AF).copy(alpha = 0.65f), w * 0.045f, Offset(w * 0.70f, h * (eyeYRatio + 0.09f) + oy))
    drawCircle(noseColor, w * 0.028f, Offset(w * 0.50f, h * (eyeYRatio + 0.07f) + oy))

    val smile = Path().apply {
        moveTo(w * 0.44f, h * (eyeYRatio + 0.11f) + oy)
        quadraticTo(w * 0.50f, h * (eyeYRatio + 0.15f) + oy, w * 0.56f, h * (eyeYRatio + 0.11f) + oy)
    }
    drawPath(smile, Color(0xFF1E293B), style = Stroke(w * 0.025f, cap = StrokeCap.Round))
}

private fun DrawScope.drawWavingArm(w: Float, h: Float, oy: Float, waveAngle: Float, armColor: Color, pawColor: Color) {
    rotate(degrees = waveAngle, pivot = Offset(w * 0.71f, h * 0.60f + oy)) {
        drawRoundRect(
            color = armColor,
            topLeft = Offset(w * 0.69f, h * 0.38f + oy),
            size = Size(w * 0.13f, h * 0.25f),
            cornerRadius = CornerRadius(w * 0.065f, w * 0.065f)
        )
        drawCircle(color = pawColor, radius = w * 0.068f, center = Offset(w * 0.755f, h * 0.39f + oy))
    }
}

private fun DrawScope.drawCat(w: Float, h: Float, oy: Float, waveAngle: Float, tailSwing: Float, blink: Float) {
    rotate(degrees = tailSwing, pivot = Offset(w * 0.26f, h * 0.72f + oy)) {
        val tail = Path().apply {
            moveTo(w * 0.28f, h * 0.73f + oy)
            cubicTo(w * 0.08f, h * 0.68f + oy, w * 0.08f, h * 0.45f + oy, w * 0.18f, h * 0.44f + oy)
        }
        drawPath(tail, Color(0xFFF59E0B), style = Stroke(w * 0.09f, cap = StrokeCap.Round))
    }
    drawRoundRect(Color(0xFFFBBF24), Offset(w * 0.26f, h * 0.48f + oy), Size(w * 0.48f, h * 0.38f), CornerRadius(w * 0.22f))
    drawOval(Color(0xFFFFFBEB), Offset(w * 0.35f, h * 0.56f + oy), Size(w * 0.30f, h * 0.26f))

    val leftEar = Path().apply { moveTo(w * 0.26f, h * 0.32f + oy); lineTo(w * 0.24f, h * 0.12f + oy); lineTo(w * 0.42f, h * 0.22f + oy); close() }
    val rightEar = Path().apply { moveTo(w * 0.74f, h * 0.32f + oy); lineTo(w * 0.76f, h * 0.12f + oy); lineTo(w * 0.58f, h * 0.22f + oy); close() }
    drawPath(leftEar, Color(0xFFF59E0B)); drawPath(rightEar, Color(0xFFF59E0B))
    val innerL = Path().apply { moveTo(w * 0.29f, h * 0.28f + oy); lineTo(w * 0.28f, h * 0.17f + oy); lineTo(w * 0.38f, h * 0.23f + oy); close() }
    val innerR = Path().apply { moveTo(w * 0.71f, h * 0.28f + oy); lineTo(w * 0.72f, h * 0.17f + oy); lineTo(w * 0.62f, h * 0.23f + oy); close() }
    drawPath(innerL, Color(0xFFFDA4AF)); drawPath(innerR, Color(0xFFFDA4AF))

    drawOval(Color(0xFFFCD34D), Offset(w * 0.22f, h * 0.18f + oy), Size(w * 0.56f, h * 0.40f))
    drawEyesAndSmile(w, h, oy, blink, Color(0xFFF43F5E))
    drawOval(Color(0xFFFFFBEB), Offset(w * 0.25f, h * 0.64f + oy), Size(w * 0.13f, h * 0.11f))
    drawWavingArm(w, h, oy, waveAngle, Color(0xFFFCD34D), Color(0xFFFFFBEB))
}

private fun DrawScope.drawDog(w: Float, h: Float, oy: Float, waveAngle: Float, tailSwing: Float, blink: Float) {
    // Wagging happy puppy tail
    rotate(degrees = tailSwing * 1.4f, pivot = Offset(w * 0.26f, h * 0.73f + oy)) {
        val tail = Path().apply {
            moveTo(w * 0.28f, h * 0.73f + oy)
            quadraticTo(w * 0.10f, h * 0.62f + oy, w * 0.15f, h * 0.50f + oy)
        }
        drawPath(tail, Color(0xFFB45309), style = Stroke(w * 0.085f, cap = StrokeCap.Round))
    }
    // Puppy body
    drawRoundRect(Color(0xFFD97706), Offset(w * 0.26f, h * 0.48f + oy), Size(w * 0.48f, h * 0.38f), CornerRadius(w * 0.22f))
    drawOval(Color(0xFFFEF3C7), Offset(w * 0.35f, h * 0.56f + oy), Size(w * 0.30f, h * 0.26f))

    // Floppy puppy ears!
    rotate(degrees = tailSwing * 0.4f, pivot = Offset(w * 0.23f, h * 0.28f + oy)) {
        drawRoundRect(Color(0xFF92400E), Offset(w * 0.14f, h * 0.24f + oy), Size(w * 0.15f, h * 0.27f), CornerRadius(w * 0.08f))
    }
    rotate(degrees = -tailSwing * 0.4f, pivot = Offset(w * 0.77f, h * 0.28f + oy)) {
        drawRoundRect(Color(0xFF92400E), Offset(w * 0.71f, h * 0.24f + oy), Size(w * 0.15f, h * 0.27f), CornerRadius(w * 0.08f))
    }

    // Round Puppy Head + cream muzzle patch
    drawOval(Color(0xFFF59E0B), Offset(w * 0.22f, h * 0.18f + oy), Size(w * 0.56f, h * 0.40f))
    drawOval(Color(0xFFFEF3C7), Offset(w * 0.35f, h * 0.36f + oy), Size(w * 0.30f, h * 0.18f))
    drawEyesAndSmile(w, h, oy, blink, Color(0xFF1E293B))
    // Cute little pink puppy tongue
    drawOval(Color(0xFFFB7185), Offset(w * 0.47f, h * 0.47f + oy), Size(w * 0.06f, h * 0.055f))
    drawOval(Color(0xFFFEF3C7), Offset(w * 0.25f, h * 0.64f + oy), Size(w * 0.13f, h * 0.11f))
    drawWavingArm(w, h, oy, waveAngle, Color(0xFFF59E0B), Color(0xFFFEF3C7))
}

private fun DrawScope.drawHen(w: Float, h: Float, oy: Float, waveAngle: Float, blink: Float) {
    // Little orange feet
    drawLine(Color(0xFFEA580C), Offset(w * 0.40f, h * 0.80f + oy), Offset(w * 0.38f, h * 0.88f + oy), w * 0.05f, StrokeCap.Round)
    drawLine(Color(0xFFEA580C), Offset(w * 0.60f, h * 0.80f + oy), Offset(w * 0.62f, h * 0.88f + oy), w * 0.05f, StrokeCap.Round)

    // Red comb on top of head!
    drawCircle(Color(0xFFEF4444), w * 0.075f, Offset(w * 0.43f, h * 0.16f + oy))
    drawCircle(Color(0xFFEF4444), w * 0.085f, Offset(w * 0.51f, h * 0.13f + oy))
    drawCircle(Color(0xFFEF4444), w * 0.070f, Offset(w * 0.59f, h * 0.17f + oy))

    // Plump golden-cream Hen body
    drawOval(Color(0xFFFFFBEB), Offset(w * 0.22f, h * 0.24f + oy), Size(w * 0.56f, h * 0.60f))
    drawOval(Color(0xFFFEF3C7), Offset(w * 0.30f, h * 0.45f + oy), Size(w * 0.40f, h * 0.34f))

    // Left resting wing
    drawOval(Color(0xFFFDE68A), Offset(w * 0.18f, h * 0.48f + oy), Size(w * 0.14f, h * 0.22f))

    // Right WAVING Wing!
    rotate(degrees = waveAngle * 1.1f, pivot = Offset(w * 0.72f, h * 0.52f + oy)) {
        drawOval(Color(0xFFFCD34D), Offset(w * 0.69f, h * 0.35f + oy), Size(w * 0.17f, h * 0.24f))
    }

    // Eyes + Orange Beak + Red Wattle
    val eyeH = (h * 0.065f) * (1f - blink * 0.85f)
    drawOval(Color(0xFF1E293B), Offset(w * 0.35f, h * 0.34f + oy + (h * 0.065f - eyeH) * 0.5f), Size(w * 0.065f, eyeH))
    drawOval(Color(0xFF1E293B), Offset(w * 0.58f, h * 0.34f + oy + (h * 0.065f - eyeH) * 0.5f), Size(w * 0.065f, eyeH))
    if (blink < 0.3f) {
        drawCircle(Color.White, w * 0.015f, Offset(w * 0.37f, h * 0.355f + oy))
        drawCircle(Color.White, w * 0.015f, Offset(w * 0.60f, h * 0.355f + oy))
    }
    drawCircle(Color(0xFFFDA4AF).copy(alpha = 0.7f), w * 0.045f, Offset(w * 0.30f, h * 0.42f + oy))
    drawCircle(Color(0xFFFDA4AF).copy(alpha = 0.7f), w * 0.045f, Offset(w * 0.70f, h * 0.42f + oy))

    drawCircle(Color(0xFFEF4444), w * 0.036f, Offset(w * 0.50f, h * 0.48f + oy))
    val beak = Path().apply {
        moveTo(w * 0.43f, h * 0.41f + oy)
        lineTo(w * 0.57f, h * 0.41f + oy)
        lineTo(w * 0.50f, h * 0.47f + oy)
        close()
    }
    drawPath(beak, Color(0xFFF59E0B))
}

private fun DrawScope.drawElephant(w: Float, h: Float, oy: Float, waveAngle: Float, tailSwing: Float, blink: Float) {
    // Big floppy baby elephant ears!
    rotate(degrees = tailSwing * 0.5f, pivot = Offset(w * 0.25f, h * 0.35f + oy)) {
        drawOval(Color(0xFF38BDF8), Offset(w * 0.08f, h * 0.20f + oy), Size(w * 0.24f, h * 0.32f))
        drawOval(Color(0xFFFBCFE8), Offset(w * 0.13f, h * 0.25f + oy), Size(w * 0.14f, h * 0.22f))
    }
    rotate(degrees = -tailSwing * 0.5f, pivot = Offset(w * 0.75f, h * 0.35f + oy)) {
        drawOval(Color(0xFF38BDF8), Offset(w * 0.68f, h * 0.20f + oy), Size(w * 0.24f, h * 0.32f))
        drawOval(Color(0xFFFBCFE8), Offset(w * 0.73f, h * 0.25f + oy), Size(w * 0.14f, h * 0.22f))
    }

    // Chubby Elephant Body & Head
    drawRoundRect(Color(0xFF0EA5E9), Offset(w * 0.26f, h * 0.50f + oy), Size(w * 0.48f, h * 0.36f), CornerRadius(w * 0.22f))
    drawOval(Color(0xFFE0F2FE), Offset(w * 0.36f, h * 0.58f + oy), Size(w * 0.28f, h * 0.24f))
    drawOval(Color(0xFF7DD3FC), Offset(w * 0.22f, h * 0.19f + oy), Size(w * 0.56f, h * 0.40f))

    // Eyes & cheeks
    val eyeH = (h * 0.065f) * (1f - blink * 0.85f)
    drawOval(Color(0xFF0F172A), Offset(w * 0.34f, h * 0.33f + oy + (h * 0.065f - eyeH) * 0.5f), Size(w * 0.065f, eyeH))
    drawOval(Color(0xFF0F172A), Offset(w * 0.59f, h * 0.33f + oy + (h * 0.065f - eyeH) * 0.5f), Size(w * 0.065f, eyeH))
    if (blink < 0.3f) {
        drawCircle(Color.White, w * 0.015f, Offset(w * 0.36f, h * 0.345f + oy))
        drawCircle(Color.White, w * 0.015f, Offset(w * 0.61f, h * 0.345f + oy))
    }
    drawCircle(Color(0xFFFBCFE8), w * 0.045f, Offset(w * 0.30f, h * 0.42f + oy))
    drawCircle(Color(0xFFFBCFE8), w * 0.045f, Offset(w * 0.70f, h * 0.42f + oy))

    // Cute Waving Trunk!
    rotate(degrees = waveAngle * 0.85f, pivot = Offset(w * 0.50f, h * 0.41f + oy)) {
        val trunk = Path().apply {
            moveTo(w * 0.50f, h * 0.40f + oy)
            cubicTo(w * 0.50f, h * 0.56f + oy, w * 0.64f, h * 0.56f + oy, w * 0.65f, h * 0.44f + oy)
        }
        drawPath(trunk, Color(0xFF38BDF8), style = Stroke(w * 0.105f, cap = StrokeCap.Round))
    }
    drawOval(Color(0xFFE0F2FE), Offset(w * 0.25f, h * 0.64f + oy), Size(w * 0.13f, h * 0.11f))
    drawWavingArm(w, h, oy, waveAngle, Color(0xFF38BDF8), Color(0xFFE0F2FE))
}

private fun DrawScope.drawBunny(w: Float, h: Float, oy: Float, waveAngle: Float, tailSwing: Float, blink: Float) {
    // Tall cute bunny ears!
    rotate(degrees = tailSwing * 0.4f - 6f, pivot = Offset(w * 0.37f, h * 0.24f + oy)) {
        drawOval(Color(0xFFEFF6FF), Offset(w * 0.30f, h * 0.02f + oy), Size(w * 0.13f, h * 0.26f))
        drawOval(Color(0xFFFBCFE8), Offset(w * 0.33f, h * 0.06f + oy), Size(w * 0.07f, h * 0.18f))
    }
    rotate(degrees = -tailSwing * 0.4f + 6f, pivot = Offset(w * 0.63f, h * 0.24f + oy)) {
        drawOval(Color(0xFFEFF6FF), Offset(w * 0.57f, h * 0.02f + oy), Size(w * 0.13f, h * 0.26f))
        drawOval(Color(0xFFFBCFE8), Offset(w * 0.60f, h * 0.06f + oy), Size(w * 0.07f, h * 0.18f))
    }

    drawRoundRect(Color(0xFFDBEAFE), Offset(w * 0.26f, h * 0.50f + oy), Size(w * 0.48f, h * 0.36f), CornerRadius(w * 0.22f))
    drawOval(Color.White, Offset(w * 0.35f, h * 0.57f + oy), Size(w * 0.30f, h * 0.24f))
    drawOval(Color(0xFFEFF6FF), Offset(w * 0.22f, h * 0.22f + oy), Size(w * 0.56f, h * 0.36f))

    drawEyesAndSmile(w, h, oy, blink, Color(0xFFF472B6), eyeYRatio = 0.36f)
    drawOval(Color.White, Offset(w * 0.25f, h * 0.64f + oy), Size(w * 0.13f, h * 0.11f))
    drawWavingArm(w, h, oy, waveAngle, Color(0xFFBFDBFE), Color.White)
}

private fun DrawScope.drawRoyalPanda(w: Float, h: Float, oy: Float, waveAngle: Float, blink: Float) {
    // Panda black ears
    drawCircle(Color(0xFF312E81), w * 0.105f, Offset(w * 0.26f, h * 0.21f + oy))
    drawCircle(Color(0xFF312E81), w * 0.105f, Offset(w * 0.74f, h * 0.21f + oy))

    // Cute Gold Crown on Panda's head!
    val crown = Path().apply {
        moveTo(w * 0.38f, h * 0.18f + oy)
        lineTo(w * 0.39f, h * 0.07f + oy)
        lineTo(w * 0.46f, h * 0.12f + oy)
        lineTo(w * 0.50f, h * 0.05f + oy)
        lineTo(w * 0.54f, h * 0.12f + oy)
        lineTo(w * 0.61f, h * 0.07f + oy)
        lineTo(w * 0.62f, h * 0.18f + oy)
        close()
    }
    drawPath(crown, Color(0xFFF59E0B))

    // White Panda Body & Dark Royal Shoulder Band
    drawRoundRect(Color(0xFF312E81), Offset(w * 0.26f, h * 0.50f + oy), Size(w * 0.48f, h * 0.36f), CornerRadius(w * 0.22f))
    drawOval(Color.White, Offset(w * 0.33f, h * 0.58f + oy), Size(w * 0.34f, h * 0.26f))
    drawOval(Color.White, Offset(w * 0.22f, h * 0.19f + oy), Size(w * 0.56f, h * 0.38f))

    // Classic Panda Eye Patches
    drawOval(Color(0xFF312E81), Offset(w * 0.30f, h * 0.30f + oy), Size(w * 0.15f, h * 0.13f))
    drawOval(Color(0xFF312E81), Offset(w * 0.55f, h * 0.30f + oy), Size(w * 0.15f, h * 0.13f))

    val eyeH = (h * 0.055f) * (1f - blink * 0.85f)
    drawOval(Color.White, Offset(w * 0.35f, h * 0.34f + oy + (h * 0.055f - eyeH) * 0.5f), Size(w * 0.055f, eyeH))
    drawOval(Color.White, Offset(w * 0.595f, h * 0.34f + oy + (h * 0.055f - eyeH) * 0.5f), Size(w * 0.055f, eyeH))

    drawCircle(Color(0xFF1E293B), w * 0.028f, Offset(w * 0.50f, h * 0.43f + oy))
    val smile = Path().apply {
        moveTo(w * 0.44f, h * 0.47f + oy)
        quadraticTo(w * 0.50f, h * 0.51f + oy, w * 0.56f, h * 0.47f + oy)
    }
    drawPath(smile, Color(0xFF1E293B), style = Stroke(w * 0.025f, cap = StrokeCap.Round))

    drawOval(Color(0xFF4C1D95), Offset(w * 0.25f, h * 0.64f + oy), Size(w * 0.13f, h * 0.11f))
    drawWavingArm(w, h, oy, waveAngle, Color(0xFF312E81), Color(0xFFA78BFA))
}