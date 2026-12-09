package com.arrowpulse.game.engine

import com.arrowpulse.game.model.ArrowEntity
import com.arrowpulse.game.model.Direction
import com.arrowpulse.game.model.GridPoint
import com.arrowpulse.game.model.LevelData
import kotlin.math.*
import kotlin.random.Random

object LevelGenerator {

    private enum class ShapeKind(val label: String, val template: List<String>? = null) {
        HEART("Heart"),
        HOME("Home"),
        HAND("Hand", listOf(
            "......##.......",
            "...##.##.##....",
            "...##.##.##....",
            "...##.##.##.##.",
            "...##.##.##.##.",
            "...##.##.##.##.",
            "...##.##.##.##.",
            "##.###########.",
            "###.##########.",
            "##############.",
            ".#############.",
            "..###########..",
            "..###########..",
            "...#########...",
            "...#########..."
        )),
        GOAT("Goat", listOf(
            ".#..#..........",
            "..##...........",
            ".###...........",
            "#####..........",
            "..###..........",
            "..####.........",
            "...###########.",
            "...############",
            "...###########.",
            "...###########.",
            "...###.....###.",
            "...##.......##.",
            "...##.......##.",
            "...##.......##."
        )),
        COW("Cow", listOf(
            ".#...#..........",
            ".#####..........",
            "######..........",
            "######..........",
            "..############..",
            "..#############.",
            "..############.#",
            "..############.#",
            "..############..",
            "..###......###..",
            "..###......###..",
            "..##........##..",
            "..##........##.."
        )),
        HORSE("Horse", listOf(
            "..##............",
            ".###............",
            "#####...........",
            ".###............",
            "..####..........",
            "..#####.........",
            "...###########..",
            "...############.",
            "...###########.#",
            "...###########.#",
            "...##.......##.#",
            "...##.......##..",
            "...##.......##..",
            "...##.......##.."
        )),
        HEN("Hen", listOf(
            "...###..........",
            "..#####.........",
            ".######.........",
            "..####......##..",
            "..#####....###..",
            "..############..",
            "..############..",
            "...##########...",
            "....########....",
            ".....##..##.....",
            ".....##..##.....",
            "....###..###...."
        )),
        CROWN("Crown"),
        STAR("Star"),
        TREE("Tree"),
        BUTTERFLY("Butterfly"),
        DIAMOND("Diamond"),
        SHIELD("Shield"),
        MAZE("Dense Maze")
    }

    private fun isInsideTemplate(x: Int, y: Int, cols: Int, rows: Int, tpl: List<String>, scale: Double): Boolean {
        val u = (((x + 0.5) / cols) - 0.5) / scale + 0.5
        val v = (((y + 0.5) / rows) - 0.5) / scale + 0.5
        if (u < 0.0 || u >= 1.0 || v < 0.0 || v >= 1.0) return false
        val ty = (v * tpl.size).toInt().coerceIn(0, tpl.lastIndex)
        val rowStr = tpl[ty]
        val tx = (u * rowStr.length).toInt().coerceIn(0, rowStr.lastIndex)
        return rowStr[tx] == '#'
    }

