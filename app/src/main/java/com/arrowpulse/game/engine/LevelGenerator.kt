package com.arrowpulse.game.engine

import com.arrowpulse.game.model.ArrowEntity
import com.arrowpulse.game.model.Direction
import com.arrowpulse.game.model.GridPoint
import com.arrowpulse.game.model.LevelData
import kotlin.math.*
import kotlin.random.Random

object LevelGenerator {

    private enum class ShapeKind(val label: String) {
        HEART("Heart"),
        HOME("Home"),
        DIAMOND("Diamond"),
        TREE("Tree"),
        CROWN("Crown"),
        STAR("Star"),
        BUTTERFLY("Butterfly"),
        SHIELD("Shield"),
        MAZE("Dense Maze")
    }

    // Scale < 1.0 keeps small stages tightly clustered in the exact center instead of covering the whole card!
    private fun isInsideShape(x: Int, y: Int, gridSize: Int, kind: ShapeKind, scale: Double): Boolean {
        val nx = (((x + 0.5) / gridSize) * 2.0 - 1.0) / scale
        val ny = (((y + 0.5) / gridSize) * 2.0 - 1.0) / scale
        if (abs(nx) > 1.02 || abs(ny) > 1.02) return false

        return when (kind) {
            ShapeKind.MAZE -> abs(nx) <= 0.96 && abs(ny) <= 0.96
            ShapeKind.DIAMOND -> (abs(nx) + abs(ny)) <= 0.98
            ShapeKind.HEART -> {
                val hx = nx * 1.15
                val hy = -ny * 1.18 + 0.12
                val a = hx * hx + hy * hy - 0.88
                (a * a * a - hx * hx * hy * hy * hy) <= 0.0
            }
            ShapeKind.HOME -> {
                if (ny < -0.10) abs(nx) <= (ny + 0.98) * 1.08
                else abs(nx) <= 0.76 && ny <= 0.90
            }
            ShapeKind.TREE -> {
                when {
                    ny < -0.25 -> abs(nx) <= (ny + 0.98) * 0.76
                    ny < 0.22  -> abs(nx) <= (ny + 0.52) * 0.94
                    ny < 0.62  -> abs(nx) <= (ny + 0.08) * 1.06
                    else       -> abs(nx) <= 0.28 && ny <= 0.92
                }
            }
            ShapeKind.CROWN -> {
                if (ny > 0.68 || ny < -0.70) false
                else if (ny >= 0.04) abs(nx) <= 0.90
                else {
                    val peakLeft = abs(nx + 0.66) <= (ny + 0.68) * 0.45
                    val peakMid  = abs(nx) <= (ny + 0.74) * 0.46
                    val peakRight= abs(nx - 0.66) <= (ny + 0.68) * 0.45
                    peakLeft || peakMid || peakRight
                }
            }
            ShapeKind.STAR -> {
                val r = hypot(nx, ny)
                val theta = atan2(ny, nx) - PI / 2.0
                r <= (0.68 + 0.30 * cos(5.0 * theta))
            }
            ShapeKind.BUTTERFLY -> {
                val r = hypot(nx, ny)
                val theta = atan2(ny, nx)
                val wing = 0.50 + 0.44 * abs(cos(theta)) + 0.14 * cos(2.0 * theta)
                r <= wing && (abs(nx) > 0.07 || abs(ny) < 0.58)
            }
            ShapeKind.SHIELD -> {
                if (ny < -0.84 || ny > 0.92) false
                else if (ny <= 0.15) abs(nx) <= 0.84
                else abs(nx) <= 0.84 * (1.0 - (ny - 0.15) / 0.88)
            }
        }
    }

    private fun buildShapeCells(gridSize: Int, kind: ShapeKind, scale: Double): Set<GridPoint> {
        val raw = LinkedHashSet<GridPoint>()
        for (y in 0 until gridSize) {
            for (x in 0 until gridSize) {
                if (isInsideShape(x, y, gridSize, kind, scale)) raw.add(GridPoint(x, y))
            }
        }
        return raw.filterTo(LinkedHashSet()) { p ->
            Direction.entries.any { d -> GridPoint(p.x + d.dx, p.y + d.dy) in raw }
        }
    }

    private data class LevelSpec(
        val gridSize: Int,
        val shapeScale: Double,
        val minLen: Int,
        val maxLen: Int,
        val attempts: Int
    )

