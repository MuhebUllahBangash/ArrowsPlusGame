package com.arrowpulse.game

import com.arrowpulse.game.engine.LevelGenerator
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun all400LevelsAreNonEmptyValidAndSolvable() {
        for (lv in 1..400) {
            val data = LevelGenerator.generateLevel(lv)
            assertTrue("Level $lv should not be empty", data.arrows.isNotEmpty())
            assertTrue("Level $lv must be solvable", LevelGenerator.verifySolvable(data.arrows, data.gridSize))
            for (arrow in data.arrows) {
                assertTrue("Level $lv arrow ${arrow.id} needs >= 2 points", arrow.points.size >= 2)
                for (pt in arrow.points) {
                    assertTrue("Point out of bounds at level $lv", pt.x in 0 until data.gridSize && pt.y in 0 until data.gridSize)
                }
            }
        }
    }
}