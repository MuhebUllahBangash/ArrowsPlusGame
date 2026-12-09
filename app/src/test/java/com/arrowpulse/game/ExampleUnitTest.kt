package com.arrowpulse.game

import com.arrowpulse.game.engine.LevelGenerator
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
    @Test
    fun all400LevelsAreToughMultiArrowAndSolvable() {
        for (lv in 1..400) {
            val data = LevelGenerator.generateLevel(lv)
            assertTrue("Level $lv had only ${data.arrows.size} arrows!", data.arrows.size >= 6)
            if (lv >= 15) {
                assertTrue("Level $lv expected dense arrows (>= 22), got ${data.arrows.size}", data.arrows.size >= 22)
            }
            assertTrue("Level $lv must be solvable!", LevelGenerator.verifySolvable(data.arrows, data.cols, data.rows))
            for (arrow in data.arrows) {
                assertTrue("Level $lv arrow ${arrow.id} needs >= 2 points", arrow.points.size >= 2)
                for (pt in arrow.points) {
                    assertTrue("Point out of bounds at level $lv", pt.x in 0 until data.cols && pt.y in 0 until data.rows)
                }
            }
        }
    }
}