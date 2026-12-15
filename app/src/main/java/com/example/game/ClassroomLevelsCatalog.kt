package com.example.game

object ClassroomLevelsCatalog {
    val allLevels: List<ClassroomLevel> = levelsPart1 + levelsPart2

    fun getLevel(levelNumber: Int): ClassroomLevel {
        return allLevels.firstOrNull { it.levelNumber == levelNumber } ?: allLevels.first()
    }

    fun seatDescription(row: Int, col: Int, totalRows: Int, totalCols: Int): String {
        val rowText = when {
            totalRows == 2 && row == 0 -> "الصف الأمامي"
            totalRows == 2 && row == 1 -> "الصف الخلفي"
            totalRows == 3 && row == 0 -> "الصف الأمامي"
            totalRows == 3 && row == 1 -> "الصف الأوسط"
            else -> "الصف الخلفي"
        }
        val colText = when {
            col == 0 -> "بجانب النافذة"
            col == totalCols - 1 -> "بجانب الباب"
            else -> "في وسط الصف"
        }
        return "$rowText • $colText"
    }
}