    private fun specFor(lvl: Int): LevelSpec = when {
        lvl <= 5   -> LevelSpec(11, 0.62, 3, 6,  14) // Small tight Heart/Home right in the center!
        lvl <= 15  -> LevelSpec(12, 0.72, 3, 7,  12)
        lvl <= 35  -> LevelSpec(13, 0.84, 4, 8,  10)
        lvl <= 70  -> LevelSpec(15, 0.92, 4, 9,  8)
        lvl <= 120 -> LevelSpec(17, 0.96, 4, 10, 6)
        lvl <= 200 -> LevelSpec(19, 0.98, 4, 10, 5)
        lvl <= 300 -> LevelSpec(21, 1.00, 5, 11, 4)
        else       -> LevelSpec(23, 1.00, 5, 12, 4)
    }

    fun generateLevel(levelNumber: Int): LevelData {
        val lvl = levelNumber.coerceIn(1, 400)
        val spec = specFor(lvl)

        val shapePool = when {
            lvl <= 5 -> listOf(ShapeKind.HEART, ShapeKind.HOME, ShapeKind.DIAMOND, ShapeKind.TREE, ShapeKind.STAR)
            else     -> ShapeKind.entries
        }
        val kind = shapePool[(lvl - 1) % shapePool.size]
        val shapeCells = buildShapeCells(spec.gridSize, kind, spec.shapeScale)

        var bestArrows = emptyList<ArrowEntity>()
        var bestScore = Int.MIN_VALUE

        for (attempt in 0 until spec.attempts) {
            val candidate = buildToughShapeCandidate(
                gridSize = spec.gridSize,
                shapeCells = shapeCells,
                minLen = spec.minLen,
                maxLen = spec.maxLen,
                seed = lvl * 10007L + attempt * 7919L + 6133L
            )
            val eval = evaluateToughness(candidate, spec.gridSize)
            if (eval.solvable) {
                val covered = candidate.sumOf { it.points.size }
                // Reward deep multi-wave dependencies, few immediately free arrows, and high density!
                val totalScore = eval.waves * 120 - eval.wave1Count * 22 + covered * 4
                if (totalScore > bestScore) {
                    bestScore = totalScore
                    bestArrows = candidate
                }
            }
        }

        if (bestArrows.isEmpty()) {
            val fallback = mutableListOf<ArrowEntity>()
            var id = 1
            for (y in 0 until spec.gridSize) {
                val rowPts = shapeCells.filter { it.y == y }.sortedBy { it.x }
                if (rowPts.size >= 2) {
                    fallback.add(ArrowEntity(id++, rowPts, Direction.RIGHT, id % 7))
                }
            }
            if (fallback.isEmpty()) {
                fallback.add(
                    ArrowEntity(1, listOf(GridPoint(0, 0), GridPoint(1, 0), GridPoint(2, 0)), Direction.RIGHT, 0)
                )
            }
            bestArrows = fallback
        }

        val normalized = bestArrows.mapIndexed { idx, a ->
            a.copy(id = idx + 1, colorIndex = (idx + lvl) % 7)
        }
        return LevelData(
            levelNumber = lvl,
            gridSize = spec.gridSize,
            shapeName = kind.label,
            shapeCells = shapeCells,
            arrows = normalized
        )
    }

    private data class CandidateHead(
        val head: GridPoint,
        val neck: GridPoint,
        val dir: Direction,
        val score: Double
    )