    private fun isInsideShape(x: Int, y: Int, cols: Int, rows: Int, kind: ShapeKind, scale: Double): Boolean {
        kind.template?.let { tpl ->
            return isInsideTemplate(x, y, cols, rows, tpl, scale)
        }

        val nx = (((x + 0.5) / cols) * 2.0 - 1.0) / scale
        val ny = (((y + 0.5) / rows) * 2.0 - 1.0) / scale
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
                else abs(nx) <= 0.80 && ny <= 0.92
            }
            ShapeKind.TREE -> {
                when {
                    ny < -0.25 -> abs(nx) <= (ny + 0.98) * 0.78
                    ny < 0.22  -> abs(nx) <= (ny + 0.52) * 0.96
                    ny < 0.62  -> abs(nx) <= (ny + 0.08) * 1.06
                    else       -> abs(nx) <= 0.30 && ny <= 0.92
                }
            }
            ShapeKind.CROWN -> {
                if (ny > 0.72 || ny < -0.72) false
                else if (ny >= 0.04) abs(nx) <= 0.92
                else {
                    val peakLeft  = abs(nx + 0.66) <= (ny + 0.68) * 0.46
                    val peakMid   = abs(nx) <= (ny + 0.74) * 0.48
                    val peakRight = abs(nx - 0.66) <= (ny + 0.68) * 0.46
                    peakLeft || peakMid || peakRight
                }
            }
            ShapeKind.STAR -> {
                val r = hypot(nx, ny)
                val theta = atan2(ny, nx) - PI / 2.0
                r <= (0.70 + 0.30 * cos(5.0 * theta))
            }
            ShapeKind.BUTTERFLY -> {
                val r = hypot(nx, ny)
                val theta = atan2(ny, nx)
                val wing = 0.52 + 0.44 * abs(cos(theta)) + 0.14 * cos(2.0 * theta)
                r <= wing && (abs(nx) > 0.06 || abs(ny) < 0.62)
            }
            ShapeKind.SHIELD -> {
                if (ny < -0.86 || ny > 0.92) false
                else if (ny <= 0.15) abs(nx) <= 0.86
                else abs(nx) <= 0.86 * (1.0 - (ny - 0.15) / 0.88)
            }
            else -> true
        }
    }

    private fun buildShapeCells(cols: Int, rows: Int, kind: ShapeKind, scale: Double): Set<GridPoint> {
        val raw = LinkedHashSet<GridPoint>()
        for (y in 0 until rows) {
            for (x in 0 until cols) {
                if (isInsideShape(x, y, cols, rows, kind, scale)) raw.add(GridPoint(x, y))
            }
        }
        return raw.filterTo(LinkedHashSet()) { p ->
            Direction.entries.any { d -> GridPoint(p.x + d.dx, p.y + d.dy) in raw }
        }
    }

    private data class LevelSpec(
        val cols: Int,
        val rows: Int,
        val shapeScale: Double,
        val minLen: Int,
        val maxLen: Int,
        val attempts: Int
    )

    private fun specFor(lvl: Int): LevelSpec = when {
        lvl == 1   -> LevelSpec(10, 12, 0.80, 3, 5, 10)
        lvl <= 4   -> LevelSpec(11, 13, 0.86, 3, 6, 10)
        lvl <= 9   -> LevelSpec(13, 16, 0.92, 4, 7, 9)
        lvl <= 15  -> LevelSpec(14, 18, 0.96, 4, 8, 8)
        lvl <= 25  -> LevelSpec(16, 20, 0.98, 4, 9, 7)
        lvl <= 50  -> LevelSpec(17, 22, 1.00, 4, 9, 6)
        lvl <= 90  -> LevelSpec(18, 24, 1.00, 4, 10, 5)
        lvl <= 180 -> LevelSpec(20, 26, 1.00, 5, 10, 4)
        lvl <= 270 -> LevelSpec(21, 28, 1.00, 5, 11, 4)
        else       -> LevelSpec(23, 30, 1.00, 5, 11, 4)
    }

    fun generateLevel(levelNumber: Int): LevelData {
        val lvl = levelNumber.coerceIn(1, 400)
        val spec = specFor(lvl)

        // Showcase Heart, Home, Hand, Goat, Cow, Horse, Hen right in early levels, then cycle all 14 shapes!
        val earlyCycle = listOf(
            ShapeKind.HEART,
            ShapeKind.HOME,
            ShapeKind.HAND,
            ShapeKind.GOAT,
            ShapeKind.COW,
            ShapeKind.HORSE,
            ShapeKind.HEN,
            ShapeKind.CROWN,
            ShapeKind.STAR,
            ShapeKind.TREE
        )
        val kind = if (lvl <= earlyCycle.size) earlyCycle[lvl - 1]
                   else ShapeKind.entries[(lvl - 1) % ShapeKind.entries.size]

        val shapeCells = buildShapeCells(spec.cols, spec.rows, kind, spec.shapeScale)

        var bestArrows = emptyList<ArrowEntity>()
        var bestScore = Int.MIN_VALUE

        for (attempt in 0 until spec.attempts) {
            val candidate = buildToughShapeCandidate(
                cols = spec.cols,
                rows = spec.rows,
                shapeCells = shapeCells,
                minLen = spec.minLen,
                maxLen = spec.maxLen,
                seed = lvl * 10007L + attempt * 7919L + 9173L
            )
            val eval = evaluateToughness(candidate, spec.cols, spec.rows)
            if (eval.solvable && candidate.size >= 6) {
                val covered = candidate.sumOf { it.points.size }
                // Heavy penalty when too many arrows are open on Move 1 -> makes puzzles genuinely brain-teasing!
                val bottleneckPenalty = if (lvl >= 5 && eval.wave1Count > 3) (eval.wave1Count - 3) * 90 else eval.wave1Count * 35
                val totalScore = eval.waves * 180 - bottleneckPenalty + covered * 5
                if (totalScore > bestScore) {
                    bestScore = totalScore
                    bestArrows = candidate
                }
            }
        }

        if (bestArrows.size < 6) {
            val fallback = mutableListOf<ArrowEntity>()
            var id = 1
            for (y in 0 until spec.rows) {
                val rowPts = shapeCells.filter { it.y == y }.sortedBy { it.x }
                if (rowPts.size >= 2) {
                    fallback.add(ArrowEntity(id++, rowPts, Direction.RIGHT, id % 7))
                }
            }
            bestArrows = if (fallback.size >= 6) fallback else {
                (0 until 8).map { r ->
                    ArrowEntity(r + 1, listOf(GridPoint(1, r + 1), GridPoint(2, r + 1), GridPoint(3, r + 1)), Direction.RIGHT, r % 7)
                }
            }
        }

        val normalized = bestArrows.mapIndexed { idx, a ->
            a.copy(id = idx + 1, colorIndex = (idx + lvl) % 7)
        }
        return LevelData(
            levelNumber = lvl,
            cols = spec.cols,
            rows = spec.rows,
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
        cols: Int,
        rows: Int,
        shapeCells: Set<GridPoint>,
        minLen: Int,
        maxLen: Int,
        seed: Long
    ): List<ArrowEntity> {
        val rng = Random(seed)
        val allowed = Array(rows) { BooleanArray(cols) }
        for (p in shapeCells) allowed[p.y][p.x] = true

        val occupied = Array(rows) { BooleanArray(cols) }
        val unblockedRayCount = Array(rows) { IntArray(cols) }
        val activeUnlockedSnakes = ArrayList<ArrowEntity>(64)
        val placed = mutableListOf<ArrowEntity>()

        val midX = (cols - 1) / 2.0
        val midY = (rows - 1) / 2.0

        val orderedCells = shapeCells
            .map { cell -> cell to (hypot(cell.x - midX, cell.y - midY) + rng.nextDouble() * 0.85) }
            .sortedBy { it.second }
            .map { it.first }

        fun isValidCell(x: Int, y: Int): Boolean =
            x in 0 until cols && y in 0 until rows && allowed[y][x] && !occupied[y][x]

        fun rayInfo(hx: Int, hy: Int, dir: Direction): Pair<Boolean, Int> {
            var cx = hx + dir.dx
            var cy = hy + dir.dy
            var rayAllowedCount = 0
            while (cx in 0 until cols && cy in 0 until rows) {
                if (occupied[cy][cx]) return Pair(false, 0)
                if (allowed[cy][cx]) rayAllowedCount++
                cx += dir.dx
                cy += dir.dy
            }
            return Pair(true, rayAllowedCount)
        }

        fun updateRayCounter(arrow: ArrowEntity, delta: Int) {
            var cx = arrow.head.x + arrow.direction.dx
            var cy = arrow.head.y + arrow.direction.dy
            while (cx in 0 until cols && cy in 0 until rows) {
                unblockedRayCount[cy][cx] = (unblockedRayCount[cy][cx] + delta).coerceAtLeast(0)
                cx += arrow.direction.dx
                cy += arrow.direction.dy
            }
        }

        fun placeSnake(head: GridPoint, neck: GridPoint, dir: Direction, desiredLen: Int): Boolean {
            val revPoints = mutableListOf(head, neck)
            val ownSet = HashSet<GridPoint>(desiredLen + 2).apply { add(head); add(neck) }

            val raySet = HashSet<GridPoint>(maxOf(cols, rows))
            var rx = head.x + dir.dx
            var ry = head.y + dir.dy
            while (rx in 0 until cols && ry in 0 until rows) {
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
                        cross == coilBias -> 4.4
                        d != prevDir -> 3.0
                        else -> 0.25
                    }
                    var touch = 0.0
                    for (d2 in Direction.entries) {
                        val ax = tx + d2.dx; val ay = ty + d2.dy
                        if (ax in 0 until cols && ay in 0 until rows) {
                            if (occupied[ay][ax]) touch += 1.5
                            else if (GridPoint(ax, ay) in ownSet) touch += 1.0
                        }
                    }
                    val lockBonus = unblockedRayCount[ty][tx] * 18.0
                    val inwardBonus = -hypot(tx - midX, ty - midY) * 0.16
                    val w = turnBonus + touch + lockBonus + inwardBonus + rng.nextDouble() * 0.9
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

            val newSnake = ArrowEntity(
                id = placed.size + 1,
                points = revPoints.reversed(),
                direction = dir,
                colorIndex = placed.size % 7
            )

            val iter = activeUnlockedSnakes.iterator()
            while (iter.hasNext()) {
                val u = iter.next()
                var cx = u.head.x + u.direction.dx
                var cy = u.head.y + u.direction.dy
                var hitNew = false
                while (cx in 0 until cols && cy in 0 until rows) {
                    if (GridPoint(cx, cy) in ownSet) {
                        hitNew = true
                        break
                    }
                    cx += u.direction.dx
                    cy += u.direction.dy
                }
                if (hitNew) {
                    updateRayCounter(u, -1)
                    iter.remove()
                }
            }

            activeUnlockedSnakes.add(newSnake)
            updateRayCounter(newSnake, +1)
            placed.add(0, newSnake)
            return true
        }

        // Pass 1: Long interlocking snakes
        while (true) {
            val candidates = ArrayList<CandidateHead>(52)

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
                        if (ax in 0 until cols && ay in 0 until rows && occupied[ay][ax]) adj++
                        val bx = nx + d2.dx; val by = ny + d2.dy
                        if (bx in 0 until cols && by in 0 until rows && occupied[by][bx]) adj++
                    }

                    val locksFree = (unblockedRayCount[head.y][head.x] * 26.0) +
                                    (unblockedRayCount[ny][nx] * 18.0)
                    val crossingBonus = rayAllowed * 1.8
                    val distMid = hypot(head.x - midX, head.y - midY)
                    val score = locksFree + crossingBonus + adj * 1.8 - distMid * 1.0 + rng.nextDouble() * 1.3
                    candidates.add(CandidateHead(head, GridPoint(nx, ny), dir, score))
                }
                if (candidates.size >= 50) break
            }

            if (candidates.isEmpty()) break
            candidates.sortByDescending { it.score }

            val pick = candidates[rng.nextInt(minOf(3, candidates.size))]
            val desiredLen = rng.nextInt(minLen, maxLen + 1)
            if (!placeSnake(pick.head, pick.neck, pick.dir, desiredLen)) break
        }

        // Pass 2: Plug remaining pockets while ALSO locking unlocked rays!
        var pass2 = true
        while (pass2) {
            pass2 = false
            for (head in orderedCells) {
                if (occupied[head.y][head.x]) continue
                var bestDir: Direction? = null
                var bestScore = -1e9
                for (dir in Direction.entries) {
                    val nx = head.x - dir.dx
                    val ny = head.y - dir.dy
                    if (!isValidCell(nx, ny)) continue
                    val (clear, rayAllowed) = rayInfo(head.x, head.y, dir)
                    if (!clear) continue
                    val s = unblockedRayCount[head.y][head.x] * 24.0 +
                            unblockedRayCount[ny][nx] * 16.0 +
                            rayAllowed * 1.4 + rng.nextDouble()
                    if (s > bestScore) {
                        bestScore = s
                        bestDir = dir
                    }
                }
                if (bestDir != null) {
                    val nx = head.x - bestDir.dx
                    val ny = head.y - bestDir.dy
                    if (placeSnake(head, GridPoint(nx, ny), bestDir, 4)) {
                        pass2 = true
                    }
                }
            }
        }

        return placed
    }

    fun verifySolvable(arrows: List<ArrowEntity>, cols: Int, rows: Int): Boolean =
        evaluateToughness(arrows, cols, rows).solvable

    private data class ToughnessEval(val solvable: Boolean, val waves: Int, val wave1Count: Int)

    private fun evaluateToughness(arrows: List<ArrowEntity>, cols: Int, rows: Int): ToughnessEval {
        if (arrows.isEmpty()) return ToughnessEval(false, 0, 0)
        val occ = Array(rows) { BooleanArray(cols) }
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
                while (cx in 0 until cols && cy in 0 until rows) {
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
        cols: Int,
        rows: Int
    ): GridPoint? {
        val occupiedMap = HashSet<GridPoint>(remainingArrows.size * 5)
        for (arrow in remainingArrows) {
            if (arrow.id == target.id) continue
            occupiedMap.addAll(arrow.points)
        }
        val selfBody = target.points.dropLast(1).toSet()

        var cx = target.head.x + target.direction.dx
        var cy = target.head.y + target.direction.dy
        while (cx in 0 until cols && cy in 0 until rows) {
            val pt = GridPoint(cx, cy)
            if (pt in occupiedMap || pt in selfBody) return pt
            cx += target.direction.dx
            cy += target.direction.dy
        }
        return null
    }
}