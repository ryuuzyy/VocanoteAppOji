
package com.example.vocanoteappoji

object LevelProgressData {

    val defaultProgress = listOf(

        LevelProgressEntity(
            levelNumber = 1
        ),

        LevelProgressEntity(
            levelNumber = 2
        ),

        LevelProgressEntity(
            levelNumber = 3
        ),

        LevelProgressEntity(
            levelNumber = 4
        ),

        LevelProgressEntity(
            levelNumber = 5
        )

    )

    // Memasukkan progres awal jika database masih kosong
    suspend fun insertDefaultProgressIfNeeded(dao: LevelProgressDao) {

        val totalProgress = dao.getProgressCount()

        if (totalProgress == 0) {
            dao.insertAllProgress(defaultProgress)
        }
    }
}
