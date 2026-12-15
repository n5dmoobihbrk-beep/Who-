package com.example

import com.example.game.ClassroomLevelsCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ClassroomLevelsTest {
    @Test
    fun allTwentyLevelsAreValidAndEscalateInDifficulty() {
        val levels = ClassroomLevelsCatalog.allLevels
        assertEquals(20, levels.size)

        levels.forEachIndexed { index, level ->
            assertEquals(index + 1, level.levelNumber)
            assertTrue("Level ${level.levelNumber} must have clues", level.clues.size >= 2)
            assertEquals(
                "Level ${level.levelNumber} seat count must equal rows * cols",
                level.rows * level.cols,
                level.students.size,
            )

            val culprits = level.students.filter { it.isCulprit }
            assertEquals("Level ${level.levelNumber} must have exactly 1 culprit", 1, culprits.size)
            assertTrue(culprits.first().guiltExplanation.isNotBlank())

            val uniqueSeats = level.students.map { it.row to it.col }.toSet()
            assertEquals(
                "Level ${level.levelNumber} seats must be unique",
                level.students.size,
                uniqueSeats.size,
            )
        }

        assertTrue(levels.first().students.size < levels.last().students.size)
        assertTrue(levels.first().timeLimitSeconds > levels.last().timeLimitSeconds)
        assertTrue(levels.first().maxMistakes > levels.last().maxMistakes)
    }
}
