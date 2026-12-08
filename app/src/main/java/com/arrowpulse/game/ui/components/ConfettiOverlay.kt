package com.arrowpulse.game.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import kotlin.math.sin
import kotlin.random.Random

private data class ConfettiPiece(
    var xRatio: Float,
    var y: Float,
    val vx: Float,
    var vy: Float,
    val w: Float,
    val h: Float,
    var rot: Float,
    val vRot: Float,
    val color: Color
)

@Composable
fun ConfettiOverlay(triggerKey: Int, pieceCount: Int = 95) {
    if (triggerKey <= 0) return

    val colors = remember {
        listOf(
            Color(0xFF4F46E5),
            Color(0xFF10B981),
            Color(0xFFF59E0B),
            Color(0xFFF43F5E),
            Color(0xFF0EA5E9),
            Color(0xFF8B5CF6)
        )
    }

    val pieces = remember(triggerKey) {
        val rng = Random(triggerKey * 911 + 17)
        List(pieceCount) {
            ConfettiPiece(
                xRatio = rng.nextFloat(),
                y = -30f - rng.nextFloat() * 520f,
                vx = (rng.nextFloat() - 0.5f) * 140f,
                vy = 260f + rng.nextFloat() * 340f,
                w = 10f + rng.nextFloat() * 12f,
                h = 14f + rng.nextFloat() * 14f,
                rot = rng.nextFloat() * 360f,
                vRot = (rng.nextFloat() - 0.5f) * 320f,
                color = colors[rng.nextInt(colors.size)]
            )
        }
    }

    var frameTick by remember(triggerKey) { mutableLongStateOf(0L) }

    LaunchedEffect(triggerKey) {
        var lastNanos = withFrameNanos { it }
        val startNanos = lastNanos
        while (true) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.04f)
            lastNanos = now
            for (p in pieces) {
                p.y += p.vy * dt
                p.vy += 120f * dt
                p.xRatio += (p.vx * dt) / 1080f
                p.rot += p.vRot * dt
            }
            frameTick = now
            if ((now - startNanos) > 4_200_000_000L) break
        }
    }

    Canvas(modifier = Modifier.fillMaxSize()) {
        val unused = frameTick
        val w = size.width
        val h = size.height
        for (p in pieces) {
            if (p.y > h + 40f) continue
            val px = p.xRatio * w + sin(p.y * 0.02f) * 14f
            rotate(degrees = p.rot, pivot = Offset(px, p.y)) {
                drawRect(
                    color = p.color,
                    topLeft = Offset(px - p.w / 2f, p.y - p.h / 2f),
                    size = Size(p.w, p.h)
                )
            }
        }
    }
}