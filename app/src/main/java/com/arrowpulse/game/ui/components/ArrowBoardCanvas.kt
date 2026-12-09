package com.arrowpulse.game.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateCentroid
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.arrowpulse.game.model.ArrowEntity
import com.arrowpulse.game.model.GridPoint
import com.arrowpulse.game.ui.theme.AppColors
import java.util.Locale
import kotlin.math.*

data class BlockedFlash(
    val arrowId: Int,
    val fromHead: GridPoint,
    val hitPoint: GridPoint,
    val blockerSteps: Int
)

private class EscapingSnake(
    val arrow: ArrowEntity,
    var elapsedSec: Float = 0f,
    val durationSec: Float = 2.00f
)

private class BouncingSnake(
    val flash: BlockedFlash,
    var elapsedSec: Float = 0f,
    val durationSec: Float = 0.28f
)

private class SnakePolyline(
    val pts: List<Offset>,
    val cumLen: FloatArray,
    val bodyLen: Float
)

@Composable
fun ArrowBoardCanvas(
    levelKey: Int,
    cols: Int,
    rows: Int,
    shapeCells: Set<GridPoint>,
    remainingArrows: List<ArrowEntity>,
    hintArrowId: Int?,
    escapeEvent: Pair<Int, ArrowEntity>?,
    blockedEvent: Pair<Int, BlockedFlash>?,
    onArrowTapped: (ArrowEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    // Independent state lists: multiple tapped arrows slither simultaneously without cancelling each other!
    val escapingList = remember { mutableStateListOf<EscapingSnake>() }
    val bouncingList = remember { mutableStateListOf<BouncingSnake>() }
    var hintPhase by remember { mutableFloatStateOf(0f) }
    var animFrameTick by remember { mutableLongStateOf(0L) }

    var zoomScale by remember { mutableFloatStateOf(1f) }
    var panOffset by remember { mutableStateOf(Offset.Zero) }

    val latestOnArrowTapped by rememberUpdatedState(onArrowTapped)
    val latestRemaining by rememberUpdatedState(remainingArrows)

    LaunchedEffect(levelKey) {
        zoomScale = 1f
        panOffset = Offset.Zero
        escapingList.clear()
        bouncingList.clear()
        hintPhase = 0f
    }

    // Queue newly tapped clear arrow synchronously (does NOT cancel previous running arrows!)
    LaunchedEffect(escapeEvent?.first, levelKey) {
        val ev = escapeEvent ?: return@LaunchedEffect
        if (escapingList.none { it.arrow.id == ev.second.id }) {
            escapingList.add(EscapingSnake(ev.second))
        }
    }

    LaunchedEffect(blockedEvent?.first, levelKey) {
        val ev = blockedEvent ?: return@LaunchedEffect
        bouncingList.removeAll { it.flash.arrowId == ev.second.arrowId }
        bouncingList.add(BouncingSnake(ev.second))
    }

    // Wall-clock frame-driven animation loop -> immune to device Animator Scale 0x / Battery Saver!
    val hasActiveAnim = escapingList.isNotEmpty() || bouncingList.isNotEmpty() || hintArrowId != null
    LaunchedEffect(levelKey, hasActiveAnim) {
        if (!hasActiveAnim) return@LaunchedEffect
        var lastNanos = withFrameNanos { it }
        while (escapingList.isNotEmpty() || bouncingList.isNotEmpty() || hintArrowId != null) {
            val now = withFrameNanos { it }
            val dt = ((now - lastNanos) / 1_000_000_000f).coerceIn(0f, 0.05f)
            lastNanos = now

            if (hintArrowId != null) {
                hintPhase += dt * 8.5f
            } else {
                hintPhase = 0f
            }

            for (i in escapingList.indices.reversed()) {
                val item = escapingList[i]
                item.elapsedSec += dt
                if (item.elapsedSec >= item.durationSec) {
                    escapingList.removeAt(i)
                }
            }

            for (i in bouncingList.indices.reversed()) {
                val b = bouncingList[i]
                b.elapsedSec += dt
                if (b.elapsedSec >= b.durationSec) {
                    bouncingList.removeAt(i)
                }
            }

            animFrameTick = now
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds(),
        contentAlignment = Alignment.Center
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(levelKey, cols, rows) {
                    val touchSlop = viewConfiguration.touchSlop
                    awaitEachGesture {
                        val firstDown = awaitFirstDown(requireUnconsumed = false)
                        var wasMultiTouch = false
                        var totalPan = 0f
                        var lastPos = firstDown.position

                        while (true) {
                            val event = awaitPointerEvent()
                            val pressedCount = event.changes.count { it.pressed }
                            if (pressedCount == 0) break

                            if (pressedCount >= 2) {
                                wasMultiTouch = true
                                val zoomChange = event.calculateZoom()
                                val panChange = event.calculatePan()
                                val centroid = event.calculateCentroid(useCurrent = false)

                                val oldScale = zoomScale
                                val newScale = (oldScale * zoomChange).coerceIn(1f, 4.0f)
                                val actualRatio = newScale / oldScale
                                val center = Offset(size.width / 2f, size.height / 2f)

                                val newOffX = panOffset.x * actualRatio + (centroid.x - center.x) * (1f - actualRatio) + panChange.x
                                val newOffY = panOffset.y * actualRatio + (centroid.y - center.y) * (1f - actualRatio) + panChange.y

                                val maxPanX = (newScale - 1f) * size.width * 0.52f
                                val maxPanY = (newScale - 1f) * size.height * 0.52f
                                zoomScale = newScale
                                panOffset = Offset(
                                    newOffX.coerceIn(-maxPanX, maxPanX),
                                    newOffY.coerceIn(-maxPanY, maxPanY)
                                )
                                event.changes.forEach { it.consume() }
                            } else {
                                val change = event.changes.firstOrNull() ?: continue
                                val pan = event.calculatePan()
                                totalPan += pan.getDistance()
                                lastPos = change.position

                                val tapSlop = if (zoomScale > 1.02f) touchSlop else touchSlop * 2.5f
                                if (!wasMultiTouch && zoomScale > 1.02f && totalPan > touchSlop) {
                                    val maxPanX = (zoomScale - 1f) * size.width * 0.52f
                                    val maxPanY = (zoomScale - 1f) * size.height * 0.52f
                                    panOffset = Offset(
                                        (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                                        (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
                                    )
                                    change.consume()
                                }
                            }
                        }

                        val finalTapSlop = if (zoomScale > 1.02f) touchSlop else touchSlop * 2.5f
                        if (!wasMultiTouch && totalPan <= finalTapSlop) {
                            val center = Offset(size.width / 2f, size.height / 2f)
                            val boardTap = center + (lastPos - center - panOffset) / zoomScale

                            val availW = size.width * 0.94f
                            val availH = size.height * 0.94f
                            val maxCellPx = 24.dp.toPx()
                            val cellSize = min(
                                min(availW / cols.coerceAtLeast(1), availH / rows.coerceAtLeast(1)),
                                maxCellPx
                            ).coerceAtLeast(4f)
                            val totalGridW = cellSize * cols
                            val totalGridH = cellSize * rows
                            val gx0 = (size.width - totalGridW) * 0.5f
                            val gy0 = (size.height - totalGridH) * 0.5f

                            fun toPx(pt: GridPoint) = Offset(gx0 + (pt.x + 0.5f) * cellSize, gy0 + (pt.y + 0.5f) * cellSize)

                            var bestArrow: ArrowEntity? = null
                            var bestDist = cellSize * 0.72f

                            for (arrow in latestRemaining) {
                                if (arrow.points.size == 1) {
                                    val p0 = toPx(arrow.points[0])
                                    val d = hypot(boardTap.x - p0.x, boardTap.y - p0.y)
                                    if (d < bestDist) { bestDist = d; bestArrow = arrow }
                                } else {
                                    for (i in 0 until arrow.points.size - 1) {
                                        val d = pointToSegmentDist(boardTap, toPx(arrow.points[i]), toPx(arrow.points[i + 1]))
                                        if (d < bestDist) {
                                            bestDist = d
                                            bestArrow = arrow
                                        }
                                    }
                                }
                            }
                            bestArrow?.let { latestOnArrowTapped(it) }
                        }
                    }
                }
        ) {
            // Subscribe Canvas to per-frame tick while any snake is slithering
            val frameRead = animFrameTick
            if (size.width < 16f || size.height < 16f) return@Canvas

            val availW = size.width * 0.94f
            val availH = size.height * 0.94f
            val maxCellPx = 24.dp.toPx()
            val cellSize = min(
                min(availW / cols.coerceAtLeast(1), availH / rows.coerceAtLeast(1)),
                maxCellPx
            ).coerceAtLeast(4f)
            val totalGridW = cellSize * cols
            val totalGridH = cellSize * rows
            val gx0 = (size.width - totalGridW) * 0.5f
            val gy0 = (size.height - totalGridH) * 0.5f
            val boardExtent = max(size.width, size.height)

            val strokeW = (cellSize * 0.22f).coerceIn(2.0.dp.toPx(), 4.2.dp.toPx())
            val headSize = (cellSize * 0.40f).coerceIn(4.0.dp.toPx(), 7.8.dp.toPx())

            fun cellCenter(pt: GridPoint): Offset =
                Offset(gx0 + (pt.x + 0.5f) * cellSize, gy0 + (pt.y + 0.5f) * cellSize)

            withTransform({
                translate(left = panOffset.x, top = panOffset.y)
                scale(scaleX = zoomScale, scaleY = zoomScale, pivot = center)
            }) {
                // Full-area edge-to-edge 0.5-step micro-dot matrix
                val edgePad = 12.dp.toPx()
                val halfStep = cellSize * 0.5f
                val iMin = ceil(((edgePad - gx0) / halfStep).toDouble()).toInt().coerceAtLeast(-60)
                val iMax = floor(((size.width - edgePad - gx0) / halfStep).toDouble()).toInt().coerceAtMost(140)
                val jMin = ceil(((edgePad - gy0) / halfStep).toDouble()).toInt().coerceAtLeast(-60)
                val jMax = floor(((size.height - edgePad - gy0) / halfStep).toDouble()).toInt().coerceAtMost(160)

                val dotRadius = (cellSize * 0.056f).coerceIn(1.0.dp.toPx(), 1.65.dp.toPx())
                val midDotRadius = dotRadius * 0.72f

                for (j in jMin..jMax) {
                    val py = gy0 + j * halfStep
                    val jOdd = j.mod(2) == 1
                    val gy = (j - 1) / 2
                    for (i in iMin..iMax) {
                        val px = gx0 + i * halfStep
                        val iOdd = i.mod(2) == 1
                        val gx = (i - 1) / 2
                        val isCenter = iOdd && jOdd
                        val inShape = isCenter && gx in 0 until cols && gy in 0 until rows &&
                                      GridPoint(gx, gy) in shapeCells

                        drawCircle(
                            color = when {
                                inShape -> Color(0xFF94A3B8)
                                isCenter -> Color(0xFFB4C0CE)
                                else -> Color(0xFFC2CDD9)
                            },
                            radius = if (isCenter) dotRadius else midDotRadius,
                            center = Offset(px, py)
                        )
                    }
                }

                // Draw resting, dancing-hint, and blocked-bouncing snakes
                for (arrow in remainingArrows) {
                    val poly = buildSnakePolyline(arrow, ::cellCenter, cellSize, boardExtent)
                    val bounce = bouncingList.firstOrNull { it.flash.arrowId == arrow.id }
                    val isHinted = hintArrowId == arrow.id

                    val slideDist = when {
                        bounce != null -> {
                            val bp = (bounce.elapsedSec / bounce.durationSec).coerceIn(0f, 1f)
                            val maxNudge = min(cellSize * 0.30f, (bounce.flash.blockerSteps - 0.35f) * cellSize)
                                .coerceAtLeast(cellSize * 0.14f)
                            sin(bp * PI.toFloat()) * maxNudge
                        }
                        isHinted -> abs(sin(hintPhase)) * (cellSize * 0.24f)
                        else -> 0f
                    }

                    val color = if (bounce != null && (bounce.elapsedSec / bounce.durationSec) < 0.85f) {
                        AppColors.CoralError
                    } else {
                        AppColors.ArrowPalette[arrow.colorIndex % AppColors.ArrowPalette.size]
                    }

                    drawSnakeAlongPolyline(
                        poly = poly,
                        slideDist = slideDist,
                        strokeW = strokeW,
                        headSize = headSize,
                        cellSize = cellSize,
                        color = color,
                        alpha = 1f,
                        showHintGlow = isHinted
                    )
                }

                // Draw ALL simultaneously escaping snakes gliding smoothly along their exact curves!
                for (esc in escapingList) {
                    val p = (esc.elapsedSec / esc.durationSec).coerceIn(0f, 1f)
                    // Gentle start, smooth steady slither across curves & out of board
                    val eased = p * p * (2.3f - 1.3f * p)
                    val poly = buildSnakePolyline(esc.arrow, ::cellCenter, cellSize, boardExtent)
                    val travel = eased * (poly.bodyLen + boardExtent * 1.15f)
                    val alpha = if (p > 0.88f) ((1f - p) / 0.12f).coerceIn(0f, 1f) else 1f
                    val color = AppColors.ArrowPalette[esc.arrow.colorIndex % AppColors.ArrowPalette.size]

                    drawSnakeAlongPolyline(
                        poly = poly,
                        slideDist = travel,
                        strokeW = strokeW,
                        headSize = headSize,
                        cellSize = cellSize,
                        color = color,
                        alpha = alpha,
                        showHintGlow = false
                    )
                }
            }
        }

        if (zoomScale > 1.06f) {
            Surface(
                shape = RoundedCornerShape(99.dp),
                color = Color(0xEEFFFFFF),
                border = BorderStroke(1.dp, AppColors.BorderSoft),
                shadowElevation = 3.dp,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(10.dp)
                    .clickable {
                        zoomScale = 1f
                        panOffset = Offset.Zero
                    }
            ) {
                Text(
                    text = String.format(Locale.US, "%.1fx • Reset", zoomScale),
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.IndigoAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

private fun pointToSegmentDist(p: Offset, a: Offset, b: Offset): Float {
    val dx = b.x - a.x
    val dy = b.y - a.y
    if (dx == 0f && dy == 0f) return hypot(p.x - a.x, p.y - a.y)
    val t = max(0f, min(1f, ((p.x - a.x) * dx + (p.y - a.y) * dy) / (dx * dx + dy * dy)))
    return hypot(p.x - (a.x + t * dx), p.y - (a.y + t * dy))
}

private fun buildSnakePolyline(
    arrow: ArrowEntity,
    cellCenter: (GridPoint) -> Offset,
    cellSize: Float,
    boardExtent: Float
): SnakePolyline {
    val bodyPts = arrow.points.map(cellCenter)
    val headPt = bodyPts.last()
    val exitDistance = boardExtent + cellSize * 4f
    val ctrl = bodyPts + Offset(
        headPt.x + arrow.direction.dx * exitDistance,
        headPt.y + arrow.direction.dy * exitDistance
    )

    val fine = mutableListOf<Offset>()
    // Smooth rounded snake curves along U-turns, L-bends & S-curves
    val cornerRadius = cellSize * 0.25f
    fine.add(ctrl.first())

    for (i in 1 until ctrl.lastIndex) {
        val prev = ctrl[i - 1]
        val curr = ctrl[i]
        val next = ctrl[i + 1]

        val vInX = curr.x - prev.x; val vInY = curr.y - prev.y
        val lenIn = hypot(vInX, vInY).coerceAtLeast(1f)
        val uInX = vInX / lenIn; val uInY = vInY / lenIn

        val vOutX = next.x - curr.x; val vOutY = next.y - curr.y
        val lenOut = hypot(vOutX, vOutY).coerceAtLeast(1f)
        val uOutX = vOutX / lenOut; val uOutY = vOutY / lenOut

        if (abs(uInX * uOutX + uInY * uOutY - 1f) < 0.01f) {
            fine.add(curr)
            continue
        }

        val r = minOf(cornerRadius, lenIn * 0.45f, lenOut * 0.45f)
        val ax = curr.x - uInX * r; val ay = curr.y - uInY * r
        val bx = curr.x + uOutX * r; val by = curr.y + uOutY * r

        val steps = 7
        for (s in 0..steps) {
            val t = s.toFloat() / steps
            val mt = 1f - t
            fine.add(
                Offset(
                    mt * mt * ax + 2f * mt * t * curr.x + t * t * bx,
                    mt * mt * ay + 2f * mt * t * curr.y + t * t * by
                )
            )
        }
    }
    fine.add(ctrl.last())

    val cumLen = FloatArray(fine.size)
    for (i in 1 until fine.size) {
        cumLen[i] = cumLen[i - 1] + hypot(fine[i].x - fine[i - 1].x, fine[i].y - fine[i - 1].y)
    }

    var headLen = cumLen.last()
    var bestD = Float.MAX_VALUE
    for (i in 0 until fine.lastIndex) {
        val d = hypot(fine[i].x - headPt.x, fine[i].y - headPt.y)
        if (d < bestD) {
            bestD = d
            headLen = cumLen[i]
        }
    }

    return SnakePolyline(fine, cumLen, max(cellSize * 0.5f, headLen))
}

private fun samplePolyAt(poly: SnakePolyline, dist: Float): Offset {
    val d = dist.coerceIn(0f, poly.cumLen.last())
    if (d <= 0f) return poly.pts.first()
    if (d >= poly.cumLen.last()) return poly.pts.last()

    var lo = 0
    var hi = poly.cumLen.lastIndex
    while (lo < hi - 1) {
        val mid = (lo + hi) ushr 1
        if (poly.cumLen[mid] <= d) lo = mid else hi = mid
    }
    val seg = (poly.cumLen[hi] - poly.cumLen[lo]).coerceAtLeast(0.001f)
    val t = (d - poly.cumLen[lo]) / seg
    return Offset(
        poly.pts[lo].x + (poly.pts[hi].x - poly.pts[lo].x) * t,
        poly.pts[lo].y + (poly.pts[hi].y - poly.pts[lo].y) * t
    )
}

private fun slicePoly(poly: SnakePolyline, startD: Float, endD: Float): List<Offset> {
    val out = mutableListOf<Offset>()
    out.add(samplePolyAt(poly, startD))
    for (i in poly.pts.indices) {
        if (poly.cumLen[i] > startD && poly.cumLen[i] < endD) {
            out.add(poly.pts[i])
        }
    }
    out.add(samplePolyAt(poly, endD))
    return out
}

private fun DrawScope.drawSnakeAlongPolyline(
    poly: SnakePolyline,
    slideDist: Float,
    strokeW: Float,
    headSize: Float,
    cellSize: Float,
    color: Color,
    alpha: Float,
    showHintGlow: Boolean
) {
    val headTrim = cellSize * 0.10f
    val startD = slideDist
    val endD = max(startD + 2f, slideDist + poly.bodyLen - headTrim)
    val segPts = slicePoly(poly, startD, endD)
    if (segPts.size < 2) return

    val tipPt = samplePolyAt(poly, slideDist + poly.bodyLen)
    val preTip = segPts.last()
    val angleDeg = (atan2(tipPt.y - preTip.y, tipPt.x - preTip.x) * (180.0 / PI)).toFloat()

    val bodyPath = Path().apply {
        moveTo(segPts.first().x, segPts.first().y)
        for (i in 1 until segPts.size) lineTo(segPts[i].x, segPts[i].y)
    }

    if (showHintGlow) {
        drawPath(
            path = bodyPath,
            color = AppColors.AmberHint.copy(alpha = 0.36f),
            style = Stroke(strokeW + cellSize * 0.25f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }

    drawPath(
        path = bodyPath,
        color = color.copy(alpha = alpha),
        style = Stroke(strokeW, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )

    rotate(degrees = angleDeg, pivot = tipPt) {
        val headPath = Path().apply {
            moveTo(tipPt.x + headSize * 0.56f, tipPt.y)
            lineTo(tipPt.x - headSize * 0.38f, tipPt.y - headSize * 0.52f)
            quadraticTo(tipPt.x - headSize * 0.20f, tipPt.y, tipPt.x - headSize * 0.38f, tipPt.y + headSize * 0.52f)
            close()
        }
        drawPath(headPath, color = color.copy(alpha = alpha))
    }
}