    private fun buildToughShapeCandidate(
        gridSize: Int,
        shapeCells: Set<GridPoint>,
        minLen: Int,
        maxLen: Int,
        seed: Long
    ): List<ArrowEntity> {
        val rng = Random(seed)
        val allowed = Array(gridSize) { BooleanArray(gridSize) }
        for (p in shapeCells) allowed[p.y][p.x] = true

        val occupied = Array(gridSize) { BooleanArray(gridSize) }
        val blocksRay = Array(gridSize) { BooleanArray(gridSize) }
        val placed = mutableListOf<ArrowEntity>()
        val mid = (gridSize - 1) / 2.0

        val orderedCells = shapeCells.sortedBy {
            hypot(it.x - mid, it.y - mid) + rng.nextDouble() * 0.75
        }

        fun isValidCell(x: Int, y: Int): Boolean =
            x in 0 until gridSize && y in 0 until gridSize && allowed[y][x] && !occupied[y][x]

        fun rayInfo(hx: Int, hy: Int, dir: Direction): Pair<Boolean, Int> {
            var cx = hx + dir.dx
            var cy = hy + dir.dy
            var rayAllowedCount = 0
            while (cx in 0 until gridSize && cy in 0 until gridSize) {
                if (occupied[cy][cx]) return Pair(false, 0)
                if (allowed[cy][cx]) rayAllowedCount++
                cx += dir.dx
                cy += dir.dy
            }
            return Pair(true, rayAllowedCount)
        }

        fun placeSnake(head: GridPoint, neck: GridPoint, dir: Direction, desiredLen: Int): Boolean {
            val revPoints = mutableListOf(head, neck)
            val ownSet = HashSet<GridPoint>(desiredLen + 2).apply { add(head); add(neck) }

            val raySet = HashSet<GridPoint>(gridSize)
            var rx = head.x + dir.dx
            var ry = head.y + dir.dy
            while (rx in 0 until gridSize && ry in 0 until gridSize) {
                raySet.add(GridPoint(rx, ry))
                rx += dir.dx
                ry += dir.dy
            }

            var current = neck
            var prevDir = dir.opposite()
            val coilBias = if (rng.nextBoolean()) 1 else -1

            while (revPoints.size < desiredLen) {
                var bestPt: GridPoint? = null
                var bestDir: Direction? = null
                var bestW = -1e9

                for (d in Direction.entries) {
                    val tx = current.x + d.dx
                    val ty = current.y + d.dy
                    if (!isValidCell(tx, ty)) continue
                    val np = GridPoint(tx, ty)
                    if (np in ownSet || np in raySet) continue

                    val cross = prevDir.dx * d.dy - prevDir.dy * d.dx
                    val turnBonus = when {
                        cross == coilBias -> 3.8
                        d != prevDir -> 2.5
                        else -> 0.3
                    }
                    var touch = 0.0
                    for (d2 in Direction.entries) {
                        val ax = tx + d2.dx; val ay = ty + d2.dy
                        if (ax in 0 until gridSize && ay in 0 until gridSize) {
                            if (occupied[ay][ax]) touch += 1.6
                            else if (GridPoint(ax, ay) in ownSet) touch += 1.0
                        }
                    }
                    val blockBonus = if (blocksRay[ty][tx]) 3.5 else 0.0
                    val inwardBonus = -hypot(tx - mid, ty - mid) * 0.18
                    val w = turnBonus + touch + blockBonus + inwardBonus + rng.nextDouble() * 0.9
                    if (w > bestW) {
                        bestW = w
                        bestPt = np
                        bestDir = d
                    }
                }

                if (bestPt == null || bestDir == null) break
                revPoints.add(bestPt)
                ownSet.add(bestPt)
                prevDir = bestDir
                current = bestPt
            }

            if (revPoints.size < 2) return false

            for (pt in revPoints) occupied[pt.y][pt.x] = true
            var bx = head.x + dir.dx
            var by = head.y + dir.dy
            while (bx in 0 until gridSize && by in 0 until gridSize) {
                blocksRay[by][bx] = true
                bx += dir.dx
                by += dir.dy
            }

            placed.add(
                0,
                ArrowEntity(
                    id = placed.size + 1,
                    points = revPoints.reversed(),
                    direction = dir,
                    colorIndex = placed.size % 7
                )
            )
            return true
        }

        while (true) {
            val candidates = ArrayList<CandidateHead>(48)

            for (head in orderedCells) {
                if (occupied[head.y][head.x]) continue
                for (dir in Direction.entries) {
                    val nx = head.x - dir.dx
                    val ny = head.y - dir.dy
                    if (!isValidCell(nx, ny)) continue
                    val (clear, rayAllowed) = rayInfo(head.x, head.y, dir)
                    if (!clear) continue

                    var adj = 0
                    for (d2 in Direction.entries) {
                        val ax = head.x + d2.dx; val ay = head.y + d2.dy
                        if (ax in 0 until gridSize && ay in 0 until gridSize && occupied[ay][ax]) adj++
                        val bx = nx + d2.dx; val by = ny + d2.dy
                        if (bx in 0 until gridSize && by in 0 until gridSize && occupied[by][bx]) adj++
                    }

                    // Key Toughness Driver:
                    // Reward heads whose exit ray crosses THROUGH remaining shape cells (so future outer snakes block them!)
                    // and reward heads/necks that block already-placed snakes!
                    val blocksExisting = (if (blocksRay[head.y][head.x]) 8.0 else 0.0) +
                                         (if (blocksRay[ny][nx]) 5.0 else 0.0)
                    val crossingBonus = rayAllowed * 1.4
                    val distMid = hypot(head.x - mid, head.y - mid)
                    val score = -distMid * 1.3 + adj * 2.0 + blocksExisting + crossingBonus + rng.nextDouble() * 1.2
                    candidates.add(CandidateHead(head, GridPoint(nx, ny), dir, score))
                }
                if (candidates.size >= 45) break
            }

            if (candidates.isEmpty()) break
            candidates.sortByDescending { it.score }

            val pick = candidates[rng.nextInt(minOf(3, candidates.size))]
            val desiredLen = rng.nextInt(minLen, maxLen + 1)
            if (!placeSnake(pick.head, pick.neck, pick.dir, desiredLen)) break
        }

        // Fill remaining 2-3 cell pockets tightly
        var pass2 = true
        while (pass2) {
            pass2 = false
            for (head in orderedCells) {
                if (occupied[head.y][head.x]) continue
                val dirs = Direction.entries.shuffled(rng)
                for (dir in dirs) {
                    val nx = head.x - dir.dx
                    val ny = head.y - dir.dy
                    if (!isValidCell(nx, ny)) continue
                    val (clear, _) = rayInfo(head.x, head.y, dir)
                    if (!clear) continue
                    if (placeSnake(head, GridPoint(nx, ny), dir, 3)) {
                        pass2 = true
                        break
                    }
                }
            }
        }

        return placed
    }

    fun verifySolvable(arrows: List<ArrowEntity>, gridSize: Int): Boolean =
        evaluateToughness(arrows, gridSize).solvable

    private data class ToughnessEval(val solvable: Boolean, val waves: Int, val wave1Count: Int)

    private fun evaluateToughness(arrows: List<ArrowEntity>, gridSize: Int): ToughnessEval {
        if (arrows.isEmpty()) return ToughnessEval(false, 0, 0)
        val occ = Array(gridSize) { BooleanArray(gridSize) }
        for (a in arrows) {
            for (p in a.points) occ[p.y][p.x] = true
        }
        val active = BooleanArray(arrows.size) { true }
        var remaining = arrows.size
        var waves = 0
        var wave1Count = 0

        while (remaining > 0) {
            val waveCleared = mutableListOf<Int>()
            for (i in arrows.indices) {
                if (!active[i]) continue
                val a = arrows[i]
                var cx = a.head.x + a.direction.dx
                var cy = a.head.y + a.direction.dy
                var clear = true
                while (cx in 0 until gridSize && cy in 0 until gridSize) {
                    if (occ[cy][cx]) {
                        clear = false
                        break
                    }
                    cx += a.direction.dx
                    cy += a.direction.dy
                }
                if (clear) waveCleared.add(i)
            }
            if (waveCleared.isEmpty()) return ToughnessEval(false, 0, 0)
            waves++
            if (waves == 1) wave1Count = waveCleared.size
            for (idx in waveCleared) {
                active[idx] = false
                for (p in arrows[idx].points) occ[p.y][p.x] = false
                remaining--
            }
        }
        return ToughnessEval(true, waves, wave1Count)
    }

    fun findBlockingHitPoint(
        target: ArrowEntity,
        remainingArrows: List<ArrowEntity>,
        gridSize: Int
    ): GridPoint? {
        val occupiedMap = HashSet<GridPoint>(remainingArrows.size * 5)
        for (arrow in remainingArrows) {
            if (arrow.id == target.id) continue
            occupiedMap.addAll(arrow.points)
        }
        val selfBody = target.points.dropLast(1).toSet()

        var cx = target.head.x + target.direction.dx
        var cy = target.head.y + target.direction.dy
        while (cx in 0 until gridSize && cy in 0 until gridSize) {
            val pt = GridPoint(cx, cy)
            if (pt in occupiedMap || pt in selfBody) return pt
            cx += target.direction.dx
            cy += target.direction.dy
        }
        return null
    }
